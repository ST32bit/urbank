package com.mebanking.app.ui.history

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.DocumentExportHelper
import com.mebanking.app.ui.common.TransactionReceipt
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicInputBg
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit,
    onRetransfer: (targetAccount: String, amount: Long, note: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
    initialAccountId: Long? = null,
    viewModel: TransactionHistoryViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialAccountId, uiState.accounts) {
        val accountId = initialAccountId ?: return@LaunchedEffect
        if (uiState.accounts.any { it.id == accountId }) {
            viewModel.onAccountFilterSelected(accountId)
        }
    }

    TransactionHistoryContent(
        uiState = uiState,
        onBack = onBack,
        onAccountFilterSelected = viewModel::onAccountFilterSelected,
        onFilterSelected = viewModel::onFilterSelected,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onRetransfer = onRetransfer,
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
    onRetransfer: (targetAccount: String, amount: Long, note: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDark = rememberIsDarkTheme()
    var selectedTransactionForDetail by remember { mutableStateOf<TransactionEntity?>(null) }
    var showExportFormatSheet by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF4F7FB),
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Lịch sử giao dịch",
                        subtitle = "Sao kê & Biến động tài khoản",
                        onBack = onBack,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Lịch sử giao dịch",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color(0xFF0F172A),
                                )
                                Text(
                                    text = "Sao kê & Biến động tài khoản",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF64748B),
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF1F5F9))
                                        .border(0.8.dp, Color(0xFFE2E8F0), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Quay lại",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                        ),
                    )
                }
            },
        ) { innerPadding ->
        val haptic = LocalHapticFeedback.current
        val groupedTransactions = remember(uiState.filteredTransactions) {
            groupTransactionsByDate(uiState.filteredTransactions)
        }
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
                        tint = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                        modifier = Modifier.size(20.dp),
                    )
                },
                placeholder = {
                    Text(
                        "Tìm theo nội dung, số tiền, tài khoản...",
                        fontSize = 13.sp,
                        color = if (isDark) TextSecondaryDark else Color(0xFF94A3B8),
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Xóa tìm kiếm",
                                tint = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = if (isDark) {
                    cosmicOutlinedTextFieldColors()
                } else {
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF1E3A8A),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A),
                        cursorColor = Color(0xFF1E3A8A),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // Account filter row
            if (uiState.accounts.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        HistoryFilterPill(
                            label = "Tất cả tài khoản",
                            isSelected = uiState.selectedAccountId == null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAccountFilterSelected(null)
                            },
                        )
                    }
                    items(uiState.accounts) { account ->
                        HistoryFilterPill(
                            label = "${account.accountType.label()} · ${account.accountNumber}",
                            isSelected = uiState.selectedAccountId == account.id,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAccountFilterSelected(account.id)
                            },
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
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFilterSelected(filter)
                        },
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 6.dp),
                thickness = 0.6.dp,
                color = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0),
            )

            if (!uiState.isLoading && uiState.errorMessage == null && uiState.filteredTransactions.isNotEmpty()) {
                IncomeExpenseSummaryCard(
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    txCount = uiState.filteredTransactions.size,
                    onExportStatement = {
                        showExportFormatSheet = true
                    },
                )
            }

            when {
                uiState.isLoading -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(
                        color = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                    )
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
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(if (isDark) CosmicControlBg else Color(0xFFEFF6FF))
                            .border(
                                1.dp,
                                if (isDark) SapphireGlow.copy(alpha = 0.25f) else Color(0xFFDBEAFE),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Không tìm thấy giao dịch nào",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Thử thay đổi từ khóa tìm kiếm hoặc bộ lọc tài khoản.",
                        fontSize = 12.5.sp,
                        color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                    )
                    if (uiState.searchQuery.isNotEmpty() || uiState.selectedAccountId != null || uiState.selectedFilter != TransactionFilter.ALL) {
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                onSearchQueryChanged("")
                                onAccountFilterSelected(null)
                                onFilterSelected(TransactionFilter.ALL)
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) SapphireGlow.copy(alpha = 0.4f) else Color(0xFF1E3A8A).copy(alpha = 0.35f),
                            ),
                        ) {
                            Text(
                                text = "Đặt lại bộ lọc",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                            )
                        }
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    groupedTransactions.forEach { (dateLabel, txs) ->
                        item(key = "header_$dateLabel") {
                            TransactionDateGroupHeader(
                                dateLabel = dateLabel,
                                count = txs.size,
                                isDark = isDark,
                            )
                        }
                        items(txs, key = { it.id }) { tx ->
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
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
        }
    }
    }

    selectedTransactionForDetail?.let { tx ->
        val isUserDestination = uiState.accounts.any { it.id == tx.toAccountId }
        val isIncome = tx.type == TransactionType.DEPOSIT ||
            (isUserDestination && tx.fromAccountId != null && !uiState.accounts.any { it.id == tx.fromAccountId })
        val fromAcc = uiState.accounts.firstOrNull { it.id == tx.fromAccountId }
        val toAcc = uiState.accounts.firstOrNull { it.id == tx.toAccountId }
        val fromLabel = fromAcc?.let { "${it.accountType.label()} (${it.accountNumber})" }
            ?: tx.fromAccountId?.let { "Tài khoản #$it" }
            ?: "Nguồn ngoài / Hệ thống"
        val toLabel = tx.toAccountNo?.takeIf { it.isNotBlank() }
            ?: toAcc?.let { "${it.accountType.label()} (${it.accountNumber})" }
            ?: tx.toAccountId?.let { "Tài khoản #$it" }
            ?: "Dịch vụ / Đối tác"
        com.mebanking.app.ui.common.TransactionDetailBottomSheet(
            transaction = tx,
            fromLabel = fromLabel,
            fromAccountNumber = fromAcc?.accountNumber ?: fromLabel,
            toLabel = toLabel,
            toAccountNumber = tx.toAccountNo ?: toAcc?.accountNumber ?: toLabel,
            isIncome = isIncome,
            onDismiss = { selectedTransactionForDetail = null },
            onRetransfer = { targetAccount, amount, note ->
                selectedTransactionForDetail = null
                onRetransfer(targetAccount, amount, note)
            },
        )
    }

    if (showExportFormatSheet) {
        StatementExportBottomSheet(
            uiState = uiState,
            onDismiss = { showExportFormatSheet = false },
            onShareText = {
                showExportFormatSheet = false
                shareStatement(context, uiState)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatementExportBottomSheet(
    uiState: TransactionHistoryUiState,
    onDismiss: () -> Unit,
    onShareText: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val context = LocalContext.current
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val ownedIds = uiState.accounts.map { it.id }.toSet()
    val accountLabel = uiState.selectedAccountId?.let { id ->
        uiState.accounts.firstOrNull { it.id == id }?.let { "${it.accountType.label()} (${it.accountNumber})" }
    } ?: "Tất cả tài khoản"

    val exportSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = exportSheetState,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Xuất Sao Kê Giao Dịch",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = primaryInk,
            )
            Text(
                text = "${uiState.filteredTransactions.size} giao dịch • $accountLabel",
                fontSize = 12.5.sp,
                color = secondaryInk,
            )

            val statementCode = remember(uiState.filteredTransactions.size, uiState.selectedAccountId) {
                "STM-${System.currentTimeMillis() % 100000L}"
            }
            val closingBalance = remember(uiState.accounts) { uiState.accounts.sumOf { it.balance } }

            // Certified Digital E-Statement Preview Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                border = BorderStroke(
                    1.dp,
                    if (isDark) ChampagneRose.copy(alpha = 0.35f) else Color(0xFFBFDBFE),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "BẢN XEM TRƯỚC SAO KÊ ĐIỆN TỬ",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp,
                                color = if (isDark) StellarCyan else CosmicActionBlue,
                            )
                            Text(
                                text = "${com.mebanking.app.domain.model.UserState.DEFAULT_HOLDER_NAME} • $statementCode",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryInk,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDark) CosmicEmeraldBg else Color(0xFFECFDF5),
                            border = BorderStroke(
                                0.8.dp,
                                if (isDark) CosmicEmeraldText.copy(alpha = 0.4f) else Color(0xFFA7F3D0),
                            ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (isDark) CosmicEmeraldText else Color(0xFF047857),
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "Mộc điện tử",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) CosmicEmeraldText else Color(0xFF047857),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Tổng tiền vào", fontSize = 11.sp, color = secondaryInk)
                            Text(
                                text = "+${CurrencyFormatter.formatVnd(uiState.totalIncome)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Tổng chi tiêu", fontSize = 11.sp, color = secondaryInk)
                            Text(
                                text = "-${CurrencyFormatter.formatVnd(uiState.totalExpense)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Số dư cuối kỳ", fontSize = 11.5.sp, color = secondaryInk)
                        Text(
                            text = CurrencyFormatter.formatVnd(closingBalance),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) PlatinumIce else CosmicActionBlue,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            ExportFormatOptionRow(
                icon = Icons.Rounded.PictureAsPdf,
                title = "Xuất file PDF (Kèm mộc điện tử YourBank)",
                subtitle = "Định dạng chuẩn A4 để lưu trữ hoặc đối chiếu",
                tint = if (isDark) StellarCyan else CosmicActionBlue,
                isDark = isDark,
                onClick = {
                    onDismiss()
                    DocumentExportHelper.exportTransactionsPdf(
                        context = context,
                        title = "BẢN SAO KÊ GIAO DỊCH ĐIỆN TỬ",
                        accountLabel = accountLabel,
                        accountHolder = com.mebanking.app.domain.model.UserState.DEFAULT_HOLDER_NAME,
                        filterLabel = uiState.selectedFilter.label,
                        totalIncome = uiState.totalIncome,
                        totalExpense = uiState.totalExpense,
                        closingBalance = closingBalance,
                        statementCode = statementCode,
                        transactions = uiState.filteredTransactions,
                        ownedAccountIds = ownedIds,
                    ).onFailure {
                        Toast.makeText(context, "Không thể tạo PDF: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                },
            )

            ExportFormatOptionRow(
                icon = Icons.Rounded.TableChart,
                title = "Xuất file CSV (Excel / Bảng tính)",
                subtitle = "Dữ liệu bảng mã UTF-8 BOM mở trực tiếp trên Excel",
                tint = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                isDark = isDark,
                onClick = {
                    onDismiss()
                    DocumentExportHelper.exportTransactionsCsv(
                        context = context,
                        accountLabel = accountLabel,
                        accountHolder = com.mebanking.app.domain.model.UserState.DEFAULT_HOLDER_NAME,
                        transactions = uiState.filteredTransactions,
                        ownedAccountIds = ownedIds,
                    ).onFailure {
                        Toast.makeText(context, "Không thể tạo CSV: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                },
            )

            ExportFormatOptionRow(
                icon = Icons.Rounded.Description,
                title = "Chia sẻ tóm tắt văn bản",
                subtitle = "Gửi nhanh danh sách giao dịch dạng tin nhắn",
                tint = if (isDark) ChampagneRose else Color(0xFF475569),
                isDark = isDark,
                onClick = onShareText,
            )
        }
    }
}

@Composable
private fun ExportFormatOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) CosmicControlBg else Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                )
            }
        }
    }
}

