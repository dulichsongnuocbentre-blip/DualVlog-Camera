# DualVlog Camera 0.0.1 — Redmi Note 14 Edition
**Native Camera Diagnostics, Dual Format Stream Benchmark & Hardware Encoder Authority RC1**

**Trạng thái: source candidate — chưa build APK, chưa chạy trên điện thoại.**

## Mục đích
Đo khả năng thực tế trên Redmi Note 14 4G (24117RN76O, MT6789, Mali-G57 MC2, Android 14). Ảnh Camera2 Probe công bố LEVEL_3 cho camera 0/1, nguồn trước 2592×1944, 2560×1920, 1944×1944, 1920×1440 và target [30,30]. Các thông số này chưa chứng minh kết hợp ghi hình 30 FPS hoặc encoder tương thích.

## Phạm vi mã nguồn
- Quét Camera2: kích thước MediaRecorder và SurfaceTexture, min frame duration, FPS ranges, AF, AE/AWB lock, EIS, sensor orientation, capabilities.
- Quét encoder H.264/H.265: hardware/software/vendor, surface input, size/rate, alignment. Đọc GPU bằng EGL context ES2 (không phải phiên bản ES tối đa).
- Ghi thử H.264/AAC bằng Camera2 + MediaRecorder, một surface duy nhất, không live preview, 15/30/300 giây. Chọn camera, kích thước và EIS. Giữ điện thoại dọc.
- Đo frame callback camera, FPS từ PTS trong MP4, khoảng trống >50ms, ước tính frame thiếu, track audio/video và độ lệch PTS, thermal status và nhiệt độ pin. Nhiệt độ pin không phải nhiệt độ SoC.
- Xuất tuần tự từ video nguồn gần nhất: 1080×1920 + 1920×1080, center crop Media3, không viền, không kéo giãn; có tùy chọn thử tăng sáng 0.08 khi xuất. Ghi tên encoder xuất thực tế và phân loại theo MediaCodecList, thời gian xuất; không ép hardware-only ở RC1. MediaRecorder không cho đọc tên instance encoder thật nên trường capture_encoder_name là null, không suy diễn.
- Xác nhận kích thước hiển thị và hai track có mẫu trước khi đưa vào Movies/DualVlog; dùng MediaStore IS_PENDING. Kiểm tra PTS không thay thế kiểm tra đồng bộ nghe/nhìn.
- Báo cáo JSON lưu cục bộ, sao chép hoặc lưu tệp qua Android document picker. Không quyền Internet; không tài khoản, không quảng cáo, không watermark. Video thử chỉ lưu cục bộ.
- Dừng ghi khi thermal status >= SEVERE; đóng app/chuyển nền sẽ yêu cầu dừng ghi hoặc hủy Transformer. Không bảo đảm phục hồi MP4 nếu OS giết tiến trình. Video nguồn hợp lệ đã đóng được giữ. Tệp nguồn/tệp thử không tự xóa trong bản chẩn đoán; xóa dữ liệu ứng dụng sẽ xóa dữ liệu riêng tư. Không xóa dữ liệu trước khi gửi báo cáo.

## Build (người có máy tính hoặc GitHub Actions)
Cần Android Studio hỗ trợ Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, Android SDK Platform 35 và Build Tools 35.0.0, Internet để tải dependency. Media3 1.5.1 được ghim phiên bản. Mã Java 17 thay Kotlin nhằm giảm plugin và phụ thuộc ở bản chẩn đoán; đây không phải lựa chọn ngôn ngữ bắt buộc cho bản sản phẩm.
1. Giải nén, mở thư mục `DualVlog-0.0.1` trong Android Studio. Chọn Gradle JDK 17 và Gradle 8.9 (local distribution nếu cần). Dự án không kèm Gradle wrapper binary.
2. Sync Gradle; chọn Build > Build APK(s) hoặc chạy `gradle :app:assembleDebug :app:lintDebug` với Gradle 8.9.
3. APK dự kiến: `app/build/outputs/apk/debug/app-debug.apk`. Chỉ dùng sau khi build thành công, kiểm tra lint và ký debug tự động. Không dùng debug key làm khóa phát hành.
4. Cách khác: tạo repo GitHub riêng, đưa toàn bộ nội dung thư mục lên root (bao gồm `.github`), bật Actions, chạy `Build diagnostic APK`; workflow build + lint và tải artifact nếu thành công. Không cần upload ảnh hay báo cáo cá nhân vào repo. Workflow chưa được thực thi ở môi trường tạo gói.
5. Cài APK do chính bạn/người phát triển build; Android có thể yêu cầu cho phép cài từ nguồn cụ thể. Không cần root/ADB. Tắt lại quyền cài từ nguồn đó sau khi xong.

## Kiểm thử trên điện thoại
- Mở app, bấm Quét camera và encoder. Chọn camera trước, 2560×1920, 15 giây, EIS tắt. Hướng máy vào cảnh có chuyển động nhẹ, nói vài câu. Ghi, chờ hoàn tất.
- Nếu thành công, xuất 2 video. Kiểm tra album Movies/DualVlog, chiều hình, tiếng nói, bố cục. Kiểm tra hình camera trước có bị ngược/xoay không; RC1 không có tùy chọn gương.
- Lặp với 1944×1944, 2592×1944, 1920×1440. Nếu lỗi setup hoặc encode, lưu report và thử nguồn nhỏ hơn; đừng coi lỗi là không hỗ trợ vĩnh viễn trước khi kiểm tra pipeline khác.
- Camera sau: 2560×1920 nếu có, 15 giây, quay món ăn; thử EIS tắt/bật riêng. Chọn GPU tăng sáng để benchmark lúc xuất.
- Chỉ khi thử ngắn đạt mới thử 5 phút. Dừng nếu máy nóng bất thường. Lưu JSON và gửi lại để đánh giá.

## Chưa triển khai
Live preview kép, Face Beauty, Food Beauty hoàn chỉnh, filter LUT, chuyển camera đang ghi, smart framing, live GPU capture benchmark, actual named capture encoder, 60 FPS/4K, UI sản phẩm. 1080p output có thể nội suy từ nguồn thấp. Chống rung có thể làm giảm vùng nhìn thực tế. Không đảm bảo đạt 30 FPS trước thử nghiệm.

## Tài liệu kỹ thuật
- https://developer.android.com/reference/android/hardware/camera2/params/StreamConfigurationMap
- https://developer.android.com/media/media3/transformer/getting-started
- https://developer.android.com/reference/androidx/media3/effect/Presentation
- https://developer.android.com/reference/androidx/media3/transformer/ExportResult
- https://developer.android.com/build/releases/past-releases/agp-8-7-0-release-notes
