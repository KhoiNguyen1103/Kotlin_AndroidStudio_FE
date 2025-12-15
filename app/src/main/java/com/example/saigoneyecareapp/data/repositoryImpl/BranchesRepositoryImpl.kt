package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.BranchesApi
import com.example.saigoneyecareapp.domain.model.Branch
import com.example.saigoneyecareapp.domain.repository.BranchesRepository
import javax.inject.Inject

// Repository implementation cho Branches, chịu trách nhiệm giao tiếp trực tiếp với API
class BranchesRepositoryImpl @Inject constructor(
    private val api: BranchesApi
) : BranchesRepository {

    // Lấy danh sách tất cả chi nhánh
    override suspend fun getBranches(): List<Branch> {
        return try {
            api.getBranches()
        } catch (e: Exception) {
            // Xử lý lỗi, có thể log hoặc throw lên ViewModel
            emptyList()
        }
    }

    // Lấy chi tiết chi nhánh theo ID
    override suspend fun getBranchById(id: String): Branch? {
        return try {
            api.getBranch(id)
        } catch (e: Exception) {
            null
        }
    }

}