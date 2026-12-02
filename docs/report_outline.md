# Outline Chi Tiết Báo Cáo Ứng Dụng Ngân Hàng Số UrBank

Tài liệu này đóng vai trò khung sườn để triển khai nội dung báo cáo hoàn chỉnh thành văn bản. Tài liệu tập trung vào kiến trúc, công nghệ, thiết kế giao diện và danh mục yêu cầu chức năng / phi chức năng phục vụ kiểm thử và chụp ảnh minh họa.

---

## Chương 1. Architecture — Thiết Kế Kiến Trúc & Công Nghệ Hệ Thống

### 1.1. Tổng quan bài toán và phạm vi
- Bối cảnh thực tế: nhu cầu giao dịch tài chính di động nhanh gọn, xác thực đa lớp và phân tách rõ quyền hạn giữa **Khách hàng** và **Nhân viên ngân hàng (Officer)**.
- Mục tiêu hệ thống: xây dựng ứng dụng ngân hàng số Android nguyên bản (native) theo mô hình ngoại tuyến ưu tiên cục bộ (**Offline-First**), kết hợp khả năng đồng bộ đám mây tùy chọn, bản đồ chỉ đường trực tuyến và cổng thanh toán thử nghiệm **VNPay Sandbox**.
- Ranh giới mô phỏng: toàn bộ giao dịch nội bộ, sinh mã OTP, dữ liệu tiện ích đối tác và hoàn tiền ưu đãi phục vụ mục đích học tập/trình diễn, không kết nối hệ thống core banking hay thanh toán tiền thật.

### 1.2. Thiết kế kiến trúc hệ thống (MVVM phân lớp)
Hệ thống áp dụng kiến trúc **Model – View – ViewModel (MVVM)** kết hợp phân tách theo 3 tầng nghiệp vụ cùng cơ chế tiêm phụ thuộc thủ công (**Manual Dependency Injection**):
- **Tầng Giao diện (Presentation Layer):** Dựng giao diện khai báo bằng **Jetpack Compose**, áp dụng luồng dữ liệu một chiều (**Unidirectional Data Flow**). Màn hình gửi hành động người dùng xuống ViewModel và quan sát trạng thái cập nhật liên tục thông qua luồng trạng thái bất đồng bộ.
- **Tầng Nghiệp vụ (Domain Layer):** Tập trung toàn bộ quy tắc tài chính (tính lãi suất trần/sàn, kiểm soát hạn mức ngày, chính sách khóa tài khoản/thẻ, chính sách xác thực theo ngưỡng tiền), quy trình kiểm tra phiên đăng nhập và phân quyền theo vai trò.
- **Tầng Dữ liệu (Data Layer):** Áp dụng mẫu **Repository** làm đầu mối thống nhất (**Single Source of Truth**). Cơ sở dữ liệu **SQLite** thông qua thư viện **Room** chịu trách nhiệm lưu trữ chính ngay trên thiết bị; khi có cấu hình Firebase, dữ liệu được đồng bộ bất đồng bộ lên đám mây mà không làm nghẽn trải nghiệm người dùng.
- **Cổng thanh toán thử nghiệm & Máy chủ trung gian:** Ứng dụng ký tham số giao dịch theo chuẩn HMAC-SHA512 để mở giao diện thanh toán **VNPay Sandbox**, đồng thời có máy chủ cục bộ chạy **Node.js** xử lý endpoint trả về và callback **IPN** theo cơ chế chống trùng lặp giao dịch.

### 1.3. Công nghệ sử dụng và lý do lựa chọn

