package org.occasi.project.presentation.onboarding

data class OnboardingState(
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val designs: List<DesignItem> = listOf(DesignItem()),
    val availableTags: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class DesignItem(
    val id: Long = System.currentTimeMillis(),
    val name: String = "",
    val complexity: String? = null,
    val tags: List<String> = emptyList(),
    val selectedPrice: String? = null,
    val imageUri: String? = null
)

sealed interface OnboardingEvent {
    data class UpdateFullName(val name: String) : OnboardingEvent
    data class UpdatePhoneNumber(val number: String) : OnboardingEvent
    data class UpdateEmail(val email: String) : OnboardingEvent
    data object AddDesign : OnboardingEvent
    data class RemoveDesign(val designId: Long) : OnboardingEvent
    data class UpdateDesignName(val designId: Long, val name: String) : OnboardingEvent
    data class UpdateDesignComplexity(val designId: Long, val complexity: String) : OnboardingEvent
    data class UpdateDesignTags(val designId: Long, val tags: List<String>) : OnboardingEvent
    data class UpdateDesignPrice(val designId: Long, val price: String) : OnboardingEvent
    data class UpdateDesignImage(val designId: Long, val imageUri: String?) : OnboardingEvent
    data object SubmitProfile : OnboardingEvent
}
