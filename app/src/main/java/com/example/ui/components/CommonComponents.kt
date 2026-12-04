package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.PartStatus
import com.example.ui.navigation.BottomNavTab
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import kotlin.math.roundToInt

/**
 * Frosted glass studio canvas with soft Warm Autumn Glow ambient gradients in Light Mode and subtle depth in Dark Mode.
 */
@Composable
fun StudioAtmosphereBox(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable () -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val isLight = bgColor.luminance() > 0.5f
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .drawBehind {
                if (isLight) {
                    // Warm cream & amber ambient glow at top-end
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFEAE2B7).copy(alpha = 0.42f),
                                Color(0xFFFCBF49).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.08f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                    // Soft crimson blush at top-start
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFD62828).copy(alpha = 0.09f),
                                Color(0xFFF77F00).copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.18f),
                            radius = size.maxDimension * 0.50f
                        )
                    )
                    // Subtle deep-navy cool frost near lower half
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF003049).copy(alpha = 0.07f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.78f),
                            radius = size.maxDimension * 0.60f
                        )
                    )
                } else {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF003049).copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.82f, size.height * 0.10f),
                            radius = size.maxDimension * 0.58f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFD62828).copy(alpha = 0.09f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.15f, size.height * 0.25f),
                            radius = size.maxDimension * 0.45f
                        )
                    )
                }
            },
        contentAlignment = contentAlignment
    ) {
        content()
    }
}

