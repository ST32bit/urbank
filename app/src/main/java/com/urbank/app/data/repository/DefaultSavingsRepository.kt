package com.urbank.app.data.repository

import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.LoyaltyTier
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.RolloverOption
import com.urbank.app.domain.model.SavingsGoal
import com.urbank.app.domain.model.TermDeposit
import com.urbank.app.domain.model.TermDepositStatus
import com.urbank.app.domain.util.CurrencyFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.Random

class DefaultSavingsRepository(
    private val accountRepository: AccountRepository,
    private val notificationRepository: NotificationRepository,
    private val savingsDao: com.urbank.app.data.local.dao.SavingsDao? = null,
    private val transactionDao: com.urbank.app.data.local.dao.TransactionDao? = null,
    private val database: com.urbank.app.data.local.AppDatabase? = null,
    private val loyaltyRepository: LoyaltyRepository? = null,
) : SavingsRepository {

    private val _goals = MutableStateFlow<List<SavingsGoal>>(seedGoals())
    private val _deposits = MutableStateFlow<List<TermDeposit>>(seedDeposits())

    override fun observeSavingsGoals(userId: Long): Flow<List<SavingsGoal>> {
        if (savingsDao != null) {
            return savingsDao.observeGoalsByUserId(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return _goals.map { list -> list.filter { it.userId == userId } }
    }

    override fun observeTermDeposits(userId: Long): Flow<List<TermDeposit>> {
        if (savingsDao != null) {
            return savingsDao.observeDepositsByUserId(userId).map { list -> list.map { it.toDomainModel() } }
        }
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
        if (savingsDao != null) {
            savingsDao.upsertGoal(com.urbank.app.data.local.entity.SavingsGoalEntity.fromDomainModel(goal))
        } else {
            _goals.update { listOf(goal) + it }
        }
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
        val goal = if (savingsDao != null) {
            savingsDao.getGoalById(goalId)?.toDomainModel()
        } else {
            _goals.value.firstOrNull { it.id == goalId }
        } ?: return Result.failure(DomainError.NotFound("Không tìm thấy mục tiêu tiết kiệm"))

        if (database != null && savingsDao != null && transactionDao != null) {
            val sourceAccount = database.accountDao().getById(sourceAccountId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản nguồn"))
            if (sourceAccount.balance < amount) {
                return Result.failure(DomainError.InsufficientFunds("Số dư khả dụng không đủ để trích nạp"))
            }
            var debited = false
            database.runInTransactionSuspend {
                val rows = database.accountDao().conditionalDebit(sourceAccountId, amount)
                if (rows > 0) {
                    debited = true
                    transactionDao.insert(
                        com.urbank.app.data.local.entity.TransactionEntity(
                            fromAccountId = sourceAccountId,
                            toAccountId = null,
                            amount = amount,
                            type = com.urbank.app.domain.model.TransactionType.WITHDRAWAL,
                            status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                            note = "Nạp tiết kiệm mục tiêu: ${goal.name}",
                            idempotencyKey = "sav_goal_${goalId}_${java.util.UUID.randomUUID()}",
                        ),
                    )
                    savingsDao.upsertGoal(
                        com.urbank.app.data.local.entity.SavingsGoalEntity.fromDomainModel(
                            goal.copy(currentAmount = goal.currentAmount + amount),
                        ),
                    )
                }
            }
            if (!debited) {
                return Result.failure(DomainError.InsufficientFunds("Số dư khả dụng không đủ để trích nạp"))
            }
        } else {
            val sourceAccount = accountRepository.getAccountById(sourceAccountId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản nguồn"))

            if (sourceAccount.balance < amount) {
                return Result.failure(DomainError.InsufficientFunds("Số dư khả dụng không đủ để trích nạp"))
            }

            accountRepository.updateAccount(sourceAccount.copy(balance = sourceAccount.balance - amount))
            if (savingsDao != null) {
                savingsDao.upsertGoal(
                    com.urbank.app.data.local.entity.SavingsGoalEntity.fromDomainModel(
                        goal.copy(currentAmount = goal.currentAmount + amount),
                    ),
                )
            } else {
                _goals.update { list ->
                    list.map {
                        if (it.id == goalId) it.copy(currentAmount = it.currentAmount + amount) else it
                    }
                }
            }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = goal.userId,
                title = "Tích lũy Heo đất",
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
        val goal = if (savingsDao != null) {
            savingsDao.getGoalById(goalId)?.toDomainModel()
        } else {
            _goals.value.firstOrNull { it.id == goalId }
        } ?: return Result.failure(DomainError.NotFound("Không tìm thấy mục tiêu tiết kiệm"))

        if (goal.currentAmount < amount) {
            return Result.failure(DomainError.InsufficientFunds("Số tiền trong mục tiêu không đủ để rút"))
        }

        val destAccount = accountRepository.getAccountById(destAccountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản đích"))

        if (database != null && savingsDao != null && transactionDao != null) {
            database.runInTransactionSuspend {
                database.accountDao().credit(destAccountId, amount)
                transactionDao.insert(
                    com.urbank.app.data.local.entity.TransactionEntity(
                        fromAccountId = null,
                        toAccountId = destAccountId,
                        amount = amount,
                        type = com.urbank.app.domain.model.TransactionType.DEPOSIT,
                        status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                        note = "Rút tiết kiệm mục tiêu: ${goal.name}",
                        idempotencyKey = "savw_goal_${goalId}_${java.util.UUID.randomUUID()}",
                    ),
                )
                savingsDao.upsertGoal(
                    com.urbank.app.data.local.entity.SavingsGoalEntity.fromDomainModel(
                        goal.copy(currentAmount = goal.currentAmount - amount),
                    ),
                )
            }
        } else {
            accountRepository.updateAccount(destAccount.copy(balance = destAccount.balance + amount))
            if (savingsDao != null) {
                savingsDao.upsertGoal(
                    com.urbank.app.data.local.entity.SavingsGoalEntity.fromDomainModel(
                        goal.copy(currentAmount = goal.currentAmount - amount),
                    ),
                )
            } else {
                _goals.update { list ->
                    list.map {
                        if (it.id == goalId) it.copy(currentAmount = it.currentAmount - amount) else it
                    }
                }
            }
        }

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
        if (savingsDao != null) {
            savingsDao.deleteGoalById(goalId)
            return Result.success(Unit)
        }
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

        val baseRate = when (termMonths) {
            1 -> 4.0
            3 -> 4.6
            6 -> 5.6
            12 -> 6.5
            18 -> 6.8
            else -> 5.0
        }
        val tierBonus = when (loyaltyRepository?.observeProfile(userId)?.firstOrNull()?.tier) {
            LoyaltyTier.GOLD -> 0.2
            LoyaltyTier.DIAMOND -> 0.5
            else -> 0.0
        }
        val rate = baseRate + tierBonus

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

        if (database != null && savingsDao != null && transactionDao != null) {
            var debited = false
            database.runInTransactionSuspend {
                val rows = database.accountDao().conditionalDebit(sourceAccountId, principalAmount)
                if (rows > 0) {
                    debited = true
                    transactionDao.insert(
                        com.urbank.app.data.local.entity.TransactionEntity(
                            fromAccountId = sourceAccountId,
                            toAccountId = null,
                            amount = principalAmount,
                            type = com.urbank.app.domain.model.TransactionType.WITHDRAWAL,
                            status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                            note = "Mở Sổ tiết kiệm $depositNumber ($termMonths tháng)",
                            idempotencyKey = "td_open_${deposit.id}",
                        ),
                    )
                    savingsDao.upsertDeposit(com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(deposit))
                }
            }
            if (!debited) {
                return Result.failure(DomainError.InsufficientFunds("Số dư tài khoản không đủ để mở sổ tiết kiệm"))
            }
        } else {
            accountRepository.updateAccount(sourceAccount.copy(balance = sourceAccount.balance - principalAmount))
            if (savingsDao != null) {
                savingsDao.upsertDeposit(com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(deposit))
            } else {
                _deposits.update { listOf(deposit) + it }
            }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Mở Sổ tiết kiệm Online",
                message = "Mở thành công sổ $depositNumber ($termMonths tháng, ${rate}%/năm) số tiền ${CurrencyFormatter.formatVnd(principalAmount)}",
                amountChange = -principalAmount,
                type = NotificationType.BALANCE_FLUCTUATION,
            )
        )
        val basePoints = (principalAmount / 10_000L).toInt().coerceIn(5, 500)
        loyaltyRepository?.earnPoints(userId, basePoints, "Mở sổ tiết kiệm trực tuyến $depositNumber")

        return Result.success(deposit)
    }

    override suspend fun settleTermDeposit(
        depositId: String,
        destAccountId: Long,
    ): Result<Unit> {
        val deposit = if (savingsDao != null) {
            savingsDao.getDepositById(depositId)?.toDomainModel()
        } else {
            _deposits.value.firstOrNull { it.id == depositId }
        } ?: return Result.failure(DomainError.NotFound("Không tìm thấy sổ tiết kiệm"))

        if (deposit.status != TermDepositStatus.ACTIVE) {
            return Result.failure(DomainError.InvalidData("Sổ tiết kiệm đã được tất toán trước đó"))
        }

        val destAccount = accountRepository.getAccountById(destAccountId)
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản đích"))

        val now = System.currentTimeMillis()
        val isEarlySettlement = now < deposit.maturityDate
        val interestAmount = if (isEarlySettlement) {
            val elapsedDays = ((now - deposit.startDate) / 86_400_000L).coerceAtLeast(1L)
            (deposit.principalAmount * 0.002 * elapsedDays / 365.0).toLong()
        } else {
            deposit.projectedInterestAtMaturity
        }
        val payout = deposit.principalAmount + interestAmount

        if (database != null && savingsDao != null && transactionDao != null) {
            database.runInTransactionSuspend {
                database.accountDao().credit(destAccountId, payout)
                transactionDao.insert(
                    com.urbank.app.data.local.entity.TransactionEntity(
                        fromAccountId = null,
                        toAccountId = destAccountId,
                        amount = payout,
                        type = com.urbank.app.domain.model.TransactionType.DEPOSIT,
                        status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                        note = if (isEarlySettlement) {
                            "Tất toán trước hạn sổ ${deposit.depositNumber}"
                        } else {
                            "Tất toán Sổ tiết kiệm ${deposit.depositNumber}"
                        },
                        idempotencyKey = "td_settle_${deposit.id}",
                    ),
                )
                savingsDao.upsertDeposit(
                    com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(
                        deposit.copy(status = TermDepositStatus.SETTLED),
                    ),
                )
            }
        } else {
            accountRepository.updateAccount(destAccount.copy(balance = destAccount.balance + payout))
            if (savingsDao != null) {
                savingsDao.upsertDeposit(
                    com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(
                        deposit.copy(status = TermDepositStatus.SETTLED),
                    ),
                )
            } else {
                _deposits.update { list ->
                    list.map {
                        if (it.id == depositId) it.copy(status = TermDepositStatus.SETTLED) else it
                    }
                }
            }
        }

        val notifMessage = if (isEarlySettlement) {
            "Tất toán trước hạn sổ ${deposit.depositNumber}: nhận gốc ${CurrencyFormatter.formatVnd(deposit.principalAmount)} và lãi không kỳ hạn 0,2%/năm (${CurrencyFormatter.formatVnd(interestAmount)}) vào tài khoản ${destAccount.accountNumber}"
        } else {
            "Tất toán sổ ${deposit.depositNumber}: nhận gốc ${CurrencyFormatter.formatVnd(deposit.principalAmount)} và lãi ${CurrencyFormatter.formatVnd(interestAmount)} vào tài khoản ${destAccount.accountNumber}"
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = deposit.userId,
                title = "Tất toán sổ tiết kiệm",
                message = notifMessage,
                amountChange = payout,
                type = NotificationType.BALANCE_FLUCTUATION,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun processMaturedTermDeposits(userId: Long): Int {
        val now = System.currentTimeMillis()
        val list = if (savingsDao != null) {
            savingsDao.observeDepositsByUserId(userId).firstOrNull()?.map { it.toDomainModel() }.orEmpty()
        } else {
            _deposits.value.filter { it.userId == userId }
        }
        val matured = list.filter { it.status == TermDepositStatus.ACTIVE && it.maturityDate <= now }
        if (matured.isEmpty()) return 0

        val fallbackChecking = accountRepository.getAccountsByUserIdSync(userId)
            .firstOrNull { it.accountType == com.urbank.app.domain.model.AccountType.CHECKING && it.status == "ACTIVE" }
        var processed = 0
        for (deposit in matured) {
            val destAccount = accountRepository.getAccountById(deposit.sourceAccountId) ?: fallbackChecking
            val interest = deposit.projectedInterestAtMaturity
            val nextTermMs = deposit.termMonths.toLong() * 30L * 86_400_000L
            when (deposit.rolloverOption) {
                RolloverOption.CLOSE_ON_MATURITY -> {
                    if (destAccount != null) {
                        settleTermDeposit(deposit.id, destAccount.id)
                        processed++
                    }
                }
                RolloverOption.PRINCIPAL_ONLY -> {
                    if (destAccount != null && interest > 0L) {
                        if (database != null && transactionDao != null) {
                            database.runInTransactionSuspend {
                                database.accountDao().credit(destAccount.id, interest)
                                transactionDao.insert(
                                    com.urbank.app.data.local.entity.TransactionEntity(
                                        fromAccountId = null,
                                        toAccountId = destAccount.id,
                                        amount = interest,
                                        type = com.urbank.app.domain.model.TransactionType.DEPOSIT,
                                        status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                                        note = "Trả lãi đáo hạn sổ ${deposit.depositNumber}",
                                        idempotencyKey = "td_int_${deposit.id}_${deposit.maturityDate}",
                                    ),
                                )
                            }
                        } else {
                            accountRepository.updateAccount(destAccount.copy(balance = destAccount.balance + interest))
                        }
                    }
                    val rolled = deposit.copy(
                        startDate = deposit.maturityDate,
                        maturityDate = deposit.maturityDate + nextTermMs,
                    )
                    if (savingsDao != null) {
                        savingsDao.upsertDeposit(com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(rolled))
                    } else {
                        _deposits.update { items -> items.map { if (it.id == deposit.id) rolled else it } }
                    }
                    notificationRepository.addNotification(
                        BankNotification(
                            userId = userId,
                            title = "Đáo hạn sổ tiết kiệm",
                            message = "Sổ ${deposit.depositNumber} đã chuyển tiền lãi ${CurrencyFormatter.formatVnd(interest)} về tài khoản thanh toán và tự động quay vòng tiền gốc.",
                            amountChange = interest,
                            type = NotificationType.BALANCE_FLUCTUATION,
                        ),
                    )
                    processed++
                }
                RolloverOption.PRINCIPAL_AND_INTEREST -> {
                    val newPrincipal = deposit.principalAmount + interest
                    val rolled = deposit.copy(
                        principalAmount = newPrincipal,
                        startDate = deposit.maturityDate,
                        maturityDate = deposit.maturityDate + nextTermMs,
                    )
                    if (savingsDao != null) {
                        savingsDao.upsertDeposit(com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(rolled))
                    } else {
                        _deposits.update { items -> items.map { if (it.id == deposit.id) rolled else it } }
                    }
                    notificationRepository.addNotification(
                        BankNotification(
                            userId = userId,
                            title = "Tái tục sổ tiết kiệm",
                            message = "Sổ ${deposit.depositNumber} đã nhập lãi ${CurrencyFormatter.formatVnd(interest)} vào gốc và mở kỳ hạn mới với tổng vốn ${CurrencyFormatter.formatVnd(newPrincipal)}.",
                            type = NotificationType.BALANCE_FLUCTUATION,
                        ),
                    )
                    processed++
                }
            }
        }
        return processed
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (savingsDao != null) {
            if (savingsDao.countGoalsByUserId(userId) == 0) {
                savingsDao.insertGoalsIfAbsent(
                    seedGoals()
                        .filter { it.userId == userId }
                        .map { com.urbank.app.data.local.entity.SavingsGoalEntity.fromDomainModel(it) },
                )
            }
            if (savingsDao.countDepositsByUserId(userId) == 0) {
                savingsDao.insertDepositsIfAbsent(
                    seedDeposits()
                        .filter { it.userId == userId }
                        .map { com.urbank.app.data.local.entity.TermDepositEntity.fromDomainModel(it) },
                )
            }
        }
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
                name = "Đổi iPhone 18 Pro Max",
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
