# DualVlog Camera 0.0.3.5 — Natural Vlog Enhancement Lite RC1

Stable Camera Runtime Restoration, Legacy AI Beauty Retirement, Lightweight Masculine Image Enhancement, Natural Color & Detail Preservation, Unified Vlog Filters, Native Recording & Dual Export Reliability — Stability & Performance First RC1.

## Cập nhật GitHub
Đây là cây mã nguồn hoàn chỉnh, lấy từ bản 0.0.2.2 đã nghiệm thu, không phải bản vá cộng thêm trên 0.0.3.4. Application ID giữ nguyên, versionCode 10, versionName 0.0.3.5. Không cần thư viện ML Kit. Nếu cập nhật bằng web, **xóa 12 tệp cũ trong REMOVE_LEGACY_FILES.txt** (nếu tồn tại), thay tất cả các tệp trong gói, bao gồm .github/workflows/build.yml. Workflow từ chối các tệp đã nghỉ hưu còn sót. Nếu dùng GitHub Desktop, đồng bộ cây mã nguồn vào bản clone, giữ nguyên .git, sau đó kiểm tra Changes, commit và push. Không xóa video trong điện thoại. APK debug có thể dùng khóa ký khác giữa các lần build; sao lưu trước khi gỡ app. Không cam kết cài đè được.

## Sử dụng
Icon lấp lánh trên thanh bố cục → chọn Gốc, Nam tính, Tự nhiên, Du lịch, Món ăn → một thanh cường độ → Áp dụng. Mặc định Nam tính 35%, có thể chọn Gốc 0%. Không chạy nhận diện mặt. Preview và video nguồn nguyên bản. Bộ lọc màu SDR áp dụng trong từng lần xuất qua Media3 Transformer, không chỉnh hình khuôn mặt, không xóa mụn, không làm nét không gian riêng; tóc/quần áo có thể trông rõ hơn nhờ tương phản và màu sắc. Nguồn HDR nếu có dùng ma trận gốc. Chưa có kết quả hình ảnh thực tế trên Redmi Note 14.

Ghi trực tiếp Camera2 + MediaRecorder từ 0.0.2.2. Giữ nguồn và xuất lần lượt 9:16, 16:9, thử Full HD trước, HD khi lỗi. Khi bộ lọc lỗi, chọn Gốc và xuất lại từ thư viện; không tự ý trộn bộ lọc khác giữa hai video. Báo cáo lưu khóa bộ lọc theo nguồn và lần xuất để không nhận nhầm video cũ là cùng cấu hình. Nguồn cũ được báo cáo đã có Beauty thì không chồng thêm bộ lọc; không xóa tệp cũ, nhưng bản Lite không còn chức năng cứu timestamp GPU chuyên dụng; MP4 hỏng có thể không xuất được. Các nguồn mới không ghi Beauty vào nguồn.

## Kiểm tra
GitHub Actions chạy 4 bài kiểm tra host, assembleDebug và lintDebug; artifact DualVlog-0.0.3.5-debug. Nếu lint lỗi, tải DualVlog-0.0.3.5-lint-report. Chưa chạy Android build/Lint tại môi trường tạo gói. Kiểm tra trên cả hai camera, quay 15–30 giây, nói chuyện/vỗ tay, xuất Gốc và Nam tính 35%, so sánh màu tóc/quần áo/da và hai tỷ lệ, quay dài hơn 5 phút. Nếu không đạt gửi JSON chẩn đoán. Không đánh giá FPS chỉ từ bài kiểm tra host.
