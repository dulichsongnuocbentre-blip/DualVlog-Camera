# DualVlog project state — 0.0.3.2 RC1
- Target Redmi Note 14 4G, MT6789, Mali-G57 MC2, Android 14. Native Java 17, Camera2, OpenGL ES, MediaRecorder, Media3.
- Source baseline: 0.0.3.1 Lint Hotfix RC1 (actual supplied ZIP). Stable runtime baseline: 0.0.2.2 (user confirmed). 0.0.3.1 runtime: GPU source ~29.54/29.86 FPS, two short sessions, disjoint video PTS ~75036 s vs audio 0; normalization fails; user reports white mask.
- Candidate 0.0.3.2: session-relative PTS, start/stop barrier, Natural Beauty V2, detail slider, comparison preview, guarded old-source recovery, adaptation stability, timeline integrity checks. Existing UI, rotation, PiP, encoder/export architecture preserved; Media3 OptIn retained.
- VersionCode 7; no dependencies added; no repository modified. APK/Lint/device testing pending.
- Risks: MediaRecorder audio clock opaque, first-frame offset estimated by arrival; legacy recovery estimates initial sync, irreversible baked effect; skin/edge mask not semantic landmarks; GPU runtime untested; debug signing persistence not solved. No auto upshift; no EIS for Beauty. Source may be private and lost if uninstalling.
- Next: verify fresh recording and both outputs, visual quality in varied lighting, 5-minute drift/FPS and camera front face detection. Only then Food Beauty.
