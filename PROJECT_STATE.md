# DualVlog project state

- Current packaged version: 0.0.3 RC1 / versionCode 5 (source candidate).
- Last user-confirmed working device version: 0.0.2.2 RC1.
- Baseline ZIP SHA-256: `c2c793fc2dfc9b8393e56cbcc7cc7af86e35d3675c14125249f442837c99c35c`.
- Architecture: Camera2 + OpenGL ES; raw MediaRecorder path retained, Beauty OES → upright RGBA → preview/encoder window; Media3 export unchanged.
- Target: Redmi Note 14 4G, Android 14 API 34, MT6789 / Mali-G57 MC2.
- New: native vector Beauty icon/sheet; local skin mask and Camera2 face ROI; three real shader settings; separate Auto profile and adaptive shader taps; copyable diagnostic metrics.
- Intentional limitations: Beauty settings locked during recording; EIS and extra export brightening off for Beauty source; no eye/teeth/shape effects, no ML landmarks; face detection availability unknown; explicit raw-mode fallback.
- QA: 947 host assertions passed; 18 Java syntax parses; 13 XML parses; YAML; three GLES programs compile/link on Mesa software. Android build/Lint/APK/device not run.
- No new dependencies; no database change; no remote repo modification.
- Next: GitHub build and Redmi Note 14 raw + Beauty acceptance, then Food Beauty only if stable.

## Files added (6)
- `app/src/main/java/com/dualvlog/diagnostics/BeautyEncoderSurface.java`
- `app/src/main/java/com/dualvlog/diagnostics/BeautyGl.java`
- `app/src/main/java/com/dualvlog/diagnostics/BeautyPolicy.java`
- `app/src/main/java/com/dualvlog/diagnostics/BeautySheet.java`
- `app/src/main/res/drawable/dv_beauty.xml`
- `tests/BeautyPolicyTest.java`

## Modified (9)
- `.github/workflows/build.yml`
- `PROJECT_STATE.md`
- `QA.md`
- `QA_RESULT.json`
- `README.md`
- `app/build.gradle`
- `app/src/main/java/com/dualvlog/diagnostics/DualPreview.java`
- `app/src/main/java/com/dualvlog/diagnostics/MainActivity.java`
- `app/src/main/java/com/dualvlog/diagnostics/Recorder.java`

## Preserved (26)
- `.gitignore`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/dualvlog/diagnostics/CameraControls.java`
- `app/src/main/java/com/dualvlog/diagnostics/GuideView.java`
- `app/src/main/java/com/dualvlog/diagnostics/MediaFiles.java`
- `app/src/main/java/com/dualvlog/diagnostics/OrientationAuthority.java`
- `app/src/main/java/com/dualvlog/diagnostics/PreviewLayout.java`
- `app/src/main/java/com/dualvlog/diagnostics/Probe.java`
- `app/src/main/java/com/dualvlog/diagnostics/VideoPolicy.java`
- `app/src/main/res/drawable/dv_cancel.xml`
- `app/src/main/res/drawable/dv_flip.xml`
- `app/src/main/res/drawable/dv_gallery.xml`
- `app/src/main/res/drawable/dv_guides.xml`
- `app/src/main/res/drawable/dv_pip.xml`
- `app/src/main/res/drawable/dv_record.xml`
- `app/src/main/res/drawable/dv_settings.xml`
- `app/src/main/res/drawable/dv_stop.xml`
- `app/src/main/res/drawable/dv_swap.xml`
- `app/src/main/res/drawable/ic_app.xml`
- `app/src/main/res/values/styles.xml`
- `build.gradle`
- `gradle.properties`
- `settings.gradle`
- `tests/OrientationAuthorityTest.java`
- `tests/PreviewLayoutTest.java`
- `tests/VideoPolicyTest.java`

## Deleted (0)
