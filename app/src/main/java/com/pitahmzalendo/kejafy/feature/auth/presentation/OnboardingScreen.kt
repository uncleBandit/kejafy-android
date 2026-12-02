package com.pitahmzalendo.kejafy.feature.auth.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HolidayVillage
import androidx.compose.material.icons.rounded.House
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SingleBed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToLong
import kotlin.math.sqrt

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    onIntentSelect: (UserIntent) -> Unit,
    onAreaChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onPriceRangeChange: (String, String) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = OnboardingStep.entries
    val stepIndex = steps.indexOf(state.currentStep)
    val isLastStep = stepIndex == steps.lastIndex
    // Remembered so the slide direction follows Next vs Back.
    val previousIndex = remember { mutableIntStateOf(stepIndex) }
    val forward = stepIndex >= previousIndex.intValue
    previousIndex.intValue = stepIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopGlow()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
        ) {
            TopBar(
                stepIndex = stepIndex,
                stepCount = steps.size,
                onBackClick = onBackClick,
                onSkipClick = onSkipClick
            )

            AnimatedContent(
                targetState = state.currentStep,
                transitionSpec = {
                    val direction = if (forward) 1 else -1
                    (slideInHorizontally { it / 4 * direction } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 * direction } + fadeOut())
                },
                label = "onboardingStep",
                modifier = Modifier.weight(1f)
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(top = 12.dp, bottom = 24.dp)
                ) {
                    when (step) {
                        OnboardingStep.INTENT_SELECTION -> IntentStep(state.selectedIntent, onIntentSelect)
                        OnboardingStep.PREFERRED_AREA -> AreaStep(state.preferredArea, onAreaChange, onNextClick)
                        OnboardingStep.PROPERTY_TYPE -> PropertyTypeStep(state.propertyType, onTypeChange)
                        OnboardingStep.PRICE_RANGE -> PriceStep(state, onPriceRangeChange)
                        OnboardingStep.NOTIFICATIONS -> NotificationsStep(state.notificationsEnabled, onNotificationsToggle)
                    }
                }
            }

            PrimaryButton(
                text = if (isLastStep) "Get started" else "Continue",
                enabled = state.currentStep != OnboardingStep.INTENT_SELECTION || state.selectedIntent != null,
                onClick = onNextClick,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
        }
    }
}

// ----------------------------------------------------------------------
// Chrome
// ----------------------------------------------------------------------

@Composable
private fun TopGlow() {
    val primary = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.9f, 0f),
                radius = size.width
            ),
            radius = size.width,
            center = Offset(size.width * 0.9f, 0f)
        )
    }
}

@Composable
private fun TopBar(stepIndex: Int, stepCount: Int, onBackClick: () -> Unit, onSkipClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            if (stepIndex > 0) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(stepCount) { i ->
                val fill by animateFloatAsState(if (i <= stepIndex) 1f else 0f, label = "progress$i")
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        TextButton(onClick = onSkipClick) {
            Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun StepHeader(eyebrow: String, title: String, subtitle: String) {
    Text(
        text = eyebrow.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(8.dp))
    Text(text = title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(8.dp))
    Text(text = subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(28.dp))
}

@Composable
private fun PrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

/** Shared selected/unselected look for cards, tiles and chips. */
@Composable
private fun Modifier.selectableCard(selected: Boolean, shape: RoundedCornerShape, onClick: () -> Unit): Modifier {
    val border by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        label = "border"
    )
    val container by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        label = "container"
    )
    return this
        .clip(shape)
        .background(container)
        .border(if (selected) 2.dp else 1.dp, border, shape)
        .clickable(onClick = onClick)
}

@Composable
private fun IconBadge(icon: ImageVector, selected: Boolean, size: Int = 48) {
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        label = "badge"
    )
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.32f).dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size((size * 0.5f).dp))
    }
}

// ----------------------------------------------------------------------
// Steps
// ----------------------------------------------------------------------

private data class IntentOption(val intent: UserIntent, val icon: ImageVector, val title: String, val subtitle: String)

private val intentOptions = listOf(
    IntentOption(UserIntent.RENT, Icons.Rounded.Key, "Rent a place", "Apartments, bedsitters and houses to move into"),
    IntentOption(UserIntent.BUY, Icons.Rounded.House, "Buy a home", "Own your space, from starter homes to villas"),
    IntentOption(UserIntent.INVEST, Icons.AutoMirrored.Rounded.TrendingUp, "Invest", "Land, rental units and commercial property")
)

