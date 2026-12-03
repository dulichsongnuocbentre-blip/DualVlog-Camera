package com.dualvlog.diagnostics;
import android.content.Context;
import android.graphics.*;
import android.view.View;
final class GuideView extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); GuideView(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);draw(c,9f/16,0xff52e0b3,"9:16");draw(c,16f/9,0xff7bbcff,"16:9");}
    void draw(Canvas c,float ratio,int color,String text){float w=getWidth(),h=getHeight(),cw=Math.min(w,h*ratio),ch=cw/ratio,x=(w-cw)/2,y=(h-ch)/2;float d=getResources().getDisplayMetrics().density;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f*d);c.drawRect(x+1,y+1,x+cw-1,y+ch-1,p);p.setStyle(Paint.Style.FILL);p.setTextSize(12*d);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText(text,x+6*d,y+16*d,p);}
}
