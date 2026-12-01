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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.rounded.Home
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintLight
import com.mebanking.app.ui.theme.MintNeon
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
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
    onSaveTemplate: (() -> Unit)? = null,
    onNewTransaction: (() -> Unit)? = null,
    onGoHome: (() -> Unit)? = null,
    saveTemplateLabel: String = "Lưu mẫu",
) {
    val context = LocalContext.current
    val isDark = rememberIsDarkTheme()
    val dateFormatter = remember { SimpleDateFormat("HH:mm:ss • dd/MM/yyyy", Locale.getDefault()) }
    val formattedTime = remember(receipt.timestamp) { dateFormatter.format(Date(receipt.timestamp)) }
    val dividerColor = if (isDark) CosmicBorderSubtle else Color(0xFFF1F5F9)
    var badgeVisible by remember { mutableStateOf(false) }
    LaunchedEffect(receipt.transactionId) { badgeVisible = true }
    val badgeScale by animateFloatAsState(
        targetValue = if (badgeVisible) 1f else 0.45f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "receiptCheckSpring",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSolid else Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 10.dp),
            border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else MintNeon.copy(alpha = 0.4f)),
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
                                if (isDark) {
                                    listOf(SpaceNavyTop, Color(0xFF1E3A8A))
                                } else {
                                    listOf(ForestPrimary, ForestDark)
                                },
                            ),
                        )
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = if (isDark) ChampagneRose.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "YOURBANK • BIÊN LAI ĐIỆN TỬ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) ChampagneRose else MintNeon,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        // Success checkmark badge with spring bounce
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp)
                                .scale(badgeScale)
                                .clip(CircleShape)
                                .background(if (isDark) CosmicEmeraldBg else Color.White.copy(alpha = 0.12f))
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(if (isDark) CosmicEmeraldText else MintNeon),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (isDark) SpaceNavyTop else ForestDark,
                                modifier = Modifier.size(34.dp),
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "GIAO DỊCH THÀNH CÔNG",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) CosmicEmeraldText else MintLight,
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = CurrencyFormatter.formatVnd(receipt.amount),
                            style = TextStyle(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontFeatureSettings = "tnum",
                            ),
                        )

                        Text(
                            text = receipt.transactionType,
                            fontSize = 12.sp,
                            color = if (isDark) TextSecondaryDark else Color.White.copy(alpha = 0.8f),
                        )
                    }
                }

                // Body Receipt details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                ) {
                    ReceiptRow("Thời gian giao dịch", formattedTime, isDark)
                    HorizontalDivider(color = dividerColor)
                    ReceiptRow("Mã giao dịch", "#${receipt.transactionId}", isDark)
                    HorizontalDivider(color = dividerColor)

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
                            color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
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
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) ChampagneRose else ForestPrimary,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Sao chép",
                                tint = if (isDark) ChampagneRose else ForestPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }

                    HorizontalDivider(color = dividerColor)

                    if (receipt.fromAccountNumber.isNotBlank()) {
                        ReceiptRow(
                            "Tài khoản nguồn",
                            receipt.fromAccountNumber + if (receipt.fromAccountName.isNotBlank()) "\n(${receipt.fromAccountName})" else "",
                            isDark,
                        )
                        HorizontalDivider(color = dividerColor)
                    }

                    if (receipt.toAccountNumber.isNotBlank()) {
                        ReceiptRow(
                            "Tài khoản thụ hưởng",
                            receipt.toAccountNumber + if (receipt.toAccountName.isNotBlank()) "\n(${receipt.toAccountName})" else "",
                            isDark,
                        )
                        HorizontalDivider(color = dividerColor)
                    }

                    ReceiptRow("Ngân hàng thụ hưởng", receipt.bankName, isDark)
                    HorizontalDivider(color = dividerColor)

                    if (receipt.note.isNotBlank()) {
                        ReceiptRow("Nội dung chuyển", receipt.note, isDark)
                        HorizontalDivider(color = dividerColor)
                    }

                    Spacer(Modifier.height(14.dp))

                    // Verification watermark / security badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) CosmicControlBg else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = if (isDark) ChampagneRose else ForestPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Giao dịch mã hóa an toàn qua Napas 24/7",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) TextSecondaryDark else Color(0xFF475569),
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Action buttons (Share E-Slip PNG, Save Template, New TX, Done)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    DocumentExportHelper.shareReceiptImage(context, receipt, formattedTime)
                                        .onFailure { shareReceipt(context, receipt, formattedTime) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) SapphireGlow.copy(alpha = 0.6f) else ForestPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = if (isDark) StellarCyan else ForestPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Chia sẻ biên lai",
                                    color = if (isDark) PlatinumIce else ForestPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                )
                            }

                            if (onSaveTemplate != null) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveTemplate()
                                        Toast.makeText(context, "Đã lưu mẫu vào Danh bạ", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDark) ChampagneRose.copy(alpha = 0.55f) else Color(0xFF1E3A8A),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkAdd,
                                        contentDescription = null,
                                        tint = if (isDark) ChampagneRose else Color(0xFF1E3A8A),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = saveTemplateLabel,
                                        color = if (isDark) ChampagneRose else Color(0xFF1E3A8A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (onNewTransaction != null) {
                                OutlinedButton(
                                    onClick = onNewTransaction,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDark) CosmicBorderSubtle else Color(0xFFCBD5E1),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = if (isDark) TextPrimaryDark else CosmicActionBlue,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Giao dịch mới",
                                        color = if (isDark) TextPrimaryDark else CosmicActionBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                    )
                                }
                            }

                            Button(
                                onClick = onGoHome ?: onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) NebulaSapphire else ForestPrimary,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                if (onGoHome != null) {
                                    Icon(
                                        imageVector = Icons.Rounded.Home,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text(
                                    text = if (onGoHome != null) "Về Trang chủ" else "Hoàn tất",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, isDark: Boolean) {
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
            color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
            modifier = Modifier.weight(0.4f),
        )
        Text(
            text = value,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                fontFeatureSettings = "tnum",
            ),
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
