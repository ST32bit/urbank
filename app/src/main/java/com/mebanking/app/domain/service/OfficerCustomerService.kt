package com.mebanking.app.domain.service

import com.mebanking.app.data.local.dao.AccountDao
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.data.local.security.PasswordHasher
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState

interface OfficerCustomerService {
    suspend fun createCustomer(
        username: String,
        rawPassword: String,
        fullName: String,
        email: String,
        phone: String,
        kycVerified: Boolean = false,
    ): Result<Long>

    suspend fun updateCustomerProfile(
        targetUserId: Long,
        fullName: String,
        email: String,
        phone: String,
        kycVerified: Boolean? = null,
    ): Result<Unit>

    suspend fun openCustomerAccount(
        targetUserId: Long,
        accountType: AccountType,
        initialBalance: Long,
        interestRate: Double,
    ): Result<com.mebanking.app.domain.model.Account> =
        Result.failure(DomainError.InvalidData("Chưa hỗ trợ mở tài khoản từ dịch vụ này"))

    suspend fun setCustomerAccountStatus(
        accountId: Long,
        newStatus: String,
    ): Result<com.mebanking.app.domain.model.Account> =
        Result.failure(DomainError.InvalidData("Chưa hỗ trợ thay đổi trạng thái tài khoản"))

    suspend fun adjustCustomerAccountBalance(
        accountId: Long,
        amountDelta: Long,
        reason: String,
    ): Result<com.mebanking.app.domain.model.Account> =
        Result.failure(DomainError.InvalidData("Chưa hỗ trợ điều chỉnh số dư tài khoản"))

    suspend fun updateMortgageTerms(
        accountId: Long,
        interestRate: Double,
        monthlyPayment: Long,
    ): Result<com.mebanking.app.domain.model.Account> =
        Result.failure(DomainError.InvalidData("Chưa hỗ trợ điều chỉnh điều khoản vay"))
}

