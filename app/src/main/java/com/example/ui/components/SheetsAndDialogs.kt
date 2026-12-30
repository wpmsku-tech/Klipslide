package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Catalogs
import com.example.engine.SlideshowRenderer
import com.example.model.*
import com.example.ui.EditorUiState
import com.example.ui.EditorViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatePickerBottomSheet(
    onDismiss: () -> Unit,
    onSelectTemplate: (ProjectTemplate) -> Unit
) {
    val categories = remember {
        listOf("Semua") + Catalogs.PROJECT_TEMPLATES.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("Semua") }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Semua") Catalogs.PROJECT_TEMPLATES
        else Catalogs.PROJECT_TEMPLATES.filter { it.category == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StudioPanel,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "20 Template Siap Pakai",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Pilih gaya proyek lengkap dengan rasio, tema, transisi, dan musik bawaan.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { tpl ->
                    val theme = Catalogs.VISUAL_THEMES.find { it.id == tpl.themeId }
                    Surface(
                        onClick = { onSelectTemplate(tpl) },
                        shape = RoundedCornerShape(14.dp),
                        color = StudioCard,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 112.dp)
                            .testTag("template_item_${tpl.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 38.dp, height = 12.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color(theme?.primaryColorHex ?: 0xFFFF4D6D),
                                                    Color(theme?.secondaryColorHex ?: 0xFF2EE6D6)
                                                )
                                            )
                                        )
                                )
                                Surface(
                                    color = CyanContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = tpl.aspectRatio.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tpl.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tpl.category} • ${theme?.name ?: ""}",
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransitionPickerBottomSheet(
    slideIndex: Int,
    slide: SlideItem,
    onDismiss: () -> Unit,
    onUpdateTransition: (TransitionType, Float) -> Unit,
    onApplyAll: (TransitionType, Float) -> Unit
) {
    var selectedTransition by remember(slideIndex, slide.id) { mutableStateOf(slide.transitionToNext) }
    var duration by remember(slideIndex, slide.id) { mutableFloatStateOf(slide.transitionDurationSec) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StudioPanel,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "20 Transisi (Slide ${slideIndex + 1} → ${slideIndex + 2})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${"%.2f".format(duration)} dtk",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Durasi (0.2s–1.5s)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Slider(
                    value = duration,
                    onValueChange = {
                        duration = it
                        onUpdateTransition(selectedTransition, it)
                    },
                    valueRange = 0.2f..1.5f,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(TransitionType.entries) { tr ->
                    val selected = tr == selectedTransition
                    Surface(
                        onClick = {
                            selectedTransition = tr
                            onUpdateTransition(tr, duration)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) CoralContainer else StudioCard,
                        border = BorderStroke(1.dp, if (selected) CoralPrimary else StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("transition_item_${tr.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tr.label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (selected) CoralPrimary else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onApplyAll(selectedTransition, duration)
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, CyanSecondary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Terapkan ke Semua", color = CyanSecondary)
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Selesai")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportBottomSheet(
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var is1080p by remember(uiState.generalSettings.defaultIs1080p) {
        mutableStateOf(uiState.generalSettings.defaultIs1080p)
    }
    val exportState = uiState.exportState

    ModalBottomSheet(
        onDismissRequest = {
            if (exportState !is ExportState.Exporting) onDismiss()
        },
        containerColor = StudioPanel,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Export Video Offline (MP4)",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Dirender 100% langsung di perangkat Android (30 FPS + Audio) tanpa mengunggah ke server.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            when (exportState) {
                ExportState.Idle -> {
                    val (w720, h720) = uiState.project.aspectRatio.resolutionFor(false)
                    val (w1080, h1080) = uiState.project.aspectRatio.resolutionFor(true)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ResolutionOptionCard(
                            title = "HD 720p",
                            subtitle = "${w720}×${h720} • Cepat & Hemat RAM",
                            selected = !is1080p,
                            onClick = { is1080p = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_720p_option")
                        )
                        ResolutionOptionCard(
                            title = "Full HD 1080p",
                            subtitle = "${w1080}×${h1080} • Tajam Maksimal",
                            selected = is1080p,
                            onClick = { is1080p = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_1080p_option")
                        )
                    }

                    Button(
                        onClick = { viewModel.startExport(is1080p) },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("start_export_button")
                    ) {
                        Icon(Icons.Rounded.MovieCreation, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Mulai Render Video MP4", style = MaterialTheme.typography.titleSmall)
                    }
                }

                is ExportState.Exporting -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(exportState.statusText, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text("${(exportState.progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = CyanSecondary)
                        }
                        LinearProgressIndicator(
                            progress = { exportState.progress },
                            color = CoralPrimary,
                            trackColor = StudioCardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        OutlinedButton(
                            onClick = { viewModel.cancelExport() },
                            border = BorderStroke(1.dp, ErrorRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cancel_export_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = ErrorRed)
                            Spacer(Modifier.width(6.dp))
                            Text("Batal Render", color = ErrorRed)
                        }
                    }
                }

                is ExportState.Success -> {
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SuccessGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Video Berhasil Disimpan!", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    "${exportState.fileName} • ${exportState.resolutionLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(exportState.uriString), "video/mp4")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            border = BorderStroke(1.dp, CyanSecondary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, tint = CyanSecondary)
                            Spacer(Modifier.width(6.dp))
                            Text("Putar", color = CyanSecondary)
                        }
                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(exportState.uriString))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Video"))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Bagikan")
                        }
                    }
                }

                is ExportState.Error -> {
                    Text(exportState.message, style = MaterialTheme.typography.bodyMedium, color = ErrorRed)
                    Button(
                        onClick = { viewModel.startExport(is1080p) },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ResolutionOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CoralContainer.copy(alpha = 0.7f) else StudioCard,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CoralPrimary else StudioBorder),
        modifier = modifier.heightIn(min = 72.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
fun RenameProjectDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onResetDemo: () -> Unit
) {
    var draftName by remember(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioPanel,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Pengaturan Proyek") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Nama Proyek") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onResetDemo,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = AmberHighlight)
                    Spacer(Modifier.width(6.dp))
                    Text("Muat Ulang 10 Slide Demo", color = AmberHighlight)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftName) },
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotEditBottomSheet(
    slotIndex: Int,
    slide: SlideItem,
    aspectRatio: AspectRatioOption,
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    onReplaceMediaClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val singleSlideProject = remember(slide, aspectRatio) {
        uiState.project.copy(aspectRatio = aspectRatio, slides = listOf(slide))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StudioPanel,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Edit Slot ${slotIndex + 1}" + if (slide.slotRole.isNotBlank()) " • ${slide.slotRole}" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap ganti foto/video, seret pratinjau untuk geser crop, atau kunci gaya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = TextSecondary)
                }
            }

            // Replace Photo/Video Button
            Button(
                onClick = onReplaceMediaClick,
                colors = ButtonDefaults.buttonColors(containerColor = CyanSecondary, contentColor = Color(0xFF04201E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("slot_replace_media_button")
            ) {
                Icon(Icons.Rounded.PermMedia, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ganti Foto / Video Lokal", style = MaterialTheme.typography.titleSmall)
            }

            // Interactive Drag-to-Pan Crop Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(aspectRatio.ratio, matchHeightConstraintsFirst = true)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioObsidian)
                        .border(1.5.dp, CyanSecondary.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .pointerInput(slotIndex, slide.cropZoom, slide.cropPanX, slide.cropPanY) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val nx = (slide.cropPanX + dragAmount.x / (size.width * 0.6f)).coerceIn(-1f, 1f)
                                val ny = (slide.cropPanY + dragAmount.y / (size.height * 0.6f)).coerceIn(-1f, 1f)
                                viewModel.updateSlotCrop(slotIndex, slide.cropZoom, nx, ny)
                            }
                        }
                        .testTag("slot_crop_preview")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        @Suppress("UNUSED_EXPRESSION")
                        uiState.bitmapRevision
                        val w = size.width.toInt().coerceAtLeast(1)
                        val h = size.height.toInt().coerceAtLeast(1)
                        drawIntoCanvas { c ->
                            SlideshowRenderer.renderFrame(
                                context = context,
                                canvas = c.nativeCanvas,
                                width = w,
                                height = h,
                                project = singleSlideProject,
                                timeSec = slide.durationSec * 0.4f,
                                bitmapProvider = { src, localSec -> viewModel.getBitmapForPreview(src, localSec) },
                                typefaceCache = viewModel.typefaceCache
                            )
                        }
                    }
                }
            }

            // Crop / Pan / Zoom Manual Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Crop / Pan / Zoom Manual", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                TextButton(
                    onClick = { viewModel.resetSlotCrop(slotIndex) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Reset Crop", color = CyanSecondary)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Zoom", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(46.dp))
                Slider(
                    value = slide.cropZoom,
                    onValueChange = { viewModel.updateSlotCrop(slotIndex, it, slide.cropPanX, slide.cropPanY) },
                    valueRange = 1.0f..3.0f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_zoom_slider")
                )
                Text("${"%.1f".format(slide.cropZoom)}x", style = MaterialTheme.typography.labelMedium, color = AmberHighlight)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pan X", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(46.dp))
                Slider(
                    value = slide.cropPanX,
                    onValueChange = { viewModel.updateSlotCrop(slotIndex, slide.cropZoom, it, slide.cropPanY) },
                    valueRange = -1.0f..1.0f,
                    modifier = Modifier.weight(1f)
                )
                Text("${(slide.cropPanX * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pan Y", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(46.dp))
                Slider(
                    value = slide.cropPanY,
                    onValueChange = { viewModel.updateSlotCrop(slotIndex, slide.cropZoom, slide.cropPanX, it) },
                    valueRange = -1.0f..1.0f,
                    modifier = Modifier.weight(1f)
                )
                Text("${(slide.cropPanY * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }

            // Duration slider
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Durasi", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(46.dp))
                Slider(
                    value = slide.durationSec.coerceIn(0.5f, 10.0f),
                    onValueChange = { viewModel.setSelectedSlideDuration(it) },
                    valueRange = 0.5f..10.0f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_duration_slider")
                )
                Text("${"%.1f".format(slide.durationSec)}s", style = MaterialTheme.typography.labelMedium, color = AmberHighlight)
            }

            // Kunci Gaya card
            Surface(
                onClick = { viewModel.toggleSlotStyleLock(slotIndex) },
                shape = RoundedCornerShape(12.dp),
                color = if (slide.isStyleLocked) AmberHighlight.copy(alpha = 0.14f) else StudioCard,
                border = BorderStroke(1.dp, if (slide.isStyleLocked) AmberHighlight else StudioBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slot_lock_style_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (slide.isStyleLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = if (slide.isStyleLocked) AmberHighlight else TextSecondary
                        )
                        Column {
                            Text("Kunci Gaya Slot", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                "Melindungi filter, teks, & transisi saat ganti tema.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = slide.isStyleLocked,
                        onCheckedChange = { viewModel.toggleSlotStyleLock(slotIndex) }
                    )
                }
            }
        }
    }
}

