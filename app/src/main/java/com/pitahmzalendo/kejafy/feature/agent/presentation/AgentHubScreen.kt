package com.pitahmzalendo.kejafy.feature.agent.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.ui.components.SignInRequired
import com.pitahmzalendo.kejafy.ui.components.formatCount
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaMintBright

private val Danger = Color(0xFFE5484D)

@Composable
fun AgentHubScreen(
    state: AgentHubUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onSignInClick: () -> Unit,
    onSignInAgainClick: () -> Unit,
    onFormChange: ((ApplicationForm) -> ApplicationForm) -> Unit,
    newCaptureUri: () -> Uri,
    onSubmitApplication: () -> Unit,
    onFilterChange: (ListingFilter) -> Unit,
    onNewListingClick: () -> Unit,
    onListingClick: (Long) -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    val content = state.content
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = when (content) {
                    is AgentHubContent.Dashboard -> "Your listings"
                    is AgentHubContent.Apply -> "Become an agent"
                    else -> "Agent"
                },
                onBackClick = onBackClick
            )
            when (content) {
                AgentHubContent.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                AgentHubContent.SignInNeeded -> SignInRequired(
                    icon = Icons.Rounded.Storefront,
                    title = "List your property",
                    body = "Sign in to apply as an agent and start listing homes.",
                    onSignInClick = onSignInClick
                )
                is AgentHubContent.Error -> StatusMessage(Icons.Rounded.CloudOff, "Something went wrong", content.message, "Try again", onRetry)
                is AgentHubContent.Apply -> ApplyContent(content.previousRejection, state, onFormChange, newCaptureUri, onSubmitApplication)
                AgentHubContent.UnderReview -> StatusMessage(
                    Icons.Rounded.HourglassTop,
                    "Application under review",
                    "Our team checks every agent's ID to keep KejaFy safe. This usually takes 1–2 working days.",
                    "Check status",
                    onRetry
                )
                AgentHubContent.ApprovedSignInAgain -> StatusMessage(
                    Icons.Rounded.Verified,
                    "You're approved!",
                    "Sign out and back in once to switch on your agent tools.",
                    "Sign in again",
                    onSignInAgainClick
                )
                is AgentHubContent.Dashboard -> Dashboard(content.listings, state.filter, onFilterChange, onListingClick)
            }
        }

        if (content is AgentHubContent.Dashboard) {
            ExtendedFloatingActionButton(
                onClick = onNewListingClick,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("New listing", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            )
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TopBar(title: String, onBackClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}

// ----------------------------------------------------------------------
// Apply
// ----------------------------------------------------------------------

@Composable
private fun ApplyContent(
    previousRejection: String?,
    state: AgentHubUiState,
    onFormChange: ((ApplicationForm) -> ApplicationForm) -> Unit,
    newCaptureUri: () -> Uri,
    onSubmit: () -> Unit
) {
    val form = state.form
    var pendingSelfie by remember { mutableStateOf<Uri?>(null) }
    val pickFront = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFormChange { it.copy(idFront = uri) }
    }
    val pickBack = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFormChange { it.copy(idBack = uri) }
    }
    val takeSelfie = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingSelfie
        if (saved && uri != null) onFormChange { it.copy(selfie = uri) }
    }
    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(KejaForestNight, KejaForest)))
                .padding(22.dp)
        ) {
            Text("List homes on KejaFy", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(6.dp))
            Text(
                "Reach people actively looking to rent and buy, with video tours they actually watch.",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            Perk(Icons.Rounded.Videocam, "Post video tours straight from your phone")
            Perk(Icons.Rounded.Verified, "A verified badge buyers and renters trust")
            Perk(Icons.Rounded.ChatBubble, "Chat with serious, subscribed clients")
        }

        if (previousRejection != null) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Danger.copy(alpha = 0.08f))
                    .border(1.dp, Danger.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = Danger)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Your last application wasn't approved", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(previousRejection, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Verify your identity", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        Text(
            "We check every agent so clients know who they're dealing with.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = form.idNumber,
            onValueChange = { value -> onFormChange { it.copy(idNumber = value.filter { c -> c.isLetterOrDigit() }.take(20)) } },
            label = { Text("National ID or passport number") },
            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DocumentTile("ID front", required = true, uri = form.idFront, icon = Icons.Rounded.Badge, modifier = Modifier.weight(1f)) {
                pickFront.launch(imageOnly)
            }
            DocumentTile("ID back", required = false, uri = form.idBack, icon = Icons.Rounded.Badge, modifier = Modifier.weight(1f)) {
                pickBack.launch(imageOnly)
            }
            DocumentTile("Selfie", required = true, uri = form.selfie, icon = Icons.Rounded.Face, modifier = Modifier.weight(1f)) {
                newCaptureUri().also { pendingSelfie = it; takeSelfie.launch(it) }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "Stored privately. Only KejaFy's review team can see these.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onSubmit,
            enabled = form.isComplete && !state.isSubmitting,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(10.dp))
                Text(state.submitProgress ?: "Sending…")
            } else {
                Text("Submit application", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Perk(icon: ImageVector, text: String) {
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = KejaMintBright, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DocumentTile(label: String, required: Boolean, uri: Uri?, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(if (uri != null) 2.dp else 1.dp, if (uri != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (uri != null) {
                AsyncImage(model = uri, contentDescription = label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(Color.White, CircleShape)
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(if (label == "Selfie") Icons.Rounded.AddAPhoto else icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(if (label == "Selfie") "Take photo" else "Add photo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label + if (required) "" else " (optional)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ----------------------------------------------------------------------
// Dashboard
// ----------------------------------------------------------------------

@Composable
private fun Dashboard(listings: List<AgentListing>, filter: ListingFilter, onFilterChange: (ListingFilter) -> Unit, onListingClick: (Long) -> Unit) {
    if (listings.isEmpty()) {
        StatusMessage(
            Icons.Rounded.HomeWork,
            "List your first property",
            "Add the details, record a short video tour and send it for review. It goes live once approved.",
            null,
            null
        )
        return
    }
    val shown = listings.filter { filter.statuses == null || it.status in filter.statuses }
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            StatsRow(listings)
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ListingFilter.entries.forEach { option ->
                    val count = listings.count { option.statuses == null || it.status in option.statuses }
                    val selected = option == filter
                    Text(
                        "${option.label}  $count",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
                            .clickable { onFilterChange(option) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                Text(
                    "Nothing here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
        items(shown, key = { it.id }) { ListingCard(it) { onListingClick(it.id) } }
    }
}

@Composable
private fun StatsRow(listings: List<AgentListing>) {
    val stats = listOf(
        Triple(Icons.Rounded.HomeWork, listings.count { it.status == ListingStatus.PUBLISHED }.toLong(), "Live"),
        Triple(Icons.Rounded.Visibility, listings.sumOf { it.viewCount }, "Views"),
        Triple(Icons.Rounded.Favorite, listings.sumOf { it.likeCount }, "Likes"),
        Triple(Icons.Rounded.ChatBubble, listings.sumOf { it.commentCount }, "Questions")
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.forEach { (icon, value, label) ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.height(6.dp))
                Text(formatCount(value), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ListingCard(listing: AgentListing, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            Modifier
                .size(width = 86.dp, height = 112.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(KejaForest, KejaForestNight))),
            contentAlignment = Alignment.Center
        ) {
            val thumb = listing.videos.firstOrNull()?.thumbnailUrl
            if (thumb != null) {
                AsyncImage(model = thumb, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White.copy(alpha = 0.6f))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            StatusBadge(listing.status)
            Spacer(Modifier.height(6.dp))
            Text(listing.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(listing.neighbourhood, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(formatPrice(listing.price), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            if (listing.status == ListingStatus.REJECTED && listing.rejectionReason != null) {
                Text(listing.rejectionReason, style = MaterialTheme.typography.bodySmall, color = Danger, maxLines = 2, overflow = TextOverflow.Ellipsis)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MiniStat(Icons.Rounded.Visibility, listing.viewCount)
                    MiniStat(Icons.Rounded.Favorite, listing.likeCount)
                    MiniStat(Icons.Rounded.ChatBubble, listing.commentCount)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: ListingStatus) {
    val (label, color) = when (status) {
        ListingStatus.DRAFT -> "Draft" to MaterialTheme.colorScheme.onSurfaceVariant
        ListingStatus.PENDING_REVIEW -> "In review" to Color(0xFF9A5B00)
        ListingStatus.PUBLISHED -> "Live" to MaterialTheme.colorScheme.primary
        ListingStatus.REJECTED -> "Changes needed" to Danger
        ListingStatus.ARCHIVED -> "Archived" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (status == ListingStatus.PENDING_REVIEW) KejaAmber else color)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun MiniStat(icon: ImageVector, value: Long) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(3.dp))
        Text(formatCount(value), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatusMessage(icon: ImageVector, title: String, body: String, action: String?, onAction: (() -> Unit)?) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(28.dp))
            OutlinedButton(onClick = onAction, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(50.dp)) {
                Text(action, fontWeight = FontWeight.Bold)
            }
        }
    }
}
