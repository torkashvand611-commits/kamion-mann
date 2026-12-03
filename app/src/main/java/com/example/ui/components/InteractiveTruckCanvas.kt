package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.domain.PartStatus
import com.example.domain.TruckPartType

enum class TruckViewAngle(val persianLabel: String) {
    SIDE_DRIVER("نمای چپ"),
    SIDE_PASSENGER("نمای راست")
}

private data class PartHotspotZone(
    val type: TruckPartType,
    val rect: Rect,
    val dotCenter: Offset
)

private const val TRUCK_IMAGE_ASPECT_RATIO = 1172f / 559f

@Composable
fun InteractiveTruckCard(
    truckTitle: String,
    truckSubtitle: String,
    overallStatus: PartStatus,
    partStatuses: Map<TruckPartType, PartStatus>,
    selectedPart: TruckPartType?,
    onSelectPart: (TruckPartType?) -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var viewAngle by remember { mutableStateOf(TruckViewAngle.SIDE_DRIVER) }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    val baseAlpha by animateFloatAsState(
        targetValue = if (selectedPart == null) 1f else 0.30f,
        animationSpec = tween(220),
        label = "truckBaseAlpha"
    )

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val subSurface = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val stageHighlightRing = MaterialTheme.colorScheme.surface

    MatteCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Minimal Header inside Truck Hero Card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = truckTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = selectedPart?.persianTitle ?: truckSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedPart != null) primary else onSurfaceVar,
                    fontWeight = if (selectedPart != null) FontWeight.SemiBold else FontWeight.Normal
                )
            }
            StatusPillBadge(status = overallStatus)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Photorealistic 3D Semi-Truck Monochrome Studio Stage
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(194.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = if (isLight) {
                            listOf(Color(0xFFFAFAFA), Color(0xFFF0F0F2))
                        } else {
                            listOf(Color(0xFF1A1A1E), Color(0xFF0E0E11))
                        }
                    )
                )
                .border(0.8.dp, outlineColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .testTag("interactive_truck_canvas"),
            contentAlignment = Alignment.Center
        ) {
            val fittedW = min(maxWidth, maxHeight * TRUCK_IMAGE_ASPECT_RATIO)
            val fittedH = fittedW / TRUCK_IMAGE_ASPECT_RATIO
            val isFlipped = viewAngle == TruckViewAngle.SIDE_PASSENGER

            Box(
                modifier = Modifier
                    .size(fittedW, fittedH)
                    .onSizeChanged { stageSize = it }
                    .pointerInput(viewAngle) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newZoom = (zoom * gestureZoom).coerceIn(1f, 2.2f)
                            zoom = newZoom
                            if (newZoom > 1f) {
                                val maxPanX = (size.width * (newZoom - 1f)) / 2f
                                val maxPanY = (size.height * (newZoom - 1f)) / 2f
                                panOffset = Offset(
                                    x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                    y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                )
                            } else {
                                panOffset = Offset.Zero
                            }
                        }
                    }
                    .pointerInput(viewAngle, zoom, panOffset, selectedPart) {
                        detectTapGestures { tap ->
                            if (stageSize.width == 0 || stageSize.height == 0) return@detectTapGestures
                            val center = Offset(stageSize.width / 2f, stageSize.height / 2f)
                            val localTap = Offset(
                                x = (tap.x - center.x - panOffset.x) / zoom + center.x,
                                y = (tap.y - center.y - panOffset.y) / zoom + center.y
                            )
                            val zones = computeTruckZones(
                                Size(stageSize.width.toFloat(), stageSize.height.toFloat()),
                                isFlipped
                            )
                            val matched = zones.lastOrNull { it.rect.contains(localTap) }?.type
                            if (matched != null) {
                                onSelectPart(if (selectedPart == matched) null else matched)
                            } else {
                                onSelectPart(null)
                            }
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = zoom,
                            scaleY = zoom,
                            translationX = panOffset.x,
                            translationY = panOffset.y
                        )
                ) {
                    // Ground contact shadow beneath tires
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = if (isLight) 0.16f else 0.45f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.50f, size.height * 0.94f),
                                radius = size.width * 0.46f
                            ),
                            topLeft = Offset(size.width * 0.08f, size.height * 0.86f),
                            size = Size(size.width * 0.84f, size.height * 0.15f)
                        )
                    }

                    // Base truck render (dims smoothly when a specific part is focused)
                    Image(
                        painter = painterResource(id = R.drawable.img_truck_side),
                        contentDescription = truckTitle,
                        contentScale = ContentScale.FillBounds,
                        alpha = baseAlpha,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = if (isFlipped) -1f else 1f)
                    )

                    // Sharp un-dimmed cutout for the selected part
                    if (selectedPart != null) {
                        Image(
                            painter = painterResource(id = R.drawable.img_truck_side),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    val selectedZones = computeTruckZones(size, isFlipped)
                                        .filter { it.type == selectedPart }
                                    val focusPath = Path().apply {
                                        selectedZones.forEach { zone ->
                                            addRoundRect(
                                                RoundRect(
                                                    rect = zone.rect,
                                                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                                )
                                            )
                                        }
                                    }
                                    clipPath(focusPath) {
                                        this@drawWithContent.drawContent()
                                    }
                                }
                                .graphicsLayer(scaleX = if (isFlipped) -1f else 1f)
                        )
                    }

                    // Interactive status markers & active focus highlight ring
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val zones = computeTruckZones(size, isFlipped)
                        if (selectedPart == null) {
                            val primaryDots = TruckPartType.entries.mapNotNull { part ->
                                zones.firstOrNull { it.type == part }
                            }
                            primaryDots.forEach { zone ->
                                val statusColor = (partStatuses[zone.type] ?: PartStatus.NORMAL).color
                                drawCircle(
                                    color = stageHighlightRing.copy(alpha = 0.92f),
                                    radius = 6.5.dp.toPx(),
                                    center = zone.dotCenter
                                )
                                drawCircle(
                                    color = statusColor,
                                    radius = 4.2.dp.toPx(),
                                    center = zone.dotCenter
                                )
                            }
                        } else {
                            val selectedStatusColor = (partStatuses[selectedPart] ?: PartStatus.NORMAL).color
                            zones.filter { it.type == selectedPart }.forEach { zone ->
                                val radius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                drawRoundRect(
                                    color = primary.copy(alpha = 0.12f),
                                    topLeft = zone.rect.topLeft,
                                    size = zone.rect.size,
                                    cornerRadius = radius
                                )
                                drawRoundRect(
                                    color = primary,
                                    topLeft = zone.rect.topLeft,
                                    size = zone.rect.size,
                                    cornerRadius = radius,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                drawCircle(
                                    color = stageHighlightRing,
                                    radius = 6.dp.toPx(),
                                    center = zone.dotCenter
                                )
                                drawCircle(
                                    color = selectedStatusColor,
                                    radius = 3.8.dp.toPx(),
                                    center = zone.dotCenter
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Orbix-style clean control bar: [ - + ]  [ Reset View ]  [ < > ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(subSurface)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallControlIcon(
                    icon = Icons.Outlined.Remove,
                    contentDescription = "کوچک‌نمایی",
                    tint = onSurface,
                    testTag = "truck_zoom_out",
                    onClick = {
                        zoom = (zoom - 0.25f).coerceAtLeast(1f)
                        if (zoom == 1f) panOffset = Offset.Zero
                    }
                )
                SmallControlIcon(
                    icon = Icons.Outlined.Add,
                    contentDescription = "بزرگ‌نمایی",
                    tint = onSurface,
                    testTag = "truck_zoom_in",
                    onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.2f) }
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(subSurface)
                    .clickable {
                        zoom = 1f
                        panOffset = Offset.Zero
                        onSelectPart(null)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("truck_reset_view"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "بازنشانی دید",
                    tint = onSurface,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "بازنشانی دید",
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurface
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(subSurface)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallControlIcon(
                    icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = "نمای قبلی",
                    tint = onSurface,
                    testTag = "truck_rotate_prev",
                    onClick = {
                        viewAngle = if (viewAngle == TruckViewAngle.SIDE_DRIVER) {
                            TruckViewAngle.SIDE_PASSENGER
                        } else {
                            TruckViewAngle.SIDE_DRIVER
                        }
                    }
                )
                SmallControlIcon(
                    icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                    contentDescription = "نمای بعدی",
                    tint = onSurface,
                    testTag = "truck_rotate_view",
                    onClick = {
                        viewAngle = if (viewAngle == TruckViewAngle.SIDE_DRIVER) {
                            TruckViewAngle.SIDE_PASSENGER
                        } else {
                            TruckViewAngle.SIDE_DRIVER
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Clean single-row horizontal selector strip (never wraps into messy rows!)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TruckPartType.entries) { part ->
                val status = partStatuses[part] ?: PartStatus.NORMAL
                val isSelected = selectedPart == part
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) primary else subSurface)
                        .border(
                            0.8.dp,
                            if (isSelected) primary else outlineColor,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectPart(if (isSelected) null else part) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("truck_part_chip_${part.name}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) onPrimary else status.color)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = part.shortTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) onPrimary else onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallControlIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun computeTruckZones(size: Size, isFlipped: Boolean): List<PartHotspotZone> {
    val w = size.width
    val h = size.height

    fun mirrorRect(rect: Rect): Rect = if (!isFlipped) rect else Rect(
        left = w - rect.right,
        top = rect.top,
        right = w - rect.left,
        bottom = rect.bottom
    )

    fun mirrorOffset(pt: Offset): Offset = if (!isFlipped) pt else Offset(w - pt.x, pt.y)

    return listOf(
        PartHotspotZone(
            type = TruckPartType.CABIN_DOCS,
            rect = mirrorRect(Rect(w * 0.02f, h * 0.05f, w * 0.36f, h * 0.56f)),
            dotCenter = mirrorOffset(Offset(w * 0.22f, h * 0.30f))
        ),
        PartHotspotZone(
            type = TruckPartType.DRIVETRAIN,
            rect = mirrorRect(Rect(w * 0.34f, h * 0.55f, w * 0.63f, h * 0.76f)),
            dotCenter = mirrorOffset(Offset(w * 0.44f, h * 0.66f))
        ),
        PartHotspotZone(
            type = TruckPartType.ENGINE,
            rect = mirrorRect(Rect(w * 0.01f, h * 0.48f, w * 0.21f, h * 0.88f)),
            dotCenter = mirrorOffset(Offset(w * 0.09f, h * 0.66f))
        ),
        PartHotspotZone(
            type = TruckPartType.FUEL,
            rect = mirrorRect(Rect(w * 0.64f, h * 0.66f, w * 0.80f, h * 0.86f)),
            dotCenter = mirrorOffset(Offset(w * 0.72f, h * 0.76f))
        ),
        PartHotspotZone(
            type = TruckPartType.TIRES,
            rect = mirrorRect(Rect(w * 0.20f, h * 0.70f, w * 0.33f, h * 0.98f)),
            dotCenter = mirrorOffset(Offset(w * 0.265f, h * 0.84f))
        ),
        PartHotspotZone(
            type = TruckPartType.TIRES,
            rect = mirrorRect(Rect(w * 0.49f, h * 0.68f, w * 0.61f, h * 0.93f)),
            dotCenter = mirrorOffset(Offset(w * 0.55f, h * 0.81f))
        ),
        PartHotspotZone(
            type = TruckPartType.TIRES,
            rect = mirrorRect(Rect(w * 0.79f, h * 0.64f, w * 0.94f, h * 0.88f)),
            dotCenter = mirrorOffset(Offset(w * 0.865f, h * 0.76f))
        ),
        PartHotspotZone(
            type = TruckPartType.BRAKES,
            rect = mirrorRect(Rect(w * 0.235f, h * 0.76f, w * 0.295f, h * 0.90f)),
            dotCenter = mirrorOffset(Offset(w * 0.265f, h * 0.83f))
        ),
        PartHotspotZone(
            type = TruckPartType.BRAKES,
            rect = mirrorRect(Rect(w * 0.525f, h * 0.73f, w * 0.578f, h * 0.86f)),
            dotCenter = mirrorOffset(Offset(w * 0.55f, h * 0.795f))
        ),
        PartHotspotZone(
            type = TruckPartType.BRAKES,
            rect = mirrorRect(Rect(w * 0.82f, h * 0.68f, w * 0.905f, h * 0.82f)),
            dotCenter = mirrorOffset(Offset(w * 0.865f, h * 0.75f))
        )
    )
}
