package com.dualvlog.diagnostics;
import android.opengl.GLES20;
import java.nio.*;
/** Minimal GL binding used by both pipelines, no additional texture passes in normal rendering. */
final class VlogGl {
    private VlogGl(){}
    static final float[] IDENTITY={1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1};
    static FloatBuffer buffer(float[] a){FloatBuffer f=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();f.put(a).position(0);return f;}
    private static int shader(int type,String source){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,source);GLES20.glCompileShader(s);int[] ok={0};GLES20.glGetShaderiv(s,GLES20.GL_COMPILE_STATUS,ok,0);if(ok[0]==0){String msg=GLES20.glGetShaderInfoLog(s);GLES20.glDeleteShader(s);throw new IllegalStateException(msg);}return s;}
    static int link(String v,String f){int a=shader(GLES20.GL_VERTEX_SHADER,v),b=0,p=0;try{b=shader(GLES20.GL_FRAGMENT_SHADER,f);p=GLES20.glCreateProgram();GLES20.glAttachShader(p,a);GLES20.glAttachShader(p,b);GLES20.glLinkProgram(p);int[] ok={0};GLES20.glGetProgramiv(p,GLES20.GL_LINK_STATUS,ok,0);if(ok[0]==0)throw new IllegalStateException(GLES20.glGetProgramInfoLog(p));return p;}catch(RuntimeException ex){if(p!=0)GLES20.glDeleteProgram(p);throw ex;}finally{GLES20.glDeleteShader(a);if(b!=0)GLES20.glDeleteShader(b);}}
    static final class Uniforms {
        final int color,detail,step,strength;
        Uniforms(int p){color=GLES20.glGetUniformLocation(p,"uColor");detail=GLES20.glGetUniformLocation(p,"uDetail");step=GLES20.glGetUniformLocation(p,"uStep");strength=GLES20.glGetUniformLocation(p,"uStrength");}
        void set(float[] params,float intensity,float[] px){GLES20.glUniform4f(color,params[0],params[1],params[2],params[3]);GLES20.glUniform2f(detail,params[4],params[5]);GLES20.glUniform2f(step,px[0],px[1]);GLES20.glUniform1f(strength,intensity);}
    }
    static void check(){int e=GLES20.glGetError();if(e!=GLES20.GL_NO_ERROR)throw new IllegalStateException("GL error 0x"+Integer.toHexString(e));}
    static ByteBuffer sample(int x,int y,int w,int h){ByteBuffer b=ByteBuffer.allocateDirect(w*h*4);GLES20.glReadPixels(x,y,w,h,GLES20.GL_RGBA,GLES20.GL_UNSIGNED_BYTE,b);check();return b;}
}
