package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.EditorTab
import com.example.ui.components.*
import com.example.ui.theme.StudioObsidian

@Composable
fun KlipSlideEditorScreen(
    viewModel: EditorViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler {
        if (uiState.activeTab != null) {
            viewModel.closeToolPanel()
        } else {
            viewModel.returnToHome()
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.consumeSnackbar()
        }
    }

    // Zero-permission Android Photo Picker (JPG/PNG/WebP)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addUserPhotos(uris)
        }
    }

    var pendingSlotIndex by remember { mutableIntStateOf(0) }
    val slotMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            viewModel.replaceSlotMedia(pendingSlotIndex, uri)
        }
    }

    // Storage Access Framework (SAF) local audio picker (MP3/WAV/M4A)
    val musicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            viewModel.selectLocalMusicUri(uri)
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launchSlotMediaPicker: (Int) -> Unit = { slotIdx ->
        pendingSlotIndex = slotIdx
        slotMediaPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    val launchMusicPicker = {
        musicPickerLauncher.launch(arrayOf("audio/*"))
    }

    Scaffold(
        containerColor = StudioObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopStudioHeader(
                projectName = uiState.project.name,
                aspectRatioLabel = uiState.project.aspectRatio.label,
                onBackClick = { viewModel.returnToHome() },
                onRenameClick = { viewModel.setRenameDialogVisible(true) },
                onExportClick = { viewModel.setExportSheetVisible(true) }
            )
        },
        bottomBar = {
            StudioBottomNav(
                activeTab = uiState.activeTab,
                onSelectTab = { viewModel.selectTab(it) }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(StudioObsidian)
        ) {
            val isWide = maxWidth >= 720.dp
            val drawerHeight = (maxHeight * 0.37f).coerceIn(210.dp, 310.dp)

            if (isWide) {
                // Adaptive tablet / foldable two-pane studio layout
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.weight(1.15f).fillMaxHeight()) {
                        PreviewStage(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                        TimelineStrip(
                            uiState = uiState,
                            viewModel = viewModel,
                            onAddPhotosClick = launchPhotoPicker
                        )
                    }
                    ActiveToolPanel(
                        activeTab = uiState.activeTab ?: EditorTab.TEMPLATE,
                        uiState = uiState,
                        viewModel = viewModel,
                        onPickPhotos = launchPhotoPicker,
                        onPickMusicFile = launchMusicPicker,
                        onOpenTemplateCatalog = { viewModel.setTemplateSheetVisible(true) },
                        onClosePanel = if (uiState.activeTab != null) {
                            { viewModel.closeToolPanel() }
                        } else null,
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                    )
                }
            } else {
                // TikTok / CapCut portrait layout: large preview top-center, horizontal slot timeline below,
                // slide-up tool drawer without fully covering the preview
                Column(modifier = Modifier.fillMaxSize()) {
                    PreviewStage(
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    TimelineStrip(
                        uiState = uiState,
                        viewModel = viewModel,
                        onAddPhotosClick = launchPhotoPicker
                    )
                    AnimatedVisibility(
                        visible = uiState.activeTab != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        val openTab = uiState.activeTab ?: EditorTab.TEMPLATE
                        ActiveToolPanel(
                            activeTab = openTab,
                            uiState = uiState,
                            viewModel = viewModel,
                            onPickPhotos = launchPhotoPicker,
                            onPickMusicFile = launchMusicPicker,
                            onOpenTemplateCatalog = { viewModel.setTemplateSheetVisible(true) },
                            onClosePanel = { viewModel.closeToolPanel() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(drawerHeight)
                        )
                    }
                }
            }
        }
    }

    if (uiState.showTemplateSheet) {
        TemplatePickerBottomSheet(
            onDismiss = { viewModel.setTemplateSheetVisible(false) },
            onSelectTemplate = { viewModel.applyTemplate(it) }
        )
    }

    val transitionIdx = uiState.showTransitionSheetForIndex
    if (transitionIdx != null) {
        val slide = uiState.project.slides.getOrNull(transitionIdx)
        if (slide != null) {
            TransitionPickerBottomSheet(
                slideIndex = transitionIdx,
                slide = slide,
                onDismiss = { viewModel.openTransitionPicker(null) },
                onUpdateTransition = { tr, dur -> viewModel.updateTransition(transitionIdx, tr, dur) },
                onApplyAll = { tr, dur -> viewModel.applyTransitionToAll(tr, dur) }
            )
        }
    }

    if (uiState.showExportSheet) {
        ExportBottomSheet(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { viewModel.setExportSheetVisible(false) }
        )
    }

    if (uiState.showRenameDialog) {
        RenameProjectDialog(
            currentName = uiState.project.name,
            onDismiss = { viewModel.setRenameDialogVisible(false) },
            onConfirm = { viewModel.renameProject(it) },
            onResetDemo = { viewModel.resetToDemoProject() }
        )
    }

    val slotIdx = uiState.showSlotEditorForIndex
    if (slotIdx != null) {
        val slotSlide = uiState.project.slides.getOrNull(slotIdx)
        if (slotSlide != null) {
            SlotEditBottomSheet(
                slotIndex = slotIdx,
                slide = slotSlide,
                aspectRatio = uiState.project.aspectRatio,
                uiState = uiState,
                viewModel = viewModel,
                onReplaceMediaClick = { launchSlotMediaPicker(slotIdx) },
                onDismiss = { viewModel.openSlotEditor(null) }
            )
        }
    }
}
