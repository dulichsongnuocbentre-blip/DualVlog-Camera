# DualVlog project state — 0.0.3.1 RC1

- Packaged: 0.0.3.1 Media3 Lint Hotfix RC1 / versionCode 6.
- Last accepted on device: 0.0.2.2 RC1 (user reported good).
- Baseline: 0.0.3 RC1 ZIP SHA-256 `9911de772299c8f76ddd9e4a7d2fc3378fba283d2ec109cb207b3a8362c0007f`.
- Target: Redmi Note 14 4G / MT6789 / Android 14 / Mali-G57 MC2.
- Build #13 compiled Java and assembled APK, but failed lint and skipped artifact upload. First reported cause: class-wide UnstableApi propagation.
- Fix: scoped androidx.annotation.OptIn in MainActivity, version update, lint diagnostics artifact on failure. No dependency upgrades or runtime algorithm changes. No lint suppression. No new permissions/database changes.
- Preserved: GPU Beauty, raw capture, preview/PiP, orientation, A/V normalization, export, gallery, diagnostics and previous Beauty limitations.
- QA: 947 host assertions; Java syntax, XML/YAML checked; Android build/Lint and device tests pending. Full original Lint report not available, remaining errors possible. Remote GitHub not modified.
- Next: upload complete source and workflow, verify CI success and test raw + Beauty on device. Only then proceed to Food Beauty.
