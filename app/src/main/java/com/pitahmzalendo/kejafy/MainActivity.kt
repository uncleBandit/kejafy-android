package com.pitahmzalendo.kejafy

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
import com.pitahmzalendo.kejafy.core.location.AndroidLocationTracker
import com.pitahmzalendo.kejafy.feature.agent.data.MediaTools
import com.pitahmzalendo.kejafy.feature.agent.data.MediaUploader
import com.pitahmzalendo.kejafy.feature.agent.data.remote.AgentApi
import com.pitahmzalendo.kejafy.feature.agent.data.repository.AgentRepositoryImpl
import com.pitahmzalendo.kejafy.feature.agent.presentation.AgentHubViewModel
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
import com.pitahmzalendo.kejafy.feature.favorites.domain.usecase.GetFavoritesUseCase
import com.pitahmzalendo.kejafy.feature.favorites.domain.usecase.ToggleFavoriteUseCase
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

        val database: AppDatabase = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "kejafy_db").build()
        val favoriteRepo = FavoriteRepositoryImpl(database.favoriteDao(), listingApi)
        val getFavoritesUseCase = GetFavoritesUseCase(favoriteRepo)
        val toggleFavoriteUseCase = ToggleFavoriteUseCase(favoriteRepo)

        val authRepo = AuthRepositoryImpl(
            KejafyNetworkClient.createService<AuthApi>(),
            KejafyNetworkClient.cookieJar,
            applicationContext.getSharedPreferences("kejafy_auth", MODE_PRIVATE)
        )
        val googleCredentialClient = GoogleCredentialClient(BuildConfig.GOOGLE_SERVER_CLIENT_ID)
        val signInWithGoogleUseCase = SignInWithGoogleUseCase(authRepo)

        val mediaTools = MediaTools(applicationContext)
        val agentApi = KejafyNetworkClient.createService<AgentApi>()
        val agentRepo = AgentRepositoryImpl(agentApi, MediaUploader(agentApi, contentResolver))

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
                                return OnboardingViewModel(completeOnboardingUseCase) as T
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
                                return ReelFeedViewModel(getReelFeedUseCase) as T
                            }
                        }
                    )
                    
                    val propertyDetailsViewModel: PropertyDetailsViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return PropertyDetailsViewModel(getListingUseCase, getListingCommentsUseCase, startConversationUseCase) as T
                            }
                        }
                    )

                    val mapViewModel: MapViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return MapViewModel(getListingsUseCase) as T
                            }
                        }
                    )

                    val searchViewModel: SearchViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return SearchViewModel(searchListingsUseCase) as T
                            }
                        }
                    )

                    val favoritesViewModel: FavoritesViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return FavoritesViewModel(getFavoritesUseCase, toggleFavoriteUseCase) as T
                            }
                        }
                    )

                    val chatViewModel: ChatViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ChatViewModel(getConversationsUseCase, getMessagesUseCase, sendMessageUseCase) as T
                            }
                        }
                    )

                    val profileViewModel: ProfileViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ProfileViewModel(authRepo) as T
                            }
                        }
                    )

                    val agentHubViewModel: AgentHubViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AgentHubViewModel(authRepo, agentRepo, mediaTools) as T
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
