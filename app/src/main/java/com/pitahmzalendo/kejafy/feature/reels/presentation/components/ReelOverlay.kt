package com.pitahmzalendo.kejafy.feature.reels.presentation.components

import com.pitahmzalendo.kejafy.ui.components.VerifiedBadge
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyReel
import com.pitahmzalendo.kejafy.feature.listings.domain.model.RiskLevel
import com.pitahmzalendo.kejafy.navigation.LocalBottomBarInset
import com.pitahmzalendo.kejafy.ui.components.formatCount
import com.pitahmzalendo.kejafy.ui.components.formatKm
import com.pitahmzalendo.kejafy.ui.components.formatMeters
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.components.icon
import com.pitahmzalendo.kejafy.ui.components.label
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaInk

@Composable
fun ReelOverlay(
    reel: PropertyReel,
    isSignedIn: Boolean,
    isSaved: Boolean,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentsClick: () -> Unit,
    onShareClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Scrims keep white text readable over any video.
        Box(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)))
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(460.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))))
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 10.dp, bottom = 20.dp + LocalBottomBarInset.current),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TagRow(reel)
                Spacer(Modifier.height(10.dp))
                if (reel.isLocked) {
                    LockedDetails(isSignedIn = isSignedIn, onUnlockClick = onUnlockClick)
                } else {
                    UnlockedDetails(reel)
                }
                Spacer(Modifier.height(12.dp))
                Highlights(reel)
                Spacer(Modifier.height(14.dp))
                DetailsLink(onDetailsClick)
            }
            Spacer(Modifier.width(12.dp))
            ActionRail(reel, isSaved, onLikeClick, onSaveClick, onCommentsClick, onShareClick)
        }
    }
}

// ----------------------------------------------------------------------
// Left column
// ----------------------------------------------------------------------

@Composable
private fun TagRow(reel: PropertyReel) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        reel.verification?.let { VerifiedBadge(it) }
        if (reel.isFeatured) FeaturedTag()
        reel.listingType?.let { GlassTag(if (it == ListingType.RENT) "For rent" else "For sale") }
        reel.propertyType?.let { GlassTag(it.label()) }
        reel.distanceKm?.let { GlassTag("${formatKm(it)} away", Icons.Rounded.NearMe) }
    }
}

@Composable
private fun UnlockedDetails(reel: PropertyReel) {
    Text(
        text = reel.title.orEmpty(),
        color = Color.White,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
    reel.neighbourhood?.let {
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Place, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(it, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
        }
    }
    reel.price?.let { price ->
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(formatPrice(price), color = KejaAmber, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
            if (reel.listingType == ListingType.RENT) {
                Text(" /month", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
    if (reel.bedrooms != null || reel.bathrooms != null) {
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            reel.bedrooms?.let { Spec(Icons.Rounded.Bed, if (it == 0) "Studio" else "$it bed") }
            reel.bathrooms?.let { Spec(Icons.Rounded.Bathtub, "$it bath") }
        }
    }
}

@Composable
private fun LockedDetails(isSignedIn: Boolean, onUnlockClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(KejaAmber),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = KejaInk, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(if (isSignedIn) "Details not loaded" else "See the price, free", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                if (isSignedIn) "Refresh to see the price, exact pin and seller."
                else "Sign in to see the price, exact pin and seller. No subscription needed.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = onUnlockClick,
            colors = ButtonDefaults.buttonColors(containerColor = KejaAmber, contentColor = KejaInk),
            contentPadding = ButtonDefaults.TextButtonContentPadding,
            modifier = Modifier.height(36.dp)
        ) {
            Text(if (isSignedIn) "Refresh" else "Sign in", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Highlights(reel: PropertyReel) {
    val env = reel.environment
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        reel.nearby.take(3).forEach { amenity ->
            GlassTag(
                text = listOfNotNull(amenity.name, amenity.distanceMeters?.let(::formatMeters)).joinToString(" · "),
                icon = amenity.category.icon()
            )
        }
        env?.security?.let { GlassTag("Security ${it.score}/5", Icons.Rounded.Shield) }
        env?.floodRisk?.takeIf { it.level != RiskLevel.UNKNOWN }?.let {
            GlassTag("${it.level.name.lowercase().replaceFirstChar(Char::uppercase)} flood risk", Icons.Rounded.Water)
        }
        env?.utilities?.let { GlassTag("Water ${it.score}/5", Icons.Rounded.WaterDrop) }
    }
}

@Composable
private fun DetailsLink(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("View details", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
    }
}

/** Paid promotion: the listing sits at the top of the feed. */
@Composable
private fun FeaturedTag() {
    Text(
        "★ Featured",
        color = KejaInk,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(CircleShape)
            .background(KejaAmber)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun GlassTag(text: String, icon: ImageVector? = null) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Spec(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ----------------------------------------------------------------------
// Right rail
// ----------------------------------------------------------------------

@Composable
private fun ActionRail(
    reel: PropertyReel,
    isSaved: Boolean,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentsClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.padding(bottom = 36.dp)
    ) {
        RailButton(
            icon = if (reel.likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            label = formatCount(reel.likeCount),
            tint = if (reel.likedByMe) Color(0xFFFF4D5E) else Color.White,
            contentDescription = "Like",
            onClick = onLikeClick
        )
        RailButton(Icons.Rounded.ChatBubble, formatCount(reel.commentCount), contentDescription = "Comments", onClick = onCommentsClick)
        RailButton(
            icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            label = if (isSaved) "Saved" else "Save",
            tint = if (isSaved) KejaAmber else Color.White,
            contentDescription = if (isSaved) "Remove from saved" else "Save",
            onClick = onSaveClick
        )
        RailButton(Icons.Rounded.Share, "Share", contentDescription = "Share", onClick = onShareClick)
    }
}

@Composable
private fun RailButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Color.White
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.3f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
