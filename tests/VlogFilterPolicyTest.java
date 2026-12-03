package com.dualvlog.diagnostics;
import java.nio.ByteBuffer;
public final class VlogFilterPolicyTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("assertion "+n);n++;}
    static void close(double a,double b){check(Math.abs(a-b)<1e-5);}
    public static void main(String[] args){
        check(new VlogFilterPolicy.Settings(-1,100).equals(VlogFilterPolicy.ORIGINAL));check(new VlogFilterPolicy.Settings(99,100).equals(VlogFilterPolicy.ORIGINAL));
        check(new VlogFilterPolicy.Settings(1,-1).strength()==0);check(new VlogFilterPolicy.Settings(1,101).strength()==100);
        for(int mode=0;mode<5;mode++){
            check(VlogFilterPolicy.preset(mode).strength()==VlogFilterPolicy.DEFAULTS[mode]);
            for(int strength=0;strength<=100;strength++){
                var s=new VlogFilterPolicy.Settings(mode,strength);float[] p=VlogFilterPolicy.parameters(s);
                check(p.length==6);for(float x:p)check(Float.isFinite(x)&&x>=0&&x<=.40f);
                close(VlogFilterPolicy.strength(s),mode==0?0:strength/100.0);
                check(s.key().startsWith("lite_v2:"));check(s.active()==(mode!=0&&strength>0));
                if(!s.active())check(s.key().equals(VlogFilterPolicy.ORIGINAL.key()));
                p[0]=99;check(VlogFilterPolicy.parameters(s)[0]<1);
            }
        }
        for(int[] wh:new int[][]{{1280,960},{1920,1440},{1440,1920},{720,1280},{0,0}}){float[] px=VlogFilterPolicy.step(wh[0],wh[1]);check(px[0]>0&&px[1]>0);if(wh[0]>0){close(px[0]*wh[0],px[1]*wh[1]);close(Math.max(px[0],px[1]),1.0/480);}}
        String oes=VlogShader.fragment(true),tex=VlogShader.fragment(false);check(oes.contains("samplerExternalOES"));check(tex.contains("sampler2D"));check(oes.substring(oes.indexOf("uniform vec4 uColor")).equals(tex.substring(tex.indexOf("uniform vec4 uColor"))));check(tex.contains("uStrength<=0."));
        ByteBuffer a=ByteBuffer.wrap(new byte[]{10,20,30,-1,(byte)240,(byte)249,(byte)255,-1}), b=ByteBuffer.wrap(new byte[]{20,30,40,-1,(byte)251,(byte)249,(byte)255,-1});
        var same=VlogPixelMetrics.compare(a,a,2);close(same.meanDelta(),0);close(same.lumaDelta(),0);close(same.newClippingRatio(),0);close(same.changedRatio(),0);
        var changed=VlogPixelMetrics.compare(a,b,2);close(changed.meanDelta(),41/6.0);close(changed.lumaDelta(),(10+.2126*11)/2);close(changed.newClippingRatio(),.5);close(changed.changedRatio(),1);
        boolean rejected=false;try{VlogPixelMetrics.compare(a,b,3);}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        System.out.println("PASS "+n+" filter policy and pixel metric assertions (host only)");
    }
}
