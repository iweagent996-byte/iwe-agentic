package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.BotOrderEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO order (fondasi #23). Dipakai Tahap 0-1 hanya untuk
 * menyimpan order manual iwe; pembagian order ke pasukan bot
 * dan API dashboard adalah Tahap 3-4.
 */
@Dao
interface BotOrderDao {
    @Query("SELECT * FROM bot_orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<BotOrderEntity>>

    @Query("SELECT * FROM bot_orders WHERE id = :id")
    suspend fun getOrderById(id: String): BotOrderEntity?

    @Query("SELECT * FROM bot_orders WHERE status = :status ORDER BY createdAt DESC")
    fun getOrdersByStatus(status: String): Flow<List<BotOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: BotOrderEntity)

    @Update
    suspend fun updateOrder(order: BotOrderEntity)
}
