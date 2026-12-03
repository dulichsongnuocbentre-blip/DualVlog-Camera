package com.dualvlog.diagnostics;

import android.content.*;
import android.media.*;
import android.net.Uri;
import android.provider.MediaStore;
import org.json.*;
import java.io.*;
import java.nio.ByteBuffer;

final class MediaFiles {
    static JSONObject track(JSONObject m,String kind){JSONArray a=m.optJSONArray("tracks");if(a!=null)for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t!=null&&t.optString("mime").startsWith(kind+"/"))return t;}return new JSONObject();}
    static boolean valid(JSONObject m,int w,int h){JSONObject v=track(m,"video");int a=v.optInt("width"),b=v.optInt("height"),r=v.optInt("rotation-degrees",0);if(v.has("crop-left")&&v.has("crop-right")&&v.has("crop-top")&&v.has("crop-bottom")){int cw=v.optInt("crop-right")-v.optInt("crop-left")+1,ch=v.optInt("crop-bottom")-v.optInt("crop-top")+1;if(cw>0&&ch>0&&cw<=a&&ch<=b){a=cw;b=ch;}}return VideoPolicy.sizeMatches(a,b,r,w,h)&&m.optBoolean("has_video_samples")&&m.optBoolean("has_audio_samples");}
    static boolean edgesOk(JSONObject m){return m.has("audio_minus_video_start_pts_us")&&m.has("audio_minus_video_last_pts_us")&&VideoPolicy.edgesOk(m.optLong("audio_minus_video_start_pts_us"),m.optLong("audio_minus_video_last_pts_us"));}
    /** Copy only common timestamp interval; preserve relative timing and original source. No time stretching. */
    static File normalize(File source,File dest,JSONObject m) throws Exception {
        if(edgesOk(m))return source;
        JSONObject v=track(m,"video"),a=track(m,"audio");long lo=Math.max(v.getLong("first_pts_us"),a.getLong("first_pts_us")),hi=Math.min(v.getLong("last_pts_us"),a.getLong("last_pts_us"));if(hi-lo<200000)throw new IOException("Không đủ vùng thời gian A/V chung");
        MediaExtractor ex=new MediaExtractor();MediaMuxer mux=null;boolean complete=false;try{ex.setDataSource(source.getAbsolutePath());int vi=-1,ai=-1;for(int i=0;i<ex.getTrackCount();i++){String mime=ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("video/"))vi=i;else if(mime!=null&&mime.startsWith("audio/"))ai=i;}if(vi<0||ai<0)throw new IOException("Thiếu track");MediaFormat vf=ex.getTrackFormat(vi),af=ex.getTrackFormat(ai);
            ex.selectTrack(vi);ex.seekTo(lo,MediaExtractor.SEEK_TO_NEXT_SYNC);long start=ex.getSampleTime();ex.unselectTrack(vi);if(start<lo||start>=hi-100000)throw new IOException("Không tìm được keyframe trong vùng A/V");
            mux=new MediaMuxer(dest.getAbsolutePath(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);int rotation=v.optInt("rotation-degrees",0);if(rotation==90||rotation==180||rotation==270)mux.setOrientationHint(rotation);int vo=mux.addTrack(vf),ao=mux.addTrack(af);mux.start();ex.selectTrack(vi);ex.selectTrack(ai);ex.seekTo(start,MediaExtractor.SEEK_TO_PREVIOUS_SYNC);MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();ByteBuffer buf=ByteBuffer.allocateDirect(1024*1024);long[] last={-1,-1};int[] count={0,0};while(ex.getSampleTrackIndex()>=0){int ti=ex.getSampleTrackIndex();long pts=ex.getSampleTime();int slot=ti==vi?0:1;if(pts>=start&&pts<=hi){long bytes=ex.getSampleSize();if(bytes>32L*1024*1024)throw new IOException("Sample quá lớn");if(bytes>buf.capacity())buf=ByteBuffer.allocateDirect((int)bytes);buf.clear();int n=ex.readSampleData(buf,0);if(n<0)break;long p=pts-start;if(p<last[slot])throw new IOException("PTS không tăng; giữ nguồn để chẩn đoán");int flags=(ex.getSampleFlags()&MediaExtractor.SAMPLE_FLAG_SYNC)!=0?MediaCodec.BUFFER_FLAG_KEY_FRAME:0;info.set(0,n,p,flags);buf.position(0);buf.limit(n);mux.writeSampleData(slot==0?vo:ao,buf,info);last[slot]=p;count[slot]++;}if(!ex.advance())break;}if(count[0]==0||count[1]==0)throw new IOException("Thiếu sample sau cắt");mux.stop();complete=true;return dest;
        }finally{ex.release();if(mux!=null)try{mux.release();}catch(Exception ignored){}if(!complete)dest.delete();}
    }
    static boolean legacyClock(JSONObject m){JSONObject v=track(m,"video"),a=track(m,"audio");return m.optBoolean("has_video_samples")&&m.optBoolean("has_audio_samples")&&RecordingTimestampAuthority.legacySignature(v.optLong("first_pts_us",-1),v.optLong("last_pts_us",-1),a.optLong("first_pts_us",-1),a.optLong("last_pts_us",-1));}
    static boolean sane(JSONObject m){JSONObject v=track(m,"video"),a=track(m,"audio");long vl=v.optLong("last_pts_us",-1),al=a.optLong("last_pts_us",-1);if(!RecordingTimestampAuthority.saneTimeline(v.optLong("first_pts_us",-1),vl,a.optLong("first_pts_us",-1),al))return false;
        long bound=Math.max(vl,al)+1000000L;return v.optLong("duration_us",0)<=bound&&a.optLong("duration_us",0)<=bound&&m.optLong("metadata_9",0)<=bound/1000L;}
    /** Legacy GPU source only: rebase independent clocks, copy samples without recompression.
     * Relative start alignment is an estimate; the user must check lip sync. */
    static File recoverLegacy(File source,File dest,JSONObject m) throws Exception{
        if(!legacyClock(m)||source.equals(dest))throw new IOException("Không khớp lỗi clock GPU cũ");
        JSONObject v=track(m,"video"),a=track(m,"audio");long[] base={v.getLong("first_pts_us"),a.getLong("first_pts_us")};
        long end=Math.min(v.getLong("last_pts_us")-base[0],a.getLong("last_pts_us")-base[1]);
        MediaExtractor ex=new MediaExtractor();MediaMuxer mux=null;boolean ok=false;
        try{ex.setDataSource(source.getAbsolutePath());int[] ids={-1,-1};for(int i=0;i<ex.getTrackCount();i++){String mime=ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("video/"))ids[0]=i;else if(mime!=null&&mime.startsWith("audio/"))ids[1]=i;}
            if(ids[0]<0||ids[1]<0)throw new IOException("Thiếu track");mux=new MediaMuxer(dest.getAbsolutePath(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int rotation=v.optInt("rotation-degrees");if(rotation==90||rotation==180||rotation==270)mux.setOrientationHint(rotation);
            int[] out={mux.addTrack(ex.getTrackFormat(ids[0])),mux.addTrack(ex.getTrackFormat(ids[1]))};mux.start();
            ByteBuffer buf=ByteBuffer.allocateDirect(1024*1024);MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
            for(int slot=0;slot<2;slot++){ex.selectTrack(ids[slot]);ex.seekTo(base[slot],MediaExtractor.SEEK_TO_PREVIOUS_SYNC);long last=-1;int count=0;
                while(ex.getSampleTrackIndex()==ids[slot]){long pts=ex.getSampleTime()-base[slot];if(pts>end)break;if(pts>=0){int flags=(ex.getSampleFlags()&MediaExtractor.SAMPLE_FLAG_SYNC)!=0?MediaCodec.BUFFER_FLAG_KEY_FRAME:0;
                    if(count==0&&slot==0&&(pts!=0||flags==0))throw new IOException("Nguồn GPU không bắt đầu bằng keyframe");if(pts<=last)throw new IOException("PTS không tăng");long size=ex.getSampleSize();if(size<=0||size>32L*1024*1024)throw new IOException("Sample không hợp lệ");if(size>buf.capacity())buf=ByteBuffer.allocateDirect((int)size);buf.clear();int n=ex.readSampleData(buf,0);if(n<=0)throw new IOException("Không đọc được sample");buf.position(0);buf.limit(n);info.set(0,n,pts,flags);mux.writeSampleData(out[slot],buf,info);last=pts;count++;}if(!ex.advance())break;}
                ex.unselectTrack(ids[slot]);if(count<2)throw new IOException("Thiếu sample phục hồi");}
            mux.stop();ok=true;return dest;
        }finally{ex.release();if(mux!=null)try{mux.release();}catch(Exception ignored){}if(!ok)dest.delete();}
    }
    static Uri publish(Context ctx,File f)throws IOException{ContentResolver cr=ctx.getContentResolver();ContentValues v=new ContentValues();v.put(MediaStore.Video.Media.DISPLAY_NAME,f.getName());v.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");v.put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/DualVlog");v.put(MediaStore.Video.Media.IS_PENDING,1);Uri uri=cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,v);if(uri==null)throw new IOException("MediaStore insert failed");boolean done=false;try{try(InputStream in=new FileInputStream(f);OutputStream out=cr.openOutputStream(uri)){if(out==null)throw new IOException("Cannot open output");in.transferTo(out);}ContentValues ready=new ContentValues();ready.put(MediaStore.Video.Media.IS_PENDING,0);if(cr.update(uri,ready,null,null)!=1)throw new IOException("Publish failed");done=true;return uri;}finally{if(!done)try{cr.delete(uri,null,null);}catch(Exception ignored){}}}
}
