package com.github.gezimos.inkos.ui.settings

import com.github.gezimos.inkos.ui.common.horizontal

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.compose.runtime.DisposableEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.github.gezimos.inkos.helper.wallpaper.MeshWallpaper
import com.github.gezimos.inkos.helper.wallpaper.PatternWallpaper
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.github.gezimos.inkos.helper.wallpaper.WallpaperCategory
import java.io.File
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.R
import androidx.compose.ui.res.stringResource
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.helper.wallpaper.WallpaperUtility
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WallpaperUI(
    onBackClick: () -> Unit,
    showSheet: (@Composable () -> Unit) -> Unit,
    dismissSheet: () -> Unit,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    isDark: Boolean = false,
    showStatusBar: Boolean = false,
    onExternalWallpaperClick: () -> Unit = {},
    onRegisterBack: ((() -> Boolean) -> Unit) = {},
    onWallpaperSet: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val wallpaperUtility = remember { WallpaperUtility(context) }
    val titleFontSize = if (fontSize != androidx.compose.ui.unit.TextUnit.Unspecified) (fontSize.value * 1.5).sp else fontSize

    var isLoading by remember { mutableStateOf(false) }
    var showSetWallpaperScreen by remember { mutableStateOf(false) }
    var setWallpaperSheetTrigger by remember { mutableIntStateOf(0) }
    var currentImageResourceId by remember { mutableStateOf<Int?>(null) }
    var currentImagePath by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    var category by remember { mutableStateOf<WallpaperCategory?>(null) }
    var startPattern by remember { mutableIntStateOf(-1) }
    DisposableEffect(Unit) {
        onRegisterBack { if (category != null) { category = null; true } else false }
        onDispose { onRegisterBack { false } }
    }


    fun setAndroidWallpaper(flags: Int, resourceId: Int?, path: String?) {
        scope.launch {
            try {
                isLoading = true
                val success = withContext(Dispatchers.IO) {
                    when {
                        path != null -> wallpaperUtility.setWallpaperFromPath(path, flags)
                        resourceId != null -> wallpaperUtility.setWallpaperFromResource(resourceId, flags)
                        else -> false
                    }
                }
                isLoading = false
                if (success) {
                    if (flags and android.app.WallpaperManager.FLAG_SYSTEM != 0) {
                        Prefs(context).apply { inkosWallpaperPath = null; if (backgroundOpacity == 255) backgroundOpacity = 0 }
                    }
                    onWallpaperSet?.invoke() ?: onBackClick()
                }
            } catch (_: Exception) { isLoading = false }
        }
    }

    fun setInkOSWallpaper(resourceId: Int?, path: String?) {
        scope.launch {
            try {
                isLoading = true
                withContext(Dispatchers.IO) {
                    val bitmap = when {
                        path != null -> wallpaperUtility.loadBitmapFromPath(path)
                        resourceId != null -> wallpaperUtility.loadBitmapFromResource(resourceId)
                        else -> null
                    }
                    if (bitmap != null) {
                        val fitted = wallpaperUtility.createFittedBitmap(bitmap, wallpaperUtility.screenWidth, wallpaperUtility.screenHeight)
                        val saved = wallpaperUtility.saveBitmapToInternalStorage(fitted, "inkos_wallpaper.png")
                        Prefs(context).apply {
                            inkosWallpaperResourceId = if (path != null) 0 else resourceId ?: 0
                            inkosWallpaperPath = saved
                            if (backgroundOpacity == 255) backgroundOpacity = 0
                        }
                        if (fitted != bitmap) fitted.recycle()
                        bitmap.recycle()
                    }
                }
                isLoading = false
                onWallpaperSet?.invoke() ?: onBackClick()
            } catch (_: Exception) { isLoading = false }
        }
    }

    fun openSetSheet(resourceId: Int?, path: String?) {
        currentImageResourceId = resourceId
        currentImagePath = path
        showSetWallpaperScreen = true
        setWallpaperSheetTrigger++
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        scope.launch {
            isLoading = true
            val path = withContext(Dispatchers.IO) { wallpaperUtility.importPhoto(uri) }
            isLoading = false
            if (path != null) openSetSheet(null, path)
        }
    }

    fun launchPicker() {
        try {
            imagePickerLauncher.launch(Intent(Intent.ACTION_PICK).apply { type = "image/*" })
        } catch (_: android.content.ActivityNotFoundException) {
            try {
                imagePickerLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" })
            } catch (_: Exception) {
                android.widget.Toast.makeText(context, context.getString(R.string.toast_no_app_to_open_file), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun triggerSet(preset: WallpaperUtility.PresetWallpaper) {
        if (preset.isGenerated) {
            showSheet {
                com.github.gezimos.inkos.ui.dialogs.SheetTitle(stringResource(preset.labelRes))
                AlignmentPickerRow(
                    variants = preset.variants!!,
                    onSelect = { variantId ->
                        dismissSheet()
                        openSetSheet(variantId, null)
                    }
                )
            }
        } else {
            openSetSheet(preset.resourceId, null)
        }
    }

    SettingsTheme(isDark) {
        val textColor = Theme.colors.text
        val bgColor = Theme.colors.background
        Box(Modifier.fillMaxSize().background(bgColor)) {
            when (val cat = category) {
                null -> WallpaperCategoryList(
                    onBack = onBackClick,
                    onSelect = { category = it },
                    onBrowse = { launchPicker() },
                    pillFontSize = fontSize,
                    onPattern = {
                        startPattern = it
                        category = WallpaperCategory.Patterns
                    },
                    showStatusBar = showStatusBar,
                    titleFontSize = titleFontSize
                )
                WallpaperCategory.Mesh -> {
                    val bgInt = bgColor.toArgb()
                    val fgInt = textColor.toArgb()
                    var baseSeed by remember { mutableIntStateOf(prefs.meshSeed) }
                    var meshColorful by remember { mutableStateOf(prefs.meshColorful) }
                    var meshIndex by remember { mutableIntStateOf(0) }
                    val variants = remember(baseSeed) { MeshWallpaper.seeds(baseSeed, 6) }
                    val safe = meshIndex.coerceIn(0, variants.lastIndex)
                    val metrics = context.resources.displayMetrics
                    WallpaperGallery(
                        title = stringResource(cat.labelRes).uppercase(),
                        count = variants.size,
                        selectedIndex = safe,
                        onSelect = { meshIndex = it },
                        onBack = { category = null },
                        onApply = {
                            val variant = variants[safe]
                            showSheet {
                                com.github.gezimos.inkos.ui.dialogs.SheetTitle(stringResource(R.string.mesh_noise))
                                NoisePickerRow(seed = variant, bg = bgInt, fg = fgInt, colorful = meshColorful, onSelect = { noise ->
                                    dismissSheet()
                                    prefs.meshSeed = variant
                                    prefs.meshColorful = meshColorful
                                    openSetSheet(WallpaperUtility.meshIdFor(noise), null)
                                })
                            }
                        },
                        showStatusBar = showStatusBar,
                        titleFontSize = titleFontSize,
                        headerAction = {
                            Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                                HeaderIconToggle(Icons.Rounded.Palette, meshColorful, stringResource(R.string.pattern_colors)) { meshColorful = !meshColorful }
                                HeaderPill(stringResource(R.string.mesh_generate), fontSize) {
                                    baseSeed = kotlin.random.Random.nextInt()
                                    meshIndex = 0
                                }
                            }
                        },
                        item = { index, large, modifier ->
                            val w = if (large) metrics.widthPixels / 2 else metrics.widthPixels / 8
                            val h = if (large) metrics.heightPixels / 2 else metrics.heightPixels / 8
                            MeshPreview(variants[index], bgInt, fgInt, w, h, MeshWallpaper.NOISE_OFF, modifier, meshColorful)
                        }
                    )
                }
                WallpaperCategory.Patterns -> {
                    val bgInt = bgColor.toArgb()
                    val fgInt = textColor.toArgb()
                    val id = PatternWallpaper.ALL[startPattern.coerceIn(0, PatternWallpaper.ALL.lastIndex)]
                    val firstSeed = remember(id) { if (prefs.inkosWallpaperResourceId == id) prefs.patternSeed else 0 }
                    var baseSeed by remember(id) { mutableIntStateOf(kotlin.random.Random.nextInt().let { if (it == 0) 1 else it }) }
                    var keepFirst by remember(id) { mutableStateOf(true) }
                    var colorful by remember { mutableStateOf(prefs.patternColorful) }
                    var variantIndex by remember(id) { mutableIntStateOf(0) }
                    val seeds = remember(baseSeed, keepFirst) {
                        List(6) { i -> if (i == 0 && keepFirst) firstSeed else PatternWallpaper.seedFor(baseSeed, i + 1) }
                    }
                    val safe = variantIndex.coerceIn(0, seeds.lastIndex)
                    val name = remember(id) { WallpaperUtility.PRESET_WALLPAPERS.firstOrNull { it.resourceId == id }?.labelRes ?: cat.labelRes }
                    WallpaperGallery(
                        title = stringResource(name).uppercase(),
                        count = seeds.size,
                        selectedIndex = safe,
                        onSelect = { variantIndex = it },
                        onBack = { category = null },
                        onApply = {
                            prefs.patternSeed = seeds[safe]
                            prefs.patternColorful = colorful
                            openSetSheet(id, null)
                        },
                        showStatusBar = showStatusBar,
                        titleFontSize = titleFontSize,
                        headerAction = {
                            Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                                HeaderIconToggle(Icons.Rounded.Palette, colorful, stringResource(R.string.pattern_colors)) { colorful = !colorful }
                                HeaderPill(stringResource(R.string.mesh_generate), fontSize) {
                                    baseSeed = kotlin.random.Random.nextInt().let { if (it == 0) 1 else it }
                                    keepFirst = false
                                    variantIndex = 0
                                }
                            }
                        },
                        item = { index, large, modifier ->
                            PatternPreview(id, bgInt, fgInt, modifier, seeds[index], if (large) 2 else 8, colorful)
                        }
                    )
                }
                else -> {
                    val presets = remember(cat) { WallpaperUtility.PRESET_WALLPAPERS.filter { it.category == cat } }
                    var selectedIndex by remember(cat) {
                        val current = prefs.inkosWallpaperResourceId
                        mutableIntStateOf(presets.indexOfFirst { it.resourceId == current || it.variants?.contains(current) == true }.coerceAtLeast(0))
                    }
                    val safe = selectedIndex.coerceIn(0, presets.lastIndex)
                    WallpaperGallery(
                        title = stringResource(presets[safe].labelRes).uppercase(),
                        count = presets.size,
                        selectedIndex = safe,
                        onSelect = { selectedIndex = it },
                        onBack = { category = null },
                        onApply = { triggerSet(presets[safe]) },
                        showStatusBar = showStatusBar,
                        titleFontSize = titleFontSize,
                        item = { index, _, modifier -> WallpaperPreviewContent(presets[index].resourceId, bgColor, textColor, modifier) }
                    )
                }
            }

            if (isLoading) {
                Box(Modifier.fillMaxSize().background(bgColor), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.toast_please_wait), style = SettingsTheme.typography.body, fontSize = titleFontSize, color = textColor)
                }
            }
        }
    }

    LaunchedEffect(showSetWallpaperScreen, setWallpaperSheetTrigger) {
        if (showSetWallpaperScreen) {
            showSheet {
                com.github.gezimos.inkos.ui.dialogs.SetWallpaperSheet(
                    onSetForHome = {
                        val rid = currentImageResourceId; val path = currentImagePath; showSetWallpaperScreen = false
                        setAndroidWallpaper(android.app.WallpaperManager.FLAG_SYSTEM, rid, path)
                    },
                    onSetForLockScreen = {
                        val rid = currentImageResourceId; val path = currentImagePath; showSetWallpaperScreen = false
                        setAndroidWallpaper(android.app.WallpaperManager.FLAG_LOCK, rid, path)
                    },
                    onSetForBoth = {
                        val rid = currentImageResourceId; val path = currentImagePath; showSetWallpaperScreen = false
                        setAndroidWallpaper(android.app.WallpaperManager.FLAG_SYSTEM or android.app.WallpaperManager.FLAG_LOCK, rid, path)
                    },
                    onSetInkOSNoCrop = {
                        val rid = currentImageResourceId; val path = currentImagePath; showSetWallpaperScreen = false
                        setInkOSWallpaper(rid, path)
                    },
                    onDismiss = { dismissSheet(); showSetWallpaperScreen = false },
                    onShowInkosInfo = {
                        dismissSheet()
                        showSheet { com.github.gezimos.inkos.ui.dialogs.InkosWallpaperInfoSheet(onDismiss = { dismissSheet(); setWallpaperSheetTrigger++ }) }
                    }
                )
            }
        }
    }
}

