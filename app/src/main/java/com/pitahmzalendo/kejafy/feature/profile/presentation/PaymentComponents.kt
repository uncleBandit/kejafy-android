package com.pitahmzalendo.kejafy.feature.profile.presentation

import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.PaymentConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.PhoneAndroid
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

val MpesaGreen = Color(0xFF34A853)

/**
 * The M-Pesa part of a checkout: phone number, the "check your phone" and
 * failure states, and the pay button. [amountLabel] is e.g. "KES 1,000".
 */
@Composable
fun MpesaCheckout(
    phone: String,
    onPhoneChange: (String) -> Unit,
    payment: PaymentPhase,
    amountLabel: String?,
    payLabel: String,
    canPay: Boolean,
    onPay: () -> Unit,
    onCancelWaiting: () -> Unit,
    onTryAgain: () -> Unit,
    /** Offers card payment (Stripe) next to M-Pesa when set. */
    onPayByCard: (() -> Unit)? = null
) {
    val busy = payment.isBusy
    val phoneValid = isMpesaPhone(phone)
    Column {
        Text("Pay with M-Pesa", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text("M-Pesa phone number") },
            placeholder = { Text("0712 345 678") },
            leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MpesaGreen) },
            isError = phone.isNotBlank() && !phoneValid,
            supportingText = {
                Text(if (phone.isNotBlank() && !phoneValid) "Enter a Safaricom number, e.g. 0712345678" else "You'll get a prompt on this phone to enter your PIN.")
            },
            singleLine = true,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        )

        when (payment) {
            PaymentPhase.WaitingForPin -> Waiting(amountLabel, onCancelWaiting)
            is PaymentPhase.ConfirmingCard -> ConfirmingCard()
            is PaymentPhase.Failed -> FailedCard(payment.reason, onTryAgain)
            else -> Unit
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onPay,
            enabled = canPay && phoneValid && !busy,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (payment is PaymentPhase.Sending) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
            else Text(payLabel, fontWeight = FontWeight.Bold, color = Color.White)
        }
        if (onPayByCard != null) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPayByCard,
                enabled = canPay && !busy,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (payment is PaymentPhase.CardSheet) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else {
                    Icon(Icons.Rounded.CreditCard, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pay by card${amountLabel?.let { " · $it" } ?: ""}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConfirmingCard() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Text("Confirming your card payment", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text("This usually takes a few seconds.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(Modifier.fillMaxWidth().clip(CircleShape))
    }
}

/**
 * Opens Stripe's PaymentSheet when [payment] asks for it and reports how it
 * closed. Keep it in composition while a card payment can start.
 */
@Composable
fun CardSheetHost(payment: PaymentPhase, onPresented: () -> Unit, onOutcome: (CardSheetOutcome) -> Unit) {
    val context = LocalContext.current
    val currentOnOutcome by rememberUpdatedState(onOutcome)
    val sheet = remember {
        PaymentSheet.Builder { result ->
            currentOnOutcome(
                when (result) {
                    is PaymentSheetResult.Completed -> CardSheetOutcome.Completed
                    is PaymentSheetResult.Canceled -> CardSheetOutcome.Canceled
                    is PaymentSheetResult.Failed -> CardSheetOutcome.Failed(
                        result.error.localizedMessage ?: "The card payment didn't go through."
                    )
                }
            )
        }
    }.build()
    val pending = payment as? PaymentPhase.CardSheet
    LaunchedEffect(pending) {
        if (pending != null && !pending.presented) {
            // The key comes with each payment, so the backend can switch Stripe accounts.
            PaymentConfiguration.init(context, pending.checkout.publishableKey)
            sheet.presentWithPaymentIntent(
                pending.checkout.clientSecret,
                PaymentSheet.Configuration.Builder("KejaFy").build()
            )
            onPresented()
        }
    }
}

@Composable
private fun Waiting(amountLabel: String?, onCancel: () -> Unit) {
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
            "Enter your M-Pesa PIN to pay ${amountLabel.orEmpty()}. We'll confirm automatically.",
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
