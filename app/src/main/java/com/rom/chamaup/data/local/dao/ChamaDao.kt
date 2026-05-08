package com.rom.chamaup.data.local.dao

import androidx.room.*
import com.rom.chamaup.data.local.entity.Chama
import kotlinx.coroutines.flow.Flow

@Dao
interface ChamaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChama(chama: Chama): Long

    @Query("SELECT * FROM chamas")
    fun getAllChamas(): Flow<List<Chama>>

    @Query("SELECT * FROM chamas WHERE adminId = :adminId")
    fun getChamasByAdmin(adminId: Int): Flow<List<Chama>>

    @Query("SELECT * FROM chamas WHERE id = :chamaId")
    suspend fun getChamaById(chamaId: Int): Chama?

    @Delete
    suspend fun deleteChama(chama: Chama)

    @Query("""
        SELECT DISTINCT c.* FROM chamas c
        INNER JOIN members m ON c.id = m.chamaId
        WHERE m.userId = :userId
    """)
    fun getChamasForMember(userId: Int): Flow<List<Chama>>
}
