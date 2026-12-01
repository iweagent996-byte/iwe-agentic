package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.DepositEntity
import kotlinx.coroutines.flow.Flow

/** DAO deposit manual #23 (tanpa payment gateway). */
@Dao
interface DepositDao {
    @Query("SELECT * FROM deposits ORDER BY createdAt DESC")
    fun getAllDeposits(): Flow<List<DepositEntity>>

    @Query("SELECT * FROM deposits WHERE id = :id")
    suspend fun getDepositById(id: String): DepositEntity?

    @Query("SELECT * FROM deposits WHERE status = :status ORDER BY createdAt DESC")
    fun getDepositsByStatus(status: String): Flow<List<DepositEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeposit(deposit: DepositEntity)

    @Update
    suspend fun updateDeposit(deposit: DepositEntity)
}
