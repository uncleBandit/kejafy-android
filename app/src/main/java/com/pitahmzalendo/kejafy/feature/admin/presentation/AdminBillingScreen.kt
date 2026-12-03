package com.pitahmzalendo.kejafy.feature.admin.presentation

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.admin.domain.BillingSettings
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption
import com.pitahmzalendo.kejafy.feature.profile.presentation.formatInstant
import com.pitahmzalendo.kejafy.feature.profile.presentation.periodLabel
import com.pitahmzalendo.kejafy.ui.components.formatPrice
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val Warn = Color(0xFF9A5B00)
private val CODE = Regex("^[A-Za-z][A-Za-z0-9_]{1,19}$")

/** Admin: the launch free period, seller plans and featured packages. */
@Composable
fun AdminBillingScreen(
    state: AdminBillingUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onOpen: (BillingEditor) -> Unit,
    onClose: () -> Unit,
    onSaveSettings: (freePeriodEndsAt: String?, freeListingLimit: Int) -> Unit,
    onSavePlan: (PlanOption, isNew: Boolean) -> Unit,
    onSavePackage: (FeaturedPackage, isNew: Boolean) -> Unit,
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
            AdminTopBar("Plans & pricing", "Seller plans, free period and featuring", onBackClick)
            val billing = state.billing
            when {
                state.notAllowed -> CenterMessage(Icons.Rounded.AdminPanelSettings, "Admins only", "This account doesn't have admin access.", null, null)
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.error != null || billing == null -> CenterMessage(Icons.Rounded.CloudOff, "Couldn't load billing", state.error ?: "", "Try again", onRetry)
                else -> Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 32.dp)
                ) {
                    SectionHeader("Launch free period", null, null)
                    SettingsCard(billing.settings) { onOpen(BillingEditor.Settings) }

                    SectionHeader("Seller plans", "Add plan") { onOpen(BillingEditor.Plan(null)) }
                    Text(
                        "New prices apply to future purchases. A new listing limit applies straight away to sellers on the plan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    if (billing.plans.isEmpty()) EmptyNote("No plans yet.")
                    billing.plans.forEach { plan ->
                        ItemCard(
                            icon = Icons.Rounded.WorkspacePremium,
                            title = plan.name,
                            code = plan.code,
                            active = plan.isActive,
                            price = "${formatPrice(Money(plan.amount, plan.currency))} ${periodLabel(plan.durationMonths)}",
                            detail = plan.listingLimit?.let { "Up to $it active listings" } ?: "Unlimited active listings",
                            description = plan.description
                        ) { onOpen(BillingEditor.Plan(plan)) }
                    }

                    SectionHeader("Featured packages", "Add package") { onOpen(BillingEditor.Package(null)) }
                    Text(
                        "Sellers buy these to put one live listing at the top of the feed. Featuring is paid even during the free period.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    if (billing.packages.isEmpty()) EmptyNote("No packages yet.")
                    billing.packages.forEach { pkg ->
                        ItemCard(
                            icon = Icons.Rounded.Star,
                            title = pkg.name,
                            code = pkg.code,
                            active = pkg.isActive,
                            price = formatPrice(Money(pkg.amount, pkg.currency)),
                            detail = "${pkg.durationDays} ${if (pkg.durationDays == 1) "day" else "days"} at the top of the feed",
                            description = pkg.description
                        ) { onOpen(BillingEditor.Package(pkg)) }
                    }
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }

    val billing = state.billing ?: return
    when (val editor = state.editor) {
        null -> Unit
        BillingEditor.Settings -> SettingsDialog(billing.settings, state.isSaving, state.editorError, onClose, onSaveSettings)
        is BillingEditor.Plan -> PlanDialog(editor.original, billing.settings.currency, billing.plans.size, state.isSaving, state.editorError, onClose, onSavePlan)
        is BillingEditor.Package -> PackageDialog(editor.original, billing.settings.currency, billing.packages.size, state.isSaving, state.editorError, onClose, onSavePackage)
    }
}

// ----------------------------------------------------------------------
// Cards
// ----------------------------------------------------------------------

@Composable
private fun SectionHeader(title: String, action: String?, onAction: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(action, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsCard(settings: BillingSettings, onEdit: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (settings.freePeriodActive) KejaAmber.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface)
            .border(1.dp, if (settings.freePeriodActive) KejaAmber else MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onEdit)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = if (settings.freePeriodActive) Warn else MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (settings.freePeriodActive) "Running until ${formatInstant(settings.freePeriodEndsAt) ?: "—"}" else "Ended: plan limits apply",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    if (settings.freePeriodActive) "Every seller can list without limit, and plans can't be bought yet."
                    else "Sellers without a plan get the free tier below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Free tier: ${settings.freeListingLimit} active ${if (settings.freeListingLimit == 1) "listing" else "listings"} per seller",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ItemCard(
    icon: ImageVector,
    title: String,
    code: String,
    active: Boolean,
    price: String,
    detail: String,
    description: String?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(8.dp))
                Pill(if (active) "On sale" else "Off sale", if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(price, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun Pill(text: String, color: Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier.clip(CircleShape).background(color.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
private fun EmptyNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
private fun CenterMessage(icon: ImageVector, title: String, body: String, action: String?, onAction: (() -> Unit)?) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onAction) { Text(action) }
        }
    }
}

// ----------------------------------------------------------------------
// Editors
// ----------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDialog(
    settings: BillingSettings,
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String?, Int) -> Unit
) {
    var running by rememberSaveable { mutableStateOf(settings.freePeriodActive) }
    // Day picked, as UTC midnight millis (what the date picker uses).
    var endDay by rememberSaveable { mutableStateOf(settings.freePeriodEndsAt?.takeIf { settings.freePeriodActive }?.let(::isoToUtcDayMillis)) }
    var limit by rememberSaveable { mutableStateOf(settings.freeListingLimit.toString()) }
    var picking by remember { mutableStateOf(false) }

    val limitValue = limit.toIntOrNull()?.takeIf { it in 0..1000 }
    val valid = limitValue != null && (!running || endDay != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Free period & free tier") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ToggleRow("Launch free period running", "Sellers list without limit; plans can't be bought.", running) { running = it }
                if (running) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(endDay?.let { "Free until ${formatDay(it)}" } ?: "Pick the last free day")
                    }
                } else if (settings.freePeriodActive) {
                    Text(
                        "Saving ends the free period now. Plan limits apply straight away; nothing already live is taken down.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warn,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                NumberField(limit, { limit = it }, "Free-tier active listings", "For sellers with no plan, once the free period is over.", limitValue == null)
                ErrorText(error)
            }
        },
        confirmButton = {
            Button(enabled = valid && !isSaving, onClick = { onSave(if (running) endDay?.let(::endOfDayEat) else null, limitValue!!) }) {
                if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel") } }
    )

    if (picking) {
        val today = System.currentTimeMillis()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = endDay,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= today - DAY_MS
            }
        )
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(onClick = { endDay = pickerState.selectedDateMillis ?: endDay; picking = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } }
        ) { DatePicker(pickerState) }
    }
}

