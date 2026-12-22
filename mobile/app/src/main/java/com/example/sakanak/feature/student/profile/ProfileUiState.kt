package com.example.sakanak.feature.student.profile

import com.example.sakanak.domain.model.StudentProfile

data class ProfileUiState(
    val profile: StudentProfile = StudentProfile(),
    val isEditSheetVisible: Boolean = false,
    val noticeMessage: String? = null
)
