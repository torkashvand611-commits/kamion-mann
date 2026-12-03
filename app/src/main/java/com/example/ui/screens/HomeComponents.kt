package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.domain.ExpenseCategory
import com.example.domain.PartStatus
import com.example.domain.ServiceStatusSummary
import com.example.domain.TruckCatalog
import com.example.domain.TruckPartType
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.MatteSubCard
import com.example.ui.components.MatteTextField
import com.example.ui.components.OrangePrimaryButton
import com.example.util.JalaliCalendar
import com.example.util.formatNumber
import com.example.util.toPersianDigits
import kotlin.math.abs

private const val HOME_TRUCK_ASPECT_RATIO = 1172f / 559f

private data class HomeTruckZone(
    val type: TruckPartType,
    val rect: Rect
)

@Composable
fun TruckFolderHeroCard(
    brand: String,
    model: String,
    buildYear: Int,
    selectedPart: TruckPartType?,
    onSelectPart: (TruckPartType?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardBg = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val mutedInk = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outline

    val folderShape = remember {
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val tabTopY = 40f * (size.height / 245f).coerceIn(0.8f, 1.4f)
            val tabEndX = w * 0.57f
            val curveSpan = w * 0.065f
            val r = 24f * (size.width / 360f).coerceIn(0.85f, 1.35f)

            moveTo(r, 0f)
            lineTo(tabEndX - r * 0.8f, 0f)
            cubicTo(
                tabEndX + curveSpan * 0.25f, 0f,
                tabEndX + curveSpan * 0.35f, tabTopY,
                tabEndX + curveSpan, tabTopY
            )
            lineTo(w - r, tabTopY)
            quadraticTo(w, tabTopY, w, tabTopY + r)
            lineTo(w, h - r)
            quadraticTo(w, h, w - r, h)
            lineTo(r, h)
            quadraticTo(0f, h, 0f, h - r)
            lineTo(0f, r)
            quadraticTo(0f, 0f, r, 0f)
            close()
        }
    }

    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    val yearLabel = buildYear.toString().toPersianDigits()
    val modelTabLabel = "$brand $model ، $yearLabel"

    Box(modifier = modifier.fillMaxWidth()) {
        // Upper-right cutout title "کامیون" sitting outside the stepped folder contour
        Text(
            text = "کامیون",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = ink,
            modifier = Modifier
                .align(Alignment.TopStart) // Start in RTL = top-right edge
                .padding(top = 4.dp, start = 8.dp)
        )

        // Main white folder card with raised top-left tab
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(242.dp)
                .shadow(
                    elevation = if (isLight) 4.dp else 0.dp,
                    shape = folderShape,
                    clip = false
                )
                .clip(folderShape)
                .background(cardBg)
                .drawWithContent {
                    drawContent()
                    // Crisp hairline folder contour
                    val w = size.width
                    val h = size.height
                    val tabTopY = 40f * (size.height / 245f).coerceIn(0.8f, 1.4f)
                    val tabEndX = w * 0.57f
                    val curveSpan = w * 0.065f
                    val r = 24f * (size.width / 360f).coerceIn(0.85f, 1.35f)
                    val borderPath = Path().apply {
                        moveTo(r, 0f)
                        lineTo(tabEndX - r * 0.8f, 0f)
                        cubicTo(
                            tabEndX + curveSpan * 0.25f, 0f,
                            tabEndX + curveSpan * 0.35f, tabTopY,
                            tabEndX + curveSpan, tabTopY
                        )
                        lineTo(w - r, tabTopY)
                        quadraticTo(w, tabTopY, w, tabTopY + r)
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
                        color = outline.copy(alpha = 0.85f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
        ) {
            // Left raised tab text: Brand + Model + Year
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd) // End in RTL = top-left raised tab
                    .fillMaxWidth(0.56f)
                    .height(40.dp)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = modelTabLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Realistic interactive truck centered inside the white folder card body
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 42.dp, start = 18.dp, end = 18.dp, bottom = 14.dp)
                    .testTag("interactive_truck_canvas"),
                contentAlignment = Alignment.Center
            ) {
                val fittedW = min(maxWidth, maxHeight * HOME_TRUCK_ASPECT_RATIO)
                val fittedH = fittedW / HOME_TRUCK_ASPECT_RATIO

                Box(
                    modifier = Modifier
                        .size(fittedW, fittedH)
                        .onSizeChanged { stageSize = it }
                        .pointerInput(selectedPart) {
                            detectTapGestures { tap ->
                                if (stageSize.width == 0 || stageSize.height == 0) return@detectTapGestures
                                val zones = computeSimpleTruckZones(
                                    Size(stageSize.width.toFloat(), stageSize.height.toFloat())
                                )
                                val matched = zones.lastOrNull { it.rect.contains(tap) }?.type
                                onSelectPart(if (matched != null && selectedPart != matched) matched else null)
                            }
                        }
                ) {
                    // Subtle soft ground shadow under wheels
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = if (isLight) 0.14f else 0.42f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.50f, size.height * 0.94f),
                                radius = size.width * 0.46f
                            ),
                            topLeft = Offset(size.width * 0.08f, size.height * 0.86f),
                            size = Size(size.width * 0.84f, size.height * 0.15f)
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.img_truck_side),
                        contentDescription = modelTabLabel,
                        contentScale = ContentScale.FillBounds,
                        alpha = if (selectedPart == null) 1f else 0.35f,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (selectedPart != null) {
                        Image(
                            painter = painterResource(id = R.drawable.img_truck_side),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    val selectedZones = computeSimpleTruckZones(size)
                                        .filter { it.type == selectedPart }
                                    val focusPath = Path().apply {
                                        selectedZones.forEach { zone ->
                                            addRoundRect(
                                                RoundRect(
                                                    rect = zone.rect,
                                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                                                )
                                            )
                                        }
                                    }
                                    clipPath(focusPath) {
                                        this@drawWithContent.drawContent()
                                    }
                                }
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            computeSimpleTruckZones(size)
                                .filter { it.type == selectedPart }
                                .forEach { zone ->
                                    drawRoundRect(
                                        color = ink,
                                        topLeft = zone.rect.topLeft,
                                        size = zone.rect.size,
                                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                        style = Stroke(width = 1.6.dp.toPx())
                                    )
                                }
                        }
                    }
                }

                if (selectedPart != null) {
                    Text(
                        text = selectedPart.persianTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedInk,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeQuickActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardBg = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, outline.copy(alpha = 0.85f)),
        shadowElevation = if (isLight) 2.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = ink,
                modifier = Modifier.size(30.dp)
            )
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
    val trackBg = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, outline.copy(alpha = 0.85f)),
        shadowElevation = if (isLight) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Right circular monochrome icon badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(trackBg)
                    .border(1.2.dp, ink.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDocument) Icons.Outlined.Description else Icons.Outlined.Build,
                    contentDescription = title,
                    tint = ink,
                    modifier = Modifier.size(21.dp)
                )
            }

            // Center title + previous km & previous date rows
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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

            // Left clean black progress bar + remaining counter
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.width(86.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(trackBg)
                        .border(0.6.dp, outline, RoundedCornerShape(4.dp))
                ) {
                    val clamped = progressFraction.coerceIn(0.08f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(clamped)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(ink)
                    )
                }
                Text(
                    text = remainingValueText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ink,
                    maxLines = 1
                )
            }
        }
    }
}

