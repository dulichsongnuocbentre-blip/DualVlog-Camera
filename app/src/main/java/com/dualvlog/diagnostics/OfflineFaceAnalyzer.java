package com.dualvlog.diagnostics;

import android.graphics.Bitmap;
import android.graphics.PointF;
import android.graphics.Rect;
import android.os.SystemClock;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceContour;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** One in-flight task, no network, no saved images. Contour FAST mode; tracking is local temporal smoothing. */
final class OfflineFaceAnalyzer {
    record Result(FaceGeometry.Shape shape,long captured,String state) {}
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private FaceDetector detector;
    private boolean busy,closed; private int epoch; private long nextAt;
    private volatile Result result=new Result(FaceGeometry.Shape.NONE,-1,"searching");
    private volatile long submitted,completed,errors,lastLatencyMs; private volatile String lastError="";
    synchronized int reserve(long now,int interval){if(closed||busy||now<nextAt)return -1;busy=true;nextAt=now+interval;submitted++;return epoch;}
    synchronized void reset(){epoch++;nextAt=0;result=new Result(FaceGeometry.Shape.NONE,-1,"searching");}
    Result current(long now){Result r=result;return FaceGeometry.fresh(now,r.captured())?r:new Result(FaceGeometry.Shape.NONE,r.captured(),r.state().equals("error")?"error":"searching");}
    synchronized void fail(int token,String reason){errors++;lastError=reason;if(token==epoch&&!closed)result=new Result(FaceGeometry.Shape.NONE,-1,"error");finish();}
    synchronized void close(){if(closed)return;closed=true;epoch++;result=new Result(FaceGeometry.Shape.NONE,-1,"off");if(!busy)cleanup();}
    private void cleanup(){worker.execute(()->{if(detector!=null)detector.close();});worker.shutdown();}
    private synchronized void finish(){busy=false;if(closed)cleanup();}
    void submit(int token,ByteBuffer rgba,int w,int h,long captured){
        worker.execute(()->{
            Bitmap bitmap=null;
            try{
                if(detector==null)detector=FaceDetection.getClient(new FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST).setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL).setMinFaceSize(.15f).build());
                int[] pixels=new int[w*h];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=4*((h-1-y)*w+x);pixels[y*w+x]=FaceGeometry.argb(rgba.get(i),rgba.get(i+1),rgba.get(i+2));}
                bitmap=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);final Bitmap owned=bitmap;
                detector.process(InputImage.fromBitmap(owned,0)).addOnCompleteListener(worker,task->{
                    try{if(task.isSuccessful()){FaceGeometry.Shape shape=shape(task.getResult(),w,h);accept(token,shape,captured);}else failResult(token,String.valueOf(task.getException()));}catch(RuntimeException ex){failResult(token,ex.toString());}finally{owned.recycle();finish();}
                });
            }catch(RuntimeException e){if(bitmap!=null)bitmap.recycle();fail(token,e.toString());}
        });
    }
    private synchronized void failResult(int token,String reason){errors++;lastError=reason;if(token==epoch&&!closed)result=new Result(FaceGeometry.Shape.NONE,-1,"error");}
    private synchronized void accept(int token,FaceGeometry.Shape shape,long captured){completed++;long now=SystemClock.elapsedRealtime();lastLatencyMs=now-captured;if(token!=epoch||closed)return;Result prev=result;if(!FaceGeometry.fresh(now,captured)){result=new Result(FaceGeometry.Shape.NONE,-1,"stale");return;}if(!shape.face().valid()){if(prev.shape().face().valid()&&now-prev.captured()<=FaceGeometry.MISS_HOLD_MS)return;result=new Result(FaceGeometry.Shape.NONE,captured,"no_face");return;}FaceGeometry.Shape next=FaceGeometry.fresh(now,prev.captured())?FaceGeometry.blend(prev.shape(),shape):shape;result=new Result(next,captured,"mlkit_contour");}
    private static FaceGeometry.Shape shape(List<Face> faces,int w,int h){Face best=null;long area=0;for(Face f:faces){Rect r=f.getBoundingBox();long a=(long)r.width()*r.height();if(a>area){best=f;area=a;}}if(best==null)return FaceGeometry.Shape.NONE;
        FaceContour outline=best.getContour(FaceContour.FACE);int count=outline==null?0:outline.getPoints().size();FaceGeometry.Region region=region(best,w,h,1.10f,1.12f,FaceContour.FACE);if(!region.valid()){Rect b=best.getBoundingBox();region=FaceGeometry.bounds(b.left,b.top,b.right,b.bottom,w,h,1.02f,1.02f);}if(!region.valid())return FaceGeometry.Shape.NONE;
        return new FaceGeometry.Shape(FaceGeometry.face(region),region(best,w,h,1.45f,1.65f,FaceContour.LEFT_EYE,FaceContour.LEFT_EYEBROW_TOP,FaceContour.LEFT_EYEBROW_BOTTOM),region(best,w,h,1.45f,1.65f,FaceContour.RIGHT_EYE,FaceContour.RIGHT_EYEBROW_TOP,FaceContour.RIGHT_EYEBROW_BOTTOM),region(best,w,h,1.25f,1.55f,FaceContour.UPPER_LIP_TOP,FaceContour.LOWER_LIP_BOTTOM),region(best,w,h,1.15f,1.2f,FaceContour.NOSE_BRIDGE,FaceContour.NOSE_BOTTOM),count);
    }
    private static FaceGeometry.Region region(Face f,int w,int h,float ex,float ey,int... types){float l=Float.POSITIVE_INFINITY,t=l,r=Float.NEGATIVE_INFINITY,b=r;for(int type:types){FaceContour c=f.getContour(type);if(c==null)continue;for(PointF p:c.getPoints()){l=Math.min(l,p.x);t=Math.min(t,p.y);r=Math.max(r,p.x);b=Math.max(b,p.y);}}return FaceGeometry.bounds(l,t,r,b,w,h,ex,ey);}
    void report(org.json.JSONObject j){Probe.put(j,"ai_detector","mlkit_bundled_contour_fast");Probe.put(j,"ai_submitted_lifetime",submitted);Probe.put(j,"ai_completed_lifetime",completed);Probe.put(j,"ai_errors_lifetime",errors);Probe.put(j,"ai_last_latency_ms",lastLatencyMs);Probe.put(j,"ai_last_error",lastError);}
}
