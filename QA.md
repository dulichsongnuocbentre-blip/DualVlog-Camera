# QA 0.0.3.5 RC1
- Host Java --release 17: VideoPolicy 15, PreviewLayout 337, OrientationAuthority 259, VlogFilterPolicy 12743. Tổng 13354 assertions PASS. Các kiểm thử màu RGB là tổng hợp, không có ảnh người thật.
- XML: 13 tệp phân tích được. YAML: workflow phân tích được. JSON: kiểm tra khi đóng gói.
- Đối chiếu byte: Recorder.java, DualPreview.java, OrientationAuthority.java, MediaFiles.java, Probe.java, VideoPolicy.java giống 0.0.2.2.
- Kiểm tra Android Gradle build, lint, GPU Media3, camera trước/sau, âm thanh và xuất kép thực tế: CHƯA CHẠY.
- Không có benchmark FPS, ảnh trước/sau hay xác nhận phần cứng cho 0.0.3.5.
- Kiểm tra các nguồn đã ghi Beauty trước đây: không chồng hiệu ứng theo cờ báo cáo; không có công cụ cứu MP4 timestamp cũ trong bản Lite.
