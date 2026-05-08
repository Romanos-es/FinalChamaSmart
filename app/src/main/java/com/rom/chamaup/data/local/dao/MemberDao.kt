package com.rom.chamaup.data.local.dao

import androidx.room.*
import com.rom.chamaup.data.local.entity.Member
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Query("SELECT * FROM members WHERE chamaId = :chamaId")
    fun getMembersByChama(chamaId: Int): Flow<List<Member>>

    @Query("SELECT COUNT(*) FROM members WHERE chamaId = :chamaId")
    fun getMemberCountByChama(chamaId: Int): Flow<Int>

    @Query("SELECT * FROM members")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT COUNT(*) FROM members")
    fun getMemberCount(): Flow<Int>
}
