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
    private final float[] matrix=new float[16];
    private final FloatBuffer vertices=buffer(new float[]{-1,-1,1,-1,-1,1,1,1});
    private final FloatBuffer texCoords=buffer(new float[8]);
    private float[] mainUV,miniUV;
    private PreviewLayout.Plan plan;
    private int cachedMode=-1,cachedRotation=-1,cachedW=-1,cachedH=-1;
    private float cachedAspect=-1; private boolean cachedMini,cachedMirror;
    DualPreview(Context c,Listener l){super(c);listener=l;density=c.getResources().getDisplayMetrics().density;setEGLContextClientVersion(2);setPreserveEGLContextOnPause(true);setRenderer(this);setRenderMode(RENDERMODE_WHEN_DIRTY);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    SurfaceTexture input(){return surfacePresent?input:null;}
    void geometry(int rot,float ratio,boolean isFront){rotation=rot;sourceAspect=ratio;front=isFront;requestRender();}
    void layout(int m,boolean show){mode=m;mini=show;requestRender();}
    PreviewLayout.Plan currentPlan(int w,int h){return PreviewLayout.plan(mode,mini,w,h,sourceAspect,density);}
    void resetFrame(){hasFrame=false;snapshot=null;requestRender();}
    org.json.JSONObject transformReport(){org.json.JSONObject j=new org.json.JSONObject();TransformSnapshot s=snapshot;Probe.put(j,"policy","portrait_surface_texture_authority_v1");Probe.put(j,"frame_observed",s!=null);if(s!=null){Probe.put(j,"sensor_orientation",s.sensor());Probe.put(j,"front",s.front());Probe.put(j,"texture_axes_swapped",s.swapped());Probe.put(j,"residual_rotation",s.residual());Probe.put(j,"preview_unmirror",s.unmirror());org.json.JSONArray a=new org.json.JSONArray();for(float v:s.matrix())if(Float.isFinite(v))a.put((Object)Double.valueOf(v));else a.put(org.json.JSONObject.NULL);Probe.put(j,"surface_texture_matrix",a);}return j;}
    @Override public void surfaceDestroyed(SurfaceHolder h){surfacePresent=false;listener.lost();super.surfaceDestroyed(h);}
    @Override public void surfaceCreated(SurfaceHolder h){SurfaceTexture t=input;surfacePresent=true;super.surfaceCreated(h);if(t!=null)post(()->{if(surfacePresent&&input==t)listener.available(t,null);});}
    @Override public void onSurfaceCreated(GL10 unused,EGLConfig config){
        try{program=link("attribute vec2 aPos;attribute vec2 aUv;uniform mat4 uTransform;varying vec2 vUv;void main(){gl_Position=vec4(aPos,0.,1.);vUv=(uTransform*vec4(aUv,0.,1.)).xy;}","#extension GL_OES_EGL_image_external : require\nprecision mediump float;varying vec2 vUv;uniform samplerExternalOES uTex;void main(){gl_FragColor=texture2D(uTex,vUv);}");
            position=GLES20.glGetAttribLocation(program,"aPos");uv=GLES20.glGetAttribLocation(program,"aUv");transform=GLES20.glGetUniformLocation(program,"uTransform");sampler=GLES20.glGetUniformLocation(program,"uTex");int[] ids=new int[1];GLES20.glGenTextures(1,ids,0);texture=ids[0];GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);
            SurfaceTexture old=input,t=new SurfaceTexture(texture);input=t;hasFrame=false;snapshot=null;pending.set(false);t.setOnFrameAvailableListener(st->{if(st==input){pending.set(true);requestRender();}},new android.os.Handler(android.os.Looper.getMainLooper()));post(()->{if(input==t&&surfacePresent)listener.available(t,old);else if(old!=null)old.release();});
        }catch(RuntimeException e){post(()->listener.error("GPU preview: "+e.getMessage()));}
    }
    @Override public void onSurfaceChanged(GL10 unused,int w,int h){width=w;height=h;}
    @Override public void onDrawFrame(GL10 unused){
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);GLES20.glViewport(0,0,width,height);GLES20.glClearColor(.035f,.043f,.052f,1);GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        SurfaceTexture st=input;if(st==null||program==0)return;
        if(pending.getAndSet(false))try{st.updateTexImage();st.getTransformMatrix(matrix);hasFrame=true;}catch(RuntimeException e){hasFrame=false;}
        if(!hasFrame)return;
        int m=mode,sensor=rotation,r=OrientationAuthority.residualRotation(sensor,matrix);boolean show=mini,isFront=front,mirror=OrientationAuthority.undoMirror(isFront,matrix);float a=sourceAspect;
        TransformSnapshot prev=snapshot;if(prev==null||prev.sensor()!=sensor||prev.front()!=isFront||!java.util.Arrays.equals(prev.matrix(),matrix)){snapshot=new TransformSnapshot(sensor,isFront,r,OrientationAuthority.axesSwapped(matrix),mirror,matrix.clone());}
        if(plan==null||cachedMode!=m||cachedRotation!=r||cachedMini!=show||cachedMirror!=mirror||cachedAspect!=a||cachedW!=width||cachedH!=height){plan=PreviewLayout.plan(m,show,width,height,a,density);mainUV=OrientationAuthority.uv(a,plan.main().w()/Math.max(1,plan.main().h()),r,mirror);miniUV=plan.mini()==null?null:OrientationAuthority.uv(a,plan.mini().w()/plan.mini().h(),r,mirror);cachedMode=m;cachedRotation=r;cachedMini=show;cachedMirror=mirror;cachedAspect=a;cachedW=width;cachedH=height;}
        GLES20.glUseProgram(program);GLES20.glActiveTexture(GLES20.GL_TEXTURE0);GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,texture);GLES20.glUniform1i(sampler,0);GLES20.glUniformMatrix4fv(transform,1,false,matrix,0);vertices.position(0);GLES20.glEnableVertexAttribArray(position);GLES20.glEnableVertexAttribArray(uv);GLES20.glVertexAttribPointer(position,2,GLES20.GL_FLOAT,false,0,vertices);draw(plan.main(),mainUV);if(plan.mini()!=null)draw(plan.mini(),miniUV);GLES20.glDisableVertexAttribArray(position);GLES20.glDisableVertexAttribArray(uv);
    }
    private void draw(PreviewLayout.Box b,float[] coords){if(b.w()<1||b.h()<1)return;GLES20.glViewport(Math.round(b.x()),height-Math.round(b.y()+b.h()),Math.round(b.w()),Math.round(b.h()));texCoords.clear();texCoords.put(coords).position(0);GLES20.glVertexAttribPointer(uv,2,GLES20.GL_FLOAT,false,0,texCoords);GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4);}
    private static FloatBuffer buffer(float[] a){FloatBuffer f=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();f.put(a).position(0);return f;}
    private static int shader(int type,String s){int sh=GLES20.glCreateShader(type);GLES20.glShaderSource(sh,s);GLES20.glCompileShader(sh);int[] ok=new int[1];GLES20.glGetShaderiv(sh,GLES20.GL_COMPILE_STATUS,ok,0);if(ok[0]==0){String err=GLES20.glGetShaderInfoLog(sh);GLES20.glDeleteShader(sh);throw new IllegalStateException(err);}return sh;}
    private static int link(String v,String f){int a=shader(GLES20.GL_VERTEX_SHADER,v),b=shader(GLES20.GL_FRAGMENT_SHADER,f),p=GLES20.glCreateProgram();GLES20.glAttachShader(p,a);GLES20.glAttachShader(p,b);GLES20.glLinkProgram(p);GLES20.glDeleteShader(a);GLES20.glDeleteShader(b);int[] ok=new int[1];GLES20.glGetProgramiv(p,GLES20.GL_LINK_STATUS,ok,0);if(ok[0]==0)throw new IllegalStateException(GLES20.glGetProgramInfoLog(p));return p;}
    void dispose(){SurfaceTexture t=input;input=null;if(t!=null){t.setOnFrameAvailableListener(null);t.release();}}
}
