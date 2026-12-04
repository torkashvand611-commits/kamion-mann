package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeBlack
import com.example.ui.theme.MonochromeWhite
import java.io.File
import java.io.FileOutputStream

data class PresetDriverAvatar(
    val id: String,
    val label: String
)

object DriverAvatarCatalog {
    val presets = listOf(
        PresetDriverAvatar("driver_classic", "کلاسیک"),
        PresetDriverAvatar("driver_cap", "راننده جاده"),
        PresetDriverAvatar("driver_glasses", "حرفه‌ای"),
        PresetDriverAvatar("driver_captain", "کاپیتان"),
        PresetDriverAvatar("driver_steering", "فرمان"),
        PresetDriverAvatar("driver_flame", "آس جاده")
    )
}

fun savePickedAvatarToInternalStorage(context: Context, uri: Uri): String? {
    return runCatching {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
        val maxSide = 512
        val scale = minOf(maxSide.toFloat() / original.width, maxSide.toFloat() / original.height, 1f)
        val targetW = (original.width * scale).toInt().coerceAtLeast(1)
        val targetH = (original.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(original, targetW, targetH, true).also {
                if (it !== original) original.recycle()
            }
        } else {
            original
        }
        val outFile = File(context.filesDir, "driver_avatar_${System.currentTimeMillis()}.jpg")
        // Clean previous avatar files
        context.filesDir.listFiles()?.filter { it.name.startsWith("driver_avatar_") }?.forEach { it.delete() }
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        if (!scaled.isRecycled) scaled.recycle()
        outFile.absolutePath
    }.getOrNull()
}

