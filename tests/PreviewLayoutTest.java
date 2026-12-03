package com.dualvlog.diagnostics;
public final class PreviewLayoutTest {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("case "+n);}
 static boolean near(float a,float b){return Math.abs(a-b)<.0001f;}
 static void ratio(PreviewLayout.Box b,float a){check(near(b.w()/b.h(),a));}
 static void bounds(PreviewLayout.Box b,float w,float h){check(b.x()>=0&&b.y()>=0&&b.x()+b.w()<=w+.01f&&b.y()+b.h()<=h+.01f);}
 public static void main(String[] args){
  for(float[] size:new float[][]{{1080,1500},{320,420},{1440,480},{500,900}}){
   for(float a:new float[]{.75f,1f,9f/16}){
    var p=PreviewLayout.plan(0,true,size[0],size[1],a,2);ratio(p.main(),9f/16);ratio(p.mini(),16f/9);bounds(p.main(),size[0],size[1]);bounds(p.mini(),size[0],size[1]);check(p.mini().contains(p.mini().x()+1,p.mini().y()+1));
    var l=PreviewLayout.plan(1,true,size[0],size[1],a,2);ratio(l.main(),16f/9);ratio(l.mini(),9f/16);bounds(l.main(),size[0],size[1]);bounds(l.mini(),size[0],size[1]);
    var g=PreviewLayout.plan(2,true,size[0],size[1],a,2);ratio(g.main(),a);ratio(g.portraitGuide(),9f/16);ratio(g.landscapeGuide(),16f/9);check(g.mini()==null);bounds(g.portraitGuide(),size[0],size[1]);bounds(g.landscapeGuide(),size[0],size[1]);
    check(PreviewLayout.plan(0,false,size[0],size[1],a,2).mini()==null);check(PreviewLayout.plan(1,false,size[0],size[1],a,2).mini()==null);
   }
  }
  check(PreviewLayout.swap(0)==1);check(PreviewLayout.swap(1)==0);
  float[] a=PreviewLayout.uv(.75f,9f/16,0);check(near(a[0],.125f)&&near(a[2],.875f)&&near(a[1],0)&&near(a[5],1));
  float[] b=PreviewLayout.uv(1,1,90);check(near(b[0],1)&&near(b[1],0)&&near(b[4],0)&&near(b[5],0));
  float[] c=PreviewLayout.uv(1,1,270);check(near(c[0],0)&&near(c[1],1)&&near(c[4],1)&&near(c[5],1));
  for(int r:new int[]{0,90,180,270})for(float z:new float[]{9f/16,16f/9,.75f,1f})for(float q:PreviewLayout.uv(.75f,z,r))check(q>=0&&q<=1);
  System.out.println("PASS "+n+" preview layout assertions");
 }
}
