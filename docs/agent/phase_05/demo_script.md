# Demo Script — MEbanking (16 bước)

**Mục tiêu:** quay video demo ~5–8 phút, bao phủ 16 hạng mục bắt buộc của đề bài.
**Thiết bị:** emulator `Pixel_6` (API 34+) hoặc máy thật Android.
**Cài đặt:** `adb install -r app/build/outputs/apk/debug/app-debug.apk`

> Ghi chú trung thực: các nghiệp vụ cần dịch vụ bên ngoài (OTP, eKYC, ngân hàng
> liên kết, thanh toán) được **mô phỏng cục bộ** theo quy định offline của dự án.
> Các bước chưa có UI hoàn chỉnh được đánh dấu **[Hạn chế]** — không quay như thể
> đã hoàn thành.

---

## Chuẩn bị trước khi quay

1. Tắt Wi‑Fi và dữ liệu di động để chứng minh app chạy offline.
2. Xóa dữ liệu app (nếu cần!) để thấy màn hình seed lần đầu:
   `adb shell pm clear com.mebanking.app.debug`
3. Mở sẵn app, để màn hình đăng nhập.

---

## Phần A — Khách hàng (Customer)

### 1. Đăng nhập Customer
- Chạm thẻ **“Nguyễn Văn Khách — VIP Platinum”** (tự điền `customer1` / `Password@123`).
- Bấm **ĐĂNG NHẬP NGÂN HÀNG**.
- **Kỳ vọng:** vào Home, thấy “Xin chào 👋 Nguyễn Văn Khách”, tổng số dư và các nhóm dịch vụ.

### 2. Xem tài khoản thanh toán (Checking)
- Home → chạm thẻ tài khoản thanh toán.
- **Kỳ vọng:** số dư VND, trạng thái, lịch sử giao dịch gần đây.

### 3. Xem tài khoản tiết kiệm (Saving)
- Quay lại Home → chạm thẻ tài khoản tiết kiệm.
- **Kỳ vọng:** số dư, lãi suất (%/năm), lợi nhuận/tháng.
- **[Hạn chế]** công thức lãi/lợi nhuận đang chờ phê duyệt nghiệp vụ; màn hình hiển thị trạng thái “chưa có công thức được duyệt” thay vì bịa số.

### 4. Xem tài khoản vay (Mortgage)
- Quay lại Home → chạm thẻ tài khoản vay.
- **Kỳ vọng:** dư nợ, số tiền trả mỗi kỳ, chu kỳ trả (tháng/2 tuần).

### 5. Chuyển tiền nội bộ + xác thực
- Home → **Chuyển tiền**.
- Nhập **Số tài khoản đích**: `200123456789`.
- Nhập **Số tiền**: `100000`; nội dung: “Demo chuyển tiền”.
- Bấm **Xác nhận chuyển khoản**.
- **Kỳ vọng:** hộp thoại OTP hiện mã mô phỏng → xác thực → biên lai giao dịch; số dư nguồn/đích cập nhật.

### 5b. (Bonus) VietQR
- Home → **QR của tôi**: hiển thị mã EMVCo/VietQR thật (có thể quét bằng app khác).
- Quay lại → **Chuyển tiền** → **📷 Quét QR** → **Nhập tay** → `200123456789` → **Áp dụng**: form tự điền STK.

### 6. Nạp / Rút tiền
- Home → **Nạp tiền**: nhập số tiền, xác nhận.
- Home → **Rút tiền**: nhập số tiền vượt số dư để minh họa validation, sau đó nhập số hợp lệ.

### 7. Cơ chế xác thực giao dịch
- Trong luồng chuyển tiền, chỉ ra OTP mô phỏng và (với giao dịch giá trị cao) hộp thoại xác thực khuôn mặt.
- **Kỳ vọng:** giao dịch không được ghi nhận nếu xác thực thất bại/hủy.
- **[Hạn chế]** ánh xạ 2FA đầy đủ và ngưỡng “giá trị cao” còn chờ chủ dự án phê duyệt.

