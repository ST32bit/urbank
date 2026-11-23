package com.mebanking.app.ui.common

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mebanking.app.domain.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TransactionReceipt(
    val transactionId: Long,
    val referenceCode: String = "FT" + (System.currentTimeMillis() % 1000000000L).toString(),
    val amount: Long,
    val transactionType: String = "Chuyển tiền nội bộ",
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
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header bank tag
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "ME BANKING • E-RECEIPT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Success checkmark badge
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFD1FAE5),
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✓",
                            color = Color(0xFF059669),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "GIAO DỊCH THÀNH CÔNG",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF059669),
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = CurrencyFormatter.formatVnd(receipt.amount),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = receipt.transactionType,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(16.dp))

                // Receipt details list
                ReceiptRow("Thời gian", formattedTime)
                ReceiptRow("Mã giao dịch", "#${receipt.transactionId}")
                ReceiptRow("Mã tham chiếu", receipt.referenceCode)

                if (receipt.fromAccountNumber.isNotBlank()) {
                    ReceiptRow(
                        "Tài khoản nguồn",
                        receipt.fromAccountNumber + if (receipt.fromAccountName.isNotBlank()) " (${receipt.fromAccountName})" else "",
                    )
                }
                if (receipt.toAccountNumber.isNotBlank()) {
                    ReceiptRow(
                        "Tài khoản nhận",
                        receipt.toAccountNumber + if (receipt.toAccountName.isNotBlank()) " (${receipt.toAccountName})" else "",
                    )
                }
                ReceiptRow("Ngân hàng", receipt.bankName)
                if (receipt.note.isNotBlank()) {
                    ReceiptRow("Nội dung", receipt.note)
                }

                Spacer(Modifier.height(24.dp))

                // Buttons: Share & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            shareReceipt(context, receipt, formattedTime)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("📤 Chia sẻ")
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Xong")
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
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f),
        )
    }
}

private fun shareReceipt(context: Context, receipt: TransactionReceipt, formattedTime: String) {
    val fromInfo = if (receipt.fromAccountNumber.isNotBlank()) "TK chuyển: ${receipt.fromAccountNumber}\n" else ""
    val toInfo = if (receipt.toAccountNumber.isNotBlank()) "TK nhận: ${receipt.toAccountNumber}\n" else ""
    val shareText = """
══════════════════════════════
       ME BANKING E-RECEIPT
   GIAO DỊCH THÀNH CÔNG
══════════════════════════════
Số tiền: ${CurrencyFormatter.formatVnd(receipt.amount)}
Loại giao dịch: ${receipt.transactionType}
Thời gian: $formattedTime
Mã giao dịch: #${receipt.transactionId}
Mã tham chiếu: ${receipt.referenceCode}
$fromInfo${toInfo}Ngân hàng: ${receipt.bankName}
Nội dung: ${receipt.note}
══════════════════════════════
Cảm ơn quý khách đã sử dụng dịch vụ ME Banking!
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Biên lai giao dịch ME Banking - #${receipt.transactionId}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Chia sẻ biên lai giao dịch"))
}
