package com.dualvlog.diagnostics;
public final class VlogFilterPolicyTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("assertion "+n);n++;}
    static float[] rgb(float[] m,float r,float g,float b){return new float[]{m[0]*r+m[4]*g+m[8]*b+m[12],m[1]*r+m[5]*g+m[9]*b+m[13],m[2]*r+m[6]*g+m[10]*b+m[14]};}
    public static void main(String[] args){
        float[] identity=VlogFilterPolicy.matrix(VlogFilterPolicy.ORIGINAL);
        check(new VlogFilterPolicy.Settings(-1,100).equals(VlogFilterPolicy.ORIGINAL));check(new VlogFilterPolicy.Settings(99,100).equals(VlogFilterPolicy.ORIGINAL));
        check(new VlogFilterPolicy.Settings(1,-1).strength()==0);check(new VlogFilterPolicy.Settings(1,101).strength()==100);
        check(new VlogFilterPolicy.Settings(0,100).strength()==0);check(new VlogFilterPolicy.Settings(1,0).key().equals(VlogFilterPolicy.ORIGINAL.key()));
        for(int mode=0;mode<5;mode++){
            check(VlogFilterPolicy.preset(mode).strength()==VlogFilterPolicy.DEFAULTS[mode]);
            for(int strength=0;strength<=100;strength++){
                var s=new VlogFilterPolicy.Settings(mode,strength);float[] m=VlogFilterPolicy.matrix(s);
                check(m.length==16);check(m[3]==0&&m[7]==0&&m[11]==0&&m[15]==1);for(float x:m)check(Float.isFinite(x));
                if(!s.active())check(java.util.Arrays.equals(identity,m));
                float[] skin=rgb(m,.65f,.45f,.32f);check(skin[0]>skin[1]&&skin[1]>skin[2]);check(skin[0]<.8f&&skin[2]<.45f);check(Math.abs(skin[0]-.65f)<.1f&&Math.abs(skin[1]-.45f)<.1f&&Math.abs(skin[2]-.32f)<.1f);
                float[] gray=rgb(m,.5f,.5f,.5f);check(Math.abs(gray[0]-gray[2])<.04f);check(gray[1]>.45f&&gray[1]<.55f);
                float[] dark=rgb(m,.1f,.1f,.1f),light=rgb(m,.9f,.9f,.9f);check(dark[1]<gray[1]&&gray[1]<light[1]);
                check(s.key().startsWith("lite_v1:"));
            }
        }
        check(!java.util.Arrays.equals(identity,VlogFilterPolicy.matrix(VlogFilterPolicy.preset(1))));
        check(!VlogFilterPolicy.preset(1).key().equals(VlogFilterPolicy.preset(2).key()));
        System.out.println("PASS "+n+" filter matrix assertions (synthetic RGB, not camera image)");
    }
}
