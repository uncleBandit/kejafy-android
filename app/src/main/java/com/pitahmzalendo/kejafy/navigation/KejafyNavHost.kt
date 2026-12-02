package com.pitahmzalendo.kejafy.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pitahmzalendo.kejafy.feature.auth.presentation.OnboardingScreen
import com.pitahmzalendo.kejafy.feature.auth.presentation.OnboardingViewModel
import com.pitahmzalendo.kejafy.feature.auth.presentation.SignInScreen
import com.pitahmzalendo.kejafy.feature.auth.presentation.SignInViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.ProfileScreen
import com.pitahmzalendo.kejafy.feature.agent.presentation.AgentHubScreen
import com.pitahmzalendo.kejafy.feature.agent.presentation.AgentHubViewModel
import com.pitahmzalendo.kejafy.feature.agent.presentation.ListingEditorScreen
import com.pitahmzalendo.kejafy.feature.agent.presentation.ListingEditorViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.ProfileViewModel
import com.pitahmzalendo.kejafy.ui.components.SignInRequired
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import com.pitahmzalendo.kejafy.feature.reels.presentation.ReelFeedScreen
import com.pitahmzalendo.kejafy.feature.reels.presentation.ReelFeedViewModel
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.PropertyDetailsScreen
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.PropertyDetailsViewModel
import com.pitahmzalendo.kejafy.feature.map.presentation.MapScreen
import com.pitahmzalendo.kejafy.feature.map.presentation.MapViewModel
import com.pitahmzalendo.kejafy.feature.listings.presentation.search.SearchScreen
import com.pitahmzalendo.kejafy.feature.listings.presentation.search.SearchViewModel
import com.pitahmzalendo.kejafy.feature.favorites.presentation.FavoritesScreen
import com.pitahmzalendo.kejafy.feature.favorites.presentation.FavoritesViewModel
import com.pitahmzalendo.kejafy.feature.messaging.presentation.ConversationListScreen
import com.pitahmzalendo.kejafy.feature.messaging.presentation.ChatScreen
import com.pitahmzalendo.kejafy.feature.messaging.presentation.ChatViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.Text

