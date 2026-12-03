package com.urbank.app.ui.officer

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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urbank.app.ui.profile.AvatarManager
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.SpaceNavyTop
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.rememberIsDarkTheme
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.urbank.app.UrBankApplication
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.CounterWithdrawalTicket
import com.urbank.app.domain.model.LimitChangeRequest
import com.urbank.app.domain.model.OfficerSupportRequest
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.common.label

@Composable
fun OfficerDashboardScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OfficerViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OfficerDashboardContent(
        uiState = uiState,
        onLogout = {
            viewModel.resetOnLogout()
            onLogout()
        },
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onCustomerSelected = viewModel::onCustomerSelected,
        onNewUsernameChanged = viewModel::onNewUsernameChanged,
        onNewPasswordChanged = viewModel::onNewPasswordChanged,
        onNewFullNameChanged = viewModel::onNewFullNameChanged,
        onNewEmailChanged = viewModel::onNewEmailChanged,
        onNewPhoneChanged = viewModel::onNewPhoneChanged,
        onNewCccdChanged = viewModel::onNewCccdChanged,
        onNewDateOfBirthChanged = viewModel::onNewDateOfBirthChanged,
        onNewKycChanged = viewModel::onNewKycChanged,
        onCreateCustomer = viewModel::createCustomer,
        onOpenEditCustomerDialog = viewModel::openEditCustomerDialog,
        onCloseEditCustomerDialog = viewModel::closeEditCustomerDialog,
        onEditFullNameChanged = viewModel::onEditFullNameChanged,
        onEditEmailChanged = viewModel::onEditEmailChanged,
        onEditPhoneChanged = viewModel::onEditPhoneChanged,
        onEditCccdChanged = viewModel::onEditCccdChanged,
        onEditDateOfBirthChanged = viewModel::onEditDateOfBirthChanged,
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
        onApproveLimitRequest = { req -> viewModel.reviewLimitRequest(req, true) },
        onRejectLimitRequest = { req -> viewModel.reviewLimitRequest(req, false) },
        onConfirmCounterWithdrawal = viewModel::confirmCounterWithdrawal,
        onUnlockCustomerLogin = viewModel::unlockCustomerLogin,
        onReviewSupportRequest = viewModel::reviewSupportRequest,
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
    onNewCccdChanged: (String) -> Unit = {},
    onNewDateOfBirthChanged: (String) -> Unit = {},
    onEditCccdChanged: (String) -> Unit = {},
    onEditDateOfBirthChanged: (String) -> Unit = {},
    onGlobalRateChanged: (String) -> Unit = {},
    onApplyGlobalRate: () -> Unit = {},
    onEkycVerified: (UserEntity) -> Unit = {},
    onApprovePendingAccount: (Account) -> Unit = {},
    onRejectPendingAccount: (Account) -> Unit = {},
    onApproveLimitRequest: (LimitChangeRequest) -> Unit = {},
    onRejectLimitRequest: (LimitChangeRequest) -> Unit = {},
    onConfirmCounterWithdrawal: (CounterWithdrawalTicket) -> Unit = {},
    onUnlockCustomerLogin: (UserEntity) -> Unit = {},
    onReviewSupportRequest: (
        request: OfficerSupportRequest,
        approve: Boolean,
        newPasswordInput: String,
        replyNote: String,
    ) -> Unit = { _, _, _, _ -> },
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
                            val pendingTotal = uiState.pendingAccounts.size +
                                uiState.pendingLimitRequests.size +
                                uiState.pendingCounterWithdrawals.size +
                                uiState.pendingSupportRequests.size
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(16.dp))
                                Text("Duyệt ($pendingTotal)", fontWeight = FontWeight.SemiBold)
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

            val officerContext = LocalContext.current
            val officerContainer = (officerContext.applicationContext as? UrBankApplication)?.container
            val officerScope = androidx.compose.runtime.rememberCoroutineScope()
            val cloudSyncStatus by (officerContainer?.cloudSyncService?.status?.collectAsStateWithLifecycle()
                ?: remember { androidx.compose.runtime.mutableStateOf(com.urbank.app.data.remote.CloudSyncStatus()) })
            var showOpenAccountDialog by remember { mutableStateOf(false) }
            var showManageAccountsDialog by remember { mutableStateOf(false) }
            var officerActionNotice by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(uiState.successMessage) {
                val msg = uiState.successMessage ?: return@LaunchedEffect
                val container = officerContainer ?: return@LaunchedEffect
                uiState.selectedCustomer?.let { cust ->
                    container.cloudSyncService.pushUserAsync(cust.toDomainModel())
                }
                uiState.customerAccounts.forEach { acc ->
                    container.cloudSyncService.pushAccountAsync(acc)
                }
                uiState.globalSavingRateInput.toDoubleOrNull()?.let { globalRate ->
                    officerContext.getSharedPreferences("urbank_bank_config", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .putString("global_saving_rate", globalRate.toString())
                        .apply()
                    container.cloudSyncService.pushGlobalSavingRateAsync(globalRate)
                }
                    if (msg.contains("phê duyệt", ignoreCase = true)) {
                        container.accountDao.getAll().firstOrNull()?.forEach { accEntity ->
                            container.cloudSyncService.pushAccountAsync(accEntity.toDomainModel())
                        }
                    }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (cloudSyncStatus.isFirebaseConfigured) {
                                    "Firebase Cloud Firestore: Sẵn sàng"
                                } else {
                                    "Firebase Cloud: Chế độ Offline Room"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = cloudSyncStatus.lastSyncedAt?.let { "Đồng bộ gần nhất: $it" }
                                    ?: (officerActionNotice ?: "Tự động đồng bộ khi Officer lưu thay đổi"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = {
                                val container = officerContainer ?: return@TextButton
                                officerScope.launch {
                                    uiState.customers.forEach { u ->
                                        container.cloudSyncService.pushUserAsync(u.toDomainModel())
                                    }
                                    uiState.customerAccounts.forEach { a ->
                                        container.cloudSyncService.pushAccountAsync(a)
                                    }
                                    uiState.globalSavingRateInput.toDoubleOrNull()?.let { r ->
                                        container.cloudSyncService.pushGlobalSavingRateAsync(r)
                                    }
                                    officerActionNotice = "Đã đẩy dữ liệu lên Cloud Firestore"
                                }
                            },
                        ) {
                            Text("Đồng bộ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    uiState.selectedCustomer?.let { selectedCust ->
                        if (selectedTab == 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { showOpenAccountDialog = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text("+ Mở TK (${selectedCust.username})", fontSize = 11.5.sp, maxLines = 1)
                                }
                                Button(
                                    onClick = { showManageAccountsDialog = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text("Điều chỉnh / Khóa TK", fontSize = 11.5.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            uiState.selectedCustomer?.let { selectedCust ->
                if (showOpenAccountDialog) {
                    OfficerOpenAccountDialog(
                        customer = selectedCust,
                        defaultSavingRate = uiState.globalSavingRateInput.toDoubleOrNull() ?: 5.5,
                        onDismiss = { showOpenAccountDialog = false },
                        onConfirm = { accType, initialBalance, rate, preferredNumber ->
                            val container = officerContainer ?: return@OfficerOpenAccountDialog
                            officerScope.launch {
                                container.officerCustomerService.openCustomerAccount(
                                    targetUserId = selectedCust.id,
                                    accountType = accType,
                                    initialBalance = initialBalance,
                                    interestRate = rate,
                                    preferredAccountNumber = preferredNumber,
                                ).onSuccess { created ->
                                    showOpenAccountDialog = false
                                    officerActionNotice = "Đã mở TK ${created.accountNumber} (${CurrencyFormatter.formatVnd(created.balance)})"
                                    onCustomerSelected(selectedCust)
                                }.onFailure { err ->
                                    officerActionNotice = err.message ?: "Không thể mở tài khoản"
                                }
                            }
                        },
                    )
                }

                if (showManageAccountsDialog) {
                    OfficerManageAccountsDialog(
                        customer = selectedCust,
                        accounts = uiState.customerAccounts,
                        onDismiss = { showManageAccountsDialog = false },
                        onToggleStatus = { acc ->
                            val container = officerContainer ?: return@OfficerManageAccountsDialog
                            val nextStatus = if (acc.status == "ACTIVE") "LOCKED" else "ACTIVE"
                            officerScope.launch {
                                container.officerCustomerService.setCustomerAccountStatus(acc.id, nextStatus)
                                    .onSuccess { updated ->
                                        officerActionNotice = "TK ${updated.accountNumber} -> ${updated.status}"
                                        onCustomerSelected(selectedCust)
                                    }
                                    .onFailure { err ->
                                        officerActionNotice = err.message
                                    }
                            }
                        },
                        onAdjustBalance = { acc, delta, reason ->
                            val container = officerContainer ?: return@OfficerManageAccountsDialog
                            officerScope.launch {
                                container.officerCustomerService.adjustCustomerAccountBalance(acc.id, delta, reason)
                                    .onSuccess { updated ->
                                        officerActionNotice = "TK ${updated.accountNumber}: ${CurrencyFormatter.formatVnd(updated.balance)}"
                                        onCustomerSelected(selectedCust)
                                    }
                                    .onFailure { err ->
                                        officerActionNotice = err.message
                                    }
                            }
                        },
                        onUpdateMortgage = { acc, newRate, newMonthly ->
                            val container = officerContainer ?: return@OfficerManageAccountsDialog
                            officerScope.launch {
                                container.officerCustomerService.updateMortgageTerms(acc.id, newRate, newMonthly)
                                    .onSuccess { updated ->
                                        officerActionNotice = "Cập nhật vay ${updated.accountNumber}: ${updated.interestRate}%"
                                        onCustomerSelected(selectedCust)
                                    }
                                    .onFailure { err ->
                                        officerActionNotice = err.message
                                    }
                            }
                        },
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
                    onUnlockCustomerLogin = onUnlockCustomerLogin,
                )
                1 -> CreateCustomerTab(
                    uiState = uiState,
                    onUsernameChanged = onNewUsernameChanged,
                    onPasswordChanged = onNewPasswordChanged,
                    onFullNameChanged = onNewFullNameChanged,
                    onEmailChanged = onNewEmailChanged,
                    onPhoneChanged = onNewPhoneChanged,
                    onCccdChanged = onNewCccdChanged,
                    onDateOfBirthChanged = onNewDateOfBirthChanged,
                    onKycChanged = onNewKycChanged,
                    onSubmit = onCreateCustomer,
                )
                2 -> PendingApprovalsTab(
                    uiState = uiState,
                    onApprove = onApprovePendingAccount,
                    onReject = onRejectPendingAccount,
                    onApproveLimit = onApproveLimitRequest,
                    onRejectLimit = onRejectLimitRequest,
                    onConfirmCounterWithdrawal = onConfirmCounterWithdrawal,
                    onReviewSupportRequest = onReviewSupportRequest,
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
            onCccdChanged = onEditCccdChanged,
            onDateOfBirthChanged = onEditDateOfBirthChanged,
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
private fun OfficerOpenAccountDialog(
    customer: UserEntity,
    defaultSavingRate: Double,
    onDismiss: () -> Unit,
    onConfirm: (AccountType, Long, Double, String) -> Unit,
) {
    var selectedType by remember { mutableStateOf(AccountType.CHECKING) }
    var amountText by remember { mutableStateOf("1000000") }
    var rateText by remember { mutableStateOf("0.0") }
    var accountNumberText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mở tài khoản mới (${customer.fullName})", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        AccountType.CHECKING to "Checking",
                        AccountType.SAVING to "Saving",
                        AccountType.MORTGAGE to "Mortgage",
                    ).forEach { (type, title) ->
                        val active = selectedType == type
                        OutlinedButton(
                            onClick = {
                                selectedType = type
                                accountNumberText = ""
                                rateText = when (type) {
                                    AccountType.CHECKING -> "0.0"
                                    AccountType.SAVING -> defaultSavingRate.toString()
                                    AccountType.MORTGAGE -> "8.5"
                                }
                                amountText = when (type) {
                                    AccountType.CHECKING -> "0"
                                    AccountType.SAVING -> "1000000"
                                    AccountType.MORTGAGE -> "1500000000"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        ) {
                            Text(title, fontSize = 11.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                OutlinedTextField(
                    value = accountNumberText,
                    onValueChange = { accountNumberText = it.filter(Char::isDigit).take(12) },
                    label = { Text("Số TK UrBank (tùy chọn, 12 số)") },
                    placeholder = {
                        val p = when (selectedType) {
                            AccountType.CHECKING -> "1001..."
                            AccountType.SAVING -> "2001..."
                            AccountType.MORTGAGE -> "3001..."
                        }
                        Text("Bỏ trống để tự sinh ($p)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (selectedType == AccountType.CHECKING) {
                    Text(
                        text = "Tài khoản thanh toán khởi tạo số dư mặc định 0 đồng (duy trì tối thiểu 0 đồng).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit).take(13) },
                        label = { Text(if (selectedType == AccountType.MORTGAGE) "Hạn mức giải ngân ban đầu (70–85% TSĐB)" else "Số tiền gửi gốc tại quầy (VND)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it },
                        label = { Text("Lãi suất (%/năm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = if (selectedType == AccountType.CHECKING) 0L else (amountText.toLongOrNull() ?: 0L)
                    val rate = if (selectedType == AccountType.CHECKING) 0.0 else (rateText.toDoubleOrNull() ?: 0.0)
                    onConfirm(selectedType, amount, rate, accountNumberText)
                },
            ) {
                Text("Mở & Đồng bộ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

@Composable
private fun OfficerManageAccountsDialog(
    customer: UserEntity,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onToggleStatus: (Account) -> Unit,
    onAdjustBalance: (Account, Long, String) -> Unit,
    onUpdateMortgage: (Account, Double, Long) -> Unit,
) {
    var activeAccount by remember(accounts) { mutableStateOf(accounts.firstOrNull()) }
    var deltaText by remember { mutableStateOf("1000000") }
    var reasonText by remember { mutableStateOf("Giao dịch điều chỉnh tại quầy") }
    var mortgageRateText by remember(activeAccount) { mutableStateOf((activeAccount?.interestRate ?: 8.5).toString()) }
    var mortgageMonthlyText by remember(activeAccount) { mutableStateOf((activeAccount?.monthlyPayment ?: 5_000_000L).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quản lý TK: ${customer.fullName}", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(accounts, key = { it.id }) { acc ->
                    val isSelected = activeAccount?.id == acc.id
                    Card(
                        onClick = { activeAccount = acc },
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${acc.accountType.name} • ${acc.accountNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = acc.status,
                                    color = if (acc.status == "ACTIVE") Color(0xFF047857) else Color(0xFFDC2626),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                )
                            }
                            Text("Số dư/Dư nợ: ${CurrencyFormatter.formatVnd(acc.balance)} • Lãi: ${acc.interestRate}%")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleStatus(acc) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(if (acc.status == "ACTIVE") "Khóa TK" else "Mở khóa", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                activeAccount?.let { target ->
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Điều chỉnh số dư tại quầy (${target.accountNumber})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedTextField(
                            value = deltaText,
                            onValueChange = { deltaText = it.filter(Char::isDigit).take(12) },
                            label = { Text("Số tiền (VND)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = reasonText,
                            onValueChange = { reasonText = it },
                            label = { Text("Diễn giải nghiệp vụ") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    val amt = deltaText.toLongOrNull() ?: 0L
                                    if (amt > 0L) onAdjustBalance(target, amt, reasonText)
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("+ Nạp tiền", fontSize = 11.5.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val amt = deltaText.toLongOrNull() ?: 0L
                                    if (amt > 0L) onAdjustBalance(target, -amt, reasonText)
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("- Rút/Giảm", fontSize = 11.5.sp)
                            }
                        }
                    }

                    if (target.accountType == AccountType.MORTGAGE) {
                        item {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "Điều khoản khoản vay Thế chấp",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            OutlinedTextField(
                                value = mortgageRateText,
                                onValueChange = { mortgageRateText = it },
                                label = { Text("Lãi suất vay (%/năm)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = mortgageMonthlyText,
                                onValueChange = { mortgageMonthlyText = it.filter(Char::isDigit).take(12) },
                                label = { Text("Kỳ trả hàng tháng (VND)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    val r = mortgageRateText.toDoubleOrNull() ?: target.interestRate
                                    val m = mortgageMonthlyText.toLongOrNull() ?: (target.monthlyPayment ?: 1L)
                                    onUpdateMortgage(target, r, m)
                                },
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            ) {
                                Text("Lưu điều khoản vay")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        },
    )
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
    onUnlockCustomerLogin: (UserEntity) -> Unit = {},
) {
    val context = LocalContext.current
    val ekycPhotos by AvatarManager.ekycPhotos.collectAsStateWithLifecycle()
    var ekycTargetCustomer by remember { mutableStateOf<UserEntity?>(null) }
    var livenessTargetCustomer by remember { mutableStateOf<UserEntity?>(null) }

    val appContainer = (context.applicationContext as? com.urbank.app.UrBankApplication)?.container
    val cloudSyncService = appContainer?.cloudSyncService
    val tabScope = rememberCoroutineScope()

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        val target = ekycTargetCustomer
        if (bitmap != null && target != null) {
            AvatarManager.saveEkycPhotoBitmap(context, target.id, bitmap)
            AvatarManager.getEkycPhotoBytes(context, target.id)?.let { bytes ->
                tabScope.launch {
                    appContainer?.faceRecognitionService?.enrollFace(target.id, bytes)
                    cloudSyncService?.uploadEkycSnapshotAsync(target.id, bytes)
                }
            }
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
            AvatarManager.getEkycPhotoBytes(context, target.id)?.let { bytes ->
                tabScope.launch {
                    appContainer?.faceRecognitionService?.enrollFace(target.id, bytes)
                    cloudSyncService?.uploadEkycSnapshotAsync(target.id, bytes)
                }
            }
            onEkycVerified(target)
        }
        ekycTargetCustomer = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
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
                                text = "Email: ${customer.email} • CCCD: ${customer.cccd.ifBlank { "Chưa có" }} • NS: ${customer.dateOfBirth.ifBlank { "Chưa có" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (customer.isLoginLocked) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Tài khoản đang bị khóa đăng nhập",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Bold,
                                    )
                                    OutlinedButton(onClick = { onUnlockCustomerLogin(customer) }) {
                                        Text("Mở khóa ĐN", fontSize = 11.sp, color = Color(0xFF047857))
                                    }
                                }
                            }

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
                    Text("Mở camera quét gương mặt, chụp ảnh trực tiếp hoặc chọn ảnh từ thư viện để cập nhật sinh trắc học cho ${target.fullName}.")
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
                        Text("Mở camera quét gương mặt")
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
        com.urbank.app.ui.common.FaceLivenessScannerSheet(
            title = "Quét gương mặt: ${target.fullName}",
            subtitle = "Nhân viên ngân hàng hỗ trợ mở camera quét gương mặt theo quy định của nhà nước cho @${target.username}.",
            enrollMode = true,
            targetUserId = target.id,
            onAuthenticated = {
                com.urbank.app.domain.service.SecurityGatekeeper.markEkycVerified()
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
    onCccdChanged: (String) -> Unit = {},
    onDateOfBirthChanged: (String) -> Unit = {},
    onKycChanged: (Boolean) -> Unit,
    onSubmit: () -> Unit,
) {
    var confirmPassword by remember { mutableStateOf("") }
    LaunchedEffect(uiState.newPassword) {
        if (uiState.newPassword.isEmpty()) confirmPassword = ""
    }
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = uiState.newPassword,
                    onValueChange = onPasswordChanged,
                    label = { Text("Mật khẩu (tối thiểu 8 ký tự)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Xác nhận lại mật khẩu") },
                    isError = confirmPassword.isNotEmpty() && confirmPassword != uiState.newPassword,
                    supportingText = if (confirmPassword.isNotEmpty() && confirmPassword != uiState.newPassword) {
                        { Text("Mật khẩu xác nhận không khớp") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
            }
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
            OutlinedTextField(
                value = uiState.newCccd,
                onValueChange = onCccdChanged,
                label = { Text("Số CCCD (12 số)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }

        item {
            OutlinedTextField(
                value = uiState.newDateOfBirth,
                onValueChange = onDateOfBirthChanged,
                label = { Text("Ngày sinh (dd/MM/yyyy)") },
                placeholder = { Text("VD: 15/05/1995") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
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
                    confirmPassword == uiState.newPassword &&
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
    onCccdChanged: (String) -> Unit = {},
    onDateOfBirthChanged: (String) -> Unit = {},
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
                    onValueChange = { onPhoneChanged(it.filter(Char::isDigit).take(10)) },
                    label = { Text("Số điện thoại (đủ 10 số, bắt đầu 0)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = uiState.editCccd,
                    onValueChange = { onCccdChanged(it.filter(Char::isDigit).take(12)) },
                    label = { Text("Số CCCD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = uiState.editDateOfBirth,
                    onValueChange = onDateOfBirthChanged,
                    label = { Text("Ngày sinh (dd/MM/yyyy)") },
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
    onApproveLimit: (LimitChangeRequest) -> Unit = {},
    onRejectLimit: (LimitChangeRequest) -> Unit = {},
    onConfirmCounterWithdrawal: (CounterWithdrawalTicket) -> Unit = {},
    onReviewSupportRequest: (
        request: OfficerSupportRequest,
        approve: Boolean,
        newPasswordInput: String,
        replyNote: String,
    ) -> Unit = { _, _, _, _ -> },
) {
    val context = LocalContext.current
    val ekycPhotos by AvatarManager.ekycPhotos.collectAsStateWithLifecycle()

    if (
        uiState.pendingAccounts.isEmpty() &&
        uiState.pendingLimitRequests.isEmpty() &&
        uiState.pendingCounterWithdrawals.isEmpty() &&
        uiState.pendingSupportRequests.isEmpty()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Hiện không có hồ sơ, hạn mức, hỗ trợ mở khóa hay lệnh rút tại quầy nào đang chờ duyệt.",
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
        if (uiState.pendingSupportRequests.isNotEmpty()) {
            item {
                Text(
                    text = "Yêu cầu Mở khóa / Cấp lại MK / Hỗ trợ KH (${uiState.pendingSupportRequests.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            items(uiState.pendingSupportRequests, key = { "sup_${it.id}" }) { req ->
                var tempPassword by remember(req.id) { mutableStateOf("") }
                var tempConfirmPassword by remember(req.id) { mutableStateOf("") }
                var replyNote by remember(req.id) { mutableStateOf("") }
                val typeLabel = when (req.requestType) {
                    "UNLOCK_ACCOUNT" -> "Mở khóa tài khoản"
                    "FORGOT_PASSWORD" -> "Cấp lại mật khẩu"
                    else -> "Yêu cầu hỗ trợ"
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
                            Text(
                                text = "${req.fullName} (@${req.username})",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFDBEAFE),
                            ) {
                                Text(
                                    text = typeLabel,
                                    color = Color(0xFF1E40AF),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = "Nội dung KH gửi: ${req.message}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = tempPassword,
                            onValueChange = { tempPassword = it },
                            label = { Text("Mật khẩu mới cho KH (bỏ trống nếu chỉ mở khóa)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (tempPassword.isNotEmpty()) {
                            OutlinedTextField(
                                value = tempConfirmPassword,
                                onValueChange = { tempConfirmPassword = it },
                                label = { Text("Xác nhận lại mật khẩu mới") },
                                visualTransformation = PasswordVisualTransformation(),
                                isError = tempConfirmPassword.isNotEmpty() && tempConfirmPassword != tempPassword,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        OutlinedTextField(
                            value = replyNote,
                            onValueChange = { replyNote = it },
                            label = { Text("Ghi chú phản hồi của Officer") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onReviewSupportRequest(req, true, tempPassword, replyNote) },
                                enabled = !uiState.isSubmitting && (tempPassword.isEmpty() || tempPassword == tempConfirmPassword),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Phê duyệt & Xử lý", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onReviewSupportRequest(req, false, "", replyNote) },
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
        if (uiState.pendingLimitRequests.isNotEmpty()) {
            item {
                Text(
                    text = "Yêu cầu đổi Hạn mức chuyển khoản (${uiState.pendingLimitRequests.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            items(uiState.pendingLimitRequests, key = { "lmt_${it.id}" }) { req ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${req.fullName} (@${req.username})",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Mã: ${req.id} • Hạn mức ngày đề xuất: ${CurrencyFormatter.formatVnd(req.requestedDailyTransferLimit)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Tối đa/lần: ${CurrencyFormatter.formatVnd(req.requestedPerTxLimit)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onApproveLimit(req) },
                                enabled = !uiState.isSubmitting,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Duyệt hạn mức", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onRejectLimit(req) },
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

        if (uiState.pendingCounterWithdrawals.isNotEmpty()) {
            item {
                Text(
                    text = "Lệnh Rút tiền tại Quầy chờ chi tiền (${uiState.pendingCounterWithdrawals.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            items(uiState.pendingCounterWithdrawals, key = { "cw_${it.ticketCode}" }) { ticket ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${ticket.customerName} • Phiếu ${ticket.ticketCode}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "STK ${ticket.accountNumber} • Quầy: ${ticket.branchName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Số tiền chi trả: ${CurrencyFormatter.formatVnd(ticket.amount)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Button(
                            onClick = { onConfirmCounterWithdrawal(ticket) },
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Xác nhận Quầy đã chi tiền", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (uiState.pendingAccounts.isNotEmpty()) {
            item {
                Text(
                    text = "Hồ sơ mở tài khoản chờ duyệt (${uiState.pendingAccounts.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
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
                            if (owner != null && (owner.cccd.isNotBlank() || owner.dateOfBirth.isNotBlank())) {
                                Text(
                                    text = listOfNotNull(
                                        owner.cccd.takeIf { it.isNotBlank() }?.let { "CCCD: $it" },
                                        owner.dateOfBirth.takeIf { it.isNotBlank() }?.let { "NS: $it" },
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${pending.accountType.label()} • ${pending.accountNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Số tiền: ${CurrencyFormatter.formatVnd(pending.balance)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            val detailLine = when (pending.accountType) {
                                AccountType.SAVING -> pending.payCycle?.let { cycle ->
                                    val parts = cycle.split("|")
                                    if (parts.size >= 3) "Kỳ hạn: ${parts[1]} • Lãi suất ${pending.interestRate}% • Nhận lãi: ${parts[2]}" else null
                                }
                                AccountType.MORTGAGE -> pending.payCycle?.removePrefix("MORTGAGE_")?.let { term ->
                                    "Kỳ hạn vay: $term • Lãi suất ${pending.interestRate}%/năm"
                                }
                                AccountType.CHECKING -> "Tài khoản thanh toán mở mới (0 đ)"
                            }
                            if (!detailLine.isNullOrBlank()) {
                                Text(
                                    text = detailLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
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
}
