# DualVlog Camera 0.0.2.2 RC1 — Redmi Note 14 Edition

Unified Camera Orientation Authority, GPU Texture Transform Correction, Dual Preview & Export Visual Parity, Premium Minimal Icon Workspace, Adaptive Control Hierarchy — Performance First RC1

Source candidate, not an APK. Android 14 / MT6789 / portrait-locked app. Baseline 0.0.2.1 RC1; 0.0.2 capture/export was accepted by user. 0.0.2.1 device screenshot showed a sideways rear preview.

## Changes
- Direct Camera2 SurfaceTexture supplies a native transform. Classify axis swap before applying residual sensor quarter-turn, preserve texture crop/translation and GL flip. Front reflection correction uses determinant sign to target the existing non-mirrored recorded output. This is a target-device heuristic for 90/270-degree sensors, not universal HAL orientation calibration. A runtime check with readable text is mandatory.
- Center-crop using upright aspect ratio shared by both GL viewports; same crop policy as existing Media3 Presentation. No recorder, A/V normalization or encoder change. EIS and driver-specific field-of-view differences may remain.
- Replace seven large text/record controls with shared native ImageButton/vector resources, 48–52dp auxiliary targets, 76dp record control. Selected layout uses mint, record red. Long-press tooltips and accessibility descriptions. No placeholder beauty/flash buttons.
- Compact header, single quality label, compact status, thinner guides. Existing gallery and diagnostics retained; latest report includes actual observed matrix, residual rotation, mirror decision. No extra camera, bitmap readback, dependencies, or network permissions.

## GitHub build
1. Extract this ZIP. Upload the contents (not enclosing folder) to the existing main branch, especially app, tests and root documentation/configuration. Update `.github/workflows/build.yml` with the included file. Both uploads trigger builds; final successful run must contain all changes. No need for a new repository.
2. Actions → Build diagnostic APK → most recent run for final commit. Workflow runs host tests, assembleDebug and lintDebug, then publishes artifact `DualVlog-0.0.2.2-debug`.
3. Extract downloaded artifact ZIP, install `app-debug.apk`. Same application ID, versionCode 4. Debug signing key may differ between GitHub runners; do not uninstall old app until you have saved necessary data. APK update signing not solved in this release.

## Runtime acceptance
- Hold phone upright, EIS off, Auto; test back then front with a sheet containing TOP / LEFT / RIGHT and asymmetric markings. Check upright text and no mirror in 9:16, 16:9, PiP and guides. Then record and compare output with preview framing. Check 9:16 and 16:9 actual resolutions, no stretch or overlay, audio sync, playback.
- Switch main/mini and hide/show while recording; ensure recording doesn't restart. Compare FPS and thermal state with 0.0.2 in similar light/profile; 15–30s first, then 5min only after passing.
- Settings → Chẩn đoán kỹ thuật → Sao chép báo cáo lần quay gần nhất. Report includes `preview_transform_at_stop` and `preview_transform_now`; no frame image is sent. If issue persists, send screenshot plus latest JSON from each camera.
- No fallback to TextureView included; if GPU/visual acceptance fails, return to accepted 0.0.2 (backup data first) and use reports for next hotfix.

No beauty processing, camera change mid-recording, or new audio processing in this release. No Android build/lint/device test performed locally; GitHub repo not changed.
