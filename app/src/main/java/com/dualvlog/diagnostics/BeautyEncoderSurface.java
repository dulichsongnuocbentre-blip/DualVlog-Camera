package com.dualvlog.diagnostics;

import android.opengl.EGL14;
import android.opengl.EGLExt;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.view.Surface;

/** GL-thread only. Encoder window belongs to the same EGL context as the preview. */
final class BeautyEncoderSurface {
    private EGLDisplay display; private EGLContext context; private EGLSurface window;
    int width,height;
    void attach(Surface target,int w,int h){
        release();display=EGL14.eglGetCurrentDisplay();context=EGL14.eglGetCurrentContext();
        if(display==EGL14.EGL_NO_DISPLAY||context==EGL14.EGL_NO_CONTEXT)throw new IllegalStateException("Không có EGL context");
        int[] id=new int[1],count=new int[1];if(!EGL14.eglQueryContext(display,context,EGL14.EGL_CONFIG_ID,id,0))throw error("EGL config id");
        EGLConfig[] configs=new EGLConfig[1];if(!EGL14.eglChooseConfig(display,new int[]{EGL14.EGL_CONFIG_ID,id[0],EGL14.EGL_NONE},0,configs,0,1,count,0)||count[0]==0)throw error("EGL config");
        window=EGL14.eglCreateWindowSurface(display,configs[0],target,new int[]{EGL14.EGL_NONE},0);
        if(window==null||window==EGL14.EGL_NO_SURFACE)throw error("EGL encoder surface");width=w;height=h;
    }
    boolean attached(){return window!=null&&window!=EGL14.EGL_NO_SURFACE;}
    void frame(long timestamp,Runnable draw){
        EGLSurface oldDraw=EGL14.eglGetCurrentSurface(EGL14.EGL_DRAW),oldRead=EGL14.eglGetCurrentSurface(EGL14.EGL_READ);
        if(!EGL14.eglMakeCurrent(display,window,window,context))throw error("EGL make encoder current");
        try{draw.run();if(!EGLExt.eglPresentationTimeANDROID(display,window,timestamp))throw error("Encoder PTS");if(!EGL14.eglSwapBuffers(display,window))throw error("Encoder swap");}
        finally{if(!EGL14.eglMakeCurrent(display,oldDraw,oldRead,context))throw error("EGL restore preview");}
    }
    void release(){if(attached())EGL14.eglDestroySurface(display,window);window=null;}
    private static IllegalStateException error(String s){return new IllegalStateException(s+" 0x"+Integer.toHexString(EGL14.eglGetError()));}
}
