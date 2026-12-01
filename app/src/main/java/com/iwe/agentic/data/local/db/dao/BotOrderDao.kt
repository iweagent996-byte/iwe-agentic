package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.BotOrderEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO order #23. Dipakai Tahap 3-4 untuk menyimpan order, membaginya
 * ke pasukan bot, dan melacak progres terverifikasi.
 */
@Dao
interface BotOrderDao {
    @Query("SELECT * FROM bot_orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<BotOrderEntity>>

    @Query("SELECT * FROM bot_orders WHERE id = :id")
    suspend fun getOrderById(id: String): BotOrderEntity?

    @Query("SELECT * FROM bot_orders WHERE status = :status ORDER BY createdAt DESC")
    fun getOrdersByStatus(status: String): Flow<List<BotOrderEntity>>

    @Query("SELECT * FROM bot_orders WHERE status IN (:statuses) ORDER BY createdAt ASC")
    suspend fun getOrdersByStatusesOnce(statuses: List<String>): List<BotOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: BotOrderEntity)

    @Update
    suspend fun updateOrder(order: BotOrderEntity)

    @Query("DELETE FROM bot_orders WHERE id = :id")
    suspend fun deleteOrder(id: String)
}
