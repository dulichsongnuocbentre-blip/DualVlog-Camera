# QA — 0.0.2 RC1

Baseline: 0.0.1 source ZIP và báo cáo thiết bị của người dùng. Giữ applicationId và dependencies. Thay đổi 4 file Java/runtime cũ hoặc liên quan (MainActivity, Recorder, Probe; manifest đổi label), thêm GuideView, MediaFiles, VideoPolicy, tests/VideoPolicyTest. Cập nhật app/build.gradle, workflow, README, QA, QA_RESULT, PROJECT_STATE. Không xóa tệp baseline; thay thế logic cũ trong MainActivity/Recorder. Không database.

## Đã chạy thực tế ở môi trường tạo gói
- JDK JavacTask.parse Java 17: 6 file ứng dụng, không lỗi cú pháp. Không type-check API Android/Media3.
- Host compile/run VideoPolicy + VideoPolicyTest: 15 assertions PASS, gồm lỗi 1920x1088 xoay 90, exact size, 720p, A/V endpoints, FPS và downgrade.
- XML parse: 3 file PASS.
- YAML parse: PASS, kiểm tra đường dẫn artifact và host tests step.
- ZIP integrity/checksum: kiểm tra khi đóng gói.

## Chưa chạy
- Gradle assembleDebug / lintDebug / APK signing: môi trường không có Android SDK/Gradle và DNS tải SDK không khả dụng. Workflow mới chưa chạy trên GitHub.
- Camera2 session preview/record, preview orientation/mirror/crop parity, encoder exact FHD, HD fallback, remux A/V, MediaStore, 5 phút, nhiệt, permission denial/background/cancel, update signing: chưa test thực tế.
- Chưa đo GPU, chưa kiểm chứng hình ảnh/âm thanh thật. Face/Food Beauty chưa có.

## Rủi ro / quyết định
- Dùng MediaRecorder thay vì tự viết MediaCodec/AudioRecord để giữ phạm vi nâng cấp; không biết tên encoder lúc ghi. Preview thêm surface có thể ảnh hưởng FPS. Auto chỉ giảm cho lần sau, không đổi size trong clip, không tự tạo frame.
- Full HD exact không bảo đảm; nếu encoder vẫn xuất lệch, fallback HD đúng tỷ lệ. Crop metadata chỉ được chấp nhận khi hợp lệ; phải xác minh trên thiết bị. Audio endpoint trim không chữa drift; nội dung lip-sync cần kiểm tra trực quan. Nếu A/V chưa đạt, UI cảnh báo, không đánh dấu pass.
- Debug signing chưa cố định, không xóa nguồn tự động. Không chạy background export; tránh mất bản gốc. Failed temp files giữ lại có thể chiếm bộ nhớ. Báo cáo chỉ giữ 20 sự kiện. Chỉ gallery lần xuất gần nhất được liệt kê trong app; gallery hệ thống giữ toàn bộ các file đã publish.