| Nhóm công nghệ | Tên thư viện / Nền tảng | Phiên bản thực tế | Lý do lựa chọn |
|---|---|---|---|
| **Nền tảng & Ngôn ngữ** | Android SDK (Min SDK 24, Compile/Target SDK 37), Kotlin, Java 17 | Kotlin `2.4.21`, AGP `9.3.3`, Gradle `9.6.0` | An toàn kiểu dữ liệu, hỗ trợ coroutine mạnh mẽ, tương thích chuẩn hệ sinh thái Android hiện đại. |
| **Giao diện & Điều hướng** | Jetpack Compose BOM, Material 3, Navigation Compose, Lifecycle | Compose BOM `2026.09.00`, Navigation `2.8.9`, Lifecycle `2.11.0`, Activity Compose `1.13.0`, Core KTX `1.18.0` | Xây dựng giao diện khai báo nhanh, tái sử dụng component dễ dàng, quản lý điều hướng một Activity mượt mà và hỗ trợ chuyển đổi chế độ Sáng/Tối. |
| **Lưu trữ cục bộ** | AndroidX Room (Runtime, KTX, Testing), SQLite, KSP | Room `2.8.5`, KSP `2.3.14` | Đảm bảo toàn vẹn giao dịch ACID thông qua transaction SQLite, xuất lược đồ kiểm soát nâng cấp qua các phiên bản cơ sở dữ liệu, tốc độ truy vấn cao khi mất mạng. |
| **Đồng bộ đám mây (Tùy chọn)** | Firebase BOM (Authentication, Cloud Firestore, Cloud Storage), Google Services, Coroutines Play Services | Firebase BOM `33.7.0`, Google Services `4.4.2`, Coroutines Play Services `1.9.0` | Bổ sung xác thực đám mây, đồng bộ tài khoản/giao dịch giữa nhiều thiết bị và lưu trữ ảnh eKYC nhanh chóng mà không cần tự vận hành hạ tầng server riêng. |
| **Sinh trắc học & Camera AI** | AndroidX Biometric, CameraX, Google ML Kit Barcode Scanning, Google ML Kit Face Detection, ZXing Core | Biometric `1.1.0`, CameraX `1.7.0`, ML Kit Barcode `17.3.0`, ML Kit Face Detection `16.1.7`, ZXing `3.5.4` | Tách biệt xác thực phần cứng thiết bị (vân tay/Face ID của máy) với quy trình nhận diện khuôn mặt trực tiếp trong app và đọc/tạo mã VietQR ngoại tuyến. |
| **Bản đồ & Định tuyến** | OSMDroid, dịch vụ định tuyến đường bộ OSRM trực tuyến | OSMDroid `6.1.20` | Hiển thị bản đồ OpenStreetMap miễn phí, không phụ thuộc khóa API trả phí; kết hợp dữ liệu chỉ đường theo đúng lộ trình đường phố thực tế. |
| **Thanh toán Sandbox** | VNPay Sandbox Gateway & Node.js HTTP Server | Chuẩn VNPay v2.1.0 | Đáp ứng đầy đủ quy trình tạo URL ký HMAC-SHA512, hiển thị qua WebView nội bộ và đối soát trả về qua IPN. |
| **Kiểm thử phần mềm** | JUnit, Robolectric, Kotlinx Coroutines Test, Turbine, AndroidX Test, Espresso, Compose UI Test | JUnit `4.13.2`, Robolectric `4.14.1`, Coroutines Test `1.9.0`, Turbine `1.2.0`, Test Core `1.6.1`, Ext JUnit `1.2.1`, Runner `1.7.0`, Espresso `3.7.0` | Hỗ trợ kiểm thử đơn vị cho logic tiền tệ/tài chính, kiểm thử luồng bất đồng bộ StateFlow và kiểm thử cơ sở dữ liệu Room ngay trên JVM. |

### 1.4. Giải thích lý do chọn mô hình kiến trúc
- **Tách biệt trách nhiệm (Separation of Concerns):** Tách rõ giao diện khỏi quy tắc tính toán lãi suất, hạn mức và kiểm tra bảo mật giúp dễ kiểm thử tự động và giảm lỗi khi thay đổi UI.
- **Trải nghiệm Offline-First:** Ứng dụng vẫn hoạt động mượt mà ngay cả khi kết nối mạng yếu hoặc chưa cấu hình dịch vụ đám mây nhờ cơ sở dữ liệu Room và dữ liệu khởi tạo sẵn.
- **DI thủ công gọn nhẹ:** Quy mô đồ án dùng container khởi tạo tập trung giúp nắm rõ vòng đời phụ thuộc, giảm thời gian biên dịch và dễ giả lập dữ liệu khi viết unit test.

