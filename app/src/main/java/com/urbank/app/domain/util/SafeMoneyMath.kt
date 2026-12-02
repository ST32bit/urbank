package com.urbank.app.domain.util

object SafeMoneyMath {

    fun safeAdd(a: Long, b: Long): Long {
        return Math.addExact(a, b)
    }

    fun safeSubtract(a: Long, b: Long): Long {
        return Math.subtractExact(a, b)
    }

    fun safeMultiply(a: Long, b: Long): Long {
        return Math.multiplyExact(a, b)
    }

    fun deductBalance(balance: Long, debitAmount: Long): Long {
        require(debitAmount >= 0) { "Debit amount cannot be negative: $debitAmount" }
        require(balance >= 0) { "Current balance cannot be negative: $balance" }
        check(balance >= debitAmount) {
            "Insufficient funds: current balance $balance is less than debit amount $debitAmount"
        }
        return safeSubtract(balance, debitAmount)
    }
}
