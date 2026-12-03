package com.dualvlog.diagnostics;

/** Immutable settings and geometry; no Android dependencies. Values are UI strengths, not physical percentages. */
final class BeautyPolicy {
    record Settings(boolean enabled,int smooth,int light,int tone,int detail) {
        Settings(boolean enabled,int smooth,int light,int tone){this(enabled,smooth,light,tone,70);}
        Settings {smooth=clamp(smooth);light=clamp(light);tone=clamp(tone);detail=clamp(detail); }
        boolean active(){return enabled&&(smooth>0||light>0||tone>0);}
    }
    static int clamp(int n){return Math.max(0,Math.min(100,n));}
    static final Settings OFF=new Settings(false,25,12,10,70);
    static Settings preset(int i){return switch(i){case 0->OFF;case 2->new Settings(true,35,18,15,75);case 3->new Settings(true,20,8,10,85);case 4->new Settings(true,30,25,12,75);default->new Settings(true,25,12,10,70);};}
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
    static Face blend(Face prev,Face next){if(!next.valid()||!prev.valid())return next;float a=.4f;return new Face(prev.x()+(next.x()-prev.x())*a,prev.y()+(next.y()-prev.y())*a,prev.rx()+(next.rx()-prev.rx())*a,prev.ry()+(next.ry()-prev.ry())*a,true);}
    static int rawRotation(int sensor){return OrientationAuthority.normalize(-sensor);}
    static int lowerQuality(int level,double fps){return fps>0&&fps<27?Math.max(1,level-1):level;}
}
