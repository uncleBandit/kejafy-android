package com.pitahmzalendo.kejafy.feature.admin.presentation

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.admin.domain.VerificationEvent
import com.pitahmzalendo.kejafy.feature.admin.domain.VerificationEvidence
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.presentation.EnvironmentRatingsPicker
import com.pitahmzalendo.kejafy.feature.listings.domain.model.VerificationLevel
import com.pitahmzalendo.kejafy.feature.profile.presentation.formatInstant
import com.pitahmzalendo.kejafy.ui.components.VerifiedBadge
import com.pitahmzalendo.kejafy.ui.components.VerifiedBlue

/** The types the backend accepts for verification evidence. */
private val EVIDENCE_TYPES = arrayOf("image/jpeg", "image/png", "image/webp", "application/pdf")

@Composable
fun AdminListingToolsScreen(
    state: AdminListingToolsUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onOpen: (ToolsDialog) -> Unit,
    onClose: () -> Unit,
    onEditForm: ((VerifyForm) -> VerifyForm) -> Unit,
    onAddDocument: (Uri, String) -> Unit,
    onRemoveDocument: (Int) -> Unit,
    onVerify: () -> Unit,
    onRevoke: (String, Boolean) -> Unit,
    onArchive: () -> Unit,
    onEditRatings: (EnvironmentRatings) -> Unit,
    onResetRatings: () -> Unit,
    onSaveRatings: () -> Unit,
    onOpenDocument: (String) -> Unit,
    onMessageShown: () -> Unit,
    onSellerStandingClick: (Long) -> Unit = {}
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
            AdminTopBar("Listing tools", state.title.takeIf { it.isNotBlank() }, onBackClick)
            when {
                state.notAllowed -> Centered(Icons.Rounded.AdminPanelSettings, "Admins only", "This account doesn't have admin access.", null, null)
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.error != null && state.status == null ->
                    Centered(Icons.Rounded.CloudOff, "Couldn't load this listing", state.error, "Try again", onRetry)
                else -> Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 40.dp)
                ) {
                    VerificationSection(state, onOpen)
                    HistorySection(state.history, state.historyError, onOpenDocument)
                    RatingsSection(state, onEditRatings, onResetRatings, onSaveRatings)
                    ArchiveSection(state, onOpen)
                    state.sellerId?.let { sellerId ->
                        Header("Seller", "Strikes and what they currently block.")
                        OutlinedButton(onClick = { onSellerStandingClick(sellerId) }) { Text("Seller standing & strikes") }
                    }
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }

    when (state.dialog) {
        null -> Unit
        ToolsDialog.Verify -> VerifyDialog(state.form, state.verification != null, state.isSaving, state.dialogError, onEditForm, onAddDocument, onRemoveDocument, onVerify, onClose)
        ToolsDialog.Revoke -> RevokeDialog(state.isSaving, state.dialogError, onRevoke, onClose)
        ToolsDialog.Archive -> AlertDialog(
            onDismissRequest = onClose,
            title = { Text("Take this listing down?") },
            text = {
                Text("It leaves the feed and search straight away. The seller sees it as archived. Use this for reports and policy violations.")
            },
            confirmButton = {
                Button(
                    onClick = onArchive,
                    enabled = !state.isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { if (state.isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Take down") }
            },
            dismissButton = { TextButton(onClick = onClose, enabled = !state.isSaving) { Text("Cancel") } }
        )
    }
}

// ----------------------------------------------------------------------
// Sections
// ----------------------------------------------------------------------

@Composable
private fun Header(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 24.dp))
    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(16.dp)
    ) { content() }
}

@Composable
private fun VerificationSection(state: AdminListingToolsUiState, onOpen: (ToolsDialog) -> Unit) {
    Header("Verification", "Earned trust: only set it on evidence. Sellers can't buy it.")
    Card {
        val level = state.verification
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (level != null) VerifiedBadge(level) else Text("Not verified", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            level?.description ?: "Buyers see no badge on this listing.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (state.isArchived) {
            Text("Archived listings can't be verified.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onOpen(ToolsDialog.Verify) },
                enabled = !state.isArchived,
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedBlue)
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (level == null) "Verify" else "Change level")
            }
            if (level != null) {
                OutlinedButton(onClick = { onOpen(ToolsDialog.Revoke) }) {
                    Icon(Icons.Rounded.RemoveModerator, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Revoke")
                }
            }
        }
    }
}

