# UrBank — Ứng Dụng Ngân Hàng Số Android

UrBank là ứng dụng ngân hàng số Android nguyên bản (native) phục vụ học tập và trình diễn nghiệp vụ tài chính số. Ứng dụng được phát triển bằng **Kotlin**, **Jetpack Compose** theo kiến trúc **MVVM Offline-First**: sử dụng **Room (SQLite)** lưu trữ cục bộ làm nguồn dữ liệu chính, hỗ trợ đồng bộ tùy chọn qua **Firebase (Auth, Firestore, Storage)**, điều hướng bản đồ trực tuyến **OpenStreetMap + OSRM**, nhận diện khuôn mặt eKYC với **CameraX / ML Kit** và tích hợp luồng thanh toán **VNPay Sandbox** qua WebView + máy chủ **IPN Node.js**.

> Lưu ý: Đây là hệ thống mô phỏng phục vụ học tập/đồ án, không thực hiện giao dịch tiền thật hay kết nối hệ thống core banking thương mại.

---

## Tính năng nổi bật

- **Xác thực & Bảo mật đa lớp**:
  - Phân tách rõ quyền **Khách hàng** và **Nhân viên ngân hàng (Officer)**, cô lập phiên người dùng.
  - Khóa đăng nhập leo thang sau 5 lần nhập sai mật khẩu (**1 phút → 5 phút → khóa vĩnh viễn** chờ Officer duyệt mở khóa).
  - Quên mật khẩu / Đổi mật khẩu bắt buộc xác minh đồng thời **CCCD + Họ và tên + Ngày sinh**, hoặc gửi yêu cầu trực tiếp lên Officer.
  - Tách biệt công tắc **Sinh trắc học thiết bị (Vân tay / Face ID của máy)** với quy định **Quét gương mặt eKYC bắt buộc** cho giao dịch trên `10.000.000 đ` hoặc tổng chi ngày vượt ngưỡng.
  - Phân tách 3 cấp độ kiểm soát: tắt thanh toán online, khóa thẻ (POS/ATM/online), và khóa tài khoản ngân hàng (đóng băng giao dịch nhưng giữ nguyên số dư và hạn mức gốc).
- **Quản lý 3 loại tài khoản**:
  - **Tài khoản thanh toán**: số dư khởi tạo `0 đồng`, duy trì tối thiểu `0 đồng`, hỗ trợ chọn số tài khoản UrBank cuộn ngang hoặc nhập đúng định dạng `1001xxxxxxxx`.
  - **Tài khoản tiết kiệm**: mở online cần tài khoản thanh toán nguồn, chọn kỳ hạn & hình thức nhận lãi, tối thiểu `100.000 đ` khi mở online (`10.000 đ` khi gửi thêm mục tiêu), thao tác **Gửi thêm / Tất toán-Rút / Lịch sử** dùng `ExposedDropdownMenu` và nút cộng dồn mệnh giá.
  - **Tài khoản vay thế chấp**: ghi nhận dư nợ gốc trong khung `70%–85%` giá trị tài sản bảo đảm, lãi suất tối đa `20%/năm`, hỗ trợ **Trả nợ khoản vay / Lịch sử trả nợ / Lịch trả nợ dự kiến**.
- **Giao dịch & VNPay Sandbox**:
  - Chuyển tiền nội bộ & liên ngân hàng (NAPAS 24/7), quét/tạo mã **VietQR** (CameraX + ML Kit + ZXing).
  - Thanh toán qua cổng **VNPay Sandbox WebView** (ở cả Nạp tiền và Chuyển tiền) ký HMAC-SHA512 và máy chủ IPN trung gian Node.js (`/health`, `/vnpay_ipn`, `/vnpay_return`).
  - Rút tiền không dùng thẻ ATM, đặt lịch rút tại quầy và xuất biên lai giao dịch.
