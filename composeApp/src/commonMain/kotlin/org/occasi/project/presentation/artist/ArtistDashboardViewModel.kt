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
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.domain.repository.BookingRepository
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter

class ArtistDashboardViewModel(
    private val artistTokenStore: ArtistTokenStore,
    private val bookingRepository: BookingRepository,
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtistDashboardUiState())
    val uiState: StateFlow<ArtistDashboardUiState> = _uiState.asStateFlow()

    init {
        refreshArtistData()
    }

    /**
     * Reloads artist name from token store and fetches bookings.
     * Called on init and whenever the dashboard screen reappears
     * (e.g. after a new registration replaces the previous artist's tokens).
     */
    fun refreshArtistData() {
        _uiState.value = _uiState.value.copy(
            artistName = artistTokenStore.getArtistName() ?: ""
        )
        loadBookings()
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

data class ArtistDashboardUiState(
    val artistName: String = "",
    val selectedTab: Int = 0,
    val todayBookings: List<BookingDetail> = emptyList(),
    val upcomingBookings: List<BookingDetail> = emptyList(),
    val pastBookings: List<BookingDetail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
