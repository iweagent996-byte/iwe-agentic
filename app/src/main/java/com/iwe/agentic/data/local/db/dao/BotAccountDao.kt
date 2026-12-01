package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.BotAccountEntity
import kotlinx.coroutines.flow.Flow

/** DAO akun bot (Tahap 0). */
@Dao
interface BotAccountDao {
    @Query("SELECT * FROM bot_accounts ORDER BY createdAt ASC")
    fun getAllAccounts(): Flow<List<BotAccountEntity>>

    @Query("SELECT * FROM bot_accounts WHERE id = :id")
    suspend fun getAccountById(id: String): BotAccountEntity?

    @Query("SELECT * FROM bot_accounts WHERE username = :username LIMIT 1")
    suspend fun getAccountByUsername(username: String): BotAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: BotAccountEntity)

    @Update
    suspend fun updateAccount(account: BotAccountEntity)

    @Query("DELETE FROM bot_accounts WHERE id = :id")
    suspend fun deleteAccount(id: String)
}
