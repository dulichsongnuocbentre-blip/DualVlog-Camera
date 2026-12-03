# DUALVLOG PROJECT STATE
- Candidate: 0.0.2.1 RC1 source package; versionCode 3, same applicationId `com.dualvlog.diagnostics`.
- Last device-confirmed release: 0.0.2 RC1 (user confirms smooth recording, clear sound, two valid ratios). No numeric QA report for 0.0.2 supplied.
- Target: Redmi Note 14 4G / MT6789, Mali-G57 MC2, Android 14 API 34, 6 GB RAM. GitHub repo DualVlog-Camera; no changes made remotely in this turn.
- Baseline archive SHA-256 395bd7e1c2c19564370b7bc96311f6db77b827f12df1522465ac4b59cea4b427.
- Preserve 0.0.2 Recorder and MediaFiles/Probe/VideoPolicy; change preview from TextureView to one OES texture, two viewports, compact native UI, mini left, instant swap, remembered layout, gallery thumbs/history, scoped diagnostics, partial retry. No Face/Food Beauty yet. Camera worker/encoder pipeline stays baseline; MainActivity session lifecycle changed for GL.
- Host QA 352 assertions PASS, syntax/XML/YAML PASS. No Android build or runtime. Preview rotation/FOV and performance acceptance pending. Debug signing remains open. No deleted runtime files or database migrations. See QA.md and README.md.
- Next: upload source + workflow; Actions build; test actual capture, output and UI against 0.0.2 baseline; copy recent session report. Only then 0.0.3 real-time Face Beauty and 0.0.4 Food Beauty.