@Composable
private fun IntentStep(selected: UserIntent?, onSelect: (UserIntent) -> Unit) {
    StepHeader(
        eyebrow = "Let's personalise KejaFy",
        title = "What brings you here?",
        subtitle = "We'll tune your feed to match. You can change this anytime."
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        intentOptions.forEach { option ->
            val isSelected = selected == option.intent
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableCard(isSelected, RoundedCornerShape(20.dp)) { onSelect(option.intent) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(option.icon, isSelected)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(option.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(2.dp))
                    Text(option.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

private val popularAreas = listOf(
    "Kilimani", "Westlands", "Kileleshwa", "Lavington", "Karen", "Runda",
    "Ruaka", "Kasarani", "Syokimau", "South B", "Nyali", "Kisumu"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AreaStep(area: String, onAreaChange: (String) -> Unit, onDone: () -> Unit) {
    val focusManager = LocalFocusManager.current
    StepHeader(
        eyebrow = "Location",
        title = "Where do you want to live?",
        subtitle = "Pick a neighbourhood or type any town."
    )
    OutlinedTextField(
        value = area,
        onValueChange = { onAreaChange(it.replace("\n", "")) },
        placeholder = { Text("Search neighbourhood or town") },
        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            if (area.isNotEmpty()) {
                IconButton(onClick = { onAreaChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = {
            focusManager.clearFocus()
            onDone()
        }),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(28.dp))
    Text("Popular areas", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(12.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        popularAreas.forEach { name ->
            val selected = area.equals(name, ignoreCase = true)
            Row(
                modifier = Modifier
                    .selectableCard(selected, RoundedCornerShape(50)) {
                        focusManager.clearFocus()
                        onAreaChange(if (selected) "" else name)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private data class TypeOption(val value: String, val label: String, val icon: ImageVector)

// Values match the backend's PropertyType names.
private val typeOptions = listOf(
    TypeOption("", "Any", Icons.Rounded.GridView),
    TypeOption("APARTMENT", "Apartment", Icons.Rounded.Apartment),
    TypeOption("HOUSE", "House", Icons.Rounded.House),
    TypeOption("TOWNHOUSE", "Townhouse", Icons.Rounded.HolidayVillage),
    TypeOption("BEDSITTER", "Bedsitter", Icons.Rounded.SingleBed),
    TypeOption("STUDIO", "Studio", Icons.Rounded.Weekend),
    TypeOption("LAND", "Land", Icons.Rounded.Landscape),
    TypeOption("COMMERCIAL", "Shop", Icons.Rounded.Storefront),
    TypeOption("OFFICE", "Office", Icons.Rounded.Business)
)

@Composable
private fun PropertyTypeStep(selected: String, onSelect: (String) -> Unit) {
    StepHeader(
        eyebrow = "Property",
        title = "What kind of place?",
        subtitle = "Choose the type you're most interested in."
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        typeOptions.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { option ->
                    val isSelected = selected == option.value
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .selectableCard(isSelected, RoundedCornerShape(20.dp)) { onSelect(option.value) }
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconBadge(option.icon, isSelected, size = 44)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            option.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private data class PriceScale(
    val max: Float,
    val step: Float,
    val suffix: String,
    val presets: List<Pair<String, ClosedFloatingPointRange<Float>>>
)

private val rentScale = PriceScale(
    max = 500_000f, step = 5_000f, suffix = "/month",
    presets = listOf(
        "Under 30K" to 0f..30_000f,
        "30K – 80K" to 30_000f..80_000f,
        "80K – 200K" to 80_000f..200_000f,
        "200K+" to 200_000f..500_000f
    )
)

private val buyScale = PriceScale(
    max = 200_000_000f, step = 500_000f, suffix = "",
    presets = listOf(
        "Under 5M" to 0f..5_000_000f,
        "5M – 15M" to 5_000_000f..15_000_000f,
        "15M – 50M" to 15_000_000f..50_000_000f,
        "50M+" to 50_000_000f..200_000_000f
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PriceStep(state: OnboardingUiState, onPriceRangeChange: (String, String) -> Unit) {
    val scale = if (state.selectedIntent == UserIntent.BUY || state.selectedIntent == UserIntent.INVEST) buyScale else rentScale
    val min = state.minPrice.toFloatOrNull()?.coerceIn(0f, scale.max) ?: 0f
    val max = state.maxPrice.toFloatOrNull()?.coerceIn(min, scale.max) ?: scale.max
    fun set(range: ClosedFloatingPointRange<Float>) = onPriceRangeChange(
        range.start.roundToLong().toString(), range.endInclusive.roundToLong().toString()
    )

    StepHeader(
        eyebrow = "Budget",
        title = if (scale === rentScale) "What's your monthly budget?" else "What's your budget?",
        subtitle = "We'll show you homes in this range first."
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Text("Price range", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${formatKes(min)} – ${formatKes(max)}${if (max >= scale.max) "+" else ""}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (scale.suffix.isNotEmpty()) {
                Text(
                    scale.suffix,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        // Squared scale: most people's budgets sit in the lower part of the
        // range, so give that part most of the track.
        fun toPosition(price: Float) = sqrt(price / scale.max)
        fun toPrice(position: Float) = ((position * position * scale.max) / scale.step).roundToLong() * scale.step
        RangeSlider(
            value = toPosition(min)..toPosition(max),
            onValueChange = { range -> set(toPrice(range.start)..toPrice(range.endInclusive)) }
        )
        Row {
            Text(formatKes(0f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(formatKes(scale.max) + "+", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    Spacer(Modifier.height(24.dp))
    Text("Quick picks", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(12.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        scale.presets.forEach { (label, range) ->
            val selected = min == range.start && max == range.endInclusive
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .selectableCard(selected, RoundedCornerShape(50)) { set(range) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun NotificationsStep(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    StepHeader(
        eyebrow = "Stay ahead",
        title = "Be first to new listings",
        subtitle = "Good homes go fast. Get a heads-up the moment one matches what you want."
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SampleNotification(Icons.Rounded.NotificationsActive, "New match in Kilimani", "Modern 2BR · KES 85,000/mo")
        SampleNotification(Icons.AutoMirrored.Rounded.TrendingDown, "Price drop", "3BR Kileleshwa is now 10% cheaper")
    }

    Spacer(Modifier.height(24.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableCard(enabled, RoundedCornerShape(20.dp)) { onToggle(!enabled) }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Notify me about matches", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "New listings and price drops only. No spam.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun SampleNotification(icon: ImageVector, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("now", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End)
    }
}

private fun formatKes(value: Float): String {
    val v = value.roundToLong()
    return when {
        v >= 1_000_000 -> "KES " + "%.1f".format(v / 1_000_000.0).removeSuffix(".0") + "M"
        v >= 1_000 -> "KES ${v / 1_000}K"
        else -> "KES $v"
    }
}
