package com.urbank.app.ui.common

import com.urbank.app.domain.model.AccountType

internal fun AccountType.label(): String = when (this) {
    AccountType.CHECKING -> "Thanh toán"
    AccountType.SAVING -> "Tiết kiệm"
    AccountType.MORTGAGE -> "Vay thế chấp"
}
