# DualVlog Camera 0.0.2.1 RC1 — Redmi Note 14 Edition

Unified Camera Workspace, Dual Preview Picture-in-Picture, Instant Aspect Switching, Minimal Mobile UI, Media Gallery & Copyable Diagnostics — Performance First RC1.

**Trạng thái:** source candidate; chưa build Android APK/Lint, chưa chạy trên điện thoại. Baseline 0.0.2 RC1 được người dùng xác nhận quay mượt, âm thanh rõ và nhận đủ hai video đúng tỷ lệ; không có số đo chi tiết 0.0.2 được cung cấp.

## Sử dụng
- Mặc định camera trước, Auto 30 FPS mục tiêu, chống rung tùy cấu hình đã lưu. 9:16 lớn, 16:9 ở góc trái. Nút `9:16 ↔`/`16:9 ↔` hoặc chạm ảnh nhỏ để hoán đổi. `Ẩn ô phụ`/`Hiện ô phụ`; `Khung kép` bật/tắt hai đường crop trên toàn nguồn. Nhớ bố cục và ô phụ qua lần mở sau. Đây là PIP nội bộ màn hình camera, không phải Android system PIP.
- Nút đỏ quay/dừng/hủy xuất; không mở thêm camera khi đổi khung. Đổi camera giữa các clip, không đổi camera trong khi ghi. Khi đang ghi chỉ giữ các điều khiển bố cục và dừng; các nút cài đặt, thư viện, đổi camera bị vô hiệu hóa. FPS hiển thị lúc ghi là đo camera, không phải FPS file xuất.
- Dừng quay: tự xuất nếu bật cài đặt Auto Export. Từng video hợp lệ được ghi vào Movies/DualVlog. Nếu encoder không cho đúng Full HD, dùng HD đúng tỷ lệ. Không tạo thêm khung hình giả. Nguồn được giữ trong bộ nhớ riêng.
- Thư viện: kết quả xuất gần nhất, xem/chia sẻ từng file, video nguồn, xuất lại. Nếu đúng phiên nguồn và cùng cấu hình tăng sáng có 1/2 đầu ra, chỉ thử lại tỷ lệ còn thiếu. Lịch sử tối đa 24 video cũ do app sở hữu; nếu không đọc được, mở Thư viện hệ thống. Ảnh thu nhỏ kích thước nhỏ được tải trên executor riêng, không xếp hàng vào worker camera.
- Cài đặt > Chẩn đoán kỹ thuật > Sao chép báo cáo lần quay gần nhất. Có nút sao chép JSON đầy đủ và lưu tệp JSON. Các lần xuất mới được liên kết với tên nguồn, kết quả xuất cũ không có session ID chỉ có thể nhận diện theo dữ liệu legacy. Báo cáo đầy đủ giữ tối đa 20 sự kiện.
- Không có Face/Food Beauty hoặc nút hiệu ứng giả; sẽ làm ở phiên bản tiếp theo. Tăng sáng khi xuất là thử nghiệm cũ, không phải beauty realtime.

## Cập nhật GitHub (không cần Android Studio)
1. Giải nén ZIP, mở **nội dung bên trong** `DualVlog-0.0.2.1`. Tải thư mục `app`, `tests`, README.md, QA.md, QA_RESULT.json, PROJECT_STATE.md, các tệp gradle ở root lên nhánh `main` của repo DualVlog-Camera. Không upload nguyên ZIP. Không có file runtime nào cần xóa so với 0.0.2.
2. Chép toàn bộ `.github/workflows/build.yml` mới vào đúng file trên GitHub (cập nhật cuối để các test mới đã có). Workflow vẫn mang tên Build diagnostic APK, Java 17, Gradle 8.9, SDK 35, ubuntu-24.04. Mỗi push kích hoạt build. Nếu build đầu chạy với workflow cũ trước khi đổi YAML, kiểm tra lần chạy sau commit workflow mới.
3. Actions > Build diagnostic APK > lần chạy mới nhất > Artifacts > `DualVlog-0.0.2.1-debug`. Giải nén ZIP artifact để lấy app-debug.apk. Nếu lỗi, mở log bước thất bại. Bản này chưa build thật.
4. Cài APK lên Redmi Note 14. applicationId cũ, versionCode 3. Debug key trên runner có thể thay đổi. Nếu Android từ chối cập nhật vì khác chữ ký, không gỡ bản cũ khi còn nguồn riêng cần giữ. Xuất/lưu các video cần giữ và báo cáo trước, kiểm tra chúng phát được trong thư viện hệ thống; dữ liệu riêng như nguồn chưa xuất sẽ mất khi gỡ. Chưa có cơ chế ký cố định hoặc sao lưu nguồn riêng ra ngoài.

## Kiến trúc
Camera2/MediaRecorder vẫn nhận cùng một surface preview 1280x960 tối đa và một recorder surface khi ghi. Thay TextureView bằng GLSurfaceView + SurfaceTexture external OES, shader OpenGL ES 2 tương thích GPU Mali-G57. Cùng texture được draw vào 1 hoặc 2 viewport; không đọc bitmap frame, không tạo camera session mới khi đổi layout. Khung nhỏ vẽ theo frame đến (không có giới hạn 15 FPS riêng ở RC1). Yêu cầu màn hình 60 Hz (hệ điều hành có thể không chấp nhận). Guide labels chỉ vẽ lại khi geometry đổi. Cắt giữa giữ nguyên chính sách xuất; cần kiểm tra hướng/flip/FOV thực tế với SurfaceTexture transform, front/back, EIS. Preview và recorder vẫn là hai output của cùng một camera như baseline, không đảm bảo giống hệt FOV nếu HAL dùng crop khác.

Recorder.java, MediaFiles.java, Probe.java, VideoPolicy.java, AndroidManifest.xml, dependencies không đổi byte so với baseline. MainActivity sửa UI, lifecycle preview, danh sách video, báo cáo và điều phối retry/late publish; chính sách A/V normalize, Transformer crop/encoder, FHD -> HD, MediaStore publish không đổi. Không DB hay mạng. Không can thiệp Repo từ phiên này.

## Nghiệm thu bắt buộc trên máy
- Cài bản mới, mở camera trước và sau. Quay thử vật có chữ để kiểm tra hướng, mirror, so sánh preview với cả hai đầu ra. Chạm ô nhỏ, đổi bố cục 10 lần trong khi ghi; ẩn/hiện; không ngắt thời lượng hay audio. Kiểm tra dọc, ngang, khung kép, quay lại app nhớ layout.
- Cùng ánh sáng, nguồn và EIS như 0.0.2: đo FPS file, nhiệt độ, A/V và thời gian xuất trước/sau. Mục tiêu >=29 FPS và <=1% estimated missing, không suy giảm đáng kể so với 0.0.2. 5 phút chỉ sau bài ngắn ổn định. Không dùng chỉ số host để coi là runtime PASS.
- Kiểm tra gallery, quay lại camera, share, khóa màn hình, quyền bị từ chối, hủy export, thiếu dung lượng, xuất lại còn thiếu, copy báo cáo, mở lại app, giữ file nguồn, video cũ. Nếu lỗi GL hoặc FPS giảm, gửi JSON và ảnh màn hình; không xóa dữ liệu cũ.
- Phiên bản 0.0.3 Face Beauty chỉ sau khi nghiệm thu bản này.

## Host tests
Workflow chạy `VideoPolicyTest` (15) và `PreviewLayoutTest` (337) bằng javac 17 trước Android build. Xem QA.md và QA_RESULT.json.
