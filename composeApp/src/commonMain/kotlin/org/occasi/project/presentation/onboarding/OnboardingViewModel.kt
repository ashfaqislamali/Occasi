package org.occasi.project.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.remote.dto.ArtistRegisterRequestDto
import org.occasi.project.data.remote.dto.UploadProgress
import org.occasi.project.domain.repository.ArtistAuthRepository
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
    private val imageCompressor: ImageCompressor? = null,
    private val artistAuthRepository: ArtistAuthRepository? = null
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val debouncedValidator = DebouncedValidator(viewModelScope)

    private var cooldownJob: Job? = null

    fun resetState() {
        _state.value = OnboardingState()
        cooldownJob?.cancel()
    }

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.UpdateFullName -> {
                _state.update { it.copy(fullName = event.name) }
            }
            is OnboardingEvent.UpdatePhoneNumber -> {
                _state.update {
                    it.copy(
                        phoneNumber = event.number,
                        phoneVerified = false,
                        phoneOtpSent = false
                    )
                }
            }
            is OnboardingEvent.UpdateEmail -> {
                _state.update {
                    it.copy(
                        email = event.email,
                        emailVerified = false,
                        emailOtpSent = false
                    )
                }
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
            is OnboardingEvent.UpdatePricingFeetSimple -> {
                _state.update { it.copy(pricingFeetSimple = event.price) }
            }
            is OnboardingEvent.UpdatePricingFeetMid -> {
                _state.update { it.copy(pricingFeetMid = event.price) }
            }
            is OnboardingEvent.UpdatePricingFeetComplex -> {
                _state.update { it.copy(pricingFeetComplex = event.price) }
            }
            is OnboardingEvent.UpdatePricingFeetBridal -> {
                _state.update { it.copy(pricingFeetBridal = event.price) }
            }
            is OnboardingEvent.AddPortfolioImage -> {
                _state.update { it.copy(portfolioImages = it.portfolioImages + event.imageUri) }
            }
            is OnboardingEvent.RemovePortfolioImage -> {
                _state.update { it.copy(portfolioImages = it.portfolioImages - event.imageUri) }
            }
            is OnboardingEvent.UpdateIdFront -> {
                _state.update { it.copy(idFrontImage = event.image) }
            }
            is OnboardingEvent.UpdateIdBack -> {
                _state.update { it.copy(idBackImage = event.image) }
            }
            is OnboardingEvent.Continue -> {
                // No-op in the new 3-step flow; step navigation is explicit
            }
        }
    }

    // --- Step navigation ---

    /**
     * Validates info fields and moves to step 2 if valid.
     * Returns true if navigation succeeded.
     */
    fun proceedToStep2(): Boolean {
        markInfoFieldsTouchedAndValidate()

        val currentState = _state.value

        if (currentState.fullName.isBlank() || currentState.phoneNumber.isBlank() || currentState.email.isBlank()) {
            _state.update { it.copy(error = "Please fill in all required fields") }
            return false
        }

        if (currentState.city.isBlank()) {
            _state.update { it.copy(error = "Please select your city") }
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

        _state.update { it.copy(error = null, currentStep = 2) }
        return true
    }

    /**
     * Validates at least 1 image is selected and cover image is set, then moves to step 3.
     * Returns true if navigation succeeded.
     */
    fun proceedToStep3(): Boolean {
        val currentState = _state.value

        if (currentState.profilePhoto == null) {
            _state.update { it.copy(error = "Please add a cover image") }
            return false
        }

        if (currentState.portfolioImages.isEmpty()) {
            _state.update { it.copy(error = "Please add at least one portfolio image") }
            return false
        }

        _state.update { it.copy(error = null, currentStep = 3) }
        return true
    }

    /**
     * Navigates back to the specified step.
     */
    fun goBackToStep(step: Int) {
        if (step in 1..3) {
            _state.update { it.copy(currentStep = step, error = null) }
        }
    }

    // --- OTP methods ---

    fun sendEmailOtp() {
        val repo = artistAuthRepository ?: return
        val email = _state.value.email
        if (email.isBlank()) return
        if (_state.value.emailVerified) return
        if (_state.value.otpCooldownSeconds > 0) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repo.sendEmailOtp(email)
            result.fold(
                onSuccess = {
                    _state.update { it.copy(isLoading = false, emailOtpSent = true) }
                    startCooldownTimer()
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun verifyEmailOtp(otp: String) {
        val repo = artistAuthRepository ?: return
        val email = _state.value.email
        if (email.isBlank() || otp.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repo.verifyEmailOtp(email, otp)
            result.fold(
                onSuccess = {
                    cooldownJob?.cancel()
                    _state.update { it.copy(isLoading = false, emailVerified = true, otpCooldownSeconds = 0) }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun sendPhoneOtp() {
        val repo = artistAuthRepository ?: return
        val phone = _state.value.phoneNumber
        if (phone.isBlank()) return
        if (_state.value.phoneVerified) return
        if (_state.value.otpCooldownSeconds > 0) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repo.sendPhoneOtp(phone)
            result.fold(
                onSuccess = {
                    _state.update { it.copy(isLoading = false, phoneOtpSent = true) }
                    startCooldownTimer()
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun verifyPhoneOtp(otp: String) {
        val repo = artistAuthRepository ?: return
        val phone = _state.value.phoneNumber
        if (phone.isBlank() || otp.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repo.verifyPhoneOtp(phone, otp)
            result.fold(
                onSuccess = {
                    cooldownJob?.cancel()
                    _state.update { it.copy(isLoading = false, phoneVerified = true, otpCooldownSeconds = 0) }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    private fun startCooldownTimer() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            _state.update { it.copy(otpCooldownSeconds = 60) }
            for (seconds in 59 downTo 0) {
                delay(1000L)
                _state.update { it.copy(otpCooldownSeconds = seconds) }
            }
        }
    }

    // --- Registration orchestration ---

    /**
     * Orchestrates the full registration flow:
     * 1. Register the artist account
     * 2. Upload portfolio images (authenticated)
     * 3. Associate portfolio URLs with the artist
     * 4. Navigate to the dashboard
     */
    @OptIn(ExperimentalEncodingApi::class)
    fun register() {
        val repo = artistAuthRepository ?: return
        val uploadRepo = imageUploadRepository ?: return
        val compressor = imageCompressor ?: return
        val currentState = _state.value

        // Prevent duplicate submissions
        if (currentState.registrationPhase != RegistrationPhase.IDLE) return

        if (currentState.idFrontImage == null || currentState.idBackImage == null) {
            _state.update { it.copy(error = "Please upload both sides of your ID for verification") }
            return
        }

        viewModelScope.launch {
            // Phase 1: Register
            _state.update { it.copy(registrationPhase = RegistrationPhase.REGISTERING, isLoading = true, error = null) }

            val pricingTiers = buildFullPricingTiers(currentState).ifEmpty { null }

            val registerRequest = ArtistRegisterRequestDto(
                name = currentState.fullName,
                email = currentState.email,
                mobileNumber = currentState.phoneNumber,
                password = currentState.password,
                cityName = currentState.city.ifBlank { null },
                pricingTiers = pricingTiers
            )

            val registerResult = repo.register(registerRequest)
            if (registerResult.isFailure) {
                _state.update {
                    it.copy(
                        registrationPhase = RegistrationPhase.IDLE,
                        isLoading = false,
                        error = registerResult.exceptionOrNull()?.message ?: "Registration failed"
                    )
                }
                return@launch
            }

            // After successful registration, update all pricing tiers (including Feet designs) in the database
            val fullPricingMap = buildFullPricingTiers(currentState)
            if (fullPricingMap.isNotEmpty()) {
                repo.updatePricing(fullPricingMap)
            }

            // Phase 2: Upload cover image
            if (currentState.profilePhoto != null) {
                _state.update { it.copy(registrationPhase = RegistrationPhase.UPLOADING_PORTFOLIO) }

                val coverBytes = try {
                    Base64.decode(currentState.profilePhoto)
                } catch (_: Exception) {
                    _state.update {
                        it.copy(
                            registrationPhase = RegistrationPhase.IDLE,
                            isLoading = false,
                            error = "Failed to read cover image"
                        )
                    }
                    return@launch
                }

                val compressedCover = compressor.compress(coverBytes)
                if (compressedCover == null) {
                    _state.update {
                        it.copy(
                            registrationPhase = RegistrationPhase.IDLE,
                            isLoading = false,
                            error = "Cover image: unsupported format"
                        )
                    }
                    return@launch
                }

                var coverUrl: String? = null
                var coverUploadFailed = false
                uploadRepo.uploadImage(compressedCover, "cover_image.jpg")
                    .collect { progress ->
                        when (progress) {
                            is UploadProgress.Completed -> { coverUrl = progress.imageUrl }
                            is UploadProgress.Failed -> { coverUploadFailed = true }
                            is UploadProgress.InProgress -> { /* no-op */ }
                        }
                    }

                if (coverUploadFailed || coverUrl == null) {
                    _state.update {
                        it.copy(
                            registrationPhase = RegistrationPhase.IDLE,
                            isLoading = false,
                            error = "Failed to upload cover image"
                        )
                    }
                    return@launch
                }

                // Associate cover image with artist profile
                val coverResult = repo.updateCoverImage(coverUrl!!)
                if (coverResult.isFailure) {
                    _state.update {
                        it.copy(
                            registrationPhase = RegistrationPhase.IDLE,
                            isLoading = false,
                            error = "Failed to save cover image"
                        )
                    }
                    return@launch
                }
            }

            // Phase 3: Upload portfolio images
            if (currentState.portfolioImages.isNotEmpty()) {
                _state.update { it.copy(registrationPhase = RegistrationPhase.UPLOADING_PORTFOLIO) }

                val initialUploadStates = currentState.portfolioImages.map { uri ->
                    ImageUploadState(imageUri = uri)
                }
                _state.update { it.copy(uploadStates = initialUploadStates) }

                val uploadedUrls = mutableListOf<String>()

                for ((index, imageBase64) in currentState.portfolioImages.withIndex()) {
                    val rawBytes = try {
                        Base64.decode(imageBase64)
                    } catch (_: Exception) {
                        updateUploadState(index, UploadStatus.FAILED, error = "Failed to read image")
                        CrashlyticsReporter.log("Portfolio image upload failed: could not read image ${index + 1}")
                        _state.update {
                            it.copy(
                                registrationPhase = RegistrationPhase.IDLE,
                                isLoading = false,
                                error = "Failed to read image ${index + 1}"
                            )
                        }
                        return@launch
                    }

                    val compressed = compressor.compress(rawBytes)
                    if (compressed == null) {
                        updateUploadState(index, UploadStatus.FAILED, error = "Unsupported image format")
                        _state.update {
                            it.copy(
                                registrationPhase = RegistrationPhase.IDLE,
                                isLoading = false,
                                error = "Image ${index + 1}: unsupported format"
                            )
                        }
                        return@launch
                    }

                    updateUploadState(index, UploadStatus.UPLOADING)
                    var uploadFailed = false

                    uploadRepo.uploadImage(compressed, "portfolio_${index}.jpg")
                        .collect { progress ->
                            when (progress) {
                                is UploadProgress.InProgress -> {
                                    updateUploadProgress(index, progress.percentage)
                                }
                                is UploadProgress.Completed -> {
                                    updateUploadState(index, UploadStatus.COMPLETED, resultUrl = progress.imageUrl)
                                    uploadedUrls.add(progress.imageUrl)
                                }
                                is UploadProgress.Failed -> {
                                    updateUploadState(index, UploadStatus.FAILED, error = progress.error)
                                    uploadFailed = true
                                }
                            }
                        }

                    if (uploadFailed) {
                        CrashlyticsReporter.log("Portfolio image upload failed for image ${index + 1}")
                        _state.update {
                            it.copy(
                                registrationPhase = RegistrationPhase.IDLE,
                                isLoading = false,
                                error = "Failed to upload image ${index + 1}. Please retry."
                            )
                        }
                        return@launch
                    }
                }

                // Phase 3: Associate portfolio
                if (uploadedUrls.isNotEmpty()) {
                    _state.update { it.copy(registrationPhase = RegistrationPhase.ASSOCIATING_PORTFOLIO) }

                    val associateResult = repo.associatePortfolio(uploadedUrls)
                    if (associateResult.isFailure) {
                        _state.update {
                            it.copy(
                                registrationPhase = RegistrationPhase.IDLE,
                                isLoading = false,
                                error = associateResult.exceptionOrNull()?.message ?: "Failed to save portfolio"
                            )
                        }
                        return@launch
                    }
                }
            }

            // Phase 4: Upload KYC documents
            if (currentState.idFrontImage != null && currentState.idBackImage != null) {
                val idFrontBytes = try { Base64.decode(currentState.idFrontImage) } catch (_: Exception) { null }
                val idBackBytes = try { Base64.decode(currentState.idBackImage) } catch (_: Exception) { null }

                if (idFrontBytes != null && idBackBytes != null) {
                    val compressedFront = compressor.compress(idFrontBytes)
                    val compressedBack = compressor.compress(idBackBytes)

                    if (compressedFront != null && compressedBack != null) {
                        var frontUrl: String? = null
                        var backUrl: String? = null

                        uploadRepo.uploadImage(compressedFront, "kyc_front.jpg")
                            .collect { progress ->
                                if (progress is UploadProgress.Completed) frontUrl = progress.imageUrl
                            }
                        uploadRepo.uploadImage(compressedBack, "kyc_back.jpg")
                            .collect { progress ->
                                if (progress is UploadProgress.Completed) backUrl = progress.imageUrl
                            }

                        if (frontUrl != null && backUrl != null) {
                            repo.submitKyc(frontUrl!!, backUrl!!)
                        }
                    }
                }
            }

            // Phase 5: Complete — navigate to dashboard
            _state.update { it.copy(registrationPhase = RegistrationPhase.COMPLETE, isLoading = false) }
            AppNavigator.navigateTo(Screen.ArtistDashboard)
        }
    }

    private fun buildPricingTiers(state: OnboardingState): Map<String, Int>? {
        val tiers = mutableMapOf<String, Int>()
        state.pricingSimple.toIntOrNull()?.let { tiers["SIMPLE"] = it }
        state.pricingMid.toIntOrNull()?.let { tiers["MID"] = it }
        state.pricingComplex.toIntOrNull()?.let { tiers["COMPLEX"] = it }
        state.pricingBridal.toIntOrNull()?.let { tiers["BRIDAL"] = it }
        return tiers.ifEmpty { null }
    }

    private fun buildFullPricingTiers(state: OnboardingState): Map<String, Int> {
        return buildMap {
            state.pricingSimple.toIntOrNull()?.let { put("HAND_SIMPLE", it) }
            state.pricingMid.toIntOrNull()?.let { put("HAND_MID", it) }
            state.pricingComplex.toIntOrNull()?.let { put("HAND_COMPLEX", it) }
            state.pricingBridal.toIntOrNull()?.let { put("HAND_BRIDAL", it) }
            state.pricingFeetSimple.toIntOrNull()?.let { put("FEET_SIMPLE", it) }
            state.pricingFeetMid.toIntOrNull()?.let { put("FEET_MID", it) }
            state.pricingFeetComplex.toIntOrNull()?.let { put("FEET_COMPLEX", it) }
            state.pricingFeetBridal.toIntOrNull()?.let { put("FEET_BRIDAL", it) }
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
        _state.update {
            it.copy(
                phoneNumber = filtered,
                phoneVerified = false,
                phoneOtpSent = false
            )
        }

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
        _state.update {
            it.copy(
                email = value,
                emailVerified = false,
                emailOtpSent = false
            )
        }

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
            "price_feet_simple" -> _state.update { it.copy(pricingFeetSimple = value) }
            "price_feet_mid" -> _state.update { it.copy(pricingFeetMid = value) }
            "price_feet_complex" -> _state.update { it.copy(pricingFeetComplex = value) }
            "price_feet_bridal" -> _state.update { it.copy(pricingFeetBridal = value) }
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
            "price_feet_simple" -> _state.value.pricingFeetSimple
            "price_feet_mid" -> _state.value.pricingFeetMid
            "price_feet_complex" -> _state.value.pricingFeetComplex
            "price_feet_bridal" -> _state.value.pricingFeetBridal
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
     * Marks info fields as touched and validates them immediately.
     * Called on proceedToStep2 to show all info validation errors.
     */
    private fun markInfoFieldsTouchedAndValidate() {
        val priceFields = setOf(
            "${FieldKeys.PRICE}_simple",
            "${FieldKeys.PRICE}_mid",
            "${FieldKeys.PRICE}_complex",
            "${FieldKeys.PRICE}_bridal",
            "price_feet_simple",
            "price_feet_mid",
            "price_feet_complex",
            "price_feet_bridal"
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
        if (current.pricingFeetSimple.isNotEmpty()) {
            updateFieldError("price_feet_simple", ValidationEngine.validatePrice(current.pricingFeetSimple))
        } else {
            updateFieldError("price_feet_simple", null)
        }
        if (current.pricingFeetMid.isNotEmpty()) {
            updateFieldError("price_feet_mid", ValidationEngine.validatePrice(current.pricingFeetMid))
        } else {
            updateFieldError("price_feet_mid", null)
        }
        if (current.pricingFeetComplex.isNotEmpty()) {
            updateFieldError("price_feet_complex", ValidationEngine.validatePrice(current.pricingFeetComplex))
        } else {
            updateFieldError("price_feet_complex", null)
        }
        if (current.pricingFeetBridal.isNotEmpty()) {
            updateFieldError("price_feet_bridal", ValidationEngine.validatePrice(current.pricingFeetBridal))
        } else {
            updateFieldError("price_feet_bridal", null)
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
            currentState.pricingBridal,
            currentState.pricingFeetSimple,
            currentState.pricingFeetMid,
            currentState.pricingFeetComplex,
            currentState.pricingFeetBridal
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

    internal fun validateFields(): Boolean {
        markInfoFieldsTouchedAndValidate()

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
