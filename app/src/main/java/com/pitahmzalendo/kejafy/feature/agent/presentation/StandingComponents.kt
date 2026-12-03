package com.pitahmzalendo.kejafy.feature.agent.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AccountStanding
import com.pitahmzalendo.kejafy.feature.agent.domain.model.StandingLevel
import com.pitahmzalendo.kejafy.feature.agent.domain.model.Strike
import com.pitahmzalendo.kejafy.feature.profile.presentation.formatInstant

private data class StandingStyle(val icon: ImageVector, val accent: Color, val container: Color)

private fun StandingLevel.style() = when (this) {
    StandingLevel.GOOD -> StandingStyle(Icons.Rounded.CheckCircle, Color(0xFF1B7A43), Color(0xFFDDF5E6))
    StandingLevel.WARNING -> StandingStyle(Icons.Rounded.Warning, Color(0xFF9A5B00), Color(0xFFFFF1D6))
    StandingLevel.RESTRICTED -> StandingStyle(Icons.Rounded.Gavel, Color(0xFFB3261E), Color(0xFFFDE3E1))
    StandingLevel.SUSPENDED -> StandingStyle(Icons.Rounded.Block, Color(0xFFB3261E), Color(0xFFFDE3E1))
}

/** What the next strikes would do, in plain words. */
private fun AccountStanding.nextStep(): String? = when {
    level == StandingLevel.SUSPENDED -> null
    strikesUntilRestricted > 0 ->
        "$strikesUntilRestricted more ${if (strikesUntilRestricted == 1) "strike restricts" else "strikes restrict"} the account."
    strikesUntilSuspended > 0 ->
        "$strikesUntilSuspended more ${if (strikesUntilSuspended == 1) "strike suspends" else "strikes suspend"} the account and hides its listings."
    else -> null
}

/**
 * The seller dashboard's banner. Hidden in good standing, so it only shows
 * up when there's something the seller needs to know.
 */
@Composable
fun StandingBanner(standing: AccountStanding, onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (standing.level == StandingLevel.GOOD) return
    val style = standing.level.style()
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(style.container)
            .border(1.dp, style.accent.copy(alpha = 0.4f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(style.icon, contentDescription = null, tint = style.accent)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Account ${standing.level.label.lowercase()}", style = MaterialTheme.typography.titleSmall, color = style.accent, fontWeight = FontWeight.Bold)
            Text(standing.level.summary, style = MaterialTheme.typography.bodySmall, color = Color(0xFF1C1B1F))
            Text("See why and what to fix", style = MaterialTheme.typography.labelMedium, color = style.accent, modifier = Modifier.padding(top = 4.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = style.accent)
    }
}

/** Level, what's blocked, and how close the next threshold is. */
@Composable
fun StandingSummaryCard(standing: AccountStanding, modifier: Modifier = Modifier) {
    val style = standing.level.style()
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(style.container)
            .border(1.dp, style.accent.copy(alpha = 0.4f), shape)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(style.icon, contentDescription = null, tint = style.accent)
            Spacer(Modifier.width(8.dp))
            Text(standing.level.label, style = MaterialTheme.typography.titleMedium, color = style.accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                "${standing.activeStrikes} active ${if (standing.activeStrikes == 1L) "strike" else "strikes"}",
                style = MaterialTheme.typography.labelLarge,
                color = style.accent
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(standing.level.summary, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1C1B1F))
        val blocked = buildList {
            if (!standing.canSubmitListings) add("submitting listings")
            if (!standing.canFeatureListings) add("featuring and plan purchases")
            if (!standing.listingsVisible) add("listings in the public feed")
        }
        if (blocked.isNotEmpty()) {
            Text("Blocked: ${blocked.joinToString(", ")}.", style = MaterialTheme.typography.bodySmall, color = style.accent, modifier = Modifier.padding(top = 4.dp))
        }
        standing.nextStep()?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFF49454F), modifier = Modifier.padding(top = 4.dp))
        }
        Text(
            "Strikes expire 12 months after they're given.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF49454F),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/** One strike on the record; [onLift] (admins) shows a "Lift" action on active ones. */
@Composable
fun StrikeRow(strike: Strike, onLift: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                strike.reason.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            val (label, color) = when {
                strike.liftedAt != null -> "Lifted" to Color(0xFF1B7A43)
                strike.active -> "Active" to Color(0xFFB3261E)
                else -> "Expired" to MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            listOfNotNull(
                formatInstant(strike.createdAt),
                if (strike.active) formatInstant(strike.expiresAt)?.let { "expires $it" } else null
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        strike.notes?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 6.dp))
        }
        strike.liftReason?.takeIf { strike.liftedAt != null && it.isNotBlank() }?.let {
            Text("Lifted: $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFF1B7A43), modifier = Modifier.padding(top = 4.dp))
        }
        if (onLift != null && strike.active) {
            TextButton(onClick = onLift, modifier = Modifier.padding(top = 2.dp)) { Text("Lift strike") }
        }
    }
}
