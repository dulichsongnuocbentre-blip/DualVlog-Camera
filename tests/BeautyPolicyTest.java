package com.dualvlog.diagnostics;
public final class BeautyPolicyTest {
    static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("beauty assertion "+n);}static boolean near(float a,float b){return Math.abs(a-b)<.0001;}
    static float[] uvAt(float[] uv,float x,float y){return new float[]{uv[0]+(uv[2]-uv[0])*x+(uv[4]-uv[0])*y,uv[1]+(uv[3]-uv[1])*x+(uv[5]-uv[1])*y};}
    public static void main(String[] args){
        check(!BeautyPolicy.OFF.active());check(!new BeautyPolicy.Settings(true,0,0,0).active());check(!new BeautyPolicy.Settings(false,100,100,100).active());check(new BeautyPolicy.Settings(true,0,1,0).active());
        for(int i=0;i<5;i++){var p=BeautyPolicy.preset(i);check(p.smooth()>=0&&p.smooth()<=100);check(p.light()>=0&&p.light()<=100);check(p.tone()>=0&&p.tone()<=100);check(p.active()==(i!=0));}
        var c=new BeautyPolicy.Settings(true,-1,105,42);check(c.smooth()==0&&c.light()==100&&c.tone()==42);
        for(int r:new int[]{0,90,180,270})for(float aspect:new float[]{.75f,1f,9f/16})for(float x:new float[]{0,.13f,.5f,.83f,1})for(float y:new float[]{0,.21f,.5f,.74f,1}){
            // Orientation hint and pre-rotation of upright GPU texture must be inverse transforms.
            var raw=PreviewLayout.uv(aspect,aspect,BeautyPolicy.rawRotation(r));var display=PreviewLayout.uv(aspect,aspect,r);float[] a=uvAt(display,x,y),b=uvAt(raw,a[0],a[1]);check(near(b[0],x)&&near(b[1],y));
        }
        var rear=BeautyPolicy.face(.1f,.2f,.2f,.4f,90);check(rear.valid()&&near(rear.x(),.6f)&&near(rear.y(),.8f)&&near(rear.rx(),.24f)&&near(rear.ry(),.12f));
        var front=BeautyPolicy.face(.1f,.2f,.2f,.4f,270);check(front.valid()&&near(front.x(),.4f)&&near(front.y(),.2f));
        check(!BeautyPolicy.face(.1f,.2f,0,.4f,90).valid());check(!BeautyPolicy.face(Float.NaN,.2f,.2f,.4f,90).valid());
        check(BeautyPolicy.blend(BeautyPolicy.Face.NONE,front).equals(front));check(!BeautyPolicy.blend(front,BeautyPolicy.Face.NONE).valid());check(near(BeautyPolicy.blend(front,rear).x(),.48f));
        check(BeautyPolicy.lowerQuality(2,30)==2);check(BeautyPolicy.lowerQuality(2,26)==1);check(BeautyPolicy.lowerQuality(1,20)==1);check(BeautyPolicy.lowerQuality(2,0)==2);
        float[] rearM={0,-1,0,0,-1,0,0,0,0,0,1,0,1,1,0,1},frontM={0,-1,0,0,1,0,0,0,0,0,1,0,0,1,0,1};
        for(boolean isFront:new boolean[]{false,true})for(float x:new float[]{.1f,.3f,.5f,.7f})for(float y:new float[]{.1f,.3f,.5f,.7f}){
            float[] mat=isFront?frontM:rearM;int sensor=isFront?270:90;float[] full=OrientationAuthority.uv(.75f,.75f,OrientationAuthority.residualRotation(sensor,mat),OrientationAuthority.undoMirror(isFront,mat));
            var rawFace=BeautyPolicy.rawFace(x,y,.15f,.2f);var mapped=BeautyPolicy.mapRaw(rawFace,full,mat);check(mapped.valid());float[] uv=uvAt(full,mapped.x(),mapped.y());check(near(mat[0]*uv[0]+mat[4]*uv[1]+mat[12],rawFace.x()));check(near(mat[1]*uv[0]+mat[5]*uv[1]+mat[13],rawFace.y()));check(BeautyPolicy.radiusPx(mapped,1440,1920)>=2.5f&&BeautyPolicy.radiusPx(mapped,1440,1920)<=8f);
        }
        check(!BeautyPolicy.mapRaw(BeautyPolicy.Face.NONE,PreviewLayout.uv(1,1,0),rearM).valid());
        java.nio.ByteBuffer a=java.nio.ByteBuffer.allocate(16),b=java.nio.ByteBuffer.allocate(16);for(int i=0;i<4;i++){a.put(new byte[]{(byte)160,120,90,(byte)255});b.put(new byte[]{(byte)170,(byte)130,100,(byte)255});}var sample=BeautySample.measure(a,b,2,new BeautyPolicy.Face(.5f,.5f,1,1,true));check(sample.skinPixels()==4);check(Math.abs(sample.meanSkinLumaDelta()-10)<.001);check(sample.meanPixelDelta()==10);check(sample.highlightClippingRatio()==0);
        System.out.println("PASS "+n+" beauty policy assertions (synthetic geometry; not GPU runtime)");
    }
}
