package com.pitahmzalendo.kejafy.feature.listings.presentation.details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Admin-only tools on a live listing: feature it for free (stacked on top
 * of any featured time left), or stop featuring it now.
 */
@Composable
fun AdminFeatureCard(isFeatured: Boolean, isBusy: Boolean, onFeature: (Int?) -> Unit, onMoreTools: () -> Unit) {
    var choosingDays by rememberSaveable { mutableStateOf(false) }
    var confirmingStop by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Admin tools", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            if (isFeatured) "Featured now: shown first in the feed and search." else "Not featured.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { choosingDays = true }, enabled = !isBusy) {
                if (isBusy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(if (isFeatured) "Add days" else "Feature free")
            }
            if (isFeatured) {
                OutlinedButton(onClick = { confirmingStop = true }, enabled = !isBusy) { Text("Stop featuring") }
            }
        }
        TextButton(onClick = onMoreTools, modifier = Modifier.padding(top = 4.dp)) {
            Text("Verification, area scores & take-down →")
        }
    }

    if (choosingDays) {
        var days by rememberSaveable { mutableStateOf("7") }
        val value = days.toIntOrNull()?.takeIf { it in 1..365 }
        AlertDialog(
            onDismissRequest = { choosingDays = false },
            title = { Text(if (isFeatured) "Add featured days" else "Feature for free") },
            text = {
                Column {
                    Text(
                        "No charge to the seller. Days are added on top of any featured time left.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 7, 30).forEach { preset ->
                            FilterChip(selected = days == preset.toString(), onClick = { days = preset.toString() }, label = { Text("$preset days") })
                        }
                    }
                    OutlinedTextField(
                        value = days,
                        onValueChange = { days = it.filter(Char::isDigit).take(3) },
                        label = { Text("Days (1–365)") },
                        isError = value == null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
            },
            confirmButton = {
                Button(enabled = value != null, onClick = { choosingDays = false; onFeature(value) }) { Text("Feature") }
            },
            dismissButton = { TextButton(onClick = { choosingDays = false }) { Text("Cancel") } }
        )
    }

    if (confirmingStop) {
        AlertDialog(
            onDismissRequest = { confirmingStop = false },
            title = { Text("Stop featuring?") },
            text = { Text("It stops now. Any featured time left is removed, including time the seller paid for.") },
            confirmButton = { Button(onClick = { confirmingStop = false; onFeature(null) }) { Text("Stop featuring") } },
            dismissButton = { TextButton(onClick = { confirmingStop = false }) { Text("Cancel") } }
        )
    }
}
