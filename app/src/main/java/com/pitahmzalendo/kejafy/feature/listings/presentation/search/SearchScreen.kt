package com.pitahmzalendo.kejafy.feature.listings.presentation.search

import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.components.CompactListingCard
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingSort
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import com.pitahmzalendo.kejafy.ui.components.ListingResultCard
import com.pitahmzalendo.kejafy.ui.components.label

// The backend's property types (the app's VILLA has no backend equivalent).
private val searchTypes = listOf(
    PropertyType.APARTMENT, PropertyType.HOUSE, PropertyType.TOWNHOUSE, PropertyType.BEDSITTER,
    PropertyType.STUDIO, PropertyType.LAND, PropertyType.COMMERCIAL, PropertyType.OFFICE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    state: SearchUiState,
    savedIds: Set<Long>,
    onQueryChange: (String) -> Unit,
    onFiltersChange: (ListingFilters) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onSaveClick: (PropertyListing) -> Unit,
    onListingClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilters by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, state.results.size) { if (nearEnd && state.results.isNotEmpty()) onLoadMore() }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
            Text("Explore", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search an area") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.clickable { onQueryChange("") })
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Box {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { showFilters = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Filters", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    if (state.activeFilterCount > 0) {
                        Text(
                            "${state.activeFilterCount}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(Color(0xFFE5484D))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        QuickFilters(state.filters, onFiltersChange)
        if (state.fromPreferences) {
            Text(
                "Showing homes that match your preferences",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, top = 6.dp)
            )
        }

        Box(Modifier.weight(1f)) {
            when {
                state.isLoading && state.results.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.error != null && state.results.isEmpty() -> Message(Icons.Rounded.CloudOff, "Search didn't work", state.error, "Try again", onRetry)
                state.results.isEmpty() -> Message(
                    Icons.Rounded.SearchOff, "No homes match",
                    "Try another area or loosen the filters.", "Clear filters"
                ) { onQueryChange(""); onFiltersChange(ListingFilters()) }
                else -> LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (state.isBrowsing && state.featured.isNotEmpty()) {
                        item(key = "featured") { FeaturedStrip(state.featured, onListingClick) }
                    }
                    items(state.results, key = { it.id }) { listing ->
                        ListingResultCard(
                            listing = listing,
                            isSaved = listing.id in savedIds,
                            onSaveClick = { onSaveClick(listing) },
                            onClick = { onListingClick(listing.id) }
                        )
                    }
                    if (state.isLoadingMore) {
                        item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(28.dp)) } }
                    }
                }
            }
            if (state.isLoading && state.results.isNotEmpty()) {
                CircularProgressIndicator(Modifier.align(Alignment.TopCenter).padding(top = 8.dp).size(24.dp), strokeWidth = 2.dp)
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            FilterSheet(state.filters, onApply = { onFiltersChange(it); showFilters = false })
        }
    }
}

@Composable
private fun QuickFilters(filters: ListingFilters, onChange: (ListingFilters) -> Unit) {
    Row(
        Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Chip("Rent", filters.listingType == ListingType.RENT) {
            onChange(filters.copy(listingType = if (filters.listingType == ListingType.RENT) null else ListingType.RENT))
        }
        Chip("Buy", filters.listingType == ListingType.SALE) {
            onChange(filters.copy(listingType = if (filters.listingType == ListingType.SALE) null else ListingType.SALE))
        }
        Box(Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outline))
        searchTypes.forEach { type ->
            val selected = type in filters.propertyTypes
            Chip(type.label(), selected) { onChange(filters.copy(propertyTypes = if (selected) emptySet() else setOf(type))) }
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(initial: ListingFilters, onApply: (ListingFilters) -> Unit) {
    var minPrice by remember { mutableStateOf(initial.minPrice?.toString().orEmpty()) }
    var maxPrice by remember { mutableStateOf(initial.maxPrice?.toString().orEmpty()) }
    var bedrooms by remember { mutableStateOf(initial.bedrooms) }
    var bathrooms by remember { mutableStateOf(initial.bathrooms) }
    var sort by remember { mutableStateOf(initial.sort) }

    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Filters", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = { minPrice = ""; maxPrice = ""; bedrooms = null; bathrooms = null; sort = ListingSort.NEWEST }) { Text("Reset") }
        }
        Spacer(Modifier.height(12.dp))
        Text("Price (KES)", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(minPrice, { minPrice = it.filter(Char::isDigit).take(12) }, label = { Text("Min") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
            OutlinedTextField(maxPrice, { maxPrice = it.filter(Char::isDigit).take(12) }, label = { Text("Max") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Text("Bedrooms (at least)", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        CountChoice(bedrooms) { bedrooms = it }
        Spacer(Modifier.height(18.dp))
        Text("Bathrooms (at least)", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        CountChoice(bathrooms) { bathrooms = it }
        Spacer(Modifier.height(18.dp))
        Text("Sort by", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // "Nearest" needs a map point; it lives on the map instead.
            ListingSort.entries.filter { it != ListingSort.DISTANCE }.forEach { option -> Chip(option.label, sort == option) { sort = option } }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                onApply(initial.copy(minPrice = minPrice.toLongOrNull(), maxPrice = maxPrice.toLongOrNull(), bedrooms = bedrooms, bathrooms = bathrooms, sort = sort))
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) { Text("Show homes", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun CountChoice(value: Int?, onChange: (Int?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(null, 1, 2, 3, 4).forEach { n -> Chip(n?.let { "$it+" } ?: "Any", value == n) { onChange(n) } }
    }
}

@Composable
private fun Message(icon: ImageVector, title: String, body: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(84.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp)) }
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        TextButton(onClick = onAction, modifier = Modifier.padding(top = 12.dp)) { Text(action) }
    }
}

@Composable
private fun FeaturedStrip(listings: List<PropertyListing>, onListingClick: (Long) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("★", color = KejaAmber, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(6.dp))
            Text("Featured homes", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(listings, key = { it.id }) { listing ->
                CompactListingCard(listing, onClick = { onListingClick(listing.id) }, modifier = Modifier.width(290.dp))
            }
        }
    }
}
