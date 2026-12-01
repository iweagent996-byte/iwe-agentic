package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.BotAccountDao
import com.iwe.agentic.data.local.db.entity.BotAccountEntity
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.repository.BotAccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BotAccountRepositoryImpl @Inject constructor(
    private val botAccountDao: BotAccountDao
) : BotAccountRepository {

    override fun getAllAccounts(): Flow<List<BotAccount>> =
        botAccountDao.getAllAccounts().map { list -> list.map { it.toDomain() } }

    override suspend fun getAccountById(id: String): BotAccount? =
        botAccountDao.getAccountById(id)?.toDomain()

    override suspend fun getAccountByUsername(username: String): BotAccount? =
        botAccountDao.getAccountByUsername(username)?.toDomain()

    override suspend fun saveAccount(account: BotAccount) {
        botAccountDao.insertAccount(BotAccountEntity.fromDomain(account))
    }

    override suspend fun deleteAccount(id: String) {
        botAccountDao.deleteAccount(id)
    }
}
