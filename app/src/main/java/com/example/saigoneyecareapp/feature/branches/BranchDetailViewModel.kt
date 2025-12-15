package com.example.saigoneyecareapp.feature.branches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.Branch
import com.example.saigoneyecareapp.domain.repository.BranchesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BranchDetailViewModel @Inject constructor(
    private val repository: BranchesRepository
) : ViewModel() {

    private val _branch = MutableStateFlow<Branch?>(null)
    val branch: StateFlow<Branch?> = _branch.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadBranch(branchId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.getBranchById(branchId)
                _branch.value = result
            } catch (e: Exception) {
                _branch.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }
}
