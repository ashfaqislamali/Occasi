package org.occasi.project.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.remote.dto.UploadProgress
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.domain.repository.BookingRepository
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.repository.ImageUploadRepository
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.platform.ImageCompressor
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class ArtistDashboardViewModel(
    private val artistTokenStore: ArtistTokenStore,
    private val bookingRepository: BookingRepository,
    private val artistAuthRepository: ArtistAuthRepository,
    private val hennaArtistRepository: HennaArtistRepository,
    private val imageUploadRepository: ImageUploadRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtistDashboardUiState())
    val uiState: StateFlow<ArtistDashboardUiState> = _uiState.asStateFlow()

    init {
        refreshArtistData()
    }

    /**
     * Reloads artist name from token store and fetches bookings + portfolio.
     * Called on init and whenever the dashboard screen reappears
     * (e.g. after a new registration replaces the previous artist's tokens).
     */
    fun refreshArtistData() {
        _uiState.value = _uiState.value.copy(
            artistName = artistTokenStore.getArtistName() ?: ""
        )
        loadBookings()
        loadPortfolio()
    }

    fun loadPortfolio() {
        val artistId = artistTokenStore.getArtistId() ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(portfolioLoading = true, portfolioError = null)

            hennaArtistRepository.getHennaArtistById(artistId)
                .onSuccess { artist ->
                    _uiState.value = _uiState.value.copy(
                        portfolioImages = artist.portfolioImageUrls,
                        coverImage = artist.coverImage.ifEmpty { null },
                        startingPrice = artist.startingPrice,
                        pricingTiers = artist.pricingTiers.map { (complexity, price) ->
                            complexity.name to price
                        }.toMap(),
                        portfolioLoading = false,
                        portfolioError = null
                    )
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading portfolio images failed")
                    _uiState.value = _uiState.value.copy(
                        portfolioLoading = false,
                        portfolioError = error.message ?: "Failed to load portfolio"
                    )
                }
        }
    }

    /**
     * Uploads selected images and associates them with the artist's portfolio.
     * @param base64Images list of base64-encoded images from the gallery picker
     */
    @OptIn(ExperimentalEncodingApi::class)
    fun uploadPortfolioImages(base64Images: List<String>) {
        if (base64Images.isEmpty()) return

        val currentCount = _uiState.value.portfolioImages.size
        val remaining = MAX_PORTFOLIO_IMAGES - currentCount
        if (remaining <= 0) return

        // Only upload up to the remaining slots
        val imagesToUpload = base64Images.take(remaining)

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(portfolioUploading = true, portfolioError = null)

            val uploadedUrls = mutableListOf<String>()

            for ((index, imageBase64) in imagesToUpload.withIndex()) {
                val rawBytes = try {
                    Base64.decode(imageBase64)
                } catch (_: Exception) {
                    CrashlyticsReporter.log("Portfolio upload: failed to decode image $index")
                    _uiState.value = _uiState.value.copy(
                        portfolioUploading = false,
                        portfolioError = "Failed to read image ${index + 1}"
                    )
                    return@launch
                }

                val compressed = imageCompressor.compress(rawBytes)
                if (compressed == null) {
                    _uiState.value = _uiState.value.copy(
                        portfolioUploading = false,
                        portfolioError = "Image ${index + 1}: unsupported format"
                    )
                    return@launch
                }

                var uploadFailed = false
                imageUploadRepository.uploadImage(compressed, "portfolio_dashboard_${index}.jpg")
                    .collect { progress ->
                        when (progress) {
                            is UploadProgress.Completed -> {
                                uploadedUrls.add(progress.imageUrl)
                            }
                            is UploadProgress.Failed -> {
                                uploadFailed = true
                            }
                            is UploadProgress.InProgress -> { /* no-op */ }
                        }
                    }

                if (uploadFailed) {
                    _uiState.value = _uiState.value.copy(
                        portfolioUploading = false,
                        portfolioError = "Failed to upload image ${index + 1}"
                    )
                    return@launch
                }
            }

            // Associate uploaded URLs with the artist
            if (uploadedUrls.isNotEmpty()) {
                artistAuthRepository.associatePortfolio(uploadedUrls)
                    .onSuccess {
                        // Refresh portfolio to get the updated list from the server
                        loadPortfolio()
                        _uiState.value = _uiState.value.copy(portfolioUploading = false)
                    }
                    .onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            portfolioUploading = false,
                            portfolioError = error.message ?: "Failed to save portfolio"
                        )
                    }
            } else {
                _uiState.value = _uiState.value.copy(portfolioUploading = false)
            }
        }
    }

    /**
     * Uploads a cover image and updates the artist's cover image via the API.
     * @param base64Image base64-encoded image from the gallery picker
     */
    @OptIn(ExperimentalEncodingApi::class)
    fun uploadCoverImage(base64Image: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(coverImageUploading = true, coverImageError = null)

            val rawBytes = try {
                Base64.decode(base64Image)
            } catch (_: Exception) {
                CrashlyticsReporter.log("Cover image upload: failed to decode image")
                _uiState.value = _uiState.value.copy(
                    coverImageUploading = false,
                    coverImageError = "Failed to read image"
                )
                return@launch
            }

            val compressed = imageCompressor.compress(rawBytes)
            if (compressed == null) {
                _uiState.value = _uiState.value.copy(
                    coverImageUploading = false,
                    coverImageError = "Unsupported image format"
                )
                return@launch
            }

            var uploadedUrl: String? = null
            var uploadFailed = false
            imageUploadRepository.uploadImage(compressed, "cover_image.jpg")
                .collect { progress ->
                    when (progress) {
                        is UploadProgress.Completed -> {
                            uploadedUrl = progress.imageUrl
                        }
                        is UploadProgress.Failed -> {
                            uploadFailed = true
                        }
                        is UploadProgress.InProgress -> { /* no-op */ }
                    }
                }

            if (uploadFailed || uploadedUrl == null) {
                _uiState.value = _uiState.value.copy(
                    coverImageUploading = false,
                    coverImageError = "Failed to upload cover image"
                )
                return@launch
            }

            artistAuthRepository.updateCoverImage(uploadedUrl!!)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        coverImage = uploadedUrl,
                        coverImageUploading = false,
                        coverImageError = null
                    )
                    // Refresh to get canonical data from server
                    loadPortfolio()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        coverImageUploading = false,
                        coverImageError = error.message ?: "Failed to update cover image"
                    )
                }
        }
    }

    /**
     * Updates the artist's pricing tiers via the API.
     * @param tiers map of tier name (SIMPLE, MID, COMPLEX, BRIDAL) to price
     */
    fun updatePricing(tiers: Map<String, Int>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(pricingUpdating = true, pricingError = null)

            artistAuthRepository.updatePricing(tiers)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        pricingUpdating = false,
                        pricingError = null
                    )
                    // Refresh data to get the updated pricing from server
                    loadPortfolio()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        pricingUpdating = false,
                        pricingError = error.message ?: "Failed to update pricing"
                    )
                }
        }
    }

    fun loadBookings() {
        val artistId = artistTokenStore.getArtistId()
        if (artistId == null) {
            _uiState.value = _uiState.value.copy(
                error = "Artist not authenticated",
                isLoading = false
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            bookingRepository.getArtistBookings(artistId)
                .onSuccess { bookings ->
                    val today = Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                        .date
                    val categorized = categorizeBookings(bookings, today)
                    _uiState.value = _uiState.value.copy(
                        todayBookings = categorized.today,
                        upcomingBookings = categorized.upcoming,
                        pastBookings = categorized.past,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading artist bookings failed")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load bookings"
                    )
                }
        }
    }

    fun selectTab(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun switchToUserAccount() {
        viewModelScope.launch {
            // Call backend logout to invalidate refresh token
            artistAuthRepository.logout()
            // Tokens are cleared inside logout() even on failure
            AppNavigator.reset()
            AppNavigator.navigateTo(Screen.Auth)
        }
    }

    companion object {
        /**
         * Pure function for booking categorization — testable independently.
         *
         * - Today's/Ongoing: scheduledDateTime is today OR bookingStatus == IN_PROGRESS
         * - Upcoming: scheduledDateTime is after today AND bookingStatus is PENDING or CONFIRMED
         * - Past/Completed: bookingStatus is COMPLETED or CANCELLED, or scheduledDateTime is before today with a terminal status
         */
        fun categorizeBookings(
            bookings: List<BookingDetail>,
            today: LocalDate
        ): CategorizedBookings {
            val todayList = mutableListOf<BookingDetail>()
            val upcomingList = mutableListOf<BookingDetail>()
            val pastList = mutableListOf<BookingDetail>()

            for (booking in bookings) {
                val bookingDate = parseDate(booking.scheduledDateTime)
                val status = booking.bookingStatus

                when {
                    // Today's/Ongoing: scheduled today OR status is IN_PROGRESS
                    status == "IN_PROGRESS" || bookingDate == today -> {
                        todayList.add(booking)
                    }
                    // Past/Completed: COMPLETED or CANCELLED regardless of date
                    status == "COMPLETED" || status == "CANCELLED" -> {
                        pastList.add(booking)
                    }
                    // Upcoming: after today AND PENDING or CONFIRMED
                    bookingDate > today && (status == "PENDING" || status == "CONFIRMED") -> {
                        upcomingList.add(booking)
                    }
                    // Before today with any remaining status → past
                    bookingDate < today -> {
                        pastList.add(booking)
                    }
                    // Fallback: today with non-IN_PROGRESS status already handled above
                    else -> {
                        todayList.add(booking)
                    }
                }
            }

            return CategorizedBookings(
                today = todayList,
                upcoming = upcomingList,
                past = pastList
            )
        }

        /**
         * Parses an ISO local date-time string (e.g. "2024-01-15T10:30:00") to a LocalDate.
         */
        internal fun parseDate(isoDateTime: String): LocalDate {
            // ISO_LOCAL_DATE_TIME format: "2024-01-15T10:30:00"
            // Take the date part before 'T'
            val datePart = isoDateTime.substringBefore("T")
            return LocalDate.parse(datePart)
        }
    }
}

data class CategorizedBookings(
    val today: List<BookingDetail>,
    val upcoming: List<BookingDetail>,
    val past: List<BookingDetail>
)

private const val MAX_PORTFOLIO_IMAGES = 6

data class ArtistDashboardUiState(
    val artistName: String = "",
    val selectedTab: Int = 0,
    val todayBookings: List<BookingDetail> = emptyList(),
    val upcomingBookings: List<BookingDetail> = emptyList(),
    val pastBookings: List<BookingDetail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    // Portfolio state
    val portfolioImages: List<String> = emptyList(),
    val portfolioLoading: Boolean = false,
    val portfolioUploading: Boolean = false,
    val portfolioError: String? = null,
    // Cover image state
    val coverImage: String? = null,
    val coverImageUploading: Boolean = false,
    val coverImageError: String? = null,
    // Pricing state
    val startingPrice: Int = 0,
    val pricingTiers: Map<String, Int> = emptyMap(),
    val pricingUpdating: Boolean = false,
    val pricingError: String? = null
)
