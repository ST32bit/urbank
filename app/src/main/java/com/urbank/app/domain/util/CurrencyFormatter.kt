package com.urbank.app.domain.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {

    private val vietnameseLocale = Locale.Builder().setLanguage("vi").setRegion("VN").build()

    private val symbols = DecimalFormatSymbols(vietnameseLocale).apply {
        groupingSeparator = '.'
    }

    private val numberFormat = DecimalFormat("#,##0", symbols)

    fun formatVnd(amount: Long): String {
        return "${numberFormat.format(amount)} ₫"
    }

    fun format(amount: Long): String = formatVnd(amount)

    fun formatVndWithCode(amount: Long): String {
        return "${numberFormat.format(amount)} VND"
    }

    fun formatRawVnd(amount: Long): String {
        return numberFormat.format(amount)
    }
}
