package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DiscFull
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TireRepair
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.domain.ExpenseCategory
import com.example.domain.PartStatus
import com.example.domain.ServiceStatusSummary
import com.example.domain.TrailerType
import com.example.domain.TruckCatalog
import com.example.domain.TruckPartType
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.MatteSubCard
import com.example.ui.components.MatteTextField
import com.example.ui.components.OnboardingBrandCatalog
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.ServiceHealthBar
import com.example.ui.theme.BrandRed
import com.example.ui.theme.NavyInk
import com.example.util.JalaliCalendar
import com.example.util.formatNumber
import com.example.util.formatToman
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import kotlin.math.abs

private const val HOME_TRUCK_ASPECT_RATIO = 2.15f

fun serviceIconForItem(
    title: String,
    partType: String? = null,
    isDocument: Boolean = false
): ImageVector {
    val clean = title.trim()
    return when {
        clean.contains("روغن") -> Icons.Outlined.WaterDrop
        clean.contains("فیلتر") -> Icons.Outlined.FilterAlt
        clean.contains("لنت") || clean.contains("ترمز") || partType == TruckPartType.BRAKES.name ->
            Icons.Outlined.DiscFull
        clean.contains("لاستیک") || clean.contains("تایر") || partType == TruckPartType.TIRES.name ->
            Icons.Outlined.TireRepair
        clean.contains("باتری") || clean.contains("برق") -> Icons.Outlined.BatteryChargingFull
        clean.contains("گیربکس") || clean.contains("دیفرانسیل") || partType == TruckPartType.DRIVETRAIN.name ->
            Icons.Outlined.Settings
        clean.contains("گازوئیل") || clean.contains("سوخت") || clean.contains("باک") || partType == TruckPartType.FUEL.name ->
            Icons.Outlined.LocalGasStation
        clean.contains("سلامت") -> Icons.Outlined.HealthAndSafety
        clean.contains("چک") || clean.contains("قسط") || clean.contains("حقوق") -> Icons.Outlined.Payments
        clean.contains("بیمه") || clean.contains("معاینه") || clean.contains("گواهینامه") || clean.contains("کارت") ->
            Icons.Outlined.VerifiedUser
        isDocument -> Icons.Outlined.Description
        else -> Icons.Outlined.Build
    }
}