class DefaultOfficerCustomerService(
    private val userDao: UserDao,
    private val accountDao: AccountDao,
    private val sessionManager: SessionManager,
    private val passwordHasher: PasswordHasher = PasswordHasher,
    private val database: com.mebanking.app.data.local.AppDatabase? = null,
    private val transactionDao: com.mebanking.app.data.local.dao.TransactionDao? = null,
    private val cloudSyncService: com.mebanking.app.data.remote.FirebaseCloudSyncService? = null,
) : OfficerCustomerService {

    private val usernameRegex = Regex("^[a-zA-Z0-9_]{4,32}$")
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-zA-Z]{2,}$")
    private val phoneRegex = Regex("^0[0-9]{9}$")

    override suspend fun createCustomer(
        username: String,
        rawPassword: String,
        fullName: String,
        email: String,
        phone: String,
        kycVerified: Boolean,
    ): Result<Long> {
        val session = sessionManager.currentSession
            ?: return Result.failure(
                if (sessionManager.sessionState.value is SessionState.Expired)
                    DomainError.Unauthorized("Session has expired. Please log in again.")
                else
                    DomainError.Unauthorized("Authentication required")
            )

        if (session.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Only bank officers can create customer accounts"))
        }

        val trimmedUsername = username.trim()
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()

        if (!usernameRegex.matches(trimmedUsername)) {
            return Result.failure(DomainError.InvalidData("Username must be 4-32 alphanumeric characters or underscores"))
        }
        if (rawPassword.length < 8) {
            return Result.failure(DomainError.InvalidData("Password must be at least 8 characters"))
        }
        if (trimmedName.length < 2) {
            return Result.failure(DomainError.InvalidData("Full name must be at least 2 characters"))
        }
        if (!emailRegex.matches(trimmedEmail)) {
            return Result.failure(DomainError.InvalidData("Invalid email address format"))
        }
        if (!phoneRegex.matches(trimmedPhone)) {
            return Result.failure(DomainError.InvalidData("Phone number must be a valid 10-digit number starting with 0"))
        }

        if (userDao.getByUsername(trimmedUsername) != null) {
            return Result.failure(DomainError.InvalidData("Username '$trimmedUsername' is already taken"))
        }

        val versionedHash = passwordHasher.hashPasswordV1(rawPassword)

        val userEntity = UserEntity(
            username = trimmedUsername,
            passwordHash = versionedHash,
            fullName = trimmedName,
            email = trimmedEmail,
            phone = trimmedPhone,
            role = Role.CUSTOMER,
            kycVerified = kycVerified,
            createdAt = System.currentTimeMillis(),
        )
        val newUserId = userDao.insert(userEntity)

        // Automatically create initial checking account
        val accountNumber = "100" + String.format("%07d", newUserId)
        val initialAccEntity = AccountEntity(
            userId = newUserId,
            accountNumber = accountNumber,
            accountType = AccountType.CHECKING,
            balance = 0L,
            currency = "VND",
            status = "ACTIVE",
        )
        val accId = accountDao.insert(initialAccEntity)
        cloudSyncService?.pushUserAsync(userEntity.copy(id = newUserId).toDomainModel())
        cloudSyncService?.pushAccountAsync(initialAccEntity.copy(id = accId).toDomainModel())

        return Result.success(newUserId)
    }

    private fun requireOfficerSession(): Result<com.mebanking.app.domain.model.UserSession> {
        val session = sessionManager.currentSession
            ?: return Result.failure(
                if (sessionManager.sessionState.value is SessionState.Expired) {
                    DomainError.Unauthorized("Session has expired. Please log in again.")
                } else {
                    DomainError.Unauthorized("Authentication required")
                },
            )
        if (session.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Chỉ cán bộ ngân hàng (OFFICER) mới có quyền thực hiện thao tác này"))
        }
        return Result.success(session)
    }

    override suspend fun openCustomerAccount(
        targetUserId: Long,
        accountType: AccountType,
        initialBalance: Long,
        interestRate: Double,
    ): Result<com.mebanking.app.domain.model.Account> {
        requireOfficerSession().onFailure { return Result.failure(it) }
        val customer = userDao.getById(targetUserId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy khách hàng #$targetUserId"))
        if (initialBalance < 0L) {
            return Result.failure(DomainError.InvalidData("Số tiền khởi tạo không được âm"))
        }
        if (!interestRate.isFinite() || interestRate < 0.0 || interestRate > 20.0) {
            return Result.failure(DomainError.InvalidData("Lãi suất phải từ 0% đến 20%"))
        }
        val prefix = when (accountType) {
            AccountType.CHECKING -> "1001"
            AccountType.SAVING -> "2001"
            AccountType.MORTGAGE -> "3001"
        }
        val suffix = ((System.nanoTime() % 90_000_000L) + 10_000_000L).toString()
        val accountNumber = "$prefix$suffix"
        val entity = AccountEntity(
            userId = customer.id,
            accountNumber = accountNumber,
            accountType = accountType,
            balance = initialBalance,
            currency = "VND",
            interestRate = interestRate,
            status = "ACTIVE",
            loanAmount = if (accountType == AccountType.MORTGAGE) initialBalance else null,
            monthlyPayment = if (accountType == AccountType.MORTGAGE) (initialBalance / 120L).coerceAtLeast(1L) else null,
            payCycle = if (accountType == AccountType.MORTGAGE) "MONTHLY" else null,
        )
        val newAccId = accountDao.insert(entity)
        val created = entity.copy(id = newAccId).toDomainModel()
        val now = System.currentTimeMillis()
        if (initialBalance > 0L && transactionDao != null) {
            val txId = transactionDao.insert(
                com.mebanking.app.data.local.entity.TransactionEntity(
                    fromAccountId = null,
                    toAccountId = newAccId,
                    amount = initialBalance,
                    type = com.mebanking.app.domain.model.TransactionType.DEPOSIT,
                    status = com.mebanking.app.domain.model.TransactionStatus.SUCCESS,
                    note = "Nhân viên quầy mở TK ${accountType.name} ($accountNumber)",
                    timestamp = now,
                ),
            )
            cloudSyncService?.pushTransactionAsync(
                com.mebanking.app.domain.model.Transaction(
                    id = txId,
                    toAccountId = newAccId,
                    amount = initialBalance,
                    type = com.mebanking.app.domain.model.TransactionType.DEPOSIT,
                    status = com.mebanking.app.domain.model.TransactionStatus.SUCCESS,
                    note = "Nhân viên quầy mở TK ${accountType.name} ($accountNumber)",
                    timestamp = now,
                ),
                listOf(created),
            )
        } else {
            cloudSyncService?.pushAccountAsync(created, officerAdjustedAt = now)
        }
        return Result.success(created)
    }

    override suspend fun setCustomerAccountStatus(
        accountId: Long,
        newStatus: String,
    ): Result<com.mebanking.app.domain.model.Account> {
        requireOfficerSession().onFailure { return Result.failure(it) }
        val normalized = newStatus.trim().uppercase()
        if (normalized !in setOf("ACTIVE", "LOCKED")) {
            return Result.failure(DomainError.InvalidData("Trạng thái tài khoản không hợp lệ: $newStatus"))
        }
        val entity = accountDao.getById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản #$accountId"))
        val updatedEntity = entity.copy(status = normalized)
        accountDao.update(updatedEntity)
        val updatedDomain = updatedEntity.toDomainModel()
        cloudSyncService?.pushAccountAsync(updatedDomain, officerAdjustedAt = System.currentTimeMillis())
        return Result.success(updatedDomain)
    }

    override suspend fun adjustCustomerAccountBalance(
        accountId: Long,
        amountDelta: Long,
        reason: String,
    ): Result<com.mebanking.app.domain.model.Account> {
        requireOfficerSession().onFailure { return Result.failure(it) }
        if (amountDelta == 0L) {
            return Result.failure(DomainError.InvalidData("Số tiền điều chỉnh phải khác 0"))
        }
        val entity = accountDao.getById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản #$accountId"))
        val nextBalance = try {
            com.mebanking.app.domain.util.SafeMoneyMath.safeAdd(entity.balance, amountDelta)
        } catch (e: ArithmeticException) {
            return Result.failure(DomainError.ArithmeticOverflow("Số dư sau điều chỉnh vượt quá giới hạn", e))
        }
        if (nextBalance < 0L) {
            return Result.failure(DomainError.InsufficientFunds("Số dư sau điều chỉnh không được âm"))
        }
        val updatedEntity = entity.copy(
            balance = nextBalance,
            loanAmount = if (entity.accountType == AccountType.MORTGAGE) nextBalance else entity.loanAmount,
        )
        accountDao.update(updatedEntity)
        val updatedDomain = updatedEntity.toDomainModel()
        val now = System.currentTimeMillis()
        val noteText = reason.trim().ifBlank {
            if (amountDelta > 0) "Giao dịch nộp tiền tại quầy" else "Giao dịch điều chỉnh/rút tại quầy"
        }
        if (transactionDao != null) {
            val txType = if (amountDelta > 0) {
                com.mebanking.app.domain.model.TransactionType.DEPOSIT
            } else {
                com.mebanking.app.domain.model.TransactionType.WITHDRAWAL
            }
            val txEntity = com.mebanking.app.data.local.entity.TransactionEntity(
                fromAccountId = if (amountDelta < 0) accountId else null,
                toAccountId = if (amountDelta > 0) accountId else null,
                amount = kotlin.math.abs(amountDelta),
                type = txType,
                status = com.mebanking.app.domain.model.TransactionStatus.SUCCESS,
                note = "Quầy giao dịch: $noteText",
                timestamp = now,
            )
            val txId = transactionDao.insert(txEntity)
            cloudSyncService?.pushTransactionAsync(
                com.mebanking.app.domain.model.Transaction(
                    id = txId,
                    fromAccountId = txEntity.fromAccountId,
                    toAccountId = txEntity.toAccountId,
                    amount = txEntity.amount,
                    type = txType,
                    status = com.mebanking.app.domain.model.TransactionStatus.SUCCESS,
                    note = txEntity.note,
                    timestamp = now,
                ),
                listOf(updatedDomain),
            )
        }
        cloudSyncService?.pushAccountAsync(updatedDomain, officerAdjustedAt = now)
        return Result.success(updatedDomain)
    }

    override suspend fun updateMortgageTerms(
        accountId: Long,
        interestRate: Double,
        monthlyPayment: Long,
    ): Result<com.mebanking.app.domain.model.Account> {
        requireOfficerSession().onFailure { return Result.failure(it) }
        val entity = accountDao.getById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản #$accountId"))
        if (entity.accountType != AccountType.MORTGAGE) {
            return Result.failure(DomainError.InvalidData("Chỉ áp dụng cho tài khoản vay thế chấp"))
        }
        if (!interestRate.isFinite() || interestRate < 0.0 || interestRate > 20.0 || monthlyPayment <= 0L) {
            return Result.failure(DomainError.InvalidData("Lãi suất hoặc kỳ thanh toán không hợp lệ"))
        }
        val updatedEntity = entity.copy(interestRate = interestRate, monthlyPayment = monthlyPayment)
        accountDao.update(updatedEntity)
        val updatedDomain = updatedEntity.toDomainModel()
        cloudSyncService?.pushAccountAsync(updatedDomain, officerAdjustedAt = System.currentTimeMillis())
        return Result.success(updatedDomain)
    }

    override suspend fun updateCustomerProfile(
        targetUserId: Long,
        fullName: String,
        email: String,
        phone: String,
        kycVerified: Boolean?,
    ): Result<Unit> {
        val session = sessionManager.currentSession
            ?: return Result.failure(
                if (sessionManager.sessionState.value is SessionState.Expired)
                    DomainError.Unauthorized("Session has expired. Please log in again.")
                else
                    DomainError.Unauthorized("Authentication required")
            )

        if (session.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Only bank officers can update customer profiles"))
        }

        val existing = userDao.getById(targetUserId)
            ?: return Result.failure(DomainError.NotFound("User not found with ID: $targetUserId"))

        if (existing.role != Role.CUSTOMER) {
            return Result.failure(DomainError.Forbidden("Officers cannot modify non-customer accounts via customer update"))
        }

        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()

        if (trimmedName.length < 2) {
            return Result.failure(DomainError.InvalidData("Full name must be at least 2 characters"))
        }
        if (!emailRegex.matches(trimmedEmail)) {
            return Result.failure(DomainError.InvalidData("Invalid email address format"))
        }
        if (!phoneRegex.matches(trimmedPhone)) {
            return Result.failure(DomainError.InvalidData("Phone number must be a valid 10-digit number starting with 0"))
        }

        val updated = existing.copy(
            fullName = trimmedName,
            email = trimmedEmail,
            phone = trimmedPhone,
            kycVerified = kycVerified ?: existing.kycVerified,
        )
        userDao.update(updated)
        return Result.success(Unit)
    }
}