---

## Chương 2. Analysis & Design — Phân Tích & Thiết Kế

### 2.1. Class diagrams
*(Phần này để trống để bổ sung sơ đồ lớp sau)*

### 2.2. UI — Thiết kế giao diện & Luồng màn hình
- **Hệ thống thiết kế chung:** Phong cách ngân hàng số hiện đại hỗ trợ hai chế độ **Sáng (Light)** và **Tối (Dark)**, thống nhất bảng chữ số dạng tabular, sử dụng **Exposed Dropdown Menu** cho các ô chọn tài khoản thay cho danh sách radio dài nhằm tối ưu không gian màn hình.
- **Nhóm màn hình Xác thực & Hồ sơ:**
  - Màn hình Đăng nhập (tự điền demo, sinh trắc học thiết bị, nút **Quên / Đổi mật khẩu** đối chiếu CCCD + Họ tên + Ngày sinh, nút **Liên hệ Officer** gửi nội dung hỗ trợ khi bị khóa hoặc sai thông tin).
  - Màn hình Hồ sơ cá nhân (hiển thị CCCD có nút mắt ẩn/hiện chi tiết, ngày sinh, email `@urbanking.vn`, đổi ảnh đại diện, đổi mật khẩu xác minh danh tính, liên hệ Officer).
- **Nhóm màn hình Tài chính lõi (Khách hàng):**
  - Màn hình Trang chủ (hiển thị thẻ tài khoản Thanh toán / Tiết kiệm / Vay thế chấp với đúng nhóm nút thao tác phù hợp từng loại thẻ, mở tài khoản trực tuyến kèm danh sách cuộn ngang số tài khoản UrBank).
  - Các màn hình Giao dịch: Chuyển tiền (nội bộ / liên ngân hàng / qua cổng WebView VNPay), Nạp tiền, Tất toán & Rút tiền, Lịch sử giao dịch & Biên lai điện tử, Quét & Tạo mã VietQR.
- **Nhóm màn hình Bảo mật, Tiện ích & Điều hướng:**
  - Quản lý Thẻ (bật/tắt thanh toán online, khóa thẻ, giữ nguyên số dư), Trung tâm Bảo mật (tách biệt công tắc sinh trắc học thiết bị và quét mặt > 10 triệu bắt buộc, đổi Smart OTP, khóa tài khoản đóng băng giao dịch).
  - Tiết kiệm số, Công cụ tính khoản vay & tỷ giá, Thanh toán hóa đơn, Thống kê chi tiêu, Ur-Rewards, Trợ lý ảo Chatbot, Bản đồ tìm kiếm chi nhánh/ATM/CDM.
- **Nhóm màn hình Nhân viên ngân hàng (Officer Dashboard):**
  - Danh sách & tìm kiếm khách hàng, trạng thái eKYC / khóa đăng nhập (kèm nút mở khóa nhanh), tab Tạo khách hàng mới (đầy đủ CCCD, Ngày sinh), tab Hàng đợi phê duyệt (hồ sơ mở tài khoản eKYC, yêu cầu đổi hạn mức, phiếu rút tiền tại quầy, yêu cầu mở khóa / cấp lại mật khẩu từ khách hàng).

### 2.3. Database design
*(Phần này để trống để bổ sung thiết kế cơ sở dữ liệu sau)*

---

## Chương 3. Features — Đặc Tả Tính Năng & Yêu Cầu Kiểm Thử

