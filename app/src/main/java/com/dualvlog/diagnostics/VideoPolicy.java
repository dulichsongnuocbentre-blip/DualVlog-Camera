package com.dualvlog.diagnostics;
/** Pure policies: no Android dependencies, executable host tests. */
final class VideoPolicy {
    private VideoPolicy() {}
    static boolean sizeMatches(int width,int height,int rotation,int w,int h){if(rotation==90||rotation==270){int t=width;width=height;height=t;}return width==w&&height==h;}
    static boolean edgesOk(long startDiff,long endDiff){return startDiff>=-50000&&startDiff<=50000&&endDiff>=-50000&&endDiff<=50000;}
    static boolean meetsCaptureTarget(double fps,int samples,long missing){return fps>=29&&samples>0&&missing>=0&&missing/(double)(samples+missing)<=0.01;}
    static boolean sustainedBad(double fps,int samples,long missing,long spanUs){return spanUs>=10000000L&&samples>=150&&(!Double.isFinite(fps)||fps<29||missing/(double)(samples+Math.max(0,missing))>.02);}
    static String lowerProfile(int width,int height){long area=(long)width*height;int[][] sizes={{1920,1440},{1440,1080},{1280,960},{1280,720}};for(int[] s:sizes)if((long)s[0]*s[1]<area)return s[0]+"x"+s[1];return width+"x"+height;}
}
