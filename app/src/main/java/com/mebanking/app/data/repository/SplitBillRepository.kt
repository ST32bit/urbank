package com.mebanking.app.data.repository

import com.mebanking.app.data.local.dao.SplitBillDao
import com.mebanking.app.data.local.entity.SplitBillGroupEntity
import com.mebanking.app.data.local.entity.SplitParticipantEntity
import com.mebanking.app.domain.model.SplitBillGroup
import com.mebanking.app.domain.model.SplitMode
import com.mebanking.app.domain.model.SplitParticipant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface SplitBillRepository {
    fun observeSplitBills(userId: Long): Flow<List<SplitBillGroup>>
    suspend fun createSplitBill(userId: Long, group: SplitBillGroup): Result<SplitBillGroup>
    suspend fun toggleParticipantPaid(groupId: String, participantId: String): Result<Boolean>
    suspend fun deleteSplitBill(groupId: String): Result<Unit>
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}

class DefaultSplitBillRepository(
    private val dao: SplitBillDao? = null,
) : SplitBillRepository {

    private val memoryBills = MutableStateFlow(defaultSeedBills())

    override fun observeSplitBills(userId: Long): Flow<List<SplitBillGroup>> {
        if (dao != null) {
            return dao.observeGroupsWithParticipants(userId).map { list ->
                list.map { it.toDomainModel() }
            }
        }
        return memoryBills.asStateFlow()
    }

    override suspend fun createSplitBill(
        userId: Long,
        group: SplitBillGroup,
    ): Result<SplitBillGroup> {
        if (dao != null) {
            val groupEntity = SplitBillGroupEntity(
                id = group.id,
                userId = userId,
                title = group.title,
                totalAmountVnd = group.totalAmountVnd,
                createdAt = group.createdAt,
                splitMode = group.splitMode.name,
            )
            val participantEntities = group.participants.map {
                SplitParticipantEntity.fromDomainModel(group.id, it)
            }
            dao.upsertGroupWithParticipants(groupEntity, participantEntities)
        } else {
            memoryBills.update { listOf(group) + it }
        }
        return Result.success(group)
    }

    override suspend fun toggleParticipantPaid(
        groupId: String,
        participantId: String,
    ): Result<Boolean> {
        if (dao != null) {
            val existing = dao.getGroupWithParticipants(groupId)
                ?: return Result.failure(NoSuchElementException("Không tìm thấy nhóm chia tiền"))
            val target = existing.participants.firstOrNull { it.id == participantId }
                ?: return Result.failure(NoSuchElementException("Không tìm thấy thành viên"))
            val nextPaid = !target.isPaid
            dao.markParticipantPaid(groupId, participantId, nextPaid)
            return Result.success(nextPaid)
        }
        var nextPaid = false
        memoryBills.update { bills ->
            bills.map { bill ->
                if (bill.id == groupId) {
                    bill.copy(
                        participants = bill.participants.map { p ->
                            if (p.id == participantId) {
                                nextPaid = !p.isPaid
                                p.copy(isPaid = nextPaid)
                            } else p
                        },
                    )
                } else bill
            }
        }
        return Result.success(nextPaid)
    }

    override suspend fun deleteSplitBill(groupId: String): Result<Unit> {
        if (dao != null) {
            dao.deleteGroupById(groupId)
        } else {
            memoryBills.update { bills -> bills.filterNot { it.id == groupId } }
        }
        return Result.success(Unit)
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (dao != null && dao.countGroupsByUserId(userId) == 0) {
            for (group in defaultSeedBills()) {
                val groupEntity = SplitBillGroupEntity(
                    id = group.id,
                    userId = userId,
                    title = group.title,
                    totalAmountVnd = group.totalAmountVnd,
                    createdAt = group.createdAt,
                    splitMode = group.splitMode.name,
                )
                val partEntities = group.participants.map {
                    SplitParticipantEntity.fromDomainModel(group.id, it)
                }
                dao.seedGroupWithParticipantsIfAbsent(groupEntity, partEntities)
            }
        }
    }

    companion object {
        fun defaultSeedBills(): List<SplitBillGroup> {
            val now = System.currentTimeMillis()
            return listOf(
                SplitBillGroup(
                    id = "sb-1",
                    title = "Lẩu Haidilao cuối tuần Q.1",
                    totalAmountVnd = 1_600_000L,
                    createdAt = now - 3_600_000L * 5,
                    splitMode = SplitMode.EQUAL,
                    participants = listOf(
                        SplitParticipant(
                            id = "p-self-1",
                            name = "Bạn (Phạm Minh Quân)",
                            avatarEmoji = "🧑",
                            amountVnd = 400_000L,
                            isPaid = true,
                            isCurrentUser = true,
                        ),
                        SplitParticipant(
                            id = "p-2",
                            name = "Nguyễn Lan Anh",
                            accountNumber = "1000000002",
                            avatarEmoji = "👩",
                            amountVnd = 400_000L,
                            isPaid = true,
                        ),
                        SplitParticipant(
                            id = "p-3",
                            name = "Trần Hoàng Nam",
                            accountNumber = "97040788881122",
                            avatarEmoji = "👨",
                            amountVnd = 400_000L,
                            isPaid = false,
                        ),
                        SplitParticipant(
                            id = "p-4",
                            name = "Lê Minh Thư",
                            accountNumber = "9704360000112233",
                            avatarEmoji = "👧",
                            amountVnd = 400_000L,
                            isPaid = false,
                        ),
                    ),
                ),
            )
        }
    }
}
