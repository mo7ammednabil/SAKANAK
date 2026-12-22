package com.example.sakanak.feature.student.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ExploreViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        observeProperties()
    }

    private fun observeProperties() {
        viewModelScope.launch {
            _uiState
                .map { Pair(it.searchQuery, it.filterOptions) }
                .distinctUntilChanged()
                .debounce(300)
                .flatMapLatest { (query, filter) ->
                    studentRepository.searchAndFilterProperties(query, filter)
                }.collect { filteredList ->
                    _uiState.update { it.copy(properties = filteredList) }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleAreaFilter(area: String) {
        val currentArea = _uiState.value.selectedAreaFilter
        val newArea = if (currentArea == area) null else area
        val newFilter = _uiState.value.filterOptions.copy(area = newArea)
        updateFilters(newFilter, newArea = newArea)
    }

    fun setPropertyType(type: String) {
        val roomType = type.ifBlank { null }
        _uiState.update {
            it.copy(
                filterOptions = it.filterOptions.copy(roomType = roomType),
                activeFilterCount = calculateActiveFilters(it.filterOptions.copy(roomType = roomType))
            )
        }
    }

    fun setUniversity(university: String) {
        val value = university.ifBlank { null }
        _uiState.update {
            it.copy(
                filterOptions = it.filterOptions.copy(university = value),
                activeFilterCount = calculateActiveFilters(it.filterOptions.copy(university = value))
            )
        }
    }

    fun setMaxPrice(maxPrice: Int?) {
        _uiState.update {
            it.copy(
                filterOptions = it.filterOptions.copy(maxPriceEgp = maxPrice),
                selectedMaxPriceFilter = maxPrice,
                activeFilterCount = calculateActiveFilters(it.filterOptions.copy(maxPriceEgp = maxPrice))
            )
        }
    }

    fun setSort(sort: String) {
        _uiState.update {
            it.copy(
                filterOptions = it.filterOptions.copy(sort = sort),
                activeFilterCount = calculateActiveFilters(it.filterOptions.copy(sort = sort))
            )
        }
    }

    fun toggleAmenity(amenity: String) {
        _uiState.update { state ->
            val selected = state.filterOptions.selectedAmenities.toMutableSet()
            if (!selected.add(amenity)) selected.remove(amenity)
            val updated = state.filterOptions.copy(selectedAmenities = selected)
            state.copy(
                filterOptions = updated,
                activeFilterCount = calculateActiveFilters(updated)
            )
        }
    }

    fun toggleMaxPriceFilter(maxPrice: Int) {
        val currentPrice = _uiState.value.selectedMaxPriceFilter
        val newPrice = if (currentPrice == maxPrice) null else maxPrice
        val newFilter = _uiState.value.filterOptions.copy(maxPriceEgp = newPrice)
        updateFilters(newFilter, newMaxPrice = newPrice)
    }

    fun toggleAcFilter() {
        val newAc = !_uiState.value.requiresAcFilter
        val newFilter = _uiState.value.filterOptions.copy(requiresAc = newAc)
        updateFilters(newFilter, newAc = newAc)
    }

    fun toggleWifiFilter() {
        val newWifi = !_uiState.value.requiresWifiFilter
        val newFilter = _uiState.value.filterOptions.copy(requiresWifi = newWifi)
        updateFilters(newFilter, newWifi = newWifi)
    }

    fun setViewMode(mode: ExploreViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun toggleFilterSheet(visible: Boolean) {
        _uiState.update { it.copy(isFilterSheetVisible = visible) }
    }

    fun applyFilters(filterOptions: FilterOptions) {
        _uiState.update {
            val count = calculateActiveFilters(filterOptions)
            it.copy(
                filterOptions = filterOptions,
                selectedAreaFilter = filterOptions.area,
                selectedMaxPriceFilter = filterOptions.maxPriceEgp,
                requiresAcFilter = filterOptions.requiresAc,
                requiresWifiFilter = filterOptions.requiresWifi,
                activeFilterCount = count,
                isFilterSheetVisible = false
            )
        }
    }

    fun clearAllFilters() {
        _uiState.update {
            it.copy(
                filterOptions = FilterOptions(),
                selectedAreaFilter = null,
                selectedMaxPriceFilter = null,
                requiresAcFilter = false,
                requiresWifiFilter = false,
                activeFilterCount = 0,
                searchQuery = ""
            )
        }
    }

    fun toggleFavorite(propertyId: String) {
        _uiState.update { state ->
            state.copy(
                properties = state.properties.map {
                    if (it.id == propertyId) it.copy(isFavorite = !it.isFavorite) else it
                }
            )
        }
        viewModelScope.launch {
            studentRepository.toggleFavorite(propertyId)
        }
    }

    private fun updateFilters(
        filterOptions: FilterOptions,
        newArea: String? = _uiState.value.selectedAreaFilter,
        newMaxPrice: Int? = _uiState.value.selectedMaxPriceFilter,
        newAc: Boolean = _uiState.value.requiresAcFilter,
        newWifi: Boolean = _uiState.value.requiresWifiFilter
    ) {
        val count = calculateActiveFilters(filterOptions)
        _uiState.update {
            it.copy(
                filterOptions = filterOptions,
                selectedAreaFilter = newArea,
                selectedMaxPriceFilter = newMaxPrice,
                requiresAcFilter = newAc,
                requiresWifiFilter = newWifi,
                activeFilterCount = count
            )
        }
    }

    private fun calculateActiveFilters(options: FilterOptions): Int {
        var count = 0
        if (!options.university.isNullOrBlank()) count++
        if (!options.governorate.isNullOrBlank()) count++
        if (!options.city.isNullOrBlank()) count++
        if (!options.area.isNullOrBlank()) count++
        if (options.maxPriceEgp != null) count++
        if (options.bedroomsCount != null) count++
        if (options.capacity != null) count++
        if (!options.roomType.isNullOrBlank()) count++
        if (options.requiresAc) count++
        if (options.requiresWifi) count++
        if (options.requiresFurnished) count++
        count += options.selectedAmenities.size
        count += options.housingPolicies.size
        return count
    }
}
