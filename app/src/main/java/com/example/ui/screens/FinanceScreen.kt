package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.ExpenseCategory
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.MatteTextField
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.components.TintedIconBadge
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.util.JalaliCalendar
import com.example.util.formatKm
import com.example.util.formatToman
import com.example.util.formatTomanShort
import com.example.util.toPersianDigits
import java.util.Locale

@Composable
fun FinanceScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showReportsExpanded by remember { mutableStateOf(true) }
    var showAddExpenseSheet by remember { mutableStateOf(false) }
    var showAddFuelSheet by remember { mutableStateOf(false) }
    var showAddIncomeSheet by remember { mutableStateOf(false) }

    val primary = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurface = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    if (showAddExpenseSheet) {
        AddExpenseSheet(
            currentOdometerKm = state.currentOdometerKm,
            onDismiss = { showAddExpenseSheet = false },
            onSave = { title, cat, amt, date, odo ->
                viewModel.addExpense(title, cat, amt, date, odo)
                showAddExpenseSheet = false
            }
        )
    }

    if (showAddFuelSheet) {
        AddFuelSheet(
            currentOdometerKm = state.currentOdometerKm,
            onDismiss = { showAddFuelSheet = false },
            onSave = { liters, amt, odo, date ->
                viewModel.addFuel(liters, amt, odo, date)
                showAddFuelSheet = false
            }
        )
    }

    if (showAddIncomeSheet) {
        AddIncomeSheet(
            onDismiss = { showAddIncomeSheet = false },
            onSave = { amt, date, orig, dest ->
                viewModel.addIncome(amt, date, orig, dest)
                showAddIncomeSheet = false
            }
        )
    }

    StudioAtmosphereBox(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Add Action
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "حساب‌وکتاب",
                            style = MaterialTheme.typography.headlineSmall,
                            color = onSurface
                        )
                        Text(
                            text = "مدیریت هزینه‌ها، سوخت و درآمد سفرها",
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVar
                        )
                    }
                    OrangePrimaryButton(
                        text = when (state.selectedTab) {
                            FinanceTab.EXPENSES -> "ثبت هزینه"
                            FinanceTab.FUEL -> "ثبت سوخت"
                            FinanceTab.INCOME -> "ثبت کرایه"
                        },
                        icon = Icons.Outlined.Add,
                        testTag = "finance_add_button",
                        onClick = {
                            when (state.selectedTab) {
                                FinanceTab.EXPENSES -> showAddExpenseSheet = true
                                FinanceTab.FUEL -> showAddFuelSheet = true
                                FinanceTab.INCOME -> showAddIncomeSheet = true
                            }
                        },
                        modifier = Modifier.height(44.dp)
                    )
                }
            }

            // Fuel Consumption Spike Warning if triggered
            if (state.hasRecentFuelSpike) {
                item {
                    MatteCard(
                        borderColor = StatusOverdueRed,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TintedIconBadge(
                                icon = Icons.Outlined.WarningAmber,
                                contentDescription = "هشدار مصرف سوخت",
                                tint = StatusOverdueRed
                            )
                            Column {
                                Text("هشدار افزایش ناگهانی مصرف سوخت", style = MaterialTheme.typography.titleSmall, color = onSurface)
                                Text("مصرف سوخت آخرین باک بیش از ۲۰٪ بالاتر از میانگین شماست.", style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                            }
                        }
                    }
                }
            }

            // Orbix-Style Analytics Hero Card
            item {
                MatteCard(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showReportsExpanded = !showReportsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TintedIconBadge(
                                icon = Icons.Outlined.TrendingUp,
                                contentDescription = null,
                                badgeSize = 32.dp,
                                iconSize = 18.dp
                            )
                            Text("تراز و گزارش مالی", style = MaterialTheme.typography.titleMedium, color = onSurface)
                        }
                        Icon(
                            imageVector = if (showReportsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = "باز و بسته کردن گزارش",
                            tint = onSurface
                        )
                    }

                    if (showReportsExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Hero Net Profit Banner
                        val isPositive = state.monthNetProfitToman >= 0
                        MatteSubCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("سود خالص این ماه", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatToman(state.monthNetProfitToman),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPositive) StatusNormalGreen else StatusOverdueRed
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background((if (isPositive) StatusNormalGreen else StatusOverdueRed).copy(alpha = 0.12f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = if (isPositive) "تراز مثبت" else "تراز منفی",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPositive) StatusNormalGreen else StatusOverdueRed
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 3-Column Clean KPI Strip
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReportStatBox(
                                label = "هزینه ماه",
                                value = formatTomanShort(state.monthExpenseToman),
                                modifier = Modifier.weight(1f)
                            )
                            ReportStatBox(
                                label = "هزینه سال",
                                value = formatTomanShort(state.yearExpenseToman),
                                modifier = Modifier.weight(1f)
                            )
                            ReportStatBox(
                                label = "هر کیلومتر",
                                value = state.costPerKmToman?.let { formatTomanShort(it) } ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Orbix-style Vertical Bar Chart with dashed gridlines & rail tracks
                        if (state.categoryBreakdown.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "هزینه به تفکیک دسته",
                                style = MaterialTheme.typography.titleSmall,
                                color = onSurfaceVar
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(138.dp)
                            ) {
                                // Subtle dashed horizontal reference lines
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(82.dp)
                                        .align(Alignment.Center)
                                ) {
                                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                                    listOf(0.15f, 0.5f, 0.85f).forEach { yFrac ->
                                        drawLine(
                                            color = outlineColor.copy(alpha = 0.5f),
                                            start = Offset(0f, size.height * yFrac),
                                            end = Offset(size.width, size.height * yFrac),
                                            strokeWidth = 1.dp.toPx(),
                                            pathEffect = dash
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    state.categoryBreakdown.take(6).forEach { item ->
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            Text(
                                                text = formatTomanShort(item.totalToman),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = onSurface,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .width(16.dp)
                                                    .height(78.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(subSurface),
                                                contentAlignment = Alignment.BottomCenter
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height((78f * item.fractionOfMax.coerceIn(0.16f, 1f)).dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(primary)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = item.category.persianTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = onSurfaceVar,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3 Tabs: هزینه، سوخت، درآمد
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(surfaceColor)
                        .border(1.dp, outlineColor, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FinanceTab.entries.forEach { tab ->
                        val active = tab == state.selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) primary else Color.Transparent)
                                .clickable { viewModel.selectTab(tab) }
                                .padding(vertical = 10.dp)
                                .testTag("finance_tab_${tab.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) onPrimary else onSurface
                            )
                        }
                    }
                }
            }

            // Tab Contents (Unified grouped lists)
            when (state.selectedTab) {
                FinanceTab.EXPENSES -> {
                    if (state.expenses.isEmpty()) {
                        item {
                            EmptyFinanceCard(
                                icon = Icons.Outlined.ReceiptLong,
                                title = "هنوز هزینه‌ای ثبت نشده",
                                message = "هزینه‌های تعمیر، عوارض، پارکینگ یا بیمه را با دکمه «ثبت هزینه» ثبت کنید."
                            )
                        }
                    } else {
                        item {
                            MatteCard(contentPadding = PaddingValues(16.dp)) {
                                state.expenses.forEachIndexed { index, exp ->
                                    val catTitle = runCatching { ExpenseCategory.valueOf(exp.category).persianTitle }
                                        .getOrDefault("سایر")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(exp.title, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                            Text(
                                                "$catTitle • ${JalaliCalendar.fromMillis(exp.dateMillis).formatNumeric()}" +
                                                    (exp.odometerKm?.let { " • ${formatKm(it)}" } ?: ""),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = onSurfaceVar
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(formatToman(exp.amount), style = MaterialTheme.typography.labelLarge, color = onSurface)
                                            IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = onSurfaceVar)
                                            }
                                        }
                                    }
                                    if (index < state.expenses.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            thickness = 0.8.dp,
                                            color = outlineColor.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FinanceTab.FUEL -> {
                    val fuelWithValues = state.fuelEntries.filter { it.litersPer100Km != null }.take(6).reversed()
                    if (fuelWithValues.isNotEmpty()) {
                        item {
                            MatteCard(contentPadding = PaddingValues(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("نمودار مصرف سوخت (لیتر / ۱۰۰ کم)", style = MaterialTheme.typography.titleSmall, color = onSurface)
                                    state.avgFuelLitersPer100Km?.let { avg ->
                                        Text(
                                            "میانگین: ${String.format(Locale.US, "%.1f", avg).toPersianDigits()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = onSurface
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                val maxL = (fuelWithValues.maxOfOrNull { it.litersPer100Km ?: 0.0 } ?: 40.0).coerceAtLeast(10.0)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(106.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    fuelWithValues.forEach { entry ->
                                        val valL = entry.litersPer100Km ?: 0.0
                                        val frac = (valL / maxL).toFloat().coerceIn(0.15f, 1f)
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "%.0f", valL).toPersianDigits(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (entry.isSpike) StatusOverdueRed else onSurface
                                            )
                                            Spacer(modifier = Modifier.height(5.dp))
                                            Box(
                                                modifier = Modifier
                                                    .width(18.dp)
                                                    .height(74.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(subSurface),
                                                contentAlignment = Alignment.BottomCenter
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height((74 * frac).dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (entry.isSpike) StatusOverdueRed else primary)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.fuelEntries.isEmpty()) {
                        item {
                            EmptyFinanceCard(
                                icon = Icons.Outlined.LocalGasStation,
                                title = "سوخت‌گیری ثبت نشده",
                                message = "با ثبت ۲ سوخت‌گیری و کیلومتر، مصرف هر ۱۰۰ کیلومتر خودکار محاسبه می‌شود."
                            )
                        }
                    } else {
                        item {
                            MatteCard(contentPadding = PaddingValues(16.dp)) {
                                state.fuelEntries.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${item.log.liters.toInt().toString().toPersianDigits()} لیتر • ${formatKm(item.log.odometerKm)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = onSurface
                                            )
                                            val consText = item.litersPer100Km?.let {
                                                "مصرف: ${String.format(Locale.US, "%.1f", it).toPersianDigits()} لیتر در ۱۰۰ کم" +
                                                    if (item.isSpike) " (افزایش ناگهانی!)" else ""
                                            } ?: "اولین ثبت (برای محاسبه مصرف ثبت بعدی لازم است)"
                                            Text(
                                                consText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (item.isSpike) StatusOverdueRed else onSurfaceVar
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(formatToman(item.log.amount), style = MaterialTheme.typography.labelLarge, color = onSurface)
                                            IconButton(onClick = { viewModel.deleteFuel(item.log.id) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = onSurfaceVar)
                                            }
                                        }
                                    }
                                    if (index < state.fuelEntries.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            thickness = 0.6.dp,
                                            color = outlineColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FinanceTab.INCOME -> {
                    if (state.incomes.isEmpty()) {
                        item {
                            EmptyFinanceCard(
                                icon = Icons.Outlined.AccountBalanceWallet,
                                title = "کرایه‌ای ثبت نشده",
                                message = "درآمد سفرها را با مبدأ و مقصد ثبت کنید تا سود خالص ماهانه محاسبه شود."
                            )
                        }
                    } else {
                        item {
                            MatteCard(contentPadding = PaddingValues(16.dp)) {
                                state.incomes.forEachIndexed { index, inc ->
                                    val routeLabel = if (inc.origin.isNotBlank() || inc.destination.isNotBlank()) {
                                        "${inc.origin.ifBlank { "مبدأ" }} ← ${inc.destination.ifBlank { "مقصد" }}"
                                    } else {
                                        "کرایه سفر"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(routeLabel, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                            Text(
                                                JalaliCalendar.fromMillis(inc.dateMillis).formatNumeric(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = onSurfaceVar
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("+ ${formatToman(inc.amount)}", style = MaterialTheme.typography.labelLarge, color = StatusNormalGreen)
                                            IconButton(onClick = { viewModel.deleteIncome(inc.id) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = onSurfaceVar)
                                            }
                                        }
                                    }
                                    if (index < state.incomes.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            thickness = 0.6.dp,
                                            color = outlineColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    MatteSubCard(modifier = modifier, contentPadding = PaddingValues(10.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyFinanceCard(
    icon: ImageVector,
    title: String,
    message: String
) {
    MatteCard(contentPadding = PaddingValues(20.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TintedIconBadge(
                icon = icon,
                contentDescription = title,
                badgeSize = 44.dp,
                iconSize = 22.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddExpenseSheet(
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
                            .background(if (active) MaterialTheme.colorScheme.primary else subSurface)
                            .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFuelSheet(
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
            MatteTextField(value = litersText, onValueChange = { litersText = it }, label = "مقدار سوخت (لیتر)", keyboardType = KeyboardType.Decimal)
            MatteTextField(value = amountText, onValueChange = { amountText = it }, label = "مبلغ کل (تومان)", keyboardType = KeyboardType.Number)
            MatteTextField(value = odoText, onValueChange = { odoText = it }, label = "کیلومتر فعلی", keyboardType = KeyboardType.Number)
            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ سوخت‌گیری", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(JalaliCalendar.fromMillis(dateMillis).formatNumeric(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                }
            }
            OrangePrimaryButton(
                text = "ثبت سوخت",
                onClick = {
                    val l = litersText.toDoubleOrNull() ?: 0.0
                    val amt = amountText.toLongOrNull() ?: 0L
                    val odo = odoText.toLongOrNull() ?: currentOdometerKm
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
private fun AddIncomeSheet(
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
            Text("ثبت کرایه سفر", style = MaterialTheme.typography.titleLarge)
            MatteTextField(value = amountText, onValueChange = { amountText = it }, label = "مبلغ کرایه (تومان)", keyboardType = KeyboardType.Number)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(value = origin, onValueChange = { origin = it }, label = "مبدأ (اختیاری)", modifier = Modifier.weight(1f))
                MatteTextField(value = destination, onValueChange = { destination = it }, label = "مقصد (اختیاری)", modifier = Modifier.weight(1f))
            }
            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ سفر", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(JalaliCalendar.fromMillis(dateMillis).formatNumeric(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                }
            }
            OrangePrimaryButton(
                text = "ثبت درآمد",
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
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
