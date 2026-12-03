# DualVlog Camera 0.0.3.1 — Redmi Note 14 Edition

Unified Real-time GPU Face Beauty Engine, Natural Skin Enhancement, Shared Preview & Recording Effect Authority, Adaptive Performance & Premium Minimal Beauty Workspace — RC1

**Hotfix RC1:** sửa Media3 OptIn của bản 0.0.3 RC1 (build #13); versionCode 6, versionName 0.0.3.1. Không bỏ qua lint, không thay đổi thuật toán camera/Beauty/xuất video.

**Status:** source candidate, not an APK. Baseline 0.0.2.2 RC1 was reported working by the user; this release is not yet accepted on Android. Target Xiaomi 24117RN76O / MT6789 / Android 14 / Mali-G57 MC2.

## Cách dùng bản thử nghiệm
- Mở camera, biểu tượng lấp lánh ở hàng điều khiển bố cục mở bảng Làm đẹp. Mặc định lần đầu tắt để bảo vệ đường quay gốc. Chọn Tự nhiên, Vlog, Ngoài trời, Studio hoặc Gốc. Ba thanh trượt mịn da, sáng da, cân bằng màu da. Cấu hình được nhớ. Không có các nút làm đẹp chưa triển khai.
- Xem trước trực tiếp; khi bật làm đẹp, nguồn camera được lấy vào một texture và xử lý một pass GPU vào framebuffer RGBA đứng đúng chiều. Khung chính/phụ đọc cùng texture. Khi ghi, texture đó được vẽ sang EGL window surface của MediaRecorder, xoay ngược để giữ rotation hint hiện tại. Hai video được cắt từ master đã xử lý, không chạy lại beauty. Khi tắt dùng đường ghi trực tiếp camera → MediaRecorder như trước.
- Cài đặt làm đẹp khóa trong mỗi lần quay; đổi bố cục/ẩn ô phụ vẫn sử dụng như trước. Có điều chỉnh mức lấy mẫu shader từ 4 láng giềng xuống 2 nếu FPS GPU dưới ngưỡng. Hồ sơ Auto ghi riêng theo camera/chống rung/beauty, chỉ đổi độ phân giải ở lần quay tiếp theo. Không tạo FPS giả.
- Camera2 face detection chọn mặt lớn nhất, cập nhật vùng mặt khoảng 10 lần/giây. Nếu HAL không công bố detector, camera trước dùng mặt nạ da vùng giữa; camera sau không áp dụng khi không có detector. Không có mạng AI, landmark, làm trắng răng, thon mặt, xóa quầng thâm độc lập hoặc đảm bảo xóa mụn. Mặt nạ sắc da là heuristic, có thể nhận nhầm vùng màu da, cần kiểm thử nhiều ánh sáng.
- Chống rung điện tử và tăng sáng ở bước xuất chỉ dùng đường quay gốc trong RC1. Đây là giới hạn có chủ ý để tránh sai vùng mặt/crop và hiệu ứng kép. Chất lượng Full HD/HD dự phòng, A/V normalization, gallery và chẩn đoán giữ nguyên nền tảng.
- Nếu GPU không hỗ trợ ghi hoặc xảy ra lỗi, thông báo lỗi; tắt làm đẹp để thử đường quay gốc. Không ngầm ghi video gốc khi người dùng yêu cầu làm đẹp. Nếu có tệp nguồn chưa hoàn thành, không xóa tệp có dữ liệu; phiên lỗi GPU không tự động xuất. Thiết bị cần kiểm tra EGL recordable config, timestamps, phương hướng và FPS thực tế.

## Biên dịch (GitHub Actions)
1. Giải nén ZIP, tải các tệp/thư mục trong `DualVlog-0.0.3.1` vào gốc repository hiện tại, gồm `app`, `tests` và các tệp cấu hình, README/QA.
2. Cập nhật `.github/workflows/build.yml` theo tệp trong ZIP; không tải ZIP nguyên vào repository. Đảm bảo workflow đã cập nhật và commit cuối chứa tất cả tệp.
3. Actions → Build diagnostic APK; push tự kích hoạt build. Khi thành công tải artifact `DualVlog-0.0.3.1-debug` rồi giải nén `app-debug.apk`. Workflow chạy bốn host tests, assembleDebug và lintDebug. Bản 0.0.3.1 chưa chạy Android build/Lint. Nếu thất bại, xem artifact lint-report nếu đã tạo được báo cáo.
4. Nếu Android không cho cập nhật do khóa debug khác nhau, sao lưu dữ liệu trước khi gỡ bản cũ. Khóa ký cố định chưa triển khai. Gỡ app có thể mất video riêng. Không đưa khóa ký lên repository công khai.

## Nghiệm thu trên Redmi Note 14
- Bắt đầu chế độ Gốc: thử camera trước/sau, hai tỷ lệ, chữ có hướng đúng, âm thanh, FPS; so sánh bản 0.0.2.2.
- Bật Tự nhiên, Auto, quay 15–30 giây dưới ánh sáng tốt. Kiểm tra xem trước, video nguồn, cả hai tệp xuất đều có hiệu ứng. Đọc chữ và vỗ tay để kiểm tra chiều, gương, khẩu hình. Thử mức mịn/sáng cao để xác minh có sự khác biệt rõ, sau đó về Tự nhiên.
- Chuyển khung chính/phụ và ẩn hiện ô phụ trong lúc ghi; không ngắt ghi. Kiểm tra video xuất không có đường viền/icon.
- Kiểm tra khi không có mặt, mặt lệch, ánh sáng yếu; không kỳ vọng chỉnh mắt, răng hay biến dạng mặt. Nếu mặt nạ vùng giữa nhận nhầm, tắt Beauty.
- Quay 5 phút chỉ sau khi các bài ngắn đạt; mục tiêu >=29 FPS, nguồn và hai đầu ra có âm thanh, A/V edges theo chính sách cũ, nhiệt không severe. Nếu thấp, Auto hạ nguồn lần sau. Không tuyên bố đã đạt các ngưỡng khi chưa có report.
- Settings → Chẩn đoán kỹ thuật → Sao chép báo cáo lần quay gần nhất. Gửi 1 báo cáo quay gốc và 1 báo cáo Beauty. Các trường GPU frame counts là frame được xử lý/gửi vào surface, không phải số sample MP4 đã xác minh; đọc `media.tracks` để xác minh actual FPS.