### 3.1. User profiles (Hồ sơ người dùng)
- **Outline nội dung:**
  - Hiển thị đầy đủ thông tin định danh khách hàng/nhân viên: tên đăng nhập, họ và tên, số điện thoại, email liên hệ miền `@urbanking.vn`, ngày sinh và số CCCD.
  - Tính năng ẩn/hiện số CCCD chi tiết trực tiếp bằng nút biểu tượng con mắt.
  - Hỗ trợ đổi mật khẩu tài khoản có xác minh danh tính cá nhân, cập nhật ảnh đại diện và gửi yêu cầu hỗ trợ hành chính tới nhân viên ngân hàng.
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Hiển thị chính xác thông tin người dùng đang đăng nhập trên màn hình Hồ sơ (không bị lẫn dữ liệu phiên người dùng trước).
  2. Số CCCD mặc định được che một phần; nhấn nút biểu tượng con mắt phải hiển thị đầy đủ 12 chữ số CCCD và nhấn lại để che.
  3. Tính năng **Đổi mật khẩu tài khoản**: bắt buộc nhập đúng đồng thời **Số CCCD**, **Họ và tên**, **Ngày sinh (`dd/MM/yyyy`)** cùng mật khẩu cũ mới cho phép cập nhật mật khẩu mới.
  4. Nếu nhập sai thông tin cá nhân hoặc cần hỗ trợ, nhấn **Liên hệ Officer** cho phép chọn loại yêu cầu, nhập nội dung chi tiết và gửi thành công về hàng đợi của Officer.
  5. Phía Officer có thể xem đầy đủ CCCD, Ngày sinh, tạo khách hàng mới và cập nhật hồ sơ khách hàng.
- **Yêu cầu phi chức năng:**
  - Dữ liệu hồ sơ thay đổi phải được lưu bền vững vào cơ sở dữ liệu cục bộ ngay lập tức và đồng bộ khi có mạng.
  - Khách hàng không được phép tự ý chỉnh sửa thông tin định danh cốt lõi (họ tên/CCCD/email) khi chưa qua nhân viên ngân hàng, đảm bảo tính toàn vẹn KYC.

### 3.2. Security requirements (Yêu cầu bảo mật)
- **Outline nội dung:**
  - Cô lập phiên làm việc theo vai trò (Khách hàng và Officer) và tự động xử lý hết hạn phiên.
  - Cơ chế chống dò mật khẩu: sai 5 lần liên tiếp kích hoạt khóa leo thang (**1 phút → 5 phút → khóa vĩnh viễn tài khoản**), sau khi khóa vĩnh viễn chặn cả đăng nhập bằng sinh trắc học cho tới khi Officer duyệt mở khóa.
  - Phân tách hai cơ chế sinh trắc học: **(1) Sinh trắc học thiết bị** (vân tay/Face ID của máy, người dùng bật/tắt tự do để đăng nhập & duyệt giao dịch nhỏ) và **(2) Quét gương mặt eKYC của app** (bắt buộc không thể tắt cho giao dịch trên 10 triệu đồng hoặc vượt tổng mức chi 20 triệu đồng/ngày).
  - Phân biệt rõ 3 mức độ kiểm soát rủi ro: **Tắt thanh toán trực tuyến** (chỉ chặn kênh online), **Khóa thẻ** (chặn POS/ATM/online nhưng vẫn chuyển khoản app bình thường), và **Khóa tài khoản ngân hàng** (đóng băng toàn bộ quyền giao dịch nhưng giữ nguyên hoàn toàn số dư và hạn mức gốc).
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Nhập sai mật khẩu 5 lần liên tiếp: lần khóa 1 đếm ngược 1 phút; đợt sai tiếp theo tăng lên 5 phút; đợt sai thứ 3 khóa vĩnh viễn tài khoản và hiển thị hướng dẫn liên hệ Officer.
  2. Công tắc **Sinh trắc học thiết bị** trong Hồ sơ / Trung tâm bảo mật tắt mở ổn định, không tự động bật lại sau khi tắt; khi tắt không yêu cầu vân tay máy lúc đăng nhập nhưng giao dịch > 10 triệu vẫn bắt buộc quét gương mặt qua camera.
  3. Mục **Quên mật khẩu** ngoài màn hình đăng nhập kiểm tra khớp 3 trường CCCD + Họ tên + Ngày sinh; nếu sai hoặc tài khoản đã khóa vĩnh viễn thì chuyển sang màn hình gửi yêu cầu lên Officer và Officer duyệt mở khóa/cấp lại mật khẩu thành công.
  4. Kiểm tra ma trận **Tắt thanh toán trực tuyến**, **Khóa thẻ**, **Khóa tài khoản**: số dư và hạn mức gốc vẫn được bảo toàn, chỉ chặn đúng phạm vi kênh giao dịch tương ứng.
