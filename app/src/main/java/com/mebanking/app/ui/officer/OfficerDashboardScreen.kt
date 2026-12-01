package com.mebanking.app.ui.officer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mebanking.app.ui.profile.AvatarManager
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label

@Composable
fun OfficerDashboardScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OfficerViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OfficerDashboardContent(
        uiState = uiState,
        onLogout = onLogout,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onCustomerSelected = viewModel::onCustomerSelected,
        onNewUsernameChanged = viewModel::onNewUsernameChanged,
        onNewPasswordChanged = viewModel::onNewPasswordChanged,
        onNewFullNameChanged = viewModel::onNewFullNameChanged,
        onNewEmailChanged = viewModel::onNewEmailChanged,
        onNewPhoneChanged = viewModel::onNewPhoneChanged,
        onNewKycChanged = viewModel::onNewKycChanged,
        onCreateCustomer = viewModel::createCustomer,
        onOpenEditCustomerDialog = viewModel::openEditCustomerDialog,
        onCloseEditCustomerDialog = viewModel::closeEditCustomerDialog,
        onEditFullNameChanged = viewModel::onEditFullNameChanged,
        onEditEmailChanged = viewModel::onEditEmailChanged,
        onEditPhoneChanged = viewModel::onEditPhoneChanged,
        onEditKycChanged = viewModel::onEditKycChanged,
        onSaveCustomerProfile = viewModel::saveCustomerProfile,
        onOpenModifyInterestDialog = viewModel::openModifyInterestDialog,
        onCloseModifyInterestDialog = viewModel::closeModifyInterestDialog,
        onInterestRateInputChanged = viewModel::onInterestRateInputChanged,
        onSaveInterestRate = viewModel::saveInterestRate,
        onGlobalRateChanged = viewModel::onGlobalSavingRateChanged,
        onApplyGlobalRate = viewModel::applyGlobalSavingRate,
        onEkycVerified = viewModel::markCustomerEkycVerified,
        onApprovePendingAccount = viewModel::approvePendingAccount,
        onRejectPendingAccount = viewModel::rejectPendingAccount,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficerDashboardContent(
    uiState: OfficerUiState,
    onLogout: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onCustomerSelected: (UserEntity) -> Unit,
    onNewUsernameChanged: (String) -> Unit,
    onNewPasswordChanged: (String) -> Unit,
    onNewFullNameChanged: (String) -> Unit,
    onNewEmailChanged: (String) -> Unit,
    onNewPhoneChanged: (String) -> Unit,
    onNewKycChanged: (Boolean) -> Unit,
    onCreateCustomer: () -> Unit,
    onOpenEditCustomerDialog: () -> Unit,
    onCloseEditCustomerDialog: () -> Unit,
    onEditFullNameChanged: (String) -> Unit,
    onEditEmailChanged: (String) -> Unit,
    onEditPhoneChanged: (String) -> Unit,
    onEditKycChanged: (Boolean) -> Unit,
    onSaveCustomerProfile: () -> Unit,
    onOpenModifyInterestDialog: (Account) -> Unit,
    onCloseModifyInterestDialog: () -> Unit,
    onInterestRateInputChanged: (String) -> Unit,
    onSaveInterestRate: () -> Unit,
    modifier: Modifier = Modifier,
    onGlobalRateChanged: (String) -> Unit = {},
    onApplyGlobalRate: () -> Unit = {},
    onEkycVerified: (UserEntity) -> Unit = {},
    onApprovePendingAccount: (Account) -> Unit = {},
    onRejectPendingAccount: (Account) -> Unit = {},
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val isDark = rememberIsDarkTheme()

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF1F5F9),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDark) CosmicCardSolid else Color.White,
                    ),
                    title = {
                        Column {
                            Text(
                                text = "Cổng Giao dịch viên (Officer)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                            )
                            Text(
                                text = "Quản lý hồ sơ khách hàng & lãi suất",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        TextButton(onClick = onLogout) {
                            Text("Đăng xuất", fontWeight = FontWeight.SemiBold)
                        }
                    },
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = if (isDark) CosmicCardSolid else Color.White,
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Group, null, modifier = Modifier.size(16.dp))
                                Text("Khách hàng (${uiState.customers.size})", fontWeight = FontWeight.SemiBold)
                            }
                        },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.PersonAdd, null, modifier = Modifier.size(16.dp))
                                Text("Mở tài khoản", fontWeight = FontWeight.SemiBold)
                            }
                        },
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(16.dp))
                                Text("Duyệt (${uiState.pendingAccounts.size})", fontWeight = FontWeight.SemiBold)
                            }
                        },
                    )
                }

            if (uiState.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Text(
                        text = uiState.errorMessage,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (uiState.successMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Text(
                        text = uiState.successMessage,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            when (selectedTab) {
                0 -> CustomerListTab(
                    uiState = uiState,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onCustomerSelected = onCustomerSelected,
                    onOpenEditDialog = onOpenEditCustomerDialog,
                    onOpenInterestDialog = onOpenModifyInterestDialog,
                    onGlobalRateChanged = onGlobalRateChanged,
                    onApplyGlobalRate = onApplyGlobalRate,
                    onEkycVerified = onEkycVerified,
                )
                1 -> CreateCustomerTab(
                    uiState = uiState,
                    onUsernameChanged = onNewUsernameChanged,
                    onPasswordChanged = onNewPasswordChanged,
                    onFullNameChanged = onNewFullNameChanged,
                    onEmailChanged = onNewEmailChanged,
                    onPhoneChanged = onNewPhoneChanged,
                    onKycChanged = onNewKycChanged,
                    onSubmit = onCreateCustomer,
                )
                2 -> PendingApprovalsTab(
                    uiState = uiState,
                    onApprove = onApprovePendingAccount,
                    onReject = onRejectPendingAccount,
                )
            }
        }
    }
    }

    if (uiState.showEditCustomerDialog) {
        EditCustomerDialog(
            uiState = uiState,
            onFullNameChanged = onEditFullNameChanged,
            onEmailChanged = onEditEmailChanged,
            onPhoneChanged = onEditPhoneChanged,
            onKycChanged = onEditKycChanged,
            onConfirm = onSaveCustomerProfile,
            onDismiss = onCloseEditCustomerDialog,
        )
    }

    if (uiState.showInterestDialog) {
        ModifyInterestDialog(
            account = uiState.selectedSavingAccount,
            rateInput = uiState.interestRateInput,
            isSubmitting = uiState.isSubmitting,
            onRateChanged = onInterestRateInputChanged,
            onConfirm = onSaveInterestRate,
            onDismiss = onCloseModifyInterestDialog,
        )
    }
}

