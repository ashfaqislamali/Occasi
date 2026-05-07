package org.occasi.project.presentation.henna

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.usecase.GetHennaArtistsUseCase
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class HennaArtistsViewModel(
    private val getHennaArtistsUseCase: GetHennaArtistsUseCase,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<HennaArtistsUiState>(HennaArtistsUiState.Loading)
    val uiState: StateFlow<HennaArtistsUiState> = _uiState.asStateFlow()

    private var cachedArtists: List<HennaArtist> = emptyList()

    init {
        loadArtists()
        observeConnectivityRestore()
    }

    private fun observeConnectivityRestore() {
        viewModelScope.launch {
            connectivityMonitor.isOnline
                .drop(1) // Skip initial value
                .distinctUntilChanged()
                .filter { it } // Only react to true (online)
                .collect {
                    loadArtists()
                }
        }
    }

    fun loadArtists() {
        viewModelScope.launch {
            if (cachedArtists.isEmpty()) {
                _uiState.value = HennaArtistsUiState.Loading
            }

            getHennaArtistsUseCase().collect { result ->
                result
                    .onSuccess { artists ->
                        cachedArtists = artists
                        _uiState.value = HennaArtistsUiState.Success(artists)
                    }
                    .onFailure { error ->
                        CrashlyticsReporter.log("Loading henna artists failed")
                        _uiState.value = HennaArtistsUiState.Error(
                            error.message ?: "Failed to load artists"
                        )
                    }
            }
        }
    }

    fun retry() {
        loadArtists()
    }
}