- **Yêu cầu phi chức năng:**
  - Mật khẩu và mã PIN Smart OTP phải được băm an toàn một chiều trước khi lưu trữ, không lưu văn bản thuần.
  - Sinh mã OTP ngẫu nhiên an toàn cho mỗi lần xác thực, thay thế hoàn toàn giá trị cố định cũ.

### 3.3. Account management (Quản lý tài khoản)
- **Outline nội dung:**
  - Quản lý đồng thời 3 loại tài khoản với hành vi và bộ nút thao tác đặc thù:
    - **Tài khoản thanh toán (Checking):** quản lý dòng tiền hằng ngày, số dư khởi tạo `0 đồng`, duy trì tối thiểu `0 đồng`.
    - **Tài khoản tiết kiệm (Savings):** điều kiện mở online phải có sẵn tài khoản thanh toán nguồn, chọn kỳ hạn (1, 3, 6, 12 tháng) và hình thức nhận lãi (cuối kỳ, đầu kỳ, hằng tháng), số tiền gửi online tối thiểu `100.000 đồng`, rút trước hạn áp dụng lãi không kỳ hạn; UI chi tiết chỉ giữ các thao tác **Gửi thêm**, **Tất toán/Rút**, **Lịch sử**.
    - **Tài khoản vay thế chấp (Mortgage):** ghi nhận dư nợ gốc (giải ngân tối đa `70%–85%` giá trị tài sản bảo đảm, lãi suất tối đa `20%`), giảm dần dư nợ khi trả nợ; UI chi tiết giữ **Trả nợ khoản vay**, **Lịch sử trả nợ**, **Lịch trả nợ dự kiến**.
  - Quy trình mở tài khoản trực tuyến mới: lược bỏ các bước thủ tục giấy tờ tại quầy, cho phép chọn số tài khoản UrBank qua danh sách cuộn ngang hoặc tự nhập kiểm tra đúng chuẩn UrBank, xác thực khuôn mặt eKYC và gửi Officer phê duyệt.
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Trên màn hình Mở tài khoản trực tuyến: nhãn **"Chọn số tài khoản UrBank"** hiển thị đầy đủ không bị cắt chữ; có dãy số ngẫu nhiên trượt ngang để lựa chọn hoặc nhập tay kiểm tra đúng định dạng UrBank.
  2. Chọn mở **Tài khoản thanh toán**: không hiển thị ô nhập số dư khởi tạo, tài khoản được tạo với số dư `0 đ` sau khi Officer duyệt.
  3. Chọn mở **Tài khoản tiết kiệm**: bắt buộc chọn Tài khoản thanh toán nguồn hợp lệ, kỳ hạn, hình thức nhận lãi và số tiền từ `100.000 đ` trở lên; khi Officer duyệt thì trừ tiền từ tài khoản thanh toán sang sổ tiết kiệm.
  4. Chọn mở **Tài khoản vay thế chấp**: nhập giá trị tài sản bảo đảm để tính nhanh hạn mức trong khung `70%–85%`, chọn kỳ hạn và gửi Officer duyệt kích hoạt dư nợ gốc.
  5. Kiểm tra nút điều hướng nhanh trên màn hình chính cho từng thẻ (Tiết kiệm có Gửi thêm & Tất toán/Rút; Vay thế chấp có Trả nợ khoản vay & Lịch sử trả nợ).
- **Yêu cầu phi chức năng:**
  - Mọi số tiền tính toán bằng kiểu số nguyên đơn vị VND nhằm tránh sai số dấu phẩy động.
  - Trạng thái tài khoản chờ duyệt và tài khoản đã kích hoạt phải tách biệt rõ, không cho phép giao dịch trên tài khoản chưa được Officer kích hoạt.

