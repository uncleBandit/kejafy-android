package com.pitahmzalendo.kejafy.feature.messaging.presentation

import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.ui.components.SellerReportReasons
import com.pitahmzalendo.kejafy.ui.components.ReportDialog
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import com.pitahmzalendo.kejafy.feature.messaging.domain.model.sellerProfileId
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.messaging.domain.model.Message
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    conversationId: Long,
    state: ChatUiState,
    onSendMessage: (Long, String) -> Unit,
    onBackClick: () -> Unit,
    onListingClick: (Long) -> Unit,
    onMessageShown: () -> Unit,
    onReport: (ReportReason, String?) -> Unit = { _, _ -> },
    onSellerClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }
    var reporting by remember { mutableStateOf(false) }
    if (reporting) {
        ReportDialog(
            title = "Report ${state.conversation?.otherParticipantName ?: "this seller"}",
            reasons = SellerReportReasons,
            onDismiss = { reporting = false }
        ) { reason, details ->
            reporting = false
            onReport(reason, details)
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snackbarHostState.showSnackbar(it); onMessageShown() } }
    var draft by rememberSaveable(conversationId) { mutableStateOf("") }
    val listState = rememberLazyListState()
    val items = remember(state.messages) { withDayHeaders(state.messages) }
    LaunchedEffect(items.size) { if (items.isNotEmpty()) listState.animateScrollToItem(items.lastIndex) }
    val conversation = state.conversation

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBackClick),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Spacer(Modifier.width(6.dp))
                val sellerId = conversation?.sellerProfileId
                val openSeller = Modifier.clickable(enabled = sellerId != null, onClickLabel = "View profile") { sellerId?.let(onSellerClick) }
                Box(Modifier.clip(CircleShape).then(openSeller)) {
                    Avatar(conversation?.otherParticipantName ?: "", conversation?.otherParticipantAvatarUrl, 40)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        conversation?.otherParticipantName ?: "Chat",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = openSeller
                    )
                    conversation?.listingTitle?.let { title ->
                        Row(
                            Modifier.clickable(enabled = conversation.listingId != null) { conversation.listingId?.let(onListingClick) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (state.conversation?.otherParticipantId != null) {
                    Box {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).clickable { menuOpen = true },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.MoreVert, contentDescription = "More") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            state.conversation.sellerProfileId?.let { id ->
                                DropdownMenuItem(
                                    text = { Text("View profile") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    onClick = { menuOpen = false; onSellerClick(id) }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Report seller") },
                                leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
                                onClick = { menuOpen = false; reporting = true }
                            )
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))

            // Messages
            Box(Modifier.weight(1f)) {
                when {
                    state.isLoading && state.messages.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    state.error != null && state.messages.isEmpty() -> Text(
                        state.error, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center).padding(40.dp)
                    )
                    state.messages.isEmpty() -> Text(
                        "Say hello and ask about viewing times, deposit or anything else.",
                        style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center).padding(40.dp)
                    )
                    else -> LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items, key = { it.key }) { item ->
                            when (item) {
                                is ChatItem.Day -> DayHeader(item.label)
                                is ChatItem.Bubble -> Bubble(item.message)
                            }
                        }
                    }
                }
            }

            // Composer
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(2000) },
                    placeholder = { Text("Message") },
                    maxLines = 5,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(enabled = draft.isNotBlank()) {
                            onSendMessage(conversationId, draft)
                            draft = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp))
    }
}

private sealed interface ChatItem {
    val key: String
    data class Day(val label: String) : ChatItem { override val key = "day-$label" }
    data class Bubble(val message: Message) : ChatItem { override val key = "msg-${message.id}" }
}

private fun withDayHeaders(messages: List<Message>): List<ChatItem> {
    val out = mutableListOf<ChatItem>()
    var lastDay: String? = null
    messages.forEach { m ->
        val day = dayLabel(m.sentAt)
        if (day != lastDay) {
            out += ChatItem.Day(day)
            lastDay = day
        }
        out += ChatItem.Bubble(m)
    }
    return out
}

@Composable
private fun DayHeader(label: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun Bubble(message: Message) {
    val mine = message.isMine
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp, topEnd = 20.dp,
                        bottomStart = if (mine) 20.dp else 6.dp,
                        bottomEnd = if (mine) 6.dp else 20.dp
                    )
                )
                .background(if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                .then(if (mine) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                message.body,
                style = MaterialTheme.typography.bodyLarge,
                color = if (mine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (message.isPending) {
                    Icon(Icons.Rounded.Schedule, contentDescription = "Sending", tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f), modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    timeLabel(message.sentAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mine) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// The backend sends local date-times without a zone (server time, EAT).

private fun parse(iso: String): Date? = runCatching { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(iso.take(19)) }.getOrNull()

private fun timeLabel(iso: String): String = parse(iso)?.let { SimpleDateFormat("HH:mm", Locale.US).format(it) }.orEmpty()

private fun dayLabel(iso: String): String {
    val date = parse(iso) ?: return ""
    val day = Calendar.getInstance().apply { time = date }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    fun Calendar.sameDay(o: Calendar) = get(Calendar.YEAR) == o.get(Calendar.YEAR) && get(Calendar.DAY_OF_YEAR) == o.get(Calendar.DAY_OF_YEAR)
    return when {
        day.sameDay(today) -> "Today"
        day.sameDay(yesterday) -> "Yesterday"
        else -> SimpleDateFormat("EEE d MMM", Locale.US).format(date)
    }
}

/** "14:05" today, "Yesterday", or "2 Dec" for the inbox list. */
fun chatTimeLabel(iso: String): String {
    val date = parse(iso) ?: return ""
    return when (val day = dayLabel(iso)) {
        "Today" -> SimpleDateFormat("HH:mm", Locale.US).format(date)
        "Yesterday" -> day
        else -> SimpleDateFormat("d MMM", Locale.US).format(date)
    }
}
