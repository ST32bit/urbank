package com.mebanking.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VietQrPayloadTest {

    private val accountNumber = "100123456789"

    @Test
    fun `crc16 matches the CCITT-FALSE reference vector`() {
        assertEquals("29B1", VietQrPayload.crc16("123456789"))
    }

    @Test
    fun `static payload round-trips and carries the NAPAS template`() {
        val payload = VietQrPayload.build(accountNumber)

        assertTrue(payload.startsWith("000201"))
        assertTrue(payload.contains("010211"))
        assertTrue(payload.contains(VietQrPayload.NAPAS_GUID))
        assertTrue(payload.contains(accountNumber))
        assertTrue(payload.endsWith(VietQrPayload.crc16(payload.dropLast(4))))

        val parsed = VietQrPayload.parse(payload) ?: error("payload must parse")
        assertEquals(VietQrPayload.MEBANK_BIN, parsed.bankBin)
        assertEquals(accountNumber, parsed.accountNumber)
        assertNull(parsed.amount)
        assertFalse(parsed.isDynamic)
    }

    @Test
    fun `dynamic payload preserves amount and sanitises Vietnamese purpose`() {
        val payload = VietQrPayload.build(
            accountNumber = accountNumber,
            amount = 250_000L,
            purpose = "Thanh toán hóa đơn",
        )

        assertTrue(payload.contains("010212"))

        val parsed = VietQrPayload.parse(payload) ?: error("payload must parse")
        assertEquals(250_000L, parsed.amount)
        assertEquals("THANH TOAN HOA DON", parsed.purpose)
        assertTrue(parsed.isDynamic)
    }

    @Test
    fun `zero amount is encoded as a static QR`() {
        val payload = VietQrPayload.build(accountNumber, amount = 0L)
        val parsed = VietQrPayload.parse(payload) ?: error("payload must parse")
        assertNull(parsed.amount)
        assertFalse(parsed.isDynamic)
    }

    @Test
    fun `tampered payload is rejected by the CRC check`() {
        val payload = VietQrPayload.build(accountNumber, amount = 10_000L)
        val tampered = payload.replace(accountNumber, "100123456780")

        assertNull(VietQrPayload.parse(tampered))
    }

    @Test
    fun `non-NAPAS merchant template is rejected even with a valid CRC`() {
        val payload = VietQrPayload.build(accountNumber)
        val mutatedBody = payload.dropLast(4).replace(VietQrPayload.NAPAS_GUID, "A000000728")
        val mutated = mutatedBody + VietQrPayload.crc16(mutatedBody)

        assertNull(VietQrPayload.parse(mutated))
    }

    @Test
    fun `garbage input never throws`() {
        assertNull(VietQrPayload.parse(null))
        assertNull(VietQrPayload.parse(""))
        assertNull(VietQrPayload.parse("not-a-qr"))
        assertNull(VietQrPayload.parse("0002016304ZZZZ"))
        assertNull(VietQrPayload.parse("0002010102123854"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `account number must be numeric`() {
        VietQrPayload.build("ABC123")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `amount must not be negative`() {
        VietQrPayload.build(accountNumber, amount = -1L)
    }

    @Test
    fun `parseTransferQr supports dynamic VietQR, raw account number, and rejects invalid`() {
        val dynamicQr = VietQrPayload.build(
            accountNumber = "200123456789",
            amount = 150_000L,
            merchantName = "TRAN VAN B",
            purpose = "Thanh toan QR",
        )
        val parsedVietQr = VietQrPayload.parseTransferQr(dynamicQr)
        assertNotNull(parsedVietQr)
        assertEquals("200123456789", parsedVietQr?.accountNumber)
        assertEquals(150_000L, parsedVietQr?.amount)
        assertEquals("THANH TOAN QR", parsedVietQr?.note)
        assertEquals(VietQrPayload.MEBANK_BIN, parsedVietQr?.bankBin)

        val parsedRaw = VietQrPayload.parseTransferQr(" 200123456789 ")
        assertNotNull(parsedRaw)
        assertEquals("200123456789", parsedRaw?.accountNumber)
        assertNull(parsedRaw?.amount)
        assertNull(parsedRaw?.bankBin)

        assertNull(VietQrPayload.parseTransferQr("https://example.com/not-a-qr"))
        assertNull(VietQrPayload.parseTransferQr("123"))
    }
}
