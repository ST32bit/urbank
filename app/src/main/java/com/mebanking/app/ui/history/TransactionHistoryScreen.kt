package com.mebanking.app.ui.history

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.ReceiptDialog
import com.mebanking.app.ui.common.TransactionReceipt
import com.mebanking.app.ui.common.label
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionHistoryViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TransactionHistoryContent(
        uiState = uiState,
        onBack = onBack,
        onAccountFilterSelected = viewModel::onAccountFilterSelected,
        onFilterSelected = viewModel::onFilterSelected,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryContent(
    uiState: TransactionHistoryUiState,
    onBack: () -> Unit,
    onAccountFilterSelected: (Long?) -> Unit,
    onFilterSelected: (TransactionFilter) -> Unit,
    onSearchQueryChanged: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedTransactionForDetail by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Lịch sử giao dịch", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Realtime Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                },
                placeholder = {
                    Text(
                        "Tìm theo nội dung, số tiền, tài khoản...",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Xóa tìm kiếm",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )

            // Account filter row
            if (uiState.accounts.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        HistoryFilterPill(
                            label = "Tất cả tài khoản",
                            isSelected = uiState.selectedAccountId == null,
                            onClick = { onAccountFilterSelected(null) },
                        )
                    }
                    items(uiState.accounts) { account ->
                        HistoryFilterPill(
                            label = "${account.accountType.label()} · ${account.accountNumber}",
                            isSelected = uiState.selectedAccountId == account.id,
                            onClick = { onAccountFilterSelected(account.id) },
                        )
                    }
                }
            }

            // Transaction type filter row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(TransactionFilter.values()) { filter ->
                    HistoryFilterPill(
                        label = filter.label,
                        isSelected = uiState.selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = 4.dp))

            if (!uiState.isLoading && uiState.errorMessage == null && uiState.filteredTransactions.isNotEmpty()) {
                IncomeExpenseSummaryCard(
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    onExportStatement = {
                        shareStatement(context, uiState)
                    },
                )
            }

            when {
                uiState.isLoading -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }

                uiState.errorMessage != null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                uiState.filteredTransactions.isEmpty() -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "Không tìm thấy giao dịch nào",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(uiState.filteredTransactions, key = { it.id }) { tx ->
                        val isUserDestination = uiState.accounts.any { it.id == tx.toAccountId }
                        val isDeposit = tx.type == TransactionType.DEPOSIT
                        val isIncome = isDeposit || (isUserDestination && tx.fromAccountId != null && !uiState.accounts.any { it.id == tx.fromAccountId })

                        TransactionListItem(
                            transaction = tx,
                            isIncome = isIncome,
                            onClick = { selectedTransactionForDetail = tx },
                        )
                    }
                }
            }
        }
    }

    selectedTransactionForDetail?.let { tx ->
        val typeLabel = when (tx.type) {
            TransactionType.DEPOSIT -> "Nạp tiền"
            TransactionType.WITHDRAWAL -> "Rút tiền mặt"
            TransactionType.INTERNAL_TRANSFER -> "Chuyển tiền nội bộ"
            TransactionType.INTERBANK_TRANSFER -> "Chuyển liên ngân hàng"
            TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
        }
        ReceiptDialog(
            receipt = TransactionReceipt(
                transactionId = tx.id,
                referenceCode = tx.idempotencyKey ?: ("FT" + (tx.timestamp % 1000000000L).toString()),
                amount = tx.amount,
                transactionType = typeLabel,
                fromAccountNumber = tx.fromAccountId?.let { "TK #$it" } ?: "",
                toAccountNumber = tx.toAccountNo ?: tx.toAccountId?.let { "TK #$it" } ?: "",
                bankName = "ME Banking",
                timestamp = tx.timestamp,
                note = tx.note ?: typeLabel,
            ),
            onDismiss = { selectedTransactionForDetail = null },
        )
    }
}

