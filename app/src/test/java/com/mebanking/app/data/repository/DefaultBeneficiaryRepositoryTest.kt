package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.Beneficiary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultBeneficiaryRepositoryTest {

    private lateinit var repository: DefaultBeneficiaryRepository

    @Before
    fun setUp() {
        repository = DefaultBeneficiaryRepository()
    }

    @Test
    fun getBeneficiaries_returnsSeedDataForCustomer() = runTest {
        val list = repository.getBeneficiaries(1L)
        assertFalse(list.isEmpty())
        assertTrue(list.any { it.accountNumber == "200123456789" })
    }

    @Test
    fun observeBeneficiaries_emitsUpdatedList() = runTest {
        val list = repository.observeBeneficiaries(1L).first()
        assertEquals(4, list.size)
    }

    @Test
    fun addBeneficiary_successAddsToList() = runTest {
        val newBen = Beneficiary(
            id = "ben-test",
            userId = 1L,
            accountNumber = "9988776655",
            recipientName = "NGUYEN VAN TEST",
            nickname = "Bạn test",
        )
        val result = repository.addBeneficiary(newBen)
        assertTrue(result.isSuccess)

        val updated = repository.getBeneficiaries(1L)
        assertTrue(updated.any { it.accountNumber == "9988776655" })
    }

    @Test
    fun addBeneficiary_duplicateAccount_fails() = runTest {
        val duplicate = Beneficiary(
            id = "ben-dup",
            userId = 1L,
            accountNumber = "200123456789", // already exists
            recipientName = "TRAN VAN B",
            nickname = "Trùng lặp",
        )
        val result = repository.addBeneficiary(duplicate)
        assertTrue(result.isFailure)
    }

    @Test
    fun addBeneficiary_blankAccountOrName_fails() = runTest {
        val invalid = Beneficiary(
            id = "ben-inv",
            userId = 1L,
            accountNumber = "",
            recipientName = "",
            nickname = "",
        )
        val result = repository.addBeneficiary(invalid)
        assertTrue(result.isFailure)
    }

    @Test
    fun updateNickname_updatesExistingBeneficiary() = runTest {
        val result = repository.updateNickname("ben-1", "Bạn cực thân")
        assertTrue(result.isSuccess)

        val item = repository.getBeneficiaries(1L).first { it.id == "ben-1" }
        assertEquals("Bạn cực thân", item.nickname)
    }

    @Test
    fun deleteBeneficiary_removesItem() = runTest {
        val result = repository.deleteBeneficiary("ben-1")
        assertTrue(result.isSuccess)

        val list = repository.getBeneficiaries(1L)
        assertFalse(list.any { it.id == "ben-1" })
    }
}