@Composable
private fun WallpaperCategoryList(
    onBack: () -> Unit,
    onSelect: (WallpaperCategory) -> Unit,
    onPattern: (Int) -> Unit,
    onBrowse: () -> Unit,
    pillFontSize: androidx.compose.ui.unit.TextUnit,
    showStatusBar: Boolean,
    titleFontSize: androidx.compose.ui.unit.TextUnit
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val screenScale = rememberScreenScale()
    val textColor = Theme.colors.text
    val bgColor = Theme.colors.background
    val bgInt = bgColor.toArgb()
    val fgInt = textColor.toArgb()
    val metrics = context.resources.displayMetrics
    val columns = if (metrics.widthPixels >= metrics.heightPixels * 0.75f) 3 else 2
    val gap = 12.dp.scaled(screenScale)
    val patternNames = remember {
        WallpaperUtility.PRESET_WALLPAPERS.filter { it.category == WallpaperCategory.Patterns }.associate { it.resourceId to it.labelRes }
    }
    val generative: List<Pair<Int, () -> Unit>> = listOf<Pair<Int, () -> Unit>>(-1 to { onSelect(WallpaperCategory.Mesh) }) +
        PatternWallpaper.ALL.mapIndexed { index, _ -> index to { onPattern(index) } }
    val collections = listOf(WallpaperCategory.Halftone, WallpaperCategory.Geometric, WallpaperCategory.Others)

    Column(Modifier.fillMaxSize()) {
        SettingsComposable.PageHeader(
            iconRes = R.drawable.ic_back,
            title = stringResource(R.string.wallpaper).uppercase(),
            onClick = onBack,
            showStatusBar = showStatusBar,
            titleFontSize = titleFontSize,
            pageIndicator = { HeaderPill(stringResource(R.string.browse), pillFontSize, onBrowse) }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp.scaled(screenScale))
                .padding(top = 4.dp.scaled(screenScale), bottom = 24.dp.scaled(screenScale)),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            SettingsComposable.SettingsTitle(stringResource(R.string.wallpaper_remix), fontSize = titleFontSize, horizontalPadding = 0.dp)
            CardGrid(generative, columns, gap) { (index, open) ->
                val fill = Modifier.fillMaxSize()
                if (index < 0) {
                    WallpaperCard(stringResource(R.string.wallpaper_category_mesh), true, titleFontSize, open) {
                        MeshPreview(prefs.meshSeed, bgInt, fgInt, metrics.widthPixels / 6, metrics.heightPixels / 6, MeshWallpaper.NOISE_OFF, fill, prefs.meshColorful)
                    }
                } else {
                    val id = PatternWallpaper.ALL[index]
                    WallpaperCard(stringResource(patternNames[id] ?: R.string.wallpaper_category_patterns), true, titleFontSize, open) {
                        PatternPreview(id, bgInt, fgInt, fill, scale = 6, colorful = prefs.patternColorful)
                    }
                }
            }
            SettingsComposable.SettingsTitle(stringResource(R.string.wallpaper_collections), fontSize = titleFontSize, horizontalPadding = 0.dp)
            CardGrid(collections, columns, gap) { cat ->
                val fill = Modifier.fillMaxSize()
                WallpaperCard(stringResource(cat.labelRes), false, titleFontSize, { onSelect(cat) }) {
                    when (cat) {
                        WallpaperCategory.Halftone -> WallpaperPreviewContent(R.drawable.japan2, bgColor, textColor, fill)
                        WallpaperCategory.Geometric -> WallpaperPreviewContent(WallpaperUtility.WAVE_CENTER, bgColor, textColor, fill)
                        else -> Row(fill) {
                            Box(Modifier.weight(1f).fillMaxHeight().background(androidx.compose.ui.graphics.Color.White))
                            Box(Modifier.weight(1f).fillMaxHeight().background(androidx.compose.ui.graphics.Color.Black))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> CardGrid(items: List<T>, columns: Int, gap: androidx.compose.ui.unit.Dp, card: @Composable androidx.compose.foundation.layout.RowScope.(T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { card(it) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.WallpaperCard(
    label: String,
    generative: Boolean,
    titleFontSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val screenScale = rememberScreenScale()
    val textColor = Theme.colors.text
    val bgColor = Theme.colors.background
    val cardShape = remember { ShapeHelper.getRoundedCornerShape(Prefs(context).textIslandsShape, pillRadius = 12.dp) }
    val interaction = remember { MutableInteractionSource() }
    val focused = interaction.collectIsFocusedAsState().value
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(cardShape)
                .background(bgColor)
                .border(neutralLineWidth(focused, screenScale), neutralLineColor(focused), cardShape),
            contentAlignment = Alignment.Center
        ) {
            content()
            if (generative) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp.scaled(screenScale))
                        .size(24.dp.scaled(screenScale))
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(bgColor)
                        .border(0.75.dp, neutralLineColor(), androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.wallpaper_remix),
                        tint = neutralLineColor(true),
                        modifier = Modifier.size(14.dp.scaled(screenScale))
                    )
                }
            }
        }
        Text(
            text = label,
            style = SettingsTheme.typography.title,
            fontSize = titleFontSize,
            color = textColor,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp.scaled(screenScale))
        )
    }
}

@Composable
private fun HeaderPill(text: String, fontSize: androidx.compose.ui.unit.TextUnit, onClick: () -> Unit) {
    val context = LocalContext.current
    val textColor = Theme.colors.text
    val bgColor = Theme.colors.background
    val btnShape = remember { ShapeHelper.getRoundedCornerShape(Prefs(context).textIslandsShape, pillRadius = 50.dp) }
    val btnFontSize = if (fontSize != androidx.compose.ui.unit.TextUnit.Unspecified) (fontSize.value * 1.2f).sp else fontSize
    val interaction = remember { MutableInteractionSource() }
    val focused = interaction.collectIsFocusedAsState().value
    Text(
        text = text,
        style = SettingsTheme.typography.title,
        fontSize = btnFontSize,
        color = if (focused) bgColor else textColor,
        modifier = Modifier
            .padding(start = 8.dp)
            .clip(btnShape)
            .background(if (focused) textColor else androidx.compose.ui.graphics.Color.Transparent)
            .border(1.dp, neutralLineColor(), btnShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun HeaderIconToggle(icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, description: String, onClick: () -> Unit) {
    val context = LocalContext.current
    val textColor = Theme.colors.text
    val bgColor = Theme.colors.background
    val btnShape = remember { ShapeHelper.getRoundedCornerShape(Prefs(context).textIslandsShape, pillRadius = 50.dp) }
    val interaction = remember { MutableInteractionSource() }
    val filled = active || interaction.collectIsFocusedAsState().value
    Box(
        modifier = Modifier
            .padding(start = 8.dp)
            .fillMaxHeight()
            .clip(btnShape)
            .background(if (filled) textColor else androidx.compose.ui.graphics.Color.Transparent)
            .border(1.dp, neutralLineColor(), btnShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = if (filled) bgColor else textColor, modifier = Modifier.size(20.dp))
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun WallpaperGallery(
    title: String,
    count: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit,
    onApply: () -> Unit,
    showStatusBar: Boolean,
    titleFontSize: androidx.compose.ui.unit.TextUnit,
    headerAction: (@Composable () -> Unit)? = null,
    onLongPress: ((Int) -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    item: @Composable (Int, Boolean, Modifier) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val screenScale = rememberScreenScale()
    val textColor = Theme.colors.text
    val bgColor = Theme.colors.background
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val cardShape = remember(prefs.textIslandsShape) { ShapeHelper.getRoundedCornerShape(prefs.textIslandsShape, pillRadius = 12.dp) }
    val lastIndex = (count - 1).coerceAtLeast(0)
    val thumbsPerPage = if (context.resources.configuration.screenWidthDp < 360) 4 else 6
    val currentThumbPage = selectedIndex / thumbsPerPage
    val thumbPageCount = (count + thumbsPerPage - 1) / thumbsPerPage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key.horizontal(isRtl)) {
                    Key.DirectionLeft -> { if (selectedIndex > 0) onSelect(selectedIndex - 1); true }
                    Key.DirectionRight -> { if (selectedIndex < lastIndex) onSelect(selectedIndex + 1); true }
                    Key.DirectionCenter, Key.Enter -> { if (count > 0) onApply(); true }
                    else -> false
                }
            }
    ) {
        SettingsComposable.PageHeader(
            iconRes = R.drawable.ic_back,
            title = title,
            onClick = onBack,
            showStatusBar = showStatusBar,
            titleFontSize = titleFontSize,
            pageIndicator = headerAction
        )

        var previewDragX by remember { mutableStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp.scaled(screenScale))
                .padding(top = 12.dp.scaled(screenScale), bottom = 12.dp.scaled(screenScale))
                .clip(cardShape)
                .border(neutralLineWidth(false, screenScale), neutralLineColor(false), cardShape)
                .pointerInput(count, selectedIndex) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount -> previewDragX += dragAmount },
                        onDragEnd = {
                            val threshold = 48f
                            if (previewDragX > threshold && selectedIndex > 0) onSelect(selectedIndex - 1)
                            else if (previewDragX < -threshold && selectedIndex < lastIndex) onSelect(selectedIndex + 1)
                            previewDragX = 0f
                        },
                        onDragCancel = { previewDragX = 0f }
                    )
                }
        ) {
            if (count > 0) item(selectedIndex, true, Modifier.fillMaxSize()) else emptyContent?.invoke()
        }

        var thumbDragX by remember { mutableStateOf(0f) }
        val pageStart = currentThumbPage * thumbsPerPage
        val pageEnd = minOf(pageStart + thumbsPerPage, count)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp.scaled(screenScale))
                .padding(bottom = 12.dp.scaled(screenScale))
                .pointerInput(thumbPageCount, currentThumbPage) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount -> thumbDragX += dragAmount },
                        onDragEnd = {
                            val threshold = 48f
                            if (thumbDragX > threshold && currentThumbPage > 0) {
                                onSelect(((currentThumbPage - 1) * thumbsPerPage).coerceIn(0, lastIndex))
                            } else if (thumbDragX < -threshold && currentThumbPage < thumbPageCount - 1) {
                                onSelect(((currentThumbPage + 1) * thumbsPerPage).coerceIn(0, lastIndex))
                            }
                            thumbDragX = 0f
                        },
                        onDragCancel = { thumbDragX = 0f }
                    )
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp.scaled(screenScale))
        ) {
            for (index in pageStart until pageEnd) {
                val interactionSource = remember(index) { MutableInteractionSource() }
                val highlighted = index == selectedIndex || interactionSource.collectIsFocusedAsState().value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(cardShape)
                        .background(if (highlighted) textColor else bgColor)
                        .border(neutralLineWidth(highlighted, screenScale), neutralLineColor(highlighted), cardShape)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onLongClick = onLongPress?.let { { it(index) } },
                            onClick = { onSelect(index) }
                        )
                ) {
                    Box(Modifier.fillMaxSize().clip(cardShape)) { item(index, false, Modifier.fillMaxSize()) }
                }
            }
            repeat(thumbsPerPage - (pageEnd - pageStart)) { Spacer(Modifier.weight(1f)) }
        }

        Box(Modifier.fillMaxWidth().height(0.75.dp.scaled(screenScale)).background(neutralLineColor()))
        val setInteraction = remember { MutableInteractionSource() }
        val setFocused = setInteraction.collectIsFocusedAsState().value
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp.scaled(screenScale))
                .background(if (setFocused) textColor else bgColor)
                .clickable(interactionSource = setInteraction, indication = null) { if (count > 0) onApply() },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp.scaled(screenScale)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = stringResource(R.string.cd_previous),
                    tint = if (setFocused) bgColor else textColor,
                    modifier = Modifier
                        .size(24.dp.scaled(screenScale))
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            if (selectedIndex > 0) onSelect(selectedIndex - 1)
                        }
                )
                Text(
                    stringResource(R.string.wallpaper_set),
                    style = SettingsTheme.typography.title,
                    fontSize = titleFontSize,
                    color = if (setFocused) bgColor else textColor
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = stringResource(R.string.next),
                    tint = if (setFocused) bgColor else textColor,
                    modifier = Modifier
                        .size(24.dp.scaled(screenScale))
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            if (selectedIndex < lastIndex) onSelect(selectedIndex + 1)
                        }
                )
            }
        }
    }
}