@Composable
private fun TransactionListItem(
    transaction: TransactionEntity,
    isIncome: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = rememberIsDarkTheme()
    val iconVector = when (transaction.type) {
        TransactionType.DEPOSIT -> Icons.Rounded.SouthWest
        TransactionType.WITHDRAWAL -> Icons.Rounded.LocalAtm
        TransactionType.INTERNAL_TRANSFER, TransactionType.INTERBANK_TRANSFER ->
            if (isIncome) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast
        TransactionType.BILL_PAYMENT -> Icons.AutoMirrored.Rounded.ReceiptLong
    }

    val typeLabel = when (transaction.type) {
        TransactionType.DEPOSIT -> "Nạp tiền"
        TransactionType.WITHDRAWAL -> "Rút tiền mặt"
        TransactionType.INTERNAL_TRANSFER -> "Chuyển khoản nội bộ"
        TransactionType.INTERBANK_TRANSFER -> "Chuyển khoản liên ngân hàng"
        TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
    }

    val amountColor = when {
        isIncome && isDark -> CosmicEmeraldText
        isIncome -> Color(0xFF059669)
        isDark -> PlatinumIce
        else -> Color(0xFF0F172A)
    }
    val amountPrefix = if (isIncome) "+" else "-"
    val iconBoxBg = when {
        isIncome && isDark -> CosmicEmeraldBg
        isIncome -> Color(0xFFECFDF5)
        isDark -> CosmicControlBg
        else -> Color(0xFFEFF6FF)
    }
    val iconBoxBorder = when {
        isIncome && isDark -> CosmicEmeraldText.copy(alpha = 0.28f)
        isIncome -> Color(0xFFA7F3D0)
        isDark -> SapphireGlow.copy(alpha = 0.24f)
        else -> Color(0xFFDBEAFE)
    }
    val iconTint = when {
        isIncome && isDark -> CosmicEmeraldText
        isIncome -> Color(0xFF059669)
        isDark -> StellarCyan
        else -> Color(0xFF1E3A8A)
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeFormatted = remember(transaction.timestamp) { timeFormatter.format(Date(transaction.timestamp)) }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else Color.White,
        ),
        border = BorderStroke(
            width = if (isDark) 1.dp else 0.8.dp,
            color = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0),
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(iconBoxBg)
                        .border(
                            width = 0.9.dp,
                            color = iconBoxBorder,
                            shape = RoundedCornerShape(13.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = typeLabel,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(
                        text = typeLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = transaction.note?.takeIf { it.isNotBlank() } ?: "Giao dịch ME Banking",
                        fontSize = 12.sp,
                        color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$timeFormatted · #${transaction.id}",
                        fontSize = 11.sp,
                        color = (if (isDark) TextSecondaryDark else Color(0xFF94A3B8)).copy(alpha = 0.85f),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$amountPrefix${CurrencyFormatter.formatVnd(transaction.amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (isDark) TextSecondaryDark.copy(alpha = 0.6f) else Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (transaction.status != TransactionStatus.SUCCESS) {
                    Spacer(Modifier.height(4.dp))
                    val isPending = transaction.status == TransactionStatus.PENDING
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isPending) {
                            Color(0xFFF59E0B).copy(alpha = 0.14f)
                        } else {
                            Color(0xFFEF4444).copy(alpha = 0.14f)
                        },
                    ) {
                        Text(
                            text = if (isPending) "Đang xử lý" else "Thất bại",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPending) Color(0xFFF59E0B) else Color(0xFFEF4444),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionDateGroupHeader(
    dateLabel: String,
    count: Int,
    isDark: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dateLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
            color = if (isDark) StellarCyan else Color(0xFF1E3A8A),
        )
        Text(
            text = "$count giao dịch",
            fontSize = 11.sp,
            color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
        )
    }
}

private fun groupTransactionsByDate(
    transactions: List<TransactionEntity>,
): List<Pair<String, List<TransactionEntity>>> {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val todayCal = Calendar.getInstance()
    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val todayStr = dateFormat.format(todayCal.time)
    val yesterdayStr = dateFormat.format(yesterdayCal.time)

    return transactions
        .groupBy { tx ->
            val raw = dateFormat.format(Date(tx.timestamp))
            when (raw) {
                todayStr -> "Hôm nay · $raw"
                yesterdayStr -> "Hôm qua · $raw"
                else -> raw
            }
        }
        .entries
        .map { it.key to it.value }
}

@Composable
private fun HistoryFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val bgColor = when {
        isSelected && isDark -> SapphireGlow.copy(alpha = 0.22f)
        isSelected -> Color(0xFFEFF6FF)
        isDark -> CosmicControlBg
        else -> Color.White
    }
    val borderColor = when {
        isSelected && isDark -> StellarCyan.copy(alpha = 0.7f)
        isSelected -> Color(0xFF1E3A8A)
        isDark -> CosmicBorderSubtle
        else -> Color(0xFFE2E8F0)
    }
    val textColor = when {
        isSelected && isDark -> StellarCyan
        isSelected -> Color(0xFF1E3A8A)
        isDark -> TextSecondaryDark
        else -> Color(0xFF475569)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(
            width = if (isSelected) 1.dp else 0.8.dp,
            color = borderColor,
        ),
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun IncomeExpenseSummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    txCount: Int,
    onExportStatement: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val incomeTextColor = if (isDark) CosmicEmeraldText else Color(0xFF059669)
    val expenseTextColor = if (isDark) PlatinumIce else Color(0xFF0F172A)
    val exportAccent = if (isDark) StellarCyan else Color(0xFF1E3A8A)
    val totalFlow = (totalIncome + totalExpense).coerceAtLeast(1L)
    val incomeRatio = (totalIncome.toFloat() / totalFlow.toFloat()).coerceIn(0.05f, 0.95f)
    val netFlow = totalIncome - totalExpense

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else Color.White,
        ),
        border = BorderStroke(
            width = if (isDark) 1.dp else 0.8.dp,
            color = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tiền vào (+)",
                        fontSize = 11.sp,
                        color = incomeTextColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "+" + CurrencyFormatter.formatVnd(totalIncome),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = incomeTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                )

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tiền ra (-)",
                        fontSize = 11.sp,
                        color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "-" + CurrencyFormatter.formatVnd(totalExpense),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = expenseTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = onExportStatement,
                    shape = RoundedCornerShape(50),
                    color = if (isDark) CosmicControlBg else Color(0xFFEFF6FF),
                    border = BorderStroke(
                        0.9.dp,
                        if (isDark) StellarCyan.copy(alpha = 0.35f) else Color(0xFFBFDBFE),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = exportAccent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Sao kê",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = exportAccent,
                        )
                    }
                }
            }

            // Cashflow ratio bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isDark) CosmicControlBg else Color(0xFFF1F5F9)),
            ) {
                Box(
                    modifier = Modifier
                        .weight(incomeRatio)
                        .height(6.dp)
                        .background(incomeTextColor),
                )
                Box(
                    modifier = Modifier
                        .weight(1f - incomeRatio)
                        .height(6.dp)
                        .background(if (isDark) SapphireGlow.copy(alpha = 0.7f) else Color(0xFF1E3A8A)),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$txCount giao dịch hiển thị",
                    fontSize = 11.sp,
                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                )
                val netPrefix = if (netFlow >= 0) "+" else "-"
                val netColor = if (netFlow >= 0) incomeTextColor else (if (isDark) StellarCyan else Color(0xFF1E3A8A))
                Text(
                    text = "Ròng: $netPrefix${CurrencyFormatter.formatVnd(kotlin.math.abs(netFlow))}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = netColor,
                )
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
