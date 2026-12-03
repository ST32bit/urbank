package com.urbank.app.domain.service

import androidx.room.withTransaction
import com.urbank.app.data.local.AppDatabase
import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.data.local.dao.NotificationDao
import com.urbank.app.data.local.dao.TransactionDao
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.NotificationEntity
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.TransactionResult
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.util.CurrencyFormatter
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class SavingProfitBreakdown(
    val balance: Long,
    val interestRatePercent: Double,
    val monthlyProfit: Double,
    val annualProfit: Double,
)

data class MortgageScheduleSummary(
    val principalBalance: Long,
    val loanInterestRate: Double,
    val remainingMonths: Int,
    val monthlyPayment: Double,
    val biWeeklyPayment: Double,
    val nextDueDate: String,
)

data class MortgagePaymentResult(
    val transactionResult: TransactionResult,
    val updatedCheckingBalance: Long,
    val remainingMortgagePrincipal: Long,
    val nextDueDate: String,
)

class CoreBankingOperations(
    private val database: AppDatabase,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val notificationDao: NotificationDao? = null,
    private val userDao: UserDao? = null,
    private val securityPolicyEngine: SecurityPolicyEngine? = null,
) {
    @Volatile
    var globalSavingInterestRate: Double = 5.5
        private set

    fun calculateSavingProfit(balance: Long, interestRate: Double): SavingProfitBreakdown {
        val safeBalance = balance.coerceAtLeast(0L)
        val safeRate = interestRate.coerceAtLeast(0.0)
        val annual = safeBalance * (safeRate / 100.0)
        val monthly = (safeBalance * (safeRate / 100.0)) / 12.0
        return SavingProfitBreakdown(
            balance = safeBalance,
            interestRatePercent = safeRate,
            monthlyProfit = monthly,
            annualProfit = annual,
        )
    }

    fun buildMortgageScheduleSummary(
        account: Account,
        remainingMonths: Int = 120,
        nextDueDate: String = computeNextDueDate(isBiWeekly = false),
    ): MortgageScheduleSummary {
        val principal = (account.loanAmount ?: account.balance).coerceAtLeast(0L)
        val rate = account.interestRate.coerceAtLeast(0.0)
        val safeMonths = remainingMonths.coerceIn(1, 360)
        val computedMonthly = account.monthlyPayment?.toDouble()
            ?: com.urbank.app.domain.util.LoanCalculatorEngine.calculate(
                principalAmount = principal,
                termMonths = safeMonths,
                annualRatePercent = rate,
                method = com.urbank.app.domain.model.LoanInterestMethod.REDUCING_BALANCE,
            ).firstMonthPayment.toDouble()
        return MortgageScheduleSummary(
            principalBalance = principal,
            loanInterestRate = rate,
            remainingMonths = safeMonths,
            monthlyPayment = computedMonthly,
            biWeeklyPayment = computedMonthly / 2.0,
            nextDueDate = nextDueDate,
        )
    }

    suspend fun createCustomerAccount(
        officerSession: UserSession,
        customerUserId: Long,
        accountType: AccountType,
        initialBalance: Long = 0L,
        interestRate: Double = when (accountType) {
            AccountType.SAVING -> globalSavingInterestRate
            AccountType.MORTGAGE -> 8.5
            AccountType.CHECKING -> 0.0
        },
    ): Result<Account> {
        if (officerSession.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Chỉ cán bộ ngân hàng (OFFICER) mới có quyền mở tài khoản cho khách hàng"))
        }
        val prefix = when (accountType) {
            AccountType.CHECKING -> "1001"
            AccountType.SAVING -> "2001"
            AccountType.MORTGAGE -> "3001"
        }
        var suffix = ((System.nanoTime() % 90_000_000L) + 10_000_000L).toString()
        var accountNumber = "$prefix$suffix"
        var attempts = 0
        while (accountDao.getByAccountNumber(accountNumber) != null && attempts < 20) {
            suffix = (10_000_000..99_999_999).random().toString()
            accountNumber = "$prefix$suffix"
            attempts++
        }
        val safeInitial = initialBalance.coerceAtLeast(0L)
        val computedMonthly = if (accountType == AccountType.MORTGAGE) {
            com.urbank.app.domain.util.LoanCalculatorEngine.calculate(
                principalAmount = safeInitial,
                termMonths = 120,
                annualRatePercent = interestRate,
                method = com.urbank.app.domain.model.LoanInterestMethod.REDUCING_BALANCE,
            ).firstMonthPayment.coerceAtLeast(1L)
        } else {
            null
        }
        val entity = AccountEntity(
            userId = customerUserId,
            accountNumber = accountNumber,
            accountType = accountType,
            balance = safeInitial,
            currency = "VND",
            interestRate = interestRate,
            status = "ACTIVE",
            loanAmount = if (accountType == AccountType.MORTGAGE) safeInitial else null,
            monthlyPayment = computedMonthly,
            payCycle = if (accountType == AccountType.MORTGAGE) "MONTHLY" else null,
        )
        val id = accountDao.insert(entity)
        if (accountType == AccountType.MORTGAGE && safeInitial > 0L) {
            val checking = accountDao.getAccountsByUserIdSync(customerUserId)
                .firstOrNull { it.accountType == AccountType.CHECKING && it.status == "ACTIVE" }
            if (checking != null) {
                accountDao.credit(checking.id, safeInitial)
                transactionDao.insert(
                    TransactionEntity(
                        fromAccountId = id,
                        toAccountId = checking.id,
                        amount = safeInitial,
                        type = TransactionType.DEPOSIT,
                        status = TransactionStatus.SUCCESS,
                        note = "Giải ngân khoản vay thế chấp $accountNumber",
                        timestamp = System.currentTimeMillis(),
                    ),
                )
            }
        }
        return Result.success(entity.copy(id = id).toDomainModel())
    }

    suspend fun updateGlobalSavingInterestRate(
        officerSession: UserSession,
        newRate: Double,
    ): Result<Double> {
        if (officerSession.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Chỉ cán bộ ngân hàng (OFFICER) mới được cập nhật lãi suất tiết kiệm"))
        }
        if (newRate < 0.0 || newRate > 20.0) {
            return Result.failure(DomainError.InvalidData("Lãi suất tiết kiệm phải nằm trong khoảng 0% - 20%"))
        }
        globalSavingInterestRate = newRate
        database.withTransaction {
            val allAccounts = accountDao.getAll().first()
            for (acc in allAccounts) {
                if (acc.accountType == AccountType.SAVING) {
                    accountDao.update(acc.copy(interestRate = newRate))
                }
            }
        }
        return Result.success(newRate)
    }

    suspend fun registerCustomerEkyc(
        officerSession: UserSession,
        customerUserId: Long,
        faceImageUri: String?,
    ): Result<UserSecurityPolicyState> {
        if (officerSession.role != Role.OFFICER) {
            return Result.failure(DomainError.Forbidden("Chỉ cán bộ ngân hàng (OFFICER) mới được phép xác thực eKYC hộ khách hàng"))
        }
        val engine = securityPolicyEngine ?: SecurityPolicyEngine(userDao = userDao)
        return Result.success(engine.registerEkycVerification(customerUserId, faceImageUri))
    }

    suspend fun payMortgageInstallment(
        customerSession: UserSession,
        checkingAccountId: Long,
        mortgageAccountId: Long,
        installmentAmount: Long,
        isBiWeekly: Boolean = false,
        idempotencyKey: String = "MTG_${System.currentTimeMillis()}",
    ): Result<MortgagePaymentResult> {
        if (customerSession.role != Role.CUSTOMER) {
            return Result.failure(DomainError.Forbidden("Chỉ khách hàng mới thực hiện thanh toán kỳ hạn vay"))
        }
        if (installmentAmount <= 0L) {
            return Result.failure(DomainError.InvalidData("Số tiền thanh toán kỳ hạn vay phải lớn hơn 0"))
        }

        return try {
            val output = database.withTransaction {
                val checking = accountDao.getById(checkingAccountId)
                    ?: throw DomainError.NotFound("Không tìm thấy tài khoản thanh toán")
                val mortgage = accountDao.getById(mortgageAccountId)
                    ?: throw DomainError.NotFound("Không tìm thấy tài khoản vay thế chấp")

                if (checking.userId != customerSession.userId || mortgage.userId != customerSession.userId) {
                    throw DomainError.Forbidden("Không có quyền thao tác tài khoản của người dùng khác")
                }
                if (checking.accountType != AccountType.CHECKING || mortgage.accountType != AccountType.MORTGAGE) {
                    throw DomainError.InvalidData("Loại tài khoản thanh toán hoặc tài khoản vay không hợp lệ")
                }
                if (checking.status != "ACTIVE") {
                    throw DomainError.AccountInactive("Tài khoản/Thẻ đang tạm khóa giao dịch")
                }
                if (checking.balance < installmentAmount) {
                    throw DomainError.InsufficientFunds("Số dư tài khoản thanh toán không đủ")
                }

                val debited = accountDao.conditionalDebit(checkingAccountId, installmentAmount)
                if (debited == 0) {
                    throw DomainError.InsufficientFunds("Số dư tài khoản thanh toán không đủ")
                }

                val newCheckingBalance = checking.balance - installmentAmount
                val currentPrincipal = (mortgage.loanAmount ?: mortgage.balance).coerceAtLeast(0L)
                val periodRate = if (isBiWeekly) mortgage.interestRate.coerceAtLeast(0.0) / 100.0 / 26.0 else mortgage.interestRate.coerceAtLeast(0.0) / 100.0 / 12.0
                val interestPart = kotlin.math.round(currentPrincipal * periodRate).toLong().coerceIn(0L, installmentAmount)
                val principalReduction = if (installmentAmount >= currentPrincipal) {
                    currentPrincipal
                } else {
                    (installmentAmount - interestPart).coerceAtLeast(0L)
                }
                val nextPrincipal = (currentPrincipal - principalReduction).coerceAtLeast(0L)
                val nextDue = computeNextDueDate(isBiWeekly = isBiWeekly)

                accountDao.update(
                    mortgage.copy(
                        balance = nextPrincipal,
                        loanAmount = nextPrincipal,
                        payCycle = if (isBiWeekly) "BI_WEEKLY" else "MONTHLY",
                    ),
                )

                val now = System.currentTimeMillis()
                val refCode = "FT" + (now % 100_000_000L).toString().padStart(8, '0')
                val txNote = if (nextPrincipal == 0L) {
                    "Tất toán khoản vay ${mortgage.accountNumber} ($refCode)"
                } else {
                    "Thanh toán kỳ hạn vay ${mortgage.accountNumber} (Gốc ${CurrencyFormatter.formatVnd(principalReduction)}, Lãi ${CurrencyFormatter.formatVnd(interestPart)}) ($refCode)"
                }
                val txEntity = TransactionEntity(
                    fromAccountId = checkingAccountId,
                    toAccountId = mortgageAccountId,
                    amount = installmentAmount,
                    type = TransactionType.INTERNAL_TRANSFER,
                    status = TransactionStatus.SUCCESS,
                    note = txNote,
                    timestamp = now,
                    idempotencyKey = idempotencyKey,
                )
                val txId = transactionDao.insert(txEntity)

                notificationDao?.insert(
                    NotificationEntity(
                        userId = customerSession.userId,
                        title = "Thanh toán kỳ hạn vay ($refCode)",
                        message = "Đã trích ${CurrencyFormatter.formatVnd(installmentAmount)} từ TK ${checking.accountNumber}. Dư nợ gốc còn lại: ${CurrencyFormatter.formatVnd(nextPrincipal)}.",
                        type = NotificationType.BALANCE_FLUCTUATION.name,
                        amountChange = -installmentAmount,
                        timestamp = now,
                        isRead = false,
                    ),
                )

                MortgagePaymentResult(
                    transactionResult = TransactionResult(
                        transactionId = txId,
                        fromAccountId = checkingAccountId,
                        toAccountId = mortgageAccountId,
                        amount = installmentAmount,
                        status = TransactionStatus.SUCCESS,
                        timestamp = now,
                        note = txEntity.note,
                    ),
                    updatedCheckingBalance = newCheckingBalance,
                    remainingMortgagePrincipal = nextPrincipal,
                    nextDueDate = nextDue,
                )
            }
            Result.success(output)
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Throwable) {
            Result.failure(DomainError.InvalidData(e.message ?: "Thanh toán kỳ hạn vay thất bại"))
        }
    }

    private fun computeNextDueDate(isBiWeekly: Boolean): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, if (isBiWeekly) 14 else 30)
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
    }
}
