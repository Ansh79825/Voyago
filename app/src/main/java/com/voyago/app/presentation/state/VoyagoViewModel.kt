package com.voyago.app.presentation.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voyago.app.data.catalog.TravelCatalog
import com.voyago.app.data.local.BookingEntity
import com.voyago.app.data.local.VoyagoDao
import com.voyago.app.data.local.WishlistEntity
import com.voyago.app.domain.model.AiTripPlan
import com.voyago.app.domain.model.BookingRecord
import com.voyago.app.domain.model.BookingStatus
import com.voyago.app.domain.model.CurrencyOption
import com.voyago.app.domain.model.RoomOrFareOption
import com.voyago.app.domain.model.SearchFilters
import com.voyago.app.domain.model.SortOption
import com.voyago.app.domain.model.TravelCategory
import com.voyago.app.domain.model.TravelListing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class VoyagoUiState(
    val filters: SearchFilters = SearchFilters(),
    val selectedListing: TravelListing? = null,
    val selectedOption: RoomOrFareOption? = null,
    val currency: CurrencyOption = CurrencyOption.INR,
    val rewardsPoints: Int = 2450,
    val aiPlans: List<AiTripPlan> = emptyList(),
    val isGeneratingPlan: Boolean = false,
    val promoCodeApplied: String? = null,
    val lastBookingPnr: String? = null,
    val message: String? = null
)