@Composable
fun MatteCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    cornerRadius: Dp = 18.dp,
    shadowElevation: Dp? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val resolvedElevation = shadowElevation ?: if (isLight) 7.dp else 3.dp
    val shape = RoundedCornerShape(cornerRadius)
    val resolvedBorder = when {
        borderColor == Color.Transparent -> null
        isLight -> BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
        else -> BorderStroke(1.dp, borderColor)
    }
    Surface(
        modifier = modifier
            .shadow(
                elevation = resolvedElevation,
                shape = shape,
                ambientColor = Color(0xFF003049).copy(alpha = if (isLight) 0.14f else 0.40f),
                spotColor = Color(0xFF003049).copy(alpha = if (isLight) 0.16f else 0.45f)
            )
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = resolvedBorder,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun MatteSubCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    cornerRadius: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(
                elevation = if (isLight) 2.5.dp else 1.dp,
                shape = shape,
                ambientColor = Color(0xFF003049).copy(alpha = if (isLight) 0.10f else 0.30f),
                spotColor = Color(0xFF003049).copy(alpha = if (isLight) 0.12f else 0.35f)
            )
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun TintedIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    badgeSize: Dp = 38.dp,
    iconSize: Dp = 20.dp
) {
    val isNeutral = tint == MaterialTheme.colorScheme.onSurface || tint == MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(RoundedCornerShape(11.dp))
            .background(tint.copy(alpha = if (isNeutral) 0.09f else 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Thicker smooth remaining-life bar: starts bright Green when freshly serviced, shifts through
 * Warm Amber/Orange as due threshold nears, and turns strong Crimson Red when due/overdue.
 */
@Composable
fun ServiceHealthBar(
    usageProgress: Float,
    status: PartStatus,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val trackColor = if (isLight) {
        Color(0xFFE5E8F0)
    } else {
        Color(0xFF252C38)
    }
    // Remaining life fraction: freshly serviced -> 1.0 (full green); approaching due -> smaller; overdue -> 0.16 red warning bar
    val remaining = if (status == PartStatus.OVERDUE) {
        0.16f
    } else {
        (1f - usageProgress.coerceIn(0f, 0.92f)).coerceIn(0.14f, 1f)
    }

    val barBrush = when (status) {
        PartStatus.NORMAL -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF059669), Color(0xFF10B981), Color(0xFF34D399))
        )
        PartStatus.SOON -> Brush.horizontalGradient(
            colors = listOf(Color(0xFFF77F00), Color(0xFFFCBF49))
        )
        PartStatus.DUE -> Brush.horizontalGradient(
            colors = listOf(Color(0xFFD62828), Color(0xFFF77F00))
        )
        PartStatus.OVERDUE -> Brush.horizontalGradient(
            colors = listOf(Color(0xFFA81C1C), Color(0xFFD62828))
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(remaining)
                .height(12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(barBrush)
        )
    }
}

@Composable
fun SegmentedTickProgressBar(
    progress: Float,
    activeColor: Color,
    modifier: Modifier = Modifier,
    tickCount: Int = 26
) {
    val inactiveColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    val filledCount = (progress.coerceIn(0.05f, 1f) * tickCount).roundToInt().coerceIn(1, tickCount)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val totalWidth = size.width
        val slotWidth = totalWidth / tickCount
        val barWidth = (slotWidth * 0.48f).coerceAtLeast(2.6f)
        val barHeight = size.height
        for (i in 0 until tickCount) {
            val visualIndexFromRight = tickCount - 1 - i
            val isActive = visualIndexFromRight < filledCount
            val x = i * slotWidth + (slotWidth - barWidth) / 2f
            drawRoundRect(
                color = if (isActive) activeColor else inactiveColor,
                topLeft = Offset(x, 0f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun OrangePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.35f),
            disabledContentColor = contentColor.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MatteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    isError: Boolean = false,
    suffixText: String? = null,
    testTag: String? = null
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val containerFill = if (isLight) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline

    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (keyboardType == KeyboardType.Number || keyboardType == KeyboardType.Decimal) {
                val english = input.toEnglishDigits()
                val filtered = if (keyboardType == KeyboardType.Number) {
                    english.filter { it.isDigit() }
                } else {
                    english.filter { it.isDigit() || it == '.' }
                }
                onValueChange(filtered)
            } else {
                onValueChange(input)
            }
        },
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar.copy(alpha = 0.6f)) }
        } else null,
        suffix = suffixText?.let {
            { Text(it, style = MaterialTheme.typography.labelMedium, color = onSurfaceVar) }
        },
        singleLine = singleLine,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerFill,
            unfocusedContainerColor = containerFill,
            focusedBorderColor = primary,
            unfocusedBorderColor = outline,
            errorBorderColor = PartStatus.OVERDUE.color,
            focusedTextColor = onSurface,
            unfocusedTextColor = onSurface,
            focusedLabelColor = primary,
            unfocusedLabelColor = onSurfaceVar,
            cursorColor = primary
        ),
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
fun StatusPillBadge(
    status: PartStatus,
    modifier: Modifier = Modifier,
    customText: String? = null
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(status.color.copy(alpha = 0.13f))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.5.dp)
                    .clip(CircleShape)
                    .background(status.color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = customText ?: status.persianLabel,
                style = MaterialTheme.typography.labelSmall,
                color = status.color,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * Custom rounded-stroke outline icons for bottom navigation (matching friendly thick-stroke minimalist style).
 */
@Composable
private fun RoundedNavIcon(
    tab: BottomNavTab,
    tint: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(23.dp)) {
        val w = size.width
        val h = size.height
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = if (isSelected) 2.5.dp.toPx() else 2.2.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        )

        when (tab) {
            BottomNavTab.HOME -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.15f, h * 0.44f)
                    quadraticTo(w * 0.50f, h * 0.08f, w * 0.85f, h * 0.44f)
                    lineTo(w * 0.85f, h * 0.76f)
                    quadraticTo(w * 0.85f, h * 0.88f, w * 0.72f, h * 0.88f)
                    lineTo(w * 0.28f, h * 0.88f)
                    quadraticTo(w * 0.15f, h * 0.88f, w * 0.15f, h * 0.76f)
                    close()
                }
                if (isSelected) {
                    drawPath(path, tint.copy(alpha = 0.22f))
                }
                drawPath(path, tint, style = stroke)
                // Inner rounded doorway
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.39f, h * 0.54f),
                    size = Size(w * 0.22f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
                    style = stroke
                )
            }

            BottomNavTab.CALENDAR -> {
                if (isSelected) {
                    drawRoundRect(
                        color = tint.copy(alpha = 0.20f),
                        topLeft = Offset(w * 0.14f, h * 0.20f),
                        size = Size(w * 0.72f, h * 0.68f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                    )
                }
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.20f),
                    size = Size(w * 0.72f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.33f, h * 0.10f), Offset(w * 0.33f, h * 0.25f), strokeWidth = stroke.width, cap = stroke.cap)
                drawLine(tint, Offset(w * 0.67f, h * 0.10f), Offset(w * 0.67f, h * 0.25f), strokeWidth = stroke.width, cap = stroke.cap)
                drawLine(tint, Offset(w * 0.16f, h * 0.43f), Offset(w * 0.84f, h * 0.43f), strokeWidth = stroke.width, cap = stroke.cap)
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.65f))
            }

            BottomNavTab.FINANCE -> {
                if (isSelected) {
                    drawRoundRect(
                        color = tint.copy(alpha = 0.20f),
                        topLeft = Offset(w * 0.12f, h * 0.22f),
                        size = Size(w * 0.76f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                    )
                }
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.22f),
                    size = Size(w * 0.76f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.14f, h * 0.44f), Offset(w * 0.86f, h * 0.44f), strokeWidth = stroke.width, cap = stroke.cap)
                drawLine(tint, Offset(w * 0.60f, h * 0.63f), Offset(w * 0.74f, h * 0.63f), strokeWidth = stroke.width, cap = stroke.cap)
            }

            BottomNavTab.PROFILE -> {
                val headCenter = Offset(w * 0.50f, h * 0.33f)
                if (isSelected) {
                    drawCircle(tint.copy(alpha = 0.22f), radius = w * 0.17f, center = headCenter)
                }
                drawCircle(tint, radius = w * 0.17f, center = headCenter, style = stroke)
                val body = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.20f, h * 0.86f)
                    cubicTo(w * 0.20f, h * 0.60f, w * 0.80f, h * 0.60f, w * 0.80f, h * 0.86f)
                }
                drawPath(body, tint, style = stroke)
            }

            BottomNavTab.ASSISTANT -> Unit
        }
    }
}

