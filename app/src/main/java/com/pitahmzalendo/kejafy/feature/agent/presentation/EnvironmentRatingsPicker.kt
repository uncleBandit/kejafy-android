package com.pitahmzalendo.kejafy.feature.agent.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings

private data class RatingRow(
    val label: String,
    val low: String,
    val high: String,
    val get: (EnvironmentRatings) -> Int?,
    val set: (EnvironmentRatings, Int?) -> EnvironmentRatings
)

private val ratingRows = listOf(
    RatingRow("Security", "Poor", "Excellent", { it.security }, { r, v -> r.copy(security = v) }),
    RatingRow("Noise", "Very quiet", "Very noisy", { it.noise }, { r, v -> r.copy(noise = v) }),
    RatingRow("Flood risk", "None", "Severe", { it.floodRisk }, { r, v -> r.copy(floodRisk = v) }),
    RatingRow("Road access", "Poor", "Excellent", { it.roadAccess }, { r, v -> r.copy(roadAccess = v) }),
    RatingRow("Water supply", "Unreliable", "Always on", { it.water }, { r, v -> r.copy(water = v) }),
    RatingRow("Power supply", "Frequent cuts", "Always on", { it.power }, { r, v -> r.copy(power = v) })
)

/** Six 1–5 scores; tapping the selected number clears it ("not assessed"). */
@Composable
fun EnvironmentRatingsPicker(ratings: EnvironmentRatings, enabled: Boolean, onChange: (EnvironmentRatings) -> Unit) {
    ratingRows.forEach { row ->
        val value = row.get(ratings)
        Column(Modifier.padding(bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(row.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Text("1 = ${row.low} · 5 = ${row.high}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { n ->
                    val selected = value == n
                    Box(
                        Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable(enabled = enabled) { onChange(row.set(ratings, if (selected) null else n)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$n", style = MaterialTheme.typography.labelLarge, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
