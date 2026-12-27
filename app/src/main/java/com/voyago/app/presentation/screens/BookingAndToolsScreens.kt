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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voyago.app.data.catalog.TravelCatalog
import com.voyago.app.data.local.UserSession
import com.voyago.app.domain.model.AiTripPlan
import com.voyago.app.domain.model.BookingRecord
import com.voyago.app.domain.model.BookingStatus
import com.voyago.app.domain.model.CurrencyOption
import com.voyago.app.domain.model.TravelListing
import com.voyago.app.presentation.state.VoyagoUiState
import com.voyago.app.presentation.theme.EmeraldDeal
import com.voyago.app.presentation.theme.NavyDeep
import com.voyago.app.presentation.theme.RoyalBlue
import com.voyago.app.presentation.theme.SunsetGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    state: VoyagoUiState,
    onApplyPromo: (String) -> Unit,
    onUpdateUnits: (Int) -> Unit,
    onConfirm: (guestName: String, checkInLabel: String) -> Unit,
    onBack: () -> Unit
) {
    val listing = state.selectedListing ?: return
    val option = state.selectedOption ?: listing.options.firstOrNull()
    val units = state.filters.nightsOrUnits
    var guestName by remember { mutableStateOf("Ansh Gupta") }
    var checkIn by remember { mutableStateOf("Jan 18 – Jan ${18 + units}") }
    var promoDraft by remember { mutableStateOf("") }

    val unitPrice = listing.pricePerUnitInr + (option?.priceDeltaInr ?: 0)
    val subtotal = unitPrice * units
    val discount = when (state.promoCodeApplied) {
        "VOYAGO15" -> (subtotal * 0.15).toInt()
        "WELCOME10" -> (subtotal * 0.10).toInt()
        else -> 0
    }
    val taxes = ((subtotal - discount) * 0.12).toInt()
    val total = subtotal - discount + taxes
    val fmt = state.currency::format

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Confirm Booking") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(Color(listing.gradientStart), Color(listing.gradientEnd)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(listing.emoji, fontSize = 26.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(listing.title, style = MaterialTheme.typography.titleMedium)
                        Text(option?.name ?: "Standard", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${listing.city}, ${listing.country}", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                    }
                }
            }

            OutlinedTextField(
                value = guestName,
                onValueChange = { guestName = it },
                label = { Text("Primary guest name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = checkIn,
                onValueChange = { checkIn = it },
                label = { Text("Travel dates") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${listing.unitLabel.replaceFirstChar { it.uppercase() }}s", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { if (units > 1) onUpdateUnits(units - 1) }) { Text("−") }
                    Text("$units", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { onUpdateUnits(units + 1) }) { Text("+") }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = promoDraft,
                    onValueChange = { promoDraft = it },
                    placeholder = { Text("Promo code (try VOYAGO15)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Button(onClick = { onApplyPromo(promoDraft) }) { Text("Apply") }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Price Breakdown", style = MaterialTheme.typography.titleMedium)
                    PriceRow("${fmt(unitPrice)} × $units", fmt(subtotal))
                    if (discount > 0) PriceRow("Promo (${state.promoCodeApplied})", "−${fmt(discount)}", EmeraldDeal)
                    PriceRow("Taxes & fees (12%)", fmt(taxes))
                    Spacer(Modifier.height(4.dp))
                    PriceRow("Total", fmt(total), RoyalBlue, bold = true)
                }
            }

            Button(
                onClick = { onConfirm(guestName, checkIn) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Confirm & Get Voucher (${fmt(total)})", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, color: Color = Color.Unspecified, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
        Text(value, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, color = color)
    }
}

@Composable
fun TripsScreen(
    bookings: List<BookingRecord>,
    currency: CurrencyOption,
    onCancelBooking: (String) -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val filtered = bookings.filter {
        when (selectedTab) {
            0 -> it.status == BookingStatus.UPCOMING
            1 -> it.status == BookingStatus.CANCELLED
            else -> true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Your Trips", style = MaterialTheme.typography.headlineLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("Upcoming") })
            FilterChip(selected = selectedTab == 1, onClick = { selectedTab = 1 }, label = { Text("Cancelled") })
            FilterChip(selected = selectedTab == 2, onClick = { selectedTab = 2 }, label = { Text("All (${bookings.size})") })
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🧳", fontSize = 48.sp)
                    Text("No bookings here yet", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = onExplore) { Text("Explore Deals") }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered, key = { it.pnr }) { booking ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                    Text(booking.pnr, style = MaterialTheme.typography.labelLarge, color = RoyalBlue)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (booking.status == BookingStatus.UPCOMING) EmeraldDeal.copy(alpha = 0.14f) else Color.Gray.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        booking.status.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (booking.status == BookingStatus.UPCOMING) EmeraldDeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text("${booking.emoji} ${booking.title}", style = MaterialTheme.typography.titleMedium)
                            Text("${booking.city} · ${booking.optionName} · ${booking.checkInLabel}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Paid ${currency.format(booking.totalPaidInr)}", style = MaterialTheme.typography.titleMedium)
                                if (booking.status == BookingStatus.UPCOMING) {
                                    OutlinedButton(onClick = { onCancelBooking(booking.pnr) }) { Text("Cancel") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedScreen(
    wishlistIds: Set<String>,
    currency: CurrencyOption,
    onOpenListing: (TravelListing) -> Unit,
    onToggleWishlist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val saved = TravelCatalog.listings.filter { it.id in wishlistIds }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Saved Places (${saved.size})", style = MaterialTheme.typography.headlineLarge)
        if (saved.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("❤️", fontSize = 46.sp)
                    Text("Tap any heart to save stays or flights", style = MaterialTheme.typography.titleMedium)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(saved, key = { it.id }) { listing ->
                    ListingCard(
                        listing = listing,
                        currency = currency,
                        isSaved = true,
                        onClick = { onOpenListing(listing) },
                        onToggleSave = { onToggleWishlist(listing.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPlannerScreen(
    plans: List<AiTripPlan>,
    isGenerating: Boolean,
    currency: CurrencyOption,
    onGeneratePlan: (String) -> Unit,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val prompts = listOf("3-day Goa beach getaway", "3-day Manali snow trip", "3-day Dubai skyline tour", "3-day Bali jungle retreat")

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("AI Trip Planner") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    prompts.forEach { p ->
                        FilterChip(selected = false, onClick = { onGeneratePlan(p) }, label = { Text(p) })
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Plan a 3-day Udaipur trip…") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            onGeneratePlan(draft)
                            draft = ""
                        },
                        enabled = !isGenerating && draft.isNotBlank()
                    ) {
                        if (isGenerating) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.AutoAwesome, contentDescription = "Plan")
                    }
                }
            }

            items(plans, key = { it.id }) { plan ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("✨ ${plan.destination} Itinerary", style = MaterialTheme.typography.titleLarge)
                            Text(currency.format(plan.estimatedBudgetInr), style = MaterialTheme.typography.titleMedium, color = EmeraldDeal)
                        }
                        Text(plan.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        plan.days.forEach { day ->
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Day ${day.dayNumber}: ${day.title}", style = MaterialTheme.typography.titleMedium)
                                    day.activities.forEach { act ->
                                        Text("• $act", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileRewardsScreen(
    state: VoyagoUiState,
    session: UserSession,
    bookingCount: Int,
    onSelectCurrency: (CurrencyOption) -> Unit,
    onSaveApiUrl: (String) -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onLogout: () -> Unit,
    onSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = when {
        state.rewardsPoints >= 5000 -> "Platinum"
        state.rewardsPoints >= 2000 -> "Gold"
        else -> "Silver"
    }
    val nextGoal = if (state.rewardsPoints >= 5000) 10000 else if (state.rewardsPoints >= 2000) 5000 else 2000
    var apiUrl by remember(session.apiBaseUrl) { mutableStateOf(session.apiBaseUrl) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Rewards & Profile", style = MaterialTheme.typography.headlineLarge)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(NavyDeep, RoyalBlue)))
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Loyalty, contentDescription = null, tint = SunsetGold)
                    Text("Voyago $tier Member", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                Text("${"%,d".format(state.rewardsPoints)} points available", style = MaterialTheme.typography.headlineMedium, color = SunsetGold)
                LinearProgressIndicator(
                    progress = { (state.rewardsPoints.toFloat() / nextGoal).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = SunsetGold,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Text("$bookingCount booked trips · Save 15% with code VOYAGO15", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Display Currency", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyOption.entries.forEach { curr ->
                    FilterChip(
                        selected = state.currency == curr,
                        onClick = { onSelectCurrency(curr) },
                        label = { Text("${curr.symbol} ${curr.code}") }
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Full-Stack Account & Backend API", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = apiUrl,
                    onValueChange = { apiUrl = it },
                    label = { Text("Backend HTTPS URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedButton(onClick = { onSaveApiUrl(apiUrl) }) { Text("Save API URL") }

                if (session.isSignedIn) {
                    Text("Signed in as ${session.userName} (${session.userEmail})", style = MaterialTheme.typography.bodyMedium, color = EmeraldDeal)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onSync) { Text("Sync Trips") }
                        OutlinedButton(onClick = onLogout) { Text("Sign Out") }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isRegister, onClick = { isRegister = false }, label = { Text("Sign In") })
                        FilterChip(selected = isRegister, onClick = { isRegister = true }, label = { Text("Register") })
                    }
                    if (isRegister) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password (6+ chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Button(
                        enabled = !state.isAuthBusy && email.isNotBlank() && password.length >= 6,
                        onClick = { if (isRegister) onRegister(name, email, password) else onLogin(email, password) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isAuthBusy) "Connecting…" else if (isRegister) "Create Account" else "Sign In")
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("About Voyago Full-Stack", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Kotlin + Jetpack Compose + Hilt + Room + Retrofit 2 + Node.js/Express + SQLite + JWT Auth + Gemini AI Trip Planner.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
