package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.BotAccount
import kotlinx.coroutines.flow.Flow

/** Repository akun bot (Tahap 0). */
interface BotAccountRepository {
    fun getAllAccounts(): Flow<List<BotAccount>>
    suspend fun getAccountById(id: String): BotAccount?
    suspend fun getAccountByUsername(username: String): BotAccount?
    suspend fun saveAccount(account: BotAccount)
    suspend fun deleteAccount(id: String)
}