fun formatServiceRemainingShort(summary: ServiceStatusSummary): String {
    val remKm = summary.remainingKm
    val remDays = summary.remainingDays
    return when {
        remKm != null && remKm < 0 -> "${formatNumber(abs(remKm))}- کم"
        remKm != null -> "${formatNumber(remKm)} کم"
        remDays != null && remDays < 0 -> "${abs(remDays).toString().toPersianDigits()} روز تأخیر"
        remDays != null -> "${remDays.toString().toPersianDigits()} روز"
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
    val onPrimary = MaterialTheme.colorScheme.onPrimary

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
            MatteTextField(value = title, onValueChange = { title = it }, label = "عنوان هزینه", placeholder = "مثلاً تعویض فیلتر")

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
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "مبلغ (تومان)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteTextField(
                    value = odoText,
                    onValueChange = { odoText = it },
                    label = "کیلومتر",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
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
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && amt > 0L) {
                        onSave(title.trim(), category, amt, dateMillis, odoText.toLongOrNull())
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
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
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

private fun computeSimpleTruckZones(size: Size): List<HomeTruckZone> {
    val w = size.width
    val h = size.height
    return listOf(
        HomeTruckZone(TruckPartType.CABIN_DOCS, Rect(w * 0.02f, h * 0.05f, w * 0.36f, h * 0.56f)),
        HomeTruckZone(TruckPartType.DRIVETRAIN, Rect(w * 0.34f, h * 0.55f, w * 0.63f, h * 0.76f)),
        HomeTruckZone(TruckPartType.ENGINE, Rect(w * 0.01f, h * 0.48f, w * 0.21f, h * 0.88f)),
        HomeTruckZone(TruckPartType.FUEL, Rect(w * 0.64f, h * 0.66f, w * 0.80f, h * 0.86f)),
        HomeTruckZone(TruckPartType.TIRES, Rect(w * 0.20f, h * 0.70f, w * 0.33f, h * 0.98f)),
        HomeTruckZone(TruckPartType.TIRES, Rect(w * 0.49f, h * 0.68f, w * 0.61f, h * 0.93f)),
        HomeTruckZone(TruckPartType.TIRES, Rect(w * 0.79f, h * 0.64f, w * 0.94f, h * 0.88f)),
        HomeTruckZone(TruckPartType.BRAKES, Rect(w * 0.235f, h * 0.76f, w * 0.295f, h * 0.90f))
    )
}