@Composable
private fun MeshPreview(seed: Int, bg: Int, fg: Int, width: Int, height: Int, noise: Int, modifier: Modifier, colorful: Boolean = false) {
    val bitmap by produceState<ImageBitmap?>(null, seed, bg, fg, width, height, noise, colorful) {
        value = withContext(Dispatchers.Default) {
            MeshWallpaper.render(width, height, bg, fg, seed, noise, colorful).asImageBitmap()
        }
    }
    bitmap?.let { Image(it, null, modifier, contentScale = ContentScale.Crop) } ?: Box(modifier)
}

@Composable
private fun PatternPreview(id: Int, bg: Int, fg: Int, modifier: Modifier, seed: Int = 0, scale: Int = 3, colorful: Boolean = false) {
    val metrics = LocalContext.current.resources.displayMetrics
    val bitmap by produceState<ImageBitmap?>(null, id, bg, fg, seed, scale, colorful) {
        value = withContext(Dispatchers.Default) {
            PatternWallpaper.render(metrics.widthPixels / scale, metrics.heightPixels / scale, bg, fg, id, seed, colorful).asImageBitmap()
        }
    }
    bitmap?.let { Image(it, null, modifier, contentScale = ContentScale.Crop) } ?: Box(modifier)
}

@Composable
private fun NoisePickerRow(seed: Int, bg: Int, fg: Int, colorful: Boolean, onSelect: (Int) -> Unit) {
    val screenScale = rememberScreenScale()
    val context = LocalContext.current
    val shape = remember { ShapeHelper.getRoundedCornerShape(Prefs(context).textIslandsShape, pillRadius = 12.dp) }
    val metrics = context.resources.displayMetrics
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp.scaled(screenScale))) {
        listOf(R.string.noise_off, R.string.noise_low).forEachIndexed { level, labelRes ->
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused = interactionSource.collectIsFocusedAsState().value
            Column(
                modifier = Modifier.weight(1f)
                    .clickable(interactionSource = interactionSource, indication = null) { onSelect(level) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MeshPreview(
                    seed, bg, fg, metrics.widthPixels / 4, metrics.heightPixels / 6, level,
                    Modifier.fillMaxWidth().aspectRatio(0.8f).clip(shape)
                        .border(neutralLineWidth(isFocused, screenScale), neutralLineColor(isFocused), shape),
                    colorful
                )
                Text(
                    stringResource(labelRes),
                    style = SettingsTheme.typography.item,
                    color = Theme.colors.text,
                    modifier = Modifier.padding(top = 6.dp.scaled(screenScale))
                )
            }
        }
    }
}

