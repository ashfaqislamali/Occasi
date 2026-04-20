package org.occasi.project.presentation.profile

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val isLoading: Boolean = false,
    val isLogoutLoading: Boolean = false,
    // Phone OTP verification
    val phoneOtpSent: Boolean = false,
    val phoneOtpSending: Boolean = false,
    val phoneOtpVerifying: Boolean = false,
    val phoneVerified: Boolean = false,
    val phoneVerifyError: String? = null,
    val pendingPhone: String? = null,
    // Email OTP verification
    val emailOtpSent: Boolean = false,
    val emailOtpSending: Boolean = false,
    val emailOtpVerifying: Boolean = false,
    val emailVerified: Boolean = false,
    val emailVerifyError: String? = null,
    val pendingEmail: String? = null
)
