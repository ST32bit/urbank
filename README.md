# UrBank — Ứng Dụng Ngân Hàng Số Android

UrBank là ứng dụng ngân hàng số Android nguyên bản (native) được phát triển bằng **Kotlin** và **Jetpack Compose** theo kiến trúc **MVVM Offline-First**. Ứng dụng sử dụng **Room (SQLite)** làm nguồn dữ liệu cục bộ chính, hỗ trợ đồng bộ qua **Firebase (Auth, Firestore, Storage)**, bản đồ chi nhánh trực tuyến **OpenStreetMap (OSMDroid) + OSRM**, nhận diện khuôn mặt eKYC / quét VietQR với **CameraX + ML Kit**, và tích hợp cổng thanh toán **VNPay Sandbox** qua WebView kết hợp máy chủ **IPN Node.js**.

> Lưu ý: Đây là hệ thống mô phỏng phục vụ học tập và trình diễn nghiệp vụ tài chính số, không thực hiện giao dịch tiền thật hay kết nối core banking thương mại.

---

## Tính năng nổi bật

### 1. Xác thực, phân quyền & Bảo mật đa lớp
- **Hai phân hệ tách biệt**: **Khách hàng (`CUSTOMER`)** và **Giao dịch viên (`OFFICER`)** với giao diện, quyền hạn, phiên đăng nhập (`15 phút` tự động hết hạn khi không thao tác) và ảnh đại diện tách riêng theo từng tài khoản.
- **Chính sách đăng nhập & khôi phục mật khẩu**:
  - **Khách hàng**: Khóa đăng nhập leo thang sau mỗi `5` lần nhập sai mật khẩu (**1 phút → 5 phút → khóa vĩnh viễn** chờ Officer mở khóa & cấp mật khẩu tạm kèm buộc đổi mật khẩu ở lần đăng nhập tiếp theo). Có thể tự đổi mật khẩu ngoài màn hình đăng nhập khi đối chiếu đúng **CCCD + Họ và tên + Ngày sinh**, hoặc đổi trong ứng dụng bằng mật khẩu hiện tại.
  - **Officer**: Không bị khóa tài khoản vĩnh viễn khi nhập sai liên tiếp; mỗi đợt sai `5` lần sẽ tăng dần thời gian chờ thêm **1 phút** (`1 phút`, `2 phút`, `3 phút`, ...). Việc cấp lại mật khẩu cho Officer do Quản trị viên (Admin) thực hiện.
- **Xác thực giao dịch linh hoạt**:
  - Tách biệt **Sinh trắc học thiết bị (Vân tay)** với **Quét gương mặt eKYC (liveness)** cho giao dịch vượt `10.000.000 đ` hoặc tổng chi tích lũy trong ngày vượt `20.000.000 đ`.
  - Khi tắt vân tay thiết bị, Bước 1 xác thực giao dịch tự động chuyển sang yêu cầu **Nhập mã PIN bảo mật 6 số** trước khi xác nhận **Smart OTP 6 số**.
- **Quản lý thẻ & Khóa an toàn**:
  - Hiển thị rõ **số tài khoản thanh toán liên kết** ngay trên thẻ và bảng trạng thái.
  - Bật **Khóa thẻ an toàn** tạm ngưng ngay cả giao dịch thẻ lẫn các giao dịch (chuyển khoản, rút tiền, nạp tiền, hóa đơn) từ tài khoản thanh toán liên kết để dễ dàng kiểm thử và bảo vệ tài khoản.
  - Hỗ trợ **Khóa khẩn cấp (Panic Freeze)** đóng băng toàn bộ tài khoản và thẻ, yêu cầu thời gian chờ an toàn `48 giờ` khi mở khóa lại.

