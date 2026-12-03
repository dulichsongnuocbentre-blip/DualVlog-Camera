package com.dualvlog.diagnostics;
import android.content.Context;
import android.opengl.GLES20;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BaseGlShaderProgram;
import androidx.media3.effect.GlEffect;
import androidx.media3.effect.GlShaderProgram;
import java.nio.FloatBuffer;
import java.nio.ByteBuffer;
import org.json.JSONObject;
/** Same shader as preview, executed by Media3 on decoded SDR source frames. */
@androidx.annotation.OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
final class VlogColorEffect implements GlEffect {
    private final VlogFilterPolicy.Settings settings;
    private volatile long frames;
    private volatile boolean shaderActive;
    private volatile String bypass="not_started",sampleStatus="not_sampled";
    private volatile VlogPixelMetrics.Result metrics;
    VlogColorEffect(VlogFilterPolicy.Settings settings){this.settings=settings;}
    @Override public boolean isNoOp(int w,int h){return !settings.active();}
    @Override public GlShaderProgram toGlShaderProgram(Context context,boolean useHdr) throws VideoFrameProcessingException {
        if(useHdr){bypass="unsupported_hdr";throw new VideoFrameProcessingException(new IllegalStateException("Lite V2 requires SDR; choose Gốc for HDR source"));}
        try{return new Program();}catch(RuntimeException e){bypass="shader_setup_failed";throw new VideoFrameProcessingException(e);}
    }
    JSONObject report(){JSONObject j=new JSONObject();Probe.put(j,"filter_shader_active",shaderActive);Probe.put(j,"filter_processed_frames",frames);Probe.put(j,"filter_bypass_reason",settings.active()?bypass:"original_selected");Probe.put(j,"detail_enhancement_active",shaderActive&&frames>0);Probe.put(j,"color_space",shaderActive?"sdr_original_working_space":"not_verified");Probe.put(j,"pixel_sample_status",sampleStatus);addMetrics(j,metrics);return j;}
    static void addMetrics(JSONObject j,VlogPixelMetrics.Result r){if(r==null)return;Probe.put(j,"sample_pixels",r.pixels());Probe.put(j,"mean_pixel_delta_8bit",r.meanDelta());Probe.put(j,"luma_delta_8bit",r.lumaDelta());Probe.put(j,"new_highlight_clipping_ratio",r.newClippingRatio());Probe.put(j,"changed_pixel_ratio",r.changedRatio());}
    private final class Program extends BaseGlShaderProgram {
        final int p,pos,uv,transform,sampler;final VlogGl.Uniforms uniforms;
        final FloatBuffer vertices=VlogGl.buffer(new float[]{-1,-1,1,-1,-1,1,1,1}),coords=VlogGl.buffer(new float[]{0,0,1,0,0,1,1,1});
        final float[] params=VlogFilterPolicy.parameters(settings);float[] step={.001f,.001f};int w,h;boolean sampled;
        Program(){super(false,1);p=VlogGl.link(VlogShader.VERTEX,VlogShader.fragment(false));pos=GLES20.glGetAttribLocation(p,"aPos");uv=GLES20.glGetAttribLocation(p,"aUv");transform=GLES20.glGetUniformLocation(p,"uTransform");sampler=GLES20.glGetUniformLocation(p,"uTex");uniforms=new VlogGl.Uniforms(p);shaderActive=true;bypass="none";}
        @Override public Size configure(int width,int height){w=width;h=height;step=VlogFilterPolicy.step(w,h);return new Size(w,h);}
        private void draw(float s){uniforms.set(params,s,step);GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4);}
        @Override public void drawFrame(int inputTexId,long pts) throws VideoFrameProcessingException {
            try{GLES20.glUseProgram(p);GLES20.glActiveTexture(GLES20.GL_TEXTURE0);GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,inputTexId);GLES20.glUniform1i(sampler,0);GLES20.glUniformMatrix4fv(transform,1,false,VlogGl.IDENTITY,0);vertices.position(0);coords.position(0);GLES20.glEnableVertexAttribArray(pos);GLES20.glEnableVertexAttribArray(uv);GLES20.glVertexAttribPointer(pos,2,GLES20.GL_FLOAT,false,0,vertices);GLES20.glVertexAttribPointer(uv,2,GLES20.GL_FLOAT,false,0,coords);
                // One bounded readback pair per export, never during native recording.
                boolean measure=!sampled&&w>=32&&h>=32;ByteBuffer before=null;int x=(w-32)/2,y=(h-32)/2;
                if(measure){sampled=true;try{draw(0);before=VlogGl.sample(x,y,32,32);}catch(RuntimeException e){sampleStatus="readback_failed";}}
                draw(VlogFilterPolicy.strength(settings));VlogGl.check();frames++;
                if(before!=null){try{metrics=VlogPixelMetrics.compare(before,VlogGl.sample(x,y,32,32),1024);sampleStatus="same_input_shader_output";}catch(RuntimeException e){sampleStatus="readback_failed";}}
            }catch(RuntimeException e){bypass="draw_failed";throw new VideoFrameProcessingException(e);}finally{GLES20.glDisableVertexAttribArray(pos);GLES20.glDisableVertexAttribArray(uv);}
        }
        @Override public void release() throws VideoFrameProcessingException {try{GLES20.glDeleteProgram(p);}finally{super.release();}}
    }
}
