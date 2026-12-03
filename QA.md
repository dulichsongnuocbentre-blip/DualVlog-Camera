# QA 0.0.3.6 RC1

## Đã chạy tại máy tạo gói
- Java 21 javac --release 17, host: VideoPolicy 15, PreviewLayout 337, OrientationAuthority 259, VlogFilterPolicy 5695 (gồm policy, shader source parity, pixel metrics). Tổng 6306 assertions.
- Javac parse-only: 19 Java files; không phải Android type checking.
- XML parse: 13; YAML parse: pass.
- `python tests/shader_smoke.py`: EGL Mesa llvmpipe OpenGL ES 3.2, compile/link OES và 2D. Render 2D 7 swatches, 0% identity, black/white unchanged, bounded delta, synthetic detail stripe. Không cấp texture camera thật cho OES. Script cần Python/numpy/Mesa/EGL và chỉ chạy trên host tương thích; không là Android dependency.
- So sánh byte 7 tệp lõi với baseline: pass.

## Chưa chạy
Android compile/Lint, Media3 integration trên Android, OES camera texture thực, FPS/nhiệt/độ ổn định, audio/lip sync, gallery output, HDR/error path, phép đo runtime và hình ảnh người thật. Chưa sửa GitHub trực tiếp. Không có so sánh pixel MP4 đã giải mã. Mục tiêu 29–30 FPS không phải benchmark mới. Bộ lọc ảnh toàn khung, không phải retouch nhận diện mặt.
