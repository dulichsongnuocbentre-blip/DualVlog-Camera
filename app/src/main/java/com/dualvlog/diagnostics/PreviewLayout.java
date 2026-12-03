package com.dualvlog.diagnostics;

/** Geometry shared by GL rendering, guide labels and touch hit testing. Coordinates: top-left. */
final class PreviewLayout {
    static final int PORTRAIT=0, LANDSCAPE=1, GUIDES=2;
    record Box(float x,float y,float w,float h) {
        boolean contains(float px,float py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
    }
    record Plan(Box main,Box mini,Box portraitGuide,Box landscapeGuide) {}
    static Box fit(float w,float h,float aspect){float a=Math.min(w,h*aspect),b=a/aspect;return new Box((w-a)/2,(h-b)/2,a,b);}
    static Plan plan(int mode,boolean show,float w,float h,float sourceAspect,float density){
        if(w<=0||h<=0||sourceAspect<=0)return new Plan(new Box(0,0,0,0),null,null,null);
        Box main=fit(w,h,mode==GUIDES?sourceAspect:mode==PORTRAIT?9f/16:16f/9);
        Box mini=null,pg=null,lg=null;
        if(mode==GUIDES){pg=within(main,9f/16);lg=within(main,16f/9);}
        else if(show){float r=mode==PORTRAIT?16f/9:9f/16;float margin=8*density;float mw=Math.min(w*.36f,136*density);float mh=mw/r;float maxH=Math.max(1,Math.min(h*.35f,176*density));if(mh>maxH){mh=maxH;mw=mh*r;}mini=new Box(margin,margin,mw,mh);}
        return new Plan(main,mini,pg,lg);
    }
    static Box within(Box b,float aspect){Box f=fit(b.w,b.h,aspect);return new Box(b.x+f.x,b.y+f.y,f.w,f.h);}
    static int swap(int mode){return mode==PORTRAIT?LANDSCAPE:PORTRAIT;}
    /** UV coordinates in original buffer for an upright center crop. Vertices BL, BR, TL, TR. */
    static float[] uv(float sourceAspect,float targetAspect,int clockwise){return uv(sourceAspect,targetAspect,clockwise,false);}
    static float[] uv(float sourceAspect,float targetAspect,int clockwise,boolean mirror){
        float sx=Math.min(1,targetAspect/sourceAspect),sy=Math.min(1,sourceAspect/targetAspect);
        float[] result=new float[8];
        for(int i=0;i<4;i++){float x=.5f+((i%2)-.5f)*sx,y=.5f+((i/2)-.5f)*sy;if(mirror)x=1-x;float u=x,v=y;
            switch(clockwise){case 90:u=1-y;v=x;break;case 180:u=1-x;v=1-y;break;case 270:u=y;v=1-x;break;default:break;}
            result[i*2]=u;result[i*2+1]=v;
        }return result;
    }
}
