package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Catalogs
import com.example.data.TikTokTemplatesCatalog
import com.example.model.*
import com.example.ui.EditorUiState
import com.example.ui.EditorViewModel
import com.example.ui.theme.*

@Composable
fun StudioBottomNav(
    activeTab: EditorTab?,
    onSelectTab: (EditorTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StudioPanel,
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val icon = when (tab) {
                    EditorTab.TEMPLATE -> Icons.Rounded.AutoAwesomeMosaic
                    EditorTab.TEKS -> Icons.Rounded.Title
                    EditorTab.MUSIK -> Icons.Rounded.MusicNote
                    EditorTab.EFEK -> Icons.Rounded.AutoFixHigh
                    EditorTab.FILTER -> Icons.Rounded.PhotoFilter
                    EditorTab.TRANSISI -> Icons.Rounded.SwapHoriz
                    EditorTab.STIKER -> Icons.Rounded.EmojiEmotions
                }
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) CoralContainer else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.65f)) else null,
                    modifier = Modifier
                        .widthIn(min = 56.dp)
                        .heightIn(min = 52.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) CoralPrimary else TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = if (selected) CoralPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveToolPanel(
    activeTab: EditorTab,
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    onPickPhotos: () -> Unit,
    onPickMusicFile: () -> Unit,
    onOpenTemplateCatalog: () -> Unit,
    onClosePanel: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StudioPanel,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        border = BorderStroke(1.dp, StudioBorder),
        tonalElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Drawer Handle + Title + Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioCardElevated.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(CoralPrimary)
                    )
                    Text(
                        text = activeTab.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    val idx = uiState.selectedSlideIndex
                    Text(
                        text = "• Slot ${idx + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanSecondary
                    )
                }

                if (onClosePanel != null) {
                    IconButton(
                        onClick = onClosePanel,
                        modifier = Modifier.testTag("close_tool_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Tutup panel alat",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    EditorTab.TEMPLATE -> TemplateToolPanel(uiState, viewModel, onPickPhotos, onOpenTemplateCatalog)
                    EditorTab.TEKS -> TextToolPanel(uiState, viewModel)
                    EditorTab.MUSIK -> MusicToolPanel(uiState, viewModel, onPickMusicFile)
                    EditorTab.EFEK -> EffectsOnlyToolPanel(uiState, viewModel)
                    EditorTab.FILTER -> FilterToolPanel(uiState, viewModel)
                    EditorTab.TRANSISI -> TransitionToolPanel(uiState, viewModel)
                    EditorTab.STIKER -> StickerToolPanel(uiState, viewModel)
                }
            }
        }
    }
}