@Composable
fun TruckFolderHeroCard(
    brand: String,
    model: String,
    buildYear: Int,
    trailerType: String,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardBg = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.outline
    val density = LocalDensity.current

    val cutoutHeightDp = 42.dp
    val cornerDp = 24.dp
    val folderShape = remember(density) {
        val cutoutPx = with(density) { cutoutHeightDp.toPx() }
        val rPx = with(density) { cornerDp.toPx() }
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val tabEndX = w * 0.54f
            val curveSpan = w * 0.08f
            val r = rPx.coerceAtMost(h * 0.14f)

            moveTo(r, 0f)
            lineTo(tabEndX - r * 0.7f, 0f)
            cubicTo(
                tabEndX + curveSpan * 0.25f, 0f,
                tabEndX + curveSpan * 0.35f, cutoutPx,
                tabEndX + curveSpan, cutoutPx
            )
            lineTo(w - r, cutoutPx)
            quadraticTo(w, cutoutPx, w, cutoutPx + r)
            lineTo(w, h - r)
            quadraticTo(w, h, w - r, h)
            lineTo(r, h)
            quadraticTo(0f, h, 0f, h - r)
            lineTo(0f, r)
            quadraticTo(0f, 0f, r, 0f)
            close()
        }
    }

    val trailer = remember(trailerType) { TrailerType.fromString(trailerType) }
    val englishBrand = remember(brand) { OnboardingBrandCatalog.englishTitleForBrand(brand) }
    val englishSpecsHeader = remember(englishBrand, model, buildYear) {
        val cleanModel = model.ifBlank { "" }
        if (cleanModel.isNotBlank()) "$englishBrand $cleanModel  •  $buildYear" else "$englishBrand  •  $buildYear"
    }

    Box(modifier = modifier.fillMaxWidth()) {
        // Main elevated folder card with stepped left tab
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(254.dp)
                .shadow(
                    elevation = if (isLight) 11.dp else 4.dp,
                    shape = folderShape,
                    clip = false,
                    ambientColor = NavyInk.copy(alpha = if (isLight) 0.16f else 0.45f),
                    spotColor = NavyInk.copy(alpha = if (isLight) 0.20f else 0.55f)
                )
                .clip(folderShape)
                .background(cardBg)
                .drawWithContent {
                    drawContent()
                    val w = size.width
                    val h = size.height
                    val cutoutPx = cutoutHeightDp.toPx()
                    val tabEndX = w * 0.54f
                    val curveSpan = w * 0.08f
                    val r = cornerDp.toPx().coerceAtMost(h * 0.14f)
                    val borderPath = Path().apply {
                        moveTo(r, 0f)
                        lineTo(tabEndX - r * 0.7f, 0f)
                        cubicTo(
                            tabEndX + curveSpan * 0.25f, 0f,
                            tabEndX + curveSpan * 0.35f, cutoutPx,
                            tabEndX + curveSpan, cutoutPx
                        )
                        lineTo(w - r, cutoutPx)
                        quadraticTo(w, cutoutPx, w, cutoutPx + r)
                        lineTo(w, h - r)
                        quadraticTo(w, h, w - r, h)
                        lineTo(r, h)
                        quadraticTo(0f, h, 0f, h - r)
                        lineTo(0f, r)
                        quadraticTo(0f, 0f, r, 0f)
                        close()
                    }
                    drawPath(
                        path = borderPath,
                        color = if (isLight) Color.White.copy(alpha = 0.90f) else outline.copy(alpha = 0.85f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
        ) {
            // Left raised tab content (English Trailer Type tag)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd) // End in RTL = physical top-left raised tab
                    .fillMaxWidth(0.54f)
                    .height(cutoutHeightDp)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BrandRed)
                        )
                        Text(
                            text = trailer.englishTitle.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Inside card body: English Truck Specs Header directly above the studio truck render
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = cutoutHeightDp + 6.dp, start = 16.dp, end = 16.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isLight) NavyInk.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f)
                            )
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = englishSpecsHeader,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("hero_truck_image_box"),
                    contentAlignment = Alignment.Center
                ) {
                    val fittedW = min(maxWidth, maxHeight * HOME_TRUCK_ASPECT_RATIO)
                    val fittedH = fittedW / HOME_TRUCK_ASPECT_RATIO

                    Box(
                        modifier = Modifier.size(fittedW, fittedH),
                        contentAlignment = Alignment.Center
                    ) {
                        // Soft studio lighting + ground shadow under wheels
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (!isLight) {
                                drawOval(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.14f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * 0.50f, size.height * 0.52f),
                                        radius = size.width * 0.55f
                                    ),
                                    topLeft = Offset(size.width * 0.04f, size.height * 0.05f),
                                    size = Size(size.width * 0.92f, size.height * 0.85f)
                                )
                            }
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        NavyInk.copy(alpha = if (isLight) 0.16f else 0.48f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.50f, size.height * 0.93f),
                                    radius = size.width * 0.45f
                                ),
                                topLeft = Offset(size.width * 0.08f, size.height * 0.85f),
                                size = Size(size.width * 0.84f, size.height * 0.14f)
                            )
                        }

                        Image(
                            painter = painterResource(id = trailer.heroDrawableRes()),
                            contentDescription = englishSpecsHeader,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Upper-right cutout title "کامیون" cleanly positioned INSIDE the 42dp open cutout (never hidden!)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart) // Start in RTL = top-right physical edge
                .fillMaxWidth(0.38f)
                .height(cutoutHeightDp)
                .padding(start = 8.dp, bottom = 2.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "کامیون",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = ink,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HomeQuickActionTile(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardBg = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = modifier
            .height(108.dp)
            .shadow(
                elevation = if (isLight) 7.dp else 3.dp,
                shape = shape,
                ambientColor = NavyInk.copy(alpha = if (isLight) 0.13f else 0.35f),
                spotColor = NavyInk.copy(alpha = if (isLight) 0.16f else 0.42f)
            )
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = cardBg,
        border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun UpcomingServiceOrReminderCard(
    title: String,
    partType: String?,
    status: PartStatus,
    primaryLabel: String?,
    primaryValue: String?,
    secondaryLabel: String,
    secondaryValue: String,
    remainingValueText: String,
    progressFraction: Float,
    isDocument: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardBg = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val mutedInk = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(22.dp)
    val icon = remember(title, partType, isDocument) {
        serviceIconForItem(title = title, partType = partType, isDocument = isDocument)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isLight) 7.dp else 3.dp,
                shape = shape,
                ambientColor = NavyInk.copy(alpha = if (isLight) 0.14f else 0.38f),
                spotColor = NavyInk.copy(alpha = if (isLight) 0.17f else 0.45f)
            )
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = cardBg,
        border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(status.color.copy(alpha = 0.13f))
                        .border(1.dp, status.color.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = status.color,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!primaryLabel.isNullOrBlank() && !primaryValue.isNullOrBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = primaryLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedInk
                            )
                            Text(
                                text = primaryValue,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ink
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = secondaryLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedInk
                        )
                        Text(
                            text = secondaryValue,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ink
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(status.color.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = remainingValueText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = status.color,
                        maxLines = 1
                    )
                }
            }

            ServiceHealthBar(
                usageProgress = progressFraction,
                status = status,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

fun formatServiceRemainingShort(summary: ServiceStatusSummary): String {
    val remKm = summary.remainingKm
    val remDays = summary.remainingDays
    return when {
        remKm != null && remKm < 0 -> "${formatNumber(abs(remKm))} کیلومتر تأخیر"
        remKm != null -> "${formatNumber(remKm)} کیلومتر"
        remDays != null && remDays < 0 -> "${formatNumber(abs(remDays))} روز تأخیر"
        remDays != null -> "${formatNumber(remDays)} روز"
        else -> "ثبت شده"
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeQuickAddExpenseSheet(
    currentOdometerKm: Long,
    onDismiss: () -> Unit,
    onSave: (title: String, category: ExpenseCategory, amount: Long, dateMillis: Long, odometerKm: Long?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.SERVICE) }
    var amountText by remember { mutableStateOf("") }
    var odoText by remember { mutableStateOf(currentOdometerKm.toString()) }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromMillis(dateMillis),
            onDismiss = { showDatePicker = false },
            onConfirm = { dateMillis = JalaliCalendar.toMillis(it); showDatePicker = false }
        )
    }

    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val subSurface = MaterialTheme.colorScheme.surfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ثبت هزینه جدید", style = MaterialTheme.typography.titleLarge)
            MatteTextField(value = title, onValueChange = { title = it }, label = "عنوان هزینه", placeholder = "مثلاً تعویض فیلتر یا حقوق راننده")

            Text("دسته‌بندی", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ExpenseCategory.entries.forEach { cat ->
                    val active = cat == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) MaterialTheme.colorScheme.secondary else subSurface)
                            .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { category = cat }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            cat.persianTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onSecondary else onSurface
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(
                    value = amountText.toPersianDigits(),
                    onValueChange = { amountText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "مبلغ (تومان)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteTextField(
                    value = odoText.toPersianDigits(),
                    onValueChange = { odoText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "کیلومتر",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            amountText.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let { parsed ->
                Text(
                    text = "مبلغ: ${formatToman(parsed)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(JalaliCalendar.fromMillis(dateMillis).formatNumeric(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                }
            }

            OrangePrimaryButton(
                text = "ذخیره هزینه",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                onClick = {
                    val amt = amountText.toEnglishDigits().toLongOrNull() ?: 0L
                    val cleanTitle = title.trim().ifBlank { category.persianTitle }
                    if (amt > 0L) {
                        onSave(cleanTitle, category, amt, dateMillis, odoText.toEnglishDigits().toLongOrNull())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeQuickAddReminderSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, expiryMillis: Long) -> Unit
) {
    var selectedTitle by remember { mutableStateOf(TruckCatalog.defaultDocuments.first()) }
    var customTitle by remember { mutableStateOf("") }
    var expiryMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromMillis(expiryMillis),
            onDismiss = { showDatePicker = false },
            onConfirm = { expiryMillis = JalaliCalendar.toMillis(it); showDatePicker = false }
        )
    }

    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val subSurface = MaterialTheme.colorScheme.surfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ثبت یادآور جدید", style = MaterialTheme.typography.titleLarge)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (TruckCatalog.defaultDocuments + "یادآور دلخواه").forEach { item ->
                    val active = selectedTitle == item
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) MaterialTheme.colorScheme.secondary else subSurface)
                            .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedTitle = item }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            item,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onSecondary else onSurface
                        )
                    }
                }
            }

            if (selectedTitle == "یادآور دلخواه") {
                MatteTextField(value = customTitle, onValueChange = { customTitle = it }, label = "عنوان یادآور")
            }

            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ سررسید / انقضا", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(
                        JalaliCalendar.fromMillis(expiryMillis).formatReadable(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = onSurface
                    )
                }
            }

            OrangePrimaryButton(
                text = "ثبت یادآور",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                onClick = {
                    val finalTitle = if (selectedTitle == "یادآور دلخواه") customTitle.trim() else selectedTitle
                    if (finalTitle.isNotBlank()) {
                        onSave(finalTitle, expiryMillis)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
