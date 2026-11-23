package com.mebanking.app.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    modifier: Modifier = Modifier,
) {
    var selectedTransactionForDetail by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Lịch sử giao dịch") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("‹ Quay lại") }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Account filter row
            if (uiState.accounts.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedAccountId == null,
                            onClick = { onAccountFilterSelected(null) },
                            label = { Text("Tất cả tài khoản") },
                        )
                    }
                    items(uiState.accounts) { account ->
                        FilterChip(
                            selected = uiState.selectedAccountId == account.id,
                            onClick = { onAccountFilterSelected(account.id) },
                            label = { Text("${account.accountType.label()} • ${account.accountNumber}") },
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
                    FilterChip(
                        selected = uiState.selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        label = { Text(filter.label) },
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = 4.dp))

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
    val emoji = when (transaction.type) {
        TransactionType.DEPOSIT -> "📥"
        TransactionType.WITHDRAWAL -> "🏧"
        TransactionType.INTERNAL_TRANSFER, TransactionType.INTERBANK_TRANSFER -> if (isIncome) "↘" else "↗"
        TransactionType.BILL_PAYMENT -> "🧾"
    }

    val typeLabel = when (transaction.type) {
        TransactionType.DEPOSIT -> "Nạp tiền"
        TransactionType.WITHDRAWAL -> "Rút tiền mặt"
        TransactionType.INTERNAL_TRANSFER -> "Chuyển khoản nội bộ"
        TransactionType.INTERBANK_TRANSFER -> "Chuyển khoản liên ngân hàng"
        TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
    }

    val amountColor = if (isIncome) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
    val amountPrefix = if (isIncome) "+" else "-"

    val dateFormatter = remember { SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale.getDefault()) }
    val timeFormatted = remember(transaction.timestamp) { dateFormatter.format(Date(transaction.timestamp)) }

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(42.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(emoji, style = MaterialTheme.typography.titleMedium)
                    }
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
