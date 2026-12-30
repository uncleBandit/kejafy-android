package com.pitahmzalendo.kejafy.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object ReelFeed : Screen("reel_feed")
    object Map : Screen("map")
    object Search : Screen("search")
    object Favorites : Screen("favorites")
    object Conversations : Screen("conversations")
    object Profile : Screen("profile")
    object Membership : Screen("membership")
    object EditProfile : Screen("profile/edit")
    object AgentHub : Screen("agent")
    object Admin : Screen("admin")
    object AdminBilling : Screen("admin/billing")
    object MyReports : Screen("profile/reports")
    object HomePreferences : Screen("profile/preferences")
    object AdminListingTools : Screen("admin/listing-tools/{listingId}") {
        fun createRoute(listingId: Long) = "admin/listing-tools/$listingId"
    }
    object AdminSellerStanding : Screen("admin/seller/{sellerId}?name={name}") {
        fun createRoute(sellerId: Long, name: String?) =
            "admin/seller/$sellerId" + (name?.let { "?name=${android.net.Uri.encode(it)}" } ?: "")
    }
    object AdminApplication : Screen("admin/application/{applicationId}") {
        fun createRoute(applicationId: Long) = "admin/application/$applicationId"
    }
    object AdminListing : Screen("admin/listing/{listingId}") {
        fun createRoute(listingId: Long) = "admin/listing/$listingId"
    }
    object FeatureListing : Screen("agent/feature/{listingId}") {
        fun createRoute(listingId: Long) = "agent/feature/$listingId"
    }
    object ListingEditor : Screen("agent/listing/{listingId}") {
        /** 0 starts a new listing. */
        fun createRoute(listingId: Long = 0) = "agent/listing/$listingId"
    }
    object Chat : Screen("chat/{conversationId}") {
        fun createRoute(conversationId: Long) = "chat/$conversationId"
    }
    object SellerProfile : Screen("seller/{sellerId}") {
        fun createRoute(sellerId: Long) = "seller/$sellerId"
    }
    object PropertyDetails : Screen("property_details/{propertyId}") {
        fun createRoute(propertyId: Long) = "property_details/$propertyId"
    }
}
