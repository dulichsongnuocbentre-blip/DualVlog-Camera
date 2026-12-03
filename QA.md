# QA 0.0.3.1 — Media3 Lint Hotfix RC1

## Evidence from original CI
- Build #13: https://github.com/dulichsongnuocbentre-blip/DualVlog-Camera/actions/runs/47029125675/job/143989338957
- Java compile and assembleDebug passed; lintDebug failed (30 errors, 36 warnings). First error: BeautySheet.java:12, UnsafeOptInUsageError on MainActivity. Full Lint report not available in log.
- APK upload skipped. Host tests 947 passed in original CI.

## Current package tests (executed)
- PASS 15 host policy assertions
- PASS 337 preview layout assertions
- PASS 259 orientation assertions (synthetic matrices; not device data)
- PASS 336 beauty policy assertions (synthetic geometry; not GPU runtime)
- Parsed 18 Java files using javac syntax parser (no Android symbol resolution), 13 XML files, workflow YAML.
- Checked all Java sources for Media3 annotations/usages: only MainActivity contains Media3 references; corrected class-level opt-in. No global suppression or disabled lint.
- Verified MainActivity differs only by annotation and version; all other Java files are byte-identical.
- Workflow preserves assembleDebug and lintDebug; uploads lint diagnostics on failure, not the failed APK.

## Not run / limitations
- No Android SDK/Gradle in local environment. New build/Lint/APK not verified; full list of original 30 errors not available. Other Lint issues may remain. Shader tests not repeated (unchanged code). Runtime Face Beauty, camera, performance, A/V and actual export still need device tests. No remote repository change.
- Node.js/action deprecation warnings deliberately not addressed in this narrowly scoped hotfix; versions stay as previously working. Debug signing key not fixed; protect private videos before uninstall.
