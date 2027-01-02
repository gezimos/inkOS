package com.github.gezimos.inkos.ui.common

import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.data.INKOS_WALLPAPER_VERSION
import com.github.gezimos.inkos.data.TEXT_SHADOW_ENABLED
import com.github.gezimos.inkos.style.Theme
import java.io.File

interface TranslucentPage {
    fun isTranslucent(): Boolean
}

object InkosWallpaper {
    @Volatile private var cachedPath: String? = null
    @Volatile private var cachedStamp = 0L
    @Volatile private var cached: ImageBitmap? = null

    fun load(path: String?): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        val stamp = file.lastModified()
        if (path == cachedPath && stamp == cachedStamp) return cached
        val bitmap = try { BitmapFactory.decodeFile(path)?.asImageBitmap() } catch (_: Exception) { null }
        cachedPath = path
        cachedStamp = stamp
        cached = bitmap
        return bitmap
    }
}

@Composable
fun rememberInkosWallpaper(): ImageBitmap? {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var version by remember { mutableIntStateOf(0) }
    LaunchedEffect(prefs) {
        prefs.preferenceChangeFlow.collect { key ->
            if (key == INKOS_WALLPAPER_VERSION) version++
        }
    }
    return remember(version) { InkosWallpaper.load(prefs.inkosWallpaperPath) }
}

@Composable
fun rememberPageOpacity(page: Constants.Page): Int {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var opacity by remember { mutableIntStateOf(prefs.getPageOpacity(page)) }
    LaunchedEffect(prefs, page) {
        prefs.preferenceChangeFlow.collect { key ->
            if (key == prefs.pageOpacityKey(page)) opacity = prefs.getPageOpacity(page)
        }
    }
    return opacity
}

@Composable
fun Modifier.pageBackground(color: Color, opacity: Int): Modifier {
    if (opacity >= 255) return this.background(color)
    val wallpaper = rememberInkosWallpaper()
    val tint = color.copy(alpha = opacity.coerceIn(0, 255) / 255f)
    return this.drawBehind {
        if (wallpaper != null) {
            val scale = maxOf(size.width / wallpaper.width, size.height / wallpaper.height)
            val srcW = (size.width / scale).toInt().coerceIn(1, wallpaper.width)
            val srcH = (size.height / scale).toInt().coerceIn(1, wallpaper.height)
            drawImage(
                image = wallpaper,
                srcOffset = IntOffset((wallpaper.width - srcW) / 2, (wallpaper.height - srcH) / 2),
                srcSize = IntSize(srcW, srcH),
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
        }
        drawRect(tint)
    }
}

@Composable
fun Modifier.textShadow(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S_V2) return this
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var enabled by remember { mutableStateOf(prefs.textShadowEnabled) }
    LaunchedEffect(prefs) {
        prefs.preferenceChangeFlow.collect { key ->
            if (key == TEXT_SHADOW_ENABLED) enabled = prefs.textShadowEnabled
        }
    }
    if (!enabled) return this
    val density = LocalDensity.current
    val shadowColor = Theme.colors.background
    val effect = remember(density, shadowColor) {
        with(density) { shadowEffect(shadowColor, 3.dp.toPx(), 1.dp.toPx(), 1.5.dp.toPx()) }
    }
    return this.graphicsLayer { renderEffect = effect }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.S)
private fun shadowEffect(color: Color, blur: Float, dx: Float, dy: Float): RenderEffect {
    val toShadow = android.graphics.ColorMatrixColorFilter(floatArrayOf(
        0f, 0f, 0f, 0f, color.red * 255f,
        0f, 0f, 0f, 0f, color.green * 255f,
        0f, 0f, 0f, 0f, color.blue * 255f,
        0f, 0f, 0f, 0.8f, 0f
    ))
    val shadow = android.graphics.RenderEffect.createOffsetEffect(
        dx, dy,
        android.graphics.RenderEffect.createBlurEffect(
            blur, blur,
            android.graphics.RenderEffect.createColorFilterEffect(toShadow),
            android.graphics.Shader.TileMode.DECAL
        )
    )
    val content = android.graphics.RenderEffect.createOffsetEffect(0f, 0f)
    return android.graphics.RenderEffect.createBlendModeEffect(shadow, content, android.graphics.BlendMode.SRC_OVER)
        .asComposeRenderEffect()
}
