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
import org.occasi.project.domain.validation.ValidationEngine
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.platform.ImageCompressor
import org.occasi.project.presentation.util.DebouncedValidator
import org.occasi.project.presentation.util.FieldKeys
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class OnboardingViewModel(
    private val imageUploadRepository: ImageUploadRepository? = null,
    private val imageCompressor: ImageCompressor? = null
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val debouncedValidator = DebouncedValidator(viewModelScope)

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

    // --- Validated field change handlers ---

    fun onNameChanged(value: String) {
        _state.update { it.copy(fullName = value) }

        if (_state.value.touchedFields.contains(FieldKeys.NAME)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.NAME,
                value = value,
                validator = ValidationEngine::validateName
            ) { error ->
                updateFieldError(FieldKeys.NAME, error)
            }
        }
    }

    fun onPhoneChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        _state.update { it.copy(phoneNumber = filtered) }

        if (_state.value.touchedFields.contains(FieldKeys.PHONE)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.PHONE,
                value = filtered,
                validator = ValidationEngine::validatePhone
            ) { error ->
                updateFieldError(FieldKeys.PHONE, error)
            }
        }
    }

    fun onEmailChanged(value: String) {
        _state.update { it.copy(email = value) }

        if (_state.value.touchedFields.contains(FieldKeys.EMAIL)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.EMAIL,
                value = value,
                validator = ValidationEngine::validateEmail
            ) { error ->
                updateFieldError(FieldKeys.EMAIL, error)
            }
        }
    }

    fun onPriceChanged(fieldKey: String, value: String) {
        when (fieldKey) {
            "${FieldKeys.PRICE}_simple" -> _state.update { it.copy(pricingSimple = value) }
            "${FieldKeys.PRICE}_mid" -> _state.update { it.copy(pricingMid = value) }
            "${FieldKeys.PRICE}_complex" -> _state.update { it.copy(pricingComplex = value) }
            "${FieldKeys.PRICE}_bridal" -> _state.update { it.copy(pricingBridal = value) }
        }

        if (_state.value.touchedFields.contains(fieldKey)) {
            if (value.isEmpty()) {
                // Pricing fields are optional — clear error when empty
                updateFieldError(fieldKey, null)
                debouncedValidator.cancel(fieldKey)
            } else {
                debouncedValidator.validate(
                    fieldKey = fieldKey,
                    value = value,
                    validator = ValidationEngine::validatePrice
                ) { error ->
                    updateFieldError(fieldKey, error)
                }
            }
        }
    }

    // --- Blur handlers ---

    fun onNameBlur() {
        _state.update { it.copy(touchedFields = it.touchedFields + FieldKeys.NAME) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.NAME,
            value = _state.value.fullName,
            validator = ValidationEngine::validateName
        ) { error ->
            updateFieldError(FieldKeys.NAME, error)
        }
    }

    fun onPhoneBlur() {
        _state.update { it.copy(touchedFields = it.touchedFields + FieldKeys.PHONE) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.PHONE,
            value = _state.value.phoneNumber,
            validator = ValidationEngine::validatePhone
        ) { error ->
            updateFieldError(FieldKeys.PHONE, error)
        }
    }

    fun onEmailBlur() {
        _state.update { it.copy(touchedFields = it.touchedFields + FieldKeys.EMAIL) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.EMAIL,
            value = _state.value.email,
            validator = ValidationEngine::validateEmail
        ) { error ->
            updateFieldError(FieldKeys.EMAIL, error)
        }
    }

    fun onPriceBlur(fieldKey: String) {
        _state.update { it.copy(touchedFields = it.touchedFields + fieldKey) }
        val value = when (fieldKey) {
            "${FieldKeys.PRICE}_simple" -> _state.value.pricingSimple
            "${FieldKeys.PRICE}_mid" -> _state.value.pricingMid
            "${FieldKeys.PRICE}_complex" -> _state.value.pricingComplex
            "${FieldKeys.PRICE}_bridal" -> _state.value.pricingBridal
            else -> ""
        }
        if (value.isEmpty()) {
            // Pricing fields are optional — no error when empty
            updateFieldError(fieldKey, null)
        } else {
            debouncedValidator.validateImmediate(
                fieldKey = fieldKey,
                value = value,
                validator = ValidationEngine::validatePrice
            ) { error ->
                updateFieldError(fieldKey, error)
            }
        }
    }

    // --- Validation helpers ---

    private fun updateFieldError(fieldKey: String, error: String?) {
        _state.update { currentState ->
            val updatedErrors = if (error != null) {
                currentState.fieldErrors + (fieldKey to error)
            } else {
                currentState.fieldErrors - fieldKey
            }
            currentState.copy(fieldErrors = updatedErrors)
        }
    }

    /**
     * Marks all fields as touched and validates them immediately.
     * Called on submit to ensure all errors are shown.
     */
    private fun markAllFieldsTouchedAndValidate() {
        val priceFields = setOf(
            "${FieldKeys.PRICE}_simple",
            "${FieldKeys.PRICE}_mid",
            "${FieldKeys.PRICE}_complex",
            "${FieldKeys.PRICE}_bridal"
        )
        _state.update {
            it.copy(
                touchedFields = it.touchedFields + setOf(
                    FieldKeys.NAME,
                    FieldKeys.PHONE,
                    FieldKeys.EMAIL
                ) + priceFields
            )
        }

        val current = _state.value
        updateFieldError(FieldKeys.NAME, ValidationEngine.validateName(current.fullName))
        updateFieldError(FieldKeys.PHONE, ValidationEngine.validatePhone(current.phoneNumber))
        updateFieldError(FieldKeys.EMAIL, ValidationEngine.validateEmail(current.email))

        // Validate pricing fields only when non-empty
        if (current.pricingSimple.isNotEmpty()) {
            updateFieldError("${FieldKeys.PRICE}_simple", ValidationEngine.validatePrice(current.pricingSimple))
        } else {
            updateFieldError("${FieldKeys.PRICE}_simple", null)
        }
        if (current.pricingMid.isNotEmpty()) {
            updateFieldError("${FieldKeys.PRICE}_mid", ValidationEngine.validatePrice(current.pricingMid))
        } else {
            updateFieldError("${FieldKeys.PRICE}_mid", null)
        }
        if (current.pricingComplex.isNotEmpty()) {
            updateFieldError("${FieldKeys.PRICE}_complex", ValidationEngine.validatePrice(current.pricingComplex))
        } else {
            updateFieldError("${FieldKeys.PRICE}_complex", null)
        }
        if (current.pricingBridal.isNotEmpty()) {
            updateFieldError("${FieldKeys.PRICE}_bridal", ValidationEngine.validatePrice(current.pricingBridal))
        } else {
            updateFieldError("${FieldKeys.PRICE}_bridal", null)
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
        // Mark all fields touched and validate them
        markAllFieldsTouchedAndValidate()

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

        if (!currentState.isFormValid) {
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
