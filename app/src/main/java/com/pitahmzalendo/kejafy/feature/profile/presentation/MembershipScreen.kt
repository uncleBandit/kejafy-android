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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.profile.domain.Membership
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption
import com.pitahmzalendo.kejafy.ui.components.SignInRequired
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaInk
import com.pitahmzalendo.kejafy.ui.theme.KejaMintBright
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Seller plans: how many listings a seller can have live or in review, and M-Pesa checkout. */
@Composable
fun MembershipScreen(
    state: MembershipUiState,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    onBecomeSellerClick: () -> Unit,
    onRetry: () -> Unit,
    onSelectPlan: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit,
    onDone: () -> Unit,
    onPayByCard: () -> Unit = {},
    onCardSheetPresented: () -> Unit = {},
    onCardOutcome: (CardSheetOutcome) -> Unit = {}
) {
    CardSheetHost(state.payment, onCardSheetPresented, onCardOutcome)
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
            Text("Seller plans", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        when {
            state.needsSignIn -> SignInRequired(
                icon = Icons.Rounded.Storefront,
                title = "Seller plans",
                body = "Sign in to list your property and choose a plan.",
                onSignInClick = onSignInClick
            )
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.error, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 40.dp))
                TextButton(onClick = onRetry) { Text("Try again") }
            }
            !state.isSeller -> NotSeller(state.membership?.freeListingLimit, onBecomeSellerClick)
            state.payment is PaymentPhase.Succeeded -> Success(state.payment.receipt, state.membership, onDone)
            else -> Content(state, onSelectPlan, onPhoneChange, onPay, onCancelWaiting, onTryAgain, onPayByCard)
        }
    }
}

