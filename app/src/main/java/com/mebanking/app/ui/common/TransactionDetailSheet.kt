package com.mebanking.app.ui.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicInputBg
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Shared Transaction Detail ModalBottomSheet with full untruncated metadata,
 * Re-transfer ("Chuyển lại giao dịch này"), Copy Ref, and Share E-Slip Image.
 * Used by both Dashboard Recent Transactions and Transaction History screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailBottomSheet(
    transaction: TransactionEntity,
    fromLabel: String,
    fromAccountNumber: String,
    toLabel: String,
    toAccountNumber: String,
    isIncome: Boolean,
    onDismiss: () -> Unit,
    onRetransfer: ((targetAccount: String, amount: Long, note: String) -> Unit)? = null,
) {
    val isDark = rememberIsDarkTheme()
    val context = LocalContext.current
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val typeLabel = when (transaction.type) {
        TransactionType.DEPOSIT -> "Nạp tiền vào tài khoản"
        TransactionType.WITHDRAWAL -> "Thanh toán / Rút tiền"
        TransactionType.INTERNAL_TRANSFER -> "Chuyển tiền nội bộ MEbanking"
        TransactionType.INTERBANK_TRANSFER -> "Chuyển liên ngân hàng Napas 24/7"
        TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
    }
    val refCode = transaction.idempotencyKey?.take(18)?.uppercase()
        ?: "FT${transaction.timestamp % 1000000000L}"
    val locale = LocalLocale.current.platformLocale
    val fullTime = remember(transaction.timestamp, locale) {
        SimpleDateFormat("HH:mm:ss • dd/MM/yyyy", locale).format(Date(transaction.timestamp))
    }
    val receipt = TransactionReceipt(
        transactionId = transaction.id,
        referenceCode = refCode,
        amount = transaction.amount,
        transactionType = typeLabel,
        fromAccountNumber = fromAccountNumber.ifBlank { fromLabel },
        toAccountNumber = toAccountNumber.ifBlank { toLabel },
        bankName = "MEbanking",
        timestamp = transaction.timestamp,
        note = transaction.note ?: typeLabel,
        isIncome = isIncome,
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Chi tiết giao dịch",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryInk,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) CosmicEmeraldBg else Color(0xFFECFDF5),
                ) {
                    Text(
                        text = when (transaction.status) {
                            TransactionStatus.SUCCESS -> "Thành công"
                            TransactionStatus.PENDING -> "Đang xử lý"
                            TransactionStatus.FAILED -> "Thất bại"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) CosmicEmeraldText else Color(0xFF047857),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(text = typeLabel, fontSize = 12.sp, color = secondaryInk)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = (if (isIncome) "+" else "-") + CurrencyFormatter.formatVnd(transaction.amount),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isIncome) {
                            if (isDark) CosmicEmeraldText else Color(0xFF059669)
                        } else {
                            primaryInk
                        },
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(text = fullTime, fontSize = 11.5.sp, color = secondaryInk)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TxDetailRow("Mã giao dịch", "#${transaction.id}", primaryInk, secondaryInk)
                TxDetailRow("Mã tham chiếu", refCode, primaryInk, secondaryInk)
                TxDetailRow("Tài khoản nguồn", fromLabel, primaryInk, secondaryInk)
                TxDetailRow("Tài khoản nhận / Đích", toLabel, primaryInk, secondaryInk)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) CosmicControlBg else Color(0xFFF1F5F9),
                border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Nội dung chi tiết",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = secondaryInk,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = transaction.note?.ifBlank { typeLabel } ?: typeLabel,
                        fontSize = 13.5.sp,
                        color = primaryInk,
                        lineHeight = 19.sp,
                    )
                }
            }

            if (onRetransfer != null) {
                val targetAcc = transaction.toAccountNo?.takeIf { it.isNotBlank() }
                    ?: toAccountNumber.takeIf { it.isNotBlank() }
                    ?: "200123456789"
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onRetransfer(targetAcc, transaction.amount, transaction.note ?: "")
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isDark) PlatinumIce.copy(alpha = 0.45f) else CosmicActionBlue),
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Repeat,
                        contentDescription = null,
                        tint = if (isDark) PlatinumIce else CosmicActionBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Chuyển lại giao dịch này",
                        color = if (isDark) PlatinumIce else CosmicActionBlue,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Mã giao dịch", "#${transaction.id}"))
                        Toast.makeText(context, "Đã sao chép mã giao dịch #${transaction.id}", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFCBD5E1)),
                    modifier = Modifier.weight(1f).height(44.dp),
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp), tint = primaryInk)
                    Spacer(Modifier.width(6.dp))
                    Text("Sao chép mã", color = primaryInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { DocumentExportHelper.shareReceiptImage(context, receipt, fullTime) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.weight(1.2f).height(44.dp),
                ) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Chia sẻ biên lai", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TxDetailRow(
    label: String,
    value: String,
    primaryInk: Color,
    secondaryInk: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(text = label, fontSize = 12.5.sp, color = secondaryInk, modifier = Modifier.weight(0.42f))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = primaryInk,
            textAlign = TextAlign.End,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.weight(0.58f),
        )
    }
}
