package com.dualvlog.diagnostics;

import android.content.Context;
import android.hardware.camera2.*;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.*;
import android.graphics.SurfaceTexture;
import android.os.*;
import android.util.*;
import org.json.*;
import java.io.File;
import java.util.*;

final class Probe {
    static void put(JSONObject j,String k,Object v) { try { j.put(k,v==null?JSONObject.NULL:v); } catch(JSONException e) { throw new IllegalStateException(e); } }
    static JSONArray ints(int[] a) { JSONArray j=new JSONArray(); if(a!=null) for(int x:a) j.put(x); return j; }
    static JSONObject device(Context c) throws Exception {
        JSONObject j=new JSONObject(); put(j,"manufacturer",Build.MANUFACTURER); put(j,"model",Build.MODEL); put(j,"soc",Build.SOC_MODEL); put(j,"android",Build.VERSION.RELEASE); put(j,"api",Build.VERSION.SDK_INT); put(j,"abis",new JSONArray(Arrays.asList(Build.SUPPORTED_ABIS)));
        android.app.ActivityManager am=c.getSystemService(android.app.ActivityManager.class); android.app.ActivityManager.MemoryInfo mi=new android.app.ActivityManager.MemoryInfo(); am.getMemoryInfo(mi); put(j,"ram_total_bytes",mi.totalMem); put(j,"ram_available_bytes",mi.availMem); put(j,"free_bytes",c.getFilesDir().getUsableSpace());
        JSONArray cameras=new JSONArray(); CameraManager cm=c.getSystemService(CameraManager.class);
        for(String id:cm.getCameraIdList()) {
            CameraCharacteristics x=cm.getCameraCharacteristics(id); JSONObject a=new JSONObject(); put(a,"id",id); put(a,"facing",x.get(CameraCharacteristics.LENS_FACING)); put(a,"level",x.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)); put(a,"orientation",x.get(CameraCharacteristics.SENSOR_ORIENTATION)); put(a,"capabilities",ints(x.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES))); put(a,"stabilization_modes",ints(x.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES))); put(a,"af_modes",ints(x.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES))); put(a,"ae_lock",x.get(CameraCharacteristics.CONTROL_AE_LOCK_AVAILABLE)); put(a,"awb_lock",x.get(CameraCharacteristics.CONTROL_AWB_LOCK_AVAILABLE));
            JSONArray fps=new JSONArray(); Range<Integer>[] ranges=x.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES); if(ranges!=null) for(Range<Integer> r:ranges) fps.put(new JSONArray().put(r.getLower()).put(r.getUpper())); put(a,"fps_ranges",fps);
            StreamConfigurationMap m=x.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP); if(m!=null){put(a,"recorder_sizes",sizes(m,MediaRecorder.class));put(a,"surface_texture_sizes",sizes(m,SurfaceTexture.class));} cameras.put(a);
        }
        put(j,"cameras",cameras); put(j,"encoders",encoders()); put(j,"gpu",gpu()); return j;
    }
    static JSONObject gpu(){JSONObject j=new JSONObject();android.opengl.EGLDisplay d=android.opengl.EGL14.EGL_NO_DISPLAY;android.opengl.EGLContext c=android.opengl.EGL14.EGL_NO_CONTEXT;android.opengl.EGLSurface surface=android.opengl.EGL14.EGL_NO_SURFACE;try{
        d=android.opengl.EGL14.eglGetDisplay(android.opengl.EGL14.EGL_DEFAULT_DISPLAY);int[] version=new int[2];if(!android.opengl.EGL14.eglInitialize(d,version,0,version,1))throw new IllegalStateException("eglInitialize failed");android.opengl.EGLConfig[] configs=new android.opengl.EGLConfig[1];int[] n=new int[1];int[] attrs={android.opengl.EGL14.EGL_RENDERABLE_TYPE,4,android.opengl.EGL14.EGL_SURFACE_TYPE,android.opengl.EGL14.EGL_PBUFFER_BIT,android.opengl.EGL14.EGL_RED_SIZE,8,android.opengl.EGL14.EGL_GREEN_SIZE,8,android.opengl.EGL14.EGL_BLUE_SIZE,8,android.opengl.EGL14.EGL_NONE};if(!android.opengl.EGL14.eglChooseConfig(d,attrs,0,configs,0,1,n,0)||n[0]==0)throw new IllegalStateException("eglChooseConfig failed");c=android.opengl.EGL14.eglCreateContext(d,configs[0],android.opengl.EGL14.EGL_NO_CONTEXT,new int[]{android.opengl.EGL14.EGL_CONTEXT_CLIENT_VERSION,2,android.opengl.EGL14.EGL_NONE},0);surface=android.opengl.EGL14.eglCreatePbufferSurface(d,configs[0],new int[]{android.opengl.EGL14.EGL_WIDTH,1,android.opengl.EGL14.EGL_HEIGHT,1,android.opengl.EGL14.EGL_NONE},0);if(!android.opengl.EGL14.eglMakeCurrent(d,surface,surface,c))throw new IllegalStateException("eglMakeCurrent failed");put(j,"renderer",android.opengl.GLES20.glGetString(android.opengl.GLES20.GL_RENDERER));put(j,"vendor",android.opengl.GLES20.glGetString(android.opengl.GLES20.GL_VENDOR));put(j,"context_version",android.opengl.GLES20.glGetString(android.opengl.GLES20.GL_VERSION));put(j,"note","ES 2 diagnostic context; not the maximum supported version");
    }catch(Exception e){put(j,"error",e.toString());}finally{if(d!=android.opengl.EGL14.EGL_NO_DISPLAY){android.opengl.EGL14.eglMakeCurrent(d,android.opengl.EGL14.EGL_NO_SURFACE,android.opengl.EGL14.EGL_NO_SURFACE,android.opengl.EGL14.EGL_NO_CONTEXT);if(surface!=android.opengl.EGL14.EGL_NO_SURFACE)android.opengl.EGL14.eglDestroySurface(d,surface);if(c!=android.opengl.EGL14.EGL_NO_CONTEXT)android.opengl.EGL14.eglDestroyContext(d,c);android.opengl.EGL14.eglTerminate(d);android.opengl.EGL14.eglReleaseThread();}}return j;}
    static JSONArray sizes(StreamConfigurationMap m,Class<?> klass) {
        JSONArray arr=new JSONArray(); Size[] ss=m.getOutputSizes(klass); if(ss==null)return arr;
        for(Size s:ss){JSONObject a=new JSONObject(); put(a,"width",s.getWidth());put(a,"height",s.getHeight()); try{long n=m.getOutputMinFrameDuration(klass,s);put(a,"min_frame_ns",n);put(a,"estimated_max_fps",n>0?1e9/n:null);}catch(Exception e){put(a,"duration_error",e.toString());}arr.put(a);}return arr;
    }
    static final int[][] TARGETS={{2592,1944},{2560,1920},{1944,1944},{1920,1440},{1440,1080},{1920,1080},{1080,1920}};
    static JSONArray encoders(){JSONArray arr=new JSONArray();for(MediaCodecInfo i:new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos())if(i.isEncoder())for(String mime:i.getSupportedTypes())if(mime.equalsIgnoreCase("video/avc")||mime.equalsIgnoreCase("video/hevc")){
        JSONObject a=new JSONObject();put(a,"name",i.getName());put(a,"canonical",i.getCanonicalName());put(a,"mime",mime);put(a,"hardware",i.isHardwareAccelerated());put(a,"software",i.isSoftwareOnly());put(a,"vendor",i.isVendor());
        try{MediaCodecInfo.CodecCapabilities caps=i.getCapabilitiesForType(mime);MediaCodecInfo.VideoCapabilities v=caps.getVideoCapabilities();put(a,"surface_input",Arrays.stream(caps.colorFormats).anyMatch(n->n==MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface));put(a,"width_alignment",v.getWidthAlignment());put(a,"height_alignment",v.getHeightAlignment());JSONArray tests=new JSONArray();for(int[] s:TARGETS){JSONObject t=new JSONObject();put(t,"size",s[0]+"x"+s[1]);put(t,"advertised_30fps",v.areSizeAndRateSupported(s[0],s[1],30));tests.put(t);}put(a,"size_rate_checks",tests);}catch(Exception e){put(a,"error",e.toString());}arr.put(a);
    }return arr;}
    static String hardwareStatus(String name){if(name==null)return "UNKNOWN";for(MediaCodecInfo i:new MediaCodecList(MediaCodecList.ALL_CODECS).getCodecInfos())if(name.equals(i.getName())||name.equals(i.getCanonicalName()))return i.isHardwareAccelerated()?"HARDWARE":i.isSoftwareOnly()?"SOFTWARE":"UNKNOWN";return "UNKNOWN";}
    static JSONObject inspect(File file) throws Exception {
        JSONObject j=new JSONObject();put(j,"file",file.getName());put(j,"bytes",file.length()); MediaExtractor ex=new MediaExtractor();
        try{ex.setDataSource(file.getAbsolutePath());JSONArray tracks=new JSONArray();for(int i=0;i<ex.getTrackCount();i++){
            MediaFormat f=ex.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);JSONObject t=new JSONObject();put(t,"mime",mime);
            for(String k:new String[]{MediaFormat.KEY_WIDTH,MediaFormat.KEY_HEIGHT,MediaFormat.KEY_ROTATION,MediaFormat.KEY_FRAME_RATE,MediaFormat.KEY_SAMPLE_RATE,MediaFormat.KEY_CHANNEL_COUNT})if(f.containsKey(k))try{put(t,k,f.getInteger(k));}catch(Exception ignored){}
            if(f.containsKey(MediaFormat.KEY_DURATION))put(t,"duration_us",f.getLong(MediaFormat.KEY_DURATION));
            ex.selectTrack(i);ex.seekTo(0,MediaExtractor.SEEK_TO_PREVIOUS_SYNC);long min=Long.MAX_VALUE,max=Long.MIN_VALUE;int n=0;ArrayList<Long> pts=new ArrayList<>();while(ex.getSampleTrackIndex()>=0){long p=ex.getSampleTime();if(p>=0){min=Math.min(min,p);max=Math.max(max,p);n++;if(mime!=null&&mime.startsWith("video/"))pts.add(p);}if(!ex.advance())break;}ex.unselectTrack(i);
            put(t,"samples",n);if(n>0){put(t,"first_pts_us",min);put(t,"last_pts_us",max);}if(pts.size()>1&&max>min){Collections.sort(pts);int gaps=0;for(int k=1;k<pts.size();k++)if(pts.get(k)-pts.get(k-1)>50000)gaps++;put(t,"measured_fps",(n-1)*1e6/(max-min));put(t,"gaps_over_50ms",gaps);put(t,"estimated_missing_at_30fps",Math.max(0,Math.round((max-min)*30/1e6)+1-n));}tracks.put(t);
        }put(j,"tracks",tracks);JSONObject vt=null,at=null;for(int i=0;i<tracks.length();i++){JSONObject t=tracks.getJSONObject(i);String mime=t.optString("mime");if(mime.startsWith("video/"))vt=t;if(mime.startsWith("audio/"))at=t;}put(j,"has_video_samples",vt!=null&&vt.optInt("samples")>0);put(j,"has_audio_samples",at!=null&&at.optInt("samples")>0);if(vt!=null&&at!=null&&vt.has("first_pts_us")&&at.has("first_pts_us")){put(j,"audio_minus_video_start_pts_us",at.optLong("first_pts_us")-vt.optLong("first_pts_us"));put(j,"audio_minus_video_last_pts_us",at.optLong("last_pts_us")-vt.optLong("last_pts_us"));}}finally{ex.release();}
        MediaMetadataRetriever r=new MediaMetadataRetriever();try{r.setDataSource(file.getAbsolutePath());for(int k:new int[]{MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH,MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT,MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION,MediaMetadataRetriever.METADATA_KEY_DURATION})put(j,"metadata_"+k,r.extractMetadata(k));}finally{r.release();}return j;
    }
    static JSONObject health(Context c){JSONObject j=new JSONObject();PowerManager p=c.getSystemService(PowerManager.class);put(j,"thermal_status",p.getCurrentThermalStatus());android.content.Intent b=c.registerReceiver(null,new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));if(b!=null&&b.hasExtra(BatteryManager.EXTRA_TEMPERATURE))put(j,"battery_temp_c",b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0)/10.0);android.app.ActivityManager am=c.getSystemService(android.app.ActivityManager.class);android.app.ActivityManager.MemoryInfo m=new android.app.ActivityManager.MemoryInfo();am.getMemoryInfo(m);put(j,"available_ram_bytes",m.availMem);return j;}
}
