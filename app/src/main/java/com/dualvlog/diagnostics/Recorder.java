package com.dualvlog.diagnostics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.hardware.camera2.*;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.MediaRecorder;
import android.os.*;
import android.util.*;
import android.view.Surface;
import org.json.JSONObject;
import java.io.File;
import java.util.*;

final class Recorder {
    interface Listener { void state(String s); void finished(File f,JSONObject result); }
    final Context ctx; final Handler h; final Listener cb; final String id; final Size size; final int seconds; final boolean eis; final File file;
    CameraDevice camera; CameraCaptureSession session; MediaRecorder recorder; boolean started,done; long startMs,firstNs,lastNs; int frames,failures; JSONObject result=new JSONObject(); int maxThermal; double maxBattery=-100;
    final Runnable timeout=()->finish("TIMEOUT",false); final Runnable end=()->finish("COMPLETED",true);
    final Runnable tick=new Runnable(){public void run(){if(!started||done)return;JSONObject health=Probe.health(ctx);maxThermal=Math.max(maxThermal,health.optInt("thermal_status"));if(health.has("battery_temp_c"))maxBattery=Math.max(maxBattery,health.optDouble("battery_temp_c"));long elapsed=(SystemClock.elapsedRealtime()-startMs)/1000;cb.state("Đang ghi "+elapsed+" / "+seconds+" giây · "+frames+" frame camera");if(maxThermal>=PowerManager.THERMAL_STATUS_SEVERE){finish("THERMAL_STOP",true);return;}h.postDelayed(this,1000);}};
    Recorder(Context c,Handler handler,String id,Size size,int seconds,boolean eis,File file,Listener l){ctx=c;h=handler;this.id=id;this.size=size;this.seconds=seconds;this.eis=eis;this.file=file;cb=l;}
    void start(){h.post(this::open);}
    void stop(){h.post(()->finish("USER_STOP",started));}
    @SuppressLint("MissingPermission") private void open(){if(done)return;try{
        Probe.put(result,"camera_id",id);Probe.put(result,"requested_size",size.toString());Probe.put(result,"requested_fps",30);Probe.put(result,"requested_seconds",seconds);Probe.put(result,"eis_requested",eis);Probe.put(result,"health_before",Probe.health(ctx));Probe.put(result,"capture_encoder_name",null);Probe.put(result,"capture_encoder_note","MediaRecorder does not expose actual codec instance name");
        CameraManager cm=ctx.getSystemService(CameraManager.class);CameraCharacteristics cc=cm.getCameraCharacteristics(id);StreamConfigurationMap map=cc.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);if(map==null||map.getOutputSizes(MediaRecorder.class)==null||!Arrays.asList(map.getOutputSizes(MediaRecorder.class)).contains(size))throw new IllegalArgumentException("Camera không công bố kích thước này cho MediaRecorder");
        if(file.getParentFile().getUsableSpace()<Math.max(256L*1024*1024,seconds*4L*1024*1024))throw new IllegalStateException("Không đủ bộ nhớ trống cho phép thử");
        if(ctx.getSystemService(PowerManager.class).getCurrentThermalStatus()>=PowerManager.THERMAL_STATUS_SEVERE)throw new IllegalStateException("Thiết bị đang quá nóng");
        recorder=new MediaRecorder(ctx);recorder.setAudioSource(MediaRecorder.AudioSource.MIC);recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);recorder.setOutputFile(file.getAbsolutePath());recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);recorder.setAudioSamplingRate(48000);recorder.setAudioChannels(1);recorder.setAudioEncodingBitRate(128000);recorder.setVideoSize(size.getWidth(),size.getHeight());recorder.setVideoFrameRate(30);recorder.setVideoEncodingBitRate(Math.min(18000000,Math.max(6000000,size.getWidth()*size.getHeight()*4)));Integer rotation=cc.get(CameraCharacteristics.SENSOR_ORIENTATION);recorder.setOrientationHint(rotation==null?0:rotation);recorder.setOnErrorListener((r,w,e)->h.post(()->finish("MEDIA_RECORDER_ERROR "+w+"/"+e,false)));recorder.prepare();
        h.postDelayed(timeout,12000);cm.openCamera(id,new CameraDevice.StateCallback(){public void onOpened(CameraDevice c){if(done){c.close();return;}camera=c;configure(cc);}public void onDisconnected(CameraDevice c){c.close();finish("CAMERA_DISCONNECTED",false);}public void onError(CameraDevice c,int e){c.close();finish("CAMERA_ERROR "+e,false);}},h);
    }catch(Exception e){finish("SETUP_ERROR: "+e,false);}}
    private void configure(CameraCharacteristics cc){try{Surface target=recorder.getSurface();camera.createCaptureSession(Collections.singletonList(target),new CameraCaptureSession.StateCallback(){public void onConfigured(CameraCaptureSession s){if(done){s.close();return;}session=s;try{
        CaptureRequest.Builder b=camera.createCaptureRequest(CameraDevice.TEMPLATE_RECORD);b.addTarget(target);b.set(CaptureRequest.CONTROL_MODE,CameraMetadata.CONTROL_MODE_AUTO);Range<Integer>[] rr=cc.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);Range<Integer> fixed=new Range<>(30,30);if(rr!=null&&Arrays.asList(rr).contains(fixed))b.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,fixed);else throw new IllegalStateException("Không có dải FPS cố định 30");
        int[] af=cc.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);if(af!=null&&Arrays.stream(af).anyMatch(v->v==CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO))b.set(CaptureRequest.CONTROL_AF_MODE,CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO);
        int[] st=cc.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES);if(st!=null&&Arrays.stream(st).anyMatch(v->v==CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_ON))b.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE,eis?CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_ON:CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_OFF);
        s.setRepeatingRequest(b.build(),new CameraCaptureSession.CaptureCallback(){@Override public void onCaptureCompleted(CameraCaptureSession ss,CaptureRequest req,TotalCaptureResult res){if(!started||done)return;Long n=res.get(CaptureResult.SENSOR_TIMESTAMP);if(n!=null){if(frames==0)firstNs=n;lastNs=n;frames++;}Integer mode=res.get(CaptureResult.CONTROL_VIDEO_STABILIZATION_MODE);if(mode!=null)Probe.put(result,"eis_result_mode",mode);}@Override public void onCaptureFailed(CameraCaptureSession ss,CaptureRequest req,CaptureFailure f){if(started&&!done)failures++;}},h);
        recorder.start();started=true;startMs=SystemClock.elapsedRealtime();h.removeCallbacks(timeout);h.postDelayed(end,seconds*1000L);h.post(tick);
    }catch(Exception e){finish("START_ERROR: "+e,false);}} public void onConfigureFailed(CameraCaptureSession s){s.close();finish("SESSION_CONFIG_FAILED",false);}},h);}catch(Exception e){finish("CONFIG_ERROR: "+e,false);}}
    private void finish(String reason,boolean save){if(done)return;done=true;h.removeCallbacks(timeout);h.removeCallbacks(end);h.removeCallbacks(tick);boolean valid=false;
        if(session!=null){try{session.stopRepeating();}catch(Exception ignored){}}if(started&&recorder!=null){try{recorder.stop();valid=true;}catch(Exception e){Probe.put(result,"stop_error",e.toString());}}
        if(session!=null)session.close();if(camera!=null)camera.close();if(recorder!=null){try{recorder.reset();}catch(Exception ignored){}recorder.release();}
        Probe.put(result,"status",reason);Probe.put(result,"camera_frames",frames);Probe.put(result,"capture_failures",failures);if(frames>1&&lastNs>firstNs)Probe.put(result,"camera_measured_fps",(frames-1)*1e9/(lastNs-firstNs));Probe.put(result,"health_after",Probe.health(ctx));Probe.put(result,"thermal_peak_status",maxThermal);if(maxBattery>-100)Probe.put(result,"battery_peak_c",maxBattery);
        File usable=null;if(valid&&file.length()>0){try{JSONObject inspected=Probe.inspect(file);Probe.put(result,"media",inspected);if(inspected.optBoolean("has_video_samples")&&inspected.optBoolean("has_audio_samples"))usable=file;Probe.put(result,"file_retained",true);}catch(Exception e){Probe.put(result,"inspect_error",e.toString());}}if(usable==null){Probe.put(result,"file_retained",file.exists()&&file.length()>0);if(file.exists()&&file.length()==0)file.delete();}Probe.put(result,"requested_graceful_stop",save);cb.finished(usable,result);
    }
}
