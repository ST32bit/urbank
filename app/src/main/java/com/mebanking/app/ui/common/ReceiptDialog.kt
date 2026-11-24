package com.mebanking.app.ui.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintLight
import com.mebanking.app.ui.theme.MintNeon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TransactionReceipt(
    val transactionId: Long,
    val referenceCode: String = "FT" + (System.currentTimeMillis() % 1000000000L).toString(),
    val amount: Long,
    val transactionType: String = "Chuyển tiền Napas 24/7",
    val fromAccountNumber: String = "",
    val fromAccountName: String = "",
    val toAccountNumber: String = "",
    val toAccountName: String = "",
    val bankName: String = "ME Banking",
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "Chuyển tiền qua ME Banking",
    val isIncome: Boolean = false,
)

@Composable
fun ReceiptDialog(
    receipt: TransactionReceipt,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("HH:mm:ss • dd/MM/yyyy", Locale.getDefault()) }
    val formattedTime = remember(receipt.timestamp) { dateFormatter.format(Date(receipt.timestamp)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = BorderStroke(1.dp, MintNeon.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header Gradient Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                listOf(ForestPrimary, ForestDark),
                            ),
                        )
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "ME BANKING • BIÊN LAI ĐIỆN TỬ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintNeon,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        // Success checkmark badge with glow
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(MintNeon),
                        ) {
                            Text(
                                text = "✓",
                                color = ForestDark,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "GIAO DỊCH THÀNH CÔNG",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintLight,
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = CurrencyFormatter.formatVnd(receipt.amount),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )

                        Text(
                            text = receipt.transactionType,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    }
                }

                // Body Receipt details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                ) {
                    ReceiptRow("Thời gian giao dịch", formattedTime)
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    ReceiptRow("Mã giao dịch", "#${receipt.transactionId}")
                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    // Reference code with copy button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Mã tham chiếu",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.weight(0.4f),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Reference Code", receipt.referenceCode))
                                    Toast.makeText(context, "Đã sao chép mã tham chiếu: ${receipt.referenceCode}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(4.dp),
                        ) {
                            Text(
                                text = receipt.referenceCode,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestPrimary,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("📋", fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    if (receipt.fromAccountNumber.isNotBlank()) {
                        ReceiptRow(
                            "Tài khoản nguồn",
                            receipt.fromAccountNumber + if (receipt.fromAccountName.isNotBlank()) "\n(${receipt.fromAccountName})" else "",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }

                    if (receipt.toAccountNumber.isNotBlank()) {
                        ReceiptRow(
                            "Tài khoản thụ hưởng",
                            receipt.toAccountNumber + if (receipt.toAccountName.isNotBlank()) "\n(${receipt.toAccountName})" else "",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }

                    ReceiptRow("Ngân hàng thụ hưởng", receipt.bankName)
                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    if (receipt.note.isNotBlank()) {
                        ReceiptRow("Nội dung chuyển", receipt.note)
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }

                    Spacer(Modifier.height(14.dp))

                    // Verification watermark / security badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text("🛡️", fontSize = 16.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Giao dịch mã hóa an toàn qua Napas 24/7",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF475569),
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { shareReceipt(context, receipt, formattedTime) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ForestPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text("📤 Chia sẻ", color = ForestPrimary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text("Hoàn tất", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.weight(0.4f),
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            color = Color(0xFF0F172A),
            modifier = Modifier.weight(0.6f),
        )
    }
}

private fun shareReceipt(context: Context, receipt: TransactionReceipt, formattedTime: String) {
    val fromInfo = if (receipt.fromAccountNumber.isNotBlank()) "TK chuyển: ${receipt.fromAccountNumber}\n" else ""
    val toInfo = if (receipt.toAccountNumber.isNotBlank()) "TK nhận: ${receipt.toAccountNumber}\n" else ""
    val shareText = """
═══════════════════════════════════
       ME BANKING • E-RECEIPT
      GIAO DỊCH THÀNH CÔNG
═══════════════════════════════════
Số tiền: ${CurrencyFormatter.formatVnd(receipt.amount)}
Loại GD: ${receipt.transactionType}
Thời gian: $formattedTime
Mã giao dịch: #${receipt.transactionId}
Mã tham chiếu: ${receipt.referenceCode}
$fromInfo${toInfo}Ngân hàng: ${receipt.bankName}
Nội dung: ${receipt.note}
───────────────────────────────────
Biên lai được xác thực bởi ME Banking
Hotline hỗ trợ: 1900 8888
═══════════════════════════════════
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Biên lai giao dịch ME Banking - #${receipt.transactionId}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Chia sẻ biên lai giao dịch"))
}
