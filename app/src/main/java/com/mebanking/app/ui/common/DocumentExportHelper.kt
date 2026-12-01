package com.mebanking.app.ui.common

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.util.CurrencyFormatter
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates clean offline E-Slip PNG receipts, certified PDF statements with digital stamps,
 * and UTF-8 Excel-friendly CSV files, shared securely via [FileProvider].
 */
object DocumentExportHelper {

    private fun exportDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun contentUriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun shareReceiptImage(
        context: Context,
        receipt: TransactionReceipt,
        formattedTime: String,
    ): Result<Uri> = runCatching {
        val width = 1080
        val height = 1480
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Clean ivory background (no status bar / navigation bar chrome)
        canvas.drawColor(Color.parseColor("#F4F7FC"))

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val cardRect = RectF(44f, 44f, width - 44f, height - 44f)
        canvas.drawRoundRect(cardRect, 38f, 38f, cardPaint)

        // Header Royal Sapphire Banner
        val headerRect = RectF(44f, 44f, width - 44f, 430f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                44f, 44f, width - 44f, 430f,
                intArrayOf(Color.parseColor("#060B19"), Color.parseColor("#1E3A8A")),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.save()
        val clipPath = android.graphics.Path().apply {
            addRoundRect(
                headerRect,
                floatArrayOf(38f, 38f, 38f, 38f, 0f, 0f, 0f, 0f),
                android.graphics.Path.Direction.CW,
            )
        }
        canvas.clipPath(clipPath)
        canvas.drawRect(headerRect, headerPaint)
        canvas.restore()

        val centerText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
        }

        centerText.textSize = 26f
        centerText.color = Color.parseColor("#93C5FD")
        centerText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("YOURBANK  •  BIÊN LAI ĐIỆN TỬ", width / 2f, 118f, centerText)

        // Emerald check circle
        val badgeOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2034D399") }
        val badgeInner = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#10B981") }
        canvas.drawCircle(width / 2f, 200f, 54f, badgeOuter)
        canvas.drawCircle(width / 2f, 200f, 42f, badgeInner)
        val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 8f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            style = Paint.Style.STROKE
        }
        val checkPath = android.graphics.Path().apply {
            moveTo(width / 2f - 18f, 202f)
            lineTo(width / 2f - 4f, 217f)
            lineTo(width / 2f + 22f, 185f)
        }
        canvas.drawPath(checkPath, checkPaint)

        centerText.textSize = 28f
        centerText.color = Color.parseColor("#34D399")
        canvas.drawText("GIAO DỊCH THÀNH CÔNG", width / 2f, 294f, centerText)

        centerText.textSize = 54f
        centerText.color = Color.WHITE
        canvas.drawText(CurrencyFormatter.formatVnd(receipt.amount), width / 2f, 362f, centerText)

        centerText.textSize = 24f
        centerText.color = Color.parseColor("#CBD5E1")
        centerText.typeface = Typeface.DEFAULT
        canvas.drawText(receipt.transactionType, width / 2f, 402f, centerText)

