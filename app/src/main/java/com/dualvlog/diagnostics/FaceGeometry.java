package com.dualvlog.diagnostics;

/** Coordinates belong to the upright, unmirrored GPU image, origin bottom left. */
final class FaceGeometry {
    static final long MAX_AGE_MS=800, MISS_HOLD_MS=300;
    record Region(float x,float y,float rx,float ry) {
        static final Region NONE=new Region(-2,-2,.01f,.01f);
        boolean valid(){return x>=0&&x<=1&&y>=0&&y<=1&&rx>0&&ry>0;}
    }
    record Shape(BeautyPolicy.Face face,Region leftEye,Region rightEye,Region mouth,Region nose,int contourPoints) {
        static final Shape NONE=new Shape(BeautyPolicy.Face.NONE,Region.NONE,Region.NONE,Region.NONE,Region.NONE,0);
    }
    static Region bounds(float left,float top,float right,float bottom,int w,int h,float expandX,float expandY){
        if(w<=0||h<=0||!Float.isFinite(left+top+right+bottom)||right<=left||bottom<=top)return Region.NONE;
        float x=(left+right)*.5f/w,y=1-(top+bottom)*.5f/h;
        if(x<0||x>1||y<0||y>1)return Region.NONE;
        return new Region(x,y,Math.max(.008f,(right-left)*.5f/w*expandX),Math.max(.008f,(bottom-top)*.5f/h*expandY));
    }
    static BeautyPolicy.Face face(Region r){return r.valid()?new BeautyPolicy.Face(r.x(),r.y(),r.rx(),r.ry(),true):BeautyPolicy.Face.NONE;}
    static Region mix(Region a,Region b){if(!a.valid()||!b.valid())return b;return new Region(a.x()+.65f*(b.x()-a.x()),a.y()+.65f*(b.y()-a.y()),a.rx()+.65f*(b.rx()-a.rx()),a.ry()+.65f*(b.ry()-a.ry()));}
    static Shape blend(Shape a,Shape b){if(!a.face().valid()||!b.face().valid()||Math.abs(a.face().x()-b.face().x())>.18f||Math.abs(a.face().y()-b.face().y())>.18f)return b;var x=a.face();var y=b.face();return new Shape(new BeautyPolicy.Face(x.x()+.65f*(y.x()-x.x()),x.y()+.65f*(y.y()-x.y()),x.rx()+.65f*(y.rx()-x.rx()),x.ry()+.65f*(y.ry()-x.ry()),true),mix(a.leftEye(),b.leftEye()),mix(a.rightEye(),b.rightEye()),mix(a.mouth(),b.mouth()),mix(a.nose(),b.nose()),b.contourPoints());}
    static boolean fresh(long now,long captured){return captured>=0&&now>=captured&&now-captured<=MAX_AGE_MS;}
    static int argb(byte r,byte g,byte b){return 0xff000000|((r&255)<<16)|((g&255)<<8)|(b&255);}
}
