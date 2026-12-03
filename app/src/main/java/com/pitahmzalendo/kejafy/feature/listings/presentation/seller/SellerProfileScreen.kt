package com.pitahmzalendo.kejafy.feature.listings.presentation.seller

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminTopBar
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.feature.listings.domain.model.SellerProfile
import com.pitahmzalendo.kejafy.ui.components.ListingResultCard
import com.pitahmzalendo.kejafy.ui.components.ReportDialog
import com.pitahmzalendo.kejafy.ui.components.SellerReportReasons
import com.pitahmzalendo.kejafy.ui.components.VerifiedBlue
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber

@Composable
fun SellerProfileScreen(
    state: SellerProfileUiState,
    isSignedIn: Boolean,
    savedIds: Set<Long>,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    onRetry: () -> Unit,
    onListingClick: (PropertyListing) -> Unit,
    onSaveClick: (PropertyListing) -> Unit,
    onLoadMore: () -> Unit,
    onReport: (ReportReason, String?) -> Unit,
    onMessageShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }
    var reporting by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            AdminTopBar(
                title = state.profile?.name ?: "Seller",
                subtitle = state.profile?.sellerType?.label,
                onBackClick = onBackClick
            ) {
                if (state.profile != null) {
                    IconButton(onClick = { if (isSignedIn) reporting = true else onSignInClick() }) {
                        Icon(Icons.Rounded.Flag, contentDescription = "Report this seller", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            val profile = state.profile
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                profile == null && state.notFound -> Message(
                    Icons.Rounded.PersonOff,
                    "This seller isn't on KejaFy right now. Their account may be paused or closed.",
                    "Go back",
                    onBackClick
                )
                profile == null -> Message(Icons.Rounded.PersonOff, state.error ?: "Couldn't load this seller.", "Try again", onRetry)
                else -> Content(state, profile, isSignedIn, savedIds, onSignInClick, onListingClick, onSaveClick, onLoadMore)
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }

    if (reporting) {
        ReportDialog(
            title = "Report this seller",
            reasons = SellerReportReasons,
            onDismiss = { reporting = false }
        ) { reason, details ->
            reporting = false
            onReport(reason, details)
        }
    }
}

@Composable
private fun Content(
    state: SellerProfileUiState,
    profile: SellerProfile,
    isSignedIn: Boolean,
    savedIds: Set<Long>,
    onSignInClick: () -> Unit,
    onListingClick: (PropertyListing) -> Unit,
    onSaveClick: (PropertyListing) -> Unit,
    onLoadMore: () -> Unit
) {
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, state.nextCursor) { if (nearEnd && state.nextCursor != null) onLoadMore() }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item { Header(profile) }
        if (profile.isLocked && !isSignedIn) {
            item { SignInCard(onSignInClick) }
        }
        item {
            Column {
                Text("Listings", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "To message ${profile.name.substringBefore(' ')}, open a listing and tap Chat with seller.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (state.listings.isEmpty()) {
            item {
                Text(
                    "No live listings right now.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }
        }
        items(state.listings, key = { it.id }) { listing ->
            ListingResultCard(
                listing = listing,
                isSaved = listing.id in savedIds,
                onSaveClick = { onSaveClick(listing) },
                onClick = { onListingClick(listing) }
            )
        }
        if (state.isLoadingMore) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(28.dp)) }
            }
        }
    }
}

@Composable
private fun Header(profile: SellerProfile) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SellerAvatar(profile.name, profile.avatarUrl, size = 88)
        Spacer(Modifier.height(12.dp))
        Text(profile.name, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            profile.sellerType?.let { Chip(it.label, null, MaterialTheme.colorScheme.primary) }
            Chip("ID checked", Icons.Rounded.VerifiedUser, VerifiedBlue)
        }
        profile.memberSince?.let {
            Text(
                "On KejaFy since $it",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(profile.liveListings, if (profile.liveListings == 1L) "Live listing" else "Live listings", Modifier.weight(1f))
            Stat(profile.verifiedListings, "Verified by KejaFy", Modifier.weight(1f))
        }
    }
}

/** The seller's photo, or their initials on a tinted circle. */
@Composable
fun SellerAvatar(name: String, avatarUrl: String?, size: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        val initials = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
        Text(
            initials.ifBlank { "K" },
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            style = if (size >= 64) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium
        )
        avatarUrl?.let { AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

@Composable
private fun Chip(text: String, icon: ImageVector?, color: Color) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Icon(it, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Stat(value: Long, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SignInCard(onSignInClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(KejaAmber.copy(alpha = 0.16f))
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF9A5B00), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "Sign in free to see their full name, prices and locations.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onSignInClick) { Text("Sign in") }
    }
}

@Composable
private fun Message(icon: ImageVector, text: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onAction) { Text(action) }
    }
}

/** "Listed by" row on a listing; opens the seller's profile. */
@Composable
fun ListedByRow(name: String?, avatarUrl: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val shown = name?.takeIf { it.isNotBlank() }
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SellerAvatar(shown ?: "", avatarUrl, size = 44)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Listed by", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                shown ?: "A KejaFy seller",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
        Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("View profile", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}
