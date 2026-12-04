package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.ExpenseCategory
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.components.TintedIconBadge
import com.example.ui.theme.BrandRed
import com.example.ui.theme.NavyInk
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmOrange
import com.example.util.JalaliCalendar
import com.example.util.formatKm
import com.example.util.formatNumber
import com.example.util.formatToman
import com.example.util.formatTomanShort
import com.example.util.toPersianDigits
import java.util.Locale

private sealed interface LedgerRowItem {
    val sortTime: Long
    data class IncomeRow(val item: com.example.data.local.IncomeEntity, override val sortTime: Long) : LedgerRowItem
    data class ExpenseRow(val item: com.example.data.local.ExpenseEntity, override val sortTime: Long) : LedgerRowItem
}

@Composable
fun FinanceScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddExpenseSheet by remember { mutableStateOf<ExpenseCategory?>(null) }
    var showAddFuelSheet by remember { mutableStateOf(false) }
    var showAddIncomeSheet by remember { mutableStateOf(false) }

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onSecondary = MaterialTheme.colorScheme.onSecondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurface = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    showAddExpenseSheet?.let { initialCat ->
        FinanceAddExpenseSheet(
            initialCategory = initialCat,
            currentOdometerKm = state.currentOdometerKm,
            onDismiss = { showAddExpenseSheet = null },
            onSave = { title, cat, amt, date, odo ->
                viewModel.addExpense(title, cat, amt, date, odo)
                showAddExpenseSheet = null
            }
        )
    }

    if (showAddFuelSheet) {
        FinanceAddFuelSheet(
            currentOdometerKm = state.currentOdometerKm,
            onDismiss = { showAddFuelSheet = false },
            onSave = { liters, amt, odo, date ->
                viewModel.addFuel(liters, amt, odo, date)
                showAddFuelSheet = false
            }
        )
    }

    if (showAddIncomeSheet) {
        FinanceAddIncomeSheet(
            onDismiss = { showAddIncomeSheet = false },
            onSave = { amt, date, orig, dest ->
                viewModel.addIncome(amt, date, orig, dest)
                showAddIncomeSheet = false
            }
        )
    }

    val ledgerRows = remember(state.incomes, state.expenses, state.selectedFilter) {
        val incRows = if (state.selectedFilter == LedgerFilter.ALL || state.selectedFilter == LedgerFilter.INCOME) {
            state.incomes.map { LedgerRowItem.IncomeRow(it, it.dateMillis) }
        } else emptyList()
        val expRows = when (state.selectedFilter) {
            LedgerFilter.INCOME -> emptyList()
            LedgerFilter.SALARY -> state.expenses
                .filter { it.category == ExpenseCategory.SALARY.name }
                .map { LedgerRowItem.ExpenseRow(it, it.dateMillis) }
            LedgerFilter.FUEL -> state.expenses
                .filter { it.category == ExpenseCategory.FUEL.name }
                .map { LedgerRowItem.ExpenseRow(it, it.dateMillis) }
            LedgerFilter.OTHER -> state.expenses
                .filter { it.category == ExpenseCategory.OTHER.name }
                .map { LedgerRowItem.ExpenseRow(it, it.dateMillis) }
            LedgerFilter.ALL -> state.expenses.map { LedgerRowItem.ExpenseRow(it, it.dateMillis) }
        }
        (incRows + expRows).sortedByDescending { it.sortTime }
    }

    StudioAtmosphereBox(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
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
                            text = "محاسبات مالی بر پایه تومان و کیلومتر",
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVar
                        )
                    }
                    OrangePrimaryButton(
                        text = if (state.selectedTab == FinanceTab.SERVICES) "ثبت سرویس" else "ثبت مبلغ",
                        icon = Icons.Outlined.Add,
                        testTag = "finance_add_button",
                        onClick = {
                            if (state.selectedTab == FinanceTab.SERVICES) {
                                showAddExpenseSheet = ExpenseCategory.SERVICE
                            } else {
                                showAddExpenseSheet = ExpenseCategory.OTHER
                            }
                        },
                        modifier = Modifier.height(44.dp)
                    )
                }
            }

            // Two Main Separated Tabs: حساب‌وکتاب کل | هزینه سرویس‌ها
            item {
                val pillShape = RoundedCornerShape(16.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isLight) 6.dp else 2.dp,
                            shape = pillShape,
                            ambientColor = NavyInk.copy(alpha = 0.14f)
                        ),
                    shape = pillShape,
                    color = surfaceColor,
                    border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outlineColor),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FinanceTab.entries.forEach { tab ->
                            val active = tab == state.selectedTab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) secondary else Color.Transparent)
                                    .clickable { viewModel.selectTab(tab) }
                                    .padding(vertical = 11.dp)
                                    .testTag("finance_tab_${tab.name}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) onSecondary else onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Fuel Consumption Spike Warning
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

            when (state.selectedTab) {
                FinanceTab.OVERVIEW -> {
                    // 1. Net Worth Hero Card
                    item {
                        FinanceNetWorthHeroCard(
                            netBalanceToman = state.netBalanceToman,
                            totalIncomeToman = state.totalIncomeToman,
                            totalExpenseToman = state.totalExpenseToman,
                            onAddIncome = { showAddIncomeSheet = true },
                            onAddExpense = { showAddExpenseSheet = ExpenseCategory.SALARY },
                            onAddFuel = { showAddFuelSheet = true }
                        )
                    }

                    // 2. Five Core Totals: درآمد کل، هزینه‌ها، حقوق، خرج سرویس‌ها، سایر (و سوخت)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FinanceMetricTile(
                                    label = "درآمد کل",
                                    value = formatTomanShort(state.totalIncomeToman),
                                    accentColor = StatusNormalGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                FinanceMetricTile(
                                    label = "هزینه کل",
                                    value = formatTomanShort(state.totalExpenseToman),
                                    accentColor = BrandRed,
                                    modifier = Modifier.weight(1f)
                                )
                                FinanceMetricTile(
                                    label = "حقوق",
                                    value = formatTomanShort(state.salaryExpenseToman),
                                    accentColor = if (isLight) NavyInk else Color(0xFF38BDF8),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FinanceMetricTile(
                                    label = "خرج سرویس‌ها",
                                    value = formatTomanShort(state.serviceExpenseToman),
                                    accentColor = BrandRed,
                                    modifier = Modifier.weight(1f)
                                )
                                FinanceMetricTile(
                                    label = "سوخت",
                                    value = formatTomanShort(state.fuelExpenseToman),
                                    accentColor = WarmOrange,
                                    modifier = Modifier.weight(1f)
                                )
                                FinanceMetricTile(
                                    label = "سایر",
                                    value = formatTomanShort(state.otherExpenseToman),
                                    accentColor = WarmAmber,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. Spending Breakdown Donut Chart
                    item {
                        SpendingBreakdownDonutCard(
                            serviceExpenseToman = state.serviceExpenseToman,
                            fuelExpenseToman = state.fuelExpenseToman,
                            salaryExpenseToman = state.salaryExpenseToman,
                            otherExpenseToman = state.otherExpenseToman,
                            totalExpenseToman = state.totalExpenseToman
                        )
                    }

                    // 4. Monthly Income vs Expenses Paired Bar Chart
                    item {
                        MonthlyIncomeExpenseBarCard(points = state.monthlyPoints)
                    }

                    // 5. Fuel Average Pill Summary
                    if (state.avgFuelLitersPer100Km != null || state.costPerKmToman != null) {
                        item {
                            MatteCard(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    state.avgFuelLitersPer100Km?.let { avg ->
                                        Column {
                                            Text("میانگین مصرف سوخت", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                                            Text(
                                                text = "${String.format(Locale.US, "%.1f", avg).toPersianDigits()} لیتر در ۱۰۰ کیلومتر",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = onSurface
                                            )
                                        }
                                    }
                                    state.costPerKmToman?.let { cpk ->
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("هزینه هر کیلومتر", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                                            Text(
                                                text = formatToman(cpk),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Ledger Filter Chips + Combined Transactions
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(LedgerFilter.entries) { filter ->
                                val active = filter == state.selectedFilter
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (active) primary else surfaceColor)
                                        .border(
                                            1.dp,
                                            if (active) primary else outlineColor,
                                            RoundedCornerShape(50)
                                        )
                                        .clickable { viewModel.selectFilter(filter) }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else onSurface,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    if (ledgerRows.isEmpty()) {
                        item {
                            EmptyFinanceCard(
                                icon = Icons.Outlined.ReceiptLong,
                                title = "تراکنشی در این بخش ثبت نشده",
                                message = "از دکمه‌های بالای صفحه برای ثبت درآمد، حقوق، سوخت یا سایر هزینه‌ها استفاده کنید."
                            )
                        }
                    } else {
                        item {
                            MatteCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                                Text(
                                    text = "گردش حساب (${formatNumber(ledgerRows.size)})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ledgerRows.forEachIndexed { idx, row ->
                                    when (row) {
                                        is LedgerRowItem.IncomeRow -> {
                                            val inc = row.item
                                            val routeLabel = if (inc.origin.isNotBlank() || inc.destination.isNotBlank()) {
                                                "${inc.origin.ifBlank { "مبدأ" }} ← ${inc.destination.ifBlank { "مقصد" }}"
                                            } else "درآمد / کرایه سفر"
                                            LedgerTransactionRow(
                                                title = routeLabel,
                                                subtitle = "درآمد • ${JalaliCalendar.fromMillis(inc.dateMillis).formatNumeric()}",
                                                amountText = "+ ${formatToman(inc.amount)}",
                                                amountColor = StatusNormalGreen,
                                                icon = Icons.Outlined.AccountBalanceWallet,
                                                iconTint = StatusNormalGreen,
                                                onDelete = { viewModel.deleteIncome(inc.id) }
                                            )
                                        }

                                        is LedgerRowItem.ExpenseRow -> {
                                            val exp = row.item
                                            val cat = runCatching { ExpenseCategory.valueOf(exp.category) }
                                                .getOrDefault(ExpenseCategory.OTHER)
                                            val rowTint = when (cat) {
                                                ExpenseCategory.SALARY -> if (isLight) NavyInk else Color(0xFF38BDF8)
                                                ExpenseCategory.FUEL -> WarmOrange
                                                ExpenseCategory.OTHER -> WarmAmber
                                                else -> BrandRed
                                            }
                                            val rowIcon = when (cat) {
                                                ExpenseCategory.SALARY -> Icons.Outlined.Payments
                                                ExpenseCategory.FUEL -> Icons.Outlined.LocalGasStation
                                                else -> serviceIconForItem(exp.title, exp.partType)
                                            }
                                            LedgerTransactionRow(
                                                title = exp.title,
                                                subtitle = "${cat.persianTitle} • ${JalaliCalendar.fromMillis(exp.dateMillis).formatNumeric()}" +
                                                    (exp.odometerKm?.let { " • ${formatKm(it)}" } ?: ""),
                                                amountText = "- ${formatToman(exp.amount)}",
                                                amountColor = onSurface,
                                                icon = rowIcon,
                                                iconTint = rowTint,
                                                onDelete = { viewModel.deleteExpense(exp.id) }
                                            )
                                        }
                                    }
                                    if (idx < ledgerRows.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            thickness = 0.6.dp,
                                            color = outlineColor.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FinanceTab.SERVICES -> {
                    // Dedicated Service Expense Section
                    item {
                        MatteCard(cornerRadius = 22.dp, contentPadding = PaddingValues(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("مجموع هزینه‌های سرویس و تعمیر", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatToman(state.serviceExpenseToman),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                        color = BrandRed
                                    )
                                }
                                TintedIconBadge(
                                    icon = Icons.Outlined.Build,
                                    contentDescription = "هزینه سرویس‌ها",
                                    tint = BrandRed,
                                    badgeSize = 48.dp,
                                    iconSize = 24.dp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FinanceMetricTile(
                                    label = "تعداد اقلام",
                                    value = formatNumber(state.serviceExpenses.size),
                                    accentColor = if (isLight) NavyInk else Color(0xFF38BDF8),
                                    modifier = Modifier.weight(1f)
                                )
                                FinanceMetricTile(
                                    label = "هر کیلومتر سرویس",
                                    value = state.serviceCostPerKmToman?.let { formatTomanShort(it) } ?: "—",
                                    accentColor = WarmOrange,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (state.serviceCategoryBreakdown.isNotEmpty()) {
                        item {
                            MatteCard(cornerRadius = 22.dp, contentPadding = PaddingValues(18.dp)) {
                                Text(
                                    text = "ریز دسته‌بندی هزینه سرویس‌ها",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                state.serviceCategoryBreakdown.forEach { catItem ->
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(catItem.category.persianTitle, style = MaterialTheme.typography.labelMedium, color = onSurface)
                                            Text(formatToman(catItem.totalToman), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BrandRed)
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(subSurface)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(catItem.fractionOfMax.coerceIn(0.10f, 1f))
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(BrandRed)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.serviceExpenses.isEmpty()) {
                        item {
                            EmptyFinanceCard(
                                icon = Icons.Outlined.Build,
                                title = "هنوز هزینه سرویسی ثبت نشده",
                                message = "هزینه‌های روغن، فیلتر، قطعات، دستمزد و تعمیرات کامیون در این بخش نمایش داده می‌شوند."
                            )
                        }
                    } else {
                        item {
                            MatteCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                                Text(
                                    text = "سابقه هزینه‌های سرویس (${formatNumber(state.serviceExpenses.size)})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                state.serviceExpenses.forEachIndexed { index, exp ->
                                    val catTitle = runCatching { ExpenseCategory.valueOf(exp.category).persianTitle }
                                        .getOrDefault("سرویس")
                                    LedgerTransactionRow(
                                        title = exp.title,
                                        subtitle = "$catTitle • ${JalaliCalendar.fromMillis(exp.dateMillis).formatNumeric()}" +
                                            (exp.odometerKm?.let { " • ${formatKm(it)}" } ?: ""),
                                        amountText = formatToman(exp.amount),
                                        amountColor = BrandRed,
                                        icon = serviceIconForItem(exp.title, exp.partType),
                                        iconTint = BrandRed,
                                        onDelete = { viewModel.deleteExpense(exp.id) }
                                    )
                                    if (index < state.serviceExpenses.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            thickness = 0.6.dp,
                                            color = outlineColor.copy(alpha = 0.65f)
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
private fun FinanceMetricTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    MatteSubCard(modifier = modifier, contentPadding = PaddingValues(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accentColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LedgerTransactionRow(
    title: String,
    subtitle: String,
    amountText: String,
    amountColor: Color,
    icon: ImageVector,
    iconTint: Color,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TintedIconBadge(
                icon = icon,
                contentDescription = title,
                tint = iconTint,
                badgeSize = 38.dp,
                iconSize = 19.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = amountText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = amountColor
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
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
