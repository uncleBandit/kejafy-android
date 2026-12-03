package com.pitahmzalendo.kejafy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.listings.domain.model.VerificationLevel

/** Trust blue: deliberately unlike the amber "Featured" (paid) badge. */
val VerifiedBlue = Color(0xFF1F6FEB)

/**
 * "Verified" / "Inspected" badge. Verification is earned (checked by KejaFy),
 * featuring is bought, so the two never share a colour or icon.
 */
@Composable
fun VerifiedBadge(level: VerificationLevel, modifier: Modifier = Modifier, solid: Boolean = true) {
    val bg = if (solid) VerifiedBlue else VerifiedBlue.copy(alpha = 0.12f)
    val fg = if (solid) Color.White else VerifiedBlue
    Row(
        modifier
            .clip(CircleShape)
            .background(bg)
            .padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Verified, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(level.label, color = fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
