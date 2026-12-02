package com.example.muarakala.navigation

import android.net.Uri

sealed class Routes(val route: String) {
    data object ScanQr : Routes("scan_qr")

    data object GuestVerification : Routes("guest_verification")

    data object EventHub : Routes("event_hub")

    data object TakePhoto : Routes("take_photo")

    data object EventGallery : Routes("event_gallery")

    data object FullScreenPhoto : Routes("full_screen_photo/{photoId}") {
        const val ARG_PHOTO_ID = "photoId"
        fun createRoute(photoId: String): String = "full_screen_photo/${Uri.encode(photoId)}"
    }

    data object AdminLogin : Routes("admin_login")
}
