package com.urbank.app.domain.service

import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.MortgageAccountDetails
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AccountService {
    fun observeAccounts(session: UserSession): Flow<List<Account>>

    fun getAccountsForUser(userId: Long): Flow<List<Account>>

    suspend fun getAccountById(accountId: Long, session: UserSession): Result<Account>

    suspend fun calculateMonthlySavingProfit(accountId: Long, session: UserSession): Result<Long>

    suspend fun calculateMonthlySavingProfit(accountId: Long): Result<Long>

    suspend fun modifySavingInterestRate(
        accountId: Long,
        newRate: Double,
        officerSession: UserSession,
    ): Result<Account>

    suspend fun updateSavingInterestRate(
        accountId: Long,
        newRate: Double,
        session: UserSession,
    ): Result<Unit>

    suspend fun getMortgageDetails(accountId: Long, session: UserSession): Result<MortgageAccountDetails>

    suspend fun getMortgageDetails(accountId: Long): Result<MortgageAccountDetails>
}

class DefaultAccountService(
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager? = null,
) : AccountService {

    override fun observeAccounts(session: UserSession): Flow<List<Account>> {
        return accountRepository.observeAccountsByUserId(session.userId)
    }

    override fun getAccountsForUser(userId: Long): Flow<List<Account>> {
        return accountRepository.observeAccountsByUserId(userId)
    }

    override suspend fun getAccountById(accountId: Long, session: UserSession): Result<Account> {
        val account = accountRepository.getAccountById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản với ID: $accountId"))

        if (session.role == Role.CUSTOMER && account.userId != session.userId) {
            return Result.failure(DomainError.Forbidden("Khách hàng chỉ có thể truy cập tài khoản của chính mình"))
        }

        return Result.success(account)
    }

    override suspend fun calculateMonthlySavingProfit(accountId: Long, session: UserSession): Result<Long> {
        val account = accountRepository.getAccountById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản phù hợp"))

        if (session.role == Role.CUSTOMER && account.userId != session.userId) {
            return Result.failure(DomainError.Forbidden("Bạn chỉ có thể xem thông tin tài khoản của chính mình"))
        }

        if (account.accountType != AccountType.SAVING) {
            return Result.failure(DomainError.InvalidData("Tài khoản này không phải tài khoản tiết kiệm"))
        }

        val monthlyProfit = (account.balance * (account.interestRate / 100.0) / 12.0).toLong()
        return Result.success(monthlyProfit)
    }

    override suspend fun calculateMonthlySavingProfit(accountId: Long): Result<Long> {
        val account = accountRepository.getAccountById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản phù hợp"))

        if (account.accountType != AccountType.SAVING) {
            return Result.failure(DomainError.InvalidData("Tài khoản này không phải tài khoản tiết kiệm"))
        }

        val monthlyProfit = (account.balance * (account.interestRate / 100.0) / 12.0).toLong()
        return Result.success(monthlyProfit)
    }

    override suspend fun modifySavingInterestRate(
        accountId: Long,
        newRate: Double,
        officerSession: UserSession,
    ): Result<Account> {
        if (officerSession.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Chỉ cán bộ ngân hàng mới có quyền điều chỉnh lãi suất tiết kiệm"))
        }
        if (newRate < 0.0) {
            return Result.failure(DomainError.InvalidData("Lãi suất phải là số dương"))
        }
        if (newRate > 20.0) {
            return Result.failure(DomainError.InvalidData("Lãi suất tiết kiệm vượt quá trần cho phép (tối đa 20.0%)"))
        }

        val account = accountRepository.getAccountById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản tiết kiệm"))

        if (account.accountType == AccountType.MORTGAGE) {
            return Result.failure(DomainError.InvalidData("Không thể điều chỉnh lãi suất tài khoản vay nợ qua cổng tiết kiệm"))
        }

        val updated = account.copy(interestRate = newRate)
        accountRepository.updateAccount(updated)
        return Result.success(updated)
    }

    override suspend fun updateSavingInterestRate(
        accountId: Long,
        newRate: Double,
        session: UserSession,
    ): Result<Unit> {
        return modifySavingInterestRate(accountId, newRate, session).map { }
    }

    override suspend fun getMortgageDetails(accountId: Long, session: UserSession): Result<MortgageAccountDetails> {
        val account = accountRepository.getAccountById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản với ID: $accountId"))

        if (session.role == Role.CUSTOMER && account.userId != session.userId) {
            return Result.failure(DomainError.Forbidden("Khách hàng chỉ có thể truy cập tài khoản của chính mình"))
        }

        if (account.accountType != AccountType.MORTGAGE) {
            return Result.failure(DomainError.InvalidData("Tài khoản $accountId không phải là tài khoản thế chấp (MORTGAGE)"))
        }

        return Result.success(
            MortgageAccountDetails(
                accountId = account.id,
                accountNumber = account.accountNumber,
                loanAmount = account.loanAmount ?: 0L,
                monthlyPayment = account.monthlyPayment ?: 0L,
                payCycle = account.payCycle ?: "MONTHLY",
                remainingBalance = account.balance,
                currency = account.currency,
            )
        )
    }

    override suspend fun getMortgageDetails(accountId: Long): Result<MortgageAccountDetails> {
        val account = accountRepository.getAccountById(accountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản với ID: $accountId"))

        if (account.accountType != AccountType.MORTGAGE) {
            return Result.failure(DomainError.InvalidData("Tài khoản $accountId không phải là tài khoản thế chấp (MORTGAGE)"))
        }

        return Result.success(
            MortgageAccountDetails(
                accountId = account.id,
                accountNumber = account.accountNumber,
                loanAmount = account.loanAmount ?: 0L,
                monthlyPayment = account.monthlyPayment ?: 0L,
                payCycle = account.payCycle ?: "MONTHLY",
                remainingBalance = account.balance,
                currency = account.currency,
            )
        )
    }
}
