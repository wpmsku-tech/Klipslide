package com.example.ui

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Catalogs
import com.example.data.TikTokTemplatesCatalog
import com.example.model.*
import com.example.ui.theme.*
import java.util.Date
import kotlin.math.abs

@Composable
fun KlipSlideHomeScreen(
    uiState: EditorUiState,
    viewModel: EditorViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        containerColor = StudioObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            HomeBottomNav(
                activeTab = uiState.homeTab,
                onSelectTab = { viewModel.selectHomeTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(StudioObsidian)
        ) {
            // Subtle 3D Studio Ambient Backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CoralPrimary.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.12f),
                        radius = size.width * 0.75f
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.15f, size.height * 0.12f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanSecondary.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.38f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.88f, size.height * 0.38f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(VioletAccent.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.45f, size.height * 0.78f),
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.45f, size.height * 0.78f)
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                HomeTopBrandHeader()

                when (uiState.homeTab) {
                    HomeTab.TEMPLATES, HomeTab.CREATE -> {
                        TemplatesHomeContent(
                            onSelectTikTokTemplate = { viewModel.openTikTokTemplateInEditor(it) },
                            onSelectTemplate = { viewModel.openTemplateInEditor(it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HomeTab.PROFILE -> {
                        ProfileHomeContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBrandHeader() {
    val density = LocalDensity.current.density
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3D tilted emblem badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer {
                        rotationY = -14f
                        rotationX = 10f
                        cameraDistance = 12f * density
                        shadowElevation = 18f
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CoralPrimary, VioletAccent, CyanSecondary)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column {
                Text(
                    text = "KlipSlide",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp
                    ),
                    color = TextPrimary,
                    modifier = Modifier.testTag("home_title")
                )
                Text(
                    text = "Template Video Pendek 9:16 & Video 3D • Offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanSecondary
                )
            }
        }

        Surface(
            color = StudioCardElevated,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, StudioBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.OfflineBolt,
                    contentDescription = null,
                    tint = AmberHighlight,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Tanpa Server",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
        }
    }
}

private const val FILTER_TIKTOK = "Slot Video (15)"
private const val FILTER_CLASSIC_ALL = "Klasik (20)"

@Composable
private fun TemplatesHomeContent(
    onSelectTikTokTemplate: (TikTokTemplate) -> Unit,
    onSelectTemplate: (ProjectTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    val tikTokTemplates = remember { TikTokTemplatesCatalog.TIKTOK_TEMPLATES }
    val featuredTikTok = remember { tikTokTemplates.take(6) }
    val filterTabs = remember {
        listOf(FILTER_TIKTOK, FILTER_CLASSIC_ALL) + Catalogs.PROJECT_TEMPLATES.map { it.category }.distinct()
    }
    var selectedFilter by remember { mutableStateOf(FILTER_TIKTOK) }
    val filteredClassic = remember(selectedFilter) {
        when (selectedFilter) {
            FILTER_CLASSIC_ALL -> Catalogs.PROJECT_TEMPLATES
            FILTER_TIKTOK -> emptyList()
            else -> Catalogs.PROJECT_TEMPLATES.filter { it.category == selectedFilter }
        }
    }

    val pagerState = rememberPagerState(pageCount = { featuredTikTok.size })
    val density = LocalDensity.current.density

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // 3D Perspective Carousel Header showcasing 9:16 Slot Templates
        item(span = { GridItemSpan(2) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sorotan Template 9:16",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Slot Otomatis • Tap Pasang",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanSecondary
                    )
                }

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 46.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                ) { page ->
                    val tpl = featuredTikTok[page]
                    val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                    val scale = 1f - absOffset * 0.14f

                    TikTokTemplate3DCarouselCard(
                        template = tpl,
                        onClick = { onSelectTikTokTemplate(tpl) },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                rotationY = pageOffset * 20f
                                cameraDistance = 14f * density
                                alpha = 1f - absOffset * 0.25f
                            }
                            .testTag("featured_tiktok_${tpl.id}")
                    )
                }

                // Filter chips: TikTok Slot (15), Klasik (20), + classic categories
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    items(filterTabs) { tab ->
                        val selected = tab == selectedFilter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = tab },
                            label = { Text(tab) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (tab == FILTER_TIKTOK) CyanContainer else CoralContainer,
                                selectedLabelColor = if (tab == FILTER_TIKTOK) CyanSecondary else CoralPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_filter_${tab.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                Text(
                    text = if (selectedFilter == FILTER_TIKTOK) {
                        "Template Slot Siap Pakai (${tikTokTemplates.size})"
                    } else {
                        "Template Klasik $selectedFilter (${filteredClassic.size})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
        }

        if (selectedFilter == FILTER_TIKTOK) {
            items(tikTokTemplates, key = { it.id }) { tpl ->
                TikTokTemplateGrid3DCard(
                    template = tpl,
                    onClick = { onSelectTikTokTemplate(tpl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_tiktok_card_${tpl.id}")
                )
            }
        } else {
            items(filteredClassic, key = { it.id }) { tpl ->
                TemplateGrid3DCard(
                    template = tpl,
                    onClick = { onSelectTemplate(tpl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_template_card_${tpl.id}")
                )
            }
        }
    }
}

@Composable
private fun TikTokTemplate3DCarouselCard(
    template: TikTokTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = remember(template.themeId) {
        Catalogs.VISUAL_THEMES.find { it.id == template.themeId }
    }
    val thumbRes = remember(template.previewDrawableKey) {
        thumbnailDrawableForKey(template.previewDrawableKey)
    }
    val primaryColor = Color(theme?.primaryColorHex ?: 0xFFFF4D6D)
    val secondaryColor = Color(theme?.secondaryColorHex ?: 0xFF2EE6D6)
    val previewPainter = if (LocalInspectionMode.current) painterResource(thumbRes) else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = StudioCard,
        border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.72f)),
        shadowElevation = 10.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = thumbRes,
                contentDescription = template.name,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x330A0B0F),
                                Color(0x770A0B0F),
                                Color(0xEE0A0B0F)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = primaryColor.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = template.badgeTag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0A0B0F),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = Color(0xAA0A0B0F),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = template.aspectRatio.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = template.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = CoralPrimary,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Gunakan template",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TikTokTemplateGrid3DCard(
    template: TikTokTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = remember(template.themeId) {
        Catalogs.VISUAL_THEMES.find { it.id == template.themeId }
    }
    val thumbRes = remember(template.previewDrawableKey) {
        thumbnailDrawableForKey(template.previewDrawableKey)
    }
    val primaryColor = Color(theme?.primaryColorHex ?: 0xFFFF4D6D)
    val previewPainter = if (LocalInspectionMode.current) painterResource(thumbRes) else null
    val density = LocalDensity.current.density

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(primaryColor.copy(alpha = 0.24f))
        )
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = StudioCard,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationX = 3f
                    cameraDistance = 12f * density
                }
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 11f)
                ) {
                    AsyncImage(
                        model = thumbRes,
                        contentDescription = template.name,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x220A0B0F), Color(0xCC0A0B0F))
                                )
                            )
                    )
                    Surface(
                        color = primaryColor.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${template.slots.size} Slot",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF0A0B0F),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = Color(0xBB0A0B0F),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = template.aspectRatio.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = Color(0xAA0A0B0F),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = template.badgeTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = template.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateGrid3DCard(
    template: ProjectTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = remember(template.themeId) {
        Catalogs.VISUAL_THEMES.find { it.id == template.themeId }
    }
    val thumbRes = remember(template.id) { thumbnailDrawableForTemplate(template) }
    val primaryColor = Color(theme?.primaryColorHex ?: 0xFFFF4D6D)
    val previewPainter = if (LocalInspectionMode.current) painterResource(thumbRes) else null
    val density = LocalDensity.current.density

    // Layered 3D depth effect
    Box(modifier = modifier) {
        // Depth backplate shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(primaryColor.copy(alpha = 0.22f))
        )
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = StudioCard,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationX = 3f
                    cameraDistance = 12f * density
                }
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                ) {
                    AsyncImage(
                        model = thumbRes,
                        contentDescription = template.name,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xBB0A0B0F))
                                )
                            )
                    )
                    Surface(
                        color = Color(0xBB0A0B0F),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = template.aspectRatio.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = Color(0xAA0A0B0F),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                        )
                        Text(
                            text = theme?.name ?: template.category,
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
private fun ProfileHomeContent(
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier
) {
    val profile = uiState.userProfile
    val settings = uiState.generalSettings
    val recent = uiState.recentProjects

    var inputName by remember(profile.isLoggedIn) { mutableStateOf(profile.name) }
    var inputEmail by remember(profile.isLoggedIn) { mutableStateOf(profile.email) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Login / Akun Lokal Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Akun & Login",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    if (!profile.isLoggedIn) {
                        Text(
                            text = "Masuk secara lokal di perangkat ini untuk menyimpan profil kreator Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = inputName,
                            onValueChange = { inputName = it },
                            label = { Text("Nama Kreator") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_input")
                        )
                        OutlinedTextField(
                            value = inputEmail,
                            onValueChange = { inputEmail = it },
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_email_input")
                        )
                        Button(
                            onClick = { viewModel.loginProfile(inputName, inputEmail) },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("profile_login_button")
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Masuk")
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = CoralContainer,
                                    border = BorderStroke(1.5.dp, CoralPrimary),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = profile.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CoralPrimary
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = profile.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = profile.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { viewModel.logoutProfile() },
                                border = BorderStroke(1.dp, ErrorRed),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_logout_button")
                            ) {
                                Text("Keluar", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // 2. Daftar Proyek Terakhir Dibuat
        item {
            Text(
                text = "Daftar Proyek Terakhir Dibuat (${recent.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        if (recent.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "Belum ada proyek yang dibuat. Pilih template di tab Pilih Tema/Template atau tekan tombol Buat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(recent, key = { it.id }) { proj ->
                val dateLabel = remember(proj.updatedAtMillis) {
                    DateFormat.format("dd MMM yyyy, HH:mm", Date(proj.updatedAtMillis)).toString()
                }
                Surface(
                    onClick = { viewModel.openRecentProject(proj) },
                    shape = RoundedCornerShape(14.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recent_project_${proj.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StudioCardElevated,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Movie,
                                        contentDescription = null,
                                        tint = CyanSecondary
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = proj.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${proj.aspectRatio.label} • ${proj.slides.size} slide • $dateLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteRecentProject(proj.id) },
                            modifier = Modifier.testTag("delete_recent_${proj.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus proyek",
                                tint = ErrorRed
                            )
                        }
                    }
                }
            }
        }

        // 3. Pengaturan Umum
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = CyanSecondary)
                        Text(
                            text = "Pengaturan Umum",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    Text("Rasio Default Proyek Baru", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AspectRatioOption.entries.forEach { ratio ->
                            FilterChip(
                                selected = settings.defaultAspectRatio == ratio,
                                onClick = {
                                    viewModel.updateGeneralSettings { it.copy(defaultAspectRatio = ratio) }
                                },
                                label = { Text(ratio.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text("Resolusi Export Default", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !settings.defaultIs1080p,
                            onClick = { viewModel.updateGeneralSettings { it.copy(defaultIs1080p = false) } },
                            label = { Text("HD 720p") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = settings.defaultIs1080p,
                            onClick = { viewModel.updateGeneralSettings { it.copy(defaultIs1080p = true) } },
                            label = { Text("Full HD 1080p") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Simpan Draft Otomatis", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text("Menyimpan perubahan ke riwayat perangkat", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.autoSaveDraft,
                            onCheckedChange = { checked ->
                                viewModel.updateGeneralSettings { it.copy(autoSaveDraft = checked) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeBottomNav(
    activeTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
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
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Pilih Tema/Template
            HomeNavButton(
                label = "Pilih Tema/Template",
                icon = Icons.Rounded.AutoAwesomeMosaic,
                selected = activeTab == HomeTab.TEMPLATES,
                onClick = { onSelectTab(HomeTab.TEMPLATES) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_nav_templates")
            )

            // Center: Buat (New Project CTA)
            Surface(
                onClick = { onSelectTab(HomeTab.CREATE) },
                shape = RoundedCornerShape(16.dp),
                color = if (activeTab == HomeTab.CREATE) AmberHighlight else CoralPrimary,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .weight(0.95f)
                    .padding(horizontal = 6.dp)
                    .heightIn(min = 52.dp)
                    .testTag("home_nav_create")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircle,
                        contentDescription = "Buat Proyek Baru",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Buat",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            // Right: Profil
            HomeNavButton(
                label = "Profil",
                icon = Icons.Rounded.Person,
                selected = activeTab == HomeTab.PROFILE,
                onClick = { onSelectTab(HomeTab.PROFILE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_nav_profile")
            )
        }
    }
}

@Composable
private fun HomeNavButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CyanContainer else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, CyanSecondary.copy(alpha = 0.6f)) else null,
        modifier = modifier.heightIn(min = 52.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) CyanSecondary else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = if (selected) CyanSecondary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun thumbnailDrawableForTemplate(template: ProjectTemplate): Int {
    return when {
        template.id.contains("wedding") || template.id.contains("undangan") || template.id.contains("ulang_tahun") ->
            R.drawable.img_demo_wedding_1798626915094
        template.id.contains("travel") || template.id.contains("bali") || template.id.contains("wisuda") ->
            R.drawable.img_demo_mountain_1798626915921
        template.id.contains("promo") || template.id.contains("flash") || template.id.contains("skincare") ||
            template.id.contains("launching") || template.id.contains("fashion") || template.id.contains("portofolio") ->
            R.drawable.img_demo_product_1798626916361
        template.id.contains("konser") || template.id.contains("quote") || template.id.contains("company") ->
            R.drawable.img_demo_city_1798626916102
        else ->
            R.drawable.img_demo_sunset_1798626914335
    }
}

private fun thumbnailDrawableForKey(key: String): Int {
    return Catalogs.DEMO_DRAWABLE_MAP[key] ?: R.drawable.img_demo_sunset_1798626914335
}
