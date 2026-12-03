package com.dualvlog.diagnostics;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.opengl.*;
import android.view.SurfaceHolder;
import java.nio.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** One camera SurfaceTexture, one external OES texture, two GPU viewports. No bitmap readback. */
final class DualPreview extends GLSurfaceView implements GLSurfaceView.Renderer {
    interface Listener { void available(SurfaceTexture t,SurfaceTexture old); void lost(); void error(String s); }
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
    private VlogGl.Uniforms filterUniforms;
    private volatile VlogFilterPolicy.Settings liveFilter=VlogFilterPolicy.ORIGINAL;
    private volatile boolean compareOriginal,filterAvailable,liveEnabled=true;
    private volatile String filterError="",sampleStatus="not_requested";
    private volatile long filteredFrames;
    private volatile VlogPixelMetrics.Result pixelMetrics;
    private volatile String sampleFilter="";
    private final AtomicBoolean sampleRequested=new AtomicBoolean();
    private volatile float[] filterStep=VlogFilterPolicy.step(1280,960);
    private VlogFilterPolicy.Settings boundFilter;
    private float[] boundParams=VlogFilterPolicy.parameters(VlogFilterPolicy.ORIGINAL);
    void filter(VlogFilterPolicy.Settings s){liveFilter=s;requestRender();}
    void compare(boolean original){compareOriginal=original;requestRender();}
    void liveEnabled(boolean enabled){liveEnabled=enabled;requestRender();}
    void requestEffectSample(){sampleStatus="pending";pixelMetrics=null;sampleFilter="";sampleRequested.set(true);requestRender();}
    void cancelEffectSample(){sampleRequested.set(false);if("pending".equals(sampleStatus))sampleStatus="cancelled";}
    org.json.JSONObject filterReport(){org.json.JSONObject j=new org.json.JSONObject();Probe.put(j,"filter_selected",liveFilter.key());Probe.put(j,"filter_shader_active",filterAvailable);Probe.put(j,"filter_processed_frames_lifetime",filteredFrames);Probe.put(j,"filter_bypass_reason",!filterAvailable?"shader_unavailable":!liveEnabled?"preview_disabled":compareOriginal?"compare_original":!liveFilter.active()?"original_selected":"none");Probe.put(j,"filter_error",filterError);Probe.put(j,"sample_filter",sampleFilter);Probe.put(j,"pixel_sample_status",sampleStatus);VlogColorEffect.addMetrics(j,pixelMetrics);return j;}
    private final float[] matrix=new float[16];
    private final FloatBuffer vertices=buffer(new float[]{-1,-1,1,-1,-1,1,1,1});
    private final FloatBuffer texCoords=buffer(new float[8]);
    private float[] mainUV,miniUV;
    private PreviewLayout.Plan plan;
    private int cachedMode=-1,cachedRotation=-1,cachedW=-1,cachedH=-1;
    private float cachedAspect=-1; private boolean cachedMini,cachedMirror;
    DualPreview(Context c,Listener l){super(c);listener=l;density=c.getResources().getDisplayMetrics().density;setEGLContextClientVersion(2);setPreserveEGLContextOnPause(true);setRenderer(this);setRenderMode(RENDERMODE_WHEN_DIRTY);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    SurfaceTexture input(){return surfacePresent?input:null;}
    void geometry(int rot,float ratio,boolean isFront,int bufferW,int bufferH){rotation=rot;sourceAspect=ratio;front=isFront;filterStep=VlogFilterPolicy.step(bufferW,bufferH);requestRender();}
    void layout(int m,boolean show){mode=m;mini=show;requestRender();}
    PreviewLayout.Plan currentPlan(int w,int h){return PreviewLayout.plan(mode,mini,w,h,sourceAspect,density);}
    void resetFrame(){hasFrame=false;snapshot=null;cancelEffectSample();pixelMetrics=null;sampleFilter="";sampleStatus="not_requested";requestRender();}
    org.json.JSONObject transformReport(){org.json.JSONObject j=new org.json.JSONObject();TransformSnapshot s=snapshot;Probe.put(j,"policy","portrait_surface_texture_authority_v1");Probe.put(j,"frame_observed",s!=null);if(s!=null){Probe.put(j,"sensor_orientation",s.sensor());Probe.put(j,"front",s.front());Probe.put(j,"texture_axes_swapped",s.swapped());Probe.put(j,"residual_rotation",s.residual());Probe.put(j,"preview_unmirror",s.unmirror());org.json.JSONArray a=new org.json.JSONArray();for(float v:s.matrix())if(Float.isFinite(v))a.put((Object)Double.valueOf(v));else a.put(org.json.JSONObject.NULL);Probe.put(j,"surface_texture_matrix",a);}return j;}
    @Override public void surfaceDestroyed(SurfaceHolder h){surfacePresent=false;listener.lost();super.surfaceDestroyed(h);}
    @Override public void surfaceCreated(SurfaceHolder h){SurfaceTexture t=input;surfacePresent=true;super.surfaceCreated(h);if(t!=null)post(()->{if(surfacePresent&&input==t)listener.available(t,null);});}
    @Override public void onSurfaceCreated(GL10 unused,EGLConfig config){
        try{filterAvailable=false;filterUniforms=null;filterError="";program=0;
            try{program=VlogGl.link(VlogShader.VERTEX,VlogShader.fragment(true));filterUniforms=new VlogGl.Uniforms(program);filterAvailable=true;}catch(RuntimeException e){filterError=e.toString();program=VlogGl.link(VlogShader.VERTEX,VlogShader.ORIGINAL_OES);}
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
        if(plan==null||cachedMode!=m||cachedRotation!=r||cachedMini!=show||cachedMirror!=mirror||cachedAspect!=a||cachedW!=width||cachedH!=height){plan=PreviewLayout.plan(m,show,width,height,a,density);mainUV=OrientationAuthority.uv(a,plan.main().w()/Math.max(1,plan.main().h()),r,mirror);miniUV=plan.mini()==null?null:OrientationAuthority.uv(a,plan.mini().w()/plan.mini().h(),r,mirror);cachedMode=m;cachedRotation=r;cachedMini=show;cachedMirror=mirror;cachedAspect=a;cachedW=width;cachedH=height;}
        GLES20.glUseProgram(program);GLES20.glActiveTexture(GLES20.GL_TEXTURE0);GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture);GLES20.glUniform1i(sampler,0);GLES20.glUniformMatrix4fv(transform,1,false,matrix,0);vertices.position(0);GLES20.glEnableVertexAttribArray(position);GLES20.glEnableVertexAttribArray(uv);GLES20.glVertexAttribPointer(position,2,GLES20.GL_FLOAT,false,0,vertices);VlogFilterPolicy.Settings chosen=liveFilter;if(!chosen.equals(boundFilter)){boundFilter=chosen;boundParams=VlogFilterPolicy.parameters(chosen);}float intensity=compareOriginal||!liveEnabled?0:VlogFilterPolicy.strength(chosen);float[] px=filterStep;
        boolean measure=sampleRequested.getAndSet(false);java.nio.ByteBuffer before=null;PreviewLayout.Box main=plan.main();int sx=Math.round(main.x()+main.w()/2)-16,sy=height-Math.round(main.y()+main.h()/2)-16;
        if(measure){sampleFilter=chosen.key();if(!filterAvailable||intensity<=0){sampleStatus="filter_inactive";}else if(main.w()<32||main.h()<32){sampleStatus="viewport_too_small";}else{try{filterUniforms.set(boundParams,0,px);draw(main,mainUV);before=VlogGl.sample(sx,sy,32,32);}catch(RuntimeException ex){sampleStatus="readback_failed";}}}
        if(filterAvailable)filterUniforms.set(boundParams,intensity,px);draw(main,mainUV);
        if(before!=null){try{pixelMetrics=VlogPixelMetrics.compare(before,VlogGl.sample(sx,sy,32,32),1024);sampleStatus="same_input_shader_output";}catch(RuntimeException ex){sampleStatus="readback_failed";}}
        if(fresh&&filterAvailable&&intensity>0)filteredFrames++;
        if(plan.mini()!=null)draw(plan.mini(),miniUV);GLES20.glDisableVertexAttribArray(position);GLES20.glDisableVertexAttribArray(uv);
    }
    private void draw(PreviewLayout.Box b,float[] coords){if(b.w()<1||b.h()<1)return;GLES20.glViewport(Math.round(b.x()),height-Math.round(b.y()+b.h()),Math.round(b.w()),Math.round(b.h()));texCoords.clear();texCoords.put(coords).position(0);GLES20.glVertexAttribPointer(uv,2,GLES20.GL_FLOAT,false,0,texCoords);GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4);}
    private static FloatBuffer buffer(float[] a){FloatBuffer f=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();f.put(a).position(0);return f;}
    void dispose(){SurfaceTexture t=input;input=null;if(t!=null){t.setOnFrameAvailableListener(null);t.release();}}
}
