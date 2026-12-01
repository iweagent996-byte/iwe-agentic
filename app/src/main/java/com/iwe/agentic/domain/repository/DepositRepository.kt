package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.Deposit
import kotlinx.coroutines.flow.Flow

/** Repository deposit manual #23. */
interface DepositRepository {
    fun getAllDeposits(): Flow<List<Deposit>>
    suspend fun getDepositById(id: String): Deposit?
    fun getDepositsByStatus(status: String): Flow<List<Deposit>>
    suspend fun saveDeposit(deposit: Deposit)
}