        // Detail rows
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 26f
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 2f
            pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
        }

        val rows = buildList {
            add("Thời gian" to formattedTime)
            add("Mã giao dịch" to "#${receipt.transactionId}")
            add("Mã tham chiếu" to receipt.referenceCode)
            if (receipt.fromAccountNumber.isNotBlank()) {
                val sender = if (receipt.fromAccountName.isNotBlank()) {
                    "${receipt.fromAccountName} (${receipt.fromAccountNumber})"
                } else {
                    receipt.fromAccountNumber
                }
                add("Tài khoản chuyển" to sender)
            }
            if (receipt.toAccountNumber.isNotBlank()) {
                val receiver = if (receipt.toAccountName.isNotBlank()) {
                    "${receipt.toAccountName} (${receipt.toAccountNumber})"
                } else {
                    receipt.toAccountNumber
                }
                add("Người nhận" to receiver)
            }
            add("Ngân hàng nhận" to receipt.bankName)
        }

        var y = 505f
        rows.forEach { (label, value) ->
            canvas.drawText(label, 96f, y, labelPaint)
            canvas.drawText(value, width - 96f, y, valuePaint)
            y += 32f
            canvas.drawLine(96f, y, width - 96f, y, dividerPaint)
            y += 58f
        }

        // Wrapped Note section
        canvas.drawText("Nội dung giao dịch", 96f, y, labelPaint)
        y += 22f
        val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val noteLayout = StaticLayout.Builder
            .obtain(receipt.note.ifBlank { "Giao dịch YourBank" }, 0, receipt.note.ifBlank { "Giao dịch YourBank" }.length, notePaint, width - 192)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(6f, 1f)
            .build()
        canvas.save()
        canvas.translate(96f, y)
        noteLayout.draw(canvas)
        canvas.restore()

        // Certified footer stamp
        val footerBox = RectF(96f, height - 210f, width - 96f, height - 92f)
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EFF6FF") }
        val footerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(footerBox, 20f, 20f, footerBg)
        canvas.drawRoundRect(footerBox, 20f, 20f, footerStroke)

        centerText.textSize = 24f
        centerText.color = Color.parseColor("#1E3A8A")
        centerText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("CHỨNG THỰC GIAO DỊCH ĐIỆN TỬ • YOURBANK", width / 2f, height - 156f, centerText)
        centerText.textSize = 21f
        centerText.color = Color.parseColor("#475569")
        centerText.typeface = Typeface.DEFAULT
        canvas.drawText("Bảo mật FIDO2 256-bit • Hotline hỗ trợ 24/7: 1900 8888", width / 2f, height - 118f, centerText)

        val outFile = File(exportDir(context), "YourBank_BienLai_${receipt.transactionId}.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        bitmap.recycle()

        val uri = contentUriFor(context, outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Biên lai giao dịch YourBank #${receipt.transactionId}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Chia sẻ ảnh biên lai YourBank"))
        uri
    }

    fun exportTransactionsPdf(
        context: Context,
        title: String,
        accountLabel: String,
        accountHolder: String,
        filterLabel: String,
        totalIncome: Long,
        totalExpense: Long,
        closingBalance: Long?,
        statementCode: String?,
        transactions: List<TransactionEntity>,
        ownedAccountIds: Set<Long>,
    ): Result<Uri> = runCatching {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val nowStr = dateFmt.format(Date())

        val headerBg = Paint().apply { color = Color.parseColor("#0F172A") }
        val accentPaint = Paint().apply { color = Color.parseColor("#1E3A8A") }
        val boxPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DC2626")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val stampText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DC2626")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val h1Paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subWhite = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93C5FD")
            textSize = 10f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
        }
        val boldBody = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9f
        }

        val chunkSize = 18
        val pagesData = if (transactions.isEmpty()) listOf(emptyList()) else transactions.chunked(chunkSize)

        pagesData.forEachIndexed { pageIndex, chunk ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
            val page = pdf.startPage(pageInfo)
            val c = page.canvas

            // Header bar
            c.drawRect(0f, 0f, pageWidth.toFloat(), 76f, headerBg)
            c.drawText(title, 32f, 34f, h1Paint)
            c.drawText("YourBank Digital Statement  •  Xuất lúc $nowStr  •  Trang ${pageIndex + 1}/${pagesData.size}", 32f, 54f, subWhite)

            var y = 98f
            if (pageIndex == 0) {
                val metaBox = RectF(32f, y, pageWidth - 32f, y + 92f)
                c.drawRoundRect(metaBox, 8f, 8f, boxPaint)
                c.drawRoundRect(metaBox, 8f, 8f, borderPaint)

                c.drawText("Chủ tài khoản: $accountHolder", 44f, y + 20f, boldBody)
                c.drawText("Phạm vi: $accountLabel  •  Bộ lọc: $filterLabel", 44f, y + 36f, mutedPaint)
                if (!statementCode.isNullOrBlank()) {
                    c.drawText("Mã sao kê: $statementCode", 44f, y + 52f, mutedPaint)
                }
                c.drawText(
                    "Tổng thu: +${CurrencyFormatter.formatVnd(totalIncome)}    |    Tổng chi: -${CurrencyFormatter.formatVnd(totalExpense)}",
                    44f,
                    y + 72f,
                    boldBody,
                )
                if (closingBalance != null) {
                    c.drawText("Số dư: ${CurrencyFormatter.formatVnd(closingBalance)}", 44f, y + 86f, mutedPaint)
                }

                // Official MEbanking certified digital stamp
                val stampRect = RectF(pageWidth - 178f, y + 14f, pageWidth - 44f, y + 78f)
                c.drawRoundRect(stampRect, 8f, 8f, stampPaint)
                c.drawText("YOURBANK VERIFIED", stampRect.centerX(), stampRect.top + 22f, stampText)
                c.drawText("ĐÃ XÁC THỰC ĐIỆN TỬ", stampRect.centerX(), stampRect.top + 38f, stampText)
                c.drawText(nowStr.take(10), stampRect.centerX(), stampRect.top + 54f, stampText)

                y += 110f
            }

            // Table Header
            c.drawRect(32f, y, pageWidth - 32f, y + 24f, accentPaint)
            val thPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText("Thời gian", 38f, y + 16f, thPaint)
            c.drawText("Loại / Nội dung", 132f, y + 16f, thPaint)
            c.drawText("Số tiền", 470f, y + 16f, thPaint)
            y += 32f

            if (chunk.isEmpty()) {
                c.drawText("Không có giao dịch trong kỳ sao kê được chọn.", 38f, y + 16f, mutedPaint)
            } else {
                chunk.forEachIndexed { idx, tx ->
                    if (idx % 2 == 1) {
                        c.drawRect(32f, y - 10f, pageWidth - 32f, y + 20f, boxPaint)
                    }
                    val isDeposit = tx.type == TransactionType.DEPOSIT
                    val isUserDest = tx.toAccountId != null && tx.toAccountId in ownedAccountIds
                    val isUserSrc = tx.fromAccountId != null && tx.fromAccountId in ownedAccountIds
                    val isIncome = isDeposit || (isUserDest && !isUserSrc)
                    val sign = if (isIncome) "+" else "-"
                    val amtPaint = TextPaint(boldBody).apply {
                        color = if (isIncome) Color.parseColor("#047857") else Color.parseColor("#B91C1C")
                    }

                    val timeTxt = dateFmt.format(Date(tx.timestamp))
                    val desc = "${tx.type.displayLabel()} • ${(tx.note ?: "Giao dịch YourBank").take(42)}"
                    c.drawText(timeTxt, 38f, y + 4f, mutedPaint)
                    c.drawText(desc, 132f, y + 4f, bodyPaint)
                    c.drawText("$sign${CurrencyFormatter.formatVnd(tx.amount)}", 462f, y + 4f, amtPaint)
                    y += 32f
                }
            }

            c.drawLine(32f, pageHeight - 42f, pageWidth - 32f, pageHeight - 42f, borderPaint)
            c.drawText(
                "Tài liệu được phát hành tự động từ YourBank • An toàn FIDO2 & AES-256",
                32f,
                pageHeight - 24f,
                mutedPaint,
            )
            pdf.finishPage(page)
        }

        val outFile = File(exportDir(context), "YourBank_SaoKe_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()

        val uri = contentUriFor(context, outFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Sao kê PDF YourBank ($nowStr)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Xuất / Chia sẻ Sao kê PDF"))
        uri
    }

    fun exportTransactionsCsv(
        context: Context,
        accountLabel: String,
        accountHolder: String,
        transactions: List<TransactionEntity>,
        ownedAccountIds: Set<Long>,
    ): Result<Uri> = runCatching {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Vietnamese Excel compatibility
        sb.appendLine("# Chu tai khoan,${csvEscape(accountHolder)},Pham vi,${csvEscape(accountLabel)}")
        sb.appendLine("MaGD,ThoiGian,LoaiGiaoDich,ChieuDongTien,SoTienVND,TrangThai,TaiKhoanDich,NoiDung")
        transactions.forEach { tx ->
            val isDeposit = tx.type == TransactionType.DEPOSIT
            val isUserDest = tx.toAccountId != null && tx.toAccountId in ownedAccountIds
            val isUserSrc = tx.fromAccountId != null && tx.fromAccountId in ownedAccountIds
            val isIncome = isDeposit || (isUserDest && !isUserSrc)
            val direction = if (isIncome) "THU (+)" else "CHI (-)"
            val statusStr = when (tx.status) {
                TransactionStatus.SUCCESS -> "Thanh cong"
                TransactionStatus.PENDING -> "Dang xu ly"
                TransactionStatus.FAILED -> "That bai"
            }
            val targetAcc = tx.toAccountNo ?: tx.toAccountId?.toString() ?: ""
            sb.appendLine(
                listOf(
                    tx.id.toString(),
                    csvEscape(dateFmt.format(Date(tx.timestamp))),
                    csvEscape(tx.type.displayLabel()),
                    csvEscape(direction),
                    tx.amount.toString(),
                    csvEscape(statusStr),
                    csvEscape(targetAcc),
                    csvEscape(tx.note ?: ""),
                ).joinToString(","),
            )
        }

        val outFile = File(exportDir(context), "YourBank_SaoKe_${System.currentTimeMillis()}.csv")
        outFile.writeText(sb.toString(), Charsets.UTF_8)

        val uri = contentUriFor(context, outFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Sao kê CSV YourBank")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Xuất / Chia sẻ file CSV"))
        uri
    }

    private fun csvEscape(raw: String): String {
        val clean = raw.replace("\r", " ").replace("\n", " ")
        return "\"${clean.replace("\"", "\"\"")}\""
    }

    private fun TransactionType.displayLabel(): String = when (this) {
        TransactionType.DEPOSIT -> "Nạp tiền"
        TransactionType.WITHDRAWAL -> "Rút tiền mặt"
        TransactionType.INTERNAL_TRANSFER -> "Chuyển nội bộ"
        TransactionType.INTERBANK_TRANSFER -> "Chuyển liên ngân hàng"
        TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
    }
}
