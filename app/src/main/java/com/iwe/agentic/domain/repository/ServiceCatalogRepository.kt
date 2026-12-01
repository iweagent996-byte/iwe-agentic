package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.ServiceCatalogItem
import kotlinx.coroutines.flow.Flow

/** Repository katalog layanan #23. */
interface ServiceCatalogRepository {
    fun getAllServices(): Flow<List<ServiceCatalogItem>>
    suspend fun getServiceById(id: String): ServiceCatalogItem?
    fun getActiveServices(): Flow<List<ServiceCatalogItem>>
    suspend fun saveService(service: ServiceCatalogItem)
    suspend fun deleteService(id: String)
}