### 2. Quản lý 3 loại tài khoản & Cổng Officer
- **Tài khoản thanh toán (`CHECKING`)**: Khởi tạo mặc định với số dư `0 đ`, duy trì tối thiểu `0 đ`, định dạng số tài khoản `1001xxxxxxxx`.
- **Tài khoản tiết kiệm (`SAVING`)**: Hỗ trợ nhiều kỳ hạn (`1T`, `3T`, `6T`, `12T`, `18T`), cộng thưởng lãi suất theo hạng hội viên **Ur-Rewards**, tự động xử lý đáo hạn khi đến hạn và hỗ trợ tất toán trước hạn hưởng lãi không kỳ hạn `0.2%/năm`.
- **Tài khoản vay thế chấp (`MORTGAGE`)**: Theo dõi hạn mức gốc `70%–85%` tài sản bảo đảm, lãi suất tối đa `20%/năm` theo dư nợ giảm dần, xem **Lịch trả nợ dự kiến** (gốc, lãi, tổng trả, dư nợ) và thanh toán kỳ hạn hàng tháng / mỗi 2 tuần hoặc tất toán toàn bộ ngay trong Chi tiết tài khoản.
- **Cổng Officer**: Tạo khách hàng mới và mở tài khoản ngân hàng mới mặc định là **tài khoản thanh toán (`CHECKING`, `0 đ`)**; quản lý, tìm kiếm, chỉnh sửa hồ sơ khách hàng; phê duyệt yêu cầu mở sổ tiết kiệm, mở khoản vay (tự động giải ngân vào tài khoản thanh toán), điều chỉnh hạn mức, phiếu rút tiền tại quầy và yêu cầu mở khóa tài khoản.

### 3. Giao dịch, Rút tiền & Thanh toán VNPay Sandbox
- **Chuyển khoản & VietQR**: Chuyển khoản nội bộ UrBank và liên ngân hàng Napas 24/7, quét mã **VietQR** bằng CameraX + ML Kit hoặc tạo mã QR nhận tiền bằng ZXing.
- **VNPay Sandbox & Stripe Sandbox**: Thanh toán trực tiếp qua **VNPay Sandbox WebView** (ký số HMAC-SHA512, hỗ trợ cả trong Nạp tiền và Chuyển tiền), tự động bắt URL callback `vnpay_return` và gửi xác nhận tới máy chủ IPN Node.js (`/vnpay_ipn`, `/vnpay_return`).
- **Rút tiền không cần thẻ**: Tạo nhanh **mã rút tiền ATM 6 số + mã QR** (hiệu lực `15 phút`, không cần xác minh vân tay & Smart OTP ở bước tạo mã) hoặc lập **phiếu hẹn rút tiền tại quầy** gửi Officer phê duyệt.

### 4. Tiện ích, Ur-Rewards, Bản đồ & Chatbot
- **Tiện ích tài chính**: Thanh toán hóa đơn (lưu mã khách hàng & bật/tắt tự động trích nợ theo người dùng), Chuyển khoản định kỳ (`Một lần`, `Hàng ngày`, `Hàng tuần`, `Hàng tháng`, `Hàng năm`, chỉnh sửa & tự động chạy khi đến hạn), Chia hóa đơn (chia đều, theo phần trăm, tùy chỉnh và gửi thông báo nhắc trong ứng dụng), Danh bạ thụ hưởng (yêu thích, sửa, xóa có xác nhận), Phân tích chi tiêu (lọc theo tháng hiện tại / tháng trước / toàn thời gian, biểu đồ tròn & cột), Công cụ tính khoản vay (dư nợ giảm dần & chia đều gốc lãi) và Bảng tỷ giá ngoại tệ (mua tiền mặt, mua chuyển khoản, bán ra).
- **Dịch vụ đời sống & Ur-Rewards**: Đặt vé máy bay (chọn số lượng hành khách, trừ ghế trống), đặt phòng khách sạn (hạng phòng + lịch nhận/trả phòng), đặt vé xem phim, mua sắm trả góp (kiểm tra & trừ tồn kho), kèm lịch sử đặt chỗ/đơn hàng và tích điểm đổi voucher hoàn tiền trực tiếp hoặc ưu đãi đối tác.
- **Bản đồ Chi nhánh / ATM / CDM**: Sử dụng **OSMDroid (OpenStreetMap)** và **OSRM**, hỗ trợ tìm kiếm không dấu, duy trì trạng thái dẫn đường ổn định khi GPS cập nhật theo di chuyển thực tế và hỗ trợ mô phỏng di chuyển từng bước.
- **Chatbot AI**: Tra cứu số dư thực tế, lãi suất tiết kiệm hiện hành theo kỳ hạn, điều hướng nhanh tới các màn hình nghiệp vụ và lưu lịch sử hội thoại riêng cho từng người dùng.

