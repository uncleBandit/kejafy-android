package com.pitahmzalendo.kejafy.feature.agent.presentation

import android.Manifest
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.NearbyPlaceType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import com.pitahmzalendo.kejafy.ui.components.formatMeters
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.components.icon
import com.pitahmzalendo.kejafy.ui.components.label
import java.util.Locale

private val Danger = Color(0xFFE5484D)

@Composable
fun ListingEditorScreen(
    state: ListingEditorUiState,
    onEdit: ((ListingEditorUiState) -> ListingEditorUiState) -> Unit,
    onBack: () -> Boolean,
    onClose: () -> Unit,
    onGoTo: (EditorStep) -> Unit,
    onNext: () -> Unit,
    onUseLocation: () -> Unit,
    newCaptureUri: () -> Uri,
    onAddVideo: (Uri) -> Unit,
    onAddPlace: (NearbyPlaceType, String, Double, Int?) -> Unit,
    onRemovePlace: (Long) -> Unit,
    onArchive: () -> Unit,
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
    LaunchedEffect(state.done) { if (state.done) onClose() }
    BackHandler { if (!onBack()) onClose() }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Box
        }
        Column(Modifier.fillMaxSize()) {
            Header(state, onBack = { if (!onBack()) onClose() }, onGoTo = onGoTo)
            AnimatedContent(
                targetState = state.step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "editorStep",
                modifier = Modifier.weight(1f)
            ) { step ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 24.dp)
                ) {
                    StatusBanner(state)
                    when (step) {
                        EditorStep.Details -> DetailsStep(state, onEdit)
                        EditorStep.Location -> LocationStep(state, onEdit, onUseLocation)
                        EditorStep.Videos -> VideosStep(state, newCaptureUri, onAddVideo)
                        EditorStep.Area -> AreaStep(state, onEdit, onAddPlace, onRemovePlace)
                        EditorStep.Review -> ReviewStep(state, onGoTo)
                    }
                }
            }
            BottomAction(state, onNext, onArchive)
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp))
    }
}

// ----------------------------------------------------------------------
// Chrome
// ----------------------------------------------------------------------

@Composable
private fun Header(state: ListingEditorUiState, onBack: () -> Unit, onGoTo: (EditorStep) -> Unit) {
    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    if (state.listing == null) "New listing" else state.listing.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Step ${state.step.ordinal + 1} of ${EditorStep.entries.size} · ${state.step.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
            EditorStep.entries.forEach { step ->
                val reachable = state.listing != null || step.ordinal <= EditorStep.Location.ordinal
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (step.ordinal <= state.step.ordinal) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable(enabled = reachable) { onGoTo(step) }
                )
            }
        }
    }
}

