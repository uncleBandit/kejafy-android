package com.pitahmzalendo.kejafy.navigation

import com.pitahmzalendo.kejafy.feature.profile.presentation.HomePreferencesViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.HomePreferencesScreen
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminSellerStandingViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminSellerStandingScreen
import com.pitahmzalendo.kejafy.feature.profile.presentation.MyReportsViewModel
import com.pitahmzalendo.kejafy.feature.listings.presentation.seller.SellerProfileScreen
import com.pitahmzalendo.kejafy.feature.listings.presentation.seller.SellerProfileViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.MyReportsScreen
import androidx.compose.ui.platform.LocalUriHandler
import com.pitahmzalendo.kejafy.core.auth.UserRole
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
import com.pitahmzalendo.kejafy.feature.agent.presentation.FeatureListingScreen
import com.pitahmzalendo.kejafy.feature.agent.presentation.FeatureListingViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminBillingScreen
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminListingToolsScreen
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminListingToolsViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminBillingViewModel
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
    adminBillingViewModel: AdminBillingViewModel,
    featureListingViewModel: FeatureListingViewModel,
    adminListingToolsViewModel: AdminListingToolsViewModel,
    myReportsViewModel: MyReportsViewModel,
    sellerProfileViewModel: SellerProfileViewModel,
    homePreferencesViewModel: HomePreferencesViewModel,
    adminSellerStandingViewModel: AdminSellerStandingViewModel,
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
                // Locked cards only reach guests now; a signed-in user seeing one has a stale feed.
                onUnlockClick = {
                    if (isSignedIn()) reelFeedViewModel.loadFeed() else navController.navigate(Screen.Auth.route)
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
                onUnlockClick = { if (isSignedIn()) mapViewModel.refresh() else navController.navigate(Screen.Auth.route) },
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
                onMessageShown = chatViewModel::messageShown,
                onReport = chatViewModel::reportOtherParticipant,
                onSellerClick = { navController.navigate(Screen.SellerProfile.createRoute(it)) }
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
            val profileState by profileViewModel.uiState.collectAsState()
            // The admin tools need the role, which the profile holds.
            LaunchedEffect(Unit) { if (isSignedIn() && profileState.user == null) profileViewModel.refresh() }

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
                // Locked copies only reach guests now; signed in, just load the full listing.
                onUnlockClick = { propertyDetailsViewModel.loadListing(propertyId, force = true) },
                onChatClick = propertyDetailsViewModel::startChat,
                onRetry = { propertyDetailsViewModel.loadListing(propertyId, force = true) },
                onMessageShown = propertyDetailsViewModel::messageShown,
                isSaved = propertyId in detailsSavedIds,
                onSaveClick = { state.listing?.let { favoritesViewModel.toggle(it.toSaved()) } },
                onLikeClick = { if (isSignedIn()) propertyDetailsViewModel.toggleLike() else navController.navigate(Screen.Auth.route) },
                onReport = propertyDetailsViewModel::report,
                onPostComment = propertyDetailsViewModel::postComment,
                onReplyTo = propertyDetailsViewModel::replyTo,
                isAdmin = isSignedIn() && profileState.user?.role == UserRole.ADMIN,
                onSetFeatured = propertyDetailsViewModel::setFeatured,
                onAdminToolsClick = { navController.navigate(Screen.AdminListingTools.createRoute(propertyId)) },
                currentUserId = if (isSignedIn()) profileState.user?.id else null,
                onDeleteComment = propertyDetailsViewModel::deleteComment,
                onSellerClick = { navController.navigate(Screen.SellerProfile.createRoute(it)) }
            )
        }

        composable(
            route = Screen.SellerProfile.route,
            arguments = listOf(navArgument("sellerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sellerId = backStackEntry.arguments?.getLong("sellerId") ?: 0L
            val state by sellerProfileViewModel.uiState.collectAsState()
            val sellerSavedIds by favoritesViewModel.savedIds.collectAsState()
            val signInState by signInViewModel.uiState.collectAsState()
            LaunchedEffect(sellerId) { sellerProfileViewModel.start(sellerId) }
            // Back from signing in: the full name, photo and prices are now visible.
            LaunchedEffect(signInState.isSignedIn) {
                if (signInState.isSignedIn && state.profile?.isLocked == true) sellerProfileViewModel.start(sellerId, force = true)
            }
            SellerProfileScreen(
                state = state,
                isSignedIn = isSignedIn(),
                savedIds = sellerSavedIds,
                onBackClick = { navController.popBackStack() },
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onRetry = sellerProfileViewModel::load,
                onListingClick = { navController.navigate(Screen.PropertyDetails.createRoute(it.id)) },
                onSaveClick = { listing -> favoritesViewModel.toggle(listing.toSaved()) },
                onLoadMore = sellerProfileViewModel::loadMore,
                onReport = sellerProfileViewModel::report,
                onMessageShown = sellerProfileViewModel::messageShown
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
                onAdminBillingClick = { navController.navigate(Screen.AdminBilling.route) },
                onMembershipClick = { navController.navigate(Screen.Membership.route) },
                onMyReportsClick = { navController.navigate(Screen.MyReports.route) },
                onHomePreferencesClick = { navController.navigate(Screen.HomePreferences.route) },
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
                onPlansClick = { navController.navigate(Screen.Membership.route) },
                onFeatureClick = { id -> navController.navigate(Screen.FeatureListing.createRoute(id)) },
                onMessageShown = agentHubViewModel::messageShown
            )
        }

        composable(Screen.HomePreferences.route) {
            val state by homePreferencesViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { homePreferencesViewModel.load() }
            // Explore picks up the new preferences straight away.
            LaunchedEffect(Unit) { homePreferencesViewModel.saved.collect(searchViewModel::applyPreferences) }
            HomePreferencesScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onRetry = homePreferencesViewModel::load,
                onEdit = homePreferencesViewModel::edit,
                onIntentChange = homePreferencesViewModel::setIntent,
                onBudgetChange = homePreferencesViewModel::setBudget,
                onSave = homePreferencesViewModel::save,
                onMessageShown = homePreferencesViewModel::messageShown
            )
        }

        composable(Screen.MyReports.route) {
            val state by myReportsViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { myReportsViewModel.load() }
            MyReportsScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onRetry = myReportsViewModel::load,
                onListingClick = { id -> navController.navigate(Screen.PropertyDetails.createRoute(id)) }
            )
        }

        composable(
            route = Screen.AdminSellerStanding.route,
            arguments = listOf(
                navArgument("sellerId") { type = NavType.LongType },
                navArgument("name") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val sellerId = backStackEntry.arguments?.getLong("sellerId") ?: 0L
            val name = backStackEntry.arguments?.getString("name")
            val state by adminSellerStandingViewModel.uiState.collectAsState()
            LaunchedEffect(sellerId) { adminSellerStandingViewModel.start(sellerId) }
            AdminSellerStandingScreen(
                state = state,
                sellerName = name,
                onBackClick = { navController.popBackStack() },
                onRetry = adminSellerStandingViewModel::load,
                onOpen = adminSellerStandingViewModel::open,
                onClose = adminSellerStandingViewModel::close,
                onIssue = adminSellerStandingViewModel::issue,
                onLift = adminSellerStandingViewModel::lift,
                onMessageShown = adminSellerStandingViewModel::messageShown
            )
        }

        composable(
            route = Screen.AdminListingTools.route,
            arguments = listOf(navArgument("listingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val listingId = backStackEntry.arguments?.getLong("listingId") ?: 0L
            val state by adminListingToolsViewModel.uiState.collectAsState()
            val uriHandler = LocalUriHandler.current
            LaunchedEffect(listingId) { adminListingToolsViewModel.start(listingId) }
            LaunchedEffect(Unit) { adminListingToolsViewModel.openUrl.collect { runCatching { uriHandler.openUri(it) } } }
            AdminListingToolsScreen(
                state = state,
                onBackClick = {
                    if (state.isArchived) {
                        // No longer public, so its details page would only show an error.
                        navController.popBackStack(Screen.PropertyDetails.route, inclusive = true)
                    } else {
                        // The details screen shows the badge; refresh it on the way back.
                        propertyDetailsViewModel.loadListing(listingId, force = true)
                        navController.popBackStack()
                    }
                },
                onRetry = adminListingToolsViewModel::load,
                onOpen = adminListingToolsViewModel::open,
                onClose = adminListingToolsViewModel::close,
                onEditForm = adminListingToolsViewModel::editForm,
                onAddDocument = adminListingToolsViewModel::addDocument,
                onRemoveDocument = adminListingToolsViewModel::removeDocument,
                onVerify = adminListingToolsViewModel::verify,
                onRevoke = adminListingToolsViewModel::revoke,
                onArchive = adminListingToolsViewModel::archive,
                onEditRatings = adminListingToolsViewModel::editRatings,
                onResetRatings = adminListingToolsViewModel::resetRatings,
                onSaveRatings = adminListingToolsViewModel::saveRatings,
                onOpenDocument = adminListingToolsViewModel::openDocument,
                onMessageShown = adminListingToolsViewModel::messageShown,
                onSellerStandingClick = { sellerId -> navController.navigate(Screen.AdminSellerStanding.createRoute(sellerId, null)) }
            )
        }

        composable(
            route = Screen.FeatureListing.route,
            arguments = listOf(navArgument("listingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val listingId = backStackEntry.arguments?.getLong("listingId") ?: 0L
            val state by featureListingViewModel.uiState.collectAsState()
            LaunchedEffect(listingId) { featureListingViewModel.load(listingId) }
            FeatureListingScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onRetry = { featureListingViewModel.load(listingId) },
                onSelect = featureListingViewModel::select,
                onPhoneChange = featureListingViewModel::updatePhone,
                onPay = featureListingViewModel::pay,
                onCancelWaiting = featureListingViewModel::cancelWaiting,
                onTryAgain = featureListingViewModel::resetPayment,
                onPayByCard = featureListingViewModel::payByCard,
                onCardSheetPresented = featureListingViewModel::cardSheetPresented,
                onCardOutcome = featureListingViewModel::onCardOutcome,
                onDone = {
                    featureListingViewModel.resetPayment()
                    navController.popBackStack()
                }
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
                onSeePlans = { navController.navigate(Screen.Membership.route) },
                onDismissLimitReached = listingEditorViewModel::dismissLimitReached,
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
                onSellerStandingClick = { id, name -> navController.navigate(Screen.AdminSellerStanding.createRoute(id, name)) },
                onBillingClick = { navController.navigate(Screen.AdminBilling.route) },
                onMessageShown = adminViewModel::messageShown
            )
        }

        composable(Screen.AdminBilling.route) {
            val state by adminBillingViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { adminBillingViewModel.load() }
            AdminBillingScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onRetry = adminBillingViewModel::load,
                onOpen = adminBillingViewModel::open,
                onClose = adminBillingViewModel::close,
                onSaveSettings = adminBillingViewModel::saveSettings,
                onSavePlan = adminBillingViewModel::savePlan,
                onSavePackage = adminBillingViewModel::savePackage,
                onMessageShown = adminBillingViewModel::messageShown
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
                onReject = { reason -> adminViewModel.rejectListing(id, reason); navController.popBackStack() },
                onSellerStandingClick = { sellerId ->
                    val name = (pending ?: state.queues.flaggedListings.firstOrNull { it.id == id })?.agentName
                    navController.navigate(Screen.AdminSellerStanding.createRoute(sellerId, name))
                }
            )
        }

        composable(Screen.Membership.route) {
            val state by membershipViewModel.uiState.collectAsState()
            LaunchedEffect(Unit) { membershipViewModel.load() }
            MembershipScreen(
                state = state,
                onBackClick = { navController.popBackStack() },
                onSignInClick = { navController.navigate(Screen.Auth.route) },
                onBecomeSellerClick = {
                    navController.navigate(Screen.AgentHub.route) { popUpTo(Screen.Membership.route) { inclusive = true } }
                },
                onRetry = membershipViewModel::load,
                onSelectPlan = membershipViewModel::selectPlan,
                onPhoneChange = membershipViewModel::updatePhone,
                onPay = membershipViewModel::pay,
                onCancelWaiting = membershipViewModel::cancelWaiting,
                onTryAgain = membershipViewModel::resetPayment,
                onPayByCard = membershipViewModel::payByCard,
                onCardSheetPresented = membershipViewModel::cardSheetPresented,
                onCardOutcome = membershipViewModel::onCardOutcome,
                onDone = {
                    membershipViewModel.finish()
                    // The profile's plan row shows the new plan; the dashboard reloads when shown.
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
