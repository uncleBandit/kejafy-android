package com.pitahmzalendo.kejafy

import com.pitahmzalendo.kejafy.feature.profile.presentation.HomePreferencesViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminSellerStandingViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.MyReportsViewModel
import com.pitahmzalendo.kejafy.feature.listings.presentation.seller.SellerProfileViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.pitahmzalendo.kejafy.feature.profile.presentation.ProfileViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.MembershipViewModel
import com.pitahmzalendo.kejafy.feature.profile.presentation.EditProfileViewModel
import com.pitahmzalendo.kejafy.feature.profile.data.AccountApi
import com.pitahmzalendo.kejafy.feature.profile.data.AccountRepositoryImpl
import com.pitahmzalendo.kejafy.core.auth.SessionEvents
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.pitahmzalendo.kejafy.feature.admin.data.AdminRepositoryImpl
import com.pitahmzalendo.kejafy.feature.admin.data.remote.AdminApi
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminBillingViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminViewModel
import com.pitahmzalendo.kejafy.core.location.AndroidLocationTracker
import com.pitahmzalendo.kejafy.feature.agent.data.MediaTools
import com.pitahmzalendo.kejafy.feature.agent.data.MediaUploader
import com.pitahmzalendo.kejafy.feature.agent.data.remote.AgentApi
import com.pitahmzalendo.kejafy.feature.agent.data.repository.AgentRepositoryImpl
import com.pitahmzalendo.kejafy.feature.agent.presentation.AgentHubViewModel
import com.pitahmzalendo.kejafy.feature.agent.presentation.FeatureListingViewModel
import com.pitahmzalendo.kejafy.feature.admin.presentation.AdminListingToolsViewModel
import com.pitahmzalendo.kejafy.feature.agent.presentation.ListingEditorViewModel
import com.pitahmzalendo.kejafy.navigation.BottomBarSpace
import com.pitahmzalendo.kejafy.navigation.KejafyBottomBar
import com.pitahmzalendo.kejafy.navigation.LocalBottomBarInset
import com.pitahmzalendo.kejafy.navigation.TopLevelTab
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pitahmzalendo.kejafy.feature.auth.data.OnboardingPreferences
import com.pitahmzalendo.kejafy.feature.auth.data.OnboardingPreferencesRepositoryImpl
import com.pitahmzalendo.kejafy.feature.auth.domain.usecase.CompleteOnboardingUseCase
import com.pitahmzalendo.kejafy.feature.auth.domain.usecase.GetOnboardingStatusUseCase
import com.pitahmzalendo.kejafy.feature.auth.presentation.OnboardingViewModel
import com.pitahmzalendo.kejafy.feature.auth.presentation.SignInViewModel
import com.pitahmzalendo.kejafy.feature.auth.data.GoogleCredentialClient
import com.pitahmzalendo.kejafy.feature.auth.data.remote.AuthApi
import com.pitahmzalendo.kejafy.feature.auth.data.repository.AuthRepositoryImpl
import com.pitahmzalendo.kejafy.feature.auth.domain.usecase.SignInWithGoogleUseCase
import com.pitahmzalendo.kejafy.feature.reels.presentation.ReelFeedViewModel
import com.pitahmzalendo.kejafy.feature.listings.presentation.details.PropertyDetailsViewModel
import com.pitahmzalendo.kejafy.core.network.KejafyNetworkClient
import com.pitahmzalendo.kejafy.feature.listings.data.remote.ListingApi
import com.pitahmzalendo.kejafy.feature.listings.data.remote.ReelApi
import com.pitahmzalendo.kejafy.feature.listings.data.repository.ListingRepositoryImpl
import com.pitahmzalendo.kejafy.feature.listings.data.repository.ReelRepositoryImpl
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetListingUseCase
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetListingsUseCase
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetReelFeedUseCase
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.SearchListingsUseCase
import com.pitahmzalendo.kejafy.feature.map.presentation.MapViewModel
import com.pitahmzalendo.kejafy.feature.listings.presentation.search.SearchViewModel
import com.pitahmzalendo.kejafy.feature.favorites.data.repository.FavoriteRepositoryImpl
import com.pitahmzalendo.kejafy.feature.favorites.presentation.FavoritesViewModel
import com.pitahmzalendo.kejafy.feature.messaging.data.remote.ChatApi
import com.pitahmzalendo.kejafy.feature.messaging.data.repository.ChatRepositoryImpl
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.GetConversationsUseCase
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.GetMessagesUseCase
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.SendMessageUseCase
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.StartConversationUseCase
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetListingCommentsUseCase
import com.pitahmzalendo.kejafy.feature.messaging.presentation.ChatViewModel
import com.pitahmzalendo.kejafy.core.database.AppDatabase
import androidx.room.Room
import com.pitahmzalendo.kejafy.navigation.KejafyNavHost
import com.pitahmzalendo.kejafy.navigation.Screen
import com.pitahmzalendo.kejafy.ui.theme.KejafyTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI for now
        KejafyNetworkClient.init(applicationContext)

        val onboardingPrefs = OnboardingPreferences(applicationContext)
        val onboardingRepo = OnboardingPreferencesRepositoryImpl(onboardingPrefs)
        val getOnboardingStatusUseCase = GetOnboardingStatusUseCase(onboardingRepo)
        val completeOnboardingUseCase = CompleteOnboardingUseCase(onboardingRepo)

        val listingApi = KejafyNetworkClient.createService<ListingApi>()
        val reelApi = KejafyNetworkClient.createService<ReelApi>()
        
        val listingRepo = ListingRepositoryImpl(listingApi)
        val reelRepo = ReelRepositoryImpl(reelApi)
        
        val getListingUseCase = GetListingUseCase(listingRepo)
        val getListingsUseCase = GetListingsUseCase(listingRepo)
        val getReelFeedUseCase = GetReelFeedUseCase(reelRepo)
        val searchListingsUseCase = SearchListingsUseCase(listingRepo)

        val database: AppDatabase = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "kejafy_db")
            // Only saved homes live here; losing them on a schema change is acceptable.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
        val favoriteRepo = FavoriteRepositoryImpl(database.favoriteDao())

        val authRepo = AuthRepositoryImpl(
            KejafyNetworkClient.createService<AuthApi>(),
            KejafyNetworkClient.cookieJar,
            applicationContext.getSharedPreferences("kejafy_auth", MODE_PRIVATE)
        )
        KejafyNetworkClient.onUnauthorized = {
            if (authRepo.onSessionRejected()) SessionEvents.expired.tryEmit(Unit)
        }
        val googleCredentialClient = GoogleCredentialClient(BuildConfig.GOOGLE_SERVER_CLIENT_ID)
        val signInWithGoogleUseCase = SignInWithGoogleUseCase(authRepo)

        val accountRepo = AccountRepositoryImpl(KejafyNetworkClient.createService<AccountApi>())
        val adminRepo = AdminRepositoryImpl(KejafyNetworkClient.createService<AdminApi>())
        val mediaTools = MediaTools(applicationContext)
        val agentApi = KejafyNetworkClient.createService<AgentApi>()
        val mediaUploader = MediaUploader(agentApi, contentResolver)
        val agentRepo = AgentRepositoryImpl(agentApi, mediaUploader)

        val chatApi = KejafyNetworkClient.createService<ChatApi>()
        val chatRepo = ChatRepositoryImpl(chatApi)
        val getConversationsUseCase = GetConversationsUseCase(chatRepo)
        val getMessagesUseCase = GetMessagesUseCase(chatRepo)
        val sendMessageUseCase = SendMessageUseCase(chatRepo)
        val startConversationUseCase = StartConversationUseCase(chatRepo)
        val getListingCommentsUseCase = GetListingCommentsUseCase(listingRepo)

        enableEdgeToEdge()
        setContent {
            KejafyTheme {
                val navController = rememberNavController()
                val isOnboardingCompleted by getOnboardingStatusUseCase().collectAsState(initial = null)

                if (isOnboardingCompleted != null) {
                    val startDestination = remember {
                        // New users sign in (or pick guest) first, then set preferences.
                        // After that, guests and signed-in users both go to the feed.
                        when {
                            isOnboardingCompleted == true -> Screen.ReelFeed.route
                            authRepo.isSignedIn() -> Screen.Onboarding.route
                            else -> Screen.Auth.route
                        }
                    }
                    
                    val onboardingViewModel: OnboardingViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return OnboardingViewModel(completeOnboardingUseCase, accountRepo, authRepo::isSignedIn) as T
                            }
                        }
                    )
                    
                    val signInViewModel: SignInViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return SignInViewModel(googleCredentialClient, signInWithGoogleUseCase) as T
                            }
                        }
                    )

                    val reelFeedViewModel: ReelFeedViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ReelFeedViewModel(getReelFeedUseCase, listingRepo) as T
                            }
                        }
                    )
                    
                    val propertyDetailsViewModel: PropertyDetailsViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return PropertyDetailsViewModel(getListingUseCase, getListingCommentsUseCase, startConversationUseCase, listingRepo, adminRepo) as T
                            }
                        }
                    )

                    val mapViewModel: MapViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return MapViewModel(searchListingsUseCase, AndroidLocationTracker(applicationContext)) as T
                            }
                        }
                    )

                    val searchViewModel: SearchViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return SearchViewModel(searchListingsUseCase, listingRepo, accountRepo, authRepo::isSignedIn) as T
                            }
                        }
                    )

                    val favoritesViewModel: FavoritesViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return FavoritesViewModel(favoriteRepo) as T
                            }
                        }
                    )

                    val chatViewModel: ChatViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ChatViewModel(getConversationsUseCase, getMessagesUseCase, sendMessageUseCase, listingRepo) as T
                            }
                        }
                    )

                    val profileViewModel: ProfileViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ProfileViewModel(authRepo, accountRepo) as T
                            }
                        }
                    )

                    val agentHubViewModel: AgentHubViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AgentHubViewModel(authRepo, agentRepo, accountRepo, mediaTools) as T
                            }
                        }
                    )

                    val listingEditorViewModel: ListingEditorViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ListingEditorViewModel(agentRepo, mediaTools, AndroidLocationTracker(applicationContext)) as T
                            }
                        }
                    )

                    val adminViewModel: AdminViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AdminViewModel(adminRepo) as T
                            }
                        }
                    )

                    val featureListingViewModel: FeatureListingViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return FeatureListingViewModel(accountRepo, agentRepo) as T
                            }
                        }
                    )

                    val adminListingToolsViewModel: AdminListingToolsViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AdminListingToolsViewModel(adminRepo, listingRepo, mediaUploader) as T
                            }
                        }
                    )

                    val adminSellerStandingViewModel: AdminSellerStandingViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AdminSellerStandingViewModel(adminRepo) as T
                            }
                        }
                    )

                    val homePreferencesViewModel: HomePreferencesViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return HomePreferencesViewModel(accountRepo) as T
                            }
                        }
                    )

                    val sellerProfileViewModel: SellerProfileViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return SellerProfileViewModel(listingRepo) as T
                            }
                        }
                    )

                    val myReportsViewModel: MyReportsViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return MyReportsViewModel(listingRepo) as T
                            }
                        }
                    )

                    val adminBillingViewModel: AdminBillingViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AdminBillingViewModel(adminRepo) as T
                            }
                        }
                    )

                    val membershipViewModel: MembershipViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return MembershipViewModel(accountRepo) as T
                            }
                        }
                    )

                    val editProfileViewModel: EditProfileViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return EditProfileViewModel(accountRepo, agentRepo, mediaTools) as T
                            }
                        }
                    )

                    // A signed-in request came back 401: the server forgot our session
                    // (e.g. after a restart). Sign out locally and say so, once.
                    val context = LocalContext.current
                    LaunchedEffect(Unit) {
                        SessionEvents.expired.collect {
                            signInViewModel.signedOut()
                            reelFeedViewModel.loadFeed()
                            Toast.makeText(context, "Your session expired. Please sign in again.", Toast.LENGTH_LONG).show()
                        }
                    }

                    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                        ?: startDestination
                    // Sign-in, onboarding, the video feed and listing details draw edge to edge
                    // (behind the system bars) and handle insets themselves.
                    val edgeToEdge = currentRoute in setOf(Screen.Auth.route, Screen.Onboarding.route, Screen.ReelFeed.route, Screen.PropertyDetails.route)
                    val currentTab = TopLevelTab.fromRoute(currentRoute)

                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        CompositionLocalProvider(LocalBottomBarInset provides if (currentTab != null) BottomBarSpace else 0.dp) {
                            KejafyNavHost(
                                navController = navController,
                                onboardingViewModel = onboardingViewModel,
                                signInViewModel = signInViewModel,
                                reelFeedViewModel = reelFeedViewModel,
                                propertyDetailsViewModel = propertyDetailsViewModel,
                                mapViewModel = mapViewModel,
                                searchViewModel = searchViewModel,
                                favoritesViewModel = favoritesViewModel,
                                chatViewModel = chatViewModel,
                                profileViewModel = profileViewModel,
                                agentHubViewModel = agentHubViewModel,
                                listingEditorViewModel = listingEditorViewModel,
                                adminViewModel = adminViewModel,
                                adminBillingViewModel = adminBillingViewModel,
                                featureListingViewModel = featureListingViewModel,
                                adminListingToolsViewModel = adminListingToolsViewModel,
                                myReportsViewModel = myReportsViewModel,
                                sellerProfileViewModel = sellerProfileViewModel,
                                homePreferencesViewModel = homePreferencesViewModel,
                                adminSellerStandingViewModel = adminSellerStandingViewModel,
                                membershipViewModel = membershipViewModel,
                                editProfileViewModel = editProfileViewModel,
                                signOut = {
                                    profileViewModel.signOut {
                                        signInViewModel.signedOut()
                                        reelFeedViewModel.loadFeed()
                                    }
                                },
                                startDestination = startDestination,
                                isOnboardingCompleted = isOnboardingCompleted == true,
                                isSignedIn = authRepo::isSignedIn,
                                modifier = if (edgeToEdge) Modifier else Modifier
                                    .windowInsetsPadding(WindowInsets.systemBars)
                                    .padding(bottom = if (currentTab != null) BottomBarSpace else 0.dp)
                            )
                        }

                        if (currentTab != null) {
                            KejafyBottomBar(
                                selected = currentTab,
                                dark = currentTab == TopLevelTab.ForYou,
                                onSelect = { tab ->
                                    navController.navigate(tab.route) {
                                        // One copy of each tab, remembering where you were in it.
                                        popUpTo(Screen.ReelFeed.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}
