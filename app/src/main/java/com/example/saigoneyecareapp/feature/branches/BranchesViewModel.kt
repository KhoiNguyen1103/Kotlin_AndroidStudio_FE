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
class BranchesViewModel @Inject constructor(
    private val repository: BranchesRepository
) : ViewModel() {

    private val _branches = MutableStateFlow<List<Branch>>(emptyList())
    val branches: StateFlow<List<Branch>> = _branches.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadBranches()
    }

    fun loadBranches() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.getBranches()
                _branches.value = result
            } catch (e: Exception) {
                // có thể thêm snackbar/error state ở đây
                _branches.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
