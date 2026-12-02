package com.pitahmzalendo.kejafy.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.pitahmzalendo.kejafy.feature.favorites.domain.toSaved
import com.pitahmzalendo.kejafy.ui.components.shareListing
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
import com.pitahmzalendo.kejafy.feature.profile.presentation.MembershipScreen
import com.pitahmzalendo.kejafy.feature.profile.presentation.MembershipViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.EditProfileScreen
import com.pitahmzalendo.kejafy.feature.profile.presentation.EditProfileViewModel
import com.pitahmzalendo.kejafy.feature.agent.presentation.AgentHubScreen
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminScreen
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.ApplicationReviewScreen
import com.pitahmzalendo.kejafy.feature.admin.presentation.ListingReviewScreen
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
    adminViewModel: AdminViewModel,
    membershipViewModel: MembershipViewModel,
    editProfileViewModel: EditProfileViewModel,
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

            val savedIds by favoritesViewModel.savedIds.collectAsState()
            val context = LocalContext.current
            ReelFeedScreen(
                state = state,
                isSignedIn = isSignedIn(),
                savedIds = savedIds,
                onSaveClick = { reel -> favoritesViewModel.toggle(reel.toSaved()) },
                onMessageShown = reelFeedViewModel::messageShown,
                onRetry = reelFeedViewModel::loadFeed,
                onLoadMore = reelFeedViewModel::loadMore,
                onLikeClick = { propertyId ->
                    if (isSignedIn()) reelFeedViewModel.toggleLike(propertyId) else navController.navigate(Screen.Auth.route)
                },
                onShareClick = { propertyId ->
                    val reel = state.reels.firstOrNull { it.propertyId == propertyId }
                    shareListing(context, reel?.title, reel?.neighbourhood)
                },
                onViewPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                },
                onUnlockClick = {
                    navController.navigate(if (isSignedIn()) Screen.Membership.route else Screen.Auth.route)
                },
                onFilterChange = reelFeedViewModel::setFilter,
                onMapClick = { navController.navigate(Screen.Map.route) }
            )
        }

        composable(Screen.Map.route) {
            val state by mapViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { mapViewModel.start() }
            MapScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onSearchArea = mapViewModel::searchArea,
                onLocateMe = mapViewModel::locateMe,
                onListingClick = { propertyId -> navController.navigate(Screen.PropertyDetails.createRoute(propertyId)) },
                onUnlockClick = { navController.navigate(if (isSignedIn()) Screen.Membership.route else Screen.Auth.route) },
                onMessageShown = mapViewModel::messageShown
            )
        }

        composable(Screen.Search.route) {
            val state by searchViewModel.uiState.collectAsState()
            val savedIds by favoritesViewModel.savedIds.collectAsState()
            LaunchedEffect(Unit) { searchViewModel.start() }
            SearchScreen(
                state = state,
                savedIds = savedIds,
                onQueryChange = searchViewModel::onQueryChange,
                onFiltersChange = searchViewModel::onFiltersChange,
                onRetry = searchViewModel::retry,
                onLoadMore = searchViewModel::loadMore,
                onSaveClick = { listing -> favoritesViewModel.toggle(listing.toSaved()) },
                onListingClick = { propertyId -> navController.navigate(Screen.PropertyDetails.createRoute(propertyId)) }
            )
        }

        composable(Screen.Favorites.route) {
            val state by favoritesViewModel.uiState.collectAsState()
            FavoritesScreen(
                state = state,
                onListingClick = { propertyId -> navController.navigate(Screen.PropertyDetails.createRoute(propertyId)) },
                onRemove = favoritesViewModel::remove,
                onBrowseClick = { navController.navigate(Screen.ReelFeed.route) { popUpTo(Screen.ReelFeed.route) { inclusive = false }; launchSingleTop = true } }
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
            LaunchedEffect(Unit) { chatViewModel.loadConversations() }
            ConversationListScreen(
                state = state,
                onConversationClick = { conversationId -> navController.navigate(Screen.Chat.createRoute(conversationId)) },
                onRefresh = { chatViewModel.loadConversations(refresh = true) },
                onBrowseClick = { navController.navigate(Screen.ReelFeed.route) { launchSingleTop = true } }
            )
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("conversationId") { type = NavType.LongType })
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getLong("conversationId") ?: 0L
            val state by chatViewModel.chatState.collectAsState()
            DisposableEffect(conversationId) {
                chatViewModel.openChat(conversationId)
                onDispose { chatViewModel.closeChat() }
            }
            ChatScreen(
                conversationId = conversationId,
                state = state,
                onSendMessage = chatViewModel::sendMessage,
                onBackClick = { navController.popBackStack() },
                onListingClick = { id -> navController.navigate(Screen.PropertyDetails.createRoute(id)) },
                onMembershipClick = { navController.navigate(Screen.Membership.route) },
                onMessageShown = chatViewModel::messageShown
            )
        }

        composable(
            route = Screen.PropertyDetails.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.LongType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getLong("propertyId") ?: 0L
            val state by propertyDetailsViewModel.uiState.collectAsState()
            val detailsSavedIds by favoritesViewModel.savedIds.collectAsState()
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
                onUnlockClick = { navController.navigate(Screen.Membership.route) },
                onChatClick = propertyDetailsViewModel::startChat,
                onRetry = { propertyDetailsViewModel.loadListing(propertyId, force = true) },
                onMessageShown = propertyDetailsViewModel::messageShown,
                isSaved = propertyId in detailsSavedIds,
                onSaveClick = { state.listing?.let { favoritesViewModel.toggle(it.toSaved()) } },
                onLikeClick = { if (isSignedIn()) propertyDetailsViewModel.toggleLike() else navController.navigate(Screen.Auth.route) },
                onReport = propertyDetailsViewModel::report,
                onPostComment = propertyDetailsViewModel::postComment,
                onReplyTo = propertyDetailsViewModel::replyTo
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
                onAdminClick = { navController.navigate(Screen.Admin.route) },
                onMembershipClick = { navController.navigate(Screen.Membership.route) },
                onEditProfileClick = { navController.navigate(Screen.EditProfile.route) },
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

        composable(Screen.Admin.route) {
            val state by adminViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { adminViewModel.load() }
            AdminScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onRefresh = adminViewModel::load,
                onTabSelect = adminViewModel::selectTab,
                onApplicationClick = { id -> navController.navigate(Screen.AdminApplication.createRoute(id)) },
                onListingClick = { id -> navController.navigate(Screen.AdminListing.createRoute(id)) },
                onResolveReport = adminViewModel::resolveReport,
                onMessageShown = adminViewModel::messageShown
            )
        }

        composable(
            route = Screen.AdminApplication.route,
            arguments = listOf(navArgument("applicationId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("applicationId") ?: 0L
            val state by adminViewModel.uiState.collectAsState()
            ApplicationReviewScreen(
                application = state.queues.applications.firstOrNull { it.id == id },
                busy = id in state.busy,
                onBackClick = { navController.popBackStack() },
                onApprove = { adminViewModel.approveApplication(id); navController.popBackStack() },
                onReject = { reason -> adminViewModel.rejectApplication(id, reason); navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AdminListing.route,
            arguments = listOf(navArgument("listingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("listingId") ?: 0L
            val state by adminViewModel.uiState.collectAsState()
            val pending = state.queues.listings.firstOrNull { it.id == id }
            ListingReviewScreen(
                listing = pending ?: state.queues.flaggedListings.firstOrNull { it.id == id },
                busy = id in state.busy,
                // Flagged listings are already live; reports decide their fate.
                canDecide = pending != null,
                onBackClick = { navController.popBackStack() },
                onApprove = { adminViewModel.approveListing(id); navController.popBackStack() },
                onReject = { reason -> adminViewModel.rejectListing(id, reason); navController.popBackStack() }
            )
        }

        composable(Screen.Membership.route) {
            val state by membershipViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { membershipViewModel.load() }
            MembershipScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onRetry = membershipViewModel::load,
                onSelectPlan = membershipViewModel::selectPlan,
                onPhoneChange = membershipViewModel::updatePhone,
                onPay = membershipViewModel::pay,
                onCancelWaiting = membershipViewModel::cancelWaiting,
                onTryAgain = membershipViewModel::resetPayment,
                onDone = {
                    membershipViewModel.resetPayment()
                    // Members see unlocked cards now.
                    reelFeedViewModel.loadFeed()
                    profileViewModel.refresh()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.EditProfile.route) {
            val state by editProfileViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { editProfileViewModel.load() }
            EditProfileScreen(
                state = state,
                onEdit = editProfileViewModel::edit,
                onPhotoPicked = editProfileViewModel::changePhoto,
                onSave = editProfileViewModel::save,
                onBackClick = {
                    profileViewModel.refresh()
                    navController.popBackStack()
                },
                onMessageShown = editProfileViewModel::messageShown
            )
        }

        composable(Screen.Home.route) {
            Text("Home Screen Placeholder")
        }
    }
}
