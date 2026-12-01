package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.ServiceCatalogDao
import com.iwe.agentic.data.local.db.entity.ServiceCatalogEntity
import com.iwe.agentic.domain.model.ServiceCatalogItem
import com.iwe.agentic.domain.repository.ServiceCatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceCatalogRepositoryImpl @Inject constructor(
    private val serviceCatalogDao: ServiceCatalogDao
) : ServiceCatalogRepository {

    override fun getAllServices(): Flow<List<ServiceCatalogItem>> =
        serviceCatalogDao.getAllServices().map { list -> list.map { it.toDomain() } }

    override suspend fun getServiceById(id: String): ServiceCatalogItem? =
        serviceCatalogDao.getServiceById(id)?.toDomain()

    override fun getActiveServices(): Flow<List<ServiceCatalogItem>> =
        serviceCatalogDao.getActiveServices().map { list -> list.map { it.toDomain() } }

    override suspend fun saveService(service: ServiceCatalogItem) {
        serviceCatalogDao.insertService(ServiceCatalogEntity.fromDomain(service))
    }

    override suspend fun deleteService(id: String) {
        serviceCatalogDao.deleteService(id)
    }
}