@Composable
fun FloatingBottomPillBar(
    currentTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val pillBg = if (isLight) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    val activeChipBg = MaterialTheme.colorScheme.secondary // Deep Navy on light, White on dark
    val activeChipContent = MaterialTheme.colorScheme.onSecondary
    val inactiveTint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .shadow(
                    elevation = if (isLight) 12.dp else 6.dp,
                    shape = RoundedCornerShape(31.dp),
                    ambientColor = Color(0xFF003049).copy(alpha = 0.18f),
                    spotColor = Color(0xFF003049).copy(alpha = 0.22f)
                ),
            shape = RoundedCornerShape(31.dp),
            color = pillBg,
            border = BorderStroke(
                width = 1.dp,
                color = if (isLight) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.outline
            ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val isMic = tab == BottomNavTab.ASSISTANT

                    if (isMic) {
                        Spacer(modifier = Modifier.width(68.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(width = 56.dp, height = 46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(if (isSelected) activeChipBg else Color.Transparent)
                                .clickable { onSelectTab(tab) }
                                .testTag(tab.testTag),
                            contentAlignment = Alignment.Center
                        ) {
                            RoundedNavIcon(
                                tab = tab,
                                tint = if (isSelected) activeChipContent else inactiveTint,
                                isSelected = isSelected
                            )
                        }
                    }
                }
            }
        }

        // Protruding Crimson Red Circular Microphone Button in center
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp)
                .size(64.dp)
                .shadow(
                    elevation = if (isLight) 12.dp else 8.dp,
                    shape = CircleShape,
                    ambientColor = BrandRed.copy(alpha = 0.45f),
                    spotColor = BrandRed.copy(alpha = 0.55f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(BrandRed, Color(0xFFF77F00))
                    )
                )
                .border(3.5.dp, bgColor, CircleShape)
                .clickable { onSelectTab(BottomNavTab.ASSISTANT) }
                .testTag(BottomNavTab.ASSISTANT.testTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Mic,
                contentDescription = BottomNavTab.ASSISTANT.label,
                tint = MonochromeWhite,
                modifier = Modifier.size(29.dp)
            )
        }
    }
}

@Composable
fun JalaliDatePickerDialog(
    initialDate: JalaliDate = JalaliCalendar.today(),
    onDismiss: () -> Unit,
    onConfirm: (JalaliDate) -> Unit
) {
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    var day by remember { mutableIntStateOf(initialDate.day) }

    val daysInMonth = JalaliCalendar.daysInMonth(year, month)
    if (day > daysInMonth) day = daysInMonth

    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surfaceColor,
        titleContentColor = onSurface,
        textContentColor = onSurface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "انتخاب تاریخ شمسی",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(subSurfaceColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { year -= 1 }) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "سال قبل", tint = onSurface)
                    }
                    Text(
                        text = "سال ${year.toString().toPersianDigits()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurface
                    )
                    IconButton(onClick = { year += 1 }) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "سال بعد", tint = onSurface)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(subSurfaceColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (month == 1) {
                            month = 12
                            year -= 1
                        } else month -= 1
                    }) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "ماه قبل", tint = onSurface)
                    }
                    Text(
                        text = JalaliCalendar.monthName(month),
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurface
                    )
                    IconButton(onClick = {
                        if (month == 12) {
                            month = 1
                            year += 1
                        } else month += 1
                    }) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "ماه بعد", tint = onSurface)
                    }
                }

                val dayList = (1..daysInMonth).toList()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.height(210.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(dayList) { d ->
                        val selected = d == day
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (selected) primary else subSurfaceColor)
                                .clickable { day = d },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = d.toString().toPersianDigits(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) onPrimary else onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Text(
                    text = "تاریخ انتخاب‌شده: ${JalaliDate(year, month, day).formatReadable()}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(JalaliDate(year, month, day)) },
                colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = onPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("تأیید")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = onSurfaceVar)
            }
        }
    )
}
