package com.voyago.app.data.catalog

import com.voyago.app.domain.model.AiTripPlan
import com.voyago.app.domain.model.ItineraryDay
import com.voyago.app.domain.model.RoomOrFareOption
import com.voyago.app.domain.model.TravelCategory
import com.voyago.app.domain.model.TravelListing
import java.util.UUID

object TravelCatalog {

    val trendingDestinations = listOf(
        Triple("Goa", "Beaches & nightlife", 0xFF0EA5E9 to 0xFF1E3A8A),
        Triple("Udaipur", "Lakes & palaces", 0xFFF59E0B to 0xFF9A3412),
        Triple("Manali", "Snowy Himalayan peaks", 0xFF38BDF8 to 0xFF0F172A),
        Triple("Dubai", "Skyline & desert", 0xFF8B5CF6 to 0xFF1E1B4B),
        Triple("Bali", "Cliffside villas", 0xFF10B981 to 0xFF064E3B),
        Triple("Tokyo", "Neon & culture", 0xFFEC4899 to 0xFF312E81)
    )

    val listings: List<TravelListing> = listOf(
        // STAYS
        TravelListing(
            id = "stay_goa_1",
            category = TravelCategory.STAYS,
            title = "Azure Sands Beach Resort",
            subtitle = "Private cove · Infinity pool · Baga",
            city = "Goa",
            country = "India",
            rating = 9.4,
            reviewCount = 1482,
            pricePerUnitInr = 7499,
            originalPriceInr = 9999,
            unitLabel = "night",
            emoji = "🏖️",
            gradientStart = 0xFF0284C7,
            gradientEnd = 0xFF1E3A8A,
            tags = listOf("Member Price", "Beachfront"),
            amenities = listOf("Free Wi-Fi", "Infinity Pool", "Beach Access", "Spa", "Airport Shuttle", "Gym"),
            freeCancellation = true,
            breakfastIncluded = true,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("r1", "Deluxe Sea View King", "Free breakfast · Pay at property", 0),
                RoomOrFareOption("r2", "Plunge Pool Villa", "Private deck · Butler service", 4500),
                RoomOrFareOption("r3", "Family Lagoon Suite", "2 Queen beds · Kids stay free", 2800)
            )
        ),
        TravelListing(
            id = "stay_udaipur_1",
            category = TravelCategory.STAYS,
            title = "Saffron Haveli Lake Palace",
            subtitle = "Lake Pichola views · Rooftop dining",
            city = "Udaipur",
            country = "India",
            rating = 9.6,
            reviewCount = 934,
            pricePerUnitInr = 10800,
            originalPriceInr = 13500,
            unitLabel = "night",
            emoji = "🏰",
            gradientStart = 0xFFD97706,
            gradientEnd = 0xFF7C2D12,
            tags = listOf("Heritage", "Couple Favorite"),
            amenities = listOf("Boat Transfer", "Rooftop Pool", "Free Wi-Fi", "Fine Dining", "Heritage Tour"),
            freeCancellation = true,
            breakfastIncluded = true,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("r1", "Courtyard Heritage Room", "Traditional jharokha balcony", 0),
                RoomOrFareOption("r2", "Lakefront Maharaja Suite", "Sunset terrace + dinner", 6200)
            )
        ),
        TravelListing(
            id = "stay_manali_1",
            category = TravelCategory.STAYS,
            title = "Cedar Ridge Alpine Chalet",
            subtitle = "Snow peak balcony · Fireplace lounge",
            city = "Manali",
            country = "India",
            rating = 9.1,
            reviewCount = 612,
            pricePerUnitInr = 5200,
            originalPriceInr = 6800,
            unitLabel = "night",
            emoji = "🏔️",
            gradientStart = 0xFF0EA5E9,
            gradientEnd = 0xFF0F172A,
            tags = listOf("Mountain View", "Cozy"),
            amenities = listOf("Heated Rooms", "Bonfire", "Free Parking", "Cafe", "Free Wi-Fi"),
            freeCancellation = true,
            breakfastIncluded = false,
            isMemberDeal = false,
            options = listOf(
                RoomOrFareOption("r1", "Pine Attic Room", "Mountain facing window", 0),
                RoomOrFareOption("r2", "Panoramic Glass Cabin", "Breakfast + bonfire included", 2400)
            )
        ),
        TravelListing(
            id = "stay_dubai_1",
            category = TravelCategory.STAYS,
            title = "Mirage Skyline Tower Suites",
            subtitle = "Downtown · Rooftop sky lounge",
            city = "Dubai",
            country = "UAE",
            rating = 9.3,
            reviewCount = 2145,
            pricePerUnitInr = 14900,
            originalPriceInr = 18500,
            unitLabel = "night",
            emoji = "🌆",
            gradientStart = 0xFF6D28D9,
            gradientEnd = 0xFF172554,
            tags = listOf("Luxury", "Member Price"),
            amenities = listOf("Sky Pool", "Metro Nearby", "Free Wi-Fi", "Valet", "Fitness Center"),
            freeCancellation = false,
            breakfastIncluded = true,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("r1", "City View Studio", "High floor king bed", 0),
                RoomOrFareOption("r2", "Skyline Executive Suite", "Lounge access + breakfast", 5500)
            )
        ),
        TravelListing(
            id = "stay_bali_1",
            category = TravelCategory.STAYS,
            title = "Verdant Canopy Jungle Villa",
            subtitle = "Ubud rice terraces · Private pool",
            city = "Bali",
            country = "Indonesia",
            rating = 9.5,
            reviewCount = 870,
            pricePerUnitInr = 8900,
            originalPriceInr = 11900,
            unitLabel = "night",
            emoji = "🌴",
            gradientStart = 0xFF059669,
            gradientEnd = 0xFF064E3B,
            tags = listOf("Eco Luxury", "Private Pool"),
            amenities = listOf("Private Pool", "Floating Breakfast", "Yoga Deck", "Free Wi-Fi", "Scooter Rental"),
            freeCancellation = true,
            breakfastIncluded = true,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("r1", "One-Bedroom Pool Villa", "Floating breakfast included", 0),
                RoomOrFareOption("r2", "Cliffside Sanctuary Villa", "Spa credit included", 4200)
            )
        ),
        TravelListing(
            id = "stay_tokyo_1",
            category = TravelCategory.STAYS,
            title = "Kuro Lantern Boutique Hotel",
            subtitle = "Shinjuku · 3 min walk to station",
            city = "Tokyo",
            country = "Japan",
            rating = 9.2,
            reviewCount = 1320,
            pricePerUnitInr = 11200,
            originalPriceInr = 13200,
            unitLabel = "night",
            emoji = "🗼",
            gradientStart = 0xFFBE185D,
            gradientEnd = 0xFF1E1B4B,
            tags = listOf("Transit Access", "Modern"),
            amenities = listOf("Onsen Bath", "High-Speed Wi-Fi", "Luggage Storage", "Ramen Bar"),
            freeCancellation = true,
            breakfastIncluded = false,
            isMemberDeal = false,
            options = listOf(
                RoomOrFareOption("r1", "Minimalist Queen", "Smart room controls", 0),
                RoomOrFareOption("r2", "Corner Tokyo View", "City panorama + breakfast", 3100)
            )
        ),

        // FLIGHTS
        TravelListing(
            id = "flt_del_goi",
            category = TravelCategory.FLIGHTS,
            title = "DEL → GOI · Non-stop Express",
            subtitle = "SkyJet 6E-402 · 2h 35m · 15 kg bag",
            city = "Goa",
            country = "India",
            rating = 8.9,
            reviewCount = 4120,
            pricePerUnitInr = 6850,
            originalPriceInr = 8900,
            unitLabel = "roundtrip",
            emoji = "✈️",
            gradientStart = 0xFF2563EB,
            gradientEnd = 0xFF0F172A,
            tags = listOf("Non-stop", "Lowest Fare"),
            amenities = listOf("15 kg Check-in", "7 kg Cabin", "Free Web Check-in", "USB Charging"),
            freeCancellation = true,
            breakfastIncluded = false,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("f1", "Saver Economy", "15 kg check-in · Standard seat", 0),
                RoomOrFareOption("f2", "Flex Plus", "Free date change + meal", 1900),
                RoomOrFareOption("f3", "Prime Cabin", "Priority boarding + extra legroom", 4800)
            )
        ),
        TravelListing(
            id = "flt_bom_dxb",
            category = TravelCategory.FLIGHTS,
            title = "BOM → DXB · Direct International",
            subtitle = "AeroLux 812 · 3h 15m · Meal included",
            city = "Dubai",
            country = "UAE",
            rating = 9.3,
            reviewCount = 2905,
            pricePerUnitInr = 18400,
            originalPriceInr = 22900,
            unitLabel = "roundtrip",
            emoji = "🛫",
            gradientStart = 0xFF4F46E5,
            gradientEnd = 0xFF1E1B4B,
            tags = listOf("Direct", "Member Price"),
            amenities = listOf("30 kg Check-in", "Hot Meal", "In-flight Entertainment", "Extra Legroom"),
            freeCancellation = true,
            breakfastIncluded = true,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("f1", "Economy Classic", "30 kg check-in + meal", 0),
                RoomOrFareOption("f2", "Business Lie-Flat", "Lounge access + chauffeur", 29000)
            )
        ),

        // CARS
        TravelListing(
            id = "car_goa_suv",
            category = TravelCategory.CARS,
            title = "Compact Coastal SUV (Automatic)",
            subtitle = "Unlimited km · Airport pickup · Full AC",
            city = "Goa",
            country = "India",
            rating = 9.0,
            reviewCount = 540,
            pricePerUnitInr = 2600,
            originalPriceInr = 3200,
            unitLabel = "day",
            emoji = "🚗",
            gradientStart = 0xFF0F766E,
            gradientEnd = 0xFF111827,
            tags = listOf("Unlimited km", "Instant Pickup"),
            amenities = listOf("Automatic", "Apple CarPlay", "Zero Deposit Option", "Full Insurance"),
            freeCancellation = true,
            breakfastIncluded = false,
            isMemberDeal = false,
            options = listOf(
                RoomOrFareOption("c1", "Standard Cover", "Basic collision waiver", 0),
                RoomOrFareOption("c2", "Zero-Excess Protection", "Full roadside & glass cover", 650)
            )
        ),

        // PACKAGES
        TravelListing(
            id = "pkg_bali_5d",
            category = TravelCategory.PACKAGES,
            title = "Bali Flight + Villa Bundle (5 Days)",
            subtitle = "Save 24% · Flights + Ubud villa + transfers",
            city = "Bali",
            country = "Indonesia",
            rating = 9.5,
            reviewCount = 418,
            pricePerUnitInr = 38999,
            originalPriceInr = 51500,
            unitLabel = "package",
            emoji = "🧳",
            gradientStart = 0xFF7C3AED,
            gradientEnd = 0xFF0D9488,
            tags = listOf("Save 24%", "Bundle Deal"),
            amenities = listOf("Roundtrip Flights", "4-Night Villa", "Airport Transfers", "Daily Breakfast"),
            freeCancellation = true,
            breakfastIncluded = true,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("p1", "Classic Bundle", "Flights + 4★ villa", 0),
                RoomOrFareOption("p2", "Luxury Escape", "Private pool + sunset tour", 11500)
            )
        ),

        // THINGS TO DO
        TravelListing(
            id = "act_dubai_desert",
            category = TravelCategory.THINGS_TO_DO,
            title = "Golden Dunes Safari & BBQ Dinner",
            subtitle = "Dune bashing · Sunset camel ride · Live show",
            city = "Dubai",
            country = "UAE",
            rating = 9.4,
            reviewCount = 3190,
            pricePerUnitInr = 3499,
            originalPriceInr = 4500,
            unitLabel = "person",
            emoji = "🐪",
            gradientStart = 0xFFEA580C,
            gradientEnd = 0xFF451A03,
            tags = listOf("Best Seller", "Instant Ticket"),
            amenities = listOf("Hotel Pickup", "Buffet Dinner", "Sandboarding", "Mobile Voucher"),
            freeCancellation = true,
            breakfastIncluded = false,
            isMemberDeal = true,
            options = listOf(
                RoomOrFareOption("a1", "Shared 4x4 Tour", "Includes dinner & show", 0),
                RoomOrFareOption("a2", "Private VIP Camp", "Private Land Cruiser + seating", 3200)
            )
        )
    )

    fun generateSmartItinerary(prompt: String): AiTripPlan {
        val low = prompt.lowercase()
        val dest = when {
            low.contains("udaipur") -> "Udaipur"
            low.contains("manali") -> "Manali"
            low.contains("dubai") -> "Dubai"
            low.contains("bali") -> "Bali"
            low.contains("tokyo") -> "Tokyo"
            else -> "Goa"
        }
        val budget = when (dest) {
            "Dubai" -> 58000
            "Tokyo" -> 82000
            "Bali" -> 42000
            "Udaipur" -> 26000
            "Manali" -> 19500
            else -> 24000
        }
        val days = when (dest) {
            "Manali" -> listOf(
                ItineraryDay(1, "Old Manali & River Cafes", listOf("Check into Cedar Ridge Chalet", "Walk Hadimba Temple forest trail", "Sunset dinner by Beas river")),
                ItineraryDay(2, "Solang Valley Snow Day", listOf("Paragliding or cable car ride", "Hot maggi & chai at viewpoint", "Evening bonfire lounge")),
                ItineraryDay(3, "Kasol / Naggar Day Trip", listOf("Explore Naggar Castle heritage art", "Local trout lunch", "Souvenir shopping at Mall Road"))
            )
            "Dubai" -> listOf(
                ItineraryDay(1, "Downtown Icons", listOf("Check in downtown suites", "Fountain show & skyline deck", "Evening promenade dinner")),
                ItineraryDay(2, "Desert Safari Adventure", listOf("Explore Al Fahidi old quarter", "Golden Dunes 4x4 safari", "BBQ dinner under the stars")),
                ItineraryDay(3, "Marina & Beachfront", listOf("Morning yacht cruise", "JBR beachfront lunch", "Sky lounge sunset views"))
            )
            "Bali" -> listOf(
                ItineraryDay(1, "Ubud Jungle Escape", listOf("Check into canopy pool villa", "Floating breakfast & spa", "Campuhan ridge sunset walk")),
                ItineraryDay(2, "Terraces & Waterfalls", listOf("Tegalalang rice terraces early AM", "Tirta Empul water temple", "Organic farm-to-table dinner")),
                ItineraryDay(3, "Uluwatu Cliffside", listOf("Beach club afternoon", "Uluwatu cliff sunset dance", "Seafood grill by the bay"))
            )
            else -> listOf(
                ItineraryDay(1, "Coastal Arrival & Sunset", listOf("Check into Azure Sands Resort", "Relax at infinity pool & Baga beach", "Goan seafood dinner at beach shack")),
                ItineraryDay(2, "Heritage & Water Sports", listOf("Fontainhas Latin Quarter walk", "Jet-ski & parasailing afternoon", "Sunset cruise on Mandovi river")),
                ItineraryDay(3, "South Goa Hidden Gems", listOf("Palolem serene beach morning", "Boutique cafe hopping in Assagao", "Farewell sunset cocktails"))
            )
        }
        return AiTripPlan(
            id = UUID.randomUUID().toString(),
            destination = dest,
            summary = "Curated 3-day $dest plan balancing top stays, local gems & free cancellation picks.",
            estimatedBudgetInr = budget,
            days = days
        )
    }
}
