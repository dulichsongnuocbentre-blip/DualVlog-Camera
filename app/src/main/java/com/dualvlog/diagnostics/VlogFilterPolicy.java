package com.dualvlog.diagnostics;
/** Immutable SDR color policy; no camera, AI or Android dependencies. */
final class VlogFilterPolicy {
    static final String[] NAMES={"Gốc", "Nam tính", "Tự nhiên", "Du lịch", "Món ăn"};
    static final int[] DEFAULTS={0,35,25,45,40};
    private static final String[] IDS={"original","masculine","natural","travel","food"};
    // Maximum adjustments: contrast gain, saturation gain, black lift, red/blue warmth.
    private static final float[][] PARAMS={{0,0,0,0},{.085f,.12f,.017f,.014f},{.025f,.07f,.028f,.008f},{.055f,.18f,.022f,.006f},{.045f,.20f,.024f,.018f}};
    record Settings(int mode,int strength) {
        Settings {mode=mode>=0&&mode<IDS.length?mode:0;strength=mode==0?0:Math.max(0,Math.min(100,strength));}
        boolean active(){return mode!=0&&strength>0;}
        String key(){return active()?"lite_v1:"+IDS[mode]+":"+strength:"lite_v1:original:0";}
        String label(){return active()?NAMES[mode]+" · "+strength+"%":"Gốc";}
    }
    static final Settings ORIGINAL=new Settings(0,0);
    static Settings preset(int mode){return mode>=0&&mode<DEFAULTS.length?new Settings(mode,DEFAULTS[mode]):ORIGINAL;}
    static float[] matrix(Settings s){
        float[] m=new float[16];m[0]=m[5]=m[10]=m[15]=1f;
        if(!s.active())return m;
        float t=s.strength()/100f;float[] p=PARAMS[s.mode()];float c=1+p[0]*t, sat=1+p[1]*t, lift=p[2]*t,warm=p[3]*t;
        float[] luma={.2126f,.7152f,.0722f};
        // Column-major OpenGL: saturation around luma, bounded contrast/lift and mild warmth.
        for(int row=0;row<3;row++){
            float gain=(1-lift)*c*(row==0?1+warm:row==2?1-warm:1);
            for(int col=0;col<3;col++)m[col*4+row]=gain*((row==col?sat:0)+(1-sat)*luma[col]);
            m[12+row]=lift+(1-lift)*(1-c)*.5f;
        }
        return m;
    }
}
