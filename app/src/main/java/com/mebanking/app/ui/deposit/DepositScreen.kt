package com.mebanking.app.ui.deposit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.MintNeon

@Composable
fun DepositScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DepositViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DepositContent(
        uiState = uiState,
        onBack = onBack,
        onAccountSelected = viewModel::onAccountSelected,
        onGatewaySelected = viewModel::onGatewaySelected,
        onAmountChanged = viewModel::onAmountChanged,
        onQuickAmountSelected = viewModel::onQuickAmountSelected,
        onNoteChanged = viewModel::onNoteChanged,
        onSubmit = viewModel::submit,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositContent(
    uiState: DepositUiState,
    onBack: () -> Unit,
    onAccountSelected: (Long) -> Unit,
    onGatewaySelected: (PaymentGateway) -> Unit = {},
    onAmountChanged: (String) -> Unit,
    onQuickAmountSelected: (Long) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nạp tiền vào tài khoản",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("‹ Quay lại", color = MintNeon, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestDark),
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (uiState.errorMessage != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                if (uiState.successMessage != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = uiState.successMessage,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Chọn tài khoản thụ hưởng",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.accounts.forEach { account ->
                            val isSelected = account.id == uiState.selectedAccountId
                            FilterChip(
                                selected = isSelected,
                                onClick = { onAccountSelected(account.id) },
                                label = {
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Text("${account.accountType.label()} • ${account.accountNumber}")
                                        Text(
                                            CurrencyFormatter.formatVnd(account.balance),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Cổng thanh toán (VNPay / Stripe)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(PaymentGateway.entries) { gateway ->
                            FilterChip(
                                selected = uiState.selectedGateway == gateway,
                                onClick = { onGatewaySelected(gateway) },
                                label = { Text("${gateway.iconEmoji} ${gateway.displayName}") },
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Số tiền nạp (VND)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                item {
                    OutlinedTextField(
                        value = uiState.amountInput,
                        onValueChange = onAmountChanged,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Nhập số tiền nạp") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next,
                        ),
                        singleLine = true,
                        supportingText = {
                            val parsed = uiState.parsedAmount
                            if (parsed != null && parsed > 0L) {
                                Text("Số tiền: ${CurrencyFormatter.formatVnd(parsed)}")
                            }
                        },
                    )
                }

                item {
                    Text(
                        text = "Gợi ý số tiền nhanh",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val quickAmounts = listOf(100_000L, 200_000L, 500_000L, 1_000_000L, 2_000_000L, 5_000_000L)
                        items(quickAmounts) { amount ->
                            SuggestionChip(
                                onClick = { onQuickAmountSelected(amount) },
                                label = { Text(CurrencyFormatter.formatVnd(amount)) },
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = uiState.note,
                        onValueChange = onNoteChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nội dung (tùy chọn)") },
                        placeholder = { Text("Nạp tiền vào tài khoản") },
                        singleLine = true,
                    )
                }

                item {
                    Button(
                        onClick = { showConfirmDialog = true },
                        enabled = uiState.canSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintNeon,
                            contentColor = ForestDark,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = ForestDark,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        } else {
                            Text("Xác nhận nạp tiền", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        val amount = uiState.parsedAmount ?: 0L
        val account = uiState.selectedAccount
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Xác nhận nạp tiền") },
            text = {
                Text(
                    "Bạn sắp nạp ${CurrencyFormatter.formatVnd(amount)} vào tài khoản ${account?.accountNumber ?: ""}.\n\nThực hiện giao dịch này?",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmit()
                    },
                ) {
                    Text("Đồng ý")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Hủy")
                }
            },
        )
    }
}
