package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CourseEntity
import com.example.data.remote.CourseApiService
import com.example.data.repository.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState {
    object Loading : UiState
    data class Success(val courses: List<CourseEntity>) : UiState
    data class Error(val message: String) : UiState
}

class CourseViewModel(private val repository: CourseRepository) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Sorting state: true means sorted descending by publishDate, false means default database order
    private val _isSortedDesc = MutableStateFlow(false)
    val isSortedDesc: StateFlow<Boolean> = _isSortedDesc.asStateFlow()

    val coursesUiState: StateFlow<UiState> = combine(
        repository.allCourses,
        _isSortedDesc
    ) { coursesList, sorted ->
        if (coursesList.isEmpty()) {
            UiState.Loading
        } else {
            val processedList = if (sorted) {
                coursesList.sortedByDescending { it.publishDate }
            } else {
                coursesList
            }
            UiState.Success(processedList)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Loading
    )

    val favoriteCourses: StateFlow<List<CourseEntity>> = repository.favoriteCourses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            repository.refreshCourses()
            _isRefreshing.value = false
        }
    }

    fun toggleFavorite(courseId: Int, currentFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(courseId, !currentFavorite)
        }
    }

    fun toggleSortByPublishDate() {
        _isSortedDesc.value = !_isSortedDesc.value
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CourseViewModel::class.java)) {
                val db = AppDatabase.getDatabase(context)
                val apiService = CourseApiService.create()
                val repository = CourseRepository(db.courseDao(), apiService)
                return CourseViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
