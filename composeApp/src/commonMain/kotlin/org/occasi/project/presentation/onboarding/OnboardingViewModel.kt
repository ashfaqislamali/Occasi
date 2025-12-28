package org.occasi.project.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen

class OnboardingViewModel : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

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
            is OnboardingEvent.AddDesign -> {
                _state.update {
                    it.copy(designs = it.designs + DesignItem(id = System.currentTimeMillis()))
                }
            }
            is OnboardingEvent.RemoveDesign -> {
                _state.update {
                    if (it.designs.size > 1) {
                        it.copy(designs = it.designs.filter { design -> design.id != event.designId })
                    } else {
                        it
                    }
                }
            }
            is OnboardingEvent.UpdateDesignPrice -> {
                _state.update {
                    val updatedDesigns = it.designs.map { design ->
                        if (design.id == event.designId) {
                            design.copy(selectedPrice = event.price)
                        } else {
                            design
                        }
                    }
                    it.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.UpdateDesignImage -> {
                _state.update {
                    val updatedDesigns = it.designs.map { design ->
                        if (design.id == event.designId) {
                            design.copy(imageUri = event.imageUri)
                        } else {
                            design
                        }
                    }
                    it.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.SubmitProfile -> {
                submitProfile()
            }
        }
    }

    private fun submitProfile() {
        viewModelScope.launch {
            // TODO: Implement backend API call to save profile and designs
            // For now, just navigate to Home
            AppNavigator.navigateTo(Screen.Home)
        }
    }
}
