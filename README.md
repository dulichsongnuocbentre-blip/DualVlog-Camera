# DualVlog Camera 0.0.2 — Redmi Note 14 Edition

**Native Live Camera Preview, Adaptive 30FPS Capture, Dual Aspect Ratio Precision, Audio Synchronization, Automatic Export & Media Gallery RC1**

Trạng thái: source candidate; chưa build Android/Lint/APK trong môi trường tạo gói, chưa chạy trên điện thoại. Không phải bản production.

## Baseline và bằng chứng
- ZIP 0.0.1 RC1: SHA-256 `b96af74961b43b387299f41c58ca3566568ff321eaedf1c0c34edfef5d2e1e2b`.
- Redmi Note 14 4G, 24117RN76O, MT6789, Android 14/API 34, RAM 6 GB. Giữ applicationId `com.dualvlog.diagnostics`, Java 17, Media3 1.5.1, AGP 8.7.3, Gradle 8.9, compileSdk 35, min/targetSdk 34. versionCode 2/versionName 0.0.2.
- Báo cáo thực tế 0.0.1: camera sau 2560x1920 + EIS, 18.81 FPS trong track, 216 sample, 128 khung thiếu ước tính; A/V start -507300 us, last +1566800 us; encoder xuất `c2.mtk.avc.encoder` hardware; 1920x1088 rotation 90 bị từ chối, không có kết quả 16:9. Không kết luận nguyên nhân FPS chỉ do phần cứng hay EIS.

## Cách cập nhật GitHub Actions (không CLI)
1. Giữ bản sao báo cáo, các video và ZIP cũ. Trên GitHub mở repository DualVlog-Camera, nhánh main, Code > Add file > Upload files. Giải nén ZIP này và kéo **thư mục app, tests** cùng các file `README.md`, `QA.md`, `QA_RESULT.json`, `PROJECT_STATE.md`, `build.gradle`, `gradle.properties`, `settings.gradle` từ bên trong DualVlog-0.0.2 vào gốc repo. Không tạo thư mục lồng DualVlog-0.0.2. Không tải nguyên ZIP.
2. Mở `.github/workflows/build.yml` trên nhánh main, dùng nút Edit thay toàn bộ bằng file tương ứng trong ZIP. Workflow đã giữ setup-android v4.0.3 + platform-tools và Ubuntu 24.04, bổ sung host tests và tên artifact 0.0.2. Nếu tải file workflow cùng đợt được thì không cần làm lại. Chỉ chạy sau khi cả app và tests có trên main.
3. Commit vào main. Actions tự chạy vì push. Mở lần chạy mới nhất, kiểm tra host policy tests, assembleDebug, lintDebug và upload artifact.
4. Khi xanh, Artifacts > DualVlog-0.0.2-debug > tải ZIP > giải nén app-debug.apk. Nếu lỗi build thì xem job build, gửi log hoặc link run. Không đổi Gradle tùy ý.
5. Cài APK trên điện thoại. Debug keystore mặc định trên các runner có thể khác nhau; nếu Android báo chữ ký khác, **không gỡ 0.0.1 trước khi sao lưu báo cáo và video cần giữ**. Video nguồn trong thư mục riêng có thể mất khi gỡ; bản 0.0.1 chưa có nút xuất riêng nguồn. Nếu nguồn cũ cần giữ, tạm dừng và ưu tiên phương án cứu dữ liệu/giữ chữ ký; không hứa truy cập được file riêng từ Android thông thường. Video MediaStore công khai có thể còn. Chưa triển khai signing key cố định; không lưu key cá nhân vào repo public.

