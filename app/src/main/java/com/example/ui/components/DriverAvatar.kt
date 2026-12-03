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
        val stroke = (w * 0.055f).coerceAtLeast(1.8f)

        when (avatarId) {
            "driver_cap" -> {
                // Driver with red trucker cap
                drawCircle(primaryTint.copy(alpha = 0.08f), w * 0.44f, Offset(cx, cy))
                // Shoulders
                drawArc(
                    color = primaryTint,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.64f),
                    size = Size(w * 0.64f, h * 0.56f),
                    style = Stroke(stroke * 1.1f, cap = StrokeCap.Round)
                )
                // Head
                drawCircle(primaryTint, w * 0.17f, Offset(cx, h * 0.44f), style = Stroke(stroke))
                // Cap dome + visor in crimson red
                drawArc(
                    color = accentTint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.19f, h * 0.21f),
                    size = Size(w * 0.38f, h * 0.28f)
                )
                drawLine(
                    color = accentTint,
                    start = Offset(cx - w * 0.18f, h * 0.35f),
                    end = Offset(cx + w * 0.26f, h * 0.35f),
                    strokeWidth = stroke * 1.15f,
                    cap = StrokeCap.Round
                )
            }

            "driver_glasses" -> {
                // Cool trucker with shades
                drawCircle(accentTint.copy(alpha = 0.10f), w * 0.44f, Offset(cx, cy))
                drawArc(
                    color = primaryTint,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.65f),
                    size = Size(w * 0.64f, h * 0.54f),
                    style = Stroke(stroke * 1.1f, cap = StrokeCap.Round)
                )
                drawCircle(primaryTint, w * 0.18f, Offset(cx, h * 0.43f), style = Stroke(stroke))
                // Sunglasses lenses
                drawRect(accentTint, Offset(cx - w * 0.15f, h * 0.38f), Size(w * 0.12f, h * 0.08f))
                drawRect(accentTint, Offset(cx + w * 0.03f, h * 0.38f), Size(w * 0.12f, h * 0.08f))
                drawLine(primaryTint, Offset(cx - w * 0.03f, h * 0.41f), Offset(cx + w * 0.03f, h * 0.41f), stroke * 0.8f)
            }

            "driver_captain" -> {
                // Bold emblem avatar in Red & White/Black
                drawCircle(accentTint, w * 0.44f, Offset(cx, cy))
                drawCircle(MonochromeWhite, w * 0.14f, Offset(cx, h * 0.37f))
                drawArc(
                    color = MonochromeWhite,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = true,
                    topLeft = Offset(w * 0.20f, h * 0.58f),
                    size = Size(w * 0.60f, h * 0.50f)
                )
            }

            "driver_steering" -> {
                // Steering wheel trucker avatar
                drawCircle(primaryTint, w * 0.36f, Offset(cx, cy), style = Stroke(stroke * 1.3f))
                drawCircle(accentTint, w * 0.09f, Offset(cx, cy))
                drawLine(primaryTint, Offset(cx - w * 0.32f, cy - h * 0.02f), Offset(cx + w * 0.32f, cy - h * 0.02f), stroke * 1.1f, cap = StrokeCap.Round)
                drawLine(primaryTint, Offset(cx, cy + h * 0.08f), Offset(cx, cy + h * 0.34f), stroke * 1.1f, cap = StrokeCap.Round)
            }

            "driver_flame" -> {
                // Highway shield star
                drawCircle(MonochromeBlack, w * 0.44f, Offset(cx, cy))
                val shield = Path().apply {
                    moveTo(cx, h * 0.20f)
                    lineTo(w * 0.74f, h * 0.34f)
                    lineTo(w * 0.66f, h * 0.72f)
                    lineTo(cx, h * 0.84f)
                    lineTo(w * 0.34f, h * 0.72f)
                    lineTo(w * 0.26f, h * 0.34f)
                    close()
                }
                drawPath(shield, accentTint, style = Stroke(stroke * 1.05f, join = StrokeJoin.Round))
                drawCircle(MonochromeWhite, w * 0.09f, Offset(cx, cy))
            }

            else -> {
                // driver_classic: Clean minimal user silhouette with crimson accent ring
                drawCircle(accentTint.copy(alpha = 0.09f), w * 0.44f, Offset(cx, cy))
                drawCircle(primaryTint, w * 0.145f, Offset(cx, h * 0.37f), style = Stroke(stroke * 1.05f))
                drawArc(
                    color = accentTint,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.57f),
                    size = Size(w * 0.60f, h * 0.52f),
                    style = Stroke(stroke * 1.15f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