@Composable
fun KejafyNavHost(
    navController: NavHostController,
    onboardingViewModel: OnboardingViewModel,
    signInViewModel: SignInViewModel,
    reelFeedViewModel: ReelFeedViewModel,
    propertyDetailsViewModel: PropertyDetailsViewModel,
    mapViewModel: MapViewModel,
    searchViewModel: SearchViewModel,
    favoritesViewModel: FavoritesViewModel,
    chatViewModel: ChatViewModel,
    profileViewModel: ProfileViewModel,
    agentHubViewModel: AgentHubViewModel,
    listingEditorViewModel: ListingEditorViewModel,
    signOut: () -> Unit,
    startDestination: String,
    isOnboardingCompleted: Boolean,
    isSignedIn: () -> Boolean,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Auth.route) {
            val state by signInViewModel.uiState.collectAsState()
            val activity = LocalActivity.current
            // Signed in or guest, new users pick their preferences next.
            val continueToApp: () -> Unit = {
                if (navController.previousBackStackEntry != null) {
                    // Opened from inside the app (e.g. "Sign in" on a locked card): go back there.
                    navController.popBackStack()
                } else {
                    val next = if (isOnboardingCompleted) Screen.ReelFeed.route else Screen.Onboarding.route
                    navController.navigate(next) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            }

            LaunchedEffect(state.isSignedIn) {
                if (state.isSignedIn) continueToApp()
            }

            SignInScreen(
                state = state,
                onGoogleSignInClick = { activity?.let(signInViewModel::signInWithGoogle) },
                onGuestContinueClick = continueToApp
            )
        }

        composable(Screen.Onboarding.route) {
            val state by onboardingViewModel.uiState.collectAsState()

            LaunchedEffect(state.isCompleted) {
                if (state.isCompleted) {
                    navController.navigate(Screen.ReelFeed.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            }

            OnboardingScreen(
                state = state,
                onNextClick = onboardingViewModel::onNextClick,
                onBackClick = onboardingViewModel::onBackClick,
                onSkipClick = onboardingViewModel::completeOnboarding,
                onIntentSelect = onboardingViewModel::selectIntent,
                onAreaChange = onboardingViewModel::updatePreferredArea,
                onTypeChange = onboardingViewModel::updatePropertyType,
                onPriceRangeChange = onboardingViewModel::updatePriceRange,
                onNotificationsToggle = onboardingViewModel::setNotificationsEnabled
            )
        }

        composable(Screen.ReelFeed.route) {
            val state by reelFeedViewModel.uiState.collectAsState()
            val signInState by signInViewModel.uiState.collectAsState()

            // Back from signing in: reload so the cards reflect the new account.
            LaunchedEffect(signInState.isSignedIn) {
                if (signInState.isSignedIn) reelFeedViewModel.loadFeed()
            }

            ReelFeedScreen(
                state = state,
                isSignedIn = isSignedIn(),
                onRetry = reelFeedViewModel::loadFeed,
                onLoadMore = reelFeedViewModel::loadMore,
                onLikeClick = { /* TODO */ },
                onShareClick = { /* TODO */ },
                onViewPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                },
                onUnlockClick = { propertyId ->
                    // Subscriptions aren't in the app yet, so signed-in users go to the details.
                    if (isSignedIn()) navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                    else navController.navigate(Screen.Auth.route)
                },
                onFilterChange = reelFeedViewModel::setFilter,
                onMapClick = { navController.navigate(Screen.Map.route) }
            )
        }

        composable(Screen.Map.route) {
            val state by mapViewModel.uiState.collectAsState()
            MapScreen(
                state = state,
                onMarkerClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                }
            )
        }

        composable(Screen.Search.route) {
            val state by searchViewModel.uiState.collectAsState()
            SearchScreen(
                state = state,
                onQueryChange = searchViewModel::onQueryChange,
                onFilterClick = { /* TODO: Open Filter Dialog */ },
                onListingClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                }
            )
        }

        composable(Screen.Favorites.route) {
            val state by favoritesViewModel.uiState.collectAsState()
            FavoritesScreen(
                state = state,
                onListingClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                }
            )
        }

        composable(Screen.Conversations.route) {
            if (!isSignedIn()) {
                SignInRequired(
                    icon = Icons.Rounded.ChatBubble,
                    title = "Your chats live here",
                    body = "Sign in to message agents about homes you like.",
                    onSignInClick = { navController.navigate(Screen.Auth.route) }
                )
                return@composable
            }
            val state by chatViewModel.listState.collectAsState()
            ConversationListScreen(
                state = state,
                onConversationClick = { conversationId ->
                    navController.navigate(Screen.Chat.createRoute(conversationId))
                }
            )
            DisposableEffect(Unit) {
                chatViewModel.loadConversations()
                onDispose {}
            }
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("conversationId") { type = NavType.LongType })
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getLong("conversationId") ?: 0L
            val state by chatViewModel.chatState.collectAsState()
            
            ChatScreen(
                state = state,
                onSendMessage = { body -> chatViewModel.sendMessage(conversationId, body) },
                onBackClick = { navController.popBackStack() }
            )
            
            DisposableEffect(conversationId) {
                chatViewModel.loadMessages(conversationId)
                onDispose {}
            }
        }

        composable(
            route = Screen.PropertyDetails.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.LongType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getLong("propertyId") ?: 0L
            val state by propertyDetailsViewModel.uiState.collectAsState()
            val signInState by signInViewModel.uiState.collectAsState()

            LaunchedEffect(propertyId) { propertyDetailsViewModel.loadListing(propertyId) }
            // Back from signing in: reload, since comments (and maybe more) are now visible.
            LaunchedEffect(signInState.isSignedIn) {
                if (signInState.isSignedIn) propertyDetailsViewModel.loadListing(propertyId, force = true)
            }
            LaunchedEffect(Unit) {
                propertyDetailsViewModel.openConversation.collect { conversationId ->
                    navController.navigate(Screen.Chat.createRoute(conversationId))
                }
            }

            PropertyDetailsScreen(
                state = state,
                isSignedIn = isSignedIn(),
                onBackClick = { navController.popBackStack() },
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onUnlockClick = { propertyDetailsViewModel.showMessage("Memberships are coming soon.") },
                onChatClick = propertyDetailsViewModel::startChat,
                onRetry = { propertyDetailsViewModel.loadListing(propertyId, force = true) },
                onMessageShown = propertyDetailsViewModel::messageShown
            )
        }

        composable(Screen.Profile.route) {
            val state by profileViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { profileViewModel.refresh() }
            ProfileScreen(
                state = state,
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onSignOutClick = {
                    profileViewModel.signOut {
                        signInViewModel.signedOut()
                        reelFeedViewModel.loadFeed()
                    }
                },
                onAgentClick = { navController.navigate(Screen.AgentHub.route) },
                onComingSoon = profileViewModel::showMessage,
                onMessageShown = profileViewModel::messageShown
            )
        }

        composable(Screen.AgentHub.route) {
            val state by agentHubViewModel.uiState.collectAsState()
            // Also refreshes after returning from the editor or from signing in.
            LaunchedEffect(Unit) { agentHubViewModel.load() }
            AgentHubScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onRetry = agentHubViewModel::load,
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onSignInAgainClick = {
                    // The approval only shows up in a fresh session.
                    signOut()
                    navController.navigate(Screen.Auth.route)
                },
                onFormChange = agentHubViewModel::updateForm,
                newCaptureUri = agentHubViewModel::newSelfieUri,
                onSubmitApplication = agentHubViewModel::submitApplication,
                onFilterChange = agentHubViewModel::setFilter,
                onNewListingClick = { navController.navigate(Screen.ListingEditor.createRoute()) },
                onListingClick = { id -> navController.navigate(Screen.ListingEditor.createRoute(id)) },
                onMessageShown = agentHubViewModel::messageShown
            )
        }

        composable(
            route = Screen.ListingEditor.route,
            arguments = listOf(navArgument("listingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val listingId = backStackEntry.arguments?.getLong("listingId") ?: 0L
            val state by listingEditorViewModel.uiState.collectAsState()
            LaunchedEffect(listingId) { listingEditorViewModel.start(listingId) }
            ListingEditorScreen(
                state = state,
                onEdit = listingEditorViewModel::edit,
                onBack = listingEditorViewModel::back,
                onClose = {
                    listingEditorViewModel.reset()
                    navController.popBackStack()
                },
                onGoTo = listingEditorViewModel::goTo,
                onNext = listingEditorViewModel::next,
                onUseLocation = listingEditorViewModel::useCurrentLocation,
                newCaptureUri = listingEditorViewModel::newCaptureUri,
                onAddVideo = listingEditorViewModel::addVideo,
                onAddPlace = listingEditorViewModel::addNearbyPlace,
                onRemovePlace = listingEditorViewModel::removeNearbyPlace,
                onArchive = listingEditorViewModel::archive,
                onMessageShown = listingEditorViewModel::messageShown
            )
        }

        composable(Screen.Home.route) {
            Text("Home Screen Placeholder")
        }
    }
}
