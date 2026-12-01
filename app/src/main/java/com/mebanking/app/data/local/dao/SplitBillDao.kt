package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mebanking.app.data.local.entity.SplitBillGroupEntity
import com.mebanking.app.data.local.entity.SplitBillGroupWithParticipants
import com.mebanking.app.data.local.entity.SplitParticipantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitBillDao {

    @Transaction
    @Query("SELECT * FROM split_bill_groups WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeGroupsWithParticipants(userId: Long): Flow<List<SplitBillGroupWithParticipants>>

    @Transaction
    @Query("SELECT * FROM split_bill_groups WHERE id = :groupId LIMIT 1")
    suspend fun getGroupWithParticipants(groupId: String): SplitBillGroupWithParticipants?

    @Query("SELECT COUNT(*) FROM split_bill_groups WHERE user_id = :userId")
    suspend fun countGroupsByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: SplitBillGroupEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGroupIfAbsent(group: SplitBillGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParticipants(participants: List<SplitParticipantEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertParticipantsIfAbsent(participants: List<SplitParticipantEntity>)

    @Query("UPDATE split_participants SET is_paid = :isPaid WHERE group_id = :groupId AND id = :participantId")
    suspend fun markParticipantPaid(groupId: String, participantId: String, isPaid: Boolean): Int

    @Query("DELETE FROM split_bill_groups WHERE id = :groupId")
    suspend fun deleteGroupById(groupId: String): Int

    @Transaction
    suspend fun upsertGroupWithParticipants(
        group: SplitBillGroupEntity,
        participants: List<SplitParticipantEntity>,
    ) {
        upsertGroup(group)
        upsertParticipants(participants)
    }

    @Transaction
    suspend fun seedGroupWithParticipantsIfAbsent(
        group: SplitBillGroupEntity,
        participants: List<SplitParticipantEntity>,
    ) {
        insertGroupIfAbsent(group)
        insertParticipantsIfAbsent(participants)
    }
}
