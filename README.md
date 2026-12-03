# DualVlog Camera 0.0.3.3 — Performance First RC1
Unified MediaRecorder Clock Compatibility, Recording & MP4 Finalization Integrity, Natural Beauty Engine V3, Adaptive Skin Smoothing, Healthy Tone & Facial Detail Preservation, Dual-camera Beauty Effectiveness, GPU Performance & Dual Export Recovery.

Source candidate based on supplied 0.0.3.2 ZIP. Java 17 / Android 14 / compileSdk 35 / versionCode 8. No new dependencies. Stable runtime baseline 0.0.2.2.

## Cài đặt
1. Giải nén, tải nội dung trong DualVlog-0.0.3.3 lên GitHub, giữ app/tests ở root. Thay `.github/workflows/build.yml` bằng bản đi kèm; thư mục ẩn có thể không được tải tự động.
2. Commit; Actions chạy host tests, assembleDebug và lintDebug. Artifact `DualVlog-0.0.3.3-debug`; nếu lỗi Lint, lấy `DualVlog-0.0.3.3-lint-report`. Không tắt Lint.
3. Cài app-debug.apk. Không gỡ bản cũ nếu cần giữ video private. Debug signing chưa cố định; không đảm bảo cài đè khác chữ ký. Không có công cụ sao lưu private của APK cũ.

## Kiểm thử Beauty
- Nâng cấp reset Beauty về tắt và preset mới 30/25/20; bật Tự nhiên, thử camera trước/sau với mặt ở giữa và lệch hai bên. Các preset Gốc, Tự nhiên, Vlog (50/40/30), Ngoài trời (35/15/25), Thiếu sáng (40/60/35). Ba thanh; giữ chi tiết tự động. So sánh xem gốc/làm đẹp không tắt luồng camera; đóng sheet trả về Beauty. Thiết lập giữ cố định khi ghi.
- Tăng từng thanh 0→100 rồi so sánh. Không có mặt hợp lệ thì giữ gốc. Chưa có landmark AI; bảo vệ chi tiết theo màu/biên, không đảm bảo mọi bộ phận.
- Chọn Đo hiệu ứng (chẩn đoán), giữ mặt trong khung 3 giây rồi quay; mẫu 64x64 chỉ đo preview, không giữ ảnh, không đo liên tục trong ghi hình. Báo cáo có face mapping, smoothing radius, delta RGB/luma và tỷ lệ clipping ước tính. Không đổi thiết lập sau đo nếu muốn gửi kết quả tương ứng.

## Ghi hình & xuất
- EGL timestamp theo monotonic System.nanoTime() epoch, bảo toàn khoảng cách sensor. Start recorder trước khi gửi frame; stop barrier và recorder metrics. Không thể xác nhận đồng hồ audio nội bộ. Kiểm tra file kể cả stop lỗi, chỉ chuyển nguồn có cả 2 track và timeline hợp lệ hoặc đúng chữ ký legacy GPU vào export.
- Legacy recovery giữ nguyên bản gốc, rebase độc lập hai track theo chữ ký lỗi cũ, không bảo đảm lip sync. Không thể cứu MP4 thiếu sample hoặc hoàn tác hiệu ứng cũ. Bản 0.0.3.2 stop failed có thể không phục hồi được.
- Auto Beauty bắt đầu 1920x1440, không hạ vì lỗi stop/timeline hoặc clip ngắn; chỉ hạ sau 2 phiên hợp lệ >=10s không đạt ngưỡng. EIS tắt trong Beauty. Không auto upshift.

## Nghiệm thu
Quay gốc 15s trước/sau; Beauty 15–30s trước/sau có nói và vỗ tay, xác minh hai tỷ lệ, thời lượng, khẩu hình, chi tiết da. Sau khi đạt thử 5 phút. Gửi Cài đặt → Chẩn đoán kỹ thuật → Sao chép báo cáo lần quay gần nhất (nếu cần cả JSON đầy đủ). Nếu vẫn stop failed gửi báo cáo mới; cân nhắc chuyển GPU sang MediaCodec/AudioRecord/MediaMuxer thay vì tiếp tục đoán clock.

QA host xem QA.md; chưa chạy Android build, lint, APK, runtime hoặc recovery trên thiết bị.
