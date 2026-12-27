package com.voyago.app.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class RegisterRequest(val name: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class UserDto(val id: String, val name: String, val email: String, val points: Int, val tier: String)
data class AuthResponse(val token: String, val user: UserDto)

data class RoomOptionDto(val id: String, val name: String, val perks: String, val priceDeltaInr: Int)
data class ListingDto(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val city: String,
    val country: String,
    val rating: Double,
    val reviewCount: Int,
    val pricePerUnitInr: Int,
    val originalPriceInr: Int,
    val unitLabel: String,
    val emoji: String,
    val gradientStart: String,
    val gradientEnd: String,
    val amenities: List<String>,
    val options: List<RoomOptionDto>,
    val freeCancellation: Boolean,
    val breakfastIncluded: Boolean,
    val isMemberDeal: Boolean
)
data class ListingsResponse(val listings: List<ListingDto>)

data class CreateBookingRequest(
    val listingId: String,
    val optionId: String?,
    val nightsOrUnits: Int,
    val guests: Int,
    val guestName: String,
    val checkInLabel: String,
    val promoCode: String?
)
data class CreateBookingResponse(
    val pnr: String,
    val totalPaidInr: Int,
    val discountInr: Int,
    val taxesInr: Int,
    val promoApplied: String?,
    val earnedPoints: Int,
    val totalPoints: Int
)
data class RemoteBookingDto(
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
    val status: String,
    val emoji: String,
    val createdAtMillis: Long
)
data class BookingsResponse(val bookings: List<RemoteBookingDto>)
data class WishlistResponse(val listingIds: List<String>)
data class AiTripRequest(val prompt: String)
data class AiDayDto(val dayNumber: Int, val title: String, val activities: List<String>)
data class AiTripResponse(
    val source: String?,
    val destination: String,
    val summary: String,
    val estimatedBudgetInr: Int,
    val days: List<AiDayDto>
)
data class HealthResponse(val status: String, val database: String, val aiEnabled: Boolean)

interface VoyagoApiService {
    @GET("api/v1/health")
    suspend fun health(): HealthResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("api/v1/auth/me")
    suspend fun me(): UserDto

    @GET("api/v1/listings")
    suspend fun getListings(
        @Query("category") category: String? = null,
        @Query("q") query: String? = null
    ): ListingsResponse

    @GET("api/v1/bookings")
    suspend fun getBookings(): BookingsResponse

    @POST("api/v1/bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): CreateBookingResponse

    @PATCH("api/v1/bookings/{pnr}/cancel")
    suspend fun cancelBooking(@Path("pnr") pnr: String): Map<String, String>

    @GET("api/v1/wishlist")
    suspend fun getWishlist(): WishlistResponse

    @POST("api/v1/wishlist/{listingId}")
    suspend fun addWishlist(@Path("listingId") listingId: String): Map<String, Any>

    @DELETE("api/v1/wishlist/{listingId}")
    suspend fun removeWishlist(@Path("listingId") listingId: String): Map<String, Any>

    @POST("api/v1/ai/plan-trip")
    suspend fun planTrip(@Body body: AiTripRequest): AiTripResponse
}
