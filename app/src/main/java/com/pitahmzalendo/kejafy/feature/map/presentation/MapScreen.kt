package com.pitahmzalendo.kejafy.feature.map.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.pitahmzalendo.kejafy.BuildConfig
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.ui.components.CompactListingCard
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import kotlinx.coroutines.launch
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun MapScreen(
    state: MapUiState,
    onBackClick: () -> Unit,
    onSearchArea: (MapPoint, Double) -> Unit,
    onLocateMe: ((MapPoint) -> Unit) -> Unit,
    onListingClick: (Long) -> Unit,
    onUnlockClick: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snackbarHostState.showSnackbar(it); onMessageShown() } }

    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (BuildConfig.MAPS_API_KEY.isBlank()) {
            NearMeList(state, onBackClick, onLocateMe, onListingClick, onUnlockClick)
        } else {
            InteractiveMap(state, onBackClick, onSearchArea, onLocateMe, onListingClick, onUnlockClick)
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(bottom = 200.dp))
    }
}

@Composable
private fun InteractiveMap(
    state: MapUiState,
    onBackClick: () -> Unit,
    onSearchArea: (MapPoint, Double) -> Unit,
    onLocateMe: ((MapPoint) -> Unit) -> Unit,
    onListingClick: (Long) -> Unit,
    onUnlockClick: () -> Unit
) {
    val start = state.searchedCenter ?: MapViewModel.NAIROBI
    val camera = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(LatLng(start.latitude, start.longitude), 12f) }
    val scope = rememberCoroutineScope()
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) onLocateMe { p -> scope.launch { camera.animate(CameraUpdateFactory.newLatLngZoom(LatLng(p.latitude, p.longitude), 13.5f)) } }
    }
    val target = camera.position.target
    val searched = state.searchedCenter
    // Offer a new search once the map has moved well away from the last one.
    val movedAway = searched != null && !camera.isMoving &&
        distanceKm(target.latitude, target.longitude, searched.latitude, searched.longitude) > state.searchedRadiusKm * 0.35

    Box(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            properties = MapProperties(isMyLocationEnabled = false),
            uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false, mapToolbarEnabled = false)
        ) {
            searched?.let {
                Circle(
                    center = LatLng(it.latitude, it.longitude),
                    radius = state.searchedRadiusKm * 1000,
                    fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
                    strokeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    strokeWidth = 3f
                )
            }
            state.pinned.forEach { listing ->
                MarkerComposable(
                    keys = arrayOf(listing.id),
                    state = rememberUpdatedMarkerState(LatLng(listing.location.latitude, listing.location.longitude)),
                    onClick = { onListingClick(listing.id); true }
                ) { PricePin(listing) }
            }
        }

        // Top controls
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBackClick)
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(visible = movedAway || state.isLoading, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    Modifier
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(enabled = !state.isLoading) {
                            val bounds = camera.projection?.visibleRegion?.latLngBounds
                            val radius = bounds?.let { distanceKm(target.latitude, target.longitude, it.northeast.latitude, it.northeast.longitude) } ?: 10.0
                            onSearchArea(MapPoint(target.latitude, target.longitude), radius * 0.8)
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.isLoading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (state.isLoading) "Searching…" else "Search this area", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Spacer(Modifier.weight(1f))
            RoundButton(Icons.Rounded.MyLocation, "My location") {
                locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }
        }

        // Results
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 12.dp)) {
            ResultsHeader(state, onUnlockClick, Modifier.padding(horizontal = 12.dp))
            Spacer(Modifier.height(8.dp))
            if (state.results.isNotEmpty()) {
                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.results, key = { it.id }) { listing ->
                        CompactListingCard(listing, onClick = { onListingClick(listing.id) }, modifier = Modifier.width(290.dp).shadow(6.dp, RoundedCornerShape(20.dp)))
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsHeader(state: MapUiState, onUnlockClick: () -> Unit, modifier: Modifier = Modifier, emptyText: String = "No homes here. Try zooming out.") {
    Row(
        modifier
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            when {
                state.error != null -> state.error
                state.results.isEmpty() && !state.isLoading -> emptyText
                else -> "${state.results.size} ${if (state.results.size == 1) "home" else "homes"} in this area"
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (state.lockedCount > 0) {
            Spacer(Modifier.width(10.dp))
            Row(
                Modifier.clip(CircleShape).clickable(onClick = onUnlockClick).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = KejaAmber, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("Sign in for ${state.lockedCount} more ${if (state.lockedCount == 1) "pin" else "pins"}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF9A5B00))
            }
        }
    }
}

@Composable
private fun PricePin(listing: PropertyListing) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            formatPrice(listing.price).removePrefix("KES "),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(2.dp, Color.White, CircleShape)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        )
        Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
    }
}

@Composable
private fun RoundButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(46.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.onSurface) }
}

/** Used when the app has no Maps key: the same area search, as a list. */
@Composable
private fun NearMeList(
    state: MapUiState,
    onBackClick: () -> Unit,
    onLocateMe: ((MapPoint) -> Unit) -> Unit,
    onListingClick: (Long) -> Unit,
    onUnlockClick: () -> Unit
) {
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) onLocateMe { }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBackClick)
            Spacer(Modifier.width(14.dp))
            Text("Homes near you", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(18.dp)
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (state.userLocation != null) "Showing homes within 5 km of you" else "Showing homes around central Nairobi",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) },
                        enabled = !state.isLocating,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (state.isLocating) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        else {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use my location")
                        }
                    }
                }
            }
            item { ResultsHeader(state, onUnlockClick, emptyText = "No homes within 5 km of you yet.") }
            if (state.isLoading) item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            items(state.results, key = { it.id }) { listing ->
                CompactListingCard(listing, onClick = { onListingClick(listing.id) }, modifier = Modifier.fillMaxWidth())
            }
            if (!state.isLoading && state.results.isEmpty()) {
                item {
                    Text(
                        "No homes found nearby yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    )
                }
            }
        }
    }
}

/** Great-circle distance in km. */
private fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    return 2 * r * asin(sqrt(a))
}
