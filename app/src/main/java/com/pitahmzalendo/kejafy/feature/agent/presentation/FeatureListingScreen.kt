package com.pitahmzalendo.kejafy.feature.agent.presentation

import com.pitahmzalendo.kejafy.feature.profile.presentation.CardSheetOutcome
import com.pitahmzalendo.kejafy.feature.profile.presentation.CardSheetHost
import com.pitahmzalendo.kejafy.feature.profile.presentation.isBusy
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage
import com.pitahmzalendo.kejafy.feature.profile.presentation.MpesaCheckout
import com.pitahmzalendo.kejafy.feature.profile.presentation.PaymentPhase
import com.pitahmzalendo.kejafy.feature.profile.presentation.formatInstant
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaInk

@Composable
fun FeatureListingScreen(
    state: FeatureListingUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onSelect: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit,
    onDone: () -> Unit,
    onPayByCard: () -> Unit = {},
    onCardSheetPresented: () -> Unit = {},
    onCardOutcome: (CardSheetOutcome) -> Unit = {}
) {
    CardSheetHost(state.payment, onCardSheetPresented, onCardOutcome)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(14.dp))
            Text("Feature your listing", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        val listing = state.listing
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null || listing == null -> Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.error.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 40.dp))
                TextButton(onClick = onRetry) { Text("Try again") }
            }
            state.payment is PaymentPhase.Succeeded -> Success(listing, state.payment.receipt, onDone)
            else -> Content(state, listing, onSelect, onPhoneChange, onPay, onCancelWaiting, onTryAgain, onPayByCard)
        }
    }
}

@Composable
private fun Content(
    state: FeatureListingUiState,
    listing: AgentListing,
    onSelect: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit,
    onPayByCard: () -> Unit
) {
    val busy = state.payment.isBusy
    val selected = state.selected
    val isLive = listing.status == ListingStatus.PUBLISHED && !listing.flaggedForReview
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        ListingSummary(listing)

        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(KejaForestNight, KejaForest)))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(KejaAmber), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = KejaInk, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("Get seen first", color = Color.White, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Featured listings show at the top of the feed and search, with a ★ Featured badge. Buying again adds more days.",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (!isLive) {
            Spacer(Modifier.height(20.dp))
            Text(
                "Only live listings can be featured. Once this one is approved and published, come back here.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }
        if (state.packages.isEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("Featuring isn't on sale right now.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@Column
        }

        Spacer(Modifier.height(24.dp))
        Text("Choose how long", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            state.packages.forEach { pkg ->
                PackageCard(pkg, selected = pkg.code == selected?.code, enabled = !busy) { onSelect(pkg.code) }
            }
        }

        Spacer(Modifier.height(24.dp))
        MpesaCheckout(
            phone = state.phone,
            onPhoneChange = onPhoneChange,
            payment = state.payment,
            amountLabel = selected?.let { formatPrice(Money(it.amount, it.currency)) },
            payLabel = selected?.let { "Pay ${formatPrice(Money(it.amount, it.currency))} to feature" } ?: "Pay with M-Pesa",
            canPay = selected != null,
            onPay = onPay,
            onCancelWaiting = onCancelWaiting,
            onTryAgain = onTryAgain,
            onPayByCard = onPayByCard
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Featuring is separate from your seller plan and doesn't renew automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ListingSummary(listing: AgentListing) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(width = 64.dp, height = 80.dp).clip(RoundedCornerShape(14.dp)).background(KejaForest),
            contentAlignment = Alignment.Center
        ) {
            val thumb = listing.videos.firstOrNull()?.thumbnailUrl
            if (thumb != null) AsyncImage(thumb, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White.copy(alpha = 0.6f))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(listing.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(listing.neighbourhood, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            if (listing.isFeatured) {
                Text(
                    "★ Featured until ${formatInstant(listing.featuredUntil) ?: "—"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF9A5B00)
                )
            } else {
                StatusBadge(listing.status)
            }
        }
    }
}

@Composable
private fun PackageCard(pkg: FeaturedPackage, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(pkg.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            pkg.description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(formatPrice(Money(pkg.amount, pkg.currency)), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("${pkg.durationDays} ${if (pkg.durationDays == 1) "day" else "days"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Success(listing: AgentListing, receipt: String?, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Your listing is featured", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            listOfNotNull(
                formatInstant(listing.featuredUntil)?.let { "It shows first in the feed until $it." },
                receipt?.let { "M-Pesa receipt $it." }
            ).joinToString(" ").ifBlank { "It now shows first in the feed." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Button(onClick = onDone, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(52.dp)) {
            Text("Back to my listings", fontWeight = FontWeight.Bold)
        }
    }
}
