# DualVlog Camera 0.0.3.4 — Natural Beauty V4 RC1

Target: Redmi Note 14 4G / Android 14 / MT6789 / Mali-G57. Full source package, Java 17, Gradle 8.9, Android SDK 35. No APK included.

## Build
Upload contents of this folder to the existing GitHub repository, including `.github/workflows/build.yml` (replace the old workflow). GitHub Actions runs host assertions, assembleDebug and lintDebug; APK artifact `DualVlog-0.0.3.4-debug` on success. The first build fetches bundled ML Kit face-detection 16.1.7 from Google Maven. Model bundled in APK, no runtime download intended. The manifest continues to remove INTERNET permission; merged manifest and offline runtime are not verified here. Debug signing keys may differ; do not uninstall if private recordings must be retained.

## Changes
- AI analyzes the same upright unmirrored camera texture used by Beauty, avoiding another Camera2 output surface. GPU downsamples to long edge 480 (360x480 for 4:3); a bounded glReadPixels feeds one asynchronous bitmap task. No images saved. Target dispatch 5 Hz preview, 4 Hz recording, ~2.2 Hz in reduced quality; actual inference throughput may be lower.
- Bundled ML Kit FAST contour mode, one prominent face. Contours provide face bounding ellipse and eye/brow, lip, nose regions; not a full polygon mask, not separate ML landmark mode, not identity recognition. Temporal smoothing and short hold, expires after 800 ms; no effect without valid AI result. Camera2 face output retained as diagnostic only. No AI detection when Beauty disabled. Detector closed on disposal; in-flight task allowed to finish and stale results discarded.
- V4 adaptive sampling up to ~11.6 px, 2 or 6 neighbor samples, soft skin mask, eye/brow and lip protection, reduced nose smoothing, bounded luma and tone. No face returns original image. No direct whitening blend. Original comparison remains preview-only and does not suspend detection. Three sliders/presets preserved; migrated Beauty settings reset once to safe defaults, initially off. New AI status in existing profile line.
- Recorder, timestamp, encoder EGL, MediaFiles, Probe, orientation, crop and export logic preserved from 0.0.3.3. No EIS on Beauty. AI changes GL workload, so performance and recording require regression testing.
- Diagnostics: AI detector/source, lifetime submitted/completed/error counts, last latency/error, contour point count, feature protection flag; mapped face and sample comparison retained. Sample skin coverage is approximate, not exact mask coverage.

## Device acceptance
Enable airplane mode, open camera before and after toggling Beauty. Wait for AI status, test both cameras with a clear face in good light. Test 0 and 100 individually, then Vlog preset, compare original, request preview sample, then record 15–30 seconds with speech/clap. Confirm both outputs correct orientation, visible natural effect, audio, timestamps, actual FPS and no face/no effect. Repeat for 5 minutes if short tests pass. Report JSON and visual feedback. If AI slow, measure readback/inference and FPS before adding features. If failure, turn Beauty off and preserve original recordings. See QA.md.
