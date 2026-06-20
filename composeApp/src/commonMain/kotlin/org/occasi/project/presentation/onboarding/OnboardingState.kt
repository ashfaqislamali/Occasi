package org.occasi.project.presentation.onboarding

import org.occasi.project.domain.validation.ValidationEngine

enum class UploadStatus {
    PENDING, UPLOADING, COMPLETED, FAILED
}

enum class RegistrationPhase {
    IDLE, REGISTERING, UPLOADING_PORTFOLIO, ASSOCIATING_PORTFOLIO, COMPLETE
}

data class ImageUploadState(
    val imageUri: String,
    val progress: Int = 0,
    val status: UploadStatus = UploadStatus.PENDING,
    val resultUrl: String? = null,
    val error: String? = null
)

data class OnboardingState(
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val profilePhoto: String? = null,
    val city: String = "",
    val pricingSimple: String = "",
    val pricingMid: String = "",
    val pricingComplex: String = "",
    val pricingBridal: String = "",
    val pricingFeetSimple: String = "",
    val pricingFeetMid: String = "",
    val pricingFeetComplex: String = "",
    val pricingFeetBridal: String = "",
    val portfolioImages: List<String> = emptyList(),
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet(),
    val passwordError: String? = null,

    // Step navigation
    val currentStep: Int = 1,

    // Step 3: OTP state
    val emailOtpSent: Boolean = false,
    val emailVerified: Boolean = false,
    val phoneOtpSent: Boolean = false,
    val phoneVerified: Boolean = false,
    val otpCooldownSeconds: Int = 0,

    // Step 3: Registration + upload state
    val registrationPhase: RegistrationPhase = RegistrationPhase.IDLE,
    val uploadStates: List<ImageUploadState> = emptyList(),
    val isUploading: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,

    // KYC ID images
    val idFrontImage: String? = null,
    val idBackImage: String? = null
) {
    /**
     * Form is valid when all required fields (name, phone, email) pass validation
     * and are non-empty, and all non-empty pricing fields pass price validation.
     */
    val isFormValid: Boolean
        get() {
            if (fullName.isEmpty() || phoneNumber.isEmpty() || email.isEmpty()) {
                return false
            }
            if (ValidationEngine.validateName(fullName) != null) return false
            if (ValidationEngine.validatePhone(phoneNumber) != null) return false
            if (ValidationEngine.validateEmail(email) != null) return false
            // Validate pricing fields only when non-empty
            if (pricingSimple.isNotEmpty() && ValidationEngine.validatePrice(pricingSimple) != null) return false
            if (pricingMid.isNotEmpty() && ValidationEngine.validatePrice(pricingMid) != null) return false
            if (pricingComplex.isNotEmpty() && ValidationEngine.validatePrice(pricingComplex) != null) return false
            if (pricingBridal.isNotEmpty() && ValidationEngine.validatePrice(pricingBridal) != null) return false
            if (pricingFeetSimple.isNotEmpty() && ValidationEngine.validatePrice(pricingFeetSimple) != null) return false
            if (pricingFeetMid.isNotEmpty() && ValidationEngine.validatePrice(pricingFeetMid) != null) return false
            if (pricingFeetComplex.isNotEmpty() && ValidationEngine.validatePrice(pricingFeetComplex) != null) return false
            if (pricingFeetBridal.isNotEmpty() && ValidationEngine.validatePrice(pricingFeetBridal) != null) return false
            return true
        }
}

sealed interface OnboardingEvent {
    data class UpdateFullName(val name: String) : OnboardingEvent
    data class UpdatePhoneNumber(val number: String) : OnboardingEvent
    data class UpdateEmail(val email: String) : OnboardingEvent
    data class UpdatePassword(val password: String) : OnboardingEvent
    data class UpdateConfirmPassword(val confirmPassword: String) : OnboardingEvent
    data class UpdateProfilePhoto(val photo: String) : OnboardingEvent
    data class UpdateCity(val city: String) : OnboardingEvent
    data class UpdatePricingSimple(val price: String) : OnboardingEvent
    data class UpdatePricingMid(val price: String) : OnboardingEvent
    data class UpdatePricingComplex(val price: String) : OnboardingEvent
    data class UpdatePricingBridal(val price: String) : OnboardingEvent
    data class UpdatePricingFeetSimple(val price: String) : OnboardingEvent
    data class UpdatePricingFeetMid(val price: String) : OnboardingEvent
    data class UpdatePricingFeetComplex(val price: String) : OnboardingEvent
    data class UpdatePricingFeetBridal(val price: String) : OnboardingEvent
    data class AddPortfolioImage(val imageUri: String) : OnboardingEvent
    data class RemovePortfolioImage(val imageUri: String) : OnboardingEvent
    data class UpdateIdFront(val image: String) : OnboardingEvent
    data class UpdateIdBack(val image: String) : OnboardingEvent
    data object Continue : OnboardingEvent
}