### 8. Thanh toán hóa đơn điện/nước
- Home → **Hóa đơn**.
- Chọn hóa đơn chưa thanh toán (điện/nước) → chọn tài khoản → thanh toán → xác thực OTP.
- **Kỳ vọng:** hóa đơn chuyển sang “đã thanh toán”, xuất hiện trong lịch sử.

### 9. Chuyển tiền liên ngân hàng (mô phỏng)
- **[Hạn chế]** `TransferViewModel` và `ExternalBankSimulator` đã hỗ trợ danh sách ngân hàng/BIN và giao dịch liên ngân hàng, nhưng màn hình Transfer hiện chỉ mở luồng nội bộ.
- Khi quay: trình bày phần logic/test của `DefaultSimulatorService.simulateInterbankTransfer` hoặc bỏ qua bước này và ghi rõ hạn chế.

### 10. Điều hướng chi nhánh offline
- Home → **Chi nhánh & ATM** → cấp quyền vị trí (hoặc dùng vị trí mô phỏng).
- **Kỳ vọng:** danh sách chi nhánh gần nhất, khoảng cách, tuyến đi bộ ngắn nhất trên đồ thị đường bộ local (không dùng Google Maps).

### 11. Chatbot offline
- Home → **Trợ lý AI Banking**.
- Hỏi: “Số dư tài khoản của tôi?”, “Chuyển tiền”, “Thanh toán hóa đơn”.
- **Kỳ vọng:** câu trả lời từ intent local + nút điều hướng tới màn hình tương ứng.

---

## Phần B — Cán bộ ngân hàng (Officer)

### 12. Đăng nhập Officer
- Đăng xuất khỏi Customer (Profile → Đăng xuất) → chạm thẻ **“Trần Thị Cán Bộ — Admin Officer”** → đăng nhập.
- **Kỳ vọng:** màn hình **Quản trị Cán bộ (Officer)** với 2 tab: Khách hàng / Mở tài khoản.

### 13. Tạo khách hàng mới
- Tab **Mở tài khoản** → nhập họ tên, username, mật khẩu, email, SĐT → **Tạo khách hàng & Mở tài khoản**.
- **Kỳ vọng:** khách hàng mới xuất hiện trong tab Khách hàng.

### 14. eKYC
- Tab **Khách hàng** → mở hồ sơ khách hàng → hiển thị trạng thái “Đã xác thực eKYC”.
- **[Hạn chế]** dịch vụ trích xuất/so khớp khuôn mặt offline đã có (`FaceRecognitionService` + mã hoá template), nhưng **chưa có màn hình chụp/enroll khuôn mặt**; không tuyên bố đã hoàn tất eKYC trực quan.

### 15. Sửa thông tin khách hàng
- Tab **Khách hàng** → **Sửa hồ sơ** → đổi họ tên/email/SĐT → **Lưu thay đổi**.
- **Kỳ vọng:** dữ liệu cập nhật ngay trong danh sách.

### 16. Điều chỉnh lãi suất tiết kiệm
- Tab **Khách hàng** → chọn khách hàng có tài khoản tiết kiệm → **Đổi lãi suất** → nhập `6.5` → **Cập nhật**.
- **Kỳ vọng:** lãi suất mới hiển thị ở hồ sơ/tài khoản tiết kiệm.

---

## Kết thúc video

- Quay lại Home/Login, hiển thị app vẫn hoạt động khi Wi‑Fi/tắt mạng.
- Chốt các artifact: APK debug, báo cáo Phase 5, mã nguồn.

## Checklist sau khi quay

- [ ] 16 bước được quay đủ (bước 9 và 14 ghi rõ hạn chế).
- [ ] Không có màn hình lỗi/crash.
- [ ] Có phân đoạn chứng minh offline (không Wi‑Fi).
- [ ] Lời bình không mô tả chức năng chưa hoàn thành là đã xong.
