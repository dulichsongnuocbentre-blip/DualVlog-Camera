# QA — 0.0.2.2 RC1

Host checks performed: `javac` + `java` for VideoPolicyTest (15), PreviewLayoutTest (337), OrientationAuthorityTest (259). Total 611 assertions. Orientation fixtures are synthetic matrices, including rear and front native rotation, raw GL flip, front reflection and crop inset. Not actual Redmi matrices. Java compiler parse-only (13 files), XML parse (12 files), YAML parse. No Android symbol resolution, Android lint, Gradle build, APK creation or runtime testing performed.

Required device acceptance: both cameras upright, readable asymmetric text without reflection, 3 layout modes, PiP toggle and swap during recording, two exports compared to preview, actual FPS/A-V sync/thermal comparison to 0.0.2, gallery, copy latest JSON. Exact FOV parity remains unverified (separate preview/record surfaces and optional EIS). Full HD may fall back to HD as before. The orientation heuristic assumes a direct camera SurfaceTexture with GL flip and 90/270 sensor orientation, and does not infer arbitrary vendor transforms. No automatic fallback preview. Debug signing remains unresolved.

## Host test command
See `.github/workflows/build.yml`. Final remote run must pass Android build/lint before installing.
