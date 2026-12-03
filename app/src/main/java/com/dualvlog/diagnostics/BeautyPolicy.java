package com.dualvlog.diagnostics;

/** Immutable settings and geometry; no Android dependencies. Values are UI strengths, not physical percentages. */
final class BeautyPolicy {
    record Settings(boolean enabled,int smooth,int light,int tone,int detail) {
        Settings(boolean enabled,int smooth,int light,int tone){this(enabled,smooth,light,tone,70);}
        Settings {smooth=clamp(smooth);light=clamp(light);tone=clamp(tone);detail=clamp(detail); }
        boolean active(){return enabled&&(smooth>0||light>0||tone>0);}
    }
    static int clamp(int n){return Math.max(0,Math.min(100,n));}
    static final Settings OFF=new Settings(false,30,25,20,70);
    static Settings preset(int i){return switch(i){case 0->OFF;case 2->new Settings(true,50,40,30,70);case 3->new Settings(true,35,15,25,70);case 4->new Settings(true,40,60,35,70);default->new Settings(true,30,25,20,70);};}
    record Face(float x,float y,float rx,float ry,boolean valid) {
        static final Face NONE=new Face(.5f,.5f,.1f,.1f,false);
        static final Face CENTER=new Face(.5f,.56f,.29f,.37f,true);
    }
    /** Raw sensor coordinates normalized within the stream crop (top-left origin), to upright GL coordinates. */
    static Face face(float x,float y,float w,float h,int sensor){
        if(!Float.isFinite(x+y+w+h)||w<=0||h<=0)return Face.NONE;
        float cx=x+w/2,cy=y+h/2,rx=w*.60f,ry=h*.60f;
        return switch(OrientationAuthority.normalize(sensor)){
            case 90->new Face(1-cy,1-cx,ry,rx,true);
            case 270->new Face(cy,cx,ry,rx,true);
            case 180->new Face(1-cx,cy,rx,ry,true);
            default->new Face(cx,1-cy,rx,ry,true);
        };
    }
    // Invert the exact full-frame sampling affine transform, including front mirror and HAL crop.
    // Input raw rectangle uses normalized camera stream coordinates (top-left).
    static Face mapRaw(Face raw,float[] uv,float[] m){
        if(!raw.valid())return Face.NONE;
        float u0=uv[0],v0=uv[1],ux=uv[2]-u0,vx=uv[3]-v0,uy=uv[4]-u0,vy=uv[5]-v0;
        float a=m[0]*ux+m[4]*vx,b=m[0]*uy+m[4]*vy,c=m[1]*ux+m[5]*vx,d=m[1]*uy+m[5]*vy;
        float ox=m[0]*u0+m[4]*v0+m[12],oy=m[1]*u0+m[5]*v0+m[13],det=a*d-b*c;
        if(!Float.isFinite(det)||Math.abs(det)<.00001f)return Face.NONE;
        float x=(d*(raw.x()-ox)-b*(raw.y()-oy))/det,y=(-c*(raw.x()-ox)+a*(raw.y()-oy))/det;
        float rx=(Math.abs(d)*raw.rx()+Math.abs(b)*raw.ry())/Math.abs(det),ry=(Math.abs(c)*raw.rx()+Math.abs(a)*raw.ry())/Math.abs(det);
        if(!Float.isFinite(x+y+rx+ry)||rx<=0||ry<=0||x+rx<0||x-rx>1||y+ry<0||y-ry>1)return Face.NONE;
        return new Face(x,y,rx,ry,true);
    }
    static Face rawFace(float x,float y,float w,float h){if(!Float.isFinite(x+y+w+h)||w<=0||h<=0)return Face.NONE;return new Face(x+w/2,y+h/2,w*.56f,h*.56f,true);}
    static float radiusPx(Face f,int uprightW,int uprightH){return Math.max(2.5f,Math.min(8f,Math.min(f.rx()*uprightW,f.ry()*uprightH)*.035f));}
    static Face blend(Face prev,Face next){if(!next.valid()||!prev.valid())return next;float a=.4f;return new Face(prev.x()+(next.x()-prev.x())*a,prev.y()+(next.y()-prev.y())*a,prev.rx()+(next.rx()-prev.rx())*a,prev.ry()+(next.ry()-prev.ry())*a,true);}
    static int rawRotation(int sensor){return OrientationAuthority.normalize(-sensor);}
    static int lowerQuality(int level,double fps){return fps>0&&fps<27?Math.max(1,level-1):level;}
}
