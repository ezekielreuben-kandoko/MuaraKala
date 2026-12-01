package com.example.muarakala.navigation

import android.net.Uri

/**
 * Sealed class defining type-safe navigation routes & arguments for the 25% milestone screens.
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

    /** Screen 4: CameraX Viewfinder + Watermark Preview Modal */
    data object TakePhoto : Routes("take_photo")

    /** Screen 5: Lazy Staggered Gallery + Search + Time Session Filters */
    data object EventGallery : Routes("event_gallery")

    /** Screen 6: Full-Res Lightbox */
    data object FullScreenPhoto : Routes("full_screen_photo/{photoId}") {
        const val ARG_PHOTO_ID = "photoId"
        fun createRoute(photoId: String): String = "full_screen_photo/${Uri.encode(photoId)}"
    }

    // ========================================================================
    // B. ADMIN FLOW ROUTES
    // ========================================================================
    /** Screen 7: Admin Portal Login */
    data object AdminLogin : Routes("admin_login")
}