@Composable
private fun Content(
    state: MembershipUiState,
    onSelectPlan: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit,
    onPayByCard: () -> Unit
) {
    val membership = state.membership ?: return
    val plans = membership.plans
    val selected = state.selectedOption
    val currentCode = membership.planCode?.takeIf { membership.active }
    val busy = state.payment.isBusy
    val canBuy = membership.canBuyPlans

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        CurrentPlanCard(membership)

        if (plans.isEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text(
                "No plans are on offer right now.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }

        Spacer(Modifier.height(24.dp))
        Text(
            when {
                !canBuy -> "Plans after the launch period"
                currentCode != null -> "Renew or change plan"
                else -> "Choose a plan"
            },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            if (!canBuy) "You can't buy a plan yet: listing is free for every seller until ${formatInstant(membership.freePeriodEndsAt) ?: "the launch period ends"}."
            else "More active listings with each plan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            plans.forEach { option ->
                PlanCard(
                    option = option,
                    selected = canBuy && option.code == selected?.code,
                    badge = if (option.code == currentCode) "Current" else null,
                    enabled = canBuy && !busy
                ) { onSelectPlan(option.code) }
            }
        }

        if (!canBuy) return@Column

        // A plan with fewer listings applies straight away, so warn before the limit drops.
        val currentLimit = membership.listingLimit
        val selectedLimit = selected?.listingLimit
        if (selected != null && currentCode != null && selectedLimit != null && (currentLimit == null || selectedLimit < currentLimit)) {
            Note(
                "Switching to ${selected.name} applies as soon as you pay: your limit drops to $selectedLimit active listings. " +
                    "Listings that are already live stay live."
            )
        }

        Spacer(Modifier.height(24.dp))
        MpesaCheckout(
            phone = state.phone,
            onPhoneChange = onPhoneChange,
            payment = state.payment,
            amountLabel = selected?.let { formatPrice(Money(it.amount, it.currency)) },
            payLabel = selected?.let { "Pay ${formatPrice(Money(it.amount, it.currency))} for ${it.name}" } ?: "Pay with M-Pesa",
            canPay = selected != null,
            onPay = onPay,
            onCancelWaiting = onCancelWaiting,
            onTryAgain = onTryAgain,
            onPayByCard = onPayByCard
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Each payment adds the plan's length on top of any time you have left. Plans don't renew automatically. " +
                "If a plan ends, your live listings stay up; you just can't submit more than the free ${membership.freeListingLimit}.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** The seller's plan and how much of its listing allowance is in use. */
@Composable
private fun CurrentPlanCard(membership: Membership) {
    val limit = membership.listingLimit
    val fraction = when {
        limit == null -> 0f
        limit > 0 -> (membership.activeListings.toFloat() / limit).coerceIn(0f, 1f)
        else -> 1f
    }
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
            Column {
                Text(
                    if (membership.freePeriodActive) "Free launch period" else "${membership.planLabel} plan",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    when {
                        membership.freePeriodActive -> "Unlimited listings until ${formatInstant(membership.freePeriodEndsAt) ?: "—"}"
                        membership.active -> "Active until ${formatInstant(membership.expiresAt) ?: "—"}"
                        else -> "Free · up to ${membership.freeListingLimit} active listings"
                    },
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${membership.activeListings}", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                if (limit == null) " active listings · no limit" else " of $limit active listings",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        if (limit != null) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { fraction },
                color = if (membership.atLimit) KejaAmber else KejaMintBright,
                trackColor = Color.White.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            when {
                membership.atLimit -> "You've reached your limit. Upgrade, or archive a listing, to submit another."
                membership.freePeriodActive -> "After the launch period, sellers without a plan can have ${membership.freeListingLimit} active listings. Nothing already live is taken down."
                else -> "Live and in-review listings count. Drafts and archived ones don't."
            },
            color = if (membership.atLimit) KejaAmber else Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun PlanCard(option: PlanOption, selected: Boolean, badge: String?, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .clip(shape)
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, shape)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(option.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                option.description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    option.listingLimit?.let { "Up to $it active listings" } ?: "Unlimited active listings",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatPrice(Money(option.amount, option.currency)), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(periodLabel(option.durationMonths), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (badge != null) {
            Text(
                badge,
                style = MaterialTheme.typography.labelSmall,
                color = KejaInk,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp)
                    .clip(CircleShape)
                    .background(if (badge == "Current") KejaMintBright else KejaAmber)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun Note(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(KejaAmber.copy(alpha = 0.14f))
            .padding(14.dp)
    ) {
        Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF9A5B00), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Home seekers (and admins) don't buy plans: browsing, prices and chat are free. */
@Composable
private fun NotSeller(freeListingLimit: Int?, onBecomeSellerClick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(88.dp).clip(RoundedCornerShape(30.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Plans are for sellers", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Finding a home on KejaFy is free: prices, exact locations and chat included. " +
                "Plans are for agents, owners and developers who list homes" +
                (freeListingLimit?.let { ", and the first $it listings are free." } ?: "."),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Button(onClick = onBecomeSellerClick, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(52.dp)) {
            Text("List your property", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Success(receipt: String?, membership: Membership?, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            membership?.planName?.let { "You're on $it" } ?: "Payment received",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            listOfNotNull(
                membership?.let {
                    (it.listingLimit?.let { n -> "Up to $n active listings" } ?: "Unlimited active listings") +
                        (formatInstant(it.expiresAt)?.let { d -> " until $d." } ?: ".")
                },
                receipt?.let { "M-Pesa receipt $it." }
            ).joinToString(" ").ifBlank { "Your plan is active." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Button(onClick = onDone, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(52.dp)) {
            Text("Back to my listings", fontWeight = FontWeight.Bold)
        }
    }
}

/** "per month", "for 3 months". */
fun periodLabel(months: Int) = if (months == 1) "per month" else "for $months months"

/** "2 Jan 2027" from an ISO-8601 instant. */
fun formatInstant(iso: String?): String? = iso?.let {
    runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        SimpleDateFormat("d MMM yyyy", Locale.US).format(parser.parse(it.take(19))!!)
    }.getOrNull()
}
