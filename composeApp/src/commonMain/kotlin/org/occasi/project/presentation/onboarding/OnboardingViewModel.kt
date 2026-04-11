package org.occasi.project.presentation.onboarding

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen

class OnboardingViewModel : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun resetState() {
        _state.value = OnboardingState()
    }

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.UpdateFullName -> {
                _state.update { it.copy(fullName = event.name) }
            }
            is OnboardingEvent.UpdatePhoneNumber -> {
                _state.update { it.copy(phoneNumber = event.number) }
            }
            is OnboardingEvent.UpdateEmail -> {
                _state.update { it.copy(email = event.email) }
            }
            is OnboardingEvent.UpdatePassword -> {
                _state.update { it.copy(password = event.password, passwordError = null) }
            }
            is OnboardingEvent.UpdateConfirmPassword -> {
                _state.update { it.copy(confirmPassword = event.confirmPassword, passwordError = null) }
            }
            is OnboardingEvent.UpdateProfilePhoto -> {
                _state.update { it.copy(profilePhoto = event.photo) }
            }
            is OnboardingEvent.UpdateCity -> {
                _state.update { it.copy(city = event.city) }
            }
            is OnboardingEvent.UpdatePricingSimple -> {
                _state.update { it.copy(pricingSimple = event.price) }
            }
            is OnboardingEvent.UpdatePricingMid -> {
                _state.update { it.copy(pricingMid = event.price) }
            }
            is OnboardingEvent.UpdatePricingComplex -> {
                _state.update { it.copy(pricingComplex = event.price) }
            }
            is OnboardingEvent.UpdatePricingBridal -> {
                _state.update { it.copy(pricingBridal = event.price) }
            }
            is OnboardingEvent.AddPortfolioImage -> {
                _state.update { it.copy(portfolioImages = it.portfolioImages + event.imageUri) }
            }
            is OnboardingEvent.RemovePortfolioImage -> {
                _state.update { it.copy(portfolioImages = it.portfolioImages - event.imageUri) }
            }
            is OnboardingEvent.Continue -> {
                onContinue()
            }
        }
    }

    fun validatePassword(): Boolean {
        val currentState = _state.value
        if (currentState.password.length < 8) {
            _state.update { it.copy(passwordError = "Password must be at least 8 characters") }
            return false
        }
        if (currentState.password != currentState.confirmPassword) {
            _state.update { it.copy(passwordError = "Passwords do not match") }
            return false
        }
        _state.update { it.copy(passwordError = null) }
        return true
    }

    fun validatePricing(): Boolean {
        val currentState = _state.value
        val pricingFields = listOf(
            currentState.pricingSimple,
            currentState.pricingMid,
            currentState.pricingComplex,
            currentState.pricingBridal
        )
        for (field in pricingFields) {
            if (field.isNotBlank()) {
                val value = field.toIntOrNull()
                if (value == null || value <= 0) {
                    _state.update { it.copy(error = "Pricing values must be positive integers") }
                    return false
                }
            }
        }
        return true
    }

    private fun onContinue() {
        val currentState = _state.value

        if (currentState.fullName.isBlank() || currentState.phoneNumber.isBlank() || currentState.email.isBlank()) {
            _state.update { it.copy(error = "Please fill in all required fields") }
            return
        }

        if (currentState.portfolioImages.isEmpty()) {
            _state.update { it.copy(error = "Please add at least one portfolio image") }
            return
        }

        if (!validatePassword()) {
            return
        }

        if (!validatePricing()) {
            return
        }

        _state.update { it.copy(error = null) }

        AppNavigator.navigateTo(
            Screen.ArtistVerification(
                fullName = currentState.fullName,
                phone = currentState.phoneNumber,
                email = currentState.email,
                password = currentState.password,
                portfolioImageUrls = currentState.portfolioImages,
                profilePhoto = currentState.profilePhoto,
                city = currentState.city,
                pricingSimple = currentState.pricingSimple,
                pricingMid = currentState.pricingMid,
                pricingComplex = currentState.pricingComplex,
                pricingBridal = currentState.pricingBridal
            )
        )
    }
}
