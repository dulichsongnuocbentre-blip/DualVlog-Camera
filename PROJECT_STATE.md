# PROJECT STATE — 0.0.3.6 RC1
- Baseline nguồn đã kiểm tra: 0.0.3.5, versionCode 10. Bản 0.0.3.5 đã ghi camera sau 1920x1440, 29.9235 FPS, 0 frame thiếu ước tính, 2/2 Full HD; người dùng báo hiệu ứng không thấy. Chưa nghiệm thu camera trước/quay dài.
- Gói mới: 0.0.3.6, versionCode 11, package com.dualvlog.diagnostics, Media3 1.5.1. Chưa xác nhận triển khai APK.
- Quyết định: Native capture bất biến; một shader SDR dùng chung preview/export; 5 taps (1 khi Gốc); bảo vệ màu da heuristic, làm mịn nhẹ và chi tiết cục bộ, không AI. Giữ nguyên Recorder, MediaFiles, Probe, OrientationAuthority, PreviewLayout, VideoPolicy, CameraControls từng byte.
- Có preview tắt riêng, so sánh, đo GPU một lần khi yêu cầu, đo một lần mỗi export và đếm draw; không công bố export filter nếu không có frame xử lý. Không lặng lẽ bỏ qua HDR. Giữ nguồn và media cũ; không thay khóa ký.
- QA: 6306 host assertions, parse 19 Java, 13 XML, YAML, GLES software link 2 variants and synthetic rendering. Không có SDK/Gradle Android, chưa build/Lint, chưa chạy trên Mali-G57. Mẫu đo không phải decoded MP4 comparison. Xem QA.md/QA_RESULT.json.
- Tiếp theo: build/Lint trên GitHub; xác minh 2 camera, preview/export màu thật, đồng bộ khẩu hình, FPS 29–30, quay dài, nhiệt, fallback và xuất lại. Không đưa AI trở lại.
