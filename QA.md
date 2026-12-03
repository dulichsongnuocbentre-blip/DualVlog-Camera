# QA — 0.0.3.2 RC1

Executed on host: VideoPolicy 15; PreviewLayout 337; OrientationAuthority 259; BeautyPolicy 336; RecordingTimestampAuthorityTest 9020 (includes 9000 synthetic frames and actual timestamp fixtures). Total 9967 assertions. Java parser 20 files (syntax only); XML 13; YAML parse. RAW/COPY/EFFECT vertex-fragment compilation and link on OpenGL ES 3.2 Mesa llvmpipe. These are not device tests. No Android SDK/Gradle available locally, so Android type/API compile, Lint and APK creation not run. No physical Redmi access. No assertion of visual or audio sync quality. Legacy source MP4 bytes unavailable; remux path not tested on actual files.

Host fixtures cover 75,036-second old video epochs, repeated/backward PTS rejection, new recording reset, 5-minute synthetic frame series, short session no downgrade, threshold logic, preset limits. No sample-frame generation. Adaptive preferences/lifecycle integration and Android MediaMuxer are not exercised by host tests.

Preserved: orientation policy and preview geometry, CameraControls/GuideView, Probe, BeautyEncoderSurface EGL, manifest, dependency versions; modified Recorder, DualPreview, MainActivity, BeautyGl, BeautyPolicy, BeautySheet, VideoPolicy, MediaFiles. Verify via QA_RESULT.json. Changes do not constitute guarantee of Android build success.
