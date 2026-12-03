package com.urbank.app.data.repository

import com.urbank.app.data.local.dao.ScheduledTransferDao
import com.urbank.app.data.local.entity.ScheduledTransferEntity
import com.urbank.app.domain.model.RecurrenceFrequency
import com.urbank.app.domain.model.ScheduledTransfer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface ScheduledTransferRepository {
    fun observeScheduledTransfers(userId: Long): Flow<List<ScheduledTransfer>>
    suspend fun getScheduledTransfers(userId: Long): List<ScheduledTransfer>
    suspend fun createSchedule(userId: Long, transfer: ScheduledTransfer): Result<ScheduledTransfer>
    suspend fun updateSchedule(userId: Long, transfer: ScheduledTransfer): Result<ScheduledTransfer>
    suspend fun toggleActive(userId: Long, scheduleId: String): Result<Boolean>
    suspend fun recordExecution(userId: Long, scheduleId: String): Result<ScheduledTransfer>
    suspend fun deleteSchedule(userId: Long, scheduleId: String): Result<Unit>
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}

class DefaultScheduledTransferRepository(
    private val dao: ScheduledTransferDao? = null,
) : ScheduledTransferRepository {

    private val memoryList = MutableStateFlow(defaultSeedSchedules())

    override fun observeScheduledTransfers(userId: Long): Flow<List<ScheduledTransfer>> {
        if (dao != null) {
            return dao.observeByUserId(userId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        }
        return memoryList.asStateFlow()
    }

    override suspend fun getScheduledTransfers(userId: Long): List<ScheduledTransfer> {
        if (dao != null) {
            return dao.getByUserId(userId).map { it.toDomainModel() }
        }
        return memoryList.value
    }

    override suspend fun createSchedule(
        userId: Long,
        transfer: ScheduledTransfer,
    ): Result<ScheduledTransfer> {
        if (dao != null) {
            dao.upsert(ScheduledTransferEntity.fromDomainModel(userId, transfer))
        } else {
            memoryList.update { listOf(transfer) + it }
        }
        return Result.success(transfer)
    }

    override suspend fun updateSchedule(
        userId: Long,
        transfer: ScheduledTransfer,
    ): Result<ScheduledTransfer> {
        if (dao != null) {
            dao.upsert(ScheduledTransferEntity.fromDomainModel(userId, transfer))
        } else {
            memoryList.update { list ->
                list.map { if (it.id == transfer.id) transfer else it }
            }
        }
        return Result.success(transfer)
    }

    override suspend fun toggleActive(userId: Long, scheduleId: String): Result<Boolean> {
        if (dao != null) {
            val entity = dao.getById(scheduleId)
                ?: return Result.failure(NoSuchElementException("Không tìm thấy lịch chuyển định kỳ"))
            val updated = entity.copy(isActive = !entity.isActive)
            dao.upsert(updated)
            return Result.success(updated.isActive)
        }
        var newState = false
        memoryList.update { list ->
            list.map {
                if (it.id == scheduleId) {
                    newState = !it.isActive
                    it.copy(isActive = newState)
                } else it
            }
        }
        return Result.success(newState)
    }

    private fun computeNextRunDate(currentLabel: String, frequency: RecurrenceFrequency): String {
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        val cal = java.util.Calendar.getInstance()
        runCatching {
            val parsed = sdf.parse(currentLabel)
            if (parsed != null) cal.time = parsed
        }
        when (frequency) {
            RecurrenceFrequency.ONCE -> Unit
            RecurrenceFrequency.DAILY -> cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            RecurrenceFrequency.WEEKLY -> cal.add(java.util.Calendar.DAY_OF_YEAR, 7)
            RecurrenceFrequency.MONTHLY -> cal.add(java.util.Calendar.MONTH, 1)
            RecurrenceFrequency.QUARTERLY -> cal.add(java.util.Calendar.MONTH, 3)
            RecurrenceFrequency.YEARLY -> cal.add(java.util.Calendar.YEAR, 1)
        }
        return sdf.format(cal.time)
    }

    override suspend fun recordExecution(
        userId: Long,
        scheduleId: String,
    ): Result<ScheduledTransfer> {
        if (dao != null) {
            val entity = dao.getById(scheduleId)
                ?: return Result.failure(NoSuchElementException("Không tìm thấy lịch chuyển định kỳ"))
            val domain = entity.toDomainModel()
            val updated = entity.copy(
                executionCount = entity.executionCount + 1,
                nextRunDateLabel = if (domain.frequency == RecurrenceFrequency.ONCE) "Đã hoàn tất" else computeNextRunDate(domain.nextRunDateLabel, domain.frequency),
                isActive = if (domain.frequency == RecurrenceFrequency.ONCE) false else entity.isActive,
            )
            dao.upsert(updated)
            return Result.success(updated.toDomainModel())
        }
        var result: ScheduledTransfer? = null
        memoryList.update { list ->
            list.map {
                if (it.id == scheduleId) {
                    val next = it.copy(
                        executionCount = it.executionCount + 1,
                        nextRunDateLabel = if (it.frequency == RecurrenceFrequency.ONCE) "Đã hoàn tất" else computeNextRunDate(it.nextRunDateLabel, it.frequency),
                        isActive = if (it.frequency == RecurrenceFrequency.ONCE) false else it.isActive,
                    )
                    result = next
                    next
                } else it
            }
        }
        return result?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Không tìm thấy lịch chuyển định kỳ"))
    }

    override suspend fun deleteSchedule(userId: Long, scheduleId: String): Result<Unit> {
        if (dao != null) {
            dao.deleteById(scheduleId)
        } else {
            memoryList.update { list -> list.filterNot { it.id == scheduleId } }
        }
        return Result.success(Unit)
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (dao != null && dao.countByUserId(userId) == 0) {
            dao.insertIfAbsent(
                defaultSeedSchedules().map { ScheduledTransferEntity.fromDomainModel(userId, it) },
            )
        }
    }

    companion object {
        fun defaultSeedSchedules(): List<ScheduledTransfer> = listOf(
            ScheduledTransfer(
                id = "sch-1",
                title = "Tiền thuê căn hộ Landmark 81",
                recipientName = "NGUYEN TRAN BAO",
                toAccountNumber = "1000000001",
                bankName = "UrBank Nội bộ",
                amountVnd = 8_500_000L,
                frequency = RecurrenceFrequency.MONTHLY,
                executionDayLabel = "Ngày 05 hàng tháng",
                nextRunDateLabel = "05/12/2026",
                isActive = true,
                executionCount = 6,
            ),
            ScheduledTransfer(
                id = "sch-2",
                title = "Chu cấp gia đình",
                recipientName = "LE MINH THU",
                toAccountNumber = "9704360000112233",
                bankName = "Vietcombank",
                amountVnd = 3_000_000L,
                frequency = RecurrenceFrequency.MONTHLY,
                executionDayLabel = "Ngày 15 hàng tháng",
                nextRunDateLabel = "15/12/2026",
                isActive = true,
                executionCount = 12,
            ),
            ScheduledTransfer(
                id = "sch-3",
                title = "Quỹ ăn trưa văn phòng",
                recipientName = "TRAN VAN NAM",
                toAccountNumber = "97040788881122",
                bankName = "Techcombank",
                amountVnd = 500_000L,
                frequency = RecurrenceFrequency.WEEKLY,
                executionDayLabel = "Thứ Hai hàng tuần",
                nextRunDateLabel = "01/12/2026",
                isActive = false,
                executionCount = 3,
            ),
        )
    }
}
