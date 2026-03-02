package org.occasi.project.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.domain.repository.TagRepository
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen

class OnboardingViewModel(
    private val tagRepository: TagRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    init {
        fetchAvailableTags()
    }

    private fun fetchAvailableTags() {
        viewModelScope.launch {
            val result = tagRepository.getTags(type = "design")
            result.onSuccess { tags ->
                // Filter out "ALL" since it's not a real tag for assignment
                val assignableTags = tags.filter { it != "ALL" }
                _state.update { it.copy(availableTags = assignableTags) }
            }
            // On failure, availableTags stays empty — TagMultiSelectDropdown shows disabled state
        }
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

            is OnboardingEvent.UpdateDesignName -> {
                _state.update { currentState ->
                    val updatedDesigns = currentState.designs.map { design ->
                        if (design.id == event.designId) design.copy(name = event.name)
                        else design
                    }
                    currentState.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.UpdateDesignComplexity -> {
                _state.update { currentState ->
                    val updatedDesigns = currentState.designs.map { design ->
                        if (design.id == event.designId) design.copy(complexity = event.complexity)
                        else design
                    }
                    currentState.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.UpdateDesignTags -> {
                _state.update { currentState ->
                    val updatedDesigns = currentState.designs.map { design ->
                        if (design.id == event.designId) design.copy(tags = event.tags)
                        else design
                    }
                    currentState.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.UpdateDesignPrice -> {
                _state.update { currentState ->
                    val updatedDesigns = currentState.designs.map { design ->
                        if (design.id == event.designId) design.copy(selectedPrice = event.price)
                        else design
                    }
                    currentState.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.UpdateDesignImage -> {
                _state.update { currentState ->
                    val updatedDesigns = currentState.designs.map { design ->
                        if (design.id == event.designId) design.copy(imageUri = event.imageUri)
                        else design
                    }
                    currentState.copy(designs = updatedDesigns)
                }
            }
            is OnboardingEvent.SubmitProfile -> {
                submitProfile()
            }
        }
    }

    private fun submitProfile() {
        val currentState = _state.value
        val incompleteDesign = currentState.designs.firstOrNull { design ->
            design.name.isBlank() ||
                design.complexity == null ||
                design.tags.isEmpty() ||
                design.selectedPrice == null ||
                design.imageUri == null
        }

        if (incompleteDesign != null) {
            _state.update { it.copy(error = "Please complete all fields for each design") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            // TODO: Implement backend API call to save profile and designs
            AppNavigator.navigateTo(Screen.Home)
        }
    }
}
