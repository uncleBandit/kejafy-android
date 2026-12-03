package com.pitahmzalendo.kejafy.feature.profile.presentation

import android.util.Log
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.CardCheckout
import com.pitahmzalendo.kejafy.feature.profile.domain.PaymentState
import kotlinx.coroutines.delay

sealed interface PaymentPhase {
    data object Idle : PaymentPhase
    data object Sending : PaymentPhase
    /** The STK push reached the phone; waiting for the user's PIN. */
    data object WaitingForPin : PaymentPhase
    data class Succeeded(val receipt: String?) : PaymentPhase
    data class Failed(val reason: String) : PaymentPhase
    /** Stripe's card sheet should open (or is open, once [presented]). */
    data class CardSheet(val checkout: CardCheckout, val presented: Boolean = false) : PaymentPhase
    /** Stripe accepted the card; waiting for our backend to confirm via its webhook. */
    data class ConfirmingCard(val transactionId: Long) : PaymentPhase
}

/** A payment is under way, so the form is locked. */
val PaymentPhase.isBusy: Boolean
    get() = this is PaymentPhase.Sending || this is PaymentPhase.WaitingForPin ||
        this is PaymentPhase.CardSheet || this is PaymentPhase.ConfirmingCard

/** How the card sheet closed. */
sealed interface CardSheetOutcome {
    data object Completed : CardSheetOutcome
    data object Canceled : CardSheetOutcome
    data class Failed(val message: String) : CardSheetOutcome
}

/** Safaricom numbers, the same rule as the backend: 07…/01… or 2547…/2541… */
private val MPESA_PHONE = Regex("^(0[71][0-9]{8}|\\+?254[71][0-9]{8})$")

fun isMpesaPhone(phone: String) = MPESA_PHONE.matches(phone.replace(" ", ""))

fun cleanPhoneInput(phone: String) = phone.filter { it.isDigit() || it == '+' }.take(13)

/**
 * Checks an M-Pesa payment every 3 s for up to ~2 minutes (prompts time out
 * after about a minute) and returns how it ended.
 */
suspend fun AccountRepository.awaitPayment(transactionId: Long, noAnswerMessage: String): PaymentPhase {
    repeat(40) {
        delay(3_000)
        val update = getPaymentStatus(transactionId).getOrElse { e ->
            Log.w("PaymentPolling", "Status check failed", e)
            return@repeat
        }
        when (update.state) {
            PaymentState.PENDING -> Unit
            PaymentState.SUCCEEDED -> return PaymentPhase.Succeeded(update.receipt)
            PaymentState.FAILED, PaymentState.EXPIRED ->
                return PaymentPhase.Failed(update.failureReason ?: "The payment didn't go through. You haven't been charged.")
        }
    }
    return PaymentPhase.Failed(noAnswerMessage)
}
