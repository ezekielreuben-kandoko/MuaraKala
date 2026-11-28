package com.example.muarakala.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.DangerCrimson
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PlayfairDisplayFontFamily
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.widgets.AdminDeletePhotoConfirmationModal
import com.example.muarakala.ui.widgets.MasonryWatermarkedPhotoCard
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.AdminViewModel

/**
 * Screen 13: Admin Event Gallery (`AdminGalleryScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - `ADMIN MODERATION • DELETE ACCESS ONLY` banner.
 * - 2-column staggered grid of watermarked event photos (strictly NO visible scrollbars).
 * - Each photo card has ONLY a circular dark translucent **Delete (Trash Can) icon button**
 *   on its top-right corner (strictly NO download or upload buttons).
 * - Tapping the Trash Can icon opens a `"Delete This Photo?"` confirmation modal calling
 *   `DELETE /api/admin/photos/{photoId}` to permanently remove the photo from PostgreSQL.
 */
@Composable
fun AdminGalleryScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val selectedEvent = uiState.selectedEvent

    LaunchedEffect(selectedEvent?.id) {
        adminViewModel.loadModerationGalleryPhotos(selectedEvent?.id)
    }

    MuaraKalaAmbientBackground(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MuaraKalaTopBar(
                onBack = {
                    adminViewModel.clearAdminMessages()
                    onBack()
                },
                centerTitle = {
                    Text(
                        text = selectedEvent?.name ?: "Event Moderation",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = PureWhite
                    )
                }
            )

            // ADMIN MODERATION • DELETE ACCESS ONLY Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .border(1.dp, BorderStrokeGray, RoundedCornerShape(8.dp))
                    .background(CharcoalGray, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ADMIN MODERATION • DELETE ACCESS ONLY",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                    color = DangerCrimson,
                    textAlign = TextAlign.Center
                )
            }

            val statusMessage = uiState.statusMessage
            if (!statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                MonochromeAlertBanner(
                    message = statusMessage,
                    isError = false,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2-Column Staggered Grid (Delete button ONLY — no download or upload buttons, no scrollbars)
            if (uiState.isModerationLoading && uiState.moderationPhotos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else if (uiState.moderationPhotos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No Photos Remaining",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "All photos in this event have been moderated.",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = MutedSilver,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.moderationPhotos,
                        key = { it.id }
                    ) { photo ->
                        MasonryWatermarkedPhotoCard(
                            photo = photo,
                            onClick = { /* Admin gallery is delete-only */ },
                            showAdminDeleteOnlyButton = true,
                            onAdminDeleteClick = {
                                adminViewModel.promptDeletePhotoConfirmation(photo)
                            }
                        )
                    }
                }
            }
        }

        // "Delete This Photo?" Confirmation Modal calling DELETE /api/admin/photos/{photoId}
        val pendingDeletePhoto = uiState.photoPendingDelete
        if (pendingDeletePhoto != null) {
            AdminDeletePhotoConfirmationModal(
                photo = pendingDeletePhoto,
                isDeleting = uiState.deletePhotoState is Resource.Loading,
                onConfirmDelete = {
                    adminViewModel.confirmPermanentDeletePhoto()
                },
                onDismiss = {
                    adminViewModel.dismissDeletePhotoConfirmation()
                }
            )
        }
    }
}
