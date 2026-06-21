package org.occasi.project.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.repository.ImageUploadRepository
import org.occasi.project.data.remote.dto.UploadProgress
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.platform.ImageCompressor
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.datetime.Clock

data class ArtistProfileState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingCover: Boolean = false,
    val isUploadingPortfolio: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,

    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val startingPrice: Int = 0,
    val coverImage: String? = null,
    val portfolioImages: List<String> = emptyList(),

    // Edit inputs
    val editedName: String = "",
    val priceHandSimple: String = "",
    val priceHandMid: String = "",
    val priceHandComplex: String = "",
    val priceHandBridal: String = "",
    val priceFeetSimple: String = "",
    val priceFeetMid: String = "",
    val priceFeetComplex: String = "",
    val priceFeetBridal: String = ""
)

class ArtistProfileViewModel(
    private val artistTokenStore: ArtistTokenStore,
    private val hennaArtistRepository: HennaArtistRepository,
    private val artistAuthRepository: ArtistAuthRepository,
    private val imageUploadRepository: ImageUploadRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtistProfileState())
    val uiState: StateFlow<ArtistProfileState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile(forceReload: Boolean = false) {
        val artistId = artistTokenStore.getArtistId()
        if (artistId == null) {
            _uiState.update { it.copy(error = "Artist not authenticated", isLoading = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            hennaArtistRepository.getHennaArtistById(artistId, forceReload = forceReload)
                .onSuccess { artist ->
                    _uiState.update { state ->
                        state.copy(
                            name = artist.name,
                            email = artist.email,
                            phone = artist.mobileNumber,
                            city = artist.cityName,
                            rating = artist.rating,
                            reviewCount = artist.reviewCount,
                            startingPrice = artist.startingPrice,
                            coverImage = artist.coverImage.ifEmpty { null },
                            portfolioImages = artist.portfolioImageUrls,
                            editedName = artist.name,
                            priceHandSimple = artist.pricingTiers["HAND_SIMPLE"]?.toString() ?: "",
                            priceHandMid = artist.pricingTiers["HAND_MID"]?.toString() ?: "",
                            priceHandComplex = artist.pricingTiers["HAND_COMPLEX"]?.toString() ?: "",
                            priceHandBridal = artist.pricingTiers["HAND_BRIDAL"]?.toString() ?: "",
                            priceFeetSimple = artist.pricingTiers["FEET_SIMPLE"]?.toString() ?: "",
                            priceFeetMid = artist.pricingTiers["FEET_MID"]?.toString() ?: "",
                            priceFeetComplex = artist.pricingTiers["FEET_COMPLEX"]?.toString() ?: "",
                            priceFeetBridal = artist.pricingTiers["FEET_BRIDAL"]?.toString() ?: "",
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading artist profile failed")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load profile"
                        )
                    }
                }
        }
    }

    fun onNameChanged(newName: String) {
        _uiState.update { it.copy(editedName = newName) }
    }

    fun onPriceSimpleChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceHandSimple = value) }
    }

    fun onPriceMidChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceHandMid = value) }
    }

    fun onPriceComplexChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceHandComplex = value) }
    }

    fun onPriceBridalChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceHandBridal = value) }
    }

    fun onPriceFeetSimpleChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceFeetSimple = value) }
    }

    fun onPriceFeetMidChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceFeetMid = value) }
    }

    fun onPriceFeetComplexChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceFeetComplex = value) }
    }

    fun onPriceFeetBridalChanged(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(priceFeetBridal = value) }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun uploadCoverImage(base64Image: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingCover = true, error = null) }

            val rawBytes = try {
                Base64.decode(base64Image)
            } catch (_: Exception) {
                _uiState.update { it.copy(isUploadingCover = false, error = "Failed to read cover image") }
                return@launch
            }

            val compressed = imageCompressor.compress(rawBytes)
            if (compressed == null) {
                _uiState.update { it.copy(isUploadingCover = false, error = "Failed to compress cover image") }
                return@launch
            }

            var uploadFailed = false
            var coverUrl: String? = null
            imageUploadRepository.uploadImage(compressed, "cover_profile.jpg")
                .collect { progress ->
                    when (progress) {
                        is UploadProgress.Completed -> coverUrl = progress.imageUrl
                        is UploadProgress.Failed -> uploadFailed = true
                        is UploadProgress.InProgress -> {}
                    }
                }

            if (uploadFailed || coverUrl == null) {
                _uiState.update { it.copy(isUploadingCover = false, error = "Failed to upload cover image") }
                return@launch
            }

            artistAuthRepository.updateCoverImage(coverUrl!!)
                .onSuccess {
                    _uiState.update { it.copy(coverImage = coverUrl, isUploadingCover = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isUploadingCover = false, error = error.message ?: "Failed to save cover image") }
                }
        }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun addPortfolioImage(base64Image: String) {
        if (_uiState.value.portfolioImages.size >= 12) {
            _uiState.update { it.copy(error = "Maximum portfolio limit of 12 reached") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPortfolio = true, error = null) }

            val rawBytes = try {
                Base64.decode(base64Image)
            } catch (_: Exception) {
                _uiState.update { it.copy(isUploadingPortfolio = false, error = "Failed to read portfolio image") }
                return@launch
            }

            val compressed = imageCompressor.compress(rawBytes)
            if (compressed == null) {
                _uiState.update { it.copy(isUploadingPortfolio = false, error = "Failed to compress portfolio image") }
                return@launch
            }

            var uploadFailed = false
            var imageUrl: String? = null
            imageUploadRepository.uploadImage(compressed, "portfolio_profile_${Clock.System.now().toEpochMilliseconds()}.jpg")
                .collect { progress ->
                    when (progress) {
                        is UploadProgress.Completed -> imageUrl = progress.imageUrl
                        is UploadProgress.Failed -> uploadFailed = true
                        is UploadProgress.InProgress -> {}
                    }
                }

            if (uploadFailed || imageUrl == null) {
                _uiState.update { it.copy(isUploadingPortfolio = false, error = "Failed to upload portfolio image") }
                return@launch
            }

            artistAuthRepository.associatePortfolio(listOf(imageUrl!!))
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            portfolioImages = state.portfolioImages + imageUrl!!,
                            isUploadingPortfolio = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isUploadingPortfolio = false, error = error.message ?: "Failed to save portfolio image") }
                }
        }
    }

    fun removePortfolioImage(url: String) {
        _uiState.update { state ->
            state.copy(
                portfolioImages = state.portfolioImages.filter { it != url }
            )
        }
    }

    fun saveProfile() {
        val currentState = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, saveSuccess = false) }

            // Save display name locally
            if (currentState.editedName.isNotBlank()) {
                artistTokenStore.saveArtistName(currentState.editedName)
            }

            // Build pricing map
            val pricingTiers = buildMap {
                currentState.priceHandSimple.toIntOrNull()?.let { put("HAND_SIMPLE", it) }
                currentState.priceHandMid.toIntOrNull()?.let { put("HAND_MID", it) }
                currentState.priceHandComplex.toIntOrNull()?.let { put("HAND_COMPLEX", it) }
                currentState.priceHandBridal.toIntOrNull()?.let { put("HAND_BRIDAL", it) }
                currentState.priceFeetSimple.toIntOrNull()?.let { put("FEET_SIMPLE", it) }
                currentState.priceFeetMid.toIntOrNull()?.let { put("FEET_MID", it) }
                currentState.priceFeetComplex.toIntOrNull()?.let { put("FEET_COMPLEX", it) }
                currentState.priceFeetBridal.toIntOrNull()?.let { put("FEET_BRIDAL", it) }
            }

            artistAuthRepository.updatePricing(pricingTiers)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
                    loadProfile(forceReload = true)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false, error = error.message ?: "Failed to update pricing") }
                }
        }
    }

    fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}
