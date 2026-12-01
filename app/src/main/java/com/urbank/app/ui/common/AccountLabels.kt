package com.urbank.app.ui.common

import com.urbank.app.domain.model.AccountType

/**
 * Shared Vietnamese display labels for account types.
 * Kept in one place so every screen presents the same wording.
 */
internal fun AccountType.label(): String = when (this) {
    AccountType.CHECKING -> "Thanh toán"
    AccountType.SAVING -> "Tiết kiệm"
    AccountType.MORTGAGE -> "Vay thế chấp"
}
