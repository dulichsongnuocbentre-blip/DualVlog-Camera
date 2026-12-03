package com.dualvlog.diagnostics;
/** Encoder input uses monotonic system epoch; MP4 timeline is verified separately. */
final class RecordingTimestampAuthority {
    private long startNs, firstSensor=-1, firstOffset, lastSensor=-1, lastPts=-1;
    void start(long recorderStartedNs){startNs=recorderStartedNs;firstSensor=lastSensor=lastPts=-1;firstOffset=0;}
    long map(long sensorNs,long observedNs){
        if(sensorNs<=0||sensorNs<=lastSensor||observedNs<startNs)return -1;
        if(firstSensor<0){firstSensor=sensorNs;firstOffset=observedNs-startNs;}
        long pts=startNs+firstOffset+(sensorNs-firstSensor);
        if(pts<=lastPts||pts<startNs)return -1;
        lastSensor=sensorNs;lastPts=pts;return pts;
    }
    long firstOffsetNs(){return firstOffset;}
    long lastPtsNs(){return lastPts;}
    /** Only recover the specific disjoint-clock signature; this does not prove lip sync. */
    static boolean legacySignature(long vf,long vl,long af,long al){
        if(af<0||af>250000||vf<60000000L||vl<=vf||al<=af||vf<=al+1000000L)return false;
        long vd=vl-vf,ad=al-af;return vd>=200000&&ad>=200000&&Math.abs(vd-ad)<=Math.max(250000L,Math.min(1000000L,vd/20));
    }
    static boolean saneTimeline(long vf,long vl,long af,long al){return vf>=0&&af>=0&&vl>vf&&al>af&&Math.min(vl,al)>Math.max(vf,af)&&Math.max(vf,af)<=5000000L;}
}
