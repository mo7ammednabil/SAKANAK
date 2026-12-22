package com.example.sakanak.feature.student.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.update

class FavoritesViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Property>>(emptyList())
    val favorites: StateFlow<List<Property>> = _favorites.asStateFlow()

    init {
        viewModelScope.launch {
            studentRepository.getSavedFavorites().collect { list ->
                _favorites.value = list
            }
        }
    }

    fun toggleFavorite(propertyId: String) {
        _favorites.update { list ->
            list.map { if (it.id == propertyId) it.copy(isFavorite = !it.isFavorite) else it }
        }
        viewModelScope.launch {
            studentRepository.toggleFavorite(propertyId)
        }
    }
}

