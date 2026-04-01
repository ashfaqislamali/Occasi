package org.occasi.project.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.domain.usecase.LogoutUseCase
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen

class ProfileViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        _uiState.value = ProfileUiState(
            name = tokenStore.getUserName() ?: "",
            email = tokenStore.getUserEmail() ?: "",
            mobileNumber = tokenStore.getUserPhone() ?: "",
            isLoading = false
        )
    }

    fun updateName(newName: String) {
        tokenStore.saveUserName(newName)
        _uiState.value = _uiState.value.copy(name = newName)
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLogoutLoading = true)

            logoutUseCase()
                .onSuccess {
                    AppNavigator.navigateTo(Screen.Auth)
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLogoutLoading = false)
                }
        }
    }
}