@Composable
private fun PlanDialog(
    original: PlanOption?,
    currency: String,
    count: Int,
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (PlanOption, Boolean) -> Unit
) {
    val isNew = original == null
    var code by rememberSaveable { mutableStateOf(original?.code.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(original?.name.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(original?.description.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(original?.amount?.toPlainString()?.substringBefore('.').orEmpty()) }
    var unlimited by rememberSaveable { mutableStateOf(original != null && original.listingLimit == null) }
    var limit by rememberSaveable { mutableStateOf(original?.listingLimit?.toString().orEmpty()) }
    var months by rememberSaveable { mutableStateOf((original?.durationMonths ?: 1).toString()) }
    var order by rememberSaveable { mutableStateOf((original?.displayOrder ?: (count + 1)).toString()) }
    var active by rememberSaveable { mutableStateOf(original?.isActive ?: true) }

    val priceValue = price.toLongOrNull()?.takeIf { it >= 1 }
    val limitValue = limit.toIntOrNull()?.takeIf { it >= 1 }
    val monthsValue = months.toIntOrNull()?.takeIf { it in 1..36 }
    val orderValue = order.toIntOrNull()
    val codeOk = !isNew || CODE.matches(code)
    val valid = codeOk && name.isNotBlank() && priceValue != null && (unlimited || limitValue != null) && monthsValue != null && orderValue != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "New seller plan" else "Edit ${original!!.name}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (isNew) {
                    TextInput(code, { code = it.uppercase().take(20) }, "Code", "e.g. PREMIUM. Can't be changed later.", code.isNotEmpty() && !codeOk, KeyboardCapitalization.Characters)
                }
                TextInput(name, { name = it.take(60) }, "Name", null, false)
                TextInput(description, { description = it.take(500) }, "Description (optional)", null, false, singleLine = false)
                NumberField(price, { price = it }, "Price ($currency)", if (isNew) null else "Applies to future purchases only.", price.isNotEmpty() && priceValue == null)
                NumberField(months, { months = it }, "Length (months)", "1 to 36 months per purchase.", months.isNotEmpty() && monthsValue == null)
                ToggleRow("Unlimited listings", null, unlimited) { unlimited = it }
                if (!unlimited) {
                    NumberField(limit, { limit = it }, "Active listings allowed", if (isNew) null else "Applies right away to sellers on this plan.", limit.isNotEmpty() && limitValue == null)
                }
                NumberField(order, { order = it }, "Display order", "Lower numbers show first.", order.isNotEmpty() && orderValue == null)
                ToggleRow("On sale", "Off sale: can't be bought; current subscribers keep it until it runs out.", active) { active = it }
                ErrorText(error)
            }
        },
        confirmButton = {
            Button(enabled = valid && !isSaving, onClick = {
                onSave(
                    PlanOption(
                        code = if (isNew) code else original!!.code,
                        name = name.trim(),
                        description = description.trim().ifBlank { null },
                        amount = BigDecimal(priceValue!!),
                        currency = currency,
                        listingLimit = if (unlimited) null else limitValue,
                        durationMonths = monthsValue!!,
                        isActive = active,
                        displayOrder = orderValue!!
                    ),
                    isNew
                )
            }) { if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(if (isNew) "Create" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel") } }
    )
}

@Composable
private fun PackageDialog(
    original: FeaturedPackage?,
    currency: String,
    count: Int,
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (FeaturedPackage, Boolean) -> Unit
) {
    val isNew = original == null
    var code by rememberSaveable { mutableStateOf(original?.code.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(original?.name.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(original?.description.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(original?.amount?.toPlainString()?.substringBefore('.').orEmpty()) }
    var days by rememberSaveable { mutableStateOf(original?.durationDays?.toString().orEmpty()) }
    var order by rememberSaveable { mutableStateOf((original?.displayOrder ?: (count + 1)).toString()) }
    var active by rememberSaveable { mutableStateOf(original?.isActive ?: true) }

    val priceValue = price.toLongOrNull()?.takeIf { it >= 1 }
    val daysValue = days.toIntOrNull()?.takeIf { it in 1..365 }
    val orderValue = order.toIntOrNull()
    val codeOk = !isNew || CODE.matches(code)
    val valid = codeOk && name.isNotBlank() && priceValue != null && daysValue != null && orderValue != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "New featured package" else "Edit ${original!!.name}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (isNew) {
                    TextInput(code, { code = it.uppercase().take(20) }, "Code", "e.g. FEATURED_14D. Can't be changed later.", code.isNotEmpty() && !codeOk, KeyboardCapitalization.Characters)
                }
                TextInput(name, { name = it.take(60) }, "Name", null, false)
                TextInput(description, { description = it.take(500) }, "Description (optional)", null, false, singleLine = false)
                NumberField(price, { price = it }, "Price ($currency)", if (isNew) null else "Applies to future purchases only.", price.isNotEmpty() && priceValue == null)
                NumberField(days, { days = it }, "Days featured", "1 to 365 days.", days.isNotEmpty() && daysValue == null)
                NumberField(order, { order = it }, "Display order", "Lower numbers show first.", order.isNotEmpty() && orderValue == null)
                ToggleRow("On sale", null, active) { active = it }
                ErrorText(error)
            }
        },
        confirmButton = {
            Button(enabled = valid && !isSaving, onClick = {
                onSave(
                    FeaturedPackage(
                        code = if (isNew) code else original!!.code,
                        name = name.trim(),
                        description = description.trim().ifBlank { null },
                        amount = BigDecimal(priceValue!!),
                        currency = currency,
                        durationDays = daysValue!!,
                        isActive = active,
                        displayOrder = orderValue!!
                    ),
                    isNew
                )
            }) { if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(if (isNew) "Create" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel") } }
    )
}

@Composable
private fun TextInput(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    hint: String?,
    isError: Boolean,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        supportingText = hint?.let { { Text(it) } },
        isError = isError,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4,
        keyboardOptions = KeyboardOptions(capitalization = capitalization),
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
    )
}

@Composable
private fun NumberField(value: String, onChange: (String) -> Unit, label: String, hint: String?, isError: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit).take(9)) },
        label = { Text(label) },
        supportingText = hint?.let { { Text(it) } },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
    )
}

