package com.pitahmzalendo.kejafy.feature.listings.presentation.details

import com.pitahmzalendo.kejafy.ui.components.ReportDialog
import com.pitahmzalendo.kejafy.ui.components.VerifiedBlue
import com.pitahmzalendo.kejafy.ui.components.VerifiedBadge
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyMedia
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.components.AdminFeatureCard
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.components.LivingHereSection
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.components.NearbySection
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.components.QuestionsSection
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.components.SectionHeader
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.components.SurfaceCard
import com.pitahmzalendo.kejafy.feature.reels.presentation.components.ReelPlayer
import com.pitahmzalendo.kejafy.ui.components.LightSystemBarIcons
import com.pitahmzalendo.kejafy.ui.components.formatCount
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.feature.listings.presentation.seller.ListedByRow
import com.pitahmzalendo.kejafy.ui.components.label
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaInk

private val HeaderHeight = 460.dp

@Composable
fun PropertyDetailsScreen(
    state: PropertyDetailsUiState,
    isSignedIn: Boolean,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    onUnlockClick: () -> Unit,
    onChatClick: () -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    onLikeClick: () -> Unit,
    onReport: (ReportReason, String?) -> Unit,
    onPostComment: (String) -> Unit,
    onReplyTo: (ListingComment?) -> Unit,
    isAdmin: Boolean = false,
    onSetFeatured: (Int?) -> Unit = {},
    onAdminToolsClick: () -> Unit = {},
    currentUserId: Long? = null,
    onDeleteComment: (ListingComment) -> Unit = {},
    onSellerClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    val listing = state.listing
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            listing != null -> Details(
                state = state,
                listing = listing,
                isSignedIn = isSignedIn,
                onBackClick = onBackClick,
                onSignInClick = onSignInClick,
                onUnlockClick = onUnlockClick,
                onChatClick = onChatClick,
                isSaved = isSaved,
                onSaveClick = onSaveClick,
                onLikeClick = onLikeClick,
                onReport = onReport,
                onPostComment = onPostComment,
                onReplyTo = onReplyTo,
                isAdmin = isAdmin,
                onSetFeatured = onSetFeatured,
                onAdminToolsClick = onAdminToolsClick,
                currentUserId = currentUserId,
                onDeleteComment = onDeleteComment,
                onSellerClick = onSellerClick
            )
            state.isLoading -> {
                LightSystemBarIcons()
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(KejaForestNight, KejaForest))),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
                TopBar(title = null, solid = false, onBackClick = onBackClick, onShareClick = null)
            }
            else -> {
                ErrorState(state.error.orEmpty(), onRetry)
                TopBar(title = null, solid = true, onBackClick = onBackClick, onShareClick = null)
            }
        }

        SnackbarHost(
            snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp)
        )
    }
}

