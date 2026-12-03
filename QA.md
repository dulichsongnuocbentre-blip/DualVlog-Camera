# Acceptance checklist — 0.0.1 RC1

## Đã làm trong gói
Mã nguồn Java, Gradle, manifest, giao diện chẩn đoán tiếng Việt, workflow build; kiểm tra cú pháp Java bằng javac parser và kiểm tra XML/JSON/ZIP (xem QA_RESULT.json). Không có APK trong gói.

## Chưa chạy
Gradle sync, compile Android, lint Android, build/sign APK, emulator, Redmi Note 14 runtime, test encoder, nhiệt độ, chất lượng video, độ đồng bộ audio. Không có SDK/Gradle và mạng tải dependency trong môi trường tạo gói. Mọi tính năng runtime chỉ là mã nguồn ứng viên.

## Tiêu chí nghiệm thu thiết bị (đề xuất)
| Bài thử | Điều kiện |
|---|---|
| Cấp quyền | Từ chối không crash, giải thích quyền |
| Camera | Mở và đóng đúng sau ghi, không chiếm camera khi rời app |
| 15 giây 30 FPS | FPS đo từ MP4 >=29.0, không quá 1% frame thiếu ước tính, không lỗi capture, kiểm tra cảnh chuyển động |
| 5 phút | FPS >=29.0, thermal không SEVERE, không tự dừng, dung lượng đủ |
| Export | Hai MP4 đúng kích thước hiển thị, video + audio có mẫu, không viền/kéo giãn, encoder hardware được xác minh bằng tên |
| Âm thanh | Kiểm tra nói/chạm tay ở đầu và cuối clip; không thấy lệch, đối chiếu PTS (mục tiêu <100ms, không phải chứng nhận tự động) |
| Lỗi | Không ghi đè nguồn, giữ tệp thử để chẩn đoán, không công bố video thiếu track |
| Offline | Airplane mode vẫn chạy sau cài; không Internet permission trong manifest merged |

## Rủi ro đã biết
Camera HAL có thể công bố size/rate nhưng từ chối session/recorder. MediaRecorder không cung cấp tên encoder đang dùng; phải thêm MediaCodec capture trực tiếp ở bản sau nếu cần hardware authority tuyệt đối. Media3 có thể dùng rotation metadata thay vì lưu portrait raster; RC1 xác minh kích thước hiển thị. Không có preview nên chỉ quay cảnh benchmark, không dùng để vlog thật. Không kiểm soát thermal trong export liên tục ở RC1; có kiểm tra trước/sau, nút hủy khi Transformer chạy. Lint/build chưa xác minh, dependency/API có thể cần sửa khi build. Các tệp riêng được giữ và tăng dung lượng theo số bài thử.
