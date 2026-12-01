package com.example.muarakala.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.muarakala.ui.screen.AdminLoginScreen
import com.example.muarakala.ui.screen.EventGalleryScreen
import com.example.muarakala.ui.screen.EventHubScreen
import com.example.muarakala.ui.screen.FullScreenPhotoScreen
import com.example.muarakala.ui.screen.GuestVerificationScreen
import com.example.muarakala.ui.screen.ScanQrScreen
import com.example.muarakala.ui.screen.TakePhotoScreen
import com.example.muarakala.viewmodel.AdminViewModel
import com.example.muarakala.viewmodel.GalleryViewModel
import com.example.muarakala.viewmodel.GuestViewModel

/**
 * Jetpack Compose Navigation Host for the 25% milestone screens,
 * with shared MVVM ViewModels (`GuestViewModel`, `GalleryViewModel`, `AdminViewModel`).
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    guestViewModel: GuestViewModel = viewModel(),
    galleryViewModel: GalleryViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val guestState by guestViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.ScanQr.route,
        modifier = modifier
    ) {
        // ====================================================================
        // A. GUEST FLOW (Screens 1 - 6)
        // ====================================================================

        // Screen 1: Homepage / QR Scanner (Root screen — zero back button)
        composable(route = Routes.ScanQr.route) {
            ScanQrScreen(
                guestViewModel = guestViewModel,
                onEventScannedNavigateToVerification = {
                    val scannedEvent = guestViewModel.uiState.value.activeEvent
                    if (scannedEvent != null) {
                        galleryViewModel.bindEvent(
                            eventId = scannedEvent.id,
                            sessions = scannedEvent.sessions
                        )
                    }
                    navController.navigate(Routes.GuestVerification.route)
                },
                onNavigateToAdminPortal = {
                    navController.navigate(Routes.AdminLogin.route)
                }
            )
        }

        // Screen 2: Guest Verification
        composable(route = Routes.GuestVerification.route) {
            GuestVerificationScreen(
                guestViewModel = guestViewModel,
                onBack = {
                    guestViewModel.resetQrScanState()
                    navController.popBackStack()
                },
                onVerifiedNavigateToEventHub = {
                    val activeEvent = guestViewModel.uiState.value.activeEvent
                    if (activeEvent != null) {
                        galleryViewModel.bindEvent(
                            eventId = activeEvent.id,
                            sessions = activeEvent.sessions
                        )
                    }
                    navController.navigate(Routes.EventHub.route)
                }
            )
        }

        // Screen 3: Event Hub (Take Photo / View Gallery)
        composable(route = Routes.EventHub.route) {
            EventHubScreen(
                guestViewModel = guestViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToTakePhoto = {
                    navController.navigate(Routes.TakePhoto.route)
                },
                onNavigateToEventGallery = {
                    navController.navigate(Routes.EventGallery.route)
                }
            )
        }

        // Screen 4: Take Photo & Watermark Preview Modal
        composable(route = Routes.TakePhoto.route) {
            TakePhotoScreen(
                guestName = guestState.lockedGuestName.ifBlank { "Guest" },
                galleryViewModel = galleryViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 5: Event Gallery (Lazy Staggered Grid + Search + Session Filter Chips)
        composable(route = Routes.EventGallery.route) {
            EventGalleryScreen(
                guestViewModel = guestViewModel,
                galleryViewModel = galleryViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onPhotoClick = { photo ->
                    navController.navigate(Routes.FullScreenPhoto.createRoute(photo.id))
                }
            )
        }

        // Screen 6: Full-Screen Photo Lightbox
        composable(
            route = Routes.FullScreenPhoto.route,
            arguments = listOf(
                navArgument(Routes.FullScreenPhoto.ARG_PHOTO_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val photoId = backStackEntry.arguments
                ?.getString(Routes.FullScreenPhoto.ARG_PHOTO_ID)
                .orEmpty()

            FullScreenPhotoScreen(
                photoId = photoId,
                currentGuestName = guestState.lockedGuestName.ifBlank { "Guest" },
                galleryViewModel = galleryViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ====================================================================
        // B. ADMIN FLOW (Screen 7 — Login only for 25% milestone)
        // ====================================================================
        composable(route = Routes.AdminLogin.route) {
            AdminLoginScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onAuthenticatedNavigateToDashboard = {
                    navController.popBackStack(Routes.ScanQr.route, inclusive = false)
                }
            )
        }
    }
}
