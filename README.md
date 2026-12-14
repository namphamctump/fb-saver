# FB Saver

App Android dùng cá nhân để lưu video Facebook và YouTube về máy.

- Tab **Facebook**: trình duyệt Facebook trong app, đăng nhập một lần. Mở video nào là hiện thẻ “Đã nhận video đang xem”, bấm **Tải**.
- Trong app Facebook hoặc YouTube: bấm **Chia sẻ** → **FB Saver**. Hoặc sao chép link rồi mở FB Saver.
- Chọn HD 720p, SD 360p hoặc chỉ âm thanh MP3. Tải ở nền, có thông báo tiến độ.
- Video lưu vào `Movies/FBSaver`, âm thanh vào `Music/FBSaver` (hiện trong Thư viện ảnh).
- Bộ tải dùng [yt-dlp](https://github.com/yt-dlp/yt-dlp) qua [youtubedl-android](https://github.com/yausername/youtubedl-android), tự cập nhật 3 ngày một lần; có nút cập nhật thủ công trong Cài đặt.

## Dựng APK

GitHub Actions tự dựng khi đẩy lên nhánh `main` (file `.github/workflows/build.yml`). Tải APK ở mục Artifacts của lần chạy.
Máy dùng chip 64-bit (hầu hết máy từ 2017) cài bản `arm64`.

Khóa ký `app/fbsaver.keystore` cố định để cài bản mới đè lên bản cũ. Kho này để riêng tư.

Chỉ tải video công khai hoặc video bạn có quyền lưu.

Bản quyền thuộc về ThS. Phạm Trần Nam - CV CTUMP
