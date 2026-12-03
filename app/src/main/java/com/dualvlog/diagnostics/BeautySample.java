package com.dualvlog.diagnostics;
import java.nio.ByteBuffer;
/** Small preview-only RGB comparison; skin selection is an approximation, not a landmark detector. */
final class BeautySample {
    record Result(int facePixels,int skinPixels,double meanPixelDelta,double meanSkinLumaDelta,double highlightClippingRatio) {}
    static double luma(int r,int g,int b){return .299*r+.587*g+.114*b;}
    static Result measure(ByteBuffer raw,ByteBuffer out,int n,BeautyPolicy.Face f){
        int face=0,skin=0,clip=0;double delta=0,light=0;
        for(int y=0;y<n;y++)for(int x=0;x<n;x++){
            double dx=((x+.5)/n-f.x())/f.rx(),dy=((y+.5)/n-f.y())/f.ry();if(dx*dx+dy*dy>1)continue;face++;
            int i=4*(y*n+x),r=raw.get(i)&255,g=raw.get(i+1)&255,b=raw.get(i+2)&255;
            double cb=-.168736*r-.331264*g+.5*b,cr=.5*r-.418688*g-.081312*b;
            if(cr<=0||cr>=.25*255||cb>=.10*255||cb<=-.26*255||luma(r,g,b)<15)continue;
            int rr=out.get(i)&255,gg=out.get(i+1)&255,bb=out.get(i+2)&255;skin++;
            delta+=(Math.abs(rr-r)+Math.abs(gg-g)+Math.abs(bb-b))/3.;light+=luma(rr,gg,bb)-luma(r,g,b);
            if(Math.max(r,Math.max(g,b))<250&&Math.max(rr,Math.max(gg,bb))>=250)clip++;
        }
        return new Result(face,skin,skin==0?0:delta/skin,skin==0?0:light/skin,skin==0?0:(double)clip/skin);
    }
}
