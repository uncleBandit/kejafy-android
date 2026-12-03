package com.pitahmzalendo.kejafy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyMedia
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight

private val PropertyListing.thumbnail get() = media.filterIsInstance<PropertyMedia.Video>().firstOrNull()?.thumbnailUrl

/** A big browsing card: photo, then what the viewer is allowed to see. */
@Composable
fun ListingResultCard(
    listing: PropertyListing,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.clickable(onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.45f)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(KejaForest, KejaForestNight)))
        ) {
            listing.thumbnail?.let { AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
            Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listing.verification?.let { VerifiedBadge(it) }
                if (listing.isFeatured) FeaturedPill()
                if (!listing.isLocked) {
                    Pill(if (listing.listingType == ListingType.RENT) "For rent" else "For sale")
                    Pill(listing.propertyType.label())
                }
                listing.distanceKm?.let { Pill("${formatKm(it)} away", Icons.Rounded.NearMe) }
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f))
                    .clickable(onClick = onSaveClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove from saved" else "Save",
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else Color(0xFF0B1B1E),
                    modifier = Modifier.size(20.dp)
                )
            }
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Video tour", color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (listing.isLocked) "Sign in to see this home" else listing.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                listing.location.neighbourhood?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Place, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            if (listing.isLocked) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(KejaAmber.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF9A5B00), modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Price locked", style = MaterialTheme.typography.labelMedium, color = Color(0xFF9A5B00))
                }
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatPrice(listing.price), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                    if (listing.listingType == ListingType.RENT) {
                        Text("per month", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        val highlights = buildList {
            listing.amenities.minByOrNull { it.distanceMeters ?: Int.MAX_VALUE }?.let { a ->
                add(a.category.icon() to listOfNotNull(a.name, a.distanceMeters?.let(::formatMeters)).joinToString(" · "))
            }
            listing.environmentScore?.security?.let { add(Icons.Rounded.Shield to "Security ${it.score}/5") }
            if (!listing.isLocked) {
                listOfNotNull(
                    listing.bedrooms?.let { if (it == 0) "Studio" else "$it bed" },
                    listing.bathrooms?.let { "$it bath" }
                ).joinToString(" · ").takeIf { it.isNotBlank() }?.let { add(null to it) }
            }
        }
        if (highlights.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                highlights.take(3).forEach { (icon, text) -> Tag(text, icon) }
            }
        }
    }
}

/** A narrow card for horizontal rows, e.g. over the map. */
@Composable
fun CompactListingCard(listing: PropertyListing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(KejaForest, KejaForestNight)))
        ) {
            listing.thumbnail?.let { AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (listing.isLocked) "Sign in to see this home" else listing.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            listing.verification?.let {
                Text("✓ ${it.label}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = VerifiedBlue)
            }
            if (listing.isFeatured) {
                Text("★ Featured", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF9A5B00))
            }
            listing.distanceKm?.let {
                Text("${formatKm(it)} away", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                if (listing.isLocked) "Price locked" else formatPrice(listing.price),
                style = MaterialTheme.typography.titleSmall,
                color = if (listing.isLocked) Color(0xFF9A5B00) else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun FeaturedPill() {
    Text(
        "★ Featured",
        color = Color(0xFF0B1B1E),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(CircleShape)
            .background(KejaAmber)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun Pill(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Tag(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector?) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
