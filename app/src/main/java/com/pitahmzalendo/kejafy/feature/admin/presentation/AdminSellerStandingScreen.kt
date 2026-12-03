package com.pitahmzalendo.kejafy.feature.admin.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.agent.presentation.StandingSummaryCard
import com.pitahmzalendo.kejafy.feature.agent.presentation.StrikeRow

@Composable
fun AdminSellerStandingScreen(
    state: AdminSellerStandingUiState,
    sellerName: String?,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onOpen: (StandingDialog) -> Unit,
    onClose: () -> Unit,
    onIssue: (String) -> Unit,
    onLift: (Long, String) -> Unit,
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
            AdminTopBar("Seller standing", sellerName, onBackClick)
            val standing = state.standing
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                standing == null -> Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error ?: "Couldn't load this seller.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onRetry) { Text("Try again") }
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item { StandingSummaryCard(standing) }
                    item {
                        Text(
                            "Upheld listing reports and misleading-verification revocations give strikes automatically. " +
                                "Issue one here for anything else, e.g. an upheld report against the seller.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onOpen(StandingDialog.Issue) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("  Issue a strike")
                        }
                    }
                    item {
                        Text("Record", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 8.dp))
                    }
                    if (standing.strikes.isEmpty()) {
                        item { Text("No strikes, ever.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    items(standing.strikes, key = { it.id }) { strike ->
                        StrikeRow(strike, onLift = { onOpen(StandingDialog.Lift(strike)) })
                    }
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }

    when (val dialog = state.dialog) {
        null -> Unit
        StandingDialog.Issue -> TextDialog(
            title = "Issue a strike",
            body = "The seller sees these notes. Say what they did and what to fix.",
            label = "Notes for the seller",
            confirm = "Issue strike",
            destructive = true,
            isSaving = state.isSaving,
            error = state.dialogError,
            onConfirm = onIssue,
            onClose = onClose
        )
        is StandingDialog.Lift -> TextDialog(
            title = "Lift this strike?",
            body = "${dialog.strike.reason.label}. Standing is recalculated straight away.",
            label = "Reason (appeal upheld, issued by mistake…)",
            confirm = "Lift strike",
            destructive = false,
            isSaving = state.isSaving,
            error = state.dialogError,
            onConfirm = { onLift(dialog.strike.id, it) },
            onClose = onClose
        )
    }
}

@Composable
private fun TextDialog(
    title: String,
    body: String,
    label: String,
    confirm: String,
    destructive: Boolean,
    isSaving: Boolean,
    error: String?,
    onConfirm: (String) -> Unit,
    onClose: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = {
            Column {
                Text(body, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(text, { text = it.take(2000) }, label = { Text(label) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                enabled = !isSaving && text.isNotBlank(),
                colors = if (destructive) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) else ButtonDefaults.buttonColors()
            ) { if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(confirm) }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !isSaving) { Text("Cancel") } }
    )
}
