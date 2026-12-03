# DUALVLOG PROJECT STATE
- Candidate 0.0.2 RC1, source ZIP; chưa có APK build từ bản này.
- Last device-confirmed installed: 0.0.1 RC1 (người dùng gửi ảnh và JSON).
- Target Redmi Note 14 4G, Android 14, MT6789, arm64. Repo người dùng: DualVlog-Camera; không sửa remote từ phiên này.
- Baseline: 0.0.1 source, SHA256 b96af74961b43b387299f41c58ca3566568ff321eaedf1c0c34edfef5d2e1e2b. Workflow dùng bản fix SDK v4.0.3 từ hội thoại.
- Findings 0.0.1: 18.81 FPS source 2560x1920 EIS on, start/end A/V offsets, 1088 aligned output rejection, hardware export confirmed.
- 0.0.2: preview Camera2 TextureView, dual overlay, adaptive next-capture profile, stop ordering/overlap trim, exact-dimension check, HD fallback, auto sequential independent publish, latest output/source viewing, report capture.
- Host QA: 15 assertions PASS; Java syntax/XML/YAML PASS. Android build/runtime unverified. See QA.md.
- Next: run GitHub Actions; install if signing compatible; collect front/back runtime reports; verify 30 FPS, exact dimensions and A/V. Then Face/Food Beauty.