@Composable
fun rememberAvatarImageBitmap(filePath: String): ImageBitmap? {
    return remember(filePath) {
        if (filePath.isBlank()) null
        else runCatching {
            val file = File(filePath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }.getOrNull()
    }
}

@Composable
fun DriverAvatarBadge(
    avatarId: String,
    avatarFilePath: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    borderWidth: Dp = 1.5.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    primaryTint: Color = MaterialTheme.colorScheme.onSurface,
    accentTint: Color = BrandRed
) {
    val customBitmap = rememberAvatarImageBitmap(avatarFilePath)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "تصویر پروفایل راننده",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            PresetAvatarArtwork(
                avatarId = avatarId,
                primaryTint = primaryTint,
                accentTint = accentTint,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun PresetAvatarArtwork(
    avatarId: String,
    primaryTint: Color,
    accentTint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = (w * 0.056f).coerceAtLeast(2.0f)
        val navy = Color(0xFF003049)
        val warmAmber = Color(0xFFFCBF49)
        val warmOrange = Color(0xFFF77F00)

        when (avatarId) {
            "driver_cap" -> {
                // Highway horizon & Twin-lane Ribbon Emblem
                drawCircle(navy.copy(alpha = 0.08f), w * 0.44f, Offset(cx, cy))
                drawCircle(warmAmber.copy(alpha = 0.85f), w * 0.09f, Offset(w * 0.68f, h * 0.30f))
                val road = Path().apply {
                    moveTo(w * 0.28f, h * 0.80f)
                    quadraticTo(w * 0.42f, h * 0.46f, w * 0.56f, h * 0.24f)
                    moveTo(w * 0.72f, h * 0.80f)
                    quadraticTo(w * 0.60f, h * 0.50f, w * 0.60f, h * 0.26f)
                }
                drawPath(road, navy, style = Stroke(stroke * 1.15f, cap = StrokeCap.Round))
                drawLine(
                    color = accentTint,
                    start = Offset(w * 0.48f, h * 0.74f),
                    end = Offset(w * 0.54f, h * 0.50f),
                    strokeWidth = stroke * 0.9f,
                    cap = StrokeCap.Round
                )
            }

            "driver_glasses" -> {
                // Cabover Front Silhouette Emblem with Twin Crimson DRLs
                drawCircle(navy.copy(alpha = 0.08f), w * 0.44f, Offset(cx, cy))
                val cab = Path().apply {
                    moveTo(w * 0.26f, h * 0.30f)
                    lineTo(w * 0.74f, h * 0.30f)
                    lineTo(w * 0.78f, h * 0.72f)
                    lineTo(w * 0.22f, h * 0.72f)
                    close()
                }
                drawPath(cab, primaryTint, style = Stroke(stroke, join = StrokeJoin.Round))
                // Windshield
                drawRoundRect(
                    color = navy.copy(alpha = 0.25f),
                    topLeft = Offset(w * 0.30f, h * 0.36f),
                    size = Size(w * 0.40f, h * 0.16f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
                )
                // Twin V-shaped DRL headlights in BrandRed
                drawLine(accentTint, Offset(w * 0.27f, h * 0.62f), Offset(w * 0.38f, h * 0.65f), stroke * 1.1f, cap = StrokeCap.Round)
                drawLine(accentTint, Offset(w * 0.73f, h * 0.62f), Offset(w * 0.62f, h * 0.65f), stroke * 1.1f, cap = StrokeCap.Round)
            }

            "driver_captain" -> {
                // Crimson Heavy Fleet Crest + Winged V
                drawCircle(accentTint, w * 0.44f, Offset(cx, cy))
                drawCircle(MonochromeWhite.copy(alpha = 0.35f), w * 0.36f, Offset(cx, cy), style = Stroke(stroke * 0.65f))
                val wing = Path().apply {
                    moveTo(w * 0.28f, h * 0.40f)
                    lineTo(cx, h * 0.66f)
                    lineTo(w * 0.72f, h * 0.40f)
                }
                drawPath(wing, MonochromeWhite, style = Stroke(stroke * 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawCircle(warmAmber, w * 0.065f, Offset(cx, h * 0.33f))
            }

            "driver_steering" -> {
                // Precision Steering Wheel Emblem
                drawCircle(primaryTint.copy(alpha = 0.07f), w * 0.44f, Offset(cx, cy))
                drawCircle(primaryTint, w * 0.34f, Offset(cx, cy), style = Stroke(stroke * 1.3f))
                drawCircle(accentTint, w * 0.09f, Offset(cx, cy))
                drawLine(primaryTint, Offset(cx - w * 0.30f, cy - h * 0.02f), Offset(cx + w * 0.30f, cy - h * 0.02f), stroke * 1.05f, cap = StrokeCap.Round)
                drawLine(primaryTint, Offset(cx, cy + h * 0.09f), Offset(cx, cy + h * 0.32f), stroke * 1.05f, cap = StrokeCap.Round)
            }

            "driver_flame" -> {
                // Deep Navy Armor Shield with Gold/Red Core
                drawCircle(navy, w * 0.44f, Offset(cx, cy))
                val shield = Path().apply {
                    moveTo(cx, h * 0.21f)
                    lineTo(w * 0.74f, h * 0.35f)
                    lineTo(w * 0.66f, h * 0.71f)
                    lineTo(cx, h * 0.83f)
                    lineTo(w * 0.34f, h * 0.71f)
                    lineTo(w * 0.26f, h * 0.35f)
                    close()
                }
                drawPath(shield, warmAmber, style = Stroke(stroke * 1.05f, join = StrokeJoin.Round))
                drawLine(accentTint, Offset(cx - w * 0.11f, cy + h * 0.04f), Offset(cx, cy - h * 0.08f), stroke * 1.15f, cap = StrokeCap.Round)
                drawLine(accentTint, Offset(cx, cy - h * 0.08f), Offset(cx + w * 0.11f, cy + h * 0.04f), stroke * 1.15f, cap = StrokeCap.Round)
            }

            else -> {
                // driver_classic: Refined Hexagonal Compass Crest
                drawCircle(navy.copy(alpha = 0.07f), w * 0.44f, Offset(cx, cy))
                val r = w * 0.34f
                val hex = Path()
                for (i in 0..5) {
                    val angle = Math.toRadians(60.0 * i - 30.0)
                    val px = cx + (r * kotlin.math.cos(angle)).toFloat()
                    val py = cy + (r * kotlin.math.sin(angle)).toFloat()
                    if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                }
                hex.close()
                drawPath(hex, navy, style = Stroke(stroke, join = StrokeJoin.Round))
                val diamond = Path().apply {
                    moveTo(cx, cy - r * 0.56f)
                    lineTo(cx + r * 0.30f, cy)
                    lineTo(cx, cy + r * 0.56f)
                    lineTo(cx - r * 0.30f, cy)
                    close()
                }
                drawPath(diamond, warmOrange, style = Stroke(stroke * 0.85f, join = StrokeJoin.Round))
                drawCircle(accentTint, w * 0.065f, Offset(cx, cy))
            }
        }
    }
}
