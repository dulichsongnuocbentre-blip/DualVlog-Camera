package com.dualvlog.diagnostics;
public final class VideoPolicyTest {
 static int n; static void check(boolean b){n++;if(!b)throw new AssertionError("case "+n);}
 public static void main(String[] args){
  check(VideoPolicy.sizeMatches(1920,1080,90,1080,1920));
  check(!VideoPolicy.sizeMatches(1920,1088,90,1080,1920));
  check(VideoPolicy.sizeMatches(1280,720,90,720,1280));
  check(VideoPolicy.sizeMatches(1920,1080,0,1920,1080));
  check(!VideoPolicy.sizeMatches(1080,1920,0,1920,1080));
  check(!VideoPolicy.edgesOk(-507300,1566800));
  check(VideoPolicy.edgesOk(-50000,50000));
  check(!VideoPolicy.edgesOk(0,50001));
  check(!VideoPolicy.meetsCaptureTarget(18.8103,216,128));
  check(VideoPolicy.meetsCaptureTarget(29.8,300,2));
  check(!VideoPolicy.meetsCaptureTarget(29.8,300,4));
  check(VideoPolicy.lowerProfile(2560,1920).equals("1920x1440"));
  check(VideoPolicy.lowerProfile(1920,1440).equals("1440x1080"));
  check(VideoPolicy.lowerProfile(1440,1080).equals("1280x960"));
  check(VideoPolicy.lowerProfile(1280,720).equals("1280x720"));
  System.out.println("PASS "+n+" host policy assertions");
 }
}
