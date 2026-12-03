package com.dualvlog.diagnostics;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.ImageButton;
import android.widget.ImageView;

/** Small reusable native vector controls; no icon SDK or bitmap allocations. */
final class CameraControls {
    static final int BG=0xff101215, SURFACE=0xff25292e, INK=0xfff1f2f4, MINT=0xff55dfb0, MUTED=0xff626971;
    static int dp(Context c,float v){return Math.round(c.getResources().getDisplayMetrics().density*v);}
    static GradientDrawable circle(int color){GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(color);return d;}
    static ImageButton icon(Context c,int drawable,String label,Runnable onClick,boolean surface){
        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);int p=dp(c,12);b.setPadding(p,p,p,p);b.setMinimumWidth(dp(c,48));b.setMinimumHeight(dp(c,48));
        StateListDrawable bg=new StateListDrawable();bg.addState(new int[]{-android.R.attr.state_enabled},circle(0x00000000));bg.addState(new int[]{android.R.attr.state_selected},circle(0xff203b34));bg.addState(new int[]{},circle(surface?SURFACE:0x00000000));b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff),bg,circle(0xffffffff)));
        b.setImageTintList(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{android.R.attr.state_selected},new int[]{}},new int[]{MUTED,MINT,INK}));label(b,label);b.setOnClickListener(v->onClick.run());return b;
    }
    static void label(ImageButton b,String label){b.setContentDescription(label);b.setTooltipText(label);}
    static ImageButton record(Context c,Runnable onClick){ImageButton b=icon(c,R.drawable.dv_record,"Bắt đầu quay video",onClick,false);b.setPadding(0,0,0,0);b.setImageTintList(null);b.setScaleType(ImageView.ScaleType.FIT_CENTER);return b;}
}
