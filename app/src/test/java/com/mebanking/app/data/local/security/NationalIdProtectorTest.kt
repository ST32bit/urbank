package com.mebanking.app.data.local.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class NationalIdProtectorTest {

    @Test
    fun androidKeystoreProtector_handlesMissingKeystoreGracefullyOnJvm() {
        val protector = AndroidKeystoreNationalIdProtector()
        // On host JVM without AndroidKeyStore provider, methods safely return null instead of throwing.
        val protected = protector.protect("079095001234")
        val hash = protector.lookupHash("079095001234")
        val decrypted = protector.decrypt("invalid-cipher")

        assertNull(protected)
        assertNull(hash)
        assertNull(decrypted)
    }

    @Test
    fun protectedNationalId_holdsCipherAndHash() {
        val item = ProtectedNationalId(cipherText = "enc_abc", lookupHash = "hash_xyz")
        assertNotNull(item)
        assertEquals("enc_abc", item.cipherText)
        assertEquals("hash_xyz", item.lookupHash)
    }
}
