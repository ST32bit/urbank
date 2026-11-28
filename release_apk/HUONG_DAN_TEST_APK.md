# Hướng Dẫn Cài Đặt & Test App MEbanking (APK)

## 1. Thông tin file APK
- **Đường dẫn trong dự án:** `release_apk/MEbanking-test.apk`
- **Dung lượng:** ~52.1 MB (`54,646,859` bytes)
- **SHA-256:** `C493227F8FA85BF68C2550575E62D1D6DDB8DD85A677515F24E40A7AA24DBF58`
- **Kiến trúc vận hành:** Toàn bộ dữ liệu ngân hàng, tài khoản, giao dịch, VietQR, tiết kiệm, thẻ, hóa đơn và bộ mô phỏng OTP/eKYC/Chatbot lưu cục bộ trong Room Database (`local-first`, không cần backend server). Riêng màn hình **Chi nhánh & ATM** hỗ trợ song song **Bản đồ Offline** (vector Quận 1) và **Bản đồ thực tế OSM** (`osmdroid`, tải tile khi máy có Internet).

---

## 2. Cách cài đặt trên điện thoại Android hoặc Emulator
1. Chép file `MEbanking-test.apk` vào điện thoại (qua Google Drive, Zalo, Telegram hoặc cáp USB).
2. Chạm mở file `.apk` trên điện thoại.
3. Nếu Android hỏi **"Cho phép cài đặt ứng dụng không rõ nguồn gốc"** (`Install unknown apps`) → chọn **Cho phép (Allow)** rồi nhấn **Cài đặt (Install)**.
4. Nếu Google Play Protect hiện cảnh báo với bản APK test nội bộ → chọn **Vẫn cài đặt (Install anyway)**.

*(Nếu cài qua máy tính có Android Studio / ADB):*
```powershell
adb install -r MEbanking-test.apk
```

---

## 3. Cách đăng nhập nhanh
Trên màn hình **Đăng nhập**, cuộn xuống khung **"Tài khoản dùng thử"** và **chạm trực tiếp** vào 1 trong 2 thẻ để tự động điền thông tin:
- **Phạm Minh Quân** (`customer1` / `Password@123` — *Khách hàng cá nhân*): Trải nghiệm đầy đủ các màn hình Banking & Lifestyle (Trang chủ, Chuyển tiền, My QR, Quản lý thẻ, Tiết kiệm, Hóa đơn & Nạp tiền ĐT, Chi tiêu PFM, Quy đổi ngoại tệ FX, Tìm Chi nhánh/ATM, Đặt phòng Khách sạn, Vé máy bay, Vé xem phim, ME-Shop, ME-Rewards, Trợ lý AI).
- **Trần Thị Cán Bộ** (`officer1` / `Password@123` — *Cán bộ quản trị*): Trải nghiệm giao diện Quản trị viên (`OfficerDashboardScreen` — tra cứu/tạo/chỉnh sửa khách hàng & mở tài khoản).

---

## 4. Gợi ý các màn hình & luồng nên test nhanh
1. **Trang chủ (`Home`)**: Header Private Wealth, ẩn/hiện số dư, lịch sử gần đây, biểu đồ chi tiêu, các phím tắt dịch vụ.
2. **Thẻ (`Cards`)**: Lướt Carousel giữa thẻ Napas & Visa, bật mắt xem đủ 16 số + nút sao chép, khóa thẻ, đổi PIN/hạn mức.
3. **Chuyển tiền (`Transfer`) & `My QR`**: Chọn người nhận / quét hoặc nhập tay VietQR, xác thực OTP mô phỏng và xem biên lai; tạo QR nhận tiền theo từng tài khoản & số tiền.
4. **Hóa đơn & Nạp tiền ĐT (`Bills`)**: Chuyển 3 tab (Hóa đơn / Nạp ĐT / Lịch sử), tự nhận diện đầu số nhà mạng (Viettel / MobiFone / VinaPhone), chọn mệnh giá & sticky footer.
5. **Chi tiêu PFM (`Analytics`)**: Biểu đồ Donut cơ cấu chi tiêu, thẻ Dòng tiền ròng, thanh tiến độ ngân sách tháng.
6. **Tiết kiệm (`Savings`)**: Card tổng hợp + danh sách mục tiêu, menu `•••`, tạo mới / nạp / rút.
7. **Quy đổi ngoại tệ (`FX Rate`)**: Converter với cờ quốc tế, đảo chiều nhanh, bảng tỷ giá tham khảo.
8. **Chi nhánh & ATM (`Branch Locator`)**: Bật/tắt giữa Bản đồ Offline vector Quận 1 và Bản đồ thực tế OSM, chọn chi nhánh để xem tuyến đường.
9. **ME-Shop & Khách sạn (`Shop` / `Hotels`)**: Danh sách sản phẩm công nghệ hình studio, giỏ hàng trống 3D, lọc & đặt phòng khách sạn.
10. **Hồ sơ (`Profile`)**: Đổi giao diện Sáng / Tối / Hệ thống (`Light / Dark / System`), Cài đặt bảo mật.