@Composable
private fun HistorySection(history: List<VerificationEvent>, error: String?, onOpenDocument: (String) -> Unit) {
    Header("History", "Every verification decision, newest first.")
    Card {
        when {
            error != null && history.isEmpty() -> Text(error, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            history.isEmpty() -> Text("No decisions yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> history.forEachIndexed { i, event ->
                if (i > 0) Spacer(Modifier.height(14.dp))
                HistoryRow(event, onOpenDocument)
            }
        }
    }
}

@Composable
private fun HistoryRow(event: VerificationEvent, onOpenDocument: (String) -> Unit) {
    Column {
        Text(
            if (event.revoked) "Revoked" else "Verified · ${event.level?.label ?: "?"}",
            style = MaterialTheme.typography.titleSmall,
            color = if (event.revoked) MaterialTheme.colorScheme.error else VerifiedBlue
        )
        Text(
            listOfNotNull(event.reviewerName, formatInstant(event.createdAt)).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (event.evidence.isNotEmpty()) {
            Text(
                event.evidence.joinToString(", ") { it.label },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        event.notes?.takeIf { it.isNotBlank() }?.let {
            Text("“$it”", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 2.dp))
        }
        event.documents.forEachIndexed { i, ref ->
            Row(
                Modifier
                    .padding(top = 4.dp)
                    .clip(CircleShape)
                    .clickable { onOpenDocument(ref) }
                    .padding(vertical = 2.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Document ${i + 1}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun RatingsSection(
    state: AdminListingToolsUiState,
    onEditRatings: (EnvironmentRatings) -> Unit,
    onResetRatings: () -> Unit,
    onSaveRatings: () -> Unit
) {
    Header("Official area scores", "Replace the seller's scores, e.g. after a visit or a report. Saved as assessed by KejaFy.")
    Card {
        EnvironmentRatingsPicker(state.ratings, enabled = !state.isSaving, onChange = onEditRatings)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSaveRatings, enabled = state.ratingsChanged && !state.isSaving) {
                if (state.isSaving && state.dialog == null) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Save scores")
            }
            if (state.ratingsChanged) TextButton(onClick = onResetRatings, enabled = !state.isSaving) { Text("Undo changes") }
        }
    }
}

@Composable
private fun ArchiveSection(state: AdminListingToolsUiState, onOpen: (ToolsDialog) -> Unit) {
    Header("Take down", "Force-unpublish a live listing.")
    Card {
        if (state.isArchived) {
            Text("This listing is archived and no longer public.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        } else {
            OutlinedButton(
                onClick = { onOpen(ToolsDialog.Archive) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Archive listing")
            }
        }
    }
}

// ----------------------------------------------------------------------
// Dialogs
// ----------------------------------------------------------------------

@Composable
private fun VerifyDialog(
    form: VerifyForm,
    isReverify: Boolean,
    isSaving: Boolean,
    error: String?,
    onEdit: ((VerifyForm) -> VerifyForm) -> Unit,
    onAddDocument: (Uri, String) -> Unit,
    onRemoveDocument: (Int) -> Unit,
    onVerify: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) c.getString(0) else null
            } ?: "Document"
            onAddDocument(uri, name)
        }
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (isReverify) "Change verification" else "Verify listing") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Level", style = MaterialTheme.typography.titleSmall)
                VerificationLevel.entries.forEach { level ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onEdit { it.copy(level = level) } },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = form.level == level, onClick = { onEdit { it.copy(level = level) } })
                        Column {
                            Text(level.label, style = MaterialTheme.typography.bodyLarge)
                            Text(level.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Based on", style = MaterialTheme.typography.titleSmall)
                VerificationEvidence.entries.forEach { evidence ->
                    val checked = evidence in form.evidence
                    val toggle = { onEdit { it.copy(evidence = if (checked) it.evidence - evidence else it.evidence + evidence) } }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = toggle),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { toggle() })
                        Text(evidence.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = form.notes,
                    onValueChange = { v -> onEdit { it.copy(notes = v.take(2000)) } },
                    label = { Text(if (VerificationEvidence.OTHER in form.evidence) "Notes (required)" else "Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Documents", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Title deed, authority letter, inspection photos. JPG, PNG, WebP or PDF, up to 15 MB. Private: only admins can open them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                form.documents.forEach { doc -> DocumentRow(doc) { onRemoveDocument(doc.key) } }
                if (form.documents.size < 10) {
                    TextButton(onClick = { picker.launch(EVIDENCE_TYPES) }) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Attach documents")
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }
            }
        },
        confirmButton = {
            Button(onClick = onVerify, enabled = !isSaving, colors = ButtonDefaults.buttonColors(containerColor = VerifiedBlue)) {
                if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Verify")
            }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !isSaving) { Text("Cancel") } }
    )
}

@Composable
private fun DocumentRow(doc: EvidenceDocument, onRemove: () -> Unit) {
    Column(Modifier.padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(doc.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
        }
        when {
            doc.error != null -> Text(doc.error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            doc.isUploading -> LinearProgressIndicator(progress = { doc.progress }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        }
    }
}

@Composable
private fun RevokeDialog(isSaving: Boolean, error: String?, onRevoke: (String, Boolean) -> Unit, onClose: () -> Unit) {
    var reason by rememberSaveable { mutableStateOf("") }
    var misleading by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Revoke verification?") },
        text = {
            Column {
                Text(
                    "The badge goes away now, and the listing also stops being shown as featured.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(2000) },
                    label = { Text("Reason (kept in the audit trail)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { misleading = !misleading },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = misleading, onCheckedChange = { misleading = it })
                    Column {
                        Text("The listing misrepresented the property", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Fake, not as shown, or no authority to list. The seller gets a strike.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }
            }
        },
        confirmButton = {
            Button(
                onClick = { onRevoke(reason, misleading) },
                enabled = !isSaving && reason.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Revoke") }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !isSaving) { Text("Cancel") } }
    )
}

@Composable
private fun Centered(icon: ImageVector, title: String, body: String, action: String?, onAction: (() -> Unit)?) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction) { Text(action) }
        }
    }
}
