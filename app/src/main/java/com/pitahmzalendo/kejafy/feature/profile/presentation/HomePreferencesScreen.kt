package com.pitahmzalendo.kejafy.feature.profile.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminTopBar
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import com.pitahmzalendo.kejafy.feature.profile.domain.HomeIntent
import com.pitahmzalendo.kejafy.feature.profile.domain.HomePreferences
import com.pitahmzalendo.kejafy.ui.components.label

/** The types worth offering; the backend has no villa, and "other" isn't a preference. */
private val PREFERENCE_TYPES = PropertyType.entries - PropertyType.VILLA - PropertyType.OTHER

private val RENT_PRESETS = listOf("Under 30K" to (null to 30_000L), "30K – 80K" to (30_000L to 80_000L), "80K – 200K" to (80_000L to 200_000L), "200K+" to (200_000L to null))
private val SALE_PRESETS = listOf("Under 5M" to (null to 5_000_000L), "5M – 15M" to (5_000_000L to 15_000_000L), "15M – 50M" to (15_000_000L to 50_000_000L), "50M+" to (50_000_000L to null))

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomePreferencesScreen(
    state: HomePreferencesUiState,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    onRetry: () -> Unit,
    onEdit: ((HomePreferences) -> HomePreferences) -> Unit,
    onIntentChange: (HomeIntent?) -> Unit,
    onBudgetChange: (min: String, max: String) -> Unit,
    onSave: () -> Unit,
    onMessageShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            AdminTopBar("Home preferences", "What you're looking for", onBackClick)
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.needsSignIn -> Centered(
                    "Sign in to save what you're looking for. Explore will start with your area, type and budget.",
                    "Sign in",
                    onSignInClick
                )
                state.error != null -> Centered(state.error, "Try again", onRetry)
                else -> Form(state, onEdit, onIntentChange, onBudgetChange, onSave)
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Form(
    state: HomePreferencesUiState,
    onEdit: ((HomePreferences) -> HomePreferences) -> Unit,
    onIntentChange: (HomeIntent?) -> Unit,
    onBudgetChange: (String, String) -> Unit,
    onSave: () -> Unit
) {
    val draft = state.draft
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Section("I want to")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomeIntent.entries.forEach { intent ->
                    FilterChip(
                        selected = draft.intent == intent,
                        onClick = { onIntentChange(if (draft.intent == intent) null else intent) },
                        label = { Text(intent.label) }
                    )
                }
            }

            Section("Area")
            OutlinedTextField(
                value = draft.neighbourhood.orEmpty(),
                onValueChange = { v -> onEdit { it.copy(neighbourhood = v.take(120)) } },
                placeholder = { Text("e.g. Kilimani, Westlands") },
                leadingIcon = { Icon(Icons.Rounded.Place, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Section("Property type", "Pick any that suit you.")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PREFERENCE_TYPES.forEach { type ->
                    val selected = type in draft.propertyTypes
                    FilterChip(
                        selected = selected,
                        onClick = { onEdit { it.copy(propertyTypes = if (selected) it.propertyTypes - type else it.propertyTypes + type) } },
                        label = { Text(type.label()) }
                    )
                }
            }

            Section("Bedrooms", "The fewest you'd accept.")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "Any", 0 to "Studio+", 1 to "1+", 2 to "2+", 3 to "3+", 4 to "4+").forEach { (value, label) ->
                    FilterChip(
                        selected = draft.minBedrooms == value,
                        onClick = { onEdit { it.copy(minBedrooms = value) } },
                        label = { Text(label) }
                    )
                }
            }

            val forSale = draft.intent == HomeIntent.BUY || draft.intent == HomeIntent.INVEST
            Section(if (forSale) "Budget (KES)" else "Monthly budget (KES)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (if (forSale) SALE_PRESETS else RENT_PRESETS).forEach { (label, range) ->
                    FilterChip(
                        selected = state.minPrice == range.first && state.maxPrice == range.second,
                        onClick = { onBudgetChange(range.first?.toString().orEmpty(), range.second?.toString().orEmpty()) },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.minPriceText,
                    onValueChange = { onBudgetChange(it, state.maxPriceText) },
                    label = { Text("Min") },
                    placeholder = { Text("No min") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.maxPriceText,
                    onValueChange = { onBudgetChange(state.minPriceText, it) },
                    label = { Text("Max") },
                    placeholder = { Text("No max") },
                    singleLine = true,
                    isError = state.priceProblem != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            state.priceProblem?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }

            Section("Alerts")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tell me about new matches", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "We'll use this once match alerts are live.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(checked = draft.notificationsEnabled, onCheckedChange = { v -> onEdit { it.copy(notificationsEnabled = v) } })
            }
        }
        Button(
            onClick = onSave,
            enabled = !state.isSaving && state.priceProblem == null,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .height(54.dp)
        ) {
            if (state.isSaving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Save preferences", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Section(title: String, subtitle: String? = null) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 22.dp, bottom = if (subtitle == null) 8.dp else 0.dp)
    )
    subtitle?.let {
        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
    }
}

@Composable
private fun Centered(text: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onAction) { Text(action) }
    }
}
