package com.pitahmzalendo.kejafy.feature.admin.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pitahmzalendo.kejafy.feature.admin.domain.ApplicationForReview
import com.pitahmzalendo.kejafy.feature.admin.domain.Report
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminScreen(
    state: AdminUiState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onTabSelect: (AdminTab) -> Unit,
    onApplicationClick: (Long) -> Unit,
    onListingClick: (Long) -> Unit,
    onResolveReport: (id: Long, actionTaken: Boolean, notes: String?, takeDown: Boolean) -> Unit,
    onBillingClick: () -> Unit,
    onMessageShown: () -> Unit,
    onSellerStandingClick: (sellerId: Long, name: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.fillMaxSize()) {
            AdminTopBar("Admin console", "Keep KejaFy safe and trustworthy", onBackClick) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBillingClick),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Payments, contentDescription = "Plans & pricing") }
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRefresh),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh") }
            }
            when {
                state.notAllowed -> Message(Icons.Rounded.AdminPanelSettings, "Admins only", "This account doesn't have admin access. If it should, sign out and back in.")
                state.isLoading && state.queues.applications.isEmpty() && state.queues.listings.isEmpty() ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.error != null -> Message(Icons.Rounded.CloudOff, "Couldn't load the queues", state.error, "Try again", onRefresh)
                else -> {
                    Tabs(state, onTabSelect)
                    when (state.tab) {
                        AdminTab.Agents -> ApplicationsTab(state.queues.applications, onApplicationClick)
                        AdminTab.Listings -> ListingsTab(state.queues.listings, onListingClick)
                        AdminTab.Reports -> ReportsTab(state, onListingClick, onResolveReport, onSellerStandingClick)
                    }
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun Tabs(state: AdminUiState, onSelect: (AdminTab) -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        AdminTab.entries.forEach { tab ->
            val count = when (tab) {
                AdminTab.Agents -> state.queues.applications.size
                AdminTab.Listings -> state.queues.listings.size
                AdminTab.Reports -> state.queues.reports.size
            }
            val selected = tab == state.tab
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tab.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (count > 0) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (tab == AdminTab.Reports) Danger else MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------
// Agents
// ----------------------------------------------------------------------

@Composable
private fun ApplicationsTab(applications: List<ApplicationForReview>, onClick: (Long) -> Unit) {
    if (applications.isEmpty()) {
        Message(Icons.Rounded.TaskAlt, "All caught up", "No agent applications waiting.")
        return
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(applications, key = { it.id }) { app ->
            Card(onClick = { onClick(app.id) }) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials(app.applicantName), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(app.applicantName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("${app.sellerType.label} · ID ${app.idNumber}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        listOfNotNull(
                            formatDate(app.submittedAt)?.let { "Applied $it" },
                            "${listOfNotNull(app.idFrontRef, app.idBackRef, app.selfieRef).size} photos"
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ----------------------------------------------------------------------
// Listings
// ----------------------------------------------------------------------

@Composable
private fun ListingsTab(listings: List<AgentListing>, onClick: (Long) -> Unit) {
    if (listings.isEmpty()) {
        Message(Icons.Rounded.TaskAlt, "All caught up", "No listings waiting for review.")
        return
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(listings, key = { it.id }) { ListingRow(it) { onClick(it.id) } }
    }
}

@Composable
private fun ListingRow(listing: AgentListing, onClick: () -> Unit) {
    Card(onClick = onClick) {
        Box(
            Modifier
                .size(width = 72.dp, height = 96.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val thumb = listing.videos.firstOrNull()?.thumbnailUrl
            if (thumb != null) AsyncImage(thumb, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Icon(Icons.Rounded.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(listing.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(listing.neighbourhood.ifBlank { null }, listing.agentName?.let { "by $it" }).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(formatPrice(listing.price), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                "${listing.videos.size} video${if (listing.videos.size == 1) "" else "s"} · ${listing.amenities.size} nearby places",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ----------------------------------------------------------------------
// Reports
// ----------------------------------------------------------------------

@Composable
private fun ReportsTab(
    state: AdminUiState,
    onListingClick: (Long) -> Unit,
    onResolve: (Long, Boolean, String?, Boolean) -> Unit,
    onSellerStandingClick: (Long, String) -> Unit
) {
    val reports = state.queues.reports
    val flagged = state.queues.flaggedListings
    if (reports.isEmpty() && flagged.isEmpty()) {
        Message(Icons.Rounded.TaskAlt, "All caught up", "No reports to look at.")
        return
    }
    var resolving by remember { mutableStateOf<Pair<Report, Boolean>?>(null) }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (flagged.isNotEmpty()) {
            item {
                Text("Hidden by reports", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    "Taken out of the feed automatically after several reports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(flagged, key = { "flagged-${it.id}" }) { ListingRow(it) { onListingClick(it.id) } }
            item { Spacer(Modifier.height(8.dp)) }
        }
        if (reports.isNotEmpty()) {
            item { Text("Open reports", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground) }
        }
        items(reports, key = { "report-${it.id}" }) { report ->
            ReportCard(
                report,
                busy = report.id in state.busy,
                onDismiss = { resolving = report to false },
                onAct = { resolving = report to true },
                onStanding = report.agentId?.let { id -> { onSellerStandingClick(id, report.targetName) } }
            )
        }
    }
    resolving?.let { (report, actionTaken) ->
        ResolveDialog(report, actionTaken, onCancel = { resolving = null }) { notes, takeDown ->
            resolving = null
            onResolve(report.id, actionTaken, notes, takeDown)
        }
    }
}

@Composable
private fun ReportCard(report: Report, busy: Boolean, onDismiss: () -> Unit, onAct: () -> Unit, onStanding: (() -> Unit)?) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Flag, contentDescription = null, tint = Danger, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(report.reason.label, style = MaterialTheme.typography.labelLarge, color = Danger, modifier = Modifier.weight(1f))
            formatDate(report.createdAt)?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            (if (report.aboutListing) "Listing: " else "Agent: ") + report.targetName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        report.details?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(6.dp))
            Text(
                "“$it”",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text("Reported by ${report.reporterName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (onStanding != null) {
            TextButton(onClick = onStanding) { Text("Seller's standing & strikes →") }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onDismiss, enabled = !busy, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                Text("Dismiss")
            }
            OutlinedButton(onClick = onAct, enabled = !busy, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                Text("Take action", color = Danger)
            }
        }
    }
}

@Composable
private fun ResolveDialog(report: Report, actionTaken: Boolean, onCancel: () -> Unit, onConfirm: (String?, Boolean) -> Unit) {
    var notes by remember { mutableStateOf("") }
    var takeDown by remember { mutableStateOf(actionTaken && report.aboutListing) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (actionTaken) "Take action" else "Dismiss report") },
        text = {
            Column {
                Text(
                    if (actionTaken && report.aboutListing) "Record what you did. Upholding a listing report gives its seller a strike."
                    else if (actionTaken) "Record what you did. To give the seller a strike, use their standing page."
                    else "Nothing wrong found. Note why, for the record.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(notes, { notes = it.take(1000) }, label = { Text("Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                if (actionTaken && report.aboutListing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = takeDown, onCheckedChange = { takeDown = it })
                        Text("Take the listing down", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(notes.trim().ifBlank { null }, takeDown) }) {
                Text(if (actionTaken) "Confirm" else "Dismiss", color = if (actionTaken) Danger else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}

// ----------------------------------------------------------------------
// Shared
// ----------------------------------------------------------------------

@Composable
private fun Card(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) { content() }
}

@Composable
private fun Message(icon: ImageVector, title: String, body: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = onAction, shape = RoundedCornerShape(16.dp)) { Text(action) }
        }
    }
}

fun initials(name: String) = name.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")

/** "2 Dec" from the backend's zone-less ISO date-time. */
fun formatDate(isoLocal: String?): String? = isoLocal?.let {
    runCatching {
        val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(it.take(19))!!
        SimpleDateFormat("d MMM", Locale.US).format(parsed)
    }.getOrNull()
}