## Sử dụng và thử nghiệm
- Cấp quyền Camera và Micro. Mặc định camera trước, điện thoại giữ dọc. Có preview TextureView, khung xanh lá 9:16, xanh dương 16:9; chọn camera trước/sau trước khi quay.
- Cài đặt: Auto mặc định 1920x1440 nếu camera công bố và có preview cùng tỷ lệ, EIS mặc định tắt. Có chọn nguồn thủ công để benchmark 1944x1944, 2560x1920, 2592x1944 nếu công bố; không phải mọi kích thước đều có trên camera sau. Camera2 + MediaRecorder giữ nguyên engine; preview là stream cùng tỷ lệ thấp hơn. FOV/stabilization/mirror thực tế cần xác nhận; khung hướng dẫn chưa cam kết pixel-perfect giữa preview và file.
- Bấm Quay, chờ REC, quay 15–30 giây ở nơi đủ sáng, nói và vỗ tay một lần. Bấm Dừng. Nếu bật tự xuất (mặc định), xử lý và lưu hai video độc lập; giữ màn hình/app mở. Có Hủy xuất. Tắt tự xuất nếu muốn kiểm tra nguồn trước.
- Auto ghi nhận FPS thật từ sample và khung thiếu ước tính. Với clip từ 3 giây, nếu không đạt 29 FPS/<=1% missing, chọn cấu hình thấp hơn ở lần quay Auto tiếp theo (riêng từng camera/EIS); không chèn frame giả, không hứa 30 FPS trong lần quay hiện tại. Có thể thử lại với nguồn vuông trên camera trước. Không cam kết Full HD gốc nếu nguồn nhỏ; có thể upscale.
- Stop MediaRecorder trước khi dừng lặp camera, ghi và kiểm tra A/V PTS. Nếu lệch mép >50ms, remux vùng thời gian giao nhau, bắt đầu tại keyframe, giữ timestamp tương đối, không kéo giãn audio. Có thể mất vài giây đầu/cuối. Không sửa được drift hay chứng minh lip-sync bằng PTS. Nếu remux không an toàn, dừng xuất và giữ nguồn. Kết quả có lệch mép >50ms vẫn có thể được lưu nếu đúng kích thước/track và được gắn nhãn kiểm tra A/V (không phải pass sync).
- Xuất Media3 H264/AAC tuần tự. Tắt fallback kích thước ngầm; xác minh crop metadata nếu có và rotation; 1088 hiển thị thực không được coi là 1080. Nếu Full HD thất bại, thử HD đúng tỷ lệ 720x1280 / 1280x720, nhãn đúng kích thước, không gọi HD là Full HD. Không đảm bảo hai file cùng chất lượng hoặc FHD trước test. File hợp lệ được lưu từng cái trong Movies/DualVlog. Lỗi một tỷ lệ không ngăn tỷ lệ kia. Thư viện trong app hiện danh sách lần xuất gần nhất, nguồn gần nhất; thư viện hệ thống vẫn giữ các file đã công bố. Tệp riêng lỗi giữ để chẩn đoán; tệp xuất tạm hợp lệ xóa sau khi publish. Nguồn gốc không xóa tự động. Khi thoát nền, dừng ghi/hủy export; không có background service. Nếu worker đã publish trước khi hủy, file có thể vẫn xuất hiện trong gallery hệ thống.
- Video > xem lại, chia sẻ, xuất lại nguồn gần nhất. Cài đặt > Sao chép báo cáo ngắn (7 sự kiện gần nhất, không đính danh sách thiết bị), hoặc Lưu báo cáo JSON đầy đủ (20 sự kiện gần nhất và snapshot thiết bị nếu quét). Có thể gửi báo cáo ngắn cho ChatGPT; không gửi video riêng tư nếu không cần.

## Thứ tự kiểm thử thiết bị
1. Camera trước, Auto, EIS OFF, quay 15–30 giây, tự xuất. Kiểm tra đủ 2 file, hình đúng chiều, vùng mặt không cắt, tiếng vỗ tay khớp hình. Gửi báo cáo ngắn.
2. Camera sau, Auto, EIS OFF. Quay món ăn, thử lấy nét, kiểm tra 2 file.
3. Camera trước 1944x1944 nếu chọn được, EIS OFF. So sánh FPS và chất lượng. Thử 2560x1920 sau nếu phù hợp. Không dùng số FPS API như kết quả thực tế.
4. Nếu đã đạt clip ngắn, quay 5 phút, xem nhiệt và độ mượt. So sánh EIS ON/OFF ở đúng cùng size và ánh sáng; kiểm tra khung hướng dẫn.
5. Thử hủy export, tắt/bật ứng dụng, xuất lại, đổi camera giữa các lần quay, file gallery tồn tại. Đổi camera trong một clip, pause/resume, smart framing, Beauty/food chưa triển khai.

## Mục tiêu nghiệm thu (chưa xác nhận)
- Quay >29 FPS, khung thiếu <=1%; A/V edges <=50ms và kiểm tra lip-sync thực; 2 video exact 9:16/16:9, ưu tiên FHD; HD fallback được báo rõ.
- Không mất nguồn, lưu độc lập, không quá nhiệt SEVERE, 5 phút ổn định, kiểm tra MediaStore/preview. Offline, không INTERNET, không ads/watermark; không thu hình/âm thanh ngoài thao tác sử dụng camera (preview chỉ hình, mic bắt đầu khi bấm quay).

## Host QA
`javac -d /tmp/dv-policy-test app/src/main/java/com/dualvlog/diagnostics/VideoPolicy.java tests/VideoPolicyTest.java` rồi `java -cp /tmp/dv-policy-test com.dualvlog.diagnostics.VideoPolicyTest` (GitHub Actions tự chạy). Xem QA.md. Không thay thế Android build/runtime.
