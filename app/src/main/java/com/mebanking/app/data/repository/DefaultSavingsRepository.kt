package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus
import com.mebanking.app.domain.util.CurrencyFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.Random

class DefaultSavingsRepository(
    private val accountRepository: AccountRepository,
    private val notificationRepository: NotificationRepository,
) : SavingsRepository {

    private val _goals = MutableStateFlow<List<SavingsGoal>>(seedGoals())
    private val _deposits = MutableStateFlow<List<TermDeposit>>(seedDeposits())

    override fun observeSavingsGoals(userId: Long): Flow<List<SavingsGoal>> {
        return _goals.map { list -> list.filter { it.userId == userId } }
    }

    override fun observeTermDeposits(userId: Long): Flow<List<TermDeposit>> {
        return _deposits.map { list -> list.filter { it.userId == userId } }
    }

    override suspend fun createSavingsGoal(
        userId: Long,
        name: String,
        targetAmount: Long,
        targetDate: Long,
        categoryIcon: String,
    ): Result<SavingsGoal> {
        if (targetAmount <= 0) {
            return Result.failure(DomainError.InvalidData("Số tiền mục tiêu phải lớn hơn 0"))
        }
        val goal = SavingsGoal(
            userId = userId,
            name = name.trim(),
            targetAmount = targetAmount,
            targetDate = targetDate,
            categoryIcon = categoryIcon,
        )
        _goals.update { listOf(goal) + it }
        return Result.success(goal)
    }

    override suspend fun depositToGoal(
        goalId: String,
        sourceAccountId: Long,
        amount: Long,
    ): Result<Unit> {
        if (amount <= 0) {
            return Result.failure(DomainError.InvalidData("Số tiền nạp phải lớn hơn 0"))
        }
        val goal = _goals.value.firstOrNull { it.id == goalId }
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy mục tiêu tiết kiệm"))

        val sourceAccount = accountRepository.getAccountById(sourceAccountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản nguồn"))

        if (sourceAccount.balance < amount) {
            return Result.failure(DomainError.InsufficientFunds("Số dư khả dụng không đủ để trích nạp"))
        }

        // Deduct from checking account
        accountRepository.updateAccount(sourceAccount.copy(balance = sourceAccount.balance - amount))

        // Update goal balance
        _goals.update { list ->
            list.map {
                if (it.id == goalId) it.copy(currentAmount = it.currentAmount + amount) else it
            }
        }

        // Send balance notification
        notificationRepository.addNotification(
            BankNotification(
                userId = goal.userId,
                title = "Tích lũy Heo đất 🐷",
                message = "Đã nạp thành công ${CurrencyFormatter.formatVnd(amount)} vào mục tiêu \"${goal.name}\"",
                amountChange = -amount,
                type = NotificationType.BALANCE_FLUCTUATION,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun withdrawFromGoal(
        goalId: String,
        destAccountId: Long,
        amount: Long,
    ): Result<Unit> {
        if (amount <= 0) {
            return Result.failure(DomainError.InvalidData("Số tiền rút phải lớn hơn 0"))
        }
        val goal = _goals.value.firstOrNull { it.id == goalId }
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy mục tiêu tiết kiệm"))

        if (goal.currentAmount < amount) {
            return Result.failure(DomainError.InsufficientFunds("Số tiền trong mục tiêu không đủ để rút"))
        }

        val destAccount = accountRepository.getAccountById(destAccountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản đích"))

        // Credit to checking account
        accountRepository.updateAccount(destAccount.copy(balance = destAccount.balance + amount))

        // Update goal balance
        _goals.update { list ->
            list.map {
                if (it.id == goalId) it.copy(currentAmount = it.currentAmount - amount) else it
            }
        }

        // Send balance notification
        notificationRepository.addNotification(
            BankNotification(
                userId = goal.userId,
                title = "Rút tiền Heo đất",
                message = "Rút thành công ${CurrencyFormatter.formatVnd(amount)} từ mục tiêu \"${goal.name}\" về tài khoản ${destAccount.accountNumber}",
                amountChange = amount,
                type = NotificationType.BALANCE_FLUCTUATION,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun deleteGoal(goalId: String): Result<Unit> {
        _goals.update { list -> list.filter { it.id != goalId } }
        return Result.success(Unit)
    }

    override suspend fun openTermDeposit(
        userId: Long,
        sourceAccountId: Long,
        principalAmount: Long,
        termMonths: Int,
        rolloverOption: RolloverOption,
    ): Result<TermDeposit> {
        if (principalAmount < 1_000_000L) {
            return Result.failure(DomainError.InvalidData("Số tiền gửi tiết kiệm tối thiểu là 1.000.000 ₫"))
        }

        val sourceAccount = accountRepository.getAccountById(sourceAccountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản nguồn"))

        if (sourceAccount.balance < principalAmount) {
            return Result.failure(DomainError.InsufficientFunds("Số dư tài khoản không đủ để mở sổ tiết kiệm"))
        }

        val rate = when (termMonths) {
            1 -> 4.0
            3 -> 4.6
            6 -> 5.6
            12 -> 6.5
            else -> 5.0
        }

        // Deduct from checking account
        accountRepository.updateAccount(sourceAccount.copy(balance = sourceAccount.balance - principalAmount))

        val now = System.currentTimeMillis()
        val maturity = now + (termMonths.toLong() * 30L * 24 * 3600 * 1000)
        val depositNumber = "STK-${100000 + Random().nextInt(900000)}"

        val deposit = TermDeposit(
            depositNumber = depositNumber,
            userId = userId,
            sourceAccountId = sourceAccountId,
            principalAmount = principalAmount,
            termMonths = termMonths,
            interestRate = rate,
            startDate = now,
            maturityDate = maturity,
            rolloverOption = rolloverOption,
            status = TermDepositStatus.ACTIVE,
        )

        _deposits.update { listOf(deposit) + it }

        // Send balance notification
        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Mở Sổ tiết kiệm Online 📈",
                message = "Mở thành công sổ $depositNumber ($termMonths tháng, ${rate}%/năm) số tiền ${CurrencyFormatter.formatVnd(principalAmount)}",
                amountChange = -principalAmount,
                type = NotificationType.BALANCE_FLUCTUATION,
            )
        )

        return Result.success(deposit)
    }

    override suspend fun settleTermDeposit(
        depositId: String,
        destAccountId: Long,
    ): Result<Unit> {
        val deposit = _deposits.value.firstOrNull { it.id == depositId }
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy sổ tiết kiệm"))

        if (deposit.status != TermDepositStatus.ACTIVE) {
            return Result.failure(DomainError.InvalidData("Sổ tiết kiệm đã được tất toán trước đó"))
        }

        val destAccount = accountRepository.getAccountById(destAccountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản đích"))

        val payout = deposit.principalAmount + deposit.projectedInterestAtMaturity

        // Credit principal + interest
        accountRepository.updateAccount(destAccount.copy(balance = destAccount.balance + payout))

        _deposits.update { list ->
            list.map {
                if (it.id == depositId) it.copy(status = TermDepositStatus.SETTLED) else it
            }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = deposit.userId,
                title = "Tất toán sổ tiết kiệm 💰",
                message = "Tất toán sổ ${deposit.depositNumber}: nhận gốc ${CurrencyFormatter.formatVnd(deposit.principalAmount)} + lãi ${CurrencyFormatter.formatVnd(deposit.projectedInterestAtMaturity)} vào tài khoản ${destAccount.accountNumber}",
                amountChange = payout,
                type = NotificationType.BALANCE_FLUCTUATION,
            )
        )

        return Result.success(Unit)
    }

    private fun seedGoals(): List<SavingsGoal> {
        val now = System.currentTimeMillis()
        val dayMillis = 24 * 3600 * 1000L
        return listOf(
            SavingsGoal(
                id = "goal-japan",
                userId = 1L,
                name = "Du lịch Tokyo ngắm hoa anh đào",
                targetAmount = 30_000_000L,
                currentAmount = 18_500_000L,
                categoryIcon = "✈️",
                targetDate = now + 90 * dayMillis,
                interestRate = 3.8,
            ),
            SavingsGoal(
                id = "goal-iphone",
                userId = 1L,
                name = "Đổi iPhone 16 Pro Max",
                targetAmount = 35_000_000L,
                currentAmount = 28_000_000L,
                categoryIcon = "📱",
                targetDate = now + 30 * dayMillis,
                interestRate = 3.8,
            ),
            SavingsGoal(
                id = "goal-emergency",
                userId = 1L,
                name = "Quỹ dự phòng khẩn cấp",
                targetAmount = 50_000_000L,
                currentAmount = 42_000_000L,
                categoryIcon = "🛡️",
                targetDate = now + 180 * dayMillis,
                interestRate = 3.8,
            ),
        )
    }

    private fun seedDeposits(): List<TermDeposit> {
        val now = System.currentTimeMillis()
        val dayMillis = 24 * 3600 * 1000L
        return listOf(
            TermDeposit(
                id = "td-1",
                depositNumber = "STK-881920",
                userId = 1L,
                sourceAccountId = 1L,
                principalAmount = 50_000_000L,
                termMonths = 6,
                interestRate = 5.6,
                startDate = now - 60 * dayMillis,
                maturityDate = now + 120 * dayMillis,
                rolloverOption = RolloverOption.PRINCIPAL_AND_INTEREST,
                status = TermDepositStatus.ACTIVE,
            ),
            TermDeposit(
                id = "td-2",
                depositNumber = "STK-990423",
                userId = 1L,
                sourceAccountId = 1L,
                principalAmount = 100_000_000L,
                termMonths = 12,
                interestRate = 6.5,
                startDate = now - 180 * dayMillis,
                maturityDate = now + 185 * dayMillis,
                rolloverOption = RolloverOption.PRINCIPAL_ONLY,
                status = TermDepositStatus.ACTIVE,
            ),
        )
    }
}
