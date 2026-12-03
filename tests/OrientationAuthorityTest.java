package com.dualvlog.diagnostics;
public final class OrientationAuthorityTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("orientation case "+n);}
 static boolean near(float a,float b){return Math.abs(a-b)<.0001f;}
 static float[] matrix(float a,float b,float c,float d,float x,float y){float[] m=new float[16];m[0]=a;m[1]=b;m[4]=c;m[5]=d;m[10]=m[15]=1;m[12]=x;m[13]=y;return m;}
 static float[] sample(float[] uv,float[] m){float[] out=new float[uv.length];for(int i=0;i<uv.length;i+=2){out[i]=m[0]*uv[i]+m[4]*uv[i+1]+m[12];out[i+1]=m[1]*uv[i]+m[5]*uv[i+1]+m[13];}return out;}
 static void equal(float[] a,float[] b){for(int i=0;i<a.length;i++)check(near(a[i],b[i]));}
 static float[] selected(float a,float t,int sensor,boolean front,float[] matrix){return sample(OrientationAuthority.uv(a,t,OrientationAuthority.residualRotation(sensor,matrix),OrientationAuthority.undoMirror(front,matrix)),matrix);}
 public static void main(String[] args){
  float[] raw=matrix(1,0,0,-1,0,1),rear=matrix(0,-1,-1,0,1,1),front=matrix(0,1,1,0,0,0),frontMirror=matrix(0,-1,1,0,0,1);
  check(OrientationAuthority.axesSwapped(rear));check(OrientationAuthority.axesSwapped(front));check(!OrientationAuthority.axesSwapped(raw));
  check(OrientationAuthority.residualRotation(90,rear)==0);check(OrientationAuthority.residualRotation(270,frontMirror)==0);check(OrientationAuthority.residualRotation(90,raw)==90);check(OrientationAuthority.residualRotation(270,raw)==270);
  check(!OrientationAuthority.undoMirror(false,rear));check(!OrientationAuthority.undoMirror(true,front));check(OrientationAuthority.undoMirror(true,frontMirror));check(!OrientationAuthority.undoMirror(true,raw));
  check(near(OrientationAuthority.uprightAspect(1280,960,90),.75f));check(near(OrientationAuthority.uprightAspect(1280,960,270),.75f));check(near(OrientationAuthority.uprightAspect(720,720,270),1));
  for(float a:new float[]{.75f,1f,9f/16})for(float t:new float[]{9f/16,16f/9,a}){
   equal(selected(a,t,90,false,rear),selected(a,t,90,false,raw));
   equal(selected(a,t,270,true,front),selected(a,t,270,true,raw));
   equal(selected(a,t,270,true,frontMirror),selected(a,t,270,true,raw));
   float[] q=OrientationAuthority.uv(a,t,0,false);check(near((q[0]+q[2])/2,.5f));check(near((q[1]+q[5])/2,.5f));check(near((q[2]-q[0])*a/(q[5]-q[1]),t));
  }
  // Simulate inset/crop scale; classify orientation without throwing away crop/translation.
  float[] inset=matrix(0,-.99f,-.97f,0,.985f,.995f);check(OrientationAuthority.residualRotation(90,inset)==0);check(!OrientationAuthority.undoMirror(true,inset));
  System.out.println("PASS "+n+" orientation assertions (synthetic matrices; not device data)");
 }
}
