package com.example.sakanak.feature.student.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommunityViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("All Groups")
    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    init {
        loadGroups()
    }

    private fun loadGroups() {
        viewModelScope.launch {
            combine(
                studentRepository.getRoommateGroups(),
                _searchQuery,
                _selectedFilter,
                studentRepository.getCommunityError()
            ) { list, query, filter, error ->
                val filtered = list.filter { group ->
                    val matchesFilter = filter == "All Groups" ||
                        group.university.contains(filter, ignoreCase = true)
                    val matchesQuery = query.isBlank() ||
                        group.title.contains(query, ignoreCase = true) ||
                        group.area.contains(query, ignoreCase = true) ||
                        group.university.contains(query, ignoreCase = true) ||
                        group.description.contains(query, ignoreCase = true)
                    matchesFilter && matchesQuery
                }
                filtered to error
            }.collect { (filtered, error) ->
                _uiState.update {
                    it.copy(
                        groups = filtered,
                        searchQuery = _searchQuery.value,
                        selectedFilter = _selectedFilter.value,
                        errorMessage = error
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun toggleCreateDialog(visible: Boolean) {
        _uiState.update { it.copy(isCreateDialogVisible = visible, errorMessage = null) }
    }

    fun createGroup(
        title: String,
        university: String,
        area: String,
        description: String,
        priceText: String,
        maxMembersText: String
    ) {
        val trimmedTitle = title.trim()
        val trimmedArea = area.trim()
        val price = priceText.toIntOrNull() ?: 0
        val maxMembers = maxMembersText.toIntOrNull() ?: 0
        val error = when {
            trimmedTitle.length < 4 -> "Group name is too short"
            university.isBlank() -> "Choose a university"
            trimmedArea.length < 2 -> "Area is required"
            price < 300 -> "Enter a valid rent"
            maxMembers !in 2..8 -> "Members: 2–8"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        viewModelScope.launch {
            val result = studentRepository.createRoommateGroup(
                title = trimmedTitle,
                area = trimmedArea,
                university = university,
                priceEgp = price,
                description = description.trim(),
                maxMembers = maxMembers
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isCreateDialogVisible = false,
                        actionMessage = "Group \"$title\" created."
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to create group") }
            }
        }
    }

    fun joinGroup(groupId: String, groupTitle: String) {
        viewModelScope.launch {
            val result = studentRepository.joinRoommateGroup(groupId)
            result.onSuccess {
                _uiState.update { it.copy(actionMessage = "Joined \"$groupTitle\".") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Unable to join group") }
            }
        }
    }

        fun leaveGroup(groupId: String, groupTitle: String) {
            viewModelScope.launch {
                val result = studentRepository.leaveRoommateGroup(groupId)
                result.onSuccess {
                    _uiState.update { it.copy(actionMessage = "Left \"$groupTitle\".") }
                }.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Unable to leave group") }
                }
            }
        }

        fun acceptRequest(groupId: String, userId: String, userName: String) {
            viewModelScope.launch {
                val result = studentRepository.acceptRoommateRequest(groupId, userId)
                result.onSuccess {
                    _uiState.update { it.copy(actionMessage = "$userName accepted.") }
                }.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Unable to accept request") }
                }
            }
        }

        fun declineRequest(groupId: String, userId: String, userName: String) {
            viewModelScope.launch {
                val result = studentRepository.declineRoommateRequest(groupId, userId)
                result.onSuccess {
                    _uiState.update { it.copy(actionMessage = "$userName declined.") }
                }.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Unable to decline request") }
                }
            }
        }

        fun deleteGroup(groupId: String, groupTitle: String) {
            viewModelScope.launch {
                val result = studentRepository.deleteRoommateGroup(groupId)
                result.onSuccess {
                    _uiState.update { it.copy(actionMessage = "Group \"$groupTitle\" deleted.") }
                }.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Unable to delete group") }
                }
            }
        }

    fun clearMessages() {
        _uiState.update { it.copy(actionMessage = null, errorMessage = null) }
    }
}
