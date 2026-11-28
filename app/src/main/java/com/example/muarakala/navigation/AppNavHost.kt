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
import com.example.muarakala.ui.screen.AdminDashboardScreen
import com.example.muarakala.ui.screen.AdminEventSettingsScreen
import com.example.muarakala.ui.screen.AdminGalleryScreen
import com.example.muarakala.ui.screen.AdminLoginScreen
import com.example.muarakala.ui.screen.CreateEventScreen
import com.example.muarakala.ui.screen.EventGalleryScreen
import com.example.muarakala.ui.screen.EventHubScreen
import com.example.muarakala.ui.screen.FullScreenPhotoScreen
import com.example.muarakala.ui.screen.GuestVerificationScreen
import com.example.muarakala.ui.screen.ManageEventsScreen
import com.example.muarakala.ui.screen.QrGeneratedScreen
import com.example.muarakala.ui.screen.ScanQrScreen
import com.example.muarakala.ui.screen.SelectedEventHubScreen
import com.example.muarakala.ui.screen.TakePhotoScreen
import com.example.muarakala.viewmodel.AdminViewModel
import com.example.muarakala.viewmodel.GalleryViewModel
import com.example.muarakala.viewmodel.GuestViewModel

/**
 * Jetpack Compose Navigation Host connecting all 14 Guest and Admin screens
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

        // Screen 3: Event Hub (Take Photo / View Gallery — strictly NO Switch Guest button)
        composable(route = Routes.EventHub.route) {
            EventHubScreen(
                guestViewModel = guestViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToTakePhoto = {
                    galleryViewModel.clearStatusBanner()
                    navController.navigate(Routes.TakePhoto.route)
                },
                onNavigateToEventGallery = {
                    galleryViewModel.clearStatusBanner()
                    navController.navigate(Routes.EventGallery.route)
                }
            )
        }

        // Screen 4: Take Photo & Confirmation Modal (Stays on TakePhotoScreen after upload or discard)
        composable(route = Routes.TakePhoto.route) {
            TakePhotoScreen(
                guestName = guestState.lockedGuestName.ifBlank { "Guest" },
                galleryViewModel = galleryViewModel,
                onBack = {
                    galleryViewModel.clearStatusBanner()
                    navController.popBackStack()
                }
            )
        }

        // Screen 5: Event Gallery (Lazy Staggered Grid + Search + Time-Based Session Filter Chips)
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

        // Screen 6: Full-Screen Photo Lightbox (Download Photo + Upload Photo from Device)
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
        // B. ADMIN FLOW (Screens 7 - 13)
        // ====================================================================

        // Screen 7: Admin Portal Login
        composable(route = Routes.AdminLogin.route) {
            AdminLoginScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onAuthenticatedNavigateToDashboard = {
                    navController.navigate(Routes.AdminDashboard.route)
                }
            )
        }

        // Screen 8: Admin Dashboard (Create New Event vs Manage Event)
        composable(route = Routes.AdminDashboard.route) {
            AdminDashboardScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onLogOut = {
                    navController.popBackStack(Routes.ScanQr.route, inclusive = false)
                },
                onNavigateToCreateEvent = {
                    navController.navigate(Routes.CreateEvent.route)
                },
                onNavigateToManageEvents = {
                    navController.navigate(Routes.ManageEvents.route)
                }
            )
        }

        // Screen 9A: Create New Event Form
        composable(route = Routes.CreateEvent.route) {
            CreateEventScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onEventCreatedNavigateToQr = {
                    navController.navigate(Routes.QrGenerated.route)
                }
            )
        }

        // Screen 9B: Generated Event QR Code & Download
        composable(route = Routes.QrGenerated.route) {
            QrGeneratedScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onDoneNavigateToDashboard = {
                    navController.popBackStack(Routes.AdminDashboard.route, inclusive = false)
                }
            )
        }

        // Screen 10: Manage Events List
        composable(route = Routes.ManageEvents.route) {
            ManageEventsScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onLogOut = {
                    navController.popBackStack(Routes.ScanQr.route, inclusive = false)
                },
                onEventSelected = {
                    navController.navigate(Routes.SelectedEventHub.route)
                }
            )
        }

        // Screen 11: Selected Event Hub (Settings vs Gallery)
        composable(route = Routes.SelectedEventHub.route) {
            SelectedEventHubScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToEventSettings = {
                    navController.navigate(Routes.AdminEventSettings.route)
                },
                onNavigateToAdminGallery = {
                    navController.navigate(Routes.AdminGallery.route)
                }
            )
        }

        // Screen 12: Admin Event Settings (Update Event Config, Sessions & Guests)
        composable(route = Routes.AdminEventSettings.route) {
            AdminEventSettingsScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Screen 13: Admin Moderation Gallery (Delete Photo Only)
        composable(route = Routes.AdminGallery.route) {
            AdminGalleryScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
