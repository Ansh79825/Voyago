package com.voyago.app.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val pnr: String,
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
    val gradientStart: Long,
    val gradientEnd: Long,
    val createdAtMillis: Long
)

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val listingId: String,
    val addedAtMillis: Long
)

@Dao
interface VoyagoDao {
    @Query("SELECT * FROM bookings ORDER BY createdAtMillis DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status WHERE pnr = :pnr")
    suspend fun updateBookingStatus(pnr: String, status: String)

    @Query("SELECT listingId FROM wishlist")
    fun observeWishlistIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE listingId = :listingId")
    suspend fun removeFromWishlist(listingId: String)
}

@Database(
    entities = [BookingEntity::class, WishlistEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VoyagoDatabase : RoomDatabase() {
    abstract fun voyagoDao(): VoyagoDao
}
