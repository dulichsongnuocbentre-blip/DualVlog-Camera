package com.dualvlog.diagnostics;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;
import java.util.function.Consumer;

/** Native bottom sheet, three genuinely implemented controls only. Settings frozen during recording. */
final class BeautySheet {
    private final MainActivity a; private final Consumer<BeautyPolicy.Settings> changed;
    private BeautyPolicy.Settings value; private boolean syncing;
    private Switch enable; private final SeekBar[] bars=new SeekBar[3];private final TextView[] numbers=new TextView[3];
    BeautySheet(MainActivity a,BeautyPolicy.Settings v,Consumer<BeautyPolicy.Settings> c){this.a=a;value=v;changed=c;}
    void show(){Dialog d=new Dialog(a);LinearLayout p=a.column();p.setPadding(a.dp(16),a.dp(10),a.dp(16),a.dp(16));p.setBackground(a.shape(CameraControls.BG,20));
        View handle=new View(a);handle.setBackground(a.shape(0xff626971,3));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(a.dp(36),a.dp(4));hp.gravity=Gravity.CENTER_HORIZONTAL;p.addView(handle,hp);
        LinearLayout title=a.row();TextView heading=a.text("Làm đẹp tự nhiên V4",18);heading.setTextColor(CameraControls.INK);title.addView(heading,new LinearLayout.LayoutParams(0,-2,1));enable=new Switch(a);enable.setContentDescription("Bật làm đẹp");title.addView(enable);p.addView(title);
        HorizontalScrollView sc=new HorizontalScrollView(a);sc.setHorizontalScrollBarEnabled(false);LinearLayout presets=a.row();String[] names={"Gốc","Tự nhiên","Vlog","Ngoài trời","Thiếu sáng"};for(int i=0;i<names.length;i++){final int n=i;Button b=a.btn(names[i],()->apply(BeautyPolicy.preset(n)));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,a.dp(48));bp.rightMargin=a.dp(5);presets.addView(b,bp);}sc.addView(presets);p.addView(sc);
        String[] labels={"Mịn da","Sáng tự nhiên","Sắc da khỏe"};for(int i=0;i<3;i++){final int n=i;LinearLayout r=a.row();TextView label=a.text(labels[i],13);r.addView(label,new LinearLayout.LayoutParams(0,-2,1));numbers[i]=a.text("",13);numbers[i].setTextColor(CameraControls.MINT);r.addView(numbers[i]);p.addView(r);SeekBar b=new SeekBar(a);bars[i]=b;b.setMax(100);b.setContentDescription(labels[i]);b.setProgressTintList(android.content.res.ColorStateList.valueOf(CameraControls.MINT));b.setThumbTintList(android.content.res.ColorStateList.valueOf(CameraControls.MINT));p.addView(b,new LinearLayout.LayoutParams(-1,a.dp(48)));b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar seek,int v,boolean user){if(!user||syncing)return;int smooth=n==0?v:value.smooth(),light=n==1?v:value.light(),tone=n==2?v:value.tone(),detail=70;apply(new BeautyPolicy.Settings(value.enabled(),smooth,light,tone,detail));}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});}
        TextView hint=a.text("Hiệu ứng được ghi vào video nguồn. Cài đặt giữ cố định trong mỗi lần quay. AI offline: chỉ làm đẹp khi tìm thấy mặt. Tự động giữ chi tiết và sắc da. Chống rung điện tử tạm tắt khi làm đẹp.",11);hint.setTextColor(0xffb8c5cd);p.addView(hint);LinearLayout actions=a.row();a.weighted(actions,a.btn("Mặc định",()->apply(BeautyPolicy.preset(1))));a.weighted(actions,a.btn("Xong",d::dismiss));p.addView(actions);Button compare=a.btn("So sánh: xem gốc",()->{});final boolean[] original={false};compare.setOnClickListener(v->{original[0]=!original[0];a.preview.compareOriginal(original[0]);compare.setText(original[0]?"So sánh: xem làm đẹp":"So sánh: xem gốc");});p.addView(compare);p.addView(a.btn("Đo hiệu ứng (chẩn đoán)",()->{original[0]=false;a.preview.compareOriginal(false);compare.setText("So sánh: xem gốc");if(!value.active()){Toast.makeText(a,"Bật làm đẹp trước khi đo",Toast.LENGTH_SHORT).show();return;}a.preview.measureBeauty();Toast.makeText(a,"Giữ mặt trong khung 3 giây; kết quả sẽ kèm báo cáo lần quay",Toast.LENGTH_LONG).show();}));d.setOnDismissListener(x->a.preview.compareOriginal(false));enable.setOnCheckedChangeListener((b,on)->{if(!syncing)apply(new BeautyPolicy.Settings(on,value.smooth(),value.light(),value.tone(),70));});sync();d.setContentView(a.scroll(p));Window w=d.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setGravity(Gravity.BOTTOM);}d.show();if(w!=null)w.setLayout(-1,-2);
    }
    private void apply(BeautyPolicy.Settings v){value=v;sync();changed.accept(v);}
    private void sync(){syncing=true;enable.setChecked(value.enabled());int[] v={value.smooth(),value.light(),value.tone(),70};for(int i=0;i<3;i++){bars[i].setProgress(v[i]);bars[i].setEnabled(value.enabled());numbers[i].setText(v[i]+"%");}syncing=false;}
}
