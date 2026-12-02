package com.urbank.app.domain.util

import com.urbank.app.domain.model.Account

object BalanceAggregator {

    const val VND_CURRENCY = "VND"

    fun aggregateTotalVndBalance(accounts: List<Account>): Long {
        var total = 0L
        for (account in accounts) {
            require(account.currency.equals(VND_CURRENCY, ignoreCase = true)) {
                "Cannot aggregate non-VND account '${account.accountNumber}' with currency '${account.currency}'"
            }
            total = SafeMoneyMath.safeAdd(total, account.balance)
        }
        return total
    }

    fun sumAccounts(accounts: List<Account>): Long = aggregateTotalVndBalance(accounts)

    fun aggregateBalances(balances: Iterable<Long>): Long {
        var total = 0L
        for (balance in balances) {
            total = SafeMoneyMath.safeAdd(total, balance)
        }
        return total
    }
}
