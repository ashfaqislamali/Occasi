package org.occasi.project.presentation.onboarding

enum class UploadStatus {
    PENDING, UPLOADING, COMPLETED, FAILED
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
    val portfolioImages: List<String> = emptyList(),
    val uploadStates: List<ImageUploadState> = emptyList(),
    val isUploading: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val passwordError: String? = null,
    val registrationSuccess: Boolean = false
)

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
    data class AddPortfolioImage(val imageUri: String) : OnboardingEvent
    data class RemovePortfolioImage(val imageUri: String) : OnboardingEvent
    data object Continue : OnboardingEvent
}
