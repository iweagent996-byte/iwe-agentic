package com.iwe.agentic.data.repository

import com.iwe.agentic.domain.Business
import com.iwe.agentic.domain.repository.BusinessRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementasi dummy BusinessRepository
 * TODO: Ganti dengan Room database implementation
 */
@Singleton
class BusinessRepositoryImpl @Inject constructor() : BusinessRepository {

    // Data dummy sementara
    private val businesses = mutableListOf<Business>()

    override suspend fun getAllBusinesses(): List<Business> {
        return businesses.toList()
    }

    override suspend fun getBusinessById(id: Int): Business? {
        return businesses.find { it.id == id }
    }

    override suspend fun insertBusiness(business: Business) {
        businesses.add(business)
    }

    override suspend fun deleteBusiness(id: Int) {
        businesses.removeAll { it.id == id }
    }

    override suspend fun updateBusiness(business: Business) {
        val index = businesses.indexOfFirst { it.id == business.id }
        if (index != -1) {
            businesses[index] = business
        }
    }
}