package com.pitahmzalendo.kejafy.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Space the floating bottom bar takes above the system navigation bar. */
val BottomBarSpace = 84.dp

/**
 * How much of the bottom the floating bar covers on the current screen.
 * Edge-to-edge screens (the video feed) read it to keep their content
 * clear of the bar; it is 0.dp on screens without the bar.
 */
val LocalBottomBarInset = compositionLocalOf<Dp> { 0.dp }

enum class TopLevelTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    ForYou(Screen.ReelFeed.route, "For you", Icons.Outlined.PlayCircle, Icons.Rounded.PlayCircle),
    Explore(Screen.Search.route, "Explore", Icons.Outlined.Search, Icons.Rounded.Search),
    Saved(Screen.Favorites.route, "Saved", Icons.Outlined.FavoriteBorder, Icons.Rounded.Favorite),
    Inbox(Screen.Conversations.route, "Inbox", Icons.Outlined.ChatBubbleOutline, Icons.Rounded.ChatBubble),
    Profile(Screen.Profile.route, "Profile", Icons.Outlined.Person, Icons.Rounded.Person);

    companion object {
        fun fromRoute(route: String?): TopLevelTab? = entries.firstOrNull { it.route == route }
    }
}

/**
 * Floating pill navigation. [dark] gives it a translucent dark look for the
 * full-screen video feed; elsewhere it's a light surface.
 */
@Composable
fun KejafyBottomBar(
    selected: TopLevelTab,
    dark: Boolean,
    onSelect: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    val container by animateColorAsState(
        if (dark) Color(0xE6101A1C) else MaterialTheme.colorScheme.surface, label = "barContainer"
    )
    val border by animateColorAsState(
        if (dark) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.outline, label = "barBorder"
    )
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(64.dp)
            .shadow(if (dark) 0.dp else 18.dp, shape)
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TopLevelTab.entries.forEach { tab ->
            BarItem(tab, tab == selected, dark) { onSelect(tab) }
        }
    }
}

@Composable
private fun BarItem(tab: TopLevelTab, selected: Boolean, dark: Boolean, onClick: () -> Unit) {
    val pill by animateColorAsState(
        when {
            !selected -> Color.Transparent
            dark -> Color.White.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.primaryContainer
        },
        label = "pill"
    )
    val tint = when {
        dark && selected -> Color.White
        dark -> Color.White.copy(alpha = 0.6f)
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(pill)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (selected) tab.selectedIcon else tab.icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Row {
                Spacer(Modifier.width(6.dp))
                Text(tab.label, color = tint, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}
