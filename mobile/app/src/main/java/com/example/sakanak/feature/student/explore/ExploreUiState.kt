package com.example.sakanak.feature.student.explore

import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.Property

enum class ExploreViewMode {
    LIST,
    MAP
}

data class ExploreUiState(
    val properties: List<Property> = emptyList(),
    val searchQuery: String = "",
    val filterOptions: FilterOptions = FilterOptions(),
    val viewMode: ExploreViewMode = ExploreViewMode.LIST,
    val selectedAreaFilter: String? = null,
    val selectedMaxPriceFilter: Int? = null,
    val requiresAcFilter: Boolean = false,
    val requiresWifiFilter: Boolean = false,
    val activeFilterCount: Int = 0,
    val isFilterSheetVisible: Boolean = false,
    val isLoading: Boolean = false
)