@Composable
private fun StatusBanner(state: ListingEditorUiState) {
    val listing = state.listing ?: return
    val (text, color) = when (listing.status) {
        ListingStatus.DRAFT -> return
        ListingStatus.REJECTED -> "Changes needed: ${listing.rejectionReason ?: "see the review notes."} Fix it and submit again." to Danger
        ListingStatus.PENDING_REVIEW -> "In review. You can't edit it until our team has checked it." to Color(0xFF9A5B00)
        ListingStatus.PUBLISHED -> "Live in the feed. Archive it once it's taken." to MaterialTheme.colorScheme.primary
        ListingStatus.ARCHIVED -> "Archived. It's no longer shown to anyone." to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        StatusBadge(listing.status)
        Spacer(Modifier.height(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun BottomAction(state: ListingEditorUiState, onNext: () -> Unit, onArchive: () -> Unit) {
    val listing = state.listing
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        val onReview = state.step == EditorStep.Review
        val label = when {
            !state.isEditable && !onReview -> "Next"
            !state.isEditable -> null
            state.step == EditorStep.Location -> "Save & continue"
            onReview -> if (listing?.status == ListingStatus.REJECTED) "Resubmit for review" else "Submit for review"
            else -> "Continue"
        }
        if (label != null) {
            Button(
                onClick = onNext,
                enabled = !state.isSaving && state.upload == null,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (state.isSaving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text(label, fontWeight = FontWeight.Bold)
            }
        }
        if (onReview && listing != null && listing.status != ListingStatus.ARCHIVED && listing.status != ListingStatus.DRAFT) {
            TextButton(onClick = onArchive, enabled = !state.isSaving, modifier = Modifier.fillMaxWidth()) {
                Text("Archive listing", color = Danger)
            }
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    disabledContainerColor = MaterialTheme.colorScheme.surface
)

@Composable
private fun Choice(text: String, selected: Boolean, enabled: Boolean, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}

// ----------------------------------------------------------------------
// Steps
// ----------------------------------------------------------------------

// The backend's PropertyType set (the app's VILLA has no backend equivalent).
private val listingTypes = listOf(
    PropertyType.APARTMENT, PropertyType.HOUSE, PropertyType.TOWNHOUSE, PropertyType.BEDSITTER,
    PropertyType.STUDIO, PropertyType.LAND, PropertyType.COMMERCIAL, PropertyType.OFFICE, PropertyType.OTHER
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsStep(state: ListingEditorUiState, onEdit: ((ListingEditorUiState) -> ListingEditorUiState) -> Unit) {
    val enabled = state.isEditable
    StepTitle("The basics", "What you're offering and for how much.")

    FieldLabel("Listing for")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Choice("Rent", state.listingType == ListingType.RENT, enabled, Modifier.weight(1f)) { onEdit { it.copy(listingType = ListingType.RENT) } }
        Choice("Sale", state.listingType == ListingType.SALE, enabled, Modifier.weight(1f)) { onEdit { it.copy(listingType = ListingType.SALE) } }
    }
    Spacer(Modifier.height(20.dp))

    FieldLabel("Property type")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listingTypes.forEach { type ->
            Choice(type.label(), state.propertyType == type, enabled) {
                onEdit { it.copy(propertyType = type, bedrooms = if (type == PropertyType.LAND) null else it.bedrooms) }
            }
        }
    }
    Spacer(Modifier.height(20.dp))

    OutlinedTextField(
        value = state.title,
        onValueChange = { v -> onEdit { it.copy(title = v.take(150)) } },
        label = { Text("Title") },
        placeholder = { Text("e.g. Modern 2BR with balcony, Kilimani") },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.description,
        onValueChange = { v -> onEdit { it.copy(description = v.take(4000)) } },
        label = { Text("Description") },
        placeholder = { Text("Rooms, finishes, parking, water, security, what's included…") },
        minLines = 4,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        supportingText = { Text("${state.description.length}/4000") },
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = state.price,
        onValueChange = { v -> onEdit { it.copy(price = v.filter(Char::isDigit).take(12)) } },
        label = { Text(if (state.listingType == ListingType.RENT) "Monthly rent" else "Asking price") },
        prefix = { Text("KES ") },
        suffix = { if (state.listingType == ListingType.RENT) Text("/month") },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    if (state.propertyType != PropertyType.LAND) {
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stepper("Bedrooms", state.bedrooms, enabled, Modifier.weight(1f)) { v -> onEdit { it.copy(bedrooms = v) } }
            Stepper("Bathrooms", state.bathrooms, enabled, Modifier.weight(1f)) { v -> onEdit { it.copy(bathrooms = v) } }
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int?, enabled: Boolean, modifier: Modifier, onChange: (Int?) -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icons.Rounded.Remove, enabled && value != null) { onChange(value?.let { if (it == 0) null else it - 1 }) }
            Text(
                when (value) { null -> "–"; 0 -> if (label == "Bedrooms") "Studio" else "0"; else -> "$value" },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            RoundButton(Icons.Rounded.Add, enabled && (value ?: 0) < 20) { onChange((value ?: -1) + 1) }
        }
    }
}

@Composable
private fun RoundButton(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (enabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun LocationStep(state: ListingEditorUiState, onEdit: ((ListingEditorUiState) -> ListingEditorUiState) -> Unit, onUseLocation: () -> Unit) {
    val enabled = state.isEditable
    var manual by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) onUseLocation()
    }
    StepTitle("Where is it?", "Only subscribers see the exact pin. Everyone else sees the area.")

    OutlinedTextField(
        value = state.neighbourhood,
        onValueChange = { v -> onEdit { it.copy(neighbourhood = v.take(150)) } },
        label = { Text("Neighbourhood or estate") },
        placeholder = { Text("e.g. Kilimani, Nairobi") },
        leadingIcon = { Icon(Icons.Rounded.Place, contentDescription = null) },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(16.dp))

    val pinned = state.latitude != null && state.longitude != null
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .padding(18.dp)
            .animateContentSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (pinned) Icons.Rounded.CheckCircle else Icons.Rounded.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(if (pinned) "Location pinned" else "Not pinned yet", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (pinned) String.format(Locale.US, "%.5f, %.5f", state.latitude, state.longitude)
                    else "Stand at the property and use your current location.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = {
                permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            },
            enabled = enabled && !state.isLocating,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLocating) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            else {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (pinned) "Update to my current location" else "Use my current location")
            }
        }
        TextButton(onClick = { manual = !manual }, enabled = enabled) {
            Text(if (manual) "Hide coordinates" else "Enter coordinates instead")
        }
        if (manual) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CoordinateField("Latitude", state.latitude, Modifier.weight(1f)) { v -> onEdit { it.copy(latitude = v) } }
                CoordinateField("Longitude", state.longitude, Modifier.weight(1f)) { v -> onEdit { it.copy(longitude = v) } }
            }
        }
    }
}

