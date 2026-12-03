package com.dualvlog.diagnostics;
import android.content.Context;
import android.graphics.*;
import android.view.View;
/** Only redraws on geometry/layout changes, not on every camera frame. */
final class GuideView extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); private final DualPreview preview;
    private int mode=PreviewLayout.PORTRAIT;
    GuideView(Context c,DualPreview v){super(c);preview=v;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void mode(int m){mode=m;invalidate();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);PreviewLayout.Plan a=preview.currentPlan(getWidth(),getHeight());if(mode==PreviewLayout.GUIDES){draw(c,a.portraitGuide(),0xff52e0b3,"9:16",true);draw(c,a.landscapeGuide(),0xff7bbcff,"16:9",true);}else{draw(c,a.main(),mode==0?0xff52e0b3:0xff7bbcff,mode==0?"9:16":"16:9",false);if(a.mini()!=null)draw(c,a.mini(),mode==0?0xff7bbcff:0xff52e0b3,mode==0?"16:9":"9:16",true);}}
    private void draw(Canvas c,PreviewLayout.Box b,int color,String label,boolean left){if(b==null||b.w()<1)return;float d=getResources().getDisplayMetrics().density,x=b.x(),y=b.y();p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f*d);c.drawRect(x+1,y+1,x+b.w()-1,y+b.h()-1,p);p.setStyle(Paint.Style.FILL);p.setTextSize(11*d);p.setTypeface(Typeface.DEFAULT_BOLD);float tw=p.measureText(label)+12*d;float lx=left?x+4*d:x+b.w()-tw-4*d;p.setColor(0xcc111820);c.drawRoundRect(lx,y+4*d,lx+tw,y+23*d,4*d,4*d,p);p.setColor(color);c.drawText(label,lx+6*d,y+17*d,p);}
}
