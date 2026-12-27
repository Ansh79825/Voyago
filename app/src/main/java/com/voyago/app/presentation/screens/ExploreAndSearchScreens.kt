package com.voyago.app.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voyago.app.data.catalog.TravelCatalog
import com.voyago.app.domain.model.CurrencyOption
import com.voyago.app.domain.model.RoomOrFareOption
import com.voyago.app.domain.model.SearchFilters
import com.voyago.app.domain.model.SortOption
import com.voyago.app.domain.model.TravelCategory
import com.voyago.app.domain.model.TravelListing
import com.voyago.app.presentation.state.VoyagoUiState
import com.voyago.app.presentation.theme.EmeraldDeal
import com.voyago.app.presentation.theme.NavyDeep
import com.voyago.app.presentation.theme.RoyalBlue
import com.voyago.app.presentation.theme.SunsetGold

@Composable
fun HomeExploreScreen(
    state: VoyagoUiState,
    wishlistIds: Set<String>,
    onSelectCategory: (TravelCategory) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDestination: (String) -> Unit,
    onOpenListing: (TravelListing) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenAiPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deals = TravelCatalog.listings.filter { it.isMemberDeal }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Navy Brand Header + Search Box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(NavyDeep, Color(0xFF1E3A8A))))
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SunsetGold,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("V", fontWeight = FontWeight.ExtraBold, color = NavyDeep, fontSize = 18.sp)
                                }
                            }
                            Text("Voyago", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                "★ ${"%,d".format(state.rewardsPoints)} pts",
                                style = MaterialTheme.typography.labelMedium,
                                color = SunsetGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        "Where to next?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )

                    // Category Pills
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TravelCategory.entries.forEach { cat ->
                            val selected = state.filters.category == cat
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.clickable { onSelectCategory(cat) }
                            ) {
                                Text(
                                    "${cat.emoji} ${cat.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) NavyDeep else Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Search Bar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSearch() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = RoyalBlue)
                            Text(
                                text = state.filters.query.ifBlank { "Search Goa, Dubai, Bali, Flights…" },
                                color = Color(0xFF475569),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }

        // AI Trip Planner Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clickable { onOpenAiPlanner() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = RoyalBlue,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Trip Planner", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Build a 3-day itinerary with budget estimates in seconds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Trending Destinations
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Trending Destinations",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(TravelCatalog.trendingDestinations) { (city, vibe, colors) ->
                        Box(
                            modifier = Modifier
                                .size(width = 148.dp, height = 166.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.linearGradient(listOf(Color(colors.first), Color(colors.second))))
                                .clickable { onOpenDestination(city) }
                                .padding(14.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Text(city, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Text(vibe, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }
        }

        // Member Flash Deals
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Member Price Deals", style = MaterialTheme.typography.titleLarge)
                Text("Use promo code VOYAGO15 at checkout for extra 15% off", style = MaterialTheme.typography.bodyMedium, color = EmeraldDeal)
            }
        }

        items(deals, key = { it.id }) { listing ->
            ListingCard(
                listing = listing,
                currency = state.currency,
                isSaved = listing.id in wishlistIds,
                onClick = { onOpenListing(listing) },
                onToggleSave = { onToggleWishlist(listing.id) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
    state: VoyagoUiState,
    results: List<TravelListing>,
    wishlistIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onUpdateFilters: ((SearchFilters) -> SearchFilters) -> Unit,
    onOpenListing: (TravelListing) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onBack: () -> Unit
) {
    val f = state.filters
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    OutlinedTextField(
                        value = f.query,
                        onValueChange = onQueryChange,
                        placeholder = { Text("City, stay, or flight…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = f.freeCancellationOnly,
                    onClick = { onUpdateFilters { it.copy(freeCancellationOnly = !it.freeCancellationOnly) } },
                    label = { Text("Free Cancellation") }
                )
                FilterChip(
                    selected = f.breakfastOnly,
                    onClick = { onUpdateFilters { it.copy(breakfastOnly = !it.breakfastOnly) } },
                    label = { Text("Breakfast") }
                )
                FilterChip(
                    selected = f.memberDealsOnly,
                    onClick = { onUpdateFilters { it.copy(memberDealsOnly = !it.memberDealsOnly) } },
                    label = { Text("Member Deals") }
                )
                SortOption.entries.forEach { sort ->
                    FilterChip(
                        selected = f.sortBy == sort,
                        onClick = { onUpdateFilters { it.copy(sortBy = sort) } },
                        label = { Text(sort.label) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${results.size} ${f.category.label.lowercase()} found",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(results, key = { it.id }) { listing ->
                    ListingCard(
                        listing = listing,
                        currency = state.currency,
                        isSaved = listing.id in wishlistIds,
                        onClick = { onOpenListing(listing) },
                        onToggleSave = { onToggleWishlist(listing.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ListingCard(
    listing: TravelListing,
    currency: CurrencyOption,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .background(Brush.linearGradient(listOf(Color(listing.gradientStart), Color(listing.gradientEnd))))
                    .padding(14.dp)
            ) {
                Text(listing.emoji, fontSize = 48.sp, modifier = Modifier.align(Alignment.Center))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    if (listing.discountPercent > 0) {
                        Surface(shape = RoundedCornerShape(8.dp), color = SunsetGold) {
                            Text(
                                "${listing.discountPercent}% OFF",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else Spacer(Modifier.width(1.dp))

                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.36f))
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) Color(0xFFFB7185) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${listing.city}, ${listing.country}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(15.dp))
                        Text("${listing.rating} (${listing.reviewCount})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Text(listing.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(listing.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                if (listing.freeCancellation) {
                    Text("✓ Free cancellation", style = MaterialTheme.typography.labelMedium, color = EmeraldDeal)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (listing.originalPriceInr > listing.pricePerUnitInr) {
                        Text(
                            currency.format(listing.originalPriceInr),
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        currency.format(listing.pricePerUnitInr),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        " / ${listing.unitLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    listing: TravelListing,
    selectedOption: RoomOrFareOption?,
    currency: CurrencyOption,
    isSaved: Boolean,
    onSelectOption: (RoomOrFareOption) -> Unit,
    onToggleWishlist: () -> Unit,
    onReserve: () -> Unit,
    onBack: () -> Unit
) {
    val activePrice = listing.pricePerUnitInr + (selectedOption?.priceDeltaInr ?: 0)
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(listing.city) },
                actions = {
                    IconButton(onClick = onToggleWishlist) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) Color(0xFFFB7185) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(currency.format(activePrice), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text("per ${listing.unitLabel} + taxes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = onReserve,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text("Reserve Now", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(Color(listing.gradientStart), Color(listing.gradientEnd)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(listing.emoji, fontSize = 72.sp)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(listing.title, style = MaterialTheme.typography.headlineMedium)
                    Text("${listing.subtitle} · ${listing.city}, ${listing.country}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(8.dp), color = EmeraldDeal) {
                            Text("${listing.rating} / 10", style = MaterialTheme.typography.labelLarge, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                        Text("Exceptional · ${listing.reviewCount} verified reviews", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Text("Amenities & Highlights", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listing.amenities.forEach { amenity ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldDeal, modifier = Modifier.size(15.dp))
                                Text(amenity, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            item {
                Text("Choose Your Option", style = MaterialTheme.typography.titleMedium)
            }

            items(listing.options, key = { it.id }) { opt ->
                val isSelected = selectedOption?.id == opt.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) RoyalBlue else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectOption(opt) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isSelected, onClick = { onSelectOption(opt) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(opt.name, style = MaterialTheme.typography.titleMedium)
                            Text(opt.perks, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            if (opt.priceDeltaInr == 0) "Included" else "+${currency.format(opt.priceDeltaInr)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlue
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Guest Rating Breakdown", style = MaterialTheme.typography.titleMedium)
                        RatingBarRow("Cleanliness", listing.cleanlinessScore)
                        RatingBarRow("Location", listing.locationScore)
                        RatingBarRow("Service", listing.serviceScore)
                        RatingBarRow("Value", listing.valueScore)
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingBarRow(label: String, score: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("$score", style = MaterialTheme.typography.labelLarge)
        }
        LinearProgressIndicator(
            progress = { (score / 10.0).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}
