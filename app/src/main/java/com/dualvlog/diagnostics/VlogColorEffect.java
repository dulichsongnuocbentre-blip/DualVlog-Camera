package com.dualvlog.diagnostics;
import androidx.media3.effect.RgbMatrix;
/** One static color transform in the existing Media3 export pipeline; SDR only. */
@androidx.annotation.OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
final class VlogColorEffect implements RgbMatrix {
    private final float[] matrix;
    private final boolean active;
    VlogColorEffect(VlogFilterPolicy.Settings settings){matrix=VlogFilterPolicy.matrix(settings);active=settings.active();}
    @Override public float[] getMatrix(long presentationTimeUs,boolean useHdr){return (useHdr?VlogFilterPolicy.matrix(VlogFilterPolicy.ORIGINAL):matrix).clone();}
    @Override public boolean isNoOp(int inputWidth,int inputHeight){return !active;}
}