- **Tiện ích, Ur-Rewards, Bản đồ & Chatbot**:
  - Thanh toán hóa đơn, phân tích chi tiêu, tính khoản vay, tỷ giá ngoại tệ, chuyển khoản định kỳ, chia hóa đơn và dịch vụ mô phỏng (vé máy bay, khách sạn, rạp phim, mua sắm).
  - **Ur-Rewards**: đổi điểm lấy mã ưu đãi/hoàn tiền đối tác bên ngoài (không cộng thẳng vào số dư ngân hàng), xác nhận đã dùng để xóa khỏi danh sách ưu đãi.
  - **Bản đồ Chi nhánh / ATM / CDM**: dùng **OSMDroid (OpenStreetMap)** kết hợp định tuyến đường phố **OSRM**, hiển thị tuyến đường sạch tới điểm đích kèm chỉ dẫn thống nhất (`Đi thẳng`, `Hướng trái`, `Hướng phải`, `Đến nơi`).
  - **Chatbot** tư vấn nghiệp vụ ngoại tuyến và **Cổng Officer** phê duyệt hồ sơ mở tài khoản, hạn mức, rút tiền tại quầy và yêu cầu hỗ trợ mở khóa / cấp lại mật khẩu.

---

## Kiến trúc & Công nghệ

- **Nền tảng**: Android SDK (`minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`), **Kotlin `2.4.21`**, **Java `17`**, **AGP `9.3.3`**, **Gradle `9.6.0`**.
- **UI**: **Jetpack Compose BOM `2026.09.00`**, Material 3, Navigation Compose `2.8.9`, hỗ trợ Light/Dark theme.
- **CSDL & DI**: **Room `2.8.5`** (schema `version = 6`, migration tự động + KSP `2.3.14`), kiến trúc **MVVM** với `StateFlow` và Manual DI (`AppContainer` / `ViewModelFactory`).
- **Camera, Sinh trắc học & Bản đồ**: `androidx.biometric:1.1.0`, CameraX `1.7.0`, ML Kit Barcode `17.3.0`, ML Kit Face Detection `16.1.7`, ZXing `3.5.4`, OSMDroid `6.1.20`.
- **Cloud (tùy chọn)**: Firebase BOM `33.7.0` (`firebase-auth`, `firebase-firestore`, `firebase-storage`) khi có `app/google-services.json`.

---

## Cấu trúc thư mục chính

```text
UrBank/
├── app/
│   ├── src/main/java/com/urbank/app/
│   │   ├── data/       # Room DB (v6), Entities, DAOs, Seeder, Firebase & Repositories
│   │   ├── domain/     # Domain Models, Banking/Security Policies, Financial Utils
│   │   ├── di/         # AppContainer & ViewModelFactory
│   │   └── ui/         # Jetpack Compose Screens, ViewModels & Theme
│   ├── src/test/       # Unit / Robolectric JVM tests
│   └── schemas/        # Exported Room JSON schemas (v1..v6)
├── vnpay-ipn-server/   # Máy chủ Node.js nhận IPN & Return URL VNPay Sandbox
├── REPORT_OUTLINE.md   # Outline báo cáo đồ án (Chương 1, 2, 3)
└── README.md
```

---

## Hướng dẫn chạy & Build APK

1. **Build ứng dụng Android** (yêu cầu JDK 17):
   ```powershell
   ./gradlew.bat :app:assembleDebug :app:assembleRelease
   ```
   File APK đầu ra nằm tại `app/build/outputs/apk/debug/` và `app/build/outputs/apk/release/`.

2. **Chạy máy chủ VNPay IPN cục bộ** (nếu test VNPay Sandbox kèm callback IPN):
   ```powershell
   cd vnpay-ipn-server
   node server.js
   ```
   - Health check: `http://localhost:3000/health`
   - IPN endpoint: `http://localhost:3000/vnpay_ipn`
   - Return page: `http://localhost:3000/vnpay_return`

3. **Tài khoản mẫu mặc định**:
   | Vai trò | Tên đăng nhập | Mật khẩu | Email liên hệ | CCCD / Ngày sinh mẫu |
   |---|---|---|---|---|
   | Khách hàng | `customer1` | `Password@123` | `quan.pham@urbanking.vn` | `079200012345` / `15/05/1995` |
   | Giao dịch viên (Officer) | `officer1` | `Password@123` | `canbo.tran@urbanking.vn` | `079090054321` / `10/10/1990` |

---

## Tài liệu kèm theo

- [Outline chi tiết báo cáo đồ án](REPORT_OUTLINE.md)
- [Bản sao outline trong docs](docs/report_outline.md)