@Composable
private fun WallpaperPreviewContent(
    resourceId: Int,
    bgColor: androidx.compose.ui.graphics.Color,
    fgColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    when {
        resourceId == -1 -> Box(modifier.background(androidx.compose.ui.graphics.Color.White))
        resourceId == -2 -> Box(modifier.background(androidx.compose.ui.graphics.Color.Black))
        PatternWallpaper.isPattern(resourceId) -> PatternPreview(resourceId, bgColor.toArgb(), fgColor.toArgb(), modifier)
        resourceId <= -3 -> GeneratedPatternPreview(resourceId, bgColor, fgColor, modifier)
        else -> {
            val fgR = fgColor.red; val fgG = fgColor.green; val fgB = fgColor.blue
            val bgR = bgColor.red; val bgG = bgColor.green; val bgB = bgColor.blue
            val colorMatrix = androidx.compose.ui.graphics.ColorMatrix(floatArrayOf(
                (bgR - fgR) * 0.299f, (bgR - fgR) * 0.587f, (bgR - fgR) * 0.114f, 0f, fgR * 255f,
                (bgG - fgG) * 0.299f, (bgG - fgG) * 0.587f, (bgG - fgG) * 0.114f, 0f, fgG * 255f,
                (bgB - fgB) * 0.299f, (bgB - fgB) * 0.587f, (bgB - fgB) * 0.114f, 0f, fgB * 255f,
                0f, 0f, 0f, 1f, 0f
            ))
            Image(
                painterResource(resourceId), null, modifier,
                contentScale = ContentScale.Crop,
                colorFilter = androidx.compose.ui.graphics.ColorFilter.colorMatrix(colorMatrix)
            )
        }
    }
}

