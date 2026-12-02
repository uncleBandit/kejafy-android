package com.pitahmzalendo.kejafy.feature.reels.presentation

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyReel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pitahmzalendo.kejafy.feature.reels.presentation.components.ReelOverlay
import com.pitahmzalendo.kejafy.navigation.LocalBottomBarInset
import com.pitahmzalendo.kejafy.feature.reels.presentation.components.ReelPlayer
import com.pitahmzalendo.kejafy.ui.components.LightSystemBarIcons
import com.pitahmzalendo.kejafy.ui.theme.KejaForest
import com.pitahmzalendo.kejafy.ui.theme.KejaForestNight
import com.pitahmzalendo.kejafy.ui.theme.KejaGreen
import com.pitahmzalendo.kejafy.ui.theme.KejaMintBright

@Composable
fun ReelFeedScreen(
    state: ReelFeedUiState,
    isSignedIn: Boolean,
    savedIds: Set<Long>,
    onSaveClick: (PropertyReel) -> Unit,
    onMessageShown: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onLikeClick: (Long) -> Unit,
    onShareClick: (Long) -> Unit,
    onViewPropertyClick: (Long) -> Unit,
    onUnlockClick: (Long) -> Unit,
    onFilterChange: (FeedFilter) -> Unit,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LightSystemBarIcons()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when {
            state.reels.isNotEmpty() -> Feed(state, isSignedIn, savedIds, onSaveClick, onLoadMore, onLikeClick, onShareClick, onViewPropertyClick, onUnlockClick)
            state.isLoading -> FeedLoading()
            state.error != null -> FeedMessage(
                icon = Icons.Rounded.CloudOff,
                title = "Can't reach KejaFy",
                body = state.error,
                action = "Try again",
                onAction = onRetry
            )
            else -> FeedMessage(
                icon = Icons.Rounded.HomeWork,
                title = if (state.filter == FeedFilter.ForYou) "No listings yet" else "Nothing here yet",
                body = when (state.filter) {
                    FeedFilter.ForYou -> "New homes are added every day. Check back soon."
                    FeedFilter.Rent -> "No rentals right now. New homes are added every day."
                    FeedFilter.Buy -> "No homes for sale right now. New homes are added every day."
                },
                action = "Refresh",
                onAction = onRetry
            )
        }

        TopBar(state.filter, onFilterChange, onMapClick)

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(state.message) {
            state.message?.let {
                snackbarHostState.showSnackbar(it)
                onMessageShown()
            }
        }
        SnackbarHost(
            snackbarHostState,
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = LocalBottomBarInset.current)
        )
    }
}

@Composable
private fun Feed(
    state: ReelFeedUiState,
    isSignedIn: Boolean,
    savedIds: Set<Long>,
    onSaveClick: (PropertyReel) -> Unit,
    onLoadMore: () -> Unit,
    onLikeClick: (Long) -> Unit,
    onShareClick: (Long) -> Unit,
    onViewPropertyClick: (Long) -> Unit,
    onUnlockClick: (Long) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { state.reels.size })

    // Fetch the next page a few reels before the end.
    LaunchedEffect(pagerState.currentPage, state.reels.size) {
        if (pagerState.currentPage >= state.reels.size - 3) onLoadMore()
    }

    VerticalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        key = { state.reels[it].propertyId },
        modifier = Modifier.fillMaxSize()
    ) { page ->
        val reel = state.reels[page]
        Box(modifier = Modifier.fillMaxSize()) {
            ReelPlayer(
                videoUrl = reel.videoUrl,
                thumbnailUrl = reel.thumbnailUrl,
                isActive = pagerState.currentPage == page && !pagerState.isScrollInProgress
            )
            ReelOverlay(
                reel = reel,
                isSignedIn = isSignedIn,
                isSaved = reel.propertyId in savedIds,
                onLikeClick = { onLikeClick(reel.propertyId) },
                onSaveClick = { onSaveClick(reel) },
                onCommentsClick = { onViewPropertyClick(reel.propertyId) },
                onShareClick = { onShareClick(reel.propertyId) },
                onDetailsClick = { onViewPropertyClick(reel.propertyId) },
                onUnlockClick = { onUnlockClick(reel.propertyId) }
            )
        }
    }
}

@Composable
private fun TopBar(filter: FeedFilter, onFilterChange: (FeedFilter) -> Unit, onMapClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(44.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.linearGradient(listOf(KejaMintBright, KejaGreen))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.HomeWork, contentDescription = "KejaFy", tint = KejaForestNight, modifier = Modifier.size(20.dp))
        }

        // For you · Rent · Buy, with a sliding underline under the active tab.
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FeedFilter.entries.forEach { option ->
                val selected = option == filter
                val alpha by animateFloatAsState(if (selected) 1f else 0.62f, label = "tabAlpha")
                val lineWidth by animateDpAsState(if (selected) 20.dp else 0.dp, label = "tabLine")
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onFilterChange(option) }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Text(
                        option.label,
                        color = Color.White.copy(alpha = alpha),
                        fontSize = 16.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(lineWidth, 3.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.3f))
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                .clickable(onClick = onMapClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Map, contentDescription = "Map", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

/** A pulsing skeleton of a reel while the first page loads. */
@Composable
private fun FeedLoading() {
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KejaForestNight, KejaForest, Color.Black)))
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 80.dp, bottom = 28.dp + LocalBottomBarInset.current)
                .alpha(pulse),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkeletonBar(width = 90, height = 22)
            SkeletonBar(width = 240, height = 26)
            SkeletonBar(width = 150, height = 16)
            SkeletonBar(width = 130, height = 28)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SkeletonBar(width = 110, height = 24)
                SkeletonBar(width = 90, height = 24)
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, bottom = 56.dp + LocalBottomBarInset.current)
                .alpha(pulse),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            repeat(3) {
                Box(
                    Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                )
            }
        }
    }
}

@Composable
private fun SkeletonBar(width: Int, height: Int) {
    Box(
        Modifier
            .size(width.dp, height.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.18f))
    )
}

@Composable
private fun FeedMessage(icon: ImageVector, title: String, body: String, action: String, onAction: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KejaForestNight, KejaForest, KejaForestNight))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = KejaMintBright, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(body, color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = KejaForestNight),
                modifier = Modifier.height(50.dp)
            ) {
                Text(action, fontWeight = FontWeight.Bold)
            }
        }
    }
}
