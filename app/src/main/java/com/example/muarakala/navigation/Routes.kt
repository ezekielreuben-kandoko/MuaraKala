package com.example.muarakala.navigation

import android.net.Uri

/**
 * Sealed class defining type-safe navigation routes & arguments for all 14 Guest & Admin screens.
 */
sealed class Routes(val route: String) {
    // ========================================================================
    // A. GUEST FLOW ROUTES
    // ========================================================================
    /** Screen 1: Homepage / QR Scanner (Root entry screen) */
    data object ScanQr : Routes("scan_qr")

    /** Screen 2: Invitation Guest Name Verification */
    data object GuestVerification : Routes("guest_verification")

    /** Screen 3: Guest Event Hub (Take Photo / View Gallery) */
    data object EventHub : Routes("event_hub")

    /** Screen 4: CameraX Viewfinder + Upload Confirmation Modal */
    data object TakePhoto : Routes("take_photo")

    /** Screen 5: Lazy Staggered Gallery + Search + Time Session Filters */
    data object EventGallery : Routes("event_gallery")

    /** Screen 6: Full-Res Lightbox + Download & Device Upload */
    data object FullScreenPhoto : Routes("full_screen_photo/{photoId}") {
        const val ARG_PHOTO_ID = "photoId"
        fun createRoute(photoId: String): String = "full_screen_photo/${Uri.encode(photoId)}"
    }

    // ========================================================================
    // B. ADMIN FLOW ROUTES
    // ========================================================================
    /** Screen 7: Admin Portal Login */
    data object AdminLogin : Routes("admin_login")

    /** Screen 8: Post-Login Admin Hub (Create vs Manage Event) */
    data object AdminDashboard : Routes("admin_dashboard")

    /** Screen 9A: Create New Event Database Form */
    data object CreateEvent : Routes("create_event")

    /** Screen 9B: Generated Event QR Code & Download */
    data object QrGenerated : Routes("qr_generated")

    /** Screen 10: List of All Created Events */
    data object ManageEvents : Routes("manage_events")

    /** Screen 11: Selected Event Hub (Settings vs Gallery) */
    data object SelectedEventHub : Routes("selected_event_hub")

    /** Screen 12: Update Existing Event Config & Guests */
    data object AdminEventSettings : Routes("admin_event_settings")

    /** Screen 13: Admin Moderation Gallery (Delete Photo Only) */
    data object AdminGallery : Routes("admin_gallery")
}
