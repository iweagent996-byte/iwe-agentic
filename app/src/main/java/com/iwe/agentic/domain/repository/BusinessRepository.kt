package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.Business

/**
 * Repository interface untuk Business
 */
interface BusinessRepository {
    suspend fun getAllBusinesses(): List<Business>
    suspend fun getBusinessById(id: Int): Business?
    suspend fun insertBusiness(business: Business)
    suspend fun deleteBusiness(id: Int)
    suspend fun updateBusiness(business: Business)
}