@Composable
private fun TemplateToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    onPickPhotos: () -> Unit,
    onOpenTemplateCatalog: () -> Unit
) {
    val activeThemeId = uiState.project.selectedThemeId
    val slide = uiState.selectedSlide
    val idx = uiState.selectedSlideIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onOpenTemplateCatalog,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = CyanContainer,
                    contentColor = CyanSecondary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("template_button")
            ) {
                Icon(Icons.Rounded.AutoAwesomeMosaic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("20 Template Klasik", maxLines = 1)
            }

            if (slide != null) {
                FilledTonalButton(
                    onClick = { viewModel.openSlotEditor(idx) },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = CoralContainer,
                        contentColor = CoralPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("panel_edit_slot_button")
                ) {
                    Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ganti / Crop Slot", maxLines = 1)
                }
            }
        }

        if (slide != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Durasi Slot", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Slider(
                    value = slide.durationSec.coerceIn(0.5f, 10.0f),
                    onValueChange = { viewModel.setSelectedSlideDuration(it) },
                    valueRange = 0.5f..10.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = AmberHighlight,
                        activeTrackColor = AmberHighlight,
                        inactiveTrackColor = StudioCard
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slide_duration_slider")
                )
                Text("${"%.1f".format(slide.durationSec)}s", style = MaterialTheme.typography.labelMedium, color = AmberHighlight)
                OutlinedButton(
                    onClick = { viewModel.toggleSlotStyleLock(idx) },
                    border = BorderStroke(1.dp, if (slide.isStyleLocked) AmberHighlight else StudioBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("panel_lock_style_button")
                ) {
                    Icon(
                        imageVector = if (slide.isStyleLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = "Kunci gaya",
                        tint = if (slide.isStyleLocked) AmberHighlight else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        SectionLabel("15 Template Video Pendek 9:16 (Slot Otomatis)")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TikTokTemplatesCatalog.TIKTOK_TEMPLATES, key = { it.id }) { tpl ->
                Surface(
                    onClick = { viewModel.openTikTokTemplateInEditor(tpl) },
                    shape = RoundedCornerShape(12.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier
                        .width(156.dp)
                        .heightIn(min = 66.dp)
                        .testTag("drawer_tiktok_${tpl.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = tpl.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tpl.badgeTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("20 Tema Visual Instan")
            TextButton(
                onClick = onPickPhotos,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("panel_add_photo_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = CyanSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tambah Foto", color = CyanSecondary)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(Catalogs.VISUAL_THEMES, key = { it.id }) { theme ->
                val selected = theme.id == activeThemeId
                Surface(
                    onClick = { viewModel.applyTheme(theme) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) StudioCardElevated else StudioCard,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) CoralPrimary else StudioBorder
                    ),
                    modifier = Modifier
                        .width(146.dp)
                        .heightIn(min = 84.dp)
                        .testTag("theme_card_${theme.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(theme.primaryColorHex), Color(theme.secondaryColorHex))
                                    )
                                )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = theme.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = theme.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel
) {
    val slide = uiState.selectedSlide ?: return
    val text = slide.textOverlay

    val colorSwatches = listOf(
        0xFFFFFFFFL, 0xFFFF4D6DL, 0xFF2EE6D6L, 0xFFFFB703L,
        0xFF9D4EDDL, 0xFF00F5D4L, 0xFFFFAFCCL, 0xFF11131AL
    )
    val strokeSwatches = listOf(
        0xFF0A0B0FL, 0xFFFFFFFFL, 0xFFFF4D6DL, 0xFF2EE6D6L, 0xFFFFB703L, 0xFF9D4EDDL
    )
    val fontPresets = listOf(
        "Bold Condensed" to OverlayFont.BEBAS_NEUE,
        "Clean Sans" to OverlayFont.PLUS_JAKARTA,
        "Handwriting" to OverlayFont.PACIFICO,
        "Typewriter" to OverlayFont.JETBRAINS_MONO
    )
    val quickAnimations = listOf(
        "Pop" to TextAnimationType.ZOOM_POP,
        "Slam / Zoom" to TextAnimationType.BOUNCE_IN,
        "Slide" to TextAnimationType.SLIDE_LEFT,
        "Glitch / Shake" to TextAnimationType.GLITCH_PULSE,
        "Typewriter" to TextAnimationType.TYPEWRITER
    )
    val hasPillBg = text.badgeStyle != TextBadgeStyle.NONE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Text fields keyed cleanly per slot for instant 1-tap edit
        key(slide.id) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = text.title,
                    onValueChange = { v -> viewModel.updateTextOverlay { it.copy(title = v) } },
                    label = { Text("Teks Hook / Judul") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("text_title_input")
                )
                OutlinedTextField(
                    value = text.subtitle,
                    onValueChange = { v -> viewModel.updateTextOverlay { it.copy(subtitle = v) } },
                    label = { Text("Caption / Subjudul") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanSecondary,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("text_subtitle_input")
                )
            }
        }

        // Safe-Zone Guide & Quick Background Pill + Shadow toggles
        Surface(
            color = StudioCard,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridOn,
                        contentDescription = null,
                        tint = if (uiState.showSafeZoneGuide) CyanSecondary else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text("Panduan Area Aman Video", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        Text("Hindari tombol di sisi kanan & bawah", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = TextSecondary)
                    }
                }
                Switch(
                    checked = uiState.showSafeZoneGuide,
                    onCheckedChange = { viewModel.toggleSafeZoneGuide() },
                    modifier = Modifier.testTag("text_safe_zone_switch")
                )
            }
        }

        SectionLabel("Preset Font")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(fontPresets) { (presetLabel, font) ->
                val selected = text.font == font
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTextOverlay { it.copy(font = font) } },
                    label = { Text(presetLabel) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("font_preset_${font.name.lowercase()}")
                )
            }
        }

        SectionLabel("Semua Font (${OverlayFont.entries.size})")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(OverlayFont.entries) { font ->
                val selected = text.font == font
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTextOverlay { it.copy(font = font) } },
                    label = { Text(font.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        SectionLabel("Animasi Masuk / Keluar")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(quickAnimations) { (presetLabel, anim) ->
                val selected = text.animation == anim ||
                    (anim == TextAnimationType.SLIDE_LEFT && text.animation == TextAnimationType.SLIDE_RIGHT)
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTextOverlay { it.copy(animation = anim) } },
                    label = { Text(presetLabel) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("text_anim_quick_${anim.name.lowercase()}")
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(TextAnimationType.entries) { anim ->
                val selected = text.animation == anim
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTextOverlay { it.copy(animation = anim) } },
                    label = { Text(anim.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Ukuran", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.width(62.dp))
            Slider(
                value = text.fontSizeSp,
                onValueChange = { s -> viewModel.updateTextOverlay { it.copy(fontSizeSp = s) } },
                valueRange = 16f..52f,
                modifier = Modifier
                    .weight(1f)
                    .testTag("text_size_slider")
            )
            Text("${text.fontSizeSp.toInt()}", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Outline", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.width(62.dp))
            Slider(
                value = text.strokeWidthDp,
                onValueChange = { st -> viewModel.updateTextOverlay { it.copy(strokeWidthDp = st) } },
                valueRange = 0f..8f,
                colors = SliderDefaults.colors(
                    thumbColor = AmberHighlight,
                    activeTrackColor = AmberHighlight
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("text_stroke_slider")
            )
            Text(
                text = if (text.strokeWidthDp <= 0.1f) "Off" else "${"%.1f".format(text.strokeWidthDp)}",
                style = MaterialTheme.typography.labelLarge,
                color = AmberHighlight
            )
        }

        // Background Pill + Shadow quick toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = hasPillBg,
                onClick = {
                    viewModel.updateTextOverlay {
                        it.copy(
                            badgeStyle = if (hasPillBg) TextBadgeStyle.NONE else TextBadgeStyle.SOLID_PILL
                        )
                    }
                },
                leadingIcon = if (hasPillBg) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null,
                label = { Text("Background Pill") },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("text_bg_pill_toggle")
            )
            FilterChip(
                selected = text.shadowEnabled,
                onClick = { viewModel.updateTextOverlay { it.copy(shadowEnabled = !it.shadowEnabled) } },
                leadingIcon = if (text.shadowEnabled) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null,
                label = { Text("Shadow") },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("text_shadow_toggle")
            )
        }

        SectionLabel("Gaya Badge & Pill (10)")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(TextBadgeStyle.entries) { style ->
                val selected = text.badgeStyle == style
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTextOverlay { it.copy(badgeStyle = style) } },
                    label = { Text(style.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        SectionLabel("Warna Teks")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(colorSwatches) { hex ->
                val selected = text.colorHex == hex
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (selected) 3.dp else 1.dp, if (selected) CoralPrimary else StudioBorder, CircleShape)
                        .clickable { viewModel.updateTextOverlay { it.copy(colorHex = hex) } }
                )
            }
        }

        SectionLabel("Warna Outline & Pill")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(strokeSwatches) { hex ->
                val selected = text.strokeColorHex == hex
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (selected) 3.dp else 1.dp, if (selected) AmberHighlight else StudioBorder, CircleShape)
                        .clickable {
                            viewModel.updateTextOverlay { it.copy(strokeColorHex = hex, accentColorHex = hex) }
                        }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextAlignment.entries.forEach { align ->
                    val selected = text.alignment == align
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateTextOverlay { it.copy(alignment = align) } },
                        label = { Text(align.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            TextButton(
                onClick = { viewModel.applyTextStyleToAll() },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("apply_text_style_all_button")
            ) {
                Text("Terapkan ke Semua", color = CyanSecondary)
            }
        }

        SectionLabel("Posisi Teks (10)")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(TextPosition.entries) { pos ->
                val selected = text.position == pos
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTextOverlay { it.copy(position = pos) } },
                    label = { Text(pos.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
private fun EffectsOnlyToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel
) {
    val slide = uiState.selectedSlide ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("Overlay Atmosferik (4)")
            TextButton(
                onClick = { viewModel.applyVisualEffectsToAll() },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Terapkan ke Semua", color = CyanSecondary)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(AtmosphericOverlay.entries) { overlay ->
                val active = slide.overlays.contains(overlay)
                FilterChip(
                    selected = active,
                    onClick = { viewModel.toggleAtmosphericOverlay(overlay) },
                    label = { Text(overlay.label) },
                    leadingIcon = if (active) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("overlay_${overlay.name.lowercase()}")
                )
            }
        }

        SectionLabel("Gerakan Ken Burns (10)")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(KenBurnsType.entries) { kb ->
                FilterChip(
                    selected = slide.kenBurns == kb,
                    onClick = { viewModel.setKenBurns(kb) },
                    label = { Text(kb.label) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("kenburns_${kb.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun FilterToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel
) {
    val slide = uiState.selectedSlide ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("10 Filter Warna")
            TextButton(
                onClick = { viewModel.applyFilterToAll() },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("apply_filter_all_button")
            ) {
                Text("Terapkan ke Semua", color = CyanSecondary)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ColorFilterType.entries) { filter ->
                val selected = slide.filter == filter
                val swatchColors = filterPreviewColors(filter)
                Surface(
                    onClick = { viewModel.setFilter(filter) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) CoralContainer else StudioCard,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CoralPrimary else StudioBorder),
                    modifier = Modifier
                        .width(106.dp)
                        .heightIn(min = 76.dp)
                        .testTag("filter_${filter.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.horizontalGradient(swatchColors))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) CoralPrimary else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun filterPreviewColors(filter: ColorFilterType): List<Color> = when (filter) {
    ColorFilterType.NORMAL -> listOf(Color(0xFF4CC9F0), Color(0xFFFF4D6D))
    ColorFilterType.WARM_GOLDEN -> listOf(Color(0xFFFF9F1C), Color(0xFFFFBF69))
    ColorFilterType.COOL_CYBER -> listOf(Color(0xFF00B4D8), Color(0xFF90E0EF))
    ColorFilterType.NOIR_BW -> listOf(Color(0xFF1F222A), Color(0xFFDADCE2))
    ColorFilterType.VINTAGE_SEPIA -> listOf(Color(0xFF7F5539), Color(0xFFDDB892))
    ColorFilterType.PASTEL_DREAM -> listOf(Color(0xFFFFAFCC), Color(0xFFA2D2FF))
    ColorFilterType.VIVID_POP -> listOf(Color(0xFFFF006E), Color(0xFFFFBE0B))
    ColorFilterType.TEAL_ORANGE -> listOf(Color(0xFF008080), Color(0xFFFF7B00))
    ColorFilterType.FADED_FILM -> listOf(Color(0xFF6B705C), Color(0xFFB7B7A4))
    ColorFilterType.DRAMATIC_CONTRAST -> listOf(Color(0xFF11131A), Color(0xFFFF4D6D))
}

@Composable
private fun TransitionToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel
) {
    val idx = uiState.selectedSlideIndex
    val slide = uiState.selectedSlide ?: return
    val hasNext = idx < uiState.project.slides.lastIndex
    val quickTransitions = listOf(
        "Flash Putih" to TransitionType.FLASH_WHITE,
        "Flash Hitam" to TransitionType.FADE_BLACK,
        "Zoom Punch" to TransitionType.ZOOM_IN,
        "Slide" to TransitionType.SLIDE_LEFT,
        "Wipe" to TransitionType.WIPE_LEFT,
        "Blur Dissolve" to TransitionType.BLUR_DISSOLVE
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(
                if (hasNext) "Transisi Cepat (Slot ${idx + 1} → ${idx + 2})"
                else "Transisi (Pilih Slot Sebelum Terakhir)"
            )
            TextButton(
                onClick = { viewModel.applyTransitionToAll(slide.transitionToNext, slide.transitionDurationSec) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("apply_transition_all_button")
            ) {
                Text("Terapkan ke Semua", color = CyanSecondary)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(quickTransitions) { (label, tr) ->
                val selected = slide.transitionToNext == tr
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTransition(idx, tr, slide.transitionDurationSec) },
                    label = { Text(label) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quick_transition_${tr.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Durasi", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Slider(
                value = slide.transitionDurationSec,
                onValueChange = { dur -> viewModel.updateTransition(idx, slide.transitionToNext, dur) },
                valueRange = 0.2f..1.5f,
                colors = SliderDefaults.colors(
                    thumbColor = CyanSecondary,
                    activeTrackColor = CyanSecondary
                ),
                modifier = Modifier.weight(1f)
            )
            Text("${"%.1f".format(slide.transitionDurationSec)} dtk", style = MaterialTheme.typography.labelLarge, color = CyanSecondary)
        }

        SectionLabel("Semua 20 Transisi")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(TransitionType.entries) { tr ->
                val selected = slide.transitionToNext == tr
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateTransition(idx, tr, slide.transitionDurationSec) },
                    label = { Text(tr.label) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("panel_transition_${tr.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun StickerToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel
) {
    val slide = uiState.selectedSlide ?: return
    val stickers = slide.stickers
    var selectedStickerId by remember(slide.id) { mutableStateOf(stickers.lastOrNull()?.id) }
    val activeSticker = stickers.find { it.id == selectedStickerId } ?: stickers.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("Pilih Stiker & Badge Video")
            if (stickers.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.applyStickersToAll() },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("apply_stickers_all_button")
                ) {
                    Text("Terapkan ke Semua", color = CyanSecondary)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Catalogs.STICKER_PRESETS, key = { it.label }) { preset ->
                Surface(
                    onClick = {
                        viewModel.addSticker(preset)
                        selectedStickerId = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("sticker_preset_${preset.label.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (preset.isTagBadge) {
                            Surface(
                                color = Color(preset.badgeColorHex),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = preset.symbol,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Text(text = preset.symbol, fontSize = 20.sp)
                        }
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        if (stickers.isNotEmpty()) {
            SectionLabel("Stiker di Slot Ini (${stickers.size})")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(stickers, key = { it.id }) { st ->
                    val selected = activeSticker?.id == st.id
                    InputChip(
                        selected = selected,
                        onClick = { selectedStickerId = st.id },
                        label = { Text("${st.symbol} ${st.label}") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus stiker ${st.label}",
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(16.dp)
                                    .clickable { viewModel.removeSticker(st.id) }
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            if (activeSticker != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Ukuran", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(54.dp))
                    Slider(
                        value = activeSticker.scale,
                        onValueChange = { s -> viewModel.updateSticker(activeSticker.id) { it.copy(scale = s) } },
                        valueRange = 0.5f..2.2f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${"%.1f".format(activeSticker.scale)}x", style = MaterialTheme.typography.labelMedium, color = AmberHighlight)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Posisi X", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(54.dp))
                    Slider(
                        value = activeSticker.normX,
                        onValueChange = { x -> viewModel.updateSticker(activeSticker.id) { it.copy(normX = x) } },
                        valueRange = 0.1f..0.9f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${(activeSticker.normX * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Posisi Y", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(54.dp))
                    Slider(
                        value = activeSticker.normY,
                        onValueChange = { y -> viewModel.updateSticker(activeSticker.id) { it.copy(normY = y) } },
                        valueRange = 0.1f..0.9f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${(activeSticker.normY * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
            }
        } else {
            Text(
                text = "Tap stiker di atas untuk menempelkannya ke pratinjau video.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MusicToolPanel(
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    onPickMusicFile: () -> Unit
) {
    val project = uiState.project
    val beats = project.beatMarkersSec
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Beat / Tempo Sync Card
        Surface(
            color = StudioCardElevated,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = AmberHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Sinkronisasi Beat / Tempo",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "${beats.size} ketukan",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberHighlight
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.tapBeat()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberHighlight,
                            contentColor = Color(0xFF1A1200)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tap_beat_button")
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tap Beat", maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    FilledTonalButton(
                        onClick = { viewModel.autoSplitToBeats() },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CyanContainer,
                            contentColor = CyanSecondary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.15f)
                            .heightIn(min = 48.dp)
                            .testTag("auto_split_beat_button")
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Auto-Split Beat", maxLines = 1, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    OutlinedButton(
                        onClick = { viewModel.clearBeats() },
                        enabled = beats.isNotEmpty(),
                        border = BorderStroke(1.dp, if (beats.isNotEmpty()) ErrorRed else StudioBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clear_beats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Hapus Beat",
                            tint = if (beats.isNotEmpty()) ErrorRed else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (beats.isNotEmpty()) {
                    Text(
                        text = "Penanda: ${beats.take(10).joinToString(" • ") { "${"%.1f".format(it)}s" }}${if (beats.size > 10) " …" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Ketuk Tap Beat sambil memutar musik, lalu Auto-Split untuk memotong durasi slot mengikuti irama.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onPickMusicFile,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = CyanContainer,
                    contentColor = CyanSecondary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pick_local_music_button")
            ) {
                Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pilih MP3/WAV/M4A HP", maxLines = 1)
            }

            OutlinedButton(
                onClick = { viewModel.selectMusic(MusicSelection.None) },
                border = BorderStroke(
                    1.dp,
                    if (project.musicSelection is MusicSelection.None) CoralPrimary else StudioBorder
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("mute_music_button")
            ) {
                Icon(Icons.Rounded.VolumeOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Hening", color = TextPrimary)
            }
        }

        if (project.musicSelection is MusicSelection.LocalFile) {
            Surface(
                color = CyanContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyanSecondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = CyanSecondary)
                    Text(
                        text = "Musik HP: ${project.musicSelection.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            Slider(
                value = project.musicVolume,
                onValueChange = { viewModel.setMusicVolume(it) },
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = project.musicFadeInOut,
                onClick = { viewModel.toggleMusicFade() },
                label = { Text("Fade") },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }

        SectionLabel("10 Musik Demo Synth Ambient (Offline)")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Catalogs.BUILT_IN_MUSIC_TRACKS, key = { it.id }) { track ->
                val selected = (project.musicSelection as? MusicSelection.BuiltIn)?.trackId == track.id
                Surface(
                    onClick = { viewModel.selectMusic(MusicSelection.BuiltIn(track.id)) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) StudioCardElevated else StudioCard,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) Color(track.accentColorHex) else StudioBorder
                    ),
                    modifier = Modifier
                        .width(156.dp)
                        .heightIn(min = 70.dp)
                        .testTag("music_track_${track.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(track.accentColorHex))
                            )
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${track.mood} • ${track.bpm} BPM",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary
    )
}