@Composable
private fun CustomerListTab(
    uiState: OfficerUiState,
    onSearchQueryChanged: (String) -> Unit,
    onCustomerSelected: (UserEntity) -> Unit,
    onOpenEditDialog: () -> Unit,
    onOpenInterestDialog: (Account) -> Unit,
    onGlobalRateChanged: (String) -> Unit = {},
    onApplyGlobalRate: () -> Unit = {},
    onEkycVerified: (UserEntity) -> Unit = {},
) {
    val context = LocalContext.current
    val ekycPhotos by AvatarManager.ekycPhotos.collectAsStateWithLifecycle()
    var ekycTargetCustomer by remember { mutableStateOf<UserEntity?>(null) }
    var livenessTargetCustomer by remember { mutableStateOf<UserEntity?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        val target = ekycTargetCustomer
        if (bitmap != null && target != null) {
            AvatarManager.saveEkycPhotoBitmap(context, target.id, bitmap)
            onEkycVerified(target)
        }
        ekycTargetCustomer = null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val target = ekycTargetCustomer
        if (uri != null && target != null) {
            AvatarManager.saveEkycPhotoUri(context, target.id, uri)
            onEkycVerified(target)
        }
        ekycTargetCustomer = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        // Officer Overview Hero Card
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(SpaceNavyTop, CosmicActionBlue)))
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Tổng khách hàng", color = IceMist, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("${uiState.customers.size}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Đã xác thực eKYC", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        val verifiedCount = uiState.customers.count { it.kycVerified }
                        Text("$verifiedCount / ${uiState.customers.size} hồ sơ", color = CosmicEmeraldText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Profitable Rates Policy Card (syncs across all customer Saving accounts)
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = uiState.globalSavingRateInput,
                    onValueChange = onGlobalRateChanged,
                    label = { Text("Lãi suất Tiết kiệm (%/năm)", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onApplyGlobalRate,
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Đồng bộ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Tìm kiếm khách hàng (Tên, SĐT, Email)") },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(uiState.filteredCustomers, key = { it.id }) { customer ->
                    val isSelected = uiState.selectedCustomer?.id == customer.id
                    Card(
                        onClick = { onCustomerSelected(customer) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = customer.fullName.firstOrNull()?.uppercase() ?: "K",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = customer.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "@${customer.username} • ${customer.phone}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (customer.kycVerified) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (customer.kycVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = if (customer.kycVerified) Color(0xFF047857) else Color(0xFFDC2626),
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = if (customer.kycVerified) "eKYC Đạt" else "Chưa eKYC",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (customer.kycVerified) Color(0xFF047857) else Color(0xFFDC2626),
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Email: ${customer.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            if (isSelected) {
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Danh sách tài khoản:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { ekycTargetCustomer = customer }) {
                                            Text("Ảnh eKYC", fontSize = 12.sp)
                                        }
                                        OutlinedButton(onClick = onOpenEditDialog) {
                                            Text("Sửa hồ sơ", fontSize = 12.sp)
                                        }
                                    }
                                }
                                LaunchedEffect(customer.id) {
                                    AvatarManager.loadEkycPhoto(context, customer.id)
                                }
                                ekycPhotos[customer.id]?.let { bmp ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Ảnh eKYC",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape),
                                        )
                                        Text(
                                            text = "Đã lưu dữ liệu khuôn mặt gốc eKYC",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF059669),
                                        )
                                    }
                                }

                                if (uiState.customerAccounts.isEmpty()) {
                                    Text("Khách hàng chưa có tài khoản", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    uiState.customerAccounts.forEach { acc ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column {
                                                Text(
                                                    "${acc.accountType.label()} • ${acc.accountNumber}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                Text(
                                                    CurrencyFormatter.formatVnd(acc.balance),
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                                if (acc.accountType == AccountType.SAVING) {
                                                    Text(
                                                        "Lãi suất: ${acc.interestRate}%/năm",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                    )
                                                }
                                            }
                                            if (acc.accountType == AccountType.SAVING) {
                                                TextButton(onClick = { onOpenInterestDialog(acc) }) {
                                                    Text("Đổi lãi suất")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    ekycTargetCustomer?.let { target ->
        val isDarkDialog = rememberIsDarkTheme()
        AlertDialog(
            onDismissRequest = { ekycTargetCustomer = null },
            containerColor = if (isDarkDialog) CosmicCardSolid else Color.White,
            titleContentColor = if (isDarkDialog) Color.White else Color(0xFF0F172A),
            textContentColor = if (isDarkDialog) Color(0xFFCBD5E1) else Color(0xFF475569),
            shape = RoundedCornerShape(22.dp),
            title = { Text("Đăng ký sinh trắc học eKYC", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quét khuôn mặt Liveness 3D (QĐ 2345), chụp ảnh trực tiếp hoặc chọn ảnh từ thư viện để hoàn tất eKYC cho ${target.fullName}.")
                    Button(
                        onClick = {
                            livenessTargetCustomer = target
                            ekycTargetCustomer = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = if (isDarkDialog) CosmicActionBlue else Color(0xFF1E3A8A),
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("Quét khuôn mặt Liveness 3D (CameraX)")
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = { cameraLauncher.launch(null) },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Chụp Camera")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Chọn từ thư viện")
                }
            },
        )
    }

    livenessTargetCustomer?.let { target ->
        com.mebanking.app.ui.common.FaceLivenessScannerSheet(
            title = "eKYC Khách hàng: ${target.fullName}",
            subtitle = "Nhân viên ngân hàng hỗ trợ quét khuôn mặt Liveness 3D chuẩn QĐ 2345/QĐ-NHNN cho tài khoản @${target.username}.",
            onAuthenticated = {
                com.mebanking.app.domain.service.SecurityGatekeeper.markEkycVerified()
                onEkycVerified(target)
                livenessTargetCustomer = null
            },
            onDismiss = { livenessTargetCustomer = null },
        )
    }
}

@Composable
private fun CreateCustomerTab(
    uiState: OfficerUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onKycChanged: (Boolean) -> Unit,
    onSubmit: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Tạo tài khoản khách hàng mới",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Hệ thống sẽ tự động khởi tạo 1 tài khoản thanh toán (Checking Account) số dư 0 VND.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            OutlinedTextField(
                value = uiState.newFullName,
                onValueChange = onFullNameChanged,
                label = { Text("Họ và tên khách hàng") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        item {
            OutlinedTextField(
                value = uiState.newUsername,
                onValueChange = onUsernameChanged,
                label = { Text("Tên đăng nhập (4-32 ký tự)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        item {
            OutlinedTextField(
                value = uiState.newPassword,
                onValueChange = onPasswordChanged,
                label = { Text("Mật khẩu (tối thiểu 8 ký tự)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )
        }

        item {
            OutlinedTextField(
                value = uiState.newEmail,
                onValueChange = onEmailChanged,
                label = { Text("Địa chỉ Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
        }

        item {
            OutlinedTextField(
                value = uiState.newPhone,
                onValueChange = onPhoneChanged,
                label = { Text("Số điện thoại (10 số, bắt đầu bằng 0)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onKycChanged(!uiState.isNewCustomerKycVerified) },
            ) {
                Checkbox(
                    checked = uiState.isNewCustomerKycVerified,
                    onCheckedChange = onKycChanged,
                )
                Text(
                    text = "Đã xác thực định danh eKYC tại quầy giao dịch",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        item {
            Button(
                onClick = onSubmit,
                enabled = !uiState.isSubmitting &&
                    uiState.newUsername.isNotBlank() &&
                    uiState.newPassword.length >= 8 &&
                    uiState.newFullName.length >= 2,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    Text("Tạo khách hàng & Mở tài khoản")
                }
            }
        }
    }
}

@Composable
private fun EditCustomerDialog(
    uiState: OfficerUiState,
    onFullNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onKycChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDarkDialog = rememberIsDarkTheme()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDarkDialog) CosmicCardSolid else Color.White,
        titleContentColor = if (isDarkDialog) Color.White else Color(0xFF0F172A),
        textContentColor = if (isDarkDialog) Color(0xFFCBD5E1) else Color(0xFF475569),
        shape = RoundedCornerShape(22.dp),
        title = { Text("Cập nhật thông tin khách hàng", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.editFullName,
                    onValueChange = onFullNameChanged,
                    label = { Text("Họ và tên") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = uiState.editEmail,
                    onValueChange = onEmailChanged,
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = uiState.editPhone,
                    onValueChange = onPhoneChanged,
                    label = { Text("Số điện thoại") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = uiState.editKycVerified,
                        onCheckedChange = onKycChanged,
                    )
                    Text("Đã xác thực eKYC", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isDarkDialog) CosmicActionBlue else Color(0xFF1E3A8A),
                    contentColor = Color.White,
                ),
            ) {
                Text("Lưu thay đổi")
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
private fun ModifyInterestDialog(
    account: Account?,
    rateInput: String,
    isSubmitting: Boolean,
    onRateChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDarkDialog = rememberIsDarkTheme()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDarkDialog) CosmicCardSolid else Color.White,
        titleContentColor = if (isDarkDialog) Color.White else Color(0xFF0F172A),
        textContentColor = if (isDarkDialog) Color(0xFFCBD5E1) else Color(0xFF475569),
        shape = RoundedCornerShape(22.dp),
        title = { Text("Điều chỉnh lãi suất tiết kiệm", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tài khoản: ${account?.accountNumber ?: ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Lãi suất hiện tại: ${account?.interestRate ?: 0.0}%/năm",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = onRateChanged,
                    label = { Text("Lãi suất mới (%/năm)") },
                    placeholder = { Text("Ví dụ: 6.5") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isDarkDialog) CosmicActionBlue else Color(0xFF1E3A8A),
                    contentColor = Color.White,
                ),
            ) {
                Text("Cập nhật")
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
private fun PendingApprovalsTab(
    uiState: OfficerUiState,
    onApprove: (Account) -> Unit,
    onReject: (Account) -> Unit,
) {
    val context = LocalContext.current
    val ekycPhotos by AvatarManager.ekycPhotos.collectAsStateWithLifecycle()

    if (uiState.pendingAccounts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Hiện không có hồ sơ mở tài khoản & eKYC nào đang chờ duyệt.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(uiState.pendingAccounts, key = { it.id }) { pending ->
            val owner = uiState.customers.firstOrNull { it.id == pending.userId }
            LaunchedEffect(pending.userId) {
                AvatarManager.loadEkycPhoto(context, pending.userId)
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = owner?.fullName ?: "Khách hàng #${pending.userId}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${pending.accountType.label()} • ${pending.accountNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Số tiền: ${CurrencyFormatter.formatVnd(pending.balance)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        ekycPhotos[pending.userId]?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Ảnh eKYC",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onApprove(pending) },
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Phê duyệt", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onReject(pending) },
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Từ chối", color = Color(0xFFDC2626))
                        }
                    }
                }
            }
        }
    }
}
