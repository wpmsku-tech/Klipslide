package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.example.engine.SlideshowRenderer
import com.example.model.*
import com.example.ui.EditorUiState
import com.example.ui.EditorViewModel
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun TopStudioHeader(
    projectName: String,
    aspectRatioLabel: String,
    onBackClick: () -> Unit,
    onRenameClick: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StudioObsidian,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top-left: Back to Home
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .background(StudioCard, CircleShape)
                    .border(1.dp, StudioBorder, CircleShape)
                    .testTag("back_to_home_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali ke halaman depan",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Center: Project title + aspect badge
            Surface(
                onClick = onRenameClick,
                shape = RoundedCornerShape(24.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("project_name_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = projectName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = StudioCardElevated,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = aspectRatioLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Ubah nama proyek",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Top-right: Prominent Ekspor CTA
            Button(
                onClick = onExportClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralPrimary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("export_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FileUpload,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "Ekspor",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun PreviewStage(
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val project = uiState.project
    val bitmapRev = uiState.bitmapRevision

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large center-top 9:16 video preview canvas
        Box(
            modifier = Modifier
                .weight(1f, fill = true)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val ratio = project.aspectRatio.ratio
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(ratio, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF050608))
                    .border(1.5.dp, StudioBorder, RoundedCornerShape(16.dp))
                    .clickable { viewModel.togglePlayPause() }
                    .testTag("preview_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_EXPRESSION")
                    bitmapRev
                    val w = size.width.toInt().coerceAtLeast(1)
                    val h = size.height.toInt().coerceAtLeast(1)
                    drawIntoCanvas { composeCanvas ->
                        SlideshowRenderer.renderFrame(
                            context = context,
                            canvas = composeCanvas.nativeCanvas,
                            width = w,
                            height = h,
                            project = project,
                            timeSec = uiState.currentTimeSec,
                            bitmapProvider = { src, localSec -> viewModel.getBitmapForPreview(src, localSec) },
                            typefaceCache = viewModel.typefaceCache
                        )
                    }
                }

                // Video Safe-Zone Guide overlay (UI-only, never burned into export)
                if (uiState.showSafeZoneGuide) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("safe_zone_overlay")
                    ) {
                        val w = size.width
                        val h = size.height
                        val rightDangerLeft = w * 0.80f
                        val bottomDangerTop = h * 0.77f
                        // Right-side social action buttons exclusion zone
                        drawRect(
                            color = Color(0x42FF4D6D),
                            topLeft = Offset(rightDangerLeft, h * 0.24f),
                            size = Size(w - rightDangerLeft, bottomDangerTop - h * 0.24f)
                        )
                        // Bottom caption/control exclusion zone
                        drawRect(
                            color = Color(0x42FF4D6D),
                            topLeft = Offset(0f, bottomDangerTop),
                            size = Size(w, h - bottomDangerTop)
                        )
                        // Dashed safe text box
                        val safeLeft = w * 0.05f
                        val safeTop = h * 0.10f
                        val safeRight = rightDangerLeft - w * 0.02f
                        val safeBottom = bottomDangerTop - h * 0.02f
                        drawRect(
                            color = Color(0xCC2EE6D6),
                            topLeft = Offset(safeLeft, safeTop),
                            size = Size((safeRight - safeLeft).coerceAtLeast(1f), (safeBottom - safeTop).coerceAtLeast(1f)),
                            style = Stroke(
                                width = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 9f), 0f)
                            )
                        )
                    }

                    Surface(
                        color = Color(0xCC0A0B0F),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanSecondary),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 10.dp, bottom = 10.dp)
                    ) {
                        Text(
                            text = "Area Aman: hindari zona merah kanan & bawah",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                            color = CyanSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // 1-Tap Text Edit Target positioned over current slot's text overlay
                val activeSlide = uiState.selectedSlide
                if (activeSlide != null) {
                    val hasText = activeSlide.textOverlay.title.isNotBlank() || activeSlide.textOverlay.subtitle.isNotBlank()
                    val pos = activeSlide.textOverlay.position
                    val targetW = 148.dp
                    val targetH = 52.dp
                    val boxW = maxWidth
                    val boxH = maxHeight
                    val rawX = (boxW * pos.normX) - (targetW / 2)
                    val rawY = (boxH * pos.normY) - (targetH / 2)
                    val clampedX = rawX.coerceIn(6.dp, (boxW - targetW - 6.dp).coerceAtLeast(6.dp))
                    val clampedY = rawY.coerceIn(38.dp, (boxH - targetH - 10.dp).coerceAtLeast(38.dp))

                    Box(
                        modifier = Modifier
                            .offset(x = clampedX, y = clampedY)
                            .size(width = targetW, height = targetH)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (uiState.activeTab == EditorTab.TEKS) {
                                    Modifier.border(1.5.dp, CyanSecondary.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { viewModel.openTextTab() }
                            .testTag("preview_tap_text_target")
                    ) {
                        if (hasText && !uiState.isPlaying) {
                            Surface(
                                color = Color(0x880A0B0F),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(2.dp)
                            ) {
                                Text(
                                    text = "Tap Teks",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = CyanSecondary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                // Subtle pause/play pill indicator when paused
                if (!uiState.isPlaying) {
                    Surface(
                        color = Color(0x880A0B0F),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Putar",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                // Current active slot chip in top-left corner of preview
                if (activeSlide != null) {
                    Surface(
                        color = Color(0x990A0B0F),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Slot ${uiState.selectedSlideIndex + 1}/${project.slides.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Safe-zone guide toggle chip in top-right corner of preview
                Surface(
                    onClick = { viewModel.toggleSafeZoneGuide() },
                    color = if (uiState.showSafeZoneGuide) CyanContainer else Color(0x990A0B0F),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (uiState.showSafeZoneGuide) CyanSecondary else Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_safe_zone_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridOn,
                            contentDescription = "Panduan area aman video",
                            tint = if (uiState.showSafeZoneGuide) CyanSecondary else TextPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Area Aman",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                            color = if (uiState.showSafeZoneGuide) CyanSecondary else TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Compact Playback + Beat-Marked Scrubbing Bar + Ratio Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { viewModel.togglePlayPause() },
                modifier = Modifier.testTag("play_pause_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CoralPrimary)
                ) {
                    Icon(
                        imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Putar atau jeda",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Text(
                text = "${formatTime(uiState.currentTimeSec)} / ${formatTime(uiState.totalDurationSec)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val totalDur = uiState.totalDurationSec.coerceAtLeast(0.1f)
                val beats = project.beatMarkersSec
                if (beats.isNotEmpty()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        beats.forEach { beatSec ->
                            val frac = (beatSec / totalDur).coerceIn(0f, 1f)
                            val bx = size.width * frac
                            drawLine(
                                color = AmberHighlight,
                                start = Offset(bx, 2f),
                                end = Offset(bx, size.height - 2f),
                                strokeWidth = 3f
                            )
                            drawCircle(
                                color = AmberHighlight,
                                radius = 4f,
                                center = Offset(bx, 4f)
                            )
                        }
                    }
                }
                Slider(
                    value = uiState.currentTimeSec.coerceIn(0f, totalDur),
                    onValueChange = { viewModel.seekTo(it) },
                    valueRange = 0f..totalDur,
                    colors = SliderDefaults.colors(
                        thumbColor = CoralPrimary,
                        activeTrackColor = CoralPrimary,
                        inactiveTrackColor = StudioCardElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scrub_slider")
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AspectRatioOption.entries.forEach { option ->
                    val selected = project.aspectRatio == option
                    Surface(
                        onClick = { viewModel.setAspectRatio(option) },
                        shape = RoundedCornerShape(7.dp),
                        color = if (selected) CyanContainer else StudioCard,
                        border = BorderStroke(
                            1.dp,
                            if (selected) CyanSecondary else StudioBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ratio_${option.name.lowercase()}")
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = if (selected) CyanSecondary else TextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineStrip(
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    onAddPhotosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slides = uiState.project.slides
    val selectedIdx = uiState.selectedSlideIndex
    val selectedSlide = uiState.selectedSlide

    Surface(
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioBorder.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            // Compact slot & timeline actions row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onAddPhotosClick,
                        modifier = Modifier.testTag("timeline_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Tambah foto dari galeri",
                            tint = CyanSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.openSlotEditor(selectedIdx) },
                        modifier = Modifier.testTag("timeline_crop_slot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Crop,
                            contentDescription = "Ganti atau crop slot",
                            tint = CoralPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleSlotStyleLock(selectedIdx) },
                        modifier = Modifier.testTag("timeline_lock_slot_button")
                    ) {
                        Icon(
                            imageVector = if (selectedSlide?.isStyleLocked == true) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "Kunci gaya slot",
                            tint = if (selectedSlide?.isStyleLocked == true) AmberHighlight else TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.duplicateSelectedSlide() },
                        modifier = Modifier.testTag("timeline_duplicate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Duplikat slide",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.deleteSelectedSlide() },
                        enabled = slides.size > 1,
                        modifier = Modifier.testTag("timeline_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus slide",
                            tint = if (slides.size > 1) ErrorRed else TextMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.moveSlide(selectedIdx, selectedIdx - 1) },
                        enabled = selectedIdx > 0,
                        modifier = Modifier.testTag("timeline_move_left_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Geser kiri",
                            tint = if (selectedIdx > 0) TextPrimary else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.moveSlide(selectedIdx, selectedIdx + 1) },
                        enabled = selectedIdx < slides.lastIndex,
                        modifier = Modifier.testTag("timeline_move_right_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Geser kanan",
                            tint = if (selectedIdx < slides.lastIndex) TextPrimary else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TextButton(
                        onClick = { viewModel.matchAllSlideDurations() },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("match_duration_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = AmberHighlight,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "Samakan",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberHighlight
                        )
                    }
                }
            }

            val beatMarkers = uiState.project.beatMarkersSec
            val timelineSlots = remember(slides) { SlideshowRenderer.buildTimeline(slides).first }

            if (beatMarkers.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = AmberHighlight.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "♪ Beat ${beatMarkers.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = AmberHighlight,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    val totalDur = uiState.totalDurationSec.coerceAtLeast(0.1f)
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(StudioCard)
                            .pointerInput(totalDur) {
                                detectTapGestures { offset ->
                                    val target = (offset.x / size.width.toFloat()).coerceIn(0f, 1f) * totalDur
                                    viewModel.seekTo(target)
                                }
                            }
                            .testTag("beat_timeline_track")
                    ) {
                        val playX = (uiState.currentTimeSec / totalDur).coerceIn(0f, 1f) * size.width
                        beatMarkers.forEach { beat ->
                            val bx = (beat / totalDur).coerceIn(0f, 1f) * size.width
                            drawLine(
                                color = AmberHighlight,
                                start = Offset(bx, 1f),
                                end = Offset(bx, size.height - 1f),
                                strokeWidth = 3.5f
                            )
                            drawCircle(
                                color = AmberHighlight,
                                radius = 4f,
                                center = Offset(bx, size.height * 0.5f)
                            )
                        }
                        drawLine(
                            color = CoralPrimary,
                            start = Offset(playX, 0f),
                            end = Offset(playX, size.height),
                            strokeWidth = 2.5f
                        )
                    }
                }
            }

            // Horizontal slot timeline (tap to select, tap selected to crop/replace, swipe to scroll)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("timeline_slot_row")
            ) {
                itemsIndexed(slides, key = { _, item -> item.id }) { index, slide ->
                    val slotRange = timelineSlots.getOrNull(index)
                    val hasBeatInSlot = slotRange != null && beatMarkers.any { it >= slotRange.startSec && it < slotRange.endSec }
                    val isSelected = index == selectedIdx
                    var dragOffsetX by remember(slide.id) { mutableFloatStateOf(0f) }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                                .size(width = 64.dp, height = 74.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioCard)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) CoralPrimary else StudioBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (isSelected) {
                                        viewModel.openSlotEditor(index)
                                    } else {
                                        viewModel.selectSlide(index)
                                    }
                                }
                                .pointerInput(index, slides.size) {
                                    detectDragGesturesAfterLongPress(
                                        onDragEnd = { dragOffsetX = 0f },
                                        onDragCancel = { dragOffsetX = 0f },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffsetX += dragAmount.x
                                            if (dragOffsetX > 65f && index < slides.lastIndex) {
                                                viewModel.moveSlide(index, index + 1)
                                                dragOffsetX = 0f
                                            } else if (dragOffsetX < -65f && index > 0) {
                                                viewModel.moveSlide(index, index - 1)
                                                dragOffsetX = 0f
                                            }
                                        }
                                    )
                                }
                                .testTag("timeline_slide_$index")
                        ) {
                            @Suppress("UNUSED_EXPRESSION")
                            uiState.bitmapRevision
                            val bmp = viewModel.getBitmapForPreview(slide.source, 0f)
                            if (bmp != null && !bmp.isRecycled) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = slide.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x22000000), Color(0xBB000000))
                                        )
                                    )
                            )
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                                    .background(
                                        if (isSelected) CoralPrimary else Color(0x99000000),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                            if (hasBeatInSlot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 4.dp, end = if (slide.isStyleLocked || (slide.source is SlideSource.UserUri && slide.source.isVideo)) 20.dp else 4.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AmberHighlight)
                                )
                            }
                            if (slide.isStyleLocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Gaya terkunci",
                                    tint = AmberHighlight,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(13.dp)
                                )
                            } else if (slide.source is SlideSource.UserUri && slide.source.isVideo) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = "Slot video",
                                    tint = CyanSecondary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(13.dp)
                                )
                            }
                            Text(
                                text = slide.slotRole.ifBlank { slide.label },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 4.dp, end = 24.dp, bottom = 3.dp)
                            )
                            Text(
                                text = "${"%.1f".format(slide.durationSec)}s",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = if (isSelected) AmberHighlight else TextPrimary,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                            )
                        }

                        // Transition connector between slots
                        if (index < slides.lastIndex) {
                            IconButton(
                                onClick = { viewModel.openTransitionPicker(index) },
                                modifier = Modifier.testTag("transition_connector_$index")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(StudioCardElevated)
                                        .border(1.dp, StudioBorder, RoundedCornerShape(7.dp))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = "Transisi slide ${index + 1}",
                                        tint = CyanSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Trailing quick "+" card
                item {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onAddPhotosClick,
                        shape = RoundedCornerShape(10.dp),
                        color = StudioCard,
                        border = BorderStroke(1.dp, CyanSecondary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(width = 58.dp, height = 74.dp)
                            .testTag("timeline_plus_tile")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah foto",
                                tint = CyanSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Tambah",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = CyanSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(seconds: Float): String {
    val totalTenths = (seconds.coerceAtLeast(0f) * 10f).toInt()
    val mins = totalTenths / 600
    val secs = (totalTenths % 600) / 10
    val tenths = totalTenths % 10
    return "%02d:%02d.%d".format(mins, secs, tenths)
}
