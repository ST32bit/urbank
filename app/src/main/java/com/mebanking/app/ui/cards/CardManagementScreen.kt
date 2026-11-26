package com.mebanking.app.ui.cards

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.BankCard
import com.mebanking.app.domain.model.CardSkin
import com.mebanking.app.domain.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardManagementScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CardViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Quản lý thẻ",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.showIssueDialog(true) }) {
                        Text("+ Thẻ ảo mới", fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.cards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Chưa có thẻ nào",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.showIssueDialog(true) }) {
                        Text("Phát hành thẻ ảo ngay")
                    }
                }
            }
        } else {
            val selectedCard = uiState.selectedCard ?: uiState.cards.first()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Card Selector Tabs / Thumbnails
                if (uiState.cards.size > 1) {
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            itemsIndexed(uiState.cards) { index, card ->
                                val isSelected = index == uiState.selectedCardIndex
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { viewModel.onSelectCard(index) },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CreditCard,
                                            contentDescription = null,
                                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (card.cardType.name.contains("VISA")) "Visa" else if (card.cardType.name.contains("MASTER")) "Mastercard" else "Napas",
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "• ${card.cardNumber.takeLast(4)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Main Visual Credit Card
                item {
                    VisualBankCard(
                        card = selectedCard,
                        isCardNumberVisible = uiState.isCardNumberVisible,
                        isCvvVisible = uiState.isCvvVisible,
                        onToggleCardNumber = viewModel::toggleCardNumberVisibility,
                        onToggleCvv = viewModel::toggleCvvVisibility,
                    )
                }

                // Card Skin Customizer Action Row
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.showSkinPicker(true) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(selectedCard.startGradientHex),
                                                    Color(selectedCard.endGradientHex),
                                                )
                                            )
                                        ),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            imageVector = Icons.Rounded.Palette,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Đổi diện mạo thẻ (Card Skin)",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                    Text(
                                        text = "Giao diện hiện tại: ${selectedCard.currentSkin.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Đổi diện mạo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                // Security & Settings Section
                item {
                    Text(
                        text = "Bảo mật & Cài đặt thẻ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                // Lock Card Switch
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedCard.isLocked) Color(0xFFEF4444).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(
                            0.8.dp,
                            if (selectedCard.isLocked) Color(0xFFEF4444).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val lockTint = if (selectedCard.isLocked) Color(0xFFF87171) else Color(0xFF818CF8)
                        CardSettingRow(
                            icon = if (selectedCard.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            iconTint = lockTint,
                            iconBg = lockTint.copy(alpha = 0.14f),
                            title = if (selectedCard.isLocked) "Thẻ đang tạm khóa" else "Khóa thẻ an toàn",
                            titleColor = if (selectedCard.isLocked) Color(0xFFF87171) else MaterialTheme.colorScheme.onSurface,
                            subtitle = if (selectedCard.isLocked) "Chạm để kích hoạt lại thẻ ngay" else "Tạm ngưng mọi giao dịch thanh toán",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            trailing = {
                                Switch(
                                    checked = selectedCard.isLocked,
                                    onCheckedChange = { viewModel.toggleCardLock(selectedCard.id) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Color(0xFFEF4444),
                                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                )
                            },
                        )
                    }
                }

                // Online & International Payment Toggles
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            val onlineTint = Color(0xFF60A5FA)
                            CardSettingRow(
                                icon = Icons.Rounded.Language,
                                iconTint = onlineTint,
                                iconBg = onlineTint.copy(alpha = 0.14f),
                                title = "Thanh toán trực tuyến",
                                subtitle = "E-commerce: Shopee, Lazada, Grab, Netflix",
                                trailing = {
                                    Switch(
                                        checked = selectedCard.isOnlinePaymentEnabled,
                                        onCheckedChange = { viewModel.toggleOnlinePayment(selectedCard.id) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = Color(0xFF6366F1),
                                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                            uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                    )
                                },
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            )

                            val intlTint = Color(0xFFA78BFA)
                            CardSettingRow(
                                icon = Icons.Rounded.Flight,
                                iconTint = intlTint,
                                iconBg = intlTint.copy(alpha = 0.14f),
                                title = "Thanh toán quốc tế",
                                subtitle = "Chi tiêu POS & online ngoại tệ",
                                trailing = {
                                    Switch(
                                        checked = selectedCard.isInternationalPaymentEnabled,
                                        onCheckedChange = { viewModel.toggleInternationalPayment(selectedCard.id) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = Color(0xFF6366F1),
                                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                            uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }

                // Limit & PIN Management
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            val limitTint = Color(0xFFFBBF24)
                            CardSettingRow(
                                icon = Icons.Rounded.Analytics,
                                iconTint = limitTint,
                                iconBg = limitTint.copy(alpha = 0.14f),
                                title = "Hạn mức chi tiêu ngày",
                                subtitle = CurrencyFormatter.formatVnd(selectedCard.dailyLimit),
                                subtitleColor = Color(0xFF93C5FD),
                                subtitleBold = true,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.showLimitDialog(true) }
                                    .padding(vertical = 2.dp),
                                trailing = {
                                    SettingActionPill(label = "Đổi")
                                },
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            )

                            val pinTint = Color(0xFF818CF8)
                            CardSettingRow(
                                icon = Icons.Rounded.Pin,
                                iconTint = pinTint,
                                iconBg = pinTint.copy(alpha = 0.14f),
                                title = "Đổi mã PIN thẻ ATM",
                                subtitle = "Thiết lập lại PIN rút tiền tại cây ATM",
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.showPinDialog(true) }
                                    .padding(vertical = 2.dp),
                                trailing = {
                                    SettingActionPill(label = "Đổi")
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog: Change Daily Limit
    if (uiState.showLimitDialog && uiState.selectedCard != null) {
        val currentLimit = uiState.selectedCard!!.dailyLimit
        var selectedLimit by remember { mutableStateOf(currentLimit) }
        val limitOptions = listOf(10_000_000L, 20_000_000L, 50_000_000L, 100_000_000L, 200_000_000L)

        AlertDialog(
            onDismissRequest = { viewModel.showLimitDialog(false) },
            title = { Text("Chọn hạn mức chi tiêu ngày", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    limitOptions.forEach { limit ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedLimit = limit }
                                .padding(vertical = 4.dp),
                        ) {
                            RadioButton(
                                selected = selectedLimit == limit,
                                onClick = { selectedLimit = limit },
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = CurrencyFormatter.formatVnd(limit),
                                fontWeight = if (selectedLimit == limit) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.updateDailyLimit(uiState.selectedCard!!.id, selectedLimit) },
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showLimitDialog(false) }) {
                    Text("Hủy")
                }
            },
        )
    }

    // Dialog: Change ATM PIN
    if (uiState.showPinDialog && uiState.selectedCard != null) {
        var pin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { viewModel.showPinDialog(false) },
            title = { Text("Đổi mã PIN thẻ ATM", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Nhập mã PIN 6 chữ số mới cho thẻ ${uiState.selectedCard!!.maskedNumber}:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                        label = { Text("Mã PIN mới (6 số)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
                        label = { Text("Nhập lại mã PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    if (pinError != null) {
                        Text(pinError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pin.length != 6) {
                            pinError = "Mã PIN phải bao gồm đúng 6 chữ số"
                        } else if (pin != confirmPin) {
                            pinError = "Mã PIN nhập lại không khớp"
                        } else {
                            viewModel.showPinDialog(false)
                            viewModel.clearMessages()
                        }
                    },
                ) {
                    Text("Lưu PIN mới")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showPinDialog(false) }) {
                    Text("Hủy")
                }
            },
        )
    }

    // Dialog: Issue Virtual Card
    if (uiState.showIssueDialog) {
        val linkedAccount = uiState.accounts.firstOrNull()

        AlertDialog(
            onDismissRequest = { viewModel.showIssueDialog(false) },
            title = { Text("Phát hành thẻ ảo mới", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Thẻ ảo Mastercard Virtual Debit sẽ được kích hoạt tức thì, liên kết trực tiếp vào tài khoản thanh toán để bạn mua sắm trực tuyến an toàn.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (linkedAccount != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Tài khoản nguồn liên kết:", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "${linkedAccount.accountNumber} • ${CurrencyFormatter.formatVnd(linkedAccount.balance)}",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (linkedAccount != null) {
                            viewModel.issueVirtualCard(linkedAccount.id)
                        }
                    },
                    enabled = !uiState.isIssuingCard && linkedAccount != null,
                ) {
                    if (uiState.isIssuingCard) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                    } else {
                        Text("Phát hành miễn phí")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showIssueDialog(false) }) {
                    Text("Đóng")
                }
            },
        )
    }

    // Dialog: Card Skin Customizer
    if (uiState.showSkinDialog && uiState.selectedCard != null) {
        val currentCard = uiState.selectedCard!!
        var chosenSkin by remember { mutableStateOf(currentCard.currentSkin) }

        AlertDialog(
            onDismissRequest = { viewModel.showSkinPicker(false) },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text("Tùy chọn diện mạo thẻ", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Chọn phong cách phối màu kim loại & gradient yêu thích cho thẻ của bạn:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Mini live preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(105.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(chosenSkin.startGradientHex),
                                        Color(chosenSkin.endGradientHex),
                                    )
                                )
                            )
                            .padding(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("M.E BANK", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                Text(currentCard.cardType.badge, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Text(
                                text = currentCard.maskedNumber,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = chosenSkin.title,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    // Options list
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CardSkin.entries.forEach { skin ->
                            val isSelected = skin == chosenSkin
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { chosenSkin = skin },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(skin.startGradientHex), Color(skin.endGradientHex))
                                                )
                                            ),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(skin.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(skin.subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.applyCardSkin(currentCard.id, chosenSkin) },
                ) {
                    Text("Áp dụng diện mạo")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showSkinPicker(false) }) {
                    Text("Hủy")
                }
            },
        )
    }
}

@Composable
private fun VisualBankCard(
    card: BankCard,
    isCardNumberVisible: Boolean,
    isCvvVisible: Boolean,
    onToggleCardNumber: () -> Unit,
    onToggleCvv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(card.startGradientHex),
                        Color(card.endGradientHex),
                    )
                )
            )
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Header Row: Bank Logo & Contactless Symbol
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "M.E BANK",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 2.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(")))", color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = card.cardType.badge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
                }
            }

            // Chip & Card Number
            Column {
                // Gold Chip Graphic
                Box(
                    modifier = Modifier
                        .size(36.dp, 28.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFFE2B93B))
                        .border(1.dp, Color(0xFFC59B27), RoundedCornerShape(5.dp)),
                )

                Spacer(Modifier.height(14.dp))

                // Card Number with Reveal
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isCardNumberVisible) card.cardNumber else card.maskedNumber,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = onToggleCardNumber,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = if (isCardNumberVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (isCardNumberVisible) "Ẩn số thẻ" else "Hiện số thẻ",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Footer: Cardholder, Expiry, CVV
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "CHỦ THẺ",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = card.cardHolderName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(
                            text = "HẾT HẠN",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = card.expiryDate,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "CVV",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onToggleCvv() },
                        ) {
                            Text(
                                text = if (isCvvVisible) card.cvv else "•••",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Locked Overly
        if (card.isLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "THẺ ĐANG TẠM KHÓA",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CardSettingRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    subtitleBold: Boolean = false,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg)
                .border(0.8.dp, iconTint.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor,
                fontWeight = if (subtitleBold) FontWeight.Bold else FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}

@Composable
private fun SettingActionPill(label: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
