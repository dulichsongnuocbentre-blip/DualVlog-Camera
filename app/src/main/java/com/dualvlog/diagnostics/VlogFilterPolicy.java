package com.dualvlog.diagnostics;
/** Single immutable preset authority for preview and export. No Android or AI. */
final class VlogFilterPolicy {
    static final String[] NAMES={"Gốc", "Nam tính", "Tự nhiên", "Du lịch", "Món ăn"};
    static final int[] DEFAULTS={0,50,35,45,45};
    private static final String[] IDS={"original","masculine","natural","travel","food"};
    // Max midtone lift, contrast, saturation, warmth; max detail, skin smoothing.
    private static final float[][] PARAMS={{0,0,0,0,0,0},{.24f,.14f,.24f,.018f,.38f,.16f},{.19f,.07f,.13f,.009f,.20f,.18f},{.22f,.13f,.33f,.008f,.31f,.08f},{.23f,.12f,.37f,.020f,.29f,.04f}};
    record Settings(int mode,int strength) {
        Settings {mode=mode>=0&&mode<IDS.length?mode:0;strength=mode==0?0:Math.max(0,Math.min(100,strength));}
        boolean active(){return mode!=0&&strength>0;}
        String key(){return active()?"lite_v2:"+IDS[mode]+":"+strength:"lite_v2:original:0";}
        String label(){return active()?NAMES[mode]+" · "+strength+"%":"Gốc";}
    }
    static final Settings ORIGINAL=new Settings(0,0);
    static Settings preset(int mode){return mode>=0&&mode<DEFAULTS.length?new Settings(mode,DEFAULTS[mode]):ORIGINAL;}
    static float[] parameters(Settings s){return PARAMS[s.mode()].clone();}
    static float strength(Settings s){return s.active()?s.strength()/100f:0f;}
    // Radius scales with input short edge so preview and export cover similar scene areas.
    static float[] step(int width,int height){int w=Math.max(1,width),h=Math.max(1,height);float r=Math.max(1f,Math.min(w,h)/480f);return new float[]{r/w,r/h};}
}
