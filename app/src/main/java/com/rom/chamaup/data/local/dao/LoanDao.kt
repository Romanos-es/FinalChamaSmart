package com.rom.chamaup.data.local.dao

import androidx.room.*
import com.rom.chamaup.data.local.entity.Loan
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoan(loan: Loan): Long

    @Update
    suspend fun updateLoan(loan: Loan): Int

    @Query("SELECT * FROM loans WHERE chamaId = :chamaId")
    fun getLoansByChama(chamaId: Int): Flow<List<Loan>>

    @Query("SELECT * FROM loans")
    fun getAllLoans(): Flow<List<Loan>>

    @Query("SELECT * FROM loans WHERE memberId = :memberId")
    fun getLoansByMember(memberId: Int): Flow<List<Loan>>
}
