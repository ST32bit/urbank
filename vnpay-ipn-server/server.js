const http = require("node:http");
const crypto = require("node:crypto");

const PORT = Number(process.env.PORT || 3000);
const VNP_TMN_CODE = (process.env.VNP_TMN_CODE || "QTZ7MGN7").trim();
const VNP_HASH_SECRET = (process.env.VNP_HASH_SECRET || "CPIFOVGATWOLHYTXBHDZCYFCPZUPLXPF").trim();

// In-memory transaction log for idempotent IPN confirmation (RspCode 02 on replay)
const confirmedOrders = new Map();

function encodeVnpValue(value) {
  return encodeURIComponent(String(value))
    .replace(/[!'()*]/g, (c) => "%" + c.charCodeAt(0).toString(16).toUpperCase())
    .replace(/%20/g, "+");
}

function verifyVnpSignature(searchParams, secret) {
  const secureHash = searchParams.get("vnp_SecureHash");
  if (!secureHash || !secret) return false;

  const sortedKeys = [];
  for (const key of searchParams.keys()) {
    if (key !== "vnp_SecureHash" && key !== "vnp_SecureHashType") {
      sortedKeys.push(key);
    }
  }
  sortedKeys.sort();

  const hashData = sortedKeys
    .map((key) => `${encodeVnpValue(key)}=${encodeVnpValue(searchParams.get(key) || "")}`)
    .join("&");

  const computed = crypto
    .createHmac("sha512", secret)
    .update(Buffer.from(hashData, "utf-8"))
    .digest("hex");

  return computed.toLowerCase() === secureHash.toLowerCase();
}

function sendJson(res, statusCode, payload) {
  res.writeHead(statusCode, { "Content-Type": "application/json; charset=utf-8" });
  res.end(JSON.stringify(payload));
}

const server = http.createServer((req, res) => {
  const requestUrl = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
  const path = requestUrl.pathname;

  if (path === "/health") {
    return sendJson(res, 200, {
      status: "ok",
      service: "urbank-vnpay-ipn",
      hasSecretConfigured: Boolean(VNP_HASH_SECRET),
      hasTmnCodeConfigured: Boolean(VNP_TMN_CODE),
      timestamp: new Date().toISOString(),
    });
  }

  if (path === "/vnpay_ipn") {
    const params = requestUrl.searchParams;
    const txnRef = params.get("vnp_TxnRef") || "";
    const amountRaw = Number(params.get("vnp_Amount") || "0");
    const responseCode = params.get("vnp_ResponseCode") || "";
    const transactionStatus = params.get("vnp_TransactionStatus") || "";
    const tmnCode = params.get("vnp_TmnCode") || "";

    console.log(
      `[${new Date().toISOString()}] IPN received: txnRef=${txnRef} amount=${amountRaw / 100} VND respCode=${responseCode} status=${transactionStatus}`
    );

    if (!VNP_HASH_SECRET) {
      console.warn("[WARN] VNP_HASH_SECRET is not set. Set VNP_HASH_SECRET before testing live VNPAY IPN.");
      return sendJson(res, 200, { RspCode: "99", Message: "Server missing VNP_HASH_SECRET" });
    }

    if (!verifyVnpSignature(params, VNP_HASH_SECRET)) {
      console.warn(`[WARN] Invalid signature for txnRef=${txnRef}`);
      return sendJson(res, 200, { RspCode: "97", Message: "Checksum failed" });
    }

    if (VNP_TMN_CODE && tmnCode !== VNP_TMN_CODE) {
      return sendJson(res, 200, { RspCode: "01", Message: "Invalid TmnCode" });
    }

    if (!txnRef || !Number.isFinite(amountRaw) || amountRaw <= 0) {
      return sendJson(res, 200, { RspCode: "04", Message: "Invalid amount or order" });
    }

    const existing = confirmedOrders.get(txnRef);
    if (existing) {
      if (existing.amountRaw !== amountRaw) {
        return sendJson(res, 200, { RspCode: "04", Message: "Amount mismatch" });
      }
      return sendJson(res, 200, { RspCode: "02", Message: "Order already confirmed" });
    }

    confirmedOrders.set(txnRef, {
      txnRef,
      amountRaw,
      responseCode,
      transactionStatus,
      confirmedAt: new Date().toISOString(),
    });

    return sendJson(res, 200, { RspCode: "00", Message: "Confirm Success" });
  }

  if (path === "/vnpay_return") {
    const params = requestUrl.searchParams;
    const txnRef = params.get("vnp_TxnRef") || "";
    const responseCode = params.get("vnp_ResponseCode") || "";
    const valid = VNP_HASH_SECRET ? verifyVnpSignature(params, VNP_HASH_SECRET) : false;
    const isSuccess = valid && responseCode === "00";
    const appDeepLink = `urbank://vnpay-return?${params.toString()}`;

    res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
    res.end(`<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>UrBank - Kết quả thanh toán VNPAY</title>
  <style>
    body { font-family: system-ui, sans-serif; background: #0f172a; color: #f8fafc; display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; }
    .card { background: #1e293b; border: 1px solid #334155; border-radius: 16px; padding: 24px; max-width: 380px; text-align: center; }
    .btn { display: inline-block; margin-top: 16px; padding: 12px 20px; border-radius: 10px; background: #2563eb; color: #fff; text-decoration: none; font-weight: 700; }
  </style>
</head>
<body>
  <div class="card">
    <h2>${isSuccess ? "Thanh toán thành công" : "Kết quả giao dịch VNPAY"}</h2>
    <p>Mã giao dịch: <strong>${txnRef || "N/A"}</strong></p>
    <p>Mã phản hồi: <strong>${responseCode || "N/A"}</strong></p>
    <a class="btn" href="${appDeepLink}">Quay lại ứng dụng UrBank</a>
  </div>
</body>
</html>`);
    return;
  }

  return sendJson(res, 404, { error: "Not Found" });
});

server.listen(PORT, () => {
  console.log(`UrBank VNPAY IPN server listening on http://localhost:${PORT}`);
  console.log(`- Health check : http://localhost:${PORT}/health`);
  console.log(`- IPN endpoint : http://localhost:${PORT}/vnpay_ipn`);
  console.log(`- Return page  : http://localhost:${PORT}/vnpay_return`);
});