@Composable
private fun ToggleRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ErrorText(error: String?) {
    error?.let {
        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
    }
}

// ----------------------------------------------------------------------
// Dates: the picker works in UTC days; the free period ends at midnight Nairobi time after the picked day.
// ----------------------------------------------------------------------

private const val DAY_MS = 24 * 60 * 60 * 1000L
private const val NAIROBI_OFFSET_MS = 3 * 60 * 60 * 1000L

private fun utc(pattern: String) = SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

/** The picked day's UTC-midnight millis → the ISO instant when that day ends in Nairobi (UTC+3). */
private fun endOfDayEat(dayMillis: Long): String = utc("yyyy-MM-dd'T'HH:mm:ss'Z'").format(dayMillis + DAY_MS - NAIROBI_OFFSET_MS)

/** An ISO instant → the UTC-midnight millis of its Nairobi calendar day. */
private fun isoToUtcDayMillis(iso: String): Long? = runCatching {
    val instant = utc("yyyy-MM-dd'T'HH:mm:ss").parse(iso.take(19))!!.time
    // The moment a period ends at midnight belongs to the day before.
    val nairobi = instant + NAIROBI_OFFSET_MS - 1
    nairobi - Math.floorMod(nairobi, DAY_MS)
}.getOrNull()

private fun formatDay(dayMillis: Long): String = utc("d MMM yyyy").format(dayMillis)
