package com.dualvlog.diagnostics;
import java.nio.ByteBuffer;
/** Aggregate metrics only: no images or pixel arrays retained. */
final class VlogPixelMetrics {
    record Result(int pixels,double meanDelta,double lumaDelta,double newClippingRatio,double changedRatio){}
    static Result compare(ByteBuffer a,ByteBuffer b,int pixels){
        if(pixels<=0||a.capacity()<pixels*4||b.capacity()<pixels*4)throw new IllegalArgumentException("sample size");
        double total=0,luma=0;int clipped=0,changed=0;
        for(int i=0;i<pixels;i++){
            int j=i*4,ar=a.get(j)&255,ag=a.get(j+1)&255,ab=a.get(j+2)&255,br=b.get(j)&255,bg=b.get(j+1)&255,bb=b.get(j+2)&255;
            int dr=br-ar,dg=bg-ag,db=bb-ab;total+=Math.abs(dr)+Math.abs(dg)+Math.abs(db);luma+=.2126*dr+.7152*dg+.0722*db;
            if(Math.max(Math.abs(dr),Math.max(Math.abs(dg),Math.abs(db)))>=2)changed++;
            if((ar<250&&br>=250)||(ag<250&&bg>=250)||(ab<250&&bb>=250))clipped++;
        }
        return new Result(pixels,total/(pixels*3.0),luma/pixels,clipped/(double)pixels,changed/(double)pixels);
    }
}
