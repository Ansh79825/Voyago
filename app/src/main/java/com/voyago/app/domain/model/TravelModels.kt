package com.voyago.app.domain.model

enum class TravelCategory(val label: String, val emoji: String) {
    STAYS("Stays", "🏨"),
    FLIGHTS("Flights", "✈️"),
    CARS("Cars", "🚗"),
    PACKAGES("Packages", "🧳"),
    THINGS_TO_DO("Activities", "🎟️")
}

enum class SortOption(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW("Price: Low"),
    RATING_HIGH("Top Rated"),
    DISCOUNT("Best Deals")
}

enum class CurrencyOption(val code: String, val symbol: String, val rateFromInr: Double) {
    INR("INR", "₹", 1.0),
    USD("USD", "$", 0.012),
    EUR("EUR", "€", 0.011);

    fun format(amountInr: Int): String {
        val converted = kotlin.math.round(amountInr * rateFromInr).toInt()
        return "$symbol${"%,d".format(converted)}"
    }
}

data class RoomOrFareOption(
    val id: String,
    val name: String,
    val perks: String,
    val priceDeltaInr: Int
)

data class TravelListing(
    val id: String,
    val category: TravelCategory,
    val title: String,
    val subtitle: String,
    val city: String,
    val country: String,
    val rating: Double,
    val reviewCount: Int,
    val pricePerUnitInr: Int,
    val originalPriceInr: Int,
    val unitLabel: String, // "night", "roundtrip", "day", "package", "person"
    val emoji: String,
    val gradientStart: Long,
    val gradientEnd: Long,
    val tags: List<String>,
    val amenities: List<String>,
    val freeCancellation: Boolean,
    val breakfastIncluded: Boolean,
    val isMemberDeal: Boolean = false,
    val options: List<RoomOrFareOption> = emptyList(),
    val cleanlinessScore: Double = 9.2,
    val locationScore: Double = 9.4,
    val serviceScore: Double = 9.1,
    val valueScore: Double = 8.9
) {
    val discountPercent: Int
        get() = if (originalPriceInr > pricePerUnitInr) {
            (((originalPriceInr - pricePerUnitInr).toFloat() / originalPriceInr) * 100f).toInt()
        } else 0
}

enum class BookingStatus(val label: String) {
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class BookingRecord(
    val pnr: String,
    val listingId: String,
    val title: String,
    val city: String,
    val categoryLabel: String,
    val optionName: String,
    val checkInLabel: String,
    val nightsOrUnits: Int,
    val guests: Int,
    val guestName: String,
    val totalPaidInr: Int,
    val promoApplied: String?,
    val status: BookingStatus,
    val emoji: String,
    val gradientStart: Long,
    val gradientEnd: Long,
    val createdAtMillis: Long
)

data class ItineraryDay(
    val dayNumber: Int,
    val title: String,
    val activities: List<String>
)

data class AiTripPlan(
    val id: String,
    val destination: String,
    val summary: String,
    val estimatedBudgetInr: Int,
    val days: List<ItineraryDay>
)

data class SearchFilters(
    val query: String = "",
    val category: TravelCategory = TravelCategory.STAYS,
    val nightsOrUnits: Int = 2,
    val guests: Int = 2,
    val freeCancellationOnly: Boolean = false,
    val breakfastOnly: Boolean = false,
    val memberDealsOnly: Boolean = false,
    val sortBy: SortOption = SortOption.RECOMMENDED
)

sealed class VoyagoRoute(val route: String) {
    data object Home : VoyagoRoute("home")
    data object SearchResults : VoyagoRoute("search_results")
    data object Detail : VoyagoRoute("detail")
    data object Checkout : VoyagoRoute("checkout")
    data object Trips : VoyagoRoute("trips")
    data object Saved : VoyagoRoute("saved")
    data object AiPlanner : VoyagoRoute("ai_planner")
    data object Profile : VoyagoRoute("profile")
}