### 3.4. Transaction Management (Quản lý giao dịch)
- **Outline nội dung:**
  - Chuyển tiền nội bộ UrBank và chuyển nhanh liên ngân hàng (NAPAS 24/7).
  - Tích hợp **VNPay Sandbox** trong cả luồng Nạp tiền và Chuyển tiền (mở thẳng WebView cổng VNPay không hiển thị mã lệnh kỹ thuật thừa, chuẩn hóa tham số ký HMAC-SHA512 tránh lỗi chữ ký, kèm máy chủ IPN trung gian).
  - Rút tiền không dùng thẻ (ATM) và đặt lịch rút tại quầy; All-in-one tất toán/rút tiết kiệm dùng **Exposed Dropdown Menu**, mức tối thiểu `10.000 đồng` và các nút mệnh giá cộng dồn trực tiếp.
  - Tạo & quét mã VietQR bằng CameraX/ML Kit và tra cứu lịch sử biến động số dư.
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Thực hiện chuyển khoản nội bộ và liên ngân hàng thành công, trừ/cộng đúng số dư, lưu lịch sử và tạo biên lai.
  2. Ở màn hình **Chuyển tiền** và **Nạp tiền**, chọn **Cổng VNPAY**: mở WebView tải thành công trang thanh toán sandbox VNPay (không gặp lỗi `Sai chữ ký 70`), hoàn tất luồng xác thực.
  3. Ở màn hình **Rút tiền** và hộp thoại **Nạp/Rút Tiết kiệm**: chọn tài khoản qua **Exposed Dropdown Menu** gọn gàng, nhập dưới `10.000 đồng` phải báo lỗi, bấm các nút mệnh giá sẽ cộng dồn vào ô số tiền thay vì ghi đè.
  4. Chuyển khoản vượt quá `10.000.000 đ` hoặc tổng chi trong ngày vượt hạn mức kích hoạt bắt buộc quét gương mặt.
- **Yêu cầu phi chức năng:**
  - Cập nhật số dư giao dịch diễn ra theo cơ chế nguyên tử (atomic transaction) tránh sai lệch khi nhấn liên tiếp nhiều lần.
  - Phản hồi trạng thái xử lý và thông báo lỗi bằng tiếng Việt rõ ràng trong thời gian dưới 1 giây với các giao dịch nội bộ.

### 3.5. Utilities (Tiện ích)
- **Outline nội dung:**
  - Nhóm tiện ích tài chính: Thanh toán hóa đơn định kỳ, Chuyển tiền theo lịch, Chia hóa đơn nhóm, Lưu danh bạ thụ hưởng, Phân tích thu chi theo tháng, Công cụ ước tính khoản vay (khống chế trần lãi suất `20%/năm` và kỳ hạn hợp lệ) & Quy đổi tỷ giá.
  - Hệ thống khách hàng thân thiết **Ur-Rewards**: tích điểm hội viên từ giao dịch, đổi mã ưu đãi & phiếu hoàn tiền đối tác bên ngoài; mã sau khi sử dụng tại đối tác được người dùng **xác nhận đã dùng và xóa khỏi danh sách**, tuyệt đối không cộng trực tiếp vào số dư tài khoản ngân hàng.
  - Hệ sinh thái mô phỏng dịch vụ: Đặt vé máy bay, Đặt phòng khách sạn, Đặt vé xem phim và Mua sắm.
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Thanh toán hóa đơn điện/nước/viễn thông thành công và cập nhật vào biểu đồ phân tích chi tiêu.
  2. Sử dụng công cụ tính khoản vay điều chỉnh số tiền và mức lãi suất nằm trong khoảng sàn/trần (`2%–20%/năm`) hiển thị đúng lịch trả nợ dự kiến.
  3. Trong **Ur-Rewards**, đổi một phiếu hoàn tiền đối tác hoặc voucher ăn uống: kiểm tra số dư tài khoản thanh toán ngân hàng **không tăng lên**, mã xuất hiện tại mục **Quà Của Tôi**.
  4. Tại **Quà Của Tôi**, bấm **"Xác nhận đã dùng & Xóa"** (trong thẻ hoặc chi tiết voucher): mã biến mất khỏi danh sách của người dùng.
