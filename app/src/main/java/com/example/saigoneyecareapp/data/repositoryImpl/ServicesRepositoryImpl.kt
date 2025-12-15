package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.ServicesApi
import com.example.saigoneyecareapp.domain.model.Service
import com.example.saigoneyecareapp.domain.repository.ServicesRepository
import javax.inject.Inject

class ServicesRepositoryImpl @Inject constructor(
    private val api: ServicesApi
) : ServicesRepository {

    // Lấy danh sách tất cả dịch vụ
    override suspend fun getServices(): List<Service> {
        return try {
            api.getServices()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Lấy chi tiết dịch vụ theo ID
    override suspend fun getServiceById(id: String): Service? {
        return try {
            api.getService(id)  // Gọi endpoint /services/{id}
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
//class ServicesRepositoryImpl @Inject constructor(
//    private val api: ServicesApi
//) : ServicesRepository {   // <- phải implement đúng interface
//    override suspend fun getServices(): List<Service> = api.getServices()
//    override suspend fun getServiceById(id: String): Service? = api.getService(id)
//}

