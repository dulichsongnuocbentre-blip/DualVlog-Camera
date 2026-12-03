package com.dualvlog.diagnostics;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.opengl.*;
import android.view.SurfaceHolder;
import android.view.Surface;
import android.os.SystemClock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.nio.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** One camera SurfaceTexture, one external OES texture, two GPU viewports. Bounded downsample readback for offline face analysis. */
final class DualPreview extends GLSurfaceView implements GLSurfaceView.Renderer {
    interface Listener { void available(SurfaceTexture t,SurfaceTexture old); void lost(); void error(String s); default void faceState(String s) {} }
    private final Listener listener;
    private final AtomicBoolean pending=new AtomicBoolean();
    private final float density;
    private volatile SurfaceTexture input; private volatile boolean surfacePresent;
    private volatile int mode=PreviewLayout.PORTRAIT,rotation=90;
    private volatile boolean mini=true,hasFrame=false,front=false;
    private volatile TransformSnapshot snapshot;
    private record TransformSnapshot(int sensor,boolean front,int residual,boolean swapped,boolean unmirror,float[] matrix) {}
    private volatile float sourceAspect=.75f;
    private int program,texture,position,uv,transform,sampler,width,height;
    private final float[] matrix=new float[16];
    private final FloatBuffer vertices=buffer(new float[]{-1,-1,1,-1,-1,1,1,1});
    private final FloatBuffer texCoords=buffer(new float[8]);
    private float[] mainUV,miniUV;
    private volatile BeautyPolicy.Settings beauty=BeautyPolicy.OFF;
    private volatile BeautyPolicy.Face face=BeautyPolicy.Face.NONE;
    private volatile String faceMode="off";
    private volatile int rawW=1280,rawH=960;
    private volatile boolean encodeEnabled,beautyFault,compareOriginal;
    private final RecordingTimestampAuthority clock=new RecordingTimestampAuthority();
    private volatile long firstPresentationNs=-1,lastPresentationNs=-1;
    void compareOriginal(boolean show){compareOriginal=show;requestRender();}
    private volatile long encodedFrames,firstEncodedNs,lastEncodedNs,processedFrames,facesSeen,encodedFaceFrames;
    private volatile int quality=2;
    private long qualityWindowNs; private int qualityWindowFrames;
    private int beautyProgram,copyProgram,rgba,fbo,fw,fh;
    private final BeautyEncoderSurface encoder=new BeautyEncoderSurface();
    private final float[] identity={1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1};
    private float[] fullUV,encoderUV,copyMainUV,copyMiniUV; private int[] beautyHandles,copyHandles,rawHandles; private int pixelLoc,faceLoc,beautyLoc,qualityLoc; private int fullRot=-1,encoderRot=-1; private boolean fullMirror; private float fullAspect=-1;
    private volatile long faceAt;
    private final OfflineFaceAnalyzer ai=new OfflineFaceAnalyzer();
    private int aiTex,aiFbo,aiW,aiH; private ByteBuffer aiPixels;
    private int eyeL,eyeR,mouthLoc,noseLoc;
    private volatile String aiState="off";
    private volatile int contourPoints; private volatile boolean featureProtection;
    private void state(String value){if(!value.equals(aiState)){aiState=value;post(()->listener.faceState(aiState));}}
    private void region(int loc,FaceGeometry.Region r){GLES20.glUniform4f(loc,r.x(),r.y(),r.rx(),r.ry());}
    private void sampleForAi(int w,int h){
        long now=SystemClock.elapsedRealtime();int token=ai.reserve(now,encodeEnabled?(quality==1?450:250):200);if(token<0)return;
        try{
            int sw=Math.max(1,Math.round(480f*w/Math.max(w,h))),sh=Math.max(1,Math.round(480f*h/Math.max(w,h)));
            if(aiFbo==0||aiW!=sw||aiH!=sh){int[] ids=new int[1];if(aiFbo!=0){ids[0]=aiFbo;GLES20.glDeleteFramebuffers(1,ids,0);ids[0]=aiTex;GLES20.glDeleteTextures(1,ids,0);}GLES20.glGenTextures(1,ids,0);aiTex=ids[0];GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,aiTex);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D,0,GLES20.GL_RGBA,sw,sh,0,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,null);GLES20.glGenFramebuffers(1,ids,0);aiFbo=ids[0];GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,aiFbo);GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER,GLES20.GL_COLOR_ATTACHMENT0,GLES20.GL_TEXTURE_2D,aiTex,0);if(GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER)!=GLES20.GL_FRAMEBUFFER_COMPLETE){aiW=aiH=0;throw new IllegalStateException("AI sample framebuffer");}aiW=sw;aiH=sh;aiPixels=ByteBuffer.allocateDirect(sw*sh*4);}
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,aiFbo);bind(program,GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture,matrix);draw(new PreviewLayout.Box(0,0,sw,sh),fullUV,sh);unbind();aiPixels.clear();GLES20.glReadPixels(0,0,sw,sh,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,aiPixels);if(GLES20.glGetError()!=GLES20.GL_NO_ERROR)throw new IllegalStateException("AI readback");ai.submit(token,aiPixels,sw,sh,now);
        }catch(RuntimeException e){ai.fail(token,e.toString());}finally{GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0);}
    }
    private volatile BeautyPolicy.Face mappedFace=BeautyPolicy.Face.NONE; private volatile float smoothingRadius;
    private volatile org.json.JSONObject effectSample; private volatile boolean measureRequested; private volatile long measureDeadline;
    void measureBeauty(){effectSample=null;measureDeadline=SystemClock.elapsedRealtime()+2500;measureRequested=true;requestRender();}
    private volatile String gpuError="";
    void beauty(BeautyPolicy.Settings s){effectSample=null;measureRequested=false;if(beauty.active()!=s.active()){ai.reset();mappedFace=BeautyPolicy.Face.NONE;state(s.active()?"searching":"off");}beauty=s;beautyFault=false;gpuError="";requestRender();}
    void streamSize(int w,int h){rawW=w;rawH=h;requestRender();}
    void face(BeautyPolicy.Face f,String method){face=BeautyPolicy.blend(face,f);faceMode=method;faceAt=SystemClock.elapsedRealtime();}
    boolean beautyActive(){return beauty.active();}
    boolean beautyFailed(){return beautyFault;}
    void attachEncoder(Surface target,int w,int h) throws Exception {
        AtomicReference<Throwable> failure=new AtomicReference<>();CountDownLatch done=new CountDownLatch(1);AtomicBoolean expired=new AtomicBoolean();
        queueEvent(()->{try{if(expired.get())return;encodeEnabled=false;encoder.attach(target,w,h);if(expired.get()){encoder.release();return;}encodedFrames=firstEncodedNs=lastEncodedNs=0;firstPresentationNs=lastPresentationNs=-1;processedFrames=facesSeen=encodedFaceFrames=0;quality=2;qualityWindowFrames=0;qualityWindowNs=0;gpuError="";encoderRot=-1;}catch(Throwable e){failure.set(e);encoder.release();}finally{done.countDown();}});
        requestRender();if(!done.await(4,TimeUnit.SECONDS)){expired.set(true);queueEvent(encoder::release);throw new IllegalStateException("GPU encoder timeout");}if(failure.get()!=null)throw new IllegalStateException("GPU encoder: "+failure.get(),failure.get());
    }
    void enableEncoder(long startedNs){clock.start(startedNs);encodeEnabled=true;requestRender();}
    boolean pauseEncoder(){encodeEnabled=false;CountDownLatch done=new CountDownLatch(1);queueEvent(done::countDown);requestRender();try{return done.await(2,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();return false;}}
    void detachEncoder(){encodeEnabled=false;CountDownLatch done=new CountDownLatch(1);queueEvent(()->{try{encoder.release();}finally{done.countDown();}});requestRender();try{done.await(2,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}}
    org.json.JSONObject beautyReport(){org.json.JSONObject j=new org.json.JSONObject();BeautyPolicy.Settings s=beauty;Probe.put(j,"enabled",s.active());Probe.put(j,"smooth",s.smooth());Probe.put(j,"light",s.light());Probe.put(j,"tone",s.tone());Probe.put(j,"face_mode",aiState);Probe.put(j,"camera2_face_mode",faceMode);ai.report(j);Probe.put(j,"contour_points",contourPoints);Probe.put(j,"feature_protection",featureProtection);Probe.put(j,"face_frames",facesSeen);Probe.put(j,"gpu_encoded_face_frames",encodedFaceFrames);Probe.put(j,"gpu_processed_frames",processedFrames);Probe.put(j,"gpu_encoder_frames",encodedFrames);Probe.put(j,"quality_level",quality);Probe.put(j,"gpu_error",gpuError);Probe.put(j,"beauty_policy","natural_v4");Probe.put(j,"detail_protection","automatic");BeautyPolicy.Face mf=mappedFace;Probe.put(j,"face_mapping_status",mf.valid()?"upright_ai_geometry":"no_valid_face");Probe.put(j,"face_center_x",mf.x());Probe.put(j,"face_center_y",mf.y());Probe.put(j,"face_radius_x",mf.rx());Probe.put(j,"face_radius_y",mf.ry());Probe.put(j,"smoothing_radius_px",smoothingRadius);if(effectSample!=null)Probe.put(j,"preview_effect_sample",effectSample);else if(measureRequested)Probe.put(j,"preview_effect_sample_status","pending_or_no_face");else Probe.put(j,"preview_effect_sample_status","not_requested");Probe.put(j,"pts_policy","monotonic_epoch_sensor_delta_v2");Probe.put(j,"first_presentation_ns",firstPresentationNs);Probe.put(j,"last_presentation_ns",lastPresentationNs);long first=firstEncodedNs,last=lastEncodedNs,n=encodedFrames;if(n>1&&last>first)Probe.put(j,"gpu_encoder_fps",(n-1)*1e9/(last-first));return j;}
    /** The encoder and display use the same EGL config. Prefer a recordable window config. */
    private static javax.microedition.khronos.egl.EGLConfig chooseConfig(javax.microedition.khronos.egl.EGL10 egl,javax.microedition.khronos.egl.EGLDisplay display){
        for(boolean recordable:new boolean[]{true,false}){int[] attrs=recordable?new int[]{0x3024,8,0x3023,8,0x3022,8,0x3040,4,0x3033,4,0x3142,1,0x3038}:new int[]{0x3024,8,0x3023,8,0x3022,8,0x3040,4,0x3033,4,0x3038};int[] n=new int[1];javax.microedition.khronos.egl.EGLConfig[] configs=new javax.microedition.khronos.egl.EGLConfig[1];if(egl.eglChooseConfig(display,attrs,configs,1,n)&&n[0]>0)return configs[0];}throw new IllegalStateException("No GLES2 EGL config");
    }
    private PreviewLayout.Plan plan;
    private int cachedMode=-1,cachedRotation=-1,cachedW=-1,cachedH=-1;
    private float cachedAspect=-1; private boolean cachedMini,cachedMirror;
    DualPreview(Context c,Listener l){super(c);listener=l;density=c.getResources().getDisplayMetrics().density;setEGLContextClientVersion(2);setEGLConfigChooser(DualPreview::chooseConfig);setPreserveEGLContextOnPause(true);setRenderer(this);setRenderMode(RENDERMODE_WHEN_DIRTY);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    SurfaceTexture input(){return surfacePresent?input:null;}
    void geometry(int rot,float ratio,boolean isFront){rotation=rot;sourceAspect=ratio;front=isFront;requestRender();}
    void layout(int m,boolean show){mode=m;mini=show;requestRender();}
    PreviewLayout.Plan currentPlan(int w,int h){return PreviewLayout.plan(mode,mini,w,h,sourceAspect,density);}
    void resetFrame(){ai.reset();state(beauty.active()?"searching":"off");hasFrame=false;snapshot=null;face=BeautyPolicy.Face.NONE;faceAt=0;faceMode="off";mappedFace=BeautyPolicy.Face.NONE;effectSample=null;measureRequested=false;requestRender();}
    org.json.JSONObject transformReport(){org.json.JSONObject j=new org.json.JSONObject();TransformSnapshot s=snapshot;Probe.put(j,"policy","portrait_surface_texture_authority_v1");Probe.put(j,"frame_observed",s!=null);if(s!=null){Probe.put(j,"sensor_orientation",s.sensor());Probe.put(j,"front",s.front());Probe.put(j,"texture_axes_swapped",s.swapped());Probe.put(j,"residual_rotation",s.residual());Probe.put(j,"preview_unmirror",s.unmirror());org.json.JSONArray a=new org.json.JSONArray();for(float v:s.matrix())if(Float.isFinite(v))a.put((Object)Double.valueOf(v));else a.put(org.json.JSONObject.NULL);Probe.put(j,"surface_texture_matrix",a);}return j;}
    @Override public void surfaceDestroyed(SurfaceHolder h){surfacePresent=false;listener.lost();super.surfaceDestroyed(h);}
    @Override public void surfaceCreated(SurfaceHolder h){SurfaceTexture t=input;surfacePresent=true;super.surfaceCreated(h);if(t!=null)post(()->{if(surfacePresent&&input==t)listener.available(t,null);});}
    @Override public void onSurfaceCreated(GL10 unused,EGLConfig config){
        try{program=link(BeautyGl.VERTEX,BeautyGl.RAW);rawHandles=handles(program);beautyProgram=copyProgram=rgba=fbo=fw=fh=0;encoderRot=-1;fullRot=-1;aiTex=aiFbo=aiW=aiH=0;aiPixels=null;ai.reset();plan=null;encodeEnabled=false;encoder.release();
            position=GLES20.glGetAttribLocation(program,"aPos");uv=GLES20.glGetAttribLocation(program,"aUv");transform=GLES20.glGetUniformLocation(program,"uTransform");sampler=GLES20.glGetUniformLocation(program,"uTex");int[] ids=new int[1];GLES20.glGenTextures(1,ids,0);texture=ids[0];GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);
            SurfaceTexture old=input,t=new SurfaceTexture(texture);input=t;hasFrame=false;snapshot=null;pending.set(false);t.setOnFrameAvailableListener(st->{if(st==input){pending.set(true);requestRender();}},new android.os.Handler(android.os.Looper.getMainLooper()));post(()->{if(input==t&&surfacePresent)listener.available(t,old);else if(old!=null)old.release();});
        }catch(RuntimeException e){post(()->listener.error("GPU preview: "+e.getMessage()));}
    }
    @Override public void onSurfaceChanged(GL10 unused,int w,int h){width=w;height=h;}
    @Override public void onDrawFrame(GL10 unused){
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);GLES20.glViewport(0,0,width,height);GLES20.glClearColor(.035f,.043f,.052f,1);GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        SurfaceTexture st=input;if(st==null||program==0)return;
        boolean fresh=pending.getAndSet(false);if(fresh)try{st.updateTexImage();st.getTransformMatrix(matrix);hasFrame=true;}catch(RuntimeException e){hasFrame=false;}
        if(!hasFrame)return;
        int m=mode,sensor=rotation,r=OrientationAuthority.residualRotation(sensor,matrix);boolean show=mini,isFront=front,mirror=OrientationAuthority.undoMirror(isFront,matrix);float a=sourceAspect;
        TransformSnapshot prev=snapshot;if(prev==null||prev.sensor()!=sensor||prev.front()!=isFront||!java.util.Arrays.equals(prev.matrix(),matrix)){snapshot=new TransformSnapshot(sensor,isFront,r,OrientationAuthority.axesSwapped(matrix),mirror,matrix.clone());}
        if(plan==null||cachedMode!=m||cachedRotation!=r||cachedMini!=show||cachedMirror!=mirror||cachedAspect!=a||cachedW!=width||cachedH!=height){plan=PreviewLayout.plan(m,show,width,height,a,density);mainUV=OrientationAuthority.uv(a,plan.main().w()/Math.max(1,plan.main().h()),r,mirror);miniUV=plan.mini()==null?null:OrientationAuthority.uv(a,plan.mini().w()/plan.mini().h(),r,mirror);copyMainUV=PreviewLayout.uv(a,plan.main().w()/Math.max(1,plan.main().h()),0);copyMiniUV=plan.mini()==null?null:PreviewLayout.uv(a,plan.mini().w()/plan.mini().h(),0);cachedMode=m;cachedRotation=r;cachedMini=show;cachedMirror=mirror;cachedAspect=a;cachedW=width;cachedH=height;}
        BeautyPolicy.Settings b=beauty;
        if(b.active()&&!beautyFault){try{renderBeauty(st,b,fresh,r,mirror,a,sensor);return;}catch(RuntimeException e){beautyFault=true;gpuError=e.toString();encodeEnabled=false;encoder.release();GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0);post(()->listener.error("Beauty GPU: "+e.getMessage()+" · tắt Làm đẹp để quay gốc"));return;}}
        // Original comparison and GPU failure still show the original preview.
        if(!b.active())state("off");
        if(!b.active()&&fbo!=0){int[] ids={fbo};GLES20.glDeleteFramebuffers(1,ids,0);ids[0]=rgba;GLES20.glDeleteTextures(1,ids,0);fbo=rgba=fw=fh=0;}
        bind(program,GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture,matrix);draw(plan.main(),mainUV,height);if(plan.mini()!=null)draw(plan.mini(),miniUV,height);unbind();
    }
    private void renderBeauty(SurfaceTexture st,BeautyPolicy.Settings b,boolean fresh,int residual,boolean mirror,float aspect,int sensor){
        int w=OrientationAuthority.quarterTurn(sensor)?rawH:rawW,h=OrientationAuthority.quarterTurn(sensor)?rawW:rawH;
        ensureBuffer(w,h);
        if(fullUV==null||fullRot!=residual||fullMirror!=mirror||fullAspect!=aspect){fullUV=OrientationAuthority.uv(aspect,aspect,residual,mirror);fullRot=residual;fullMirror=mirror;fullAspect=aspect;}
        long ts=st.getTimestamp();if(fresh&&ts>0&&encodeEnabled){if(qualityWindowNs==0){qualityWindowNs=ts;qualityWindowFrames=0;}qualityWindowFrames++;if(ts-qualityWindowNs>=2000000000L){quality=BeautyPolicy.lowerQuality(quality,qualityWindowFrames*1e9/(ts-qualityWindowNs));qualityWindowNs=ts;qualityWindowFrames=0;}}
        if(fresh)sampleForAi(w,h);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,fbo);bind(beautyProgram,GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture,matrix);
        OfflineFaceAnalyzer.Result detected=ai.current(SystemClock.elapsedRealtime());FaceGeometry.Shape shape=detected.shape();BeautyPolicy.Face f=shape.face();mappedFace=f;contourPoints=shape.contourPoints();featureProtection=shape.leftEye().valid()||shape.rightEye().valid()||shape.mouth().valid();state(detected.state());float radius=Math.min(12f,BeautyPolicy.radiusPx(f,w,h)*1.45f);smoothingRadius=radius;
        region(eyeL,shape.leftEye());region(eyeR,shape.rightEye());region(mouthLoc,shape.mouth());region(noseLoc,shape.nose());
        GLES20.glUniform2f(pixelLoc,radius/rawW,radius/rawH);GLES20.glUniform4f(faceLoc,f.x(),f.y(),f.rx(),f.ry());GLES20.glUniform4f(beautyLoc,b.smooth()/100f,b.light()/100f,b.tone()/100f,f.valid()?1:0);GLES20.glUniform1f(qualityLoc,quality);
        draw(new PreviewLayout.Box(0,0,w,h),fullUV,h);unbind();GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0);
        if(fresh){processedFrames++;if(f.valid())facesSeen++;}
        if(measureRequested&&!encodeEnabled&&!f.valid()&&SystemClock.elapsedRealtime()>measureDeadline){measureRequested=false;org.json.JSONObject noFace=new org.json.JSONObject();Probe.put(noFace,"bypass_reason","no_valid_face");effectSample=noFace;}
        if(measureRequested&&!encodeEnabled&&f.valid()){measureRequested=false;try{effectSample=measure(f,w,h);}catch(RuntimeException e){org.json.JSONObject report=new org.json.JSONObject();Probe.put(report,"error",e.toString());effectSample=report;}}
        // The RGBA texture is already upright and non-mirrored; crop it without reapplying camera transform.
        if(compareOriginal&&!encodeEnabled){bind(program,GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture,matrix);draw(plan.main(),mainUV,height);if(plan.mini()!=null)draw(plan.mini(),miniUV,height);unbind();}else{bind(copyProgram,GLES20.GL_TEXTURE_2D,rgba,identity);draw(plan.main(),copyMainUV,height);if(plan.mini()!=null)draw(plan.mini(),copyMiniUV,height);unbind();}
        if(fresh&&encodeEnabled&&encoder.attached()&&ts>lastEncodedNs){int rot=BeautyPolicy.rawRotation(sensor);if(encoderUV==null||encoderRot!=rot){encoderUV=PreviewLayout.uv(aspect,aspect,rot);encoderRot=rot;}try{long pts=clock.map(ts,System.nanoTime());if(pts<0)return;encoder.frame(pts,()->{GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0);bind(copyProgram,GLES20.GL_TEXTURE_2D,rgba,identity);draw(new PreviewLayout.Box(0,0,encoder.width,encoder.height),encoderUV,encoder.height);unbind();});if(encodedFrames==0){firstEncodedNs=ts;firstPresentationNs=pts;}lastEncodedNs=ts;lastPresentationNs=pts;encodedFrames++;if(f.valid())encodedFaceFrames++;}catch(RuntimeException e){if(encodeEnabled)throw e;}}
    }
    // User-triggered preview sample only, never during encoder submission. No images retained.
    private org.json.JSONObject measure(BeautyPolicy.Face f,int w,int h){
        final int n=64;int[] ids=new int[1];int tex=0,fb=0;ByteBuffer raw=ByteBuffer.allocateDirect(n*n*4),out=ByteBuffer.allocateDirect(n*n*4);
        try{GLES20.glGenTextures(1,ids,0);tex=ids[0];GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,tex);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D,0,GLES20.GL_RGBA,n,n,0,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,null);GLES20.glGenFramebuffers(1,ids,0);fb=ids[0];GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,fb);GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER,GLES20.GL_COLOR_ATTACHMENT0,GLES20.GL_TEXTURE_2D,tex,0);if(GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER)!=GLES20.GL_FRAMEBUFFER_COMPLETE)throw new IllegalStateException("sample framebuffer");
            PreviewLayout.Box box=new PreviewLayout.Box(0,0,n,n);bind(program,GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture,matrix);draw(box,fullUV,n);unbind();GLES20.glReadPixels(0,0,n,n,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,raw);bind(copyProgram,GLES20.GL_TEXTURE_2D,rgba,identity);draw(box,PreviewLayout.uv(1,1,0),n);unbind();GLES20.glReadPixels(0,0,n,n,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,out);if(GLES20.glGetError()!=GLES20.GL_NO_ERROR)throw new IllegalStateException("sample GL error");
            BeautySample.Result q=BeautySample.measure(raw,out,n,f);org.json.JSONObject j=new org.json.JSONObject();Probe.put(j,"sample_size",n);Probe.put(j,"face_mask_coverage",q.facePixels()/(double)(n*n));Probe.put(j,"skin_mask_coverage_estimate",q.facePixels()==0?0:q.skinPixels()/(double)q.facePixels());Probe.put(j,"skin_sample_count",q.skinPixels());Probe.put(j,"mean_pixel_delta_8bit",q.meanPixelDelta());Probe.put(j,"mean_skin_luma_delta_8bit",q.meanSkinLumaDelta());Probe.put(j,"new_highlight_clipping_ratio",q.highlightClippingRatio());Probe.put(j,"scope","preview_sample_only");return j;
        }finally{GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0);if(fb!=0){ids[0]=fb;GLES20.glDeleteFramebuffers(1,ids,0);}if(tex!=0){ids[0]=tex;GLES20.glDeleteTextures(1,ids,0);}}
    }
    private void ensureBuffer(int w,int h){if(beautyProgram==0){beautyProgram=link(BeautyGl.VERTEX,BeautyGl.EFFECT);beautyHandles=handles(beautyProgram);pixelLoc=GLES20.glGetUniformLocation(beautyProgram,"uPixel");faceLoc=GLES20.glGetUniformLocation(beautyProgram,"uFace");beautyLoc=GLES20.glGetUniformLocation(beautyProgram,"uBeauty");qualityLoc=GLES20.glGetUniformLocation(beautyProgram,"uQuality");eyeL=GLES20.glGetUniformLocation(beautyProgram,"uEyeL");eyeR=GLES20.glGetUniformLocation(beautyProgram,"uEyeR");mouthLoc=GLES20.glGetUniformLocation(beautyProgram,"uMouth");noseLoc=GLES20.glGetUniformLocation(beautyProgram,"uNose");}if(copyProgram==0){copyProgram=link(BeautyGl.VERTEX,BeautyGl.COPY);copyHandles=handles(copyProgram);}if(fbo!=0&&fw==w&&fh==h)return;int[] ids=new int[1];if(fbo!=0){ids[0]=fbo;GLES20.glDeleteFramebuffers(1,ids,0);ids[0]=rgba;GLES20.glDeleteTextures(1,ids,0);}GLES20.glGenTextures(1,ids,0);rgba=ids[0];GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,rgba);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D,0,GLES20.GL_RGBA,w,h,0,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,null);GLES20.glGenFramebuffers(1,ids,0);fbo=ids[0];GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,fbo);GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER,GLES20.GL_COLOR_ATTACHMENT0,GLES20.GL_TEXTURE_2D,rgba,0);int state=GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER,0);if(state!=GLES20.GL_FRAMEBUFFER_COMPLETE)throw new IllegalStateException("Beauty framebuffer "+state);fw=w;fh=h;}
    private static int[] handles(int p){return new int[]{GLES20.glGetAttribLocation(p,"aPos"),GLES20.glGetAttribLocation(p,"aUv"),GLES20.glGetUniformLocation(p,"uTransform"),GLES20.glGetUniformLocation(p,"uTex")};}
    private void bind(int p,int target,int tex,float[] mat){int[] h=p==program?rawHandles:p==beautyProgram?beautyHandles:copyHandles;position=h[0];uv=h[1];transform=h[2];sampler=h[3];GLES20.glUseProgram(p);GLES20.glActiveTexture(GLES20.GL_TEXTURE0);GLES20.glBindTexture(target,tex);GLES20.glUniform1i(sampler,0);GLES20.glUniformMatrix4fv(transform,1,false,mat,0);vertices.position(0);GLES20.glEnableVertexAttribArray(position);GLES20.glEnableVertexAttribArray(uv);GLES20.glVertexAttribPointer(position,2,GLES20.GL_FLOAT,false,0,vertices);}
    private void unbind(){GLES20.glDisableVertexAttribArray(position);GLES20.glDisableVertexAttribArray(uv);}
    private void draw(PreviewLayout.Box b,float[] coords,int viewH){if(b.w()<1||b.h()<1)return;GLES20.glViewport(Math.round(b.x()),viewH-Math.round(b.y()+b.h()),Math.round(b.w()),Math.round(b.h()));texCoords.clear();texCoords.put(coords).position(0);GLES20.glVertexAttribPointer(uv,2,GLES20.GL_FLOAT,false,0,texCoords);GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4);}
    private static FloatBuffer buffer(float[] a){FloatBuffer f=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();f.put(a).position(0);return f;}
    private static int shader(int type,String s){int sh=GLES20.glCreateShader(type);GLES20.glShaderSource(sh,s);GLES20.glCompileShader(sh);int[] ok=new int[1];GLES20.glGetShaderiv(sh,GLES20.GL_COMPILE_STATUS,ok,0);if(ok[0]==0){String err=GLES20.glGetShaderInfoLog(sh);GLES20.glDeleteShader(sh);throw new IllegalStateException(err);}return sh;}
    private static int link(String v,String f){int a=shader(GLES20.GL_VERTEX_SHADER,v),b=shader(GLES20.GL_FRAGMENT_SHADER,f),p=GLES20.glCreateProgram();GLES20.glAttachShader(p,a);GLES20.glAttachShader(p,b);GLES20.glLinkProgram(p);GLES20.glDeleteShader(a);GLES20.glDeleteShader(b);int[] ok=new int[1];GLES20.glGetProgramiv(p,GLES20.GL_LINK_STATUS,ok,0);if(ok[0]==0)throw new IllegalStateException(GLES20.glGetProgramInfoLog(p));return p;}
    void dispose(){ai.close();SurfaceTexture t=input;input=null;if(t!=null){t.setOnFrameAvailableListener(null);t.release();}}
}
