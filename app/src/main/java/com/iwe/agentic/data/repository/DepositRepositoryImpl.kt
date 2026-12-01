package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.DepositDao
import com.iwe.agentic.data.local.db.entity.DepositEntity
import com.iwe.agentic.domain.model.Deposit
import com.iwe.agentic.domain.repository.DepositRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DepositRepositoryImpl @Inject constructor(
    private val depositDao: DepositDao
) : DepositRepository {

    override fun getAllDeposits(): Flow<List<Deposit>> =
        depositDao.getAllDeposits().map { list -> list.map { it.toDomain() } }

    override suspend fun getDepositById(id: String): Deposit? =
        depositDao.getDepositById(id)?.toDomain()

    override fun getDepositsByStatus(status: String): Flow<List<Deposit>> =
        depositDao.getDepositsByStatus(status).map { list -> list.map { it.toDomain() } }

    override suspend fun saveDeposit(deposit: Deposit) {
        depositDao.insertDeposit(DepositEntity.fromDomain(deposit))
    }
}
