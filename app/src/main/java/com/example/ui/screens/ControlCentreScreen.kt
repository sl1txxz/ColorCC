package com.example.ui.screens

import android.app.Activity
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CardConfig
import com.example.data.CardType
import com.example.data.NotificationItem
import com.example.data.OverlaySheet
import com.example.data.SoundMode
import com.example.ui.components.ConnectivityPillCard
import com.example.ui.components.GlassSurface
import com.example.ui.components.JellyPillSlider
import com.example.ui.components.MediaControlCard
import com.example.ui.components.QuickTileButton
import com.example.ui.components.SoundModesCard
import com.example.ui.components.TileIconCatalog
import com.example.ui.components.TiltState
import com.example.viewmodel.ColorCCUiState
import com.example.viewmodel.ColorCCViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun ControlCentreScreen(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    val shadePagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    var showOverflowMenu by remember { mutableStateOf(false) }

    val otherAlpha by animateFloatAsState(
        targetValue = if (state.isDraggingBrightness) 0.22f else 1f,
        animationSpec = spring(stiffness = 380f),
        label = "brightness_dim_chrome"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Action Bar (Pencil, VPN badge, Overflow, Settings)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .alpha(otherAlpha),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassSurface(
                look = state.look,
                shape = CircleShape,
                tilt = tilt,
                cornerRadiusDp = 24.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = { viewModel.openEditor() },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("edit_layout_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_layout),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (state.vpnActive && state.look.showVpnIndicator) {
                GlassSurface(
                    look = state.look,
                    shape = CircleShape,
                    tilt = tilt,
                    accentTint = Color(0xFF3E8BFF),
                    cornerRadiusDp = 20.dp,
                    modifier = Modifier
                        .clickable { viewModel.openDeviceSettings(Settings.ACTION_VPN_SETTINGS) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VpnKey,
                            contentDescription = "VPN active",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "VPN",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box {
                    GlassSurface(
                        look = state.look,
                        shape = CircleShape,
                        tilt = tilt,
                        cornerRadiusDp = 24.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("more_options_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.cd_more_options),
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_switch_wallpaper)) },
                            onClick = {
                                showOverflowMenu = false
                                viewModel.cycleWallpaper()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (shadePagerState.currentPage == 0)
                                        stringResource(R.string.menu_show_notifications)
                                    else
                                        stringResource(R.string.menu_show_control_centre)
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                scope.launch {
                                    shadePagerState.animateScrollToPage(if (shadePagerState.currentPage == 0) 1 else 0)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_open_media_player)) },
                            onClick = {
                                showOverflowMenu = false
                                viewModel.showOverlay(OverlaySheet.MediaPlayer)
                            }
                        )
                    }
                }

                GlassSurface(
                    look = state.look,
                    shape = CircleShape,
                    tilt = tilt,
                    cornerRadiusDp = 24.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.openSettings() },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        // Liquid-sheet pager between Control Centre (0) and Notifications (1)
        HorizontalPager(
            state = shadePagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val pageOffset = (shadePagerState.currentPage - page) + shadePagerState.currentPageOffsetFraction
            val liquidModifier = if (state.look.liquidSheetSwipe) {
                Modifier.graphicsLayer {
                    val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                    scaleX = 1f - absOffset * 0.045f
                    scaleY = 1f - absOffset * 0.03f
                    alpha = 1f - absOffset * 0.25f
                }
            } else Modifier

            if (page == 0) {
                ControlCentrePageContent(
                    state = state,
                    tilt = tilt,
                    otherAlpha = otherAlpha,
                    activity = activity,
                    viewModel = viewModel,
                    modifier = liquidModifier
                )
            } else {
                NotificationsShadePage(
                    state = state,
                    tilt = tilt,
                    viewModel = viewModel,
                    onJumpToControls = {
                        scope.launch { shadePagerState.animateScrollToPage(0) }
                    },
                    modifier = liquidModifier
                )
            }
        }

        // Compact bottom shade indicator pill (Control Centre vs Notifications)
        Row(
            modifier = Modifier
                .padding(bottom = 10.dp)
                .alpha(otherAlpha),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (shadePagerState.currentPage == 0) "Swipe for notifications" else "Swipe for controls",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun ControlCentrePageContent(
    state: ColorCCUiState,
    tilt: TiltState,
    otherAlpha: Float,
    activity: Activity?,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val systemPrimary = MaterialTheme.colorScheme.primaryContainer
    val activeCardIds = state.cards.map { it.id }.toSet()
    val wifiCard = state.cards.find { it.id == "card_wifi" }
    val btCard = state.cards.find { it.id == "card_bluetooth" }
    val mediaCard = state.cards.find { it.id == "card_media" }
    val brightCard = state.cards.find { it.id == "card_brightness" }
    val volCard = state.cards.find { it.id == "card_volume" }
    val soundCard = state.cards.find { it.id == "card_sound_modes" }
    val mobileCard = state.cards.find { it.id == "card_mobile_data" }

    val horizontalSliders = (brightCard?.horizontal == true) || (volCard?.horizontal == true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(6.dp))

        // Row 1: Wi-Fi & Bluetooth
        if ("card_wifi" in activeCardIds || "card_bluetooth" in activeCardIds) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(otherAlpha),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                wifiCard?.let {
                    ConnectivityPillCard(
                        title = "Wi-Fi",
                        subtitle = if (state.wifiEnabled) state.wifiNetworkName else "Off",
                        icon = Icons.Rounded.Wifi,
                        isActive = state.wifiEnabled,
                        accentColor = TileIconCatalog.cardAccentColor(0xFF2B7FFF, state.look, systemPrimary),
                        look = state.look,
                        tilt = tilt,
                        onTap = { viewModel.toggleWifi() },
                        onLongPress = { viewModel.showOverlay(OverlaySheet.WifiMenu) },
                        testTagName = "card_wifi",
                        modifier = Modifier.weight(1f)
                    )
                }
                btCard?.let {
                    ConnectivityPillCard(
                        title = "Bluetooth",
                        subtitle = if (state.bluetoothEnabled) state.bluetoothDeviceName else "Off",
                        icon = Icons.Rounded.Bluetooth,
                        isActive = state.bluetoothEnabled,
                        accentColor = TileIconCatalog.cardAccentColor(0xFF2B7FFF, state.look, systemPrimary),
                        look = state.look,
                        tilt = tilt,
                        onTap = { viewModel.toggleBluetooth() },
                        onLongPress = { viewModel.showOverlay(OverlaySheet.BluetoothMenu) },
                        testTagName = "card_bluetooth",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Row 2: Media + Brightness + Volume (vertical by default, horizontal if resized!)
        if (!horizontalSliders && (mediaCard != null || brightCard != null || volCard != null)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                mediaCard?.let {
                    MediaControlCard(
                        track = state.currentTrack,
                        isPlaying = state.isPlaying,
                        look = state.look,
                        tilt = tilt,
                        onOpenPlayer = { viewModel.showOverlay(OverlaySheet.MediaPlayer) },
                        onOpenOutput = { viewModel.openMediaOutput() },
                        onPrev = { viewModel.previousTrack() },
                        onPlayPause = { viewModel.togglePlayPause() },
                        onNext = { viewModel.nextTrack() },
                        modifier = Modifier
                            .weight(1f)
                            .alpha(otherAlpha)
                    )
                }
                if (brightCard != null || volCard != null) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        brightCard?.let {
                            JellyPillSlider(
                                value = state.brightness,
                                onValueChange = { viewModel.setBrightness(it, activity) },
                                onDragStateChange = { viewModel.setDraggingBrightness(it) },
                                onLongPress = { viewModel.showOverlay(OverlaySheet.BrightnessFull) },
                                icon = Icons.Rounded.WbSunny,
                                contentDescriptionText = stringResource(R.string.cd_brightness_slider),
                                look = state.look,
                                tilt = tilt,
                                horizontal = false,
                                testTagName = "brightness_slider",
                                modifier = Modifier
                                    .weight(1f)
                                    .height(164.dp)
                            )
                        }
                        volCard?.let {
                            JellyPillSlider(
                                value = state.mediaVolume,
                                onValueChange = { viewModel.setMediaVolume(it) },
                                onLongPress = { viewModel.showOverlay(OverlaySheet.VolumeFull) },
                                icon = if (state.mediaVolume <= 0.02f) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescriptionText = stringResource(R.string.cd_volume_slider),
                                look = state.look,
                                tilt = tilt,
                                horizontal = false,
                                testTagName = "volume_slider",
                                modifier = Modifier
                                    .weight(1f)
                                    .height(164.dp)
                                    .alpha(otherAlpha)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        } else {
            mediaCard?.let {
                MediaControlCard(
                    track = state.currentTrack,
                    isPlaying = state.isPlaying,
                    look = state.look,
                    tilt = tilt,
                    onOpenPlayer = { viewModel.showOverlay(OverlaySheet.MediaPlayer) },
                    onOpenOutput = { viewModel.openMediaOutput() },
                    onPrev = { viewModel.previousTrack() },
                    onPlayPause = { viewModel.togglePlayPause() },
                    onNext = { viewModel.nextTrack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(otherAlpha)
                )
                Spacer(Modifier.height(12.dp))
            }
            brightCard?.let {
                JellyPillSlider(
                    value = state.brightness,
                    onValueChange = { viewModel.setBrightness(it, activity) },
                    onDragStateChange = { viewModel.setDraggingBrightness(it) },
                    onLongPress = { viewModel.showOverlay(OverlaySheet.BrightnessFull) },
                    icon = Icons.Rounded.WbSunny,
                    contentDescriptionText = stringResource(R.string.cd_brightness_slider),
                    look = state.look,
                    tilt = tilt,
                    horizontal = true,
                    testTagName = "brightness_slider",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                )
                Spacer(Modifier.height(12.dp))
            }
            volCard?.let {
                JellyPillSlider(
                    value = state.mediaVolume,
                    onValueChange = { viewModel.setMediaVolume(it) },
                    onLongPress = { viewModel.showOverlay(OverlaySheet.VolumeFull) },
                    icon = if (state.mediaVolume <= 0.02f) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescriptionText = stringResource(R.string.cd_volume_slider),
                    look = state.look,
                    tilt = tilt,
                    horizontal = true,
                    testTagName = "volume_slider",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .alpha(otherAlpha)
                )
                Spacer(Modifier.height(14.dp))
            }
        }

        // Row 3: Sound modes & Mobile data
        if (soundCard != null || mobileCard != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(otherAlpha),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                soundCard?.let {
                    SoundModesCard(
                        soundMode = state.soundMode,
                        look = state.look,
                        tilt = tilt,
                        onSelectMode = { viewModel.setSoundMode(it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                mobileCard?.let {
                    ConnectivityPillCard(
                        title = "Mobile\ndata",
                        subtitle = null,
                        icon = Icons.Rounded.SwapVert,
                        isActive = state.mobileDataEnabled,
                        accentColor = TileIconCatalog.cardAccentColor(0xFF1DB954, state.look, systemPrimary),
                        look = state.look,
                        tilt = tilt,
                        onTap = { viewModel.toggleMobileData() },
                        onLongPress = { viewModel.showOverlay(OverlaySheet.MobileDataMenu) },
                        testTagName = "card_mobile_data",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Paged Quick Tiles Grid (1–4 rows per page, matching panel.png!)
        val rowsPerPage = state.look.tileRowsPerPage.coerceIn(1, 4)
        val perPage = rowsPerPage * 4
        val pages = remember(state.tiles, perPage) {
            if (state.tiles.isEmpty()) listOf(emptyList())
            else state.tiles.chunked(perPage)
        }
        val tilePagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })

        HorizontalPager(
            state = tilePagerState,
            modifier = Modifier
                .fillMaxWidth()
                .alpha(otherAlpha)
        ) { pageIndex ->
            val pageTiles = pages.getOrElse(pageIndex) { emptyList() }
            val tileRows = pageTiles.chunked(4)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (state.look.showTileNames) 10.dp else 14.dp)
            ) {
                tileRows.forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            QuickTileButton(
                                tile = tile,
                                look = state.look,
                                tilt = tilt,
                                onTap = { viewModel.onTileTap(tile.id) },
                                onLongPress = { viewModel.onTileLongPress(tile) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - rowTiles.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (pages.size > 1) {
            Spacer(Modifier.height(14.dp))
            GlassSurface(
                look = state.look,
                shape = CircleShape,
                tilt = tilt,
                cornerRadiusDp = 16.dp,
                modifier = Modifier
                    .alpha(otherAlpha)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val selected = tilePagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (selected) 8.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else Color.White.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun NotificationsShadePage(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    onJumpToControls: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useGlass = state.look.glassNotifications
    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.label_notifications),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            if (state.notifications.isEmpty()) {
                GlassSurface(
                    look = state.look,
                    shape = CircleShape,
                    tilt = tilt,
                    cornerRadiusDp = 20.dp,
                    modifier = Modifier.clickable { viewModel.restoreSampleNotifications() }
                ) {
                    Text(
                        text = "Restore",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (state.notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_notifications),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.empty_notifications_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(state.notifications, key = { it.id }) { notif ->
                    NotificationCard(
                        item = notif,
                        useGlass = useGlass,
                        state = state,
                        tilt = tilt,
                        onDismiss = { viewModel.dismissNotification(notif.id) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val settingsAction = {
                viewModel.openDeviceSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            }
            if (useGlass) {
                GlassSurface(
                    look = state.look,
                    shape = CircleShape,
                    tilt = tilt,
                    cornerRadiusDp = 24.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { settingsAction() }
                        .testTag("notif_settings_button")
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.action_notif_settings),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
                GlassSurface(
                    look = state.look,
                    shape = CircleShape,
                    tilt = tilt,
                    cornerRadiusDp = 24.dp,
                    modifier = Modifier
                        .width(116.dp)
                        .height(48.dp)
                        .clickable { viewModel.clearAllNotifications() }
                        .testTag("clear_notifications_button")
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.action_clear_all),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF262128))
                        .clickable { settingsAction() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_notif_settings),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF262128))
                        .clickable { viewModel.clearAllNotifications() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_clear_all),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        // Subtle link back
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { onJumpToControls() }
                .padding(8.dp)
        ) {
            Text(
                text = "Back to controls",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun NotificationCard(
    item: NotificationItem,
    useGlass: Boolean,
    state: ColorCCUiState,
    tilt: TiltState,
    onDismiss: () -> Unit
) {
    val icon = when (item.iconKey) {
        "music" -> Icons.Rounded.MusicNote
        "message" -> Icons.Rounded.Sms
        else -> Icons.Rounded.Notifications
    }
    val inner: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(item.accentHex).copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.appName,
                    tint = Color(item.accentHex),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.appName} · ${item.timeAgo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss notification",
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (useGlass) {
        GlassSurface(
            look = state.look,
            shape = RoundedCornerShape(26.dp),
            tilt = tilt,
            accentTint = Color(item.accentHex),
            cornerRadiusDp = 26.dp,
            modifier = Modifier.fillMaxWidth()
        ) { inner() }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF1F1C22))
        ) { inner() }
    }
}
