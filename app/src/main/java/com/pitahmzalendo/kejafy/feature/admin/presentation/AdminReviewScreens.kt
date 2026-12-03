package com.pitahmzalendo.kejafy.feature.admin.presentation

import androidx.compose.material3.TextButton
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.pitahmzalendo.kejafy.feature.admin.domain.ApplicationForReview
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.reels.presentation.components.ReelPlayer
import com.pitahmzalendo.kejafy.ui.components.formatMeters
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.components.icon
import com.pitahmzalendo.kejafy.ui.components.label
import java.util.Locale

/** Shown when the item was already handled (e.g. approved, then the admin navigated back here). */
@Composable
private fun Handled(onBackClick: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminTopBar("Review", onBackClick = onBackClick)
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text("Already reviewed", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun DecisionBar(busy: Boolean, approveLabel: String, onReject: () -> Unit, onApprove: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(onClick = onReject, enabled = !busy, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(52.dp)) {
            Text("Reject", color = Danger, fontWeight = FontWeight.Bold)
        }
        Button(onClick = onApprove, enabled = !busy, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(52.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            else Text(approveLabel, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(120.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(20.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(8.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) { content() }
}

// ----------------------------------------------------------------------
// Agent application
// ----------------------------------------------------------------------

@Composable
fun ApplicationReviewScreen(
    application: ApplicationForReview?,
    busy: Boolean,
    onBackClick: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit
) {
    if (application == null) return Handled(onBackClick)
    val imageLoader = rememberAdminImageLoader()
    var rejecting by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminTopBar(application.applicantName, "Agent application", onBackClick)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Section("Applicant") {
                InfoRow("Name", application.applicantName)
                InfoRow("Applying as", "${application.sellerType.label} · ${application.sellerType.description}")
                InfoRow("ID number", application.idNumber)
                formatDate(application.submittedAt)?.let { InfoRow("Applied", it) }
            }
            Spacer(Modifier.height(20.dp))
            Text("Check that the name and number match the ID, and the selfie matches the ID photo.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            PrivateImage(application.idFrontRef, "ID front", imageLoader)
            Spacer(Modifier.height(16.dp))
            PrivateImage(application.idBackRef, "ID back", imageLoader)
            Spacer(Modifier.height(16.dp))
            PrivateImage(application.selfieRef, "Selfie", imageLoader)
        }
        DecisionBar(busy, "Approve agent", onReject = { rejecting = true }, onApprove = onApprove)
    }

    if (rejecting) {
        ReasonDialog(
            title = "Reject application",
            suggestions = listOf(
                "The ID photo is too blurry to read. Please upload a clearer photo.",
                "The selfie doesn't match the ID photo.",
                "The ID number doesn't match the ID document.",
                "The ID document has expired."
            ),
            confirmLabel = "Reject",
            onDismiss = { rejecting = false },
            onConfirm = { rejecting = false; onReject(it) }
        )
    }
}

// ----------------------------------------------------------------------
// Listing
// ----------------------------------------------------------------------

@Composable
fun ListingReviewScreen(
    listing: AgentListing?,
    busy: Boolean,
    canDecide: Boolean,
    onBackClick: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit,
    onSellerStandingClick: (Long) -> Unit = {}
) {
    if (listing == null) return Handled(onBackClick)
    val context = LocalContext.current
    var rejecting by remember { mutableStateOf(false) }
    val pager = rememberPagerState(pageCount = { listing.videos.size.coerceAtLeast(1) })

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminTopBar(listing.title, "Listing review", onBackClick)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black)
            ) {
                if (listing.videos.isEmpty()) {
                    Text("No video", color = Color.White, modifier = Modifier.align(Alignment.Center))
                } else {
                    HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
                        val video = listing.videos[page]
                        ReelPlayer(video.url, video.thumbnailUrl, isActive = pager.currentPage == page)
                    }
                    if (listing.videos.size > 1) {
                        Text(
                            "${pager.currentPage + 1} / ${listing.videos.size}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Section("Listing") {
                InfoRow("Price", formatPrice(listing.price) + if (listing.listingType == ListingType.RENT) " /month" else "")
                InfoRow("For", if (listing.listingType == ListingType.RENT) "Rent" else "Sale")
                listing.propertyType?.let { InfoRow("Type", it.label()) }
                listing.bedrooms?.let { InfoRow("Bedrooms", if (it == 0) "Studio" else "$it") }
                listing.bathrooms?.let { InfoRow("Bathrooms", "$it") }
                InfoRow("Area", listing.neighbourhood)
            }

            Section("Description") {
                Text(listing.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(vertical = 6.dp))
            }

            Section("Agent") {
                InfoRow("Name", listing.agentName ?: "Unknown")
                listing.agentId?.let { sellerId ->
                    TextButton(onClick = { onSellerStandingClick(sellerId) }) { Text("Standing & strikes →") }
                }
                listing.agentPhone?.let { phone ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Phone", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(120.dp))
                        Text(phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Icon(
                            Icons.Rounded.Call,
                            contentDescription = "Call agent",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())) }
                                .padding(6.dp)
                        )
                    }
                }
            }

            if (listing.latitude != null && listing.longitude != null) {
                Section("Location") {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            String.format(Locale.US, "%.5f, %.5f", listing.latitude, listing.longitude),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Rounded.Map,
                            contentDescription = "Open in maps",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, "geo:${listing.latitude},${listing.longitude}?q=${listing.latitude},${listing.longitude}".toUri()))
                                    }
                                }
                                .padding(6.dp)
                        )
                    }
                    Text("Check the pin matches the area named above.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (listing.amenities.isNotEmpty()) {
                Section("Nearby places (agent's claims)") {
                    listing.amenities.sortedBy { it.distanceMeters ?: Int.MAX_VALUE }.forEach { place ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(place.category.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(place.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            place.distanceMeters?.let { Text(formatMeters(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
            }

            val e = listing.environment
            val ratings = listOf("Security" to e.security, "Noise" to e.noise, "Flood risk" to e.floodRisk,
                "Road access" to e.roadAccess, "Water" to e.water, "Power" to e.power)
            Section("Area ratings (self-reported)") {
                ratings.forEach { (label, value) -> InfoRow(label, value?.let { "$it / 5" } ?: "Not rated") }
            }
        }
        if (canDecide) DecisionBar(busy, "Approve & publish", onReject = { rejecting = true }, onApprove = onApprove)
    }

    if (rejecting) {
        ReasonDialog(
            title = "Send back to the agent",
            suggestions = listOf(
                "The video is too dark or shaky to see the rooms. Please re-record.",
                "The price doesn't match the property. Please check it.",
                "The pinned location doesn't match the area named.",
                "The description is too short. Add rooms, finishes and what's included.",
                "This looks like a duplicate of another listing."
            ),
            confirmLabel = "Send back",
            onDismiss = { rejecting = false },
            onConfirm = { rejecting = false; onReject(it) }
        )
    }
}
