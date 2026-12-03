# DualVlog Camera 0.0.3.2 — Redmi Note 14 Edition

Unified GPU Recording Timestamp Authority, Natural Beauty Engine V2, Skin Texture & Healthy Tone Preservation, Audio-Video Synchronization, Legacy Source Recovery, Adaptive FPS Stability & Dual Export Reliability — Performance First RC1.

**Source candidate**. Baseline 0.0.3.1 Lint Hotfix RC1; 0.0.2.2 was the last user-confirmed stable release. Android 14/API 34, Java 17, compileSdk 35, AGP/Gradle as baseline, Media3 1.5.1. VersionCode 7, applicationId unchanged. No new dependencies. APK not built locally.

## Cài đặt
1. Giải nén, đưa nội dung trong thư mục DualVlog-0.0.3.2 lên nhánh main của repository hiện tại. Giữ app và tests ở root.
2. Cập nhật `.github/workflows/build.yml` từ gói này (thư mục ẩn có thể không được tải qua trình duyệt). Commit. Chọn lần build chứa đầy đủ source và workflow mới.
3. Workflow chạy 5 nhóm host test, assembleDebug, lintDebug; chỉ upload APK khi thành công. Artifact `DualVlog-0.0.3.2-debug`; nếu lỗi Lint, kiểm tra `DualVlog-0.0.3.2-lint-report` nếu có. Không tắt Lint.
4. Giải nén artifact, cài app-debug.apk. Nếu chữ ký khác, không gỡ app trước khi bảo vệ video nguồn riêng: bản debug chưa có khóa ký ổn định. Gỡ app sẽ xóa nguồn riêng. Nếu không cài đè được, cần dùng cùng khóa ký APK cũ hoặc chấp nhận mất nguồn riêng sau khi sao lưu. Gói này không có cơ chế sao lưu dữ liệu private của APK cũ.

## Natural Beauty V2
- Lần đầu nâng cấp reset riêng thiết lập Beauty cũ về Tắt, các giá trị Tự nhiên 25/12/10/70. Auto Beauty dùng key mới bắt đầu 1920x1440. Các thiết lập quay khác và thư viện vẫn giữ nếu cài đè cùng chữ ký.
- 4 thanh: Mịn da, Sáng tự nhiên, Sắc da khỏe, Giữ chi tiết. Giới hạn nội bộ dù kéo 100%; không kéo RGB về trắng. Shader giữ chroma qua gain, giới hạn lift theo vùng sáng, mask mềm + skin/edge protection, giới hạn delta RGB. Không có face detection hợp lệ: giữ ảnh gốc, bỏ fallback mặt nạ trung tâm. Không có landmark AI; bảo vệ mắt/râu là heuristic theo màu và biên, không đảm bảo tuyệt đối.
- Nút So sánh xem gốc/làm đẹp chỉ preview khi chưa quay; đóng sheet tự trả về Beauty. Cài đặt hiệu ứng cố định trong mỗi lần quay. Giữ GPU framebuffer chia sẻ preview + encoder; không xử lý Beauty lần hai khi export.

## Clock và phục hồi
- MediaRecorder.start trước khi bật GPU encoder. Timestamp video tương đối theo lúc recorder đã start + khoảng cách camera frame thực. Từ chối PTS trùng/lùi; GL barrier khi stop. Audio vẫn dùng MediaRecorder; không có AudioRecord clock riêng. Cần kiểm tra khẩu hình và drift thực tế, không hứa đồng bộ tuyệt đối.
- `MediaFiles.sane` kiểm tra vùng A/V và thời lượng MP4 trước export và publish. Legacy recovery chỉ áp dụng nguồn GPU có chữ ký lỗi hai clock cách biệt lớn và khoảng thời gian mẫu gần nhau; remux hai track về mốc tương đối, giới hạn vùng chung, không ghi đè nguồn. Mốc đầu độc lập chỉ là ước lượng, hiệu ứng trắng bệt đã ghi vẫn không thể hoàn tác.
- Thư viện → Khôi phục nguồn GPU đã giữ → chọn video trong lịch sử chẩn đoán còn giữ. Nếu chỉ muốn thử nguồn cuối, dùng Xuất lại nguồn gần nhất. Nếu đã gỡ app hoặc không còn nguồn/hồ sơ, không thể phục hồi bằng công cụ này. Không cần chạy thử lại cùng nguồn nếu đã xuất thành công.
- Auto: phiên hợp lệ >=10 giây, hai lần đủ điều kiện liên tiếp bị FPS <29 hoặc missing >2% mới giảm cấu hình; bỏ qua lỗi clock, phiên ngắn, phiên ngắt, manual. Không tự tăng độ phân giải sau khi đã giảm; chọn thủ công để thử lại.

## Nghiệm thu
1. Quay gốc camera trước/sau 15 giây, kiểm tra hướng, hai tỷ lệ, âm thanh.
2. Beauty Tự nhiên, quay 15–30 giây nói và vỗ tay trước camera. Kiểm tra da không trắng bệt, chi tiết mắt/râu/môi, video đầu ra thời lượng đúng, cả hai có hiệu ứng.
3. So sánh Gốc/Beauty và thử mọi thanh 100% khi đủ ánh sáng; không có mặt phải giữ gốc. Thử camera trước (nếu không hỗ trợ dò mặt hiệu ứng sẽ không xuất hiện).
4. Sau khi test ngắn đạt, quay 5 phút, vỗ tay đầu/cuối để kiểm tra drift, FPS, nhiệt. Không tiếp tục khi quá nóng.
5. Thư viện → khôi phục nguồn cũ nếu còn. Kiểm tra đồng bộ bằng mắt/tai, không chỉ timestamp.
6. Cài đặt → Chẩn đoán kỹ thuật → Sao chép báo cáo lần quay gần nhất. Gửi JSON. Trường mới: timeline_verified, legacy_clock_candidate, beauty_policy, detail, pts_policy, first/last_presentation_ns, adaptive_reason, legacy_clock_recovered.

Xem QA.md và QA_RESULT.json để biết phạm vi xác minh thực tế. Android Gradle/Lint, GPU Mali và media runtime chưa được thực hiện trong môi trường đóng gói.
