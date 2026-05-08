package com.rom.chamaup.data.local.dao

import androidx.room.*
import com.rom.chamaup.data.local.entity.Contribution
import kotlinx.coroutines.flow.Flow

@Dao
interface ContributionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: Contribution): Long

    @Update
    suspend fun updateContribution(contribution: Contribution): Int

    @Query("SELECT * FROM contributions WHERE chamaId = :chamaId")
    fun getContributionsByChama(chamaId: Int): Flow<List<Contribution>>

    @Query("SELECT SUM(amount) FROM contributions WHERE chamaId = :chamaId AND paid = 1")
    fun getTotalPaidByChama(chamaId: Int): Flow<Double?>

    @Query("SELECT SUM(amount) FROM contributions WHERE chamaId = :chamaId AND paid = 0")
    fun getTotalUnpaidByChama(chamaId: Int): Flow<Double?>

    @Query("SELECT * FROM contributions")
    fun getAllContributions(): Flow<List<Contribution>>

    @Query("SELECT SUM(amount) FROM contributions WHERE paid = 1")
    fun getTotalPaidContributions(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM contributions WHERE paid = 0")
    fun getTotalUnpaidContributions(): Flow<Double?>

    @Query("SELECT * FROM contributions WHERE memberId = :memberId")
    fun getContributionsByMember(memberId: Int): Flow<List<Contribution>>
}