@HiltViewModel
class VoyagoViewModel @Inject constructor(
    private val dao: VoyagoDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoyagoUiState())
    val uiState: StateFlow<VoyagoUiState> = _uiState.asStateFlow()

    val wishlistIds: StateFlow<Set<String>> = dao.observeWishlistIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val bookings: StateFlow<List<BookingRecord>> = dao.observeBookings()
        .map { list ->
            list.map {
                BookingRecord(
                    pnr = it.pnr,
                    listingId = it.listingId,
                    title = it.title,
                    city = it.city,
                    categoryLabel = it.categoryLabel,
                    optionName = it.optionName,
                    checkInLabel = it.checkInLabel,
                    nightsOrUnits = it.nightsOrUnits,
                    guests = it.guests,
                    guestName = it.guestName,
                    totalPaidInr = it.totalPaidInr,
                    promoApplied = it.promoApplied,
                    status = runCatching { BookingStatus.valueOf(it.status) }.getOrDefault(BookingStatus.UPCOMING),
                    emoji = it.emoji,
                    gradientStart = it.gradientStart,
                    gradientEnd = it.gradientEnd,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(category: TravelCategory) {
        _uiState.update { it.copy(filters = it.filters.copy(category = category)) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(filters = it.filters.copy(query = query)) }
    }

    fun updateFilters(transform: (SearchFilters) -> SearchFilters) {
        _uiState.update { it.copy(filters = transform(it.filters)) }
    }

    fun filteredListings(): List<TravelListing> {
        val f = _uiState.value.filters
        val q = f.query.trim().lowercase()
        val base = TravelCatalog.listings.filter { item ->
            val catMatch = q.isNotBlank() || item.category == f.category
            val queryMatch = q.isBlank() || item.city.lowercase().contains(q) ||
                item.country.lowercase().contains(q) || item.title.lowercase().contains(q)
            val cancelMatch = !f.freeCancellationOnly || item.freeCancellation
            val breakfastMatch = !f.breakfastOnly || item.breakfastIncluded
            val dealMatch = !f.memberDealsOnly || item.isMemberDeal
            catMatch && queryMatch && cancelMatch && breakfastMatch && dealMatch
        }
        return when (f.sortBy) {
            SortOption.RECOMMENDED -> base
            SortOption.PRICE_LOW -> base.sortedBy { it.pricePerUnitInr }
            SortOption.RATING_HIGH -> base.sortedByDescending { it.rating }
            SortOption.DISCOUNT -> base.sortedByDescending { it.discountPercent }
        }
    }

    fun openListing(listing: TravelListing) {
        _uiState.update {
            it.copy(
                selectedListing = listing,
                selectedOption = listing.options.firstOrNull(),
                promoCodeApplied = null
            )
        }
    }

    fun selectOption(option: RoomOrFareOption) {
        _uiState.update { it.copy(selectedOption = option) }
    }

    fun toggleWishlist(listingId: String) {
        viewModelScope.launch {
            if (listingId in wishlistIds.value) {
                dao.removeFromWishlist(listingId)
            } else {
                dao.addToWishlist(WishlistEntity(listingId, System.currentTimeMillis()))
                _uiState.update { it.copy(message = "Saved to your wishlist") }
            }
        }
    }

    fun applyPromoCode(raw: String) {
        val clean = raw.trim().uppercase()
        if (clean == "VOYAGO15" || clean == "WELCOME10") {
            _uiState.update {
                it.copy(promoCodeApplied = clean, message = "Promo $clean applied!")
            }
        } else {
            _uiState.update { it.copy(message = "Try promo code VOYAGO15 for 15% off") }
        }
    }

    fun calculateTotalInr(listing: TravelListing, option: RoomOrFareOption?, units: Int, promo: String?): Int {
        val unitBase = listing.pricePerUnitInr + (option?.priceDeltaInr ?: 0)
        val subtotal = unitBase * units.coerceAtLeast(1)
        val discount = when (promo) {
            "VOYAGO15" -> (subtotal * 0.15).toInt()
            "WELCOME10" -> (subtotal * 0.10).toInt()
            else -> 0
        }
        val taxes = ((subtotal - discount) * 0.12).toInt()
        return (subtotal - discount + taxes).coerceAtLeast(0)
    }

    fun confirmBooking(guestName: String, checkInLabel: String, onDone: (String) -> Unit) {
        val s = _uiState.value
        val listing = s.selectedListing ?: return
        val option = s.selectedOption ?: listing.options.firstOrNull()
        val pnr = "VYG-${Random.nextInt(100000, 999999)}"
        val total = calculateTotalInr(listing, option, s.filters.nightsOrUnits, s.promoCodeApplied)

        viewModelScope.launch {
            dao.insertBooking(
                BookingEntity(
                    pnr = pnr,
                    listingId = listing.id,
                    title = listing.title,
                    city = listing.city,
                    categoryLabel = listing.category.label,
                    optionName = option?.name ?: "Standard",
                    checkInLabel = checkInLabel,
                    nightsOrUnits = s.filters.nightsOrUnits,
                    guests = s.filters.guests,
                    guestName = guestName.ifBlank { "Traveler" },
                    totalPaidInr = total,
                    promoApplied = s.promoCodeApplied,
                    status = BookingStatus.UPCOMING.name,
                    emoji = listing.emoji,
                    gradientStart = listing.gradientStart,
                    gradientEnd = listing.gradientEnd,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            val earnedPts = (total / 50).coerceAtLeast(50)
            _uiState.update {
                it.copy(
                    rewardsPoints = it.rewardsPoints + earnedPts,
                    lastBookingPnr = pnr,
                    promoCodeApplied = null,
                    message = "Confirmed! +$earnedPts Voyago points earned."
                )
            }
            onDone(pnr)
        }
    }

    fun cancelBooking(pnr: String) {
        viewModelScope.launch {
            dao.updateBookingStatus(pnr, BookingStatus.CANCELLED.name)
            _uiState.update { it.copy(message = "Booking $pnr cancelled") }
        }
    }

    fun selectCurrency(currency: CurrencyOption) {
        _uiState.update { it.copy(currency = currency) }
    }

    fun generateAiPlan(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPlan = true) }
            delay(850)
            val plan = TravelCatalog.generateSmartItinerary(prompt)
            _uiState.update {
                it.copy(isGeneratingPlan = false, aiPlans = listOf(plan) + it.aiPlans)
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
