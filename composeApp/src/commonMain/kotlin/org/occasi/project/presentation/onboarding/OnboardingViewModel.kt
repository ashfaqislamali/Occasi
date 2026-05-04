package org.occasi.project.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.remote.dto.UploadProgress
import org.occasi.project.domain.repository.ImageUploadRepository
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.platform.ImageCompressor
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class OnboardingViewModel(
    private val imageUploadRepository: ImageUploadRepository? = null,
    private val imageCompressor: ImageCompressor? = null
) : ViewModel() {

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
        // If upload dependencies are available, use the upload flow
        if (imageUploadRepository != null && imageCompressor != null) {
            submitWithUploads()
        } else {
            submitWithoutUploads()
        }
    }

    private fun submitWithoutUploads() {
        val currentState = _state.value

        if (!validateFields()) return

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

    internal fun validateFields(): Boolean {
        val currentState = _state.value

        if (currentState.fullName.isBlank() || currentState.phoneNumber.isBlank() || currentState.email.isBlank()) {
            _state.update { it.copy(error = "Please fill in all required fields") }
            return false
        }

        if (currentState.portfolioImages.isEmpty()) {
            _state.update { it.copy(error = "Please add at least one portfolio image") }
            return false
        }

        if (!validatePassword()) {
            return false
        }

        if (!validatePricing()) {
            return false
        }

        return true
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun submitWithUploads() {
        val repo = imageUploadRepository ?: return
        val compressor = imageCompressor ?: return

        // Prevent duplicate submissions
        if (_state.value.isUploading) return

        if (!validateFields()) return

        viewModelScope.launch {
            _state.update { it.copy(isUploading = true, error = null) }

            // Initialize upload states for each portfolio image
            val initialUploadStates = _state.value.portfolioImages.map { uri ->
                ImageUploadState(imageUri = uri)
            }
            _state.update { it.copy(uploadStates = initialUploadStates) }

            val uploadedUrls = mutableListOf<String>()

            for ((index, imageBase64) in _state.value.portfolioImages.withIndex()) {
                // Decode base64 to bytes
                val rawBytes = try {
                    Base64.decode(imageBase64)
                } catch (_: Exception) {
                    updateUploadState(index, UploadStatus.FAILED, error = "Failed to read image")
                    CrashlyticsReporter.log("Portfolio image upload failed: could not read image ${index + 1}")
                    _state.update {
                        it.copy(
                            isUploading = false,
                            error = "Failed to read image ${index + 1}"
                        )
                    }
                    return@launch
                }

                // Compress the image
                val compressed = compressor.compress(rawBytes)
                if (compressed == null) {
                    updateUploadState(index, UploadStatus.FAILED, error = "Unsupported image format")
                    _state.update {
                        it.copy(
                            isUploading = false,
                            error = "Image ${index + 1}: unsupported format"
                        )
                    }
                    return@launch
                }

                // Upload with progress tracking
                updateUploadState(index, UploadStatus.UPLOADING)
                var uploadFailed = false

                repo.uploadImage(compressed, "portfolio_${index}.jpg")
                    .collect { progress ->
                        when (progress) {
                            is UploadProgress.InProgress -> {
                                updateUploadProgress(index, progress.percentage)
                            }
                            is UploadProgress.Completed -> {
                                updateUploadState(
                                    index,
                                    UploadStatus.COMPLETED,
                                    resultUrl = progress.imageUrl
                                )
                                uploadedUrls.add(progress.imageUrl)
                            }
                            is UploadProgress.Failed -> {
                                updateUploadState(
                                    index,
                                    UploadStatus.FAILED,
                                    error = progress.error
                                )
                                uploadFailed = true
                            }
                        }
                    }

                if (uploadFailed) {
                    CrashlyticsReporter.log("Portfolio image upload failed for image ${index + 1}")
                    _state.update {
                        it.copy(
                            isUploading = false,
                            error = "Failed to upload image ${index + 1}. Please retry."
                        )
                    }
                    return@launch
                }
            }

            // All uploads succeeded — proceed with registration
            _state.update { it.copy(isUploading = false) }

            val currentState = _state.value
            AppNavigator.navigateTo(
                Screen.ArtistVerification(
                    fullName = currentState.fullName,
                    phone = currentState.phoneNumber,
                    email = currentState.email,
                    password = currentState.password,
                    portfolioImageUrls = uploadedUrls,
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

    private fun updateUploadState(
        index: Int,
        status: UploadStatus,
        resultUrl: String? = null,
        error: String? = null
    ) {
        _state.update { state ->
            val updatedStates = state.uploadStates.toMutableList()
            if (index < updatedStates.size) {
                updatedStates[index] = updatedStates[index].copy(
                    status = status,
                    resultUrl = resultUrl,
                    error = error
                )
            }
            state.copy(uploadStates = updatedStates)
        }
    }

    private fun updateUploadProgress(index: Int, progress: Int) {
        _state.update { state ->
            val updatedStates = state.uploadStates.toMutableList()
            if (index < updatedStates.size) {
                updatedStates[index] = updatedStates[index].copy(
                    progress = progress,
                    status = UploadStatus.UPLOADING
                )
            }
            state.copy(uploadStates = updatedStates)
        }
    }
}
