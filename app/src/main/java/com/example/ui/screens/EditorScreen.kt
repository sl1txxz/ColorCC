package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BlurPreset
import com.example.data.CardConfig
import com.example.data.CardType
import com.example.data.ColorCCDefaults
import com.example.data.EditorTab
import com.example.data.GlassStyle
import com.example.data.IconColorMode
import com.example.data.LookSettings
import com.example.data.NoneColorMode
import com.example.data.OverlaySheet
import com.example.data.TileConfig
import com.example.ui.components.ConnectivityPillCard
import com.example.ui.components.GlassSurface
import com.example.ui.components.QuickTileButton
import com.example.ui.components.TileIconCatalog
import com.example.ui.components.TiltState
import com.example.viewmodel.ColorCCUiState
import com.example.viewmodel.ColorCCViewModel

@Composable
fun EditorScreen(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val draftLook = state.draftLook

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Editor Top Bar: + Add | Cancel (x) | Layout/Look Tabs | Done
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassSurface(
                    look = draftLook,
                    shape = CircleShape,
                    tilt = tilt,
                    cornerRadiusDp = 24.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.showOverlay(OverlaySheet.AddItemSheet) },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("editor_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_item),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                GlassSurface(
                    look = draftLook,
                    shape = CircleShape,
                    tilt = tilt,
                    cornerRadiusDp = 24.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.discardEditorChanges() },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("editor_cancel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_editor),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Done white pill button (matching editor.png!)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFAFAFC))
                    .clickable { viewModel.commitEditorChanges() }
                    .padding(horizontal = 24.dp)
                    .testTag("editor_done_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.action_done),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1A1118)
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isWide = maxWidth >= 700.dp

            if (isWide) {
                // Canonical dual-pane layout on landscape / tablets (per ColorCC README!)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    EditorLayoutTab(
                        state = state,
                        tilt = tilt,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f)
                    )
                    EditorLookTab(
                        state = state,
                        tilt = tilt,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Segmented Glass Tab Switcher (Layout / Look)
                    GlassSurface(
                        look = draftLook,
                        shape = CircleShape,
                        tilt = tilt,
                        cornerRadiusDp = 24.dp,
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .fillMaxWidth()
                            .widthIn(max = 360.dp)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        ) {
                            EditorTab.entries.forEach { tab ->
                                val selected = state.editorTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(if (selected) Color.White.copy(alpha = 0.24f) else Color.Transparent)
                                        .clickable { viewModel.selectEditorTab(tab) }
                                        .testTag("editor_tab_${tab.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    when (state.editorTab) {
                        EditorTab.LAYOUT -> EditorLayoutTab(
                            state = state,
                            tilt = tilt,
                            viewModel = viewModel,
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 560.dp)
                        )
                        EditorTab.LOOK -> EditorLookTab(
                            state = state,
                            tilt = tilt,
                            viewModel = viewModel,
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 560.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorLayoutTab(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val look = state.draftLook
    val cards = state.draftCards
    val tiles = state.draftTiles

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tap − to remove, + above to add, or tap a corner arc to resize sliders.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        // Cards outer glass container matching screenshots/editor.png
        GlassSurface(
            look = look,
            shape = RoundedCornerShape(34.dp),
            tilt = tilt,
            cornerRadiusDp = 34.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val wifi = cards.find { it.id == "card_wifi" }
                val bt = cards.find { it.id == "card_bluetooth" }
                if (wifi != null || bt != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        wifi?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = "Wi-Fi",
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                            )
                        }
                        bt?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = "Bluetooth",
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                            )
                        }
                    }
                }

                val media = cards.find { it.id == "card_media" }
                val bright = cards.find { it.id == "card_brightness" }
                val vol = cards.find { it.id == "card_volume" }
                if (media != null || bright != null || vol != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        media?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = "Media",
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(2f)
                                    .height(142.dp)
                            )
                        }
                        bright?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = if (it.horizontal) "Wide" else null,
                                icon = Icons.Rounded.WbSunny,
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(142.dp)
                            )
                        }
                        vol?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = if (it.horizontal) "Wide" else null,
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(142.dp)
                            )
                        }
                    }
                }

                val sound = cards.find { it.id == "card_sound_modes" }
                val mobile = cards.find { it.id == "card_mobile_data" }
                if (sound != null || mobile != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        sound?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = "Sound modes",
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                            )
                        }
                        mobile?.let {
                            EditorCardBlock(
                                card = it,
                                look = look,
                                tilt = tilt,
                                label = "Mobile data",
                                onRemove = { viewModel.removeDraftCard(it.id) },
                                onResize = { viewModel.resizeDraftCard(it.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Tiles Grid with − remove badges matching editor.png
        val rows = tiles.chunked(4)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.forEach { rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowTiles.forEach { tile ->
                        EditorTileItem(
                            tile = tile,
                            look = look,
                            tilt = tilt,
                            onRemove = { viewModel.removeDraftTile(tile.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(4 - rowTiles.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Reset to default button
        GlassSurface(
            look = look,
            shape = CircleShape,
            tilt = tilt,
            cornerRadiusDp = 24.dp,
            modifier = Modifier
                .height(48.dp)
                .clickable { viewModel.resetLayoutAndLookDraft() }
                .testTag("editor_reset_default_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_reset_default), style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EditorCardBlock(
    card: CardConfig,
    look: LookSettings,
    tilt: TiltState,
    label: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onRemove: () -> Unit,
    onResize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cornerRadius = if (card.type == CardType.MEDIA) 28.dp else 36.dp
    Box(modifier = modifier) {
        GlassSurface(
            look = look,
            shape = RoundedCornerShape(cornerRadius),
            tilt = tilt,
            cornerRadiusDp = cornerRadius,
            modifier = Modifier
                .fillMaxSize()
                .clickable { onResize() }
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (icon != null && label == null) {
                    Icon(icon, contentDescription = card.type.defaultTitle, tint = Color.White, modifier = Modifier.size(28.dp))
                } else {
                    Text(
                        text = label ?: card.type.defaultTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Crisp white curved corner resize handle (matching screenshots/editor.png!)
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .padding(5.dp)
            ) {
                drawArc(
                    color = Color.White,
                    startAngle = 10f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = Offset(-size.width * 0.45f, -size.height * 0.45f),
                    size = Size(size.width * 1.4f, size.height * 1.4f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Remove minus badge top-left (48.dp touch target around crisp 22.dp circle)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(48.dp)
                .clickable { onRemove() }
                .testTag("remove_${card.id}"),
            contentAlignment = Alignment.TopStart
        ) {
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7D7B82)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Remove ${card.type.defaultTitle}", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun EditorTileItem(
    tile: TileConfig,
    look: LookSettings,
    tilt: TiltState,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val systemPrimary = MaterialTheme.colorScheme.primaryContainer
    val accent = TileIconCatalog.accentColorFor(tile, look, systemPrimary)

    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(if (tile.isActive) Color(0xFFFAFAFC) else Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = TileIconCatalog.iconFor(tile.iconKey),
                    contentDescription = tile.label.replace("\n", " "),
                    tint = if (tile.isActive) accent else Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }
            if (look.showTileNames) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = tile.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    lineHeight = 13.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Remove minus badge top-left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(48.dp)
                .clickable { onRemove() }
                .testTag("remove_tile_${tile.id}"),
            contentAlignment = Alignment.TopStart
        ) {
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7D7B82)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Remove tile", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun EditorLookTab(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val look = state.draftLook
    val systemPrimary = MaterialTheme.colorScheme.primaryContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live interactive Glass Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ConnectivityPillCard(
                title = "Live preview",
                subtitle = look.glassStyle.displayName,
                icon = Icons.Rounded.Wifi,
                isActive = true,
                accentColor = TileIconCatalog.cardAccentColor(0xFF2B7FFF, look, systemPrimary),
                look = look,
                tilt = tilt,
                onTap = {},
                onLongPress = {},
                testTagName = "look_live_preview_card",
                modifier = Modifier.weight(1f)
            )
            QuickTileButton(
                tile = TileConfig("preview_tile", "Preview", "torch", 0xFFFFB703, isActive = true),
                look = look,
                tilt = tilt,
                onTap = {},
                onLongPress = {}
            )
        }

        // Glass Style selector (Liquid / Frosted / Opaque / None)
        SectionGlassCard(title = "Glass look", look = look, tilt = tilt) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassStyle.entries.forEach { style ->
                    ChoicePill(
                        label = style.displayName,
                        selected = look.glassStyle == style,
                        onClick = { viewModel.setGlassStyle(style) },
                        testTagName = "glass_style_${style.name.lowercase()}"
                    )
                }
            }
            Text(
                text = look.glassStyle.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f)
            )

            if (look.glassStyle == GlassStyle.NONE) {
                Spacer(Modifier.height(4.dp))
                Text("Flat surface colour", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NoneColorMode.entries.forEach { mode ->
                        ChoicePill(
                            label = mode.displayName,
                            selected = look.noneColorMode == mode,
                            onClick = { viewModel.setNoneColorMode(mode) }
                        )
                    }
                }
            }
        }

        // Fine-tuning Glass Sliders
        SectionGlassCard(title = "Tune glass", look = look, tilt = tilt) {
            LookParamSlider("Tint", look.tint) { v -> viewModel.updateDraftLook { it.copy(tint = v) } }
            LookParamSlider("Edge shine", look.edgeShine) { v -> viewModel.updateDraftLook { it.copy(edgeShine = v) } }
            LookParamSlider("Edge width", look.edgeWidth) { v -> viewModel.updateDraftLook { it.copy(edgeWidth = v) } }
            LookParamSlider("Edge glow", look.edgeGlow) { v -> viewModel.updateDraftLook { it.copy(edgeGlow = v) } }
            LookParamSlider("Frost", look.frost) { v -> viewModel.updateDraftLook { it.copy(frost = v) } }
            LookParamSlider("Colour strength", look.colorStrength) { v -> viewModel.updateDraftLook { it.copy(colorStrength = v) } }
            LookParamSlider("Thickness", look.thickness) { v -> viewModel.updateDraftLook { it.copy(thickness = v) } }
        }

        // Live Blur Presets
        SectionGlassCard(title = "Live blur", look = look, tilt = tilt) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BlurPreset.entries.forEach { preset ->
                    ChoicePill(
                        label = preset.displayName,
                        selected = look.blurPreset == preset,
                        onClick = { viewModel.setBlurPreset(preset) }
                    )
                }
            }
            if (look.blurPreset == BlurPreset.CUSTOM) {
                LookParamSlider("Blur strength", look.customBlurStrength) { v ->
                    viewModel.updateDraftLook { it.copy(customBlurStrength = v) }
                }
            }
        }

        // Tile Grid & Icon Colors
        SectionGlassCard(title = "Tiles & icons", look = look, tilt = tilt) {
            Text("Rows per page", style = MaterialTheme.typography.labelLarge, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..4).forEach { rows ->
                    ChoicePill(
                        label = "$rows",
                        selected = look.tileRowsPerPage == rows,
                        onClick = { viewModel.updateDraftLook { it.copy(tileRowsPerPage = rows) } }
                    )
                }
            }
            EditorSwitchRow("Show tile names", look.showTileNames) {
                viewModel.updateDraftLook { it.copy(showTileNames = !it.showTileNames) }
            }
            Text("Icon colours", style = MaterialTheme.typography.labelLarge, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconColorMode.entries.forEach { mode ->
                    ChoicePill(
                        label = mode.displayName,
                        selected = look.iconColorMode == mode,
                        onClick = { viewModel.setIconColorMode(mode) }
                    )
                }
            }
            if (look.iconColorMode == IconColorMode.CUSTOM) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ColorCCDefaults.customColorSwatches.forEach { hex ->
                        val selected = look.customAccentHex == hex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { viewModel.updateDraftLook { it.copy(customAccentHex = hex) } },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .then(
                                        if (selected) Modifier.border(2.5.dp, Color.White, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected colour", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Motion & Notifications Glass
        SectionGlassCard(title = "Motion & shade", look = look, tilt = tilt) {
            LookParamSlider("Slider jelly", look.sliderJelly) { v ->
                viewModel.updateDraftLook { it.copy(sliderJelly = v) }
            }
            EditorSwitchRow("Tilt edge shine", look.tiltEdgeShine) {
                viewModel.updateDraftLook { it.copy(tiltEdgeShine = !it.tiltEdgeShine) }
            }
            EditorSwitchRow("Monet dynamic colours (Android 12+)", look.useMonetColors) {
                viewModel.updateDraftLook { it.copy(useMonetColors = !it.useMonetColors) }
            }
            EditorSwitchRow("Quick pulldown (right edge QS, split on tablets)", look.splitShadeEnabled) {
                viewModel.updateDraftLook { it.copy(splitShadeEnabled = !it.splitShadeEnabled) }
            }
            EditorSwitchRow("Glass for notifications & buttons", look.glassNotifications) {
                viewModel.updateDraftLook { it.copy(glassNotifications = !it.glassNotifications) }
            }
            EditorSwitchRow("Liquid sheet swipe motion", look.liquidSheetSwipe) {
                viewModel.updateDraftLook { it.copy(liquidSheetSwipe = !it.liquidSheetSwipe) }
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            GlassSurface(
                look = look,
                shape = CircleShape,
                tilt = tilt,
                cornerRadiusDp = 24.dp,
                modifier = Modifier
                    .height(48.dp)
                    .clickable { viewModel.resetLookDraft() }
                    .testTag("editor_reset_look_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_reset_look), style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionGlassCard(
    title: String,
    look: LookSettings,
    tilt: TiltState,
    content: @Composable () -> Unit
) {
    GlassSurface(
        look = look,
        shape = RoundedCornerShape(26.dp),
        tilt = tilt,
        cornerRadiusDp = 26.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            content()
        }
    }
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String = ""
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(if (selected) Color(0xFFFAFAFC) else Color.White.copy(alpha = 0.14f))
            .clickable { onClick() }
            .padding(horizontal = 18.dp)
            .then(if (testTagName.isNotEmpty()) Modifier.testTag(testTagName) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color(0xFF1A1118) else Color.White
        )
    }
}

@Composable
private fun LookParamSlider(
    label: String,
    value: Float,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White.copy(alpha = 0.9f),
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
private fun EditorSwitchRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
