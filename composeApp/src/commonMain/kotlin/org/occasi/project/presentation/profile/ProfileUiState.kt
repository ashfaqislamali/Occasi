package org.occasi.project.presentation.profile

import org.occasi.project.domain.validation.ValidationEngine

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val initialEmail: String = "",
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
    val pendingEmail: String? = null,
    // Validation
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet()
) {
    /**
     * Form is valid when name and phone pass validation and are non-empty.
     * Email is optional — only validated when non-empty.
     */
    val isFormValid: Boolean
        get() {
            if (name.isEmpty() || mobileNumber.isEmpty()) return false
            if (ValidationEngine.validateName(name) != null) return false
            if (ValidationEngine.validatePhone(mobileNumber) != null) return false
            if (email.isNotEmpty() && ValidationEngine.validateEmail(email) != null) return false
            return true
        }
}
