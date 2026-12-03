# DualVlog Project State

- Candidate: 0.0.2.2 RC1, versionCode 4, Android 14 / Redmi Note 14 4G / MT6789.
- Baseline package: DualVlog_Camera_0.0.2.1_RC1_SOURCE.zip, SHA-256 `5b69b74874379085b157fec37321656f23226ac46064dcc6de0fb5bd648b8c86`.
- Last user-confirmed stable capture/audio/dual export: 0.0.2. Last observed installed version 0.0.2.1, sideways rear preview screenshot.
- New: OrientationAuthority, CameraControls, vector icons and orientation fixtures; fix candidate for redundant quarter-turn; compact UI; matrix report. Preserved recorder, MediaFiles, Probe, VideoPolicy, manifest, dependencies. No deleted files or database changes.
- QA: 611 host assertions pass; syntax/XML/YAML parsed; Android build/lint/runtime not run. No GitHub modification. ZIP SHA-256 provided in companion checksum file.
- Outstanding: validate native front/rear transform and preview/output parity; FPS and audio regression; stable signing; if accepted, 0.0.3 Face Beauty, then 0.0.4 Food Beauty. No beauty in this package.