- **Yêu cầu phi chức năng:**
  - Tương tác giữa các tiện ích (thanh toán hóa đơn, đặt vé) sử dụng chung nguồn kiểm tra tài khoản, OTP và hạn mức bảo mật của hệ thống chính.

### 3.6. Navigation (Bản đồ & Điều hướng chi nhánh)
- **Outline nội dung:**
  - Hiển thị trực tiếp bản đồ trực tuyến **OpenStreetMap** (loại bỏ chế độ Offline Vector và chip chuyển chế độ bản đồ cũ).
  - Tìm kiếm chi nhánh, máy ATM 24/7 và máy nộp tiền tự động CDM theo bộ lọc, khoảng cách và thời gian đi bộ dự kiến.
  - Tính toán đường đi theo tuyến đường thực tế thông qua **OSRM**; vẽ đường dẫn sạch từ vị trí hiện tại tới **duy nhất điểm đích đã chọn** (loại bỏ toàn bộ các chấm node trung gian gây rối trên mặt đường).
  - Thanh chỉ đường từng bước thống nhất 3 hướng rẽ rõ ràng: **`Đi thẳng`**, **`Hướng trái`**, **`Hướng phải`** (và **`Đến nơi`**), hỗ trợ chọn giả lập vị trí hoặc mở Google Maps ngoài.
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Mở màn hình Bản đồ hiển thị thẳng bản đồ OpenStreetMap thực tế, không còn nút/chế độ "Offline Vector".
  2. Chọn một chi nhánh / ATM và nhấn **"Chỉ đường"**: trên bản đồ chỉ hiện vị trí của bạn, tuyến đường xanh và **1 ghim địa điểm đích**, không còn hàng loạt chấm tròn nhỏ dọc đường.
  3. Thanh hướng dẫn phía trên cập nhật chính xác tuần tự các chặng với nhãn chuẩn **`Đi thẳng`**, **`Hướng trái`**, **`Hướng phải`**.
  4. Lọc theo Chi nhánh / ATM 24/7 / CDM và tìm kiếm theo từ khóa cập nhật danh sách tức thì.
- **Yêu cầu phi chức năng:**
  - Hỗ trợ cấp quyền vị trí GPS chuẩn Android, yêu cầu bật GPS rõ ràng khi dịch vụ vị trí bị tắt.
  - Phản hồi thao tác thu phóng, chọn chi nhánh mượt mà, không gây giật lag UI khi vẽ tuyến đường dài.

### 3.7. Chatbot (Trợ lý ảo thông minh)
- **Outline nội dung:**
  - Trợ lý ảo tích hợp sẵn giúp khách hàng tra cứu nhanh thông tin tài khoản, hạn mức bảo mật, hướng dẫn sử dụng các tính năng ngân hàng (chuyển tiền, tiết kiệm, rút tiền không thẻ, đổi PIN) bằng ngôn ngữ tự nhiên tiếng Việt.
  - Cung cấp gợi ý câu hỏi nhanh và nút điều hướng trực tiếp từ khung hội thoại sang tính năng tương ứng.
- **Yêu cầu chức năng (để test & chụp ảnh):**
  1. Người dùng chọn câu hỏi gợi ý hoặc gõ câu hỏi về chuyển tiền, rút tiền không thẻ, đổi mã PIN, lãi suất tiết kiệm hoặc hạn mức sinh trắc học.
  2. Chatbot nhận diện đúng ý định, trả lời ngắn gọn kèm thẻ hành động nhanh để mở đúng màn hình tính năng được hỏi.
- **Yêu cầu phi chức năng:**
  - Hoạt động phản hồi tức thì ngay cả khi thiết bị mất kết nối mạng nhờ bộ xử lý ý định cục bộ.
