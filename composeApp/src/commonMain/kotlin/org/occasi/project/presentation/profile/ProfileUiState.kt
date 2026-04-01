package org.occasi.project.presentation.profile

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val isLoading: Boolean = false,
    val isLogoutLoading: Boolean = false
)
