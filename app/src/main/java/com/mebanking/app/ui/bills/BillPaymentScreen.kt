package com.mebanking.app.ui.bills

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WaterDrop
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.Bill
import com.mebanking.app.domain.model.BillType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintNeon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BillPaymentScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillPaymentViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    BillPaymentContent(
        uiState = uiState,
        onBack = onBack,
        onTabSelected = viewModel::onTabSelected,
        onBillSelected = viewModel::onBillSelected,
        onAccountSelected = viewModel::onAccountSelected,
        onPayBill = viewModel::initiateBillPayment,
        onTelcoSelected = viewModel::onTelcoSelected,
        onDenominationSelected = viewModel::onDenominationSelected,
        onPhoneNumberChanged = viewModel::onPhoneNumberChanged,
        onFillMyPhone = viewModel::onFillMyPhone,
        onTopup = viewModel::initiateTopup,
        onSearchCustomerCodeChanged = viewModel::onSearchCustomerCodeChanged,
        onSearchCategoryChanged = viewModel::onSearchCategoryChanged,
        onLookupBill = viewModel::onLookupBill,
        onVerifyOtp = viewModel::onVerifyOtp,
        onResendOtp = viewModel::onResendOtp,
        onDismissOtp = viewModel::dismissOtpDialog,
        onDismissReceipt = viewModel::dismissReceipt,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillPaymentContent(
    uiState: BillPaymentUiState,
    onBack: () -> Unit,
    onTabSelected: (BillHubTab) -> Unit,
    onBillSelected: (Long) -> Unit,
    onAccountSelected: (Long) -> Unit,
    onPayBill: () -> Unit,
    onTelcoSelected: (Int) -> Unit,
    onDenominationSelected: (Long) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onFillMyPhone: () -> Unit,
    onTopup: () -> Unit,
    onSearchCustomerCodeChanged: (String) -> Unit,
    onSearchCategoryChanged: (BillType) -> Unit,
    onLookupBill: () -> Unit,
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    onDismissOtp: () -> Unit,
    onDismissReceipt: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Tiện ích & Nạp tiền ĐT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Hóa đơn tự động • Nạp ĐT hoàn tiền 5%",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            // Clean, high-contrast Tab Row
            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab.ordinal]),
                        color = MaterialTheme.colorScheme.primary,
                        height = 3.dp,
                    )
                },
            ) {
                BillHubTab.values().forEach { tab ->
                    val isSelected = uiState.selectedTab == tab
                    val (tabIcon, tabLabel) = when (tab) {
                        BillHubTab.UTILITIES -> Icons.Rounded.Bolt to "Hóa đơn"
                        BillHubTab.TOPUP -> Icons.Rounded.PhoneAndroid to "Nạp ĐT"
                        BillHubTab.HISTORY -> Icons.AutoMirrored.Rounded.ReceiptLong to "Lịch sử"
                    }
                    Tab(
                        selected = isSelected,
                        onClick = { onTabSelected(tab) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = tabIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                                Text(
                                    text = tabLabel,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (tab == BillHubTab.UTILITIES && uiState.unpaidBills.isNotEmpty()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFEF4444).copy(alpha = 0.16f),
                                        border = BorderStroke(0.8.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                                    ) {
                                        Text(
                                            text = "${uiState.unpaidBills.size}",
                                            color = Color(0xFFEF4444),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        )
                                    }
                                } else if (tab == BillHubTab.TOPUP) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                                        border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                                    ) {
                                        Text(
                                            text = "-5%",
                                            color = Color(0xFFD97706),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MintNeon)
                }
            } else {
                when (uiState.selectedTab) {
                    BillHubTab.UTILITIES -> UtilitiesTabContent(
                        uiState = uiState,
                        onBillSelected = onBillSelected,
                        onAccountSelected = onAccountSelected,
                        onPayBill = onPayBill,
                        onSearchCustomerCodeChanged = onSearchCustomerCodeChanged,
                        onSearchCategoryChanged = onSearchCategoryChanged,
                        onLookupBill = onLookupBill,
                    )
                    BillHubTab.TOPUP -> TopupTabContent(
                        uiState = uiState,
                        onTelcoSelected = onTelcoSelected,
                        onDenominationSelected = onDenominationSelected,
                        onPhoneNumberChanged = onPhoneNumberChanged,
                        onFillMyPhone = onFillMyPhone,
                        onAccountSelected = onAccountSelected,
                        onTopup = onTopup,
                    )
                    BillHubTab.HISTORY -> HistoryTabContent(
                        paidBills = uiState.paidBills,
                    )
                }
            }
        }
    }

    // Smart OTP Verification Dialog
    if (uiState.showOtpDialog) {
        BillOtpDialog(
            code = uiState.simulatedOtpCode,
            isVerifying = uiState.isVerifyingOtp,
            errorMessage = uiState.otpErrorMessage,
            onVerify = onVerifyOtp,
            onResend = onResendOtp,
            onDismiss = onDismissOtp,
        )
    }

    // Digital Luxury Receipt Modal
    uiState.receipt?.let { receipt ->
        BillReceiptModal(
            receipt = receipt,
            onDismiss = onDismissReceipt,
        )
    }
}

