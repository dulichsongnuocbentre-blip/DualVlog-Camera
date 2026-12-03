package com.dualvlog.diagnostics;
public final class FaceGeometryTest {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("geometry "+n);}static boolean near(float a,float b){return Math.abs(a-b)<.0001f;}
 public static void main(String[] args){
  for(int w:new int[]{360,480})for(int h:new int[]{360,480})for(int x=10;x<w-30;x+=20)for(int y=10;y<h-30;y+=20){var r=FaceGeometry.bounds(x,y,x+20,y+30,w,h,1,1);check(r.valid());check(near(r.x(),(x+10f)/w));check(near(r.y(),1-(y+15f)/h));check(near(r.rx(),10f/w));check(near(r.ry(),15f/h));}
  check(!FaceGeometry.bounds(10,10,5,20,360,480,1,1).valid());check(!FaceGeometry.bounds(Float.NaN,0,20,30,360,480,1,1).valid());check(!FaceGeometry.Region.NONE.valid());check(FaceGeometry.fresh(800,0));check(!FaceGeometry.fresh(801,0));check(!FaceGeometry.fresh(0,1));check(!FaceGeometry.fresh(0,-1));check(FaceGeometry.argb((byte)255,(byte)128,(byte)1)==0xffff8001);
  var a=FaceGeometry.bounds(10,20,80,90,360,480,1,1);var b=FaceGeometry.bounds(30,40,100,110,360,480,1,1);check(near(FaceGeometry.mix(a,b).x(),a.x()+.65f*(b.x()-a.x())));check(FaceGeometry.mix(a,FaceGeometry.Region.NONE).equals(FaceGeometry.Region.NONE));check(FaceGeometry.blend(FaceGeometry.Shape.NONE,FaceGeometry.Shape.NONE).equals(FaceGeometry.Shape.NONE));
  System.out.println("PASS "+n+" upright geometry assertions");
 }
}
