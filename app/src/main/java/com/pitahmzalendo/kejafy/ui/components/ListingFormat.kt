package com.pitahmzalendo.kejafy.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector
import com.pitahmzalendo.kejafy.feature.listings.domain.model.AmenityCategory
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import java.text.NumberFormat
import java.util.Locale

// Display helpers shared by the feed and listing screens.

/** "KES 85,000", or "KES 9.5M" for sale prices. */
fun formatPrice(price: Money): String {
    val amount = price.amount.toDouble()
    return if (amount >= 1_000_000) {
        "${price.currency} " + "%.1f".format(Locale.US, amount / 1_000_000).removeSuffix(".0") + "M"
    } else {
        "${price.currency} " + NumberFormat.getIntegerInstance(Locale.US).format(price.amount)
    }
}

fun formatMeters(meters: Int): String =
    if (meters < 1000) "$meters m" else formatKm(meters / 1000.0)

fun formatKm(km: Double): String =
    if (km < 1) "${(km * 1000).toInt()} m" else "%.1f km".format(Locale.US, km).replace(".0 km", " km")

/** 950, 1.2K, 3M */
fun formatCount(count: Long): String = when {
    count >= 1_000_000 -> "%.1fM".format(Locale.US, count / 1_000_000.0).replace(".0M", "M")
    count >= 1_000 -> "%.1fK".format(Locale.US, count / 1_000.0).replace(".0K", "K")
    else -> count.toString()
}

fun PropertyType.label(): String = when (this) {
    PropertyType.COMMERCIAL -> "Shop"
    else -> name.lowercase().replaceFirstChar(Char::uppercase)
}

fun AmenityCategory.label(): String = when (this) {
    AmenityCategory.EDUCATION -> "School"
    AmenityCategory.HEALTHCARE -> "Health"
    AmenityCategory.TRANSPORT -> "Transport"
    AmenityCategory.SHOPPING -> "Shopping"
    AmenityCategory.SECURITY -> "Security"
    AmenityCategory.RECREATION -> "Recreation"
    AmenityCategory.FINANCIAL -> "Banking"
    AmenityCategory.DINING -> "Food & drink"
    AmenityCategory.WORSHIP -> "Worship"
    AmenityCategory.FUEL -> "Fuel"
    AmenityCategory.OTHER -> "Nearby"
}

fun AmenityCategory.icon(): ImageVector = when (this) {
    AmenityCategory.EDUCATION -> Icons.Rounded.School
    AmenityCategory.HEALTHCARE -> Icons.Rounded.LocalHospital
    AmenityCategory.TRANSPORT -> Icons.Rounded.DirectionsBus
    AmenityCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    AmenityCategory.SECURITY -> Icons.Rounded.Shield
    AmenityCategory.RECREATION -> Icons.Rounded.Park
    AmenityCategory.FINANCIAL -> Icons.Rounded.AccountBalance
    AmenityCategory.DINING -> Icons.Rounded.Restaurant
    AmenityCategory.WORSHIP -> Icons.Rounded.Church
    AmenityCategory.FUEL -> Icons.Rounded.LocalGasStation
    AmenityCategory.OTHER -> Icons.Rounded.Place
}