@Composable
private fun AlignmentPickerRow(variants: IntArray, onSelect: (Int) -> Unit) {
    val screenScale = rememberScreenScale()
    val context = LocalContext.current
    val shape = remember { ShapeHelper.getRoundedCornerShape(Prefs(context).textIslandsShape, pillRadius = 12.dp) }
    val alignments = if (variants.size == 2) listOf(0, 2) else listOf(0, 1, 2)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp.scaled(screenScale))) {
        alignments.forEachIndexed { idx, alignment ->
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused = interactionSource.collectIsFocusedAsState().value
            Box(
                modifier = Modifier.weight(1f).clip(shape)
                    .background(if (isFocused) Theme.colors.text else Theme.colors.background)
                    .then(if (!isFocused) Modifier.border(0.75.dp.scaled(screenScale), neutralLineColor(), shape) else Modifier)
                    .clickable(interactionSource = interactionSource, indication = null) { onSelect(variants[idx]) }
                    .padding(vertical = 20.dp.scaled(screenScale)),
                contentAlignment = Alignment.Center
            ) {
                with(SettingsComposable) { AlignmentIcon(alignment = alignment, tint = if (isFocused) Theme.colors.background else Theme.colors.text, size = 24.dp) }
            }
        }
    }
}

@Composable
private fun GeneratedPatternPreview(variant: Int, bgColor: androidx.compose.ui.graphics.Color, fgColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        drawRect(bgColor)
        val w = size.width; val h = size.height
        fun fadeAlpha(fraction: Float, fadeType: Int): Float { val raw = when (fadeType) { 0 -> 1f - fraction; 1 -> fraction; 2 -> kotlin.math.abs(fraction - 0.5f) * 2f; else -> 1f }; return raw * raw }
        val fadeType = when (variant) {
            WallpaperUtility.DOTS_LEFT, WallpaperUtility.LINES_LEFT, WallpaperUtility.GRID_LEFT, WallpaperUtility.DIAG_LEFT, WallpaperUtility.CROSS_LEFT, WallpaperUtility.WAVE_LEFT, WallpaperUtility.PLUS_LEFT, WallpaperUtility.DASH_LEFT, WallpaperUtility.SCATTER_LEFT -> 0
            WallpaperUtility.DOTS_RIGHT, WallpaperUtility.LINES_RIGHT, WallpaperUtility.GRID_RIGHT, WallpaperUtility.DIAG_RIGHT, WallpaperUtility.CROSS_RIGHT, WallpaperUtility.WAVE_RIGHT, WallpaperUtility.PLUS_RIGHT, WallpaperUtility.DASH_RIGHT, WallpaperUtility.SCATTER_RIGHT -> 1
            WallpaperUtility.DOTS_CENTER, WallpaperUtility.LINES_CENTER, WallpaperUtility.GRID_CENTER, WallpaperUtility.DIAG_CENTER, WallpaperUtility.CROSS_CENTER, WallpaperUtility.WAVE_CENTER, WallpaperUtility.PLUS_CENTER, WallpaperUtility.DASH_CENTER, WallpaperUtility.SCATTER_CENTER -> 2
            else -> 0
        }
        val sw = 1.dp.toPx()
        when (variant) {
            WallpaperUtility.DOTS_LEFT, WallpaperUtility.DOTS_RIGHT, WallpaperUtility.DOTS_CENTER -> {
                val sp = 16.dp.toPx(); val r = 1.5.dp.toPx()
                var y = sp / 2; while (y < h) { var x = sp / 2; while (x < w) { val a = fadeAlpha(x / w, fadeType); if (a > 0.02f) drawCircle(fgColor.copy(alpha = a), r, androidx.compose.ui.geometry.Offset(x, y)); x += sp }; y += sp }
            }
            WallpaperUtility.LINES_LEFT, WallpaperUtility.LINES_RIGHT, WallpaperUtility.LINES_CENTER -> {
                val sp = 12.dp.toPx(); val seg = 6.dp.toPx()
                var y = sp; while (y < h) { var x = 0f; while (x < w) { val a = fadeAlpha((x + seg / 2) / w, fadeType); if (a > 0.02f) drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(x, y), androidx.compose.ui.geometry.Offset((x + seg).coerceAtMost(w), y), sw); x += seg }; y += sp }
            }
            WallpaperUtility.GRID_LEFT, WallpaperUtility.GRID_RIGHT, WallpaperUtility.GRID_CENTER -> {
                val t = 16.dp.toPx(); val cols = kotlin.math.round(w / t).toInt().coerceAtLeast(1); val rows = kotlin.math.round(h / t).toInt().coerceAtLeast(1); val spX = w / cols; val spY = h / rows; val seg = 6.dp.toPx()
                for (i in 0..rows) { val y = i * spY; var x = 0f; while (x < w) { val a = fadeAlpha((x + seg / 2) / w, fadeType); if (a > 0.02f) drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(x, y), androidx.compose.ui.geometry.Offset((x + seg).coerceAtMost(w), y), sw); x += seg } }
                for (i in 0..cols) { val x = i * spX; val a = fadeAlpha((x / w).coerceIn(0f, 1f), fadeType); if (a > 0.02f) drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, h), sw) }
            }
            WallpaperUtility.DIAG_LEFT, WallpaperUtility.DIAG_RIGHT, WallpaperUtility.DIAG_CENTER -> {
                val sp = 12.dp.toPx(); var off = -h; while (off < w + h) { val steps = 30; val dy = h / steps; for (i in 0 until steps) { val sy = i * dy; val ey = (i + 1) * dy; val sx = off + sy; val ex = off + ey; val mx = ((sx + ex) / 2).coerceIn(0f, w); val a = fadeAlpha(mx / w, fadeType); if (a > 0.02f) drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(sx, sy), androidx.compose.ui.geometry.Offset(ex, ey), sw) }; off += sp }
            }
            WallpaperUtility.CIRCLES_BL, WallpaperUtility.CIRCLES_BR -> {
                val sp = 18.dp.toPx(); val cx = if (variant == WallpaperUtility.CIRCLES_BL) 0f else w; val cy = h; val maxR = kotlin.math.sqrt(w * w + h * h)
                var r = sp; while (r < maxR) { val a = (1f - r / maxR).let { it * it }; if (a > 0.02f) drawCircle(fgColor.copy(alpha = a), r, androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(sw)); r += sp }
            }
            WallpaperUtility.CROSS_LEFT, WallpaperUtility.CROSS_RIGHT, WallpaperUtility.CROSS_CENTER -> {
                val sp = 14.dp.toPx()
                for (dir in 0..1) { var off = -h; while (off < w + h) { val steps = 30; val dy = h / steps; for (i in 0 until steps) { val sy = i * dy; val ey = (i + 1) * dy; val sx: Float; val ex: Float; if (dir == 0) { sx = off + sy; ex = off + ey } else { sx = w - off - sy; ex = w - off - ey }; val mx = ((sx + ex) / 2).coerceIn(0f, w); val a = fadeAlpha(mx / w, fadeType); if (a > 0.02f) drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(sx, sy), androidx.compose.ui.geometry.Offset(ex, ey), sw) }; off += sp } }
            }
            WallpaperUtility.WAVE_LEFT, WallpaperUtility.WAVE_RIGHT, WallpaperUtility.WAVE_CENTER -> {
                val sp = 10.dp.toPx(); val amp = 3.dp.toPx(); val step = 1.dp.toPx()
                var baseY = sp / 2; while (baseY < h + sp) {
                    var x = step; var px = 0f; var py = baseY
                    while (x < w) { val sy = baseY + amp * kotlin.math.sin((x / w) * Math.PI.toFloat() * 8); val a = fadeAlpha(x / w, fadeType); if (a > 0.02f) drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(px, py), androidx.compose.ui.geometry.Offset(x, sy), sw); px = x; py = sy; x += step }
                    baseY += sp
                }
            }
            WallpaperUtility.PLUS_LEFT, WallpaperUtility.PLUS_RIGHT, WallpaperUtility.PLUS_CENTER -> {
                val sp = 14.dp.toPx(); val arm = 3.dp.toPx()
                var y = sp / 2; while (y < h) { var x = sp / 2; while (x < w) { val a = fadeAlpha(x / w, fadeType); if (a > 0.02f) { drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(x - arm, y), androidx.compose.ui.geometry.Offset(x + arm, y), sw); drawLine(fgColor.copy(alpha = a), androidx.compose.ui.geometry.Offset(x, y - arm), androidx.compose.ui.geometry.Offset(x, y + arm), sw) }; x += sp }; y += sp }
            }
            WallpaperUtility.DASH_LEFT, WallpaperUtility.DASH_RIGHT, WallpaperUtility.DASH_CENTER -> {
                // Binary preview
                val random = java.util.Random(99)
                val sizes = floatArrayOf(4f, 5f, 7f, 9f)
                val colCount = (w / 9.dp.toPx()).toInt().coerceAtLeast(1)
                val colW = w / colCount
                val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = (fgColor.value shr 32).toInt()
                    typeface = android.graphics.Typeface.MONOSPACE
                }
                val nc = drawContext.canvas.nativeCanvas
                for (col in 0 until colCount) {
                    val x = col * colW + colW * 0.3f
                    val charSz = sizes[random.nextInt(sizes.size)].dp.toPx()
                    val rowH = charSz * 1.3f
                    val colDen = 0.3f + random.nextFloat() * 0.5f
                    textPaint.textSize = charSz
                    val colOff = random.nextFloat() * rowH * 3
                    var y = colOff; while (y < h + rowH) {
                        if (random.nextFloat() < colDen) {
                            val a = fadeAlpha(x / w, fadeType) * (1f - (y / h) * 0.4f)
                            if (a > 0.02f) { textPaint.alpha = (a * 255).toInt().coerceIn(0, 255); nc.drawText(if (random.nextBoolean()) "1" else "0", x, y, textPaint) }
                        }
                        y += rowH
                    }
                }
            }
            WallpaperUtility.SCATTER_LEFT, WallpaperUtility.SCATTER_RIGHT, WallpaperUtility.SCATTER_CENTER -> {
                val colSp = 7.dp.toPx(); val rowSp = 7.dp.toPx(); val charSz = 5.dp.toPx()
                val random = java.util.Random(42)
                val chars = "0123456789ABCDEF"
                val argb = (fgColor.value shr 32).toInt()
                val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = argb
                    textSize = charSz
                    typeface = android.graphics.Typeface.MONOSPACE
                }
                val nc = drawContext.canvas
                var x = colSp / 2; while (x < w) {
                    val colOff = random.nextInt(rowSp.toInt().coerceAtLeast(1)); val colDen = 0.4f + random.nextFloat() * 0.6f
                    var y = colOff.toFloat(); while (y < h) {
                        if (random.nextFloat() < colDen) {
                            val a = fadeAlpha(x / w, fadeType) * (1f - (y / h) * 0.5f)
                            if (a > 0.02f) {
                                textPaint.alpha = (a * 255).toInt().coerceIn(0, 255)
                                nc.nativeCanvas.drawText(chars[random.nextInt(chars.length)].toString(), x, y, textPaint)
                            }
                        }
                        y += rowSp
                    }
                    x += colSp
                }
            }
        }
    }
}
