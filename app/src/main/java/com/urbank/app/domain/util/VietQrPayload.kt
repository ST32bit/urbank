package com.urbank.app.domain.util

import java.text.Normalizer
import java.util.Locale

data class VietQrData(
    val bankBin: String,
    val accountNumber: String,
    val amount: Long? = null,
    val merchantName: String? = null,
    val purpose: String? = null,
    val isDynamic: Boolean = amount != null,
    val isMerchantPayment: Boolean = false,
)

data class ScannedQrResult(
    val accountNumber: String,
    val amount: Long? = null,
    val note: String? = null,
    val bankBin: String? = null,
    val merchantName: String? = null,
    val isMerchantPayment: Boolean = false,
)

object VietQrPayload {

    const val URBANK_BIN: String = "970999"

    const val URBANK_NAME: String = "URBANK"

    const val NAPAS_GUID: String = "A000000727"
    const val SERVICE_CODE: String = "QRIBFTTA"
    const val MERCHANT_SERVICE_CODE: String = "QRPUSH"

    private const val CURRENCY_VND = "704"
    private const val COUNTRY_VN = "VN"
    private const val CITY = "HO CHI MINH"
    private const val PAYLOAD_FORMAT = "01"
    private const val POINT_STATIC = "11"
    private const val POINT_DYNAMIC = "12"

    private val ACCOUNT_NUMBER_REGEX = Regex("^\\d{6,19}$")
    private val HEX = Regex("^[0-9A-Fa-f]{4}$")

    fun build(
        accountNumber: String,
        amount: Long? = null,
        merchantName: String = URBANK_NAME,
        purpose: String? = null,
        serviceCode: String = SERVICE_CODE,
    ): String {
        val account = accountNumber.trim()
        require(ACCOUNT_NUMBER_REGEX.matches(account)) {
            "Số tài khoản VietQR phải gồm 6-19 chữ số: $accountNumber"
        }
        require(amount == null || amount >= 0L) { "Số tiền VietQR không được âm" }

        val positiveAmount = amount?.takeIf { it > 0L }
        val method = if (positiveAmount != null) POINT_DYNAMIC else POINT_STATIC

        val beneficiary = tlv("00", URBANK_BIN) + tlv("01", account)
        val merchantAccount = tlv("00", NAPAS_GUID) +
            tlv("01", beneficiary) +
            tlv("02", serviceCode)

        val additionalData = sanitize(purpose, maxLength = 25)
            ?.takeIf { it.isNotEmpty() }
            ?.let { tlv("08", it) }
            ?.let { tlv("62", it) }
            .orEmpty()

        val body = buildString {
            append(tlv("00", PAYLOAD_FORMAT))
            append(tlv("01", method))
            append(tlv("38", merchantAccount))
            append(tlv("53", CURRENCY_VND))
            if (positiveAmount != null) append(tlv("54", positiveAmount.toString()))
            append(tlv("58", COUNTRY_VN))
            append(tlv("59", sanitize(merchantName, maxLength = 25) ?: URBANK_NAME))
            append(tlv("60", CITY))
            append(additionalData)
        }

        val withCrcTag = body + "6304"
        return withCrcTag + crc16(withCrcTag)
    }

    fun parse(payload: String?): VietQrData? {
        val raw = payload?.trim().orEmpty()
        if (raw.length < 12) return null
        if (!HEX.matches(raw.takeLast(4))) return null

        val withCrcTag = raw.dropLast(4)
        if (!withCrcTag.endsWith("6304")) return null
        if (!crc16(withCrcTag).equals(raw.takeLast(4), ignoreCase = true)) return null

        val top = parseTlv(raw) ?: return null
        if (top["00"] != PAYLOAD_FORMAT) return null

        val merchantTemplate = top["38"] ?: return null
        val merchant = parseTlv(merchantTemplate) ?: return null
        if (merchant["00"] != NAPAS_GUID) return null

        val beneficiary = parseTlv(merchant["01"] ?: return null) ?: return null
        val bankBin = beneficiary["00"] ?: return null
        val accountNumber = beneficiary["01"] ?: return null
        if (!bankBin.matches(Regex("^\\d{6}$"))) return null
        if (!ACCOUNT_NUMBER_REGEX.matches(accountNumber)) return null

        val serviceCode = merchant["02"]
        if (serviceCode != null && serviceCode != SERVICE_CODE && serviceCode != MERCHANT_SERVICE_CODE && serviceCode != "QRIBFTTC") {
            return null
        }
        val isMerchantPay = serviceCode == MERCHANT_SERVICE_CODE ||
            (top["62"]?.let { parseTlv(it)?.containsKey("01") } == true)

        val amount = top["54"]?.let { rawAmt ->
            rawAmt.toLongOrNull() ?: rawAmt.toDoubleOrNull()?.toLong()
        }?.takeIf { it > 0L }
        val purpose = top["62"]?.let { parseTlv(it)?.get("08") }

        return VietQrData(
            bankBin = bankBin,
            accountNumber = accountNumber,
            amount = amount,
            merchantName = top["59"],
            purpose = purpose,
            isDynamic = amount != null,
            isMerchantPayment = isMerchantPay,
        )
    }

    fun parseTransferQr(rawInput: String?): ScannedQrResult? {
        val trimmed = rawInput?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val vietQr = parse(trimmed)
        if (vietQr != null) {
            return ScannedQrResult(
                accountNumber = vietQr.accountNumber,
                amount = vietQr.amount,
                note = vietQr.purpose,
                bankBin = vietQr.bankBin,
                merchantName = vietQr.merchantName,
                isMerchantPayment = vietQr.isMerchantPayment,
            )
        }
        return if (ACCOUNT_NUMBER_REGEX.matches(trimmed)) {
            ScannedQrResult(accountNumber = trimmed)
        } else {
            null
        }
    }

    fun crc16(value: String): String {
        var crc = 0xFFFF
        for (byte in value.toByteArray(Charsets.US_ASCII)) {
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return String.format(Locale.US, "%04X", crc)
    }

    private fun tlv(id: String, value: String): String {
        require(id.length == 2) { "Mã tag EMVCo phải gồm 2 ký tự: $id" }
        require(value.length <= 99) { "Giá trị tag $id vượt quá 99 ký tự" }
        return id + value.length.toString().padStart(2, '0') + value
    }

    private fun parseTlv(value: String): Map<String, String>? {
        val result = LinkedHashMap<String, String>()
        var index = 0
        while (index < value.length) {
            if (index + 4 > value.length) return null
            val id = value.substring(index, index + 2)
            val length = value.substring(index + 2, index + 4).toIntOrNull() ?: return null
            index += 4
            if (index + length > value.length) return null
            result[id] = value.substring(index, index + length)
            index += length
        }
        return result
    }

    private fun sanitize(value: String?, maxLength: Int): String? {
        val input = value?.trim().orEmpty()
        if (input.isEmpty()) return null
        val ascii = Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .uppercase(Locale.US)
            .replace(Regex("[^A-Z0-9 .,:/-]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return ascii.take(maxLength).trim().ifEmpty { null }
    }
}

typealias VietQrParser = VietQrPayload
