package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.Branch

interface BranchesRepository {
    suspend fun getBranches(): List<Branch>
    suspend fun getBranchById(id: String): Branch?
}