package org.occasi.project.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.domain.usecase.GoogleSignInUseCase
import org.occasi.project.domain.usecase.LogoutUseCase
import org.occasi.project.domain.usecase.SendOtpUseCase
import org.occasi.project.domain.validation.ValidationEngine
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.util.DebouncedValidator
import org.occasi.project.presentation.util.FieldKeys

data class AuthFormState(
    val phone: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet()
) {
    val isFormValid: Boolean
        get() = phone.isNotEmpty() && ValidationEngine.validatePhone(phone) == null
}

class AuthViewModel(
    private val sendOtpUseCase: SendOtpUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val tokenStore: TokenStore,
    private val favouritesViewModel: FavouritesViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(AuthFormState())
    val formState: StateFlow<AuthFormState> = _formState.asStateFlow()

    private val debouncedValidator = DebouncedValidator(viewModelScope)

    fun onPhoneChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        _formState.value = _formState.value.copy(phone = filtered)

        if (_formState.value.touchedFields.contains(FieldKeys.PHONE)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.PHONE,
                value = filtered,
                validator = ValidationEngine::validatePhone
            ) { error ->
                updateFieldError(FieldKeys.PHONE, error)
            }
        }
    }

    fun onPhoneBlur() {
        val currentState = _formState.value
        _formState.value = currentState.copy(
            touchedFields = currentState.touchedFields + FieldKeys.PHONE
        )
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.PHONE,
            value = _formState.value.phone,
            validator = ValidationEngine::validatePhone
        ) { error ->
            updateFieldError(FieldKeys.PHONE, error)
        }
    }

    private fun updateFieldError(fieldKey: String, error: String?) {
        val currentState = _formState.value
        val updatedErrors = if (error != null) {
            currentState.fieldErrors + (fieldKey to error)
        } else {
            currentState.fieldErrors - fieldKey
        }
        _formState.value = currentState.copy(fieldErrors = updatedErrors)
    }

    fun sendOtp() {
        // Mark all fields as touched on submit
        val currentState = _formState.value
        _formState.value = currentState.copy(
            touchedFields = currentState.touchedFields + FieldKeys.PHONE
        )

        // Validate all fields immediately
        val phoneError = ValidationEngine.validatePhone(_formState.value.phone)
        updateFieldError(FieldKeys.PHONE, phoneError)

        if (!_formState.value.isFormValid) return

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            sendOtpUseCase(_formState.value.phone)
                .onSuccess {
                    _uiState.value = AuthUiState.OtpSent(_formState.value.phone)
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Sending OTP failed")
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Failed to send OTP"
                    )
                }
        }
    }

    @Deprecated("Use sendOtp() without parameters. Phone is managed via onPhoneChanged().")
    fun sendOtp(phone: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            sendOtpUseCase(phone)
                .onSuccess {
                    _uiState.value = AuthUiState.OtpSent(phone)
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Sending OTP failed")
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Failed to send OTP"
                    )
                }
        }
    }

    fun googleSignIn(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            googleSignInUseCase(idToken)
                .onSuccess {
                    tokenStore.getUserId()?.let { userId ->
                        CrashlyticsReporter.setUserId(userId.toString())
                    }
                    favouritesViewModel.loadFavourites()
                    _uiState.value = AuthUiState.Success
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Google sign-in failed")
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Google sign-in failed"
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