@Composable
private fun CoordinateField(label: String, value: Double?, modifier: Modifier, onChange: (Double?) -> Unit) {
    var text by remember(value == null) { mutableStateOf(value?.let { String.format(Locale.US, "%.6f", it) }.orEmpty()) }
    OutlinedTextField(
        value = text,
        onValueChange = { v ->
            text = v.filter { it.isDigit() || it == '.' || it == '-' }.take(12)
            onChange(text.toDoubleOrNull())
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        colors = fieldColors(),
        modifier = modifier
    )
}

@Composable
private fun VideosStep(state: ListingEditorUiState, newCaptureUri: () -> Uri, onAddVideo: (Uri) -> Unit) {
    val listing = state.listing ?: return
    val enabled = state.isEditable && state.upload == null
    var pendingCapture by remember { mutableStateOf<Uri?>(null) }
    val record = rememberLauncherForActivityResult(ActivityResultContracts.CaptureVideo()) { saved ->
        val uri = pendingCapture
        if (saved && uri != null) onAddVideo(uri)
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) onAddVideo(uri) }

    StepTitle("Video tour", "Homes with a walk-through video get far more interest. Add at least one.")

    state.upload?.let { upload ->
        Column(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp)
        ) {
            Text(upload.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(10.dp))
            if (upload.fraction != null) {
                LinearProgressIndicator(progress = { upload.fraction }, modifier = Modifier.fillMaxWidth().clip(CircleShape))
                Text("${(upload.fraction * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            } else {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(CircleShape))
            }
        }
    }

    if (listing.videos.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 16.dp)) {
            listing.videos.forEachIndexed { index, video ->
                Box(
                    Modifier
                        .size(width = 96.dp, height = 150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(model = video.thumbnailUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Text(
                        if (index == 0) "Cover" else "#${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    video.durationSeconds?.let {
                        Text(
                            "%d:%02d".format(it / 60, it % 60),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BigAction(Icons.Rounded.Videocam, "Record a tour", enabled, Modifier.weight(1f)) {
            newCaptureUri().also { pendingCapture = it; record.launch(it) }
        }
        BigAction(Icons.Rounded.VideoLibrary, "From gallery", enabled, Modifier.weight(1f)) {
            pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
        }
    }
    Spacer(Modifier.height(20.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text("Tips for a great tour", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(6.dp))
        listOf(
            "Hold the phone upright, like the feed",
            "Start outside, then walk room by room",
            "Open curtains and switch on lights",
            "Keep it to 30–90 seconds (max 200 MB)"
        ).forEach {
            Text("• $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BigAction(icon: ImageVector, label: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (enabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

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

@Composable
private fun AreaStep(
    state: ListingEditorUiState,
    onEdit: ((ListingEditorUiState) -> ListingEditorUiState) -> Unit,
    onAddPlace: (NearbyPlaceType, String, Double, Int?) -> Unit,
    onRemovePlace: (Long) -> Unit
) {
    val listing = state.listing ?: return
    val enabled = state.isEditable
    var adding by remember { mutableStateOf(false) }
    StepTitle("The neighbourhood", "This is what helps people decide. Be honest; reviewers check it.")

    Text("Nearby places", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(10.dp))
    listing.amenities.sortedBy { it.distanceMeters ?: Int.MAX_VALUE }.forEach { place ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(place.category.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(place.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    listOfNotNull(place.distanceMeters?.let(::formatMeters), place.walkingMinutes?.let { "$it min walk" }).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (enabled) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onRemovePlace(place.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
    if (enabled) {
        OutlinedButton(onClick = { adding = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add a nearby place")
        }
    }

    Spacer(Modifier.height(28.dp))
    Text("Rate the area", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    Text("Tap a number from 1 to 5. Leave blank if you're not sure.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(12.dp))
    ratingRows.forEach { row ->
        val value = row.get(state.ratings)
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
                            .clickable(enabled = enabled) {
                                onEdit { it.copy(ratings = row.set(it.ratings, if (selected) null else n)) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$n", style = MaterialTheme.typography.labelLarge, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }

    if (adding) AddPlaceDialog(onDismiss = { adding = false }) { type, name, km, walk ->
        adding = false
        onAddPlace(type, name, km, walk)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddPlaceDialog(onDismiss: () -> Unit, onAdd: (NearbyPlaceType, String, Double, Int?) -> Unit) {
    var type by remember { mutableStateOf<NearbyPlaceType?>(null) }
    var name by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var walk by remember { mutableStateOf("") }
    val km = distance.toDoubleOrNull()
    val valid = type != null && name.isNotBlank() && km != null && km > 0 && km <= 100

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a nearby place") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    NearbyPlaceType.entries.forEach { option ->
                        Choice(option.label, type == option, true, icon = option.category.icon()) { type = option }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(name, { name = it.take(150) }, label = { Text("Name") }, placeholder = { Text("e.g. Yaya Centre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        distance, { distance = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                        label = { Text("Distance") }, suffix = { Text("km") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        walk, { walk = it.filter(Char::isDigit).take(3) },
                        label = { Text("Walk") }, suffix = { Text("min") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(type!!, name, km!!, walk.toIntOrNull()?.takeIf { it > 0 }) }, enabled = valid) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ReviewStep(state: ListingEditorUiState, onGoTo: (EditorStep) -> Unit) {
    val listing = state.listing ?: return
    StepTitle(
        if (state.isEditable) "Ready to send?" else "Overview",
        if (state.isEditable) "Our team checks every listing before it goes live, usually within a day." else "Here's how this listing looks."
    )
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .padding(12.dp)
    ) {
        Box(
            Modifier
                .size(width = 84.dp, height = 110.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(listing.videos.firstOrNull()?.thumbnailUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(listing.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(listing.neighbourhood, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(
                formatPrice(listing.price) + if (listing.listingType == ListingType.RENT) " /month" else "",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    val rated = listOf(listing.environment.security, listing.environment.noise, listing.environment.floodRisk,
        listing.environment.roadAccess, listing.environment.water, listing.environment.power).count { it != null }
    CheckRow("Details and price", true) { onGoTo(EditorStep.Details) }
    CheckRow("Location pinned", listing.latitude != null) { onGoTo(EditorStep.Location) }
    CheckRow(
        if (listing.videos.isEmpty()) "Video tour (required)" else "${listing.videos.size} video${if (listing.videos.size > 1) "s" else ""}",
        listing.videos.isNotEmpty()
    ) { onGoTo(EditorStep.Videos) }
    CheckRow("${listing.amenities.size} nearby places", listing.amenities.isNotEmpty()) { onGoTo(EditorStep.Area) }
    CheckRow("$rated of 6 area ratings", rated == 6) { onGoTo(EditorStep.Area) }
}

@Composable
private fun CheckRow(text: String, done: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text("Edit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}