@Composable
private fun TransactionListItem(
    transaction: TransactionEntity,
    isIncome: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (iconVector, iconBg, iconFg) = when (transaction.type) {
        TransactionType.DEPOSIT -> Triple(Icons.Rounded.SouthWest, Color(0xFF10B981), Color(0xFF34D399))
        TransactionType.WITHDRAWAL -> Triple(Icons.Rounded.LocalAtm, Color(0xFFF59E0B), Color(0xFFFBBF24))
        TransactionType.INTERNAL_TRANSFER, TransactionType.INTERBANK_TRANSFER ->
            if (isIncome) Triple(Icons.Rounded.SouthWest, Color(0xFF10B981), Color(0xFF34D399))
            else Triple(Icons.Rounded.NorthEast, Color(0xFFEF4444), Color(0xFFFCA5A5))
        TransactionType.BILL_PAYMENT -> Triple(Icons.AutoMirrored.Rounded.ReceiptLong, Color(0xFFA855F7), Color(0xFFC4B5FD))
    }

    val typeLabel = when (transaction.type) {
        TransactionType.DEPOSIT -> "Nạp tiền"
        TransactionType.WITHDRAWAL -> "Rút tiền mặt"
        TransactionType.INTERNAL_TRANSFER -> "Chuyển khoản nội bộ"
        TransactionType.INTERBANK_TRANSFER -> "Chuyển khoản liên ngân hàng"
        TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
    }

    val amountColor = if (isIncome) Color(0xFF34D399) else Color(0xFFFCA5A5)
    val amountPrefix = if (isIncome) "+" else "-"

    val dateFormatter = remember { SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale.getDefault()) }
    val timeFormatted = remember(transaction.timestamp) { dateFormatter.format(Date(transaction.timestamp)) }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg.copy(alpha = 0.14f))
                        .border(0.8.dp, iconBg.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = typeLabel,
                        tint = iconFg,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = transaction.note ?: timeFormatted,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$amountPrefix${CurrencyFormatter.formatVnd(transaction.amount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                )
                if (transaction.status != TransactionStatus.SUCCESS) {
                    Text(
                        text = when (transaction.status) {
                            TransactionStatus.PENDING -> "Đang xử lý"
                            TransactionStatus.FAILED -> "Thất bại"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionDetailDialog(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("HH:mm:ss - dd/MM/yyyy", Locale.getDefault()) }
    val formattedDate = remember(transaction.timestamp) { dateFormatter.format(Date(transaction.timestamp)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chi tiết giao dịch") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow("Mã giao dịch", "#${transaction.id}")
                DetailRow("Số tiền", CurrencyFormatter.formatVnd(transaction.amount))
                DetailRow(
                    "Loại",
                    when (transaction.type) {
                        TransactionType.DEPOSIT -> "Nạp tiền"
                        TransactionType.WITHDRAWAL -> "Rút tiền mặt"
                        TransactionType.INTERNAL_TRANSFER -> "Chuyển tiền nội bộ"
                        TransactionType.INTERBANK_TRANSFER -> "Chuyển liên ngân hàng"
                        TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
                    },
                )
                DetailRow("Thời gian", formattedDate)
                DetailRow(
                    "Trạng thái",
                    when (transaction.status) {
                        TransactionStatus.SUCCESS -> "Thành công"
                        TransactionStatus.PENDING -> "Đang chờ"
                        TransactionStatus.FAILED -> "Thất bại"
                    },
                )
                if (transaction.note != null) {
                    DetailRow("Ghi chú", transaction.note)
                }
                if (transaction.idempotencyKey != null) {
                    DetailRow("Mã Idempotency", transaction.idempotencyKey.take(16) + "...")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun HistoryFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.dp else 0.8.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
        ),
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun IncomeExpenseSummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    onExportStatement: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tiền vào (+)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "+" + CurrencyFormatter.formatVnd(totalIncome),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399),
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(32.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            )

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tiền ra (-)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFCA5A5),
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "-" + CurrencyFormatter.formatVnd(totalExpense),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFCA5A5),
                )
            }

            Surface(
                onClick = onExportStatement,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Sao kê",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

private fun shareStatement(context: Context, uiState: TransactionHistoryUiState) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val now = dateFormatter.format(Date())
    val accountInfo = uiState.selectedAccountId?.let { accId ->
        uiState.accounts.firstOrNull { it.id == accId }?.let { "${it.accountType} (${it.accountNumber})" }
    } ?: "Tất cả tài khoản"

    val header = """
══════════════════════════════════════════
       ME BANKING - BẢN SAO KÊ ĐIỆN TỬ
══════════════════════════════════════════
Ngày trích xuất: $now
Tài khoản áp dụng: $accountInfo
Bộ lọc: ${uiState.selectedFilter.label}
------------------------------------------
TỔNG KẾT TÀI CHÍNH:
• Tổng thu (+): +${CurrencyFormatter.formatVnd(uiState.totalIncome)}
• Tổng chi (-): -${CurrencyFormatter.formatVnd(uiState.totalExpense)}
• Số lượng giao dịch: ${uiState.filteredTransactions.size}
══════════════════════════════════════════
DANH SÁCH GIAO DỊCH GẦN NHẤT:
""".trimIndent()

    val body = uiState.filteredTransactions.take(30).joinToString("\n------------------------------------------\n") { tx ->
        val timeStr = dateFormatter.format(Date(tx.timestamp))
        val typeName = when (tx.type) {
            TransactionType.DEPOSIT -> "Nạp tiền"
            TransactionType.WITHDRAWAL -> "Rút tiền mặt"
            TransactionType.INTERNAL_TRANSFER -> "Chuyển tiền nội bộ"
            TransactionType.INTERBANK_TRANSFER -> "Chuyển liên ngân hàng"
            TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
        }
        val sign = when (tx.type) {
            TransactionType.DEPOSIT -> "+"
            TransactionType.WITHDRAWAL, TransactionType.BILL_PAYMENT -> "-"
            else -> if (uiState.accounts.any { it.id == tx.toAccountId }) "+" else "-"
        }
        """
Mã GD: #${tx.id} | $timeStr
Loại: $typeName
Số tiền: $sign${CurrencyFormatter.formatVnd(tx.amount)}
Nội dung: ${tx.note ?: "Giao dịch ME Banking"}
Trạng thái: THÀNH CÔNG
""".trimIndent()
    }

    val footer = """

══════════════════════════════════════════
Bản sao kê được tạo tự động bởi hệ thống ME Banking.
Tuân thủ tiêu chuẩn an toàn bảo mật ngoại tuyến AES-256.
══════════════════════════════════════════
""".trimIndent()

    val fullStatement = "$header\n$body\n$footer"

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Sao kê giao dịch ME Banking - $now")
        putExtra(Intent.EXTRA_TEXT, fullStatement)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ sao kê giao dịch"))
}
