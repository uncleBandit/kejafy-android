package com.pitahmzalendo.kejafy.feature.listings.presentation.details.components

import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Amenity
import com.pitahmzalendo.kejafy.feature.listings.domain.model.EnvironmentScore
import com.pitahmzalendo.kejafy.feature.listings.domain.model.FactorScore
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.ui.components.formatMeters
import com.pitahmzalendo.kejafy.ui.components.icon
import com.pitahmzalendo.kejafy.ui.components.label
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import java.text.SimpleDateFormat
import java.util.Locale

private val Danger = Color(0xFFE5484D)

@Composable
fun SectionHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun SurfaceCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
    ) { content() }
}

// ----------------------------------------------------------------------
// Living here
// ----------------------------------------------------------------------

private data class Factor(
    val label: String,
    val icon: ImageVector,
    val score: FactorScore,
    val higherIsBetter: Boolean,
    val verdicts: List<String> // index 0 = score 1 … index 4 = score 5
)

@Composable
fun LivingHereSection(score: EnvironmentScore?) {
    SectionHeader("Living here", "How the area scores on what matters day to day")
    val factors = listOfNotNull(
        score?.security?.let { Factor("Security", Icons.Rounded.Shield, it, true, listOf("Take care", "Take care", "Average", "Safe", "Very safe")) },
        score?.noise?.let { Factor("Noise", Icons.AutoMirrored.Rounded.VolumeUp, it, false, listOf("Very quiet", "Quiet", "Moderate", "Noisy", "Very noisy")) },
        score?.floodRisk?.let { Factor("Flood risk", Icons.Rounded.Water, it, false, listOf("None", "Low", "Moderate", "High", "Severe")) },
        score?.roadAccess?.let { Factor("Road access", Icons.Rounded.Route, it, true, listOf("Poor", "Poor", "Fair", "Good", "Excellent")) },
        score?.utilities?.let { Factor("Water", Icons.Rounded.WaterDrop, it, true, listOf("Unreliable", "Unreliable", "Some cuts", "Reliable", "Always on")) },
        score?.power?.let { Factor("Power", Icons.Rounded.Bolt, it, true, listOf("Frequent outages", "Frequent outages", "Some outages", "Reliable", "Always on")) }
    )
    if (factors.isEmpty()) {
        SurfaceCard {
            Text(
                "This area hasn't been assessed yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(18.dp)
            )
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        factors.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
                row.forEach { FactorTile(it, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FactorTile(factor: Factor, modifier: Modifier = Modifier) {
    val value = factor.score.score.coerceIn(1, 5)
    val goodness = if (factor.higherIsBetter) value else 6 - value
    val color = when {
        goodness >= 4 -> MaterialTheme.colorScheme.primary
        goodness == 3 -> KejaAmber
        else -> Danger
    }
    SurfaceCard(modifier) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(factor.icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(factor.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Text(factor.verdicts[value - 1], style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(5) { i ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(if (i < goodness) color else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------
// Nearby
// ----------------------------------------------------------------------

@Composable
fun NearbySection(amenities: List<Amenity>) {
    if (amenities.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    val sorted = amenities.sortedBy { it.distanceMeters ?: Int.MAX_VALUE }
    val shown = if (expanded) sorted else sorted.take(4)

    SectionHeader("What's nearby", "${amenities.size} places around this home")
    SurfaceCard(Modifier.animateContentSize()) {
        Column {
            shown.forEachIndexed { i, amenity ->
                if (i > 0) {
                    Box(
                        Modifier
                            .padding(start = 70.dp)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                }
                NearbyRow(amenity)
            }
            if (sorted.size > 4) {
                Text(
                    text = if (expanded) "Show less" else "Show all ${sorted.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun NearbyRow(amenity: Amenity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(amenity.category.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(amenity.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(amenity.category.label(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            amenity.distanceMeters?.let {
                Text(formatMeters(it), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            amenity.walkingMinutes?.takeIf { it > 0 }?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text("$it min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ----------------------------------------------------------------------
// Questions
// ----------------------------------------------------------------------

@Composable
fun QuestionsSection(
    comments: List<ListingComment>,
    totalCount: Long,
    needsSignIn: Boolean,
    isSignedIn: Boolean,
    replyingTo: ListingComment?,
    isPosting: Boolean,
    postedCount: Int,
    onPost: (String) -> Unit,
    onReplyTo: (ListingComment?) -> Unit,
    onSignInClick: () -> Unit,
    /** Authors can delete their own comments; admins any. */
    canDelete: (ListingComment) -> Boolean = { false },
    onDelete: (ListingComment) -> Unit = {}
) {
    var deleting by remember { mutableStateOf<ListingComment?>(null) }
    deleting?.let { comment ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete this comment?") },
            text = {
                Text(
                    if (comment.parentId == null) "Replies to it will be hidden too. This can't be undone."
                    else "This can't be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = { deleting = null; onDelete(comment) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
    SectionHeader(
        "Questions",
        if (totalCount > 0) "$totalCount from people interested in this home" else "Ask the agent anything about this home"
    )
    when {
        needsSignIn -> SurfaceCard {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(
                    "Sign in to read what others asked.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Sign in",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onSignInClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        comments.isEmpty() -> SurfaceCard {
            Text(
                "No questions yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(18.dp)
            )
        }
        else -> SurfaceCard {
            Column(Modifier.padding(vertical = 6.dp)) {
                val replies = comments.filter { it.parentId != null }.groupBy { it.parentId }
                comments.filter { it.parentId == null }.forEach { question ->
                    CommentRow(
                        question,
                        isReply = false,
                        onReply = if (isSignedIn) ({ onReplyTo(question) }) else null,
                        onDelete = if (canDelete(question)) ({ deleting = question }) else null
                    )
                    replies[question.id].orEmpty().forEach { reply ->
                        CommentRow(reply, isReply = true, onReply = null, onDelete = if (canDelete(reply)) ({ deleting = reply }) else null)
                    }
                }
            }
        }
    }
    if (!needsSignIn) {
        Spacer(Modifier.height(12.dp))
        if (isSignedIn) QuestionComposer(replyingTo, isPosting, postedCount, onPost, onCancelReply = { onReplyTo(null) })
        else Text(
            "Sign in to ask the agent a question",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onSignInClick)
                .padding(vertical = 6.dp, horizontal = 4.dp)
        )
    }
}

@Composable
private fun QuestionComposer(
    replyingTo: ListingComment?,
    isPosting: Boolean,
    postedCount: Int,
    onPost: (String) -> Unit,
    onCancelReply: () -> Unit
) {
    var text by remember(postedCount) { mutableStateOf("") }
    Column {
        if (replyingTo != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                    "Replying to ${replyingTo.authorName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Cancel",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onCancelReply).padding(4.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(1000) },
                placeholder = { Text(if (replyingTo != null) "Write a reply" else "Ask about water, parking, deposit…") },
                shape = RoundedCornerShape(18.dp),
                maxLines = 4,
                enabled = !isPosting,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (text.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(enabled = text.isNotBlank() && !isPosting) { onPost(text) },
                contentAlignment = Alignment.Center
            ) {
                if (isPosting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = if (text.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CommentRow(comment: ListingComment, isReply: Boolean, onReply: (() -> Unit)?, onDelete: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isReply) 56.dp else 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Avatar(comment.authorName, comment.authorAvatarUrl, size = if (isReply) 28 else 36)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.authorName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(8.dp))
                Text(formatDate(comment.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(2.dp))
            Text(comment.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (onReply != null || onDelete != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (onReply != null) {
                        Text(
                            "Reply",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onReply)
                                .padding(vertical = 2.dp)
                        )
                    }
                    if (onDelete != null) {
                        Text(
                            "Delete",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDelete)
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Avatar(name: String, url: String?, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString(""),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        if (url != null) {
            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(size.dp))
        }
    }
}

/** "2 Dec"; the backend sends a local date-time without a zone, so no "x hours ago". */
private fun formatDate(isoLocal: String): String = runCatching {
    val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(isoLocal.take(19))!!
    SimpleDateFormat("d MMM", Locale.US).format(parsed)
}.getOrDefault("")