@Composable
private fun Details(
    state: PropertyDetailsUiState,
    listing: PropertyListing,
    isSignedIn: Boolean,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    onUnlockClick: () -> Unit,
    onChatClick: () -> Unit,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    onLikeClick: () -> Unit,
    onReport: (ReportReason, String?) -> Unit,
    onPostComment: (String) -> Unit,
    onReplyTo: (ListingComment?) -> Unit,
    isAdmin: Boolean,
    onSetFeatured: (Int?) -> Unit,
    onAdminToolsClick: () -> Unit,
    currentUserId: Long?,
    onDeleteComment: (ListingComment) -> Unit,
    onSellerClick: (Long) -> Unit
) {
    val context = LocalContext.current
    var reporting by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val headerPx = with(LocalDensity.current) { (HeaderHeight - 96.dp).toPx() }
    val collapsed = scroll.value > headerPx
    // Dark icons once the white content sits under the status bar.
    LightSystemBarIcons(enabled = !collapsed)

    val share = {
        val text = if (listing.isLocked) "Check out this home on KejaFy"
        else "${listing.title} in ${listing.location.neighbourhood ?: "Kenya"} on KejaFy"
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }, null))
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
        ) {
            MediaHeader(listing.media.filterIsInstance<PropertyMedia.Video>())
            Column(
                Modifier
                    .offset(y = (-28).dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp)
                    .padding(top = 24.dp)
            ) {
                if (listing.isLocked) LockedSummary() else Summary(listing)
                Spacer(Modifier.height(18.dp))
                StatsRow(listing)

                if (listing.isLocked) {
                    Spacer(Modifier.height(20.dp))
                    UnlockCard(isSignedIn, if (isSignedIn) onUnlockClick else onSignInClick)
                }

                if (isAdmin) {
                    Spacer(Modifier.height(20.dp))
                    AdminFeatureCard(listing.isFeatured, state.isUpdatingFeature, onSetFeatured, onAdminToolsClick)
                }

                listing.agent?.let { seller ->
                    Spacer(Modifier.height(20.dp))
                    ListedByRow(seller.name, seller.profileImageUrl, onClick = { onSellerClick(seller.id) })
                }

                listing.description?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(28.dp))
                    About(it)
                }

                Spacer(Modifier.height(28.dp))
                LivingHereSection(listing.environmentScore)

                if (listing.amenities.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    NearbySection(listing.amenities)
                }

                Spacer(Modifier.height(28.dp))
                LocationSection(listing) {
                    val uri = "geo:${listing.location.latitude},${listing.location.longitude}" +
                            "?q=${listing.location.latitude},${listing.location.longitude}(${Uri.encode(listing.title)})"
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri.toUri()))
                    } catch (_: ActivityNotFoundException) {
                        // No maps app installed; nothing sensible to open.
                    }
                }

                Spacer(Modifier.height(28.dp))
                QuestionsSection(
                    comments = state.comments,
                    totalCount = listing.commentCount,
                    needsSignIn = state.commentsNeedSignIn,
                    isSignedIn = isSignedIn,
                    replyingTo = state.replyingTo,
                    isPosting = state.isPostingComment,
                    postedCount = state.postedCount,
                    onPost = onPostComment,
                    onReplyTo = onReplyTo,
                    onSignInClick = onSignInClick,
                    canDelete = { c -> isAdmin || (currentUserId != null && c.authorId == currentUserId) },
                    onDelete = onDeleteComment
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier
                        .clip(CircleShape)
                        .clickable { if (isSignedIn) reporting = true else onSignInClick() }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Report this listing", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Room for the bottom bar.
                Spacer(Modifier.height(140.dp))
            }
        }

        TopBar(
            title = if (collapsed) (if (listing.isLocked) "Home on KejaFy" else listing.title) else null,
            solid = collapsed,
            onBackClick = onBackClick,
            onShareClick = share,
            liked = listing.likedByMe,
            onLikeClick = onLikeClick,
            saved = isSaved,
            onSaveClick = onSaveClick
        )

        if (reporting) {
            ReportDialog(
                title = "Report this listing",
                reasons = ReportReason.entries.filter { it != ReportReason.IMPERSONATING_AGENT },
                onDismiss = { reporting = false }
            ) { reason, details ->
                reporting = false
                onReport(reason, details)
            }
        }

        BottomBar(
            listing = listing,
            isSignedIn = isSignedIn,
            isStartingChat = state.isStartingChat,
            onSignInClick = onSignInClick,
            onUnlockClick = onUnlockClick,
            onChatClick = onChatClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------------------------
// Header & bars
// ----------------------------------------------------------------------

@Composable
private fun MediaHeader(videos: List<PropertyMedia.Video>) {
    val pager = rememberPagerState(pageCount = { videos.size.coerceAtLeast(1) })
    Box(
        Modifier
            .fillMaxWidth()
            .height(HeaderHeight)
            .background(Brush.verticalGradient(listOf(KejaForestNight, KejaForest)))
    ) {
        if (videos.isNotEmpty()) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                val video = videos[page]
                ReelPlayer(videoUrl = video.url, thumbnailUrl = video.thumbnailUrl, isActive = pager.currentPage == page)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent)))
        )
        if (videos.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                repeat(videos.size) { i ->
                    Box(
                        Modifier
                            .size(if (i == pager.currentPage) 18.dp else 6.dp, 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (i == pager.currentPage) 1f else 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    title: String?,
    solid: Boolean,
    onBackClick: () -> Unit,
    onShareClick: (() -> Unit)?,
    liked: Boolean = false,
    onLikeClick: (() -> Unit)? = null,
    saved: Boolean = false,
    onSaveClick: (() -> Unit)? = null
) {
    val background by animateColorAsState(
        if (solid) MaterialTheme.colorScheme.background else Color.Transparent, label = "topBar"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", solid, onBackClick)
        Text(
            text = title.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onLikeClick != null) {
                RoundIconButton(
                    if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (liked) "Unlike" else "Like",
                    solid,
                    onLikeClick,
                    tint = if (liked) Color(0xFFFF4D5E) else null
                )
            }
            if (onSaveClick != null) {
                RoundIconButton(
                    if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    if (saved) "Remove from saved" else "Save",
                    solid,
                    onSaveClick,
                    tint = if (saved) KejaAmber else null
                )
            }
            if (onShareClick != null) RoundIconButton(Icons.Rounded.Share, "Share", solid, onShareClick)
        }
    }
}

@Composable
private fun RoundIconButton(icon: ImageVector, description: String, solid: Boolean, onClick: () -> Unit, tint: Color? = null) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (solid) MaterialTheme.colorScheme.surface else Color.Black.copy(alpha = 0.32f))
            .border(1.dp, if (solid) MaterialTheme.colorScheme.outline else Color.White.copy(alpha = 0.15f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = tint ?: if (solid) MaterialTheme.colorScheme.onSurface else Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun BottomBar(
    listing: PropertyListing,
    isSignedIn: Boolean,
    isStartingChat: Boolean,
    onSignInClick: () -> Unit,
    onUnlockClick: () -> Unit,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            if (listing.isLocked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = KejaAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Price hidden", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Text("Free to see when you sign in", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text(formatPrice(listing.price), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (listing.listingType == ListingType.RENT) "per month" else "asking price",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        val (label, action) = when {
            listing.isLocked && !isSignedIn -> "Sign in free" to onSignInClick
            // Signed in but still showing a guest copy: load the full details.
            listing.isLocked -> "Show details" to onUnlockClick
            else -> "Chat with seller" to onChatClick
        }
        Button(
            onClick = action,
            enabled = !isStartingChat,
            shape = RoundedCornerShape(16.dp),
            colors = if (listing.isLocked) {
                ButtonDefaults.buttonColors(containerColor = KejaAmber, contentColor = KejaInk)
            } else {
                ButtonDefaults.buttonColors()
            },
            modifier = Modifier.height(52.dp)
        ) {
            if (isStartingChat) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(label, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ----------------------------------------------------------------------
// Content
// ----------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Summary(listing: PropertyListing) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Pill(
            if (listing.listingType == ListingType.RENT) "For rent" else "For sale",
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.primary
        )
        Pill(listing.propertyType.label())
        listing.verification?.let { VerifiedBadge(it) }
        if (listing.isFeatured) Pill("★ Featured", container = KejaAmber.copy(alpha = 0.18f), content = Color(0xFF9A5B00))
    }
    listing.verification?.let {
        Spacer(Modifier.height(8.dp))
        Text(it.description, style = MaterialTheme.typography.bodySmall, color = VerifiedBlue)
    }
    Spacer(Modifier.height(12.dp))
    Text(listing.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
    listing.location.neighbourhood?.let {
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            formatPrice(listing.price),
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.6).sp,
            color = MaterialTheme.colorScheme.primary
        )
        if (listing.listingType == ListingType.RENT) {
            Text(
                " /month",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
    }
}

@Composable
private fun LockedSummary() {
    Pill("Sign in to see details", container = KejaAmber.copy(alpha = 0.18f), content = Color(0xFF9A5B00))
    Spacer(Modifier.height(12.dp))
    Text("Take the tour first", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(6.dp))
    Text(
        "Watch the video, check how the area scores and what's nearby. " +
                "Sign in (it's free) to see the price, exact location and who's listing it.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun StatsRow(listing: PropertyListing) {
    val stats = buildList {
        if (!listing.isLocked) {
            listing.bedrooms?.let { add(Triple(Icons.Rounded.Bed, if (it == 0) "Studio" else "$it", if (it == 1) "Bedroom" else "Bedrooms")) }
            listing.bathrooms?.let { add(Triple(Icons.Rounded.Bathtub, "$it", if (it == 1) "Bathroom" else "Bathrooms")) }
            if (listing.bedrooms == null && listing.bathrooms == null) {
                add(Triple(Icons.Rounded.Storefront, listing.propertyType.label(), "Type"))
            }
        }
        add(Triple(Icons.Rounded.Favorite, formatCount(listing.likeCount), "Likes"))
        add(Triple(Icons.Rounded.ChatBubble, formatCount(listing.commentCount), "Questions"))
        if (listing.isLocked) add(Triple(Icons.Rounded.Place, "${listing.amenities.size}", "Places nearby"))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.forEach { (icon, value, label) ->
            SurfaceCard(Modifier.weight(1f)) {
                Column(Modifier.padding(vertical = 14.dp, horizontal = 12.dp)) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun UnlockCard(isSignedIn: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(KejaForestNight, KejaForest)))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(KejaAmber),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = KejaInk, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("See the full listing, free", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Price · exact pin · chat with the seller",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KejaAmber, contentColor = KejaInk),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (isSignedIn) "Show details" else "Sign in free", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun About(description: String) {
    var expanded by remember { mutableStateOf(false) }
    SectionHeader("About this home")
    Column(Modifier.animateContentSize()) {
        Text(
            description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis
        )
        if (description.length > 180) {
            Text(
                if (expanded) "Show less" else "Read more",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(CircleShape)
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LocationSection(listing: PropertyListing, onOpenMaps: () -> Unit) {
    SectionHeader("Location")
    SurfaceCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (listing.isLocked) KejaAmber.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (listing.isLocked) Icons.Rounded.Lock else Icons.Rounded.Map,
                    contentDescription = null,
                    tint = if (listing.isLocked) Color(0xFF9A5B00) else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (listing.isLocked) "Exact location hidden" else listing.location.neighbourhood ?: "On the map",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    if (listing.isLocked) "Sign in to see the exact pin and directions."
                    else "Get directions from where you are.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!listing.isLocked) {
                OutlinedButton(onClick = onOpenMaps, shape = RoundedCornerShape(12.dp)) {
                    Text("Open map")
                }
            }
        }
    }
}

@Composable
private fun Pill(text: String, container: Color = MaterialTheme.colorScheme.surfaceVariant, content: Color = MaterialTheme.colorScheme.onSurface) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = content,
        modifier = Modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(message, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRetry, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(50.dp)) {
            Text("Try again", fontWeight = FontWeight.Bold)
        }
    }
}

