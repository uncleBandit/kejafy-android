package com.pitahmzalendo.kejafy.feature.profile.presentation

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
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.profile.domain.MembershipPlan
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanPrice
import com.pitahmzalendo.kejafy.ui.components.SignInRequired
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaInk
import com.pitahmzalendo.kejafy.ui.theme.KejaMintBright
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val MpesaGreen = Color(0xFF34A853)

@Composable
fun MembershipScreen(
    state: MembershipUiState,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    onRetry: () -> Unit,
    onSelectPlan: (MembershipPlan) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(14.dp))
            Text("Membership", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        when {
            state.needsSignIn -> SignInRequired(
                icon = Icons.Rounded.WorkspacePremium,
                title = "Become a member",
                body = "Sign in first, then unlock prices, exact locations and agent chat.",
                onSignInClick = onSignInClick
            )
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.error, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 40.dp))
                TextButton(onClick = onRetry) { Text("Try again") }
            }
            state.payment is PaymentPhase.Succeeded -> Success(state.payment.receipt, state.membership?.expiresAt, onDone)
            else -> Content(state, onSelectPlan, onPhoneChange, onPay, onCancelWaiting, onTryAgain)
        }
    }
}

@Composable
private fun Content(
    state: MembershipUiState,
    onSelectPlan: (MembershipPlan) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit
) {
    val membership = state.membership
    val plans = membership?.plans.orEmpty()
    val selected = plans.firstOrNull { it.plan == state.selectedPlan }
    val busy = state.payment is PaymentPhase.Sending || state.payment is PaymentPhase.WaitingForPin

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        // Hero
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(KejaForestNight, KejaForest)))
                .padding(22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(KejaAmber), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = KejaInk, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    if (membership?.active == true) "You're a member" else "Unlock every home",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            if (membership?.active == true) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "${membership.plan?.label ?: "Active"} plan · until ${formatInstant(membership.expiresAt) ?: "—"}",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(16.dp))
            Perk(Icons.Rounded.Sell, "See every price")
            Perk(Icons.Rounded.LocationOn, "Exact location and directions")
            Perk(Icons.Rounded.ChatBubble, "Chat with verified agents")
            Perk(Icons.Rounded.Forum, "Ask questions on any listing")
            Perk(Icons.Rounded.NotificationsActive, "First to hear about new homes")
        }

        Spacer(Modifier.height(24.dp))
        Text(
            if (membership?.active == true) "Extend your membership" else "Choose a plan",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(12.dp))
        val monthly = plans.firstOrNull { it.plan == MembershipPlan.MONTHLY }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            plans.forEach { price ->
                PlanCard(price, selected = price.plan == state.selectedPlan, saving = savingVsMonthly(price, monthly), enabled = !busy, modifier = Modifier.weight(1f)) {
                    onSelectPlan(price.plan)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Pay with M-Pesa", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.phone,
            onValueChange = onPhoneChange,
            label = { Text("M-Pesa phone number") },
            placeholder = { Text("0712 345 678") },
            leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MpesaGreen) },
            isError = state.phone.isNotBlank() && !state.phoneValid,
            supportingText = {
                Text(if (state.phone.isNotBlank() && !state.phoneValid) "Enter a Safaricom number, e.g. 0712345678" else "You'll get a prompt on this phone to enter your PIN.")
            },
            singleLine = true,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        )

        when (val payment = state.payment) {
            PaymentPhase.WaitingForPin -> Waiting(selected, onCancelWaiting)
            is PaymentPhase.Failed -> FailedCard(payment.reason, onTryAgain)
            else -> Unit
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onPay,
            enabled = state.phoneValid && selected != null && !busy,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (state.payment is PaymentPhase.Sending) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
            else Text(
                selected?.let { "Pay ${formatPrice(Money(it.amount, it.currency))} with M-Pesa" } ?: "Pay with M-Pesa",
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Card payments are coming soon. Memberships don't renew automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Perk(icon: ImageVector, text: String) {
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = KejaMintBright, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanCard(price: PlanPrice, selected: Boolean, saving: Int?, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .clip(shape)
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, shape)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(16.dp)
        ) {
            Text(price.plan.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(formatPrice(Money(price.amount, price.currency)), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("per ${price.plan.period}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (saving != null && saving > 0) {
            Text(
                "Save $saving%",
                style = MaterialTheme.typography.labelSmall,
                color = KejaInk,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp)
                    .clip(CircleShape)
                    .background(KejaAmber)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun Waiting(price: PlanPrice?, onCancel: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MpesaGreen.copy(alpha = 0.1f))
            .border(1.dp, MpesaGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text("Check your phone", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(
            "Enter your M-Pesa PIN to pay ${price?.let { formatPrice(Money(it.amount, it.currency)) } ?: ""}. We'll confirm automatically.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(color = MpesaGreen, modifier = Modifier.fillMaxWidth().clip(CircleShape))
        TextButton(onClick = onCancel) { Text("I didn't get a prompt") }
    }
}

@Composable
private fun FailedCard(reason: String, onTryAgain: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Rounded.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            TextButton(onClick = onTryAgain) { Text("Try again") }
        }
    }
}

@Composable
private fun Success(receipt: String?, expiresAt: String?, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Welcome to KejaFy membership", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            listOfNotNull(
                formatInstant(expiresAt)?.let { "Active until $it." },
                receipt?.let { "M-Pesa receipt $it." }
            ).joinToString(" ").ifBlank { "Prices, locations and agent chat are now unlocked." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Button(onClick = onDone, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(52.dp)) {
            Text("Start exploring", fontWeight = FontWeight.Bold)
        }
    }
}

/** How much the plan saves compared with paying monthly for the same time. */
private fun savingVsMonthly(price: PlanPrice, monthly: PlanPrice?): Int? {
    if (price.plan != MembershipPlan.YEARLY || monthly == null) return null
    val fullPrice = monthly.amount.multiply(12.toBigDecimal())
    if (fullPrice.signum() <= 0) return null
    return (fullPrice - price.amount).multiply(100.toBigDecimal()).divide(fullPrice, 0, RoundingMode.DOWN).toInt()
}

/** "2 Jan 2027" from an ISO-8601 instant. */
fun formatInstant(iso: String?): String? = iso?.let {
    runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        SimpleDateFormat("d MMM yyyy", Locale.US).format(parser.parse(it.take(19))!!)
    }.getOrNull()
}
