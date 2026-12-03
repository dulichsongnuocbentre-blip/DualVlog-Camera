package com.dualvlog.diagnostics;

/** Portrait-locked camera preview. Direct camera SurfaceTexture normally contains the
 * camera rotation and front mirroring, in addition to the GL vertical flip.
 * This policy avoids applying a second quarter-turn. The axis test is a device-specific
 * heuristic for the Note 14's 90/270-degree cameras, not general HAL calibration. */
final class OrientationAuthority {
    static int normalize(int degrees){return ((degrees%360)+360)%360;}
    static boolean quarterTurn(int degrees){int r=normalize(degrees);return r==90||r==270;}
    static float uprightAspect(int width,int height,int sensor){return quarterTurn(sensor)?(float)height/width:(float)width/height;}
    static boolean axesSwapped(float[] m){return Math.abs(m[1])+Math.abs(m[4])>Math.abs(m[0])+Math.abs(m[5]);}
    static float determinant(float[] m){return m[0]*m[5]-m[1]*m[4];}
    static int residualRotation(int sensor,float[] m){return quarterTurn(sensor)&&!axesSwapped(m)?normalize(sensor):0;}
    // A normal SurfaceTexture GL Y flip has negative determinant. An additional reflection
    // changes the sign. For the target front camera remove horizontal preview mirroring
    // to match the non-mirrored MediaRecorder output. Verify with readable text on device.
    static boolean undoMirror(boolean front,float[] m){return front&&determinant(m)>0;}
    static float[] uv(float sourceAspect,float targetAspect,int residual,boolean undoMirror){
        return PreviewLayout.uv(sourceAspect,targetAspect,residual,undoMirror);
    }
}
