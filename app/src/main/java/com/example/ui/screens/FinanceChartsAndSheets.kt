package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ExpenseCategory
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.MatteTextField
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRedDark
import com.example.ui.theme.MonochromeWhite
import com.example.ui.theme.NavyInk
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmOrange
import com.example.util.JalaliCalendar
import com.example.util.formatKm
import com.example.util.formatToman
import com.example.util.formatTomanShort
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits

data class SpendDonutSlice(
    val label: String,
    val amountToman: Long,
    val color: Color
)

@Composable
fun FinanceNetWorthHeroCard(
    netBalanceToman: Long,
    totalIncomeToman: Long,
    totalExpenseToman: Long,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onAddFuel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = NavyInk.copy(alpha = 0.28f),
                spotColor = BrandRed.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        NavyInk,
                        Color(0xFF0B4666),
                        BrandRedDark
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تراز حساب‌وکتاب کل",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmCream.copy(alpha = 0.90f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MonochromeWhite.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (netBalanceToman >= 0L) "مثبت" else "بدهکار / منفی",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (netBalanceToman >= 0L) WarmAmber else MonochromeWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = formatToman(netBalanceToman),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = MonochromeWhite
            )

            Text(
                text = "درآمد کل: ${formatToman(totalIncomeToman)}  •  هزینه کل: ${formatToman(totalExpenseToman)}",
                style = MaterialTheme.typography.bodySmall,
                color = WarmCream.copy(alpha = 0.92f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroPillAction(
                    label = "ثبت درآمد",
                    icon = Icons.Outlined.AccountBalanceWallet,
                    onClick = onAddIncome,
                    testTag = "finance_hero_add_income",
                    modifier = Modifier.weight(1f)
                )
                HeroPillAction(
                    label = "هزینه / حقوق",
                    icon = Icons.Outlined.ReceiptLong,
                    onClick = onAddExpense,
                    testTag = "finance_hero_add_expense",
                    modifier = Modifier.weight(1f)
                )
                HeroPillAction(
                    label = "سوخت",
                    icon = Icons.Outlined.LocalGasStation,
                    onClick = onAddFuel,
                    testTag = "finance_hero_add_fuel",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroPillAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MonochromeWhite.copy(alpha = 0.16f))
            .border(1.dp, MonochromeWhite.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = MonochromeWhite, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MonochromeWhite,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpendingBreakdownDonutCard(
    serviceExpenseToman: Long,
    fuelExpenseToman: Long,
    salaryExpenseToman: Long,
    otherExpenseToman: Long,
    totalExpenseToman: Long
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    val slices = remember(serviceExpenseToman, fuelExpenseToman, salaryExpenseToman, otherExpenseToman, isLight) {
        listOf(
            SpendDonutSlice("خرج سرویس‌ها", serviceExpenseToman, BrandRed),
            SpendDonutSlice("سوخت", fuelExpenseToman, WarmOrange),
            SpendDonutSlice("حقوق", salaryExpenseToman, if (isLight) NavyInk else Color(0xFF38BDF8)),
            SpendDonutSlice("سایر", otherExpenseToman, WarmAmber)
        )
    }

    var startAnim by remember { mutableStateOf(false) }
    LaunchedEffect(totalExpenseToman) { startAnim = true }
    val sweepProgress by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "donutSweep"
    )

    MatteCard(cornerRadius = 22.dp, contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "تفکیک هزینه‌ها",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = onSurface
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(134.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(122.dp)) {
                    val strokePx = 18.dp.toPx()
                    val activeSlices = slices.filter { it.amountToman > 0L }
                    val sumPositive = activeSlices.sumOf { it.amountToman }.coerceAtLeast(1L)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    if (activeSlices.isNotEmpty()) {
                        var currentStart = -90f
                        val totalSweep = 360f * sweepProgress
                        activeSlices.forEach { slice ->
                            val rawAngle = (slice.amountToman.toFloat() / sumPositive.toFloat()) * totalSweep
                            val gap = if (activeSlices.size > 1) 4f else 0f
                            val drawAngle = (rawAngle - gap).coerceAtLeast(0f)
                            if (drawAngle > 0.5f) {
                                drawArc(
                                    color = slice.color,
                                    startAngle = currentStart,
                                    sweepAngle = drawAngle,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            currentStart += rawAngle
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatTomanShort(totalExpenseToman),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = onSurface
                    )
                    Text(
                        text = "کل هزینه",
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVar
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                slices.forEach { slice ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = onSurfaceVar,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = formatTomanShort(slice.amountToman),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyIncomeExpenseBarCard(
    points: List<MonthlyFinancePoint>
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val incomeBarColor = if (isLight) NavyInk else StatusNormalGreen
    val expenseBarColor = BrandRed

    var startAnim by remember { mutableStateOf(false) }
    LaunchedEffect(points) { startAnim = true }
    val heightFactor by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "monthlyBarHeight"
    )

    MatteCard(cornerRadius = 22.dp, contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "درآمد در برابر هزینه ماهانه",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(incomeBarColor))
                    Text("درآمد", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(expenseBarColor))
                    Text("هزینه", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val maxVal = (points.maxOfOrNull { maxOf(it.incomeToman, it.expenseToman) } ?: 0L).coerceAtLeast(1L)

        Column(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                listOf(0.15f, 0.50f, 0.85f).forEach { frac ->
                    drawLine(
                        color = outlineColor.copy(alpha = 0.55f),
                        start = Offset(0f, size.height * frac),
                        end = Offset(size.width, size.height * frac),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (points.isNotEmpty()) {
                    val slotW = size.width / points.size
                    val barW = (slotW * 0.24f).coerceIn(8.dp.toPx(), 16.dp.toPx())
                    val gap = 4.dp.toPx()

                    points.forEachIndexed { idx, pt ->
                        val centerX = slotW * idx + slotW / 2f
                        val incH = ((pt.incomeToman.toFloat() / maxVal.toFloat()) * size.height * 0.90f * heightFactor)
                            .coerceAtLeast(if (pt.incomeToman > 0L) 6.dp.toPx() else 3.dp.toPx())
                        val expH = ((pt.expenseToman.toFloat() / maxVal.toFloat()) * size.height * 0.90f * heightFactor)
                            .coerceAtLeast(if (pt.expenseToman > 0L) 6.dp.toPx() else 3.dp.toPx())

                        drawRoundRect(
                            color = if (pt.incomeToman > 0L) incomeBarColor else outlineColor.copy(alpha = 0.45f),
                            topLeft = Offset(centerX - barW - gap / 2f, size.height - incH),
                            size = Size(barW, incH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            color = if (pt.expenseToman > 0L) expenseBarColor else outlineColor.copy(alpha = 0.45f),
                            topLeft = Offset(centerX + gap / 2f, size.height - expH),
                            size = Size(barW, expH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { pt ->
                    Text(
                        text = pt.monthLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVar,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FinanceAddExpenseSheet(
    initialCategory: ExpenseCategory = ExpenseCategory.SERVICE,
    currentOdometerKm: Long,
    onDismiss: () -> Unit,
    onSave: (title: String, category: ExpenseCategory, amount: Long, dateMillis: Long, odometerKm: Long?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(initialCategory) }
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
    val primary = MaterialTheme.colorScheme.primary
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
            Text("ثبت هزینه یا حقوق", style = MaterialTheme.typography.titleLarge)
            MatteTextField(
                value = title,
                onValueChange = { title = it },
                label = "عنوان هزینه",
                placeholder = "مثلاً حقوق راننده، سرویس، عوارض"
            )

            Text("دسته‌بندی", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ExpenseCategory.entries.forEach { cat ->
                    val active = cat == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) primary else subSurface)
                            .border(
                                1.dp,
                                if (active) primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { category = cat }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(cat.persianTitle, style = MaterialTheme.typography.labelSmall, color = if (active) onPrimary else onSurface)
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

            amountText.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let { amt ->
                Text(
                    text = formatToman(amt),
                    style = MaterialTheme.typography.labelSmall,
                    color = primary,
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
                onClick = {
                    val amt = amountText.toEnglishDigits().toLongOrNull() ?: 0L
                    val finalTitle = title.trim().ifBlank { category.persianTitle }
                    if (amt > 0L) {
                        onSave(finalTitle, category, amt, dateMillis, odoText.toEnglishDigits().toLongOrNull())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceAddFuelSheet(
    currentOdometerKm: Long,
    onDismiss: () -> Unit,
    onSave: (liters: Double, amount: Long, odometerKm: Long, dateMillis: Long) -> Unit
) {
    var litersText by remember { mutableStateOf("") }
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ثبت سوخت‌گیری", style = MaterialTheme.typography.titleLarge)
            MatteTextField(
                value = litersText.toPersianDigits(),
                onValueChange = { litersText = it.toEnglishDigits().filter { c -> c.isDigit() || c == '.' } },
                label = "مقدار سوخت (لیتر)",
                keyboardType = KeyboardType.Decimal
            )
            MatteTextField(
                value = amountText.toPersianDigits(),
                onValueChange = { amountText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                label = "مبلغ کل (تومان)",
                keyboardType = KeyboardType.Number
            )
            amountText.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let {
                Text(formatToman(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            MatteTextField(
                value = odoText.toPersianDigits(),
                onValueChange = { odoText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                label = "کیلومتر فعلی",
                keyboardType = KeyboardType.Number
            )
            odoText.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let {
                Text(formatKm(it), style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
            }
            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ سوخت‌گیری", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(JalaliCalendar.fromMillis(dateMillis).formatNumeric(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                }
            }
            OrangePrimaryButton(
                text = "ثبت سوخت",
                onClick = {
                    val l = litersText.toEnglishDigits().toDoubleOrNull() ?: 0.0
                    val amt = amountText.toEnglishDigits().toLongOrNull() ?: 0L
                    val odo = odoText.toEnglishDigits().toLongOrNull() ?: currentOdometerKm
                    if (l > 0.0) {
                        onSave(l, amt, odo, dateMillis)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceAddIncomeSheet(
    onDismiss: () -> Unit,
    onSave: (amount: Long, dateMillis: Long, origin: String, destination: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ثبت درآمد / کرایه سفر", style = MaterialTheme.typography.titleLarge)
            MatteTextField(
                value = amountText.toPersianDigits(),
                onValueChange = { amountText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                label = "مبلغ کل (تومان)",
                keyboardType = KeyboardType.Number
            )
            amountText.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let {
                Text(formatToman(it), style = MaterialTheme.typography.labelSmall, color = StatusNormalGreen, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(value = origin, onValueChange = { origin = it }, label = "مبدأ (اختیاری)", modifier = Modifier.weight(1f))
                MatteTextField(value = destination, onValueChange = { destination = it }, label = "مقصد (اختیاری)", modifier = Modifier.weight(1f))
            }
            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ ثبت", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(JalaliCalendar.fromMillis(dateMillis).formatNumeric(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                }
            }
            OrangePrimaryButton(
                text = "ثبت درآمد",
                onClick = {
                    val amt = amountText.toEnglishDigits().toLongOrNull() ?: 0L
                    if (amt > 0L) {
                        onSave(amt, dateMillis, origin.trim(), destination.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