@Composable
private fun UtilitiesTabContent(
    uiState: BillPaymentUiState,
    onBillSelected: (Long) -> Unit,
    onAccountSelected: (Long) -> Unit,
    onPayBill: () -> Unit,
    onSearchCustomerCodeChanged: (String) -> Unit,
    onSearchCategoryChanged: (BillType) -> Unit,
    onLookupBill: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Quick Category Badges
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "DANH MỤC TIỆN ÍCH DỊCH VỤ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CategoryShortcutItem(
                            icon = Icons.Rounded.Bolt,
                            iconTint = Color(0xFFD97706),
                            title = "Điện EVN",
                            isSelected = uiState.searchCategory == BillType.ELECTRICITY,
                            onClick = { onSearchCategoryChanged(BillType.ELECTRICITY) },
                        )
                        CategoryShortcutItem(
                            icon = Icons.Rounded.WaterDrop,
                            iconTint = Color(0xFF0284C7),
                            title = "Nước sạch",
                            isSelected = uiState.searchCategory == BillType.WATER,
                            onClick = { onSearchCategoryChanged(BillType.WATER) },
                        )
                        CategoryShortcutItem(
                            icon = Icons.Rounded.Language,
                            iconTint = Color(0xFF7C3AED),
                            title = "Internet/Cáp",
                            isSelected = uiState.searchCategory == BillType.INTERNET,
                            onClick = { onSearchCategoryChanged(BillType.INTERNET) },
                        )
                        CategoryShortcutItem(
                            icon = Icons.Rounded.School,
                            iconTint = Color(0xFF00B4CC),
                            title = "Học phí VNPAY",
                            isSelected = uiState.searchCategory == BillType.PHONE,
                            onClick = { onSearchCategoryChanged(BillType.PHONE) },
                        )
                    }
                }
            }
        }

        // Quick Bill Lookup Bar
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ForestPrimary.copy(alpha = 0.08f),
                ),
                border = BorderStroke(1.dp, ForestPrimary.copy(alpha = 0.25f)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ForestPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tra cứu hóa đơn mới theo Mã khách hàng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = ForestPrimary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = uiState.searchCustomerCode,
                            onValueChange = onSearchCustomerCodeChanged,
                            placeholder = { Text("Nhập mã (vd: PE0100..., SWA...)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onLookupBill,
                            enabled = !uiState.isSearchingBill && uiState.searchCustomerCode.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                            modifier = Modifier.height(52.dp),
                        ) {
                            if (uiState.isSearchingBill) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = Color.White)
                            } else {
                                Text("Tra cứu", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Hóa đơn cần thanh toán",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${uiState.unpaidBills.size} hóa đơn",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (uiState.unpaidBills.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = Color(0xFF00B4CC),
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tuyệt vời! Không có hóa đơn nợ cước",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                        Text(
                            text = "Toàn bộ tiền điện, nước và internet của bạn đã được thanh toán.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(uiState.unpaidBills, key = { "bill-${it.id}" }) { bill ->
                LuxuryBillCard(
                    bill = bill,
                    isSelected = uiState.selectedBillId == bill.id,
                    onClick = { onBillSelected(bill.id) },
                )
            }
        }

        // Source Account Selector
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tài khoản thanh toán nguồn",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
        }

        items(uiState.accounts, key = { "acc-${it.id}" }) { account ->
            LuxuryAccountSourceCard(
                account = account,
                isSelected = uiState.selectedAccountId == account.id,
                onClick = { onAccountSelected(account.id) },
            )
        }

        // Action Button
        item {
            Spacer(Modifier.height(6.dp))
            val selectedBill = uiState.selectedBill
            val payAmountText = selectedBill?.let { CurrencyFormatter.formatVnd(it.amount) } ?: ""
            Button(
                onClick = onPayBill,
                enabled = uiState.canPay,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestPrimary,
                    disabledContainerColor = ForestPrimary.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (payAmountText.isBlank()) "Thanh toán hóa đơn" else "Thanh toán • $payAmountText",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MintNeon,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopupTabContent(
    uiState: BillPaymentUiState,
    onTelcoSelected: (Int) -> Unit,
    onDenominationSelected: (Long) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onFillMyPhone: () -> Unit,
    onAccountSelected: (Long) -> Unit,
    onTopup: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // VIP Cashback Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0B1228), Color(0xFF1A1B4B), Color(0xFF311B4F))
                        )
                    )
                    .border(1.dp, MintNeon.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = MintNeon,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ĐẶC QUYỀN VIP TOPUP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintNeon,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Nạp điện thoại siêu tốc • Hoàn tiền đến 5%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                        )
                        Text(
                            text = "Chiết khấu tiền mặt trừ trực tiếp vào số tiền thanh toán.",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }

        // Phone Number Input Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SỐ ĐIỆN THOẠI NHẬN TIỀN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MintNeon.copy(alpha = 0.15f),
                            modifier = Modifier.clickable(onClick = onFillMyPhone),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = ForestPrimary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "SĐT của tôi",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestPrimary,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.phoneNumber,
                        onValueChange = onPhoneNumberChanged,
                        placeholder = { Text("09xx xxx xxx") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintNeon,
                        ),
                    )
                    if (uiState.phoneErrorMessage != null) {
                        Text(
                            text = uiState.phoneErrorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        // Select Telco Provider
        item {
            Text(
                text = "Chọn nhà mạng viễn thông",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.telcoProviders.indices.toList()) { index ->
                    val telco = uiState.telcoProviders[index]
                    val isSelected = index == uiState.selectedTelcoIndex
                    val (monogram, brandColor) = telcoBrandVisuals(telco.shortName)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) Color(0xFF1A1B4B) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) brandColor.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        shadowElevation = if (isSelected) 4.dp else 0.dp,
                        modifier = Modifier
                            .width(134.dp)
                            .clickable { onTelcoSelected(index) },
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .align(Alignment.Center)
                                        .clip(CircleShape)
                                        .background(brandColor.copy(alpha = if (isSelected) 0.95f else 0.16f))
                                        .border(1.dp, brandColor.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = monogram,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color.White else brandColor,
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(brandColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = telco.shortName,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(5.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) Color(0xFFF59E0B).copy(alpha = 0.22f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = telco.discountLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFFFDE68A) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Denominations Grid
        item {
            Text(
                text = "Chọn mệnh giá nạp",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val chunked = uiState.denominationPresets.chunked(3)
                chunked.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { denom ->
                            val isSelected = uiState.selectedDenomination == denom
                            val discount = (denom * uiState.selectedTelco.discountPercent).toLong()
                            val payAmount = denom - discount
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) ForestPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isSelected) ForestPrimary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onDenominationSelected(denom) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = CurrencyFormatter.formatVnd(denom),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isSelected) ForestPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Trả: ${CurrencyFormatter.formatVnd(payAmount)}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Source Account Selector
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tài khoản thanh toán nguồn",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
        }

        items(uiState.accounts, key = { "topup-acc-${it.id}" }) { account ->
            LuxuryAccountSourceCard(
                account = account,
                isSelected = uiState.selectedAccountId == account.id,
                onClick = { onAccountSelected(account.id) },
            )
        }

        // Price Summary & Action
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Mệnh giá gốc:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(CurrencyFormatter.formatVnd(uiState.selectedDenomination), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Chiết khấu hoàn tiền VIP:", fontSize = 13.sp, color = Color(0xFF00B4CC))
                        Text(
                            "-${CurrencyFormatter.formatVnd(uiState.topupDiscountAmount)} (${uiState.selectedTelco.discountLabel})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00B4CC),
                        )
                    }
                    HorizontalDivider(Modifier.padding(vertical = 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("TỔNG TIỀN THANH TOÁN:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = CurrencyFormatter.formatVnd(uiState.topupFinalAmount),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = ForestPrimary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onTopup,
                enabled = uiState.canTopup,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestPrimary,
                    disabledContainerColor = ForestPrimary.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = Color.White)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Nạp ngay • ${CurrencyFormatter.formatVnd(uiState.topupFinalAmount)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MintNeon,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryTabContent(paidBills: List<Bill>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = "Lịch sử hóa đơn đã thanh toán",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (paidBills.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = ForestPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Chưa có giao dịch hóa đơn nào",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                        Text(
                            text = "Các hóa đơn đã thanh toán thành công sẽ hiển thị ở đây.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(paidBills, key = { "paid-${it.id}" }) { bill ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val (billIcon, billTint, billBg) = billTypeVisuals(bill.billType)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(billBg),
                        ) {
                            Icon(
                                imageVector = billIcon,
                                contentDescription = null,
                                tint = billTint,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.provider,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                            Text(
                                text = "Đã thanh toán: ${bill.paidAt?.let(::formatDate) ?: "Thành công"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatVnd(bill.amount),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color(0xFF00B4CC),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryShortcutItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (isSelected) ForestPrimary else Color(0xFFF1F5F9))
                .border(
                    1.5.dp,
                    if (isSelected) MintNeon else Color.Transparent,
                    CircleShape,
                ),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) MintNeon else iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) ForestPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun LuxuryBillCard(
    bill: Bill,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) ForestPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) ForestPrimary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (billIcon, billTint, billBg) = billTypeVisuals(bill.billType)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(billBg),
                    ) {
                        Icon(
                            imageVector = billIcon,
                            contentDescription = null,
                            tint = billTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = bill.provider,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                        Text(
                            text = "Hạn đóng: ${formatDate(bill.dueDate)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFFEF3C7),
                ) {
                    Text(
                        text = "CHƯA ĐÓNG",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Số tiền cước:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(bill.amount),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = if (isSelected) ForestPrimary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun LuxuryAccountSourceCard(
    account: Account,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) ForestPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) ForestPrimary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) ForestPrimary else Color(0xFFE2E8F0)),
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else ForestDark,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.accountType.label(),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Text(
                    text = account.accountNumber,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Khả dụng",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(3.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (account.balance > 0L) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        0.8.dp,
                        if (account.balance > 0L) Color(0xFF34D399).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    ),
                ) {
                    Text(
                        text = CurrencyFormatter.formatVnd(account.balance),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = if (account.balance > 0L) Color(0xFF4ADE80) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BillOtpDialog(
    code: String,
    isVerifying: Boolean,
    errorMessage: String?,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onDismiss: () -> Unit,
) {
    var otpInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(ForestDark),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MintNeon,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Xác thực Smart OTP 2FA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
                Text(
                    text = "Mã xác thực giao dịch an toàn",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ForestDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { otpInput = code },
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "MÃ XÁC THỰC SIMULATOR (CHẠM ĐỂ ĐIỀN)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintNeon,
                        )
                        Text(
                            text = code,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = Color.White,
                            letterSpacing = 4.sp,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = otpInput,
                    onValueChange = { if (it.length <= 6) otpInput = it },
                    label = { Text("Nhập mã OTP 6 số") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestPrimary,
                    ),
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onVerify(otpInput.ifBlank { code }) },
                enabled = !isVerifying,
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White)
                } else {
                    Text("Xác nhận", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
    )
}

@Composable
private fun BillReceiptModal(
    receipt: BillReceiptData,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Hoàn tất", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1FAE5)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF065F46),
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = receipt.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = ForestDark,
                )
                Text(
                    text = "Mã tham chiếu: ${receipt.referenceCode}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SỐ TIỀN THANH TOÁN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = CurrencyFormatter.formatVnd(receipt.finalAmount),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = ForestPrimary,
                    )
                    if (receipt.discountAmount > 0L) {
                        Text(
                            text = "Đã hoàn tiền VIP: -${CurrencyFormatter.formatVnd(receipt.discountAmount)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00B4CC),
                        )
                    }

                    HorizontalDivider(Modifier.padding(vertical = 10.dp))

                    ReceiptDetailRow("Dịch vụ:", receipt.subtitle)
                    ReceiptDetailRow("Tài khoản trích nợ:", receipt.fromAccountNumber)
                    ReceiptDetailRow("Số dư khả dụng mới:", CurrencyFormatter.formatVnd(receipt.newBalance))
                    ReceiptDetailRow("Thời gian:", formatDate(receipt.timestamp))
                    ReceiptDetailRow("Bảo chứng giao dịch:", "MEbanking Verified")
                }
            }
        },
    )
}

private fun billTypeVisuals(type: BillType): Triple<ImageVector, Color, Color> = when (type) {
    BillType.ELECTRICITY -> Triple(Icons.Rounded.Bolt, Color(0xFFD97706), Color(0xFFFEF3C7))
    BillType.WATER -> Triple(Icons.Rounded.WaterDrop, Color(0xFF0284C7), Color(0xFFE0F2FE))
    BillType.INTERNET -> Triple(Icons.Rounded.Language, Color(0xFF7C3AED), Color(0xFFEDE9FE))
    BillType.PHONE -> Triple(Icons.Rounded.PhoneAndroid, Color(0xFF00B4CC), Color(0xFFE0F7FA))
}

@Composable
private fun ReceiptDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("vi-VN")).format(Date(timestamp))

private fun telcoBrandVisuals(shortName: String): Pair<String, Color> = when {
    shortName.contains("VIETTEL", ignoreCase = true) -> "VT" to Color(0xFFEE0033)
    shortName.contains("MOBI", ignoreCase = true) -> "MF" to Color(0xFF0068B7)
    shortName.contains("VINA", ignoreCase = true) -> "VN" to Color(0xFF0095D9)
    shortName.contains("VIETNAMOBILE", ignoreCase = true) -> "VM" to Color(0xFFFF6B00)
    else -> shortName.take(2).uppercase() to ForestPrimary
}
