package com.pitahmzalendo.kejafy.feature.auth.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Villa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pitahmzalendo.kejafy.ui.components.LightSystemBarIcons
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestLight
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaGreen
import com.pitahmzalendo.kejafy.ui.theme.KejaInk
import com.pitahmzalendo.kejafy.ui.theme.KejaMintBright

/** The first screen a new user sees: sign in with Google or browse as a guest. */
@Composable
fun SignInScreen(
    state: SignInUiState,
    onGoogleSignInClick: () -> Unit,
    onGuestContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LightSystemBarIcons()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KejaForestNight, KejaForest, KejaForestNight)))
    ) {
        AmbientGlow()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            BrandMark(modifier = Modifier.padding(top = 16.dp))

            ListingPreviewStack(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            Text(
                text = "Find your next home,\nthe smart way.",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Watch video tours, check the neighbourhood and chat with verified agents, all in one place.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.72f)
            )
            Spacer(Modifier.height(28.dp))

            GoogleButton(isLoading = state.isLoading, onClick = onGoogleSignInClick)
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onGuestContinueClick,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Explore as a guest", color = Color.White, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = state.errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
                Text(
                    text = state.errorMessage.orEmpty(),
                    color = Color(0xFFFF8A80),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Text(
                text = "By continuing you agree to KejaFy's Terms and Privacy Policy.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(KejaMintBright, KejaGreen))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = KejaForestNight, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = "KejaFy",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )
    }
}

/** Soft blurred-looking light blobs behind the content. */
@Composable
private fun AmbientGlow() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(KejaGreen.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.18f),
                radius = size.width * 0.8f
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.85f, size.height * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(KejaAmber.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.05f, size.height * 0.5f),
                radius = size.width * 0.6f
            ),
            radius = size.width * 0.6f,
            center = Offset(size.width * 0.05f, size.height * 0.5f)
        )
    }
}

/** Three floating "listing" cards previewing what the app looks like. */
@Composable
private fun ListingPreviewStack(modifier: Modifier = Modifier) {
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatOffset"
    )

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val cardWidth = (maxWidth * 0.62f).coerceAtMost(260.dp)
        val cardHeight = (maxHeight * 0.78f).coerceIn(180.dp, 300.dp)

        PreviewCard(
            title = "4BR Townhouse",
            area = "Lavington",
            price = "KES 250K/mo",
            icon = Icons.Rounded.Villa,
            photo = listOf(Color(0xFF3B6E8F), Color(0xFF1E3A4C)),
            modifier = Modifier
                .size(cardWidth * 0.86f, cardHeight * 0.86f)
                .offset(x = -(cardWidth * 0.42f), y = (-float).dp)
                .rotate(-9f)
        )
        PreviewCard(
            title = "Studio",
            area = "Westlands",
            price = "KES 42K/mo",
            icon = Icons.Rounded.Apartment,
            photo = listOf(Color(0xFF8F6A3B), Color(0xFF4C341E)),
            modifier = Modifier
                .size(cardWidth * 0.86f, cardHeight * 0.86f)
                .offset(x = cardWidth * 0.42f, y = (float * 0.7f).dp)
                .rotate(8f)
        )
        PreviewCard(
            title = "Modern 2BR Apartment",
            area = "Kilimani, Nairobi",
            price = "KES 85,000/mo",
            icon = Icons.Rounded.Apartment,
            photo = listOf(Color(0xFF14A37F), Color(0xFF0A4D3D)),
            featured = true,
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .offset(y = (float * 0.5f).dp)
        )
    }
}

@Composable
private fun PreviewCard(
    title: String,
    area: String,
    price: String,
    icon: ImageVector,
    photo: List<Color>,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .shadow(if (featured) 24.dp else 8.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Color.White)
    ) {
        // Stand-in for the video thumbnail.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Brush.linearGradient(photo))
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 18.dp)
            )
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("0:15", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            if (featured) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFE5484D), modifier = Modifier.size(16.dp))
                }
            }
        }
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = KejaInk, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                if (featured) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = KejaGreen, modifier = Modifier.size(16.dp))
                }
            }
            Text(area, color = KejaInk.copy(alpha = 0.55f), fontSize = 12.sp, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            Text(price, color = KejaGreen, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            if (featured) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniPill(Icons.Rounded.DirectionsBus, "300m")
                    MiniPill(Icons.Rounded.Shield, "Safe 4/5")
                }
            }
        }
    }
}

@Composable
private fun MiniPill(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(KejaGreen.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = KejaGreen, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, color = KejaGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GoogleButton(isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = KejaInk,
            disabledContainerColor = Color.White.copy(alpha = 0.85f),
            disabledContentColor = KejaInk
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = KejaForestLight)
        } else {
            GoogleLogo(modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text("Continue with Google", style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
        }
    }
}

/** Google's four-colour "G", drawn with arcs. */
@Composable
private fun GoogleLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.22f
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        fun arc(color: Color, start: Float, sweep: Float) = drawArc(
            color = color, startAngle = start, sweepAngle = sweep, useCenter = false,
            topLeft = topLeft, size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        arc(Color(0xFFEA4335), 200f, 115f) // red, top
        arc(Color(0xFFFBBC05), 135f, 65f)  // yellow, left
        arc(Color(0xFF34A853), 40f, 95f)   // green, bottom
        arc(Color(0xFF4285F4), -10f, 50f)  // blue, right
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(size.width / 2, size.height / 2 - stroke / 2),
            size = Size(size.width / 2 - inset + stroke / 2, stroke)
        )
    }
}
