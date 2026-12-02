# UrBank VNPAY Sandbox IPN Server (Local + Ngrok)

Server Node.js thuần (không cần cài thêm thư viện ngoài) để cung cấp **IPN URL** và **Return URL** khi đăng ký & kiểm thử VNPAY Sandbox.

## 1. Chạy server IPN tại máy local

Mở PowerShell tại thư mục `UrBank\vnpay-ipn-server`:

```powershell
$env:VNP_TMN_CODE = "YOUR_TMN_CODE"
$env:VNP_HASH_SECRET = "YOUR_HASH_SECRET"
$env:PORT = "3000"
node server.js
```

> Nếu chưa có `VNP_TMN_CODE` / `VNP_HASH_SECRET` (đang cần IPN URL trước để điền form đăng ký VNPAY), vẫn có thể chạy `node server.js` và mở Ngrok trước; sau khi VNPAY cấp secret qua email thì set lại biến môi trường và chạy lại `node server.js`.

## 2. Mở tunnel HTTPS bằng Ngrok

Nếu máy chưa có `ngrok`, cài nhanh qua Winget:

```powershell
winget install Ngrok.Ngrok
```

Sau đó đăng nhập token Ngrok (nếu lần đầu dùng) và mở một cửa sổ terminal khác:

```powershell
ngrok http 3000
```

Ngrok sẽ cấp một địa chỉ HTTPS công khai, ví dụ:
`https://abc123.ngrok-free.app`

Khi đó:
- **IPN URL** điền vào cổng Merchant VNPAY: `https://abc123.ngrok-free.app/vnpay_ipn`
- **Return URL** (nếu VNPAY yêu cầu `https://`): `https://abc123.ngrok-free.app/vnpay_return`
- **Health check**: `https://abc123.ngrok-free.app/health`

## 3. Lưu ý khi tích hợp vào app Android

Sau khi nhận được từ VNPAY Sandbox:
1. `vnp_TmnCode`
2. `vnp_HashSecret`
3. URL Ngrok (hoặc domain cố định)

Hãy gửi lại để cập nhật vào `VnPaySandboxSigner` trong app UrBank.
