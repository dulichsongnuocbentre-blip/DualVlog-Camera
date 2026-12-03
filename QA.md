# QA — 0.0.2.1 RC1
Baseline ZIP: DualVlog_Camera_0.0.2_RC1_SOURCE.zip, SHA-256 395bd7e1c2c19564370b7bc96311f6db77b827f12df1522465ac4b59cea4b427 (đã kiểm tra trùng tệp checksum baseline).
Người dùng xác nhận 0.0.2 quay mượt, âm thanh rõ, xuất hai video đúng tỷ lệ; không có báo cáo số liệu định lượng. Candidate 0.0.2.1, versionCode 3.

## Đã thực hiện tại môi trường tạo gói
- Host javac / java: VideoPolicyTest 15 PASS, PreviewLayoutTest 337 PASS. 352 assertions, không phải 352 bài kiểm thử Android. Geometry: 4 vùng màn hình, 3 nguồn, 3 chế độ, mini show/hide, bounds/hit, UV crop/rotations.
- JDK JavacTask.parse Java 17: 10 tệp Java (8 runtime + 2 tests) không lỗi cú pháp. Không type check Android/Media3.
- XML 3 tệp parse, YAML parse và đường dẫn host test/artifact kiểm tra. JSON QA parse, ZIP integrity và SHA-256 kiểm tra lúc đóng gói.
- So sánh bytes baseline: Recorder, MediaFiles, Probe, VideoPolicy, manifest, styles, dependencies (không tính versionCode/Name) giữ nguyên. Không xóa tệp runtime. Thêm DualPreview.java, PreviewLayout.java, PreviewLayoutTest.java. Sửa MainActivity.java, GuideView.java, app/build.gradle, .github/workflows/build.yml, README, QA, QA_RESULT, PROJECT_STATE. Không DB.

## Chưa kiểm thử
- Android SDK/Gradle không có trong môi trường này: chưa assembleDebug, lintDebug, chưa có APK hoặc chạy GitHub Actions.
- Cần chạy thực tế OpenGL OES shader và lifecycle, preview transform/front/back, ảnh chính/phụ trùng bố cục đầu ra, giữ texture khi hoán đổi, FPS/nhiệt/độ trễ, audio, export, gallery history/thumbnail/share, report copy, retry only missing, update signing. Không khẳng định không hồi quy FPS khi chưa đo.
- Texture input có thể mất khi EGL context/surface bị tái tạo; runtime cần test. Nếu GPU preview lỗi có thông báo lỗi; chưa có fallback TextureView trong RC1.
- Không có chính sách backup nguồn riêng hoặc ký APK cố định; không gỡ khi còn dữ liệu. Thư viện app chỉ tối đa 24 video lịch sử, hệ thống giữ video đã publish. Có thể không đọc lịch sử nếu MediaStore/provider hạn chế. Mọi thất bại export vẫn giữ nguồn, file tạm lỗi có thể chiếm dung lượng (hành vi cũ).
- Bố cục preview dùng center crop toán học, sensor orientation và SurfaceTexture matrix; chưa xác nhận camera HAL có transform/FOV/mirror khác so với đầu ra. Không claim preview parity tuyệt đối. GPU shader preview chưa phải beauty. Không chạy PIP ngoài ứng dụng.
