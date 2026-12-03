package com.urbank.app.data.repository

import com.urbank.app.data.local.dao.BeneficiaryDao
import com.urbank.app.data.local.entity.BeneficiaryEntity
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.model.DomainError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

interface BeneficiaryRepository {
    fun observeBeneficiaries(userId: Long): Flow<List<Beneficiary>>
    suspend fun getBeneficiaries(userId: Long): List<Beneficiary>
    suspend fun addBeneficiary(beneficiary: Beneficiary): Result<Unit>
    suspend fun updateNickname(id: String, newNickname: String): Result<Unit>
    suspend fun updateBeneficiary(
        id: String,
        accountNumber: String,
        recipientName: String,
        nickname: String,
        bankName: String,
        bankBin: String,
    ): Result<Unit> = updateNickname(id, nickname)
    suspend fun toggleFavorite(id: String): Result<Boolean> = Result.success(false)
    suspend fun deleteBeneficiary(id: String): Result<Unit>
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}

class DefaultBeneficiaryRepository(
    private val beneficiaryDao: BeneficiaryDao? = null,
) : BeneficiaryRepository {

    private val _beneficiaries = MutableStateFlow<List<Beneficiary>>(seedBeneficiaries())
    val beneficiaries: Flow<List<Beneficiary>> = _beneficiaries.asStateFlow()

    override fun observeBeneficiaries(userId: Long): Flow<List<Beneficiary>> {
        if (beneficiaryDao != null) {
            return beneficiaryDao.observeByUserId(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return _beneficiaries.map { list -> list.filter { it.userId == userId } }
    }

    override suspend fun getBeneficiaries(userId: Long): List<Beneficiary> {
        if (beneficiaryDao != null) {
            return beneficiaryDao.getByUserId(userId).map { it.toDomainModel() }
        }
        return _beneficiaries.value.filter { it.userId == userId }
    }

    override suspend fun addBeneficiary(beneficiary: Beneficiary): Result<Unit> {
        val cleanAcc = beneficiary.accountNumber.trim()
        if (cleanAcc.isBlank()) {
            return Result.failure(DomainError.InvalidData("Số tài khoản không được để trống"))
        }
        val cleanName = beneficiary.recipientName.trim()
        if (cleanName.isBlank()) {
            return Result.failure(DomainError.InvalidData("Tên người thụ hưởng không được để trống"))
        }

        if (beneficiaryDao != null) {
            val existing = beneficiaryDao.getByUserId(beneficiary.userId).find {
                it.accountNumber.equals(cleanAcc, ignoreCase = true)
            }
            if (existing != null) {
                return Result.failure(DomainError.InvalidData("Số tài khoản này đã có trong danh bạ thụ hưởng"))
            }
            val normalized = beneficiary.copy(accountNumber = cleanAcc, recipientName = cleanName.uppercase())
            beneficiaryDao.upsert(BeneficiaryEntity.fromDomainModel(normalized))
            return Result.success(Unit)
        }

        val existing = _beneficiaries.value.find {
            it.userId == beneficiary.userId && it.accountNumber.equals(cleanAcc, ignoreCase = true)
        }
        if (existing != null) {
            return Result.failure(DomainError.InvalidData("Số tài khoản này đã có trong danh bạ thụ hưởng"))
        }

        _beneficiaries.update { list ->
            listOf(beneficiary.copy(accountNumber = cleanAcc, recipientName = cleanName.uppercase())) + list
        }
        return Result.success(Unit)
    }

    override suspend fun updateNickname(id: String, newNickname: String): Result<Unit> {
        if (beneficiaryDao != null) {
            val rows = beneficiaryDao.updateNickname(id, newNickname.trim())
            return if (rows > 0) Result.success(Unit)
            else Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
        }
        var found = false
        _beneficiaries.update { list ->
            list.map {
                if (it.id == id) {
                    found = true
                    it.copy(nickname = newNickname.trim())
                } else it
            }
        }
        return if (found) Result.success(Unit)
        else Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (beneficiaryDao != null && beneficiaryDao.countByUserId(userId) == 0) {
            beneficiaryDao.insertIfAbsent(
                seedBeneficiaries()
                    .filter { it.userId == userId }
                    .map { BeneficiaryEntity.fromDomainModel(it) },
            )
        }
    }

    override suspend fun updateBeneficiary(
        id: String,
        accountNumber: String,
        recipientName: String,
        nickname: String,
        bankName: String,
        bankBin: String,
    ): Result<Unit> {
        val cleanAcc = accountNumber.trim()
        val cleanName = recipientName.trim().uppercase()
        val cleanNick = nickname.trim().ifBlank { cleanName }
        if (cleanAcc.isBlank() || cleanName.isBlank()) {
            return Result.failure(DomainError.InvalidData("Số tài khoản và tên người nhận không được để trống"))
        }
        if (beneficiaryDao != null) {
            val existing = beneficiaryDao.getById(id)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
            beneficiaryDao.upsert(
                existing.copy(
                    accountNumber = cleanAcc,
                    recipientName = cleanName,
                    nickname = cleanNick,
                    bankName = bankName.ifBlank { existing.bankName },
                    bankBin = bankBin.ifBlank { existing.bankBin },
                ),
            )
            return Result.success(Unit)
        }
        var found = false
        _beneficiaries.update { list ->
            list.map {
                if (it.id == id) {
                    found = true
                    it.copy(
                        accountNumber = cleanAcc,
                        recipientName = cleanName,
                        nickname = cleanNick,
                        bankName = bankName.ifBlank { it.bankName },
                        bankBin = bankBin.ifBlank { it.bankBin },
                    )
                } else it
            }
        }
        return if (found) Result.success(Unit)
        else Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
    }

    override suspend fun toggleFavorite(id: String): Result<Boolean> {
        if (beneficiaryDao != null) {
            val existing = beneficiaryDao.getById(id)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
            val next = !existing.isFavorite
            beneficiaryDao.updateFavorite(id, next)
            return Result.success(next)
        }
        var nextState = false
        var found = false
        _beneficiaries.update { list ->
            list.map {
                if (it.id == id) {
                    found = true
                    nextState = !it.isFavorite
                    it.copy(isFavorite = nextState)
                } else it
            }
        }
        return if (found) Result.success(nextState)
        else Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
    }

    override suspend fun deleteBeneficiary(id: String): Result<Unit> {
        if (beneficiaryDao != null) {
            val rows = beneficiaryDao.deleteById(id)
            return if (rows > 0) Result.success(Unit)
            else Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
        }
        var removed = false
        _beneficiaries.update { list ->
            val updated = list.filter { it.id != id }
            if (updated.size < list.size) removed = true
            updated
        }
        return if (removed) Result.success(Unit)
        else Result.failure(DomainError.NotFound("Không tìm thấy người thụ hưởng"))
    }

    private companion object {
        fun seedBeneficiaries(): List<Beneficiary> {
            return listOf(
                Beneficiary(
                    id = "ben-1",
                    userId = 1L,
                    accountNumber = "200123456789",
                    recipientName = "TRẦN VĂN B",
                    nickname = "Bạn thân Đại học",
                    bankName = "UrBank Nội bộ",
                    bankBin = "970422",
                    avatarEmoji = "🧑‍💻",
                    isFavorite = true,
                ),
                Beneficiary(
                    id = "ben-2",
                    userId = 1L,
                    accountNumber = "999123456789",
                    recipientName = "LÊ CÁN BỘ",
                    nickname = "Ban Quản lý UrBank",
                    bankName = "UrBank Nội bộ",
                    bankBin = "970422",
                    avatarEmoji = "🛡️",
                    isFavorite = true,
                ),
                Beneficiary(
                    id = "ben-3",
                    userId = 1L,
                    accountNumber = "001100223344",
                    recipientName = "NGUYỄN THỊ MAI",
                    nickname = "Tiền thuê nhà",
                    bankName = "Vietcombank",
                    bankBin = "970436",
                    avatarEmoji = "🏡",
                    isFavorite = true,
                ),
                Beneficiary(
                    id = "ben-4",
                    userId = 1L,
                    accountNumber = "1903668899",
                    recipientName = "HOÀNG MINH QUÂN",
                    nickname = "Tech Lead Project",
                    bankName = "Techcombank",
                    bankBin = "970407",
                    avatarEmoji = "🚀",
                    isFavorite = false,
                ),
            )
        }
    }
}