---

## Kiến trúc & Công nghệ

- **Nền tảng**: Android SDK (`minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`), **Kotlin `2.4.21`**, **Java `17`**, **AGP `9.3.3`**, **Gradle `9.6.0`**.
- **Giao diện (UI)**: **Jetpack Compose BOM `2026.09.00`**, Material 3, Navigation Compose `2.8.9`, hỗ trợ giao diện Sáng / Tối.
- **Lưu trữ & DI**: **Room `2.8.5`** (`version = 6`, xuất schema tự động qua KSP `2.3.14`), kiến trúc **MVVM** với `StateFlow` và Manual DI (`AppContainer` / `ViewModelFactory`).
- **Camera, Sinh trắc học & Bản đồ**: `androidx.biometric:1.1.0`, CameraX `1.7.0`, ML Kit Barcode `17.3.0`, ML Kit Face Detection `16.1.7`, ZXing `3.5.4`, OSMDroid `6.1.20`.
- **Cloud (tùy chọn)**: Firebase BOM `33.7.0` (`firebase-auth`, `firebase-firestore`, `firebase-storage`) tự kích hoạt khi có `app/google-services.json`, kèm tự động chuẩn hóa email tên miền `@mebanking.vn` cũ sang `@urbanking.vn`.
- **Kiểm thử JVM**: JUnit `4.13.2`, Robolectric `4.14.1`, Kotlinx Coroutines Test `1.9.0`, Turbine `1.2.0`, Room Testing `2.8.5`.

---

## Cấu trúc thư mục

```text
UrBank/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json
│   ├── proguard-rules.pro
│   ├── schemas/                  # Schema Room JSON xuất tự động (v1..v6)
│   └── src/
│       ├── main/java/com/urbank/app/
│       │   ├── data/             # Room DB (v6), Entities, DAOs, Seeder, Firebase & Repositories
│       │   ├── domain/           # Domain Models, Chính sách bảo mật/giao dịch & Tính toán tài chính
│       │   ├── di/               # DefaultAppContainer & ViewModelFactory
│       │   ├── ui/               # Màn hình Jetpack Compose, ViewModel & Theme
│       │   ├── MainActivity.kt
│       │   └── UrBankApplication.kt
│       └── test/                 # Bộ Unit Test & Robolectric Integration Tests
├── vnpay-ipn-server/             # Máy chủ Node.js thử nghiệm VNPay IPN & Return URL
│   ├── server.js
│   └── README.md
├── gradle/
└── README.md
```

---

## Hướng dẫn build & chạy thử

### 1. Build APK Android (yêu cầu JDK 17)
```powershell
.\gradlew.bat :app:assembleDebug "-Dorg.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8" --no-daemon --console=plain
.\gradlew.bat :app:assembleRelease "-Dorg.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8" --no-daemon --console=plain
```
Đầu ra APK nằm tại:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

### 2. Chạy bộ kiểm thử đơn vị (Unit Test)
```powershell
.\gradlew.bat :app:testDebugUnitTest --no-daemon --console=plain
```

### 3. Chạy máy chủ VNPay IPN cục bộ (khi test VNPay Sandbox)
```powershell
cd vnpay-ipn-server
node server.js
```
Các endpoint mặc định trên cổng `3000`:
- Health check: `http://localhost:3000/health`
- IPN endpoint: `http://localhost:3000/vnpay_ipn`
- Return page: `http://localhost:3000/vnpay_return`

---

## Tài khoản mẫu mặc định

| Vai trò | Tên đăng nhập | Mật khẩu | Email liên hệ | CCCD / Ngày sinh mẫu |
|---|---|---|---|---|
| Khách hàng | `customer1` | `Password@123` | `quan.pham@urbanking.vn` | `079200012345` / `15/05/1995` |
| Giao dịch viên (Officer) | `officer1` | `Password@123` | `canbo.tran@urbanking.vn` | `079090054321` / `10/10/1990` |
