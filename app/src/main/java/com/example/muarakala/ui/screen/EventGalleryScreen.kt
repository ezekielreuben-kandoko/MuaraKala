package com.example.muarakala.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muarakala.model.Photo
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PlayfairDisplayFontFamily
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.widgets.MasonryWatermarkedPhotoCard
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTextField
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.SessionFilterChip
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.viewmodel.GalleryViewModel
import com.example.muarakala.viewmodel.GuestViewModel

/**
 * Screen 5: Event Gallery (`EventGalleryScreen.kt`)
 * - Top-left uniform borderless `← Back`, centered `"MuaraKala"`, frame counter (`EXP`), and Search Bar (`"Search by guest name..."`).
 * - Time-Based Session Filter Chips (`LazyRow`): Directly below the search bar:
 *   `"All Moments"` (solid white when active) plus dynamic session chips from PostgreSQL
 *   (e.g., `"Pemberkatan • 10:00–12:00"`, `"Resepsi • 12:00–16:00"`).
 * - Lazy-Loaded Grid (`LazyVerticalStaggeredGrid`): 2-column masonry grid loading low-resolution
 *   thumbnails (`thumbUrl`) incrementally as the user scrolls down.
 * - Every photo displays the permanent bottom watermark `MuaraKala | Taken By [Username]` on a subtle dark bottom gradient.
 * - STRICTLY NO delete icons or trash buttons, and NO visible scrollbars.
 */
@Composable
fun EventGalleryScreen(
    guestViewModel: GuestViewModel,
    galleryViewModel: GalleryViewModel,
    onBack: () -> Unit,
    onPhotoClick: (Photo) -> Unit
) {
    val guestState by guestViewModel.uiState.collectAsStateWithLifecycle()
    val galleryState by galleryViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(guestState.activeEvent?.id) {
        val activeEvent = guestState.activeEvent
        if (activeEvent != null) {
            galleryViewModel.bindEvent(
                eventId = activeEvent.id,
                sessions = activeEvent.sessions
            )
        } else {
            galleryViewModel.refreshGallery(resetPage = true)
        }
    }

    val staggeredGridState = rememberLazyStaggeredGridState()

    // Trigger incremental pagination when user scrolls near the bottom of the staggered grid
    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = staggeredGridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.maxOfOrNull { it.index } ?: 0
            totalItems > 0 && lastVisibleIndex >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore, galleryState.hasMorePages, galleryState.isLoadingMore) {
        if (shouldLoadMore && galleryState.hasMorePages && !galleryState.isLoadingMore) {
            galleryViewModel.loadNextPageIfAvailable()
        }
    }

    val sessionsToDisplay = galleryState.sessions.ifEmpty {
        guestState.activeEvent?.sessions.orEmpty()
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
            // Top bar: Uniform borderless ← Back, centered "MuaraKala"
            MuaraKalaTopBar(
                onBack = onBack,
                centerTitle = {
                    Text(
                        text = "MuaraKala",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = PureWhite
                    )
                }
            )

            // Search Bar ("Search by guest name...")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                MuaraKalaTextField(
                    value = galleryState.searchQuery,
                    onValueChange = galleryViewModel::onSearchQueryChanged,
                    label = "",
                    placeholder = "Search by guest name...",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = MutedSilver
                        )
                    },
                    trailingIcon = if (galleryState.searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { galleryViewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Search",
                                    tint = MutedSilver
                                )
                            }
                        }
                    } else {
                        null
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Time-Based Session Filter Chips (LazyRow — no scrollbar)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "all_moments") {
                    SessionFilterChip(
                        label = "All Moments",
                        selected = galleryState.selectedSessionId == null,
                        onClick = { galleryViewModel.onSessionFilterSelected(null) }
                    )
                }

                items(
                    items = sessionsToDisplay,
                    key = { it.id }
                ) { session ->
                    SessionFilterChip(
                        label = session.formattedChipLabel,
                        selected = galleryState.selectedSessionId == session.id,
                        onClick = { galleryViewModel.onSessionFilterSelected(session.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2-Column Lazy-Loaded Staggered Grid (Strictly NO scrollbars, NO delete buttons)
            if (galleryState.isInitialLoading && galleryState.photos.isEmpty()) {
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
            } else if (galleryState.photos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No Moments Found",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try clearing the guest search filter or switching time-session chips.",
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
                    state = staggeredGridState,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = galleryState.photos,
                        key = { _, photo -> photo.id }
                    ) { _, photo ->
                        MasonryWatermarkedPhotoCard(
                            photo = photo,
                            showAdminDeleteOnlyButton = false,
                            onClick = {
                                galleryViewModel.selectPhotoForLightbox(photo)
                                onPhotoClick(photo)
                            }
                        )
                    }

                    if (galleryState.isLoadingMore) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = PureWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
