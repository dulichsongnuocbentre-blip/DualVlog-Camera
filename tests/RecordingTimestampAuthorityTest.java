package com.dualvlog.diagnostics;
public final class RecordingTimestampAuthorityTest {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("timestamp assertion "+n);}
 public static void main(String[] args){
  var c=new RecordingTimestampAuthority();long start=75036700000000L,sensor=75036742200000L;c.start(start);
  check(c.map(sensor,start+12000000)==start+12000000);check(c.map(sensor,start+20000000)==-1);
  check(c.map(sensor+33333333,start+45000000)==start+45333333);check(c.map(sensor+100000000,start+110000000)==start+112000000);check(c.map(sensor+1,start+120000000)==-1);
  c.start(start+1000000000);check(c.map(sensor+1000000000,start+1010000000)==start+1010000000);check(c.lastPtsNs()==start+1010000000);
  for(int i=1;i<=9000;i++)check(c.map(sensor+1000000000+i*33333333L,start+1010000000+i*33333333L)==start+1010000000+i*33333333L);
  check(RecordingTimestampAuthority.legacySignature(75036742200L,75042801300L,0,5930666));check(RecordingTimestampAuthority.legacySignature(75036770400L,75042228688L,0,5354666));
  check(!RecordingTimestampAuthority.legacySignature(0,6000000,0,5900000));check(!RecordingTimestampAuthority.legacySignature(75036742200L,75042801300L,0,500000));
  check(!RecordingTimestampAuthority.saneTimeline(75036742200L,75042801300L,0,5930666));check(RecordingTimestampAuthority.saneTimeline(12000,6070900,0,5930666));
  check(!VideoPolicy.sustainedBad(29.54,180,3,6059100));check(!VideoPolicy.sustainedBad(29.54,600,9,20000000));check(VideoPolicy.sustainedBad(26,520,80,20000000));
  check(!VideoPolicy.sustainedBad(26,100,50,4000000));
  check(BeautyPolicy.preset(1).light()==25);check(BeautyPolicy.preset(1).detail()==70);check(new BeautyPolicy.Settings(true,100,100,100,200).detail()==100);
  System.out.println("PASS "+n+" timestamp, adaptive and V3 preset assertions (host only)");
 }
}
