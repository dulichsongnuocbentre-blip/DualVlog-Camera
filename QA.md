# QA 0.0.3 RC1

## Actual host QA
- Java 17 compatible host logic compiled and executed using JDK 21 `javac --release 17`: VideoPolicy 15, PreviewLayout 337, OrientationAuthority 259, BeautyPolicy 336 assertions (947 total).
- Java syntax parse via JDK compiler parse API: 18 files (does not resolve Android/Media3 symbols).
- XML 13 files, workflow YAML, QA JSON and package integrity checks.
- Actual shader compile/link: RAW, COPY, EFFECT programs with GLES via Mesa llvmpipe OpenGL ES 3.2 surfaceless context, with GL_OES_EGL_image_external available. This is not an Android or Mali driver test; no real camera frames rendered.
- Baseline comparison: see PROJECT_STATE.md. Recorder, DualPreview, MainActivity intentionally changed. MediaFiles, Probe, VideoPolicy, OrientationAuthority, PreviewLayout, GuideView, CameraControls and AndroidManifest preserved byte-for-byte.

## Not executed
Android SDK/Gradle build, Android lint, APK signing, runtime Camera2, GPU capture/EGL encoder surface, face mapping/calibration, color, actual frame pacing, A/V, temperature, long-session and preview-output parity. No remote repository modifications. Do not represent the candidate as production ready.

## Runtime risk / rollback
New Beauty path reuses preview EGL context with encoder window; Android hardware EGL recordable config, camera sensor timestamps and MediaRecorder muxing must be tested. Off bypasses processing/encoder route but EGL config chooser and Activity changed; raw regression test still mandatory. If error, disable Beauty; if camera remains unusable, revert to known-good 0.0.2.2 APK (protect app-private media first). Camera2 face ROI uses crop/rotation heuristic; fallback central skin region is not face detection. EIS intentionally off in Beauty path. Face control settings frozen while recording. No runtime claim of exact preview/record color parity.
