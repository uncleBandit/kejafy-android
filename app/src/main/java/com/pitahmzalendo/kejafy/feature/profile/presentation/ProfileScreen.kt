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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.profile.domain.UserProfile
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.ui.theme.KejaAmber
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaInk
import com.pitahmzalendo.kejafy.ui.theme.KejaMintBright

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onAgentClick: () -> Unit,
    onAdminClick: () -> Unit,
    onMembershipClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onComingSoon: (String) -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            Text("Profile", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(20.dp))

            when {
                !state.isSignedIn -> GuestCard(onSignInClick)
                state.isLoading && state.user == null -> Box(
                    Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
                else -> UserCard(state.user, onEditProfileClick)
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel("Your KejaFy")
            MenuCard {
                MenuRow(
                    Icons.Rounded.WorkspacePremium,
                    "Membership",
                    when {
                        !state.isSignedIn -> "Unlock prices, locations and agent chat"
                        state.membership?.active == true -> "Active until ${formatInstant(state.membership.expiresAt) ?: "—"}"
                        else -> "Free plan · upgrade to unlock everything"
                    },
                    KejaAmber,
                    onClick = onMembershipClick
                )
                MenuRow(Icons.Rounded.Tune, "Home preferences", "Area, type and budget") {
                    onComingSoon("Editing preferences is coming soon.")
                }
                val isAgent = state.user?.role == UserRole.AGENT || state.user?.role == UserRole.ADMIN
                MenuRow(
                    Icons.Rounded.Storefront,
                    if (isAgent) "Agent dashboard" else "List your property",
                    if (isAgent) "Your listings, videos and reviews" else "Become a verified agent",
                    onClick = onAgentClick
                )
            }

            if (state.user?.role == UserRole.ADMIN) {
                Spacer(Modifier.height(20.dp))
                SectionLabel("Admin")
                MenuCard {
                    MenuRow(Icons.Rounded.AdminPanelSettings, "Admin console", "Review agents, listings and reports", onClick = onAdminClick)
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("Support")
            MenuCard {
                MenuRow(Icons.Rounded.HelpOutline, "Help & safety", "Avoid scams, report a listing") {
                    onComingSoon("Help centre is coming soon.")
                }
            }

            if (state.isSignedIn) {
                Spacer(Modifier.height(20.dp))
                MenuCard {
                    MenuRow(Icons.AutoMirrored.Rounded.Logout, "Sign out", null, Color(0xFFE5484D), showChevron = false, onClick = onSignOutClick)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "KejaFy · Find your next home, the smart way",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun GuestCard(onSignInClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(KejaForestNight, KejaForest)))
            .padding(22.dp)
    ) {
        Text("You're browsing as a guest", color = Color.White, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            "Sign in to get the most out of KejaFy.",
            color = Color.White.copy(alpha = 0.72f),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(18.dp))
        Benefit(Icons.Rounded.Lock, "See prices and exact locations")
        Benefit(Icons.Rounded.ChatBubble, "Chat directly with verified agents")
        Benefit(Icons.Rounded.Favorite, "Save homes and get price-drop alerts")
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSignInClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = KejaInk),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Sign in or create account", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Benefit(icon: ImageVector, text: String) {
    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = KejaMintBright, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun UserCard(user: UserProfile?, onEditClick: () -> Unit) {
    val name = user?.let { "${it.firstName} ${it.lastName}".trim() }.orEmpty().ifBlank { "KejaFy member" }
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(KejaMintBright, MaterialTheme.colorScheme.primary))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString(""),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
            user?.avatarUrl?.let {
                AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp))
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            user?.email?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "Edit profile",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onEditClick)
                    .padding(vertical = 2.dp)
            )
            user?.role?.let { role ->
                Spacer(Modifier.height(8.dp))
                Text(
                    when (role) {
                        UserRole.AGENT -> "Agent"
                        UserRole.ADMIN -> "Admin"
                        UserRole.CUSTOMER -> "Home seeker"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun MenuCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) { content() }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    accent: Color = MaterialTheme.colorScheme.primary,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (showChevron) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
