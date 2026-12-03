package com.urbank.app.ui.home

import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.model.Account

data class HomeUiState(
    val isLoading: Boolean = true,
    val userId: Long = 0L,
    val accounts: List<Account> = emptyList(),
    val pendingApprovalAccounts: List<com.urbank.app.domain.model.Account> = emptyList(),
    val userFullName: String = "",
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val monthlyExpenseVnd: Long = 0L,
    val monthlyIncomeVnd: Long = 0L,
    val monthlyBudgetVnd: Long = 20_000_000L,
    val unreadNotificationCount: Int = 0,
    val isPrivacyModeEnabled: Boolean = false,
    val savingsExtraVnd: Long = 0L,
    val accountOpenMessage: String? = null,
    val errorMessage: String? = null,
) {
    val totalBalance: Long
        get() = accounts.sumOf { it.balance }

    val currency: String
        get() = accounts.firstOrNull()?.currency ?: "VND"
}
