package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseEntity
import com.example.data.local.ServicePartEntity
import com.example.data.local.ServiceRecordEntity
import com.example.data.local.TireEntity
import com.example.domain.ServiceStatusSummary
import com.example.domain.TirePosition
import com.example.domain.TruckCatalog
import com.example.domain.TruckPartType
import com.example.ui.theme.StatusOverdueRed
import com.example.util.JalaliCalendar
import com.example.util.formatKm
import com.example.util.formatToman
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits

@Composable
fun QuickOdometerDialog(
    currentOdometerKm: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var odoText by remember { mutableStateOf(currentOdometerKm.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
        title = { Text("ثبت یا ویرایش کیلومتر", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "کیلومتر فعلی ثبت‌شده: ${formatKm(currentOdometerKm)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MatteTextField(
                    value = odoText.toPersianDigits(),
                    onValueChange = {
                        odoText = it.toEnglishDigits().filter { c -> c.isDigit() }
                        error = null
                    },
                    label = "کیلومتر جدید",
                    keyboardType = KeyboardType.Number,
                    suffixText = "کیلومتر",
                    isError = error != null,
                    testTag = "quick_odometer_input"
                )
                odoText.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let { parsed ->
                    Text(
                        text = formatKm(parsed),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusOverdueRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = odoText.toEnglishDigits().toLongOrNull()
                    if (value == null || value < 0L) {
                        error = "عدد معتبر وارد کنید"
                    } else {
                        onSave(value)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ثبت کیلومتر")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogServiceDialog(
    initialPart: ServicePartEntity? = null,
    initialPartType: TruckPartType = TruckPartType.ENGINE,
    currentOdometerKm: Long,
    onDismiss: () -> Unit,
    onConfirm: (
        partId: Long?,
        partName: String,
        partType: TruckPartType,
        performedKm: Long,
        performedDateMillis: Long,
        partCost: Long,
        laborCost: Long,
        nextDueKm: Long?,
        nextDueDateMillis: Long?,
        notes: String
    ) -> Unit
) {
    var partName by remember { mutableStateOf(initialPart?.name ?: "") }
    var selectedType by remember {
        mutableStateOf(
            initialPart?.let { runCatching { TruckPartType.valueOf(it.partType) }.getOrNull() }
                ?: initialPartType
        )
    }
    var performedKmText by remember { mutableStateOf(currentOdometerKm.toString()) }
    var performedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var partCostText by remember { mutableStateOf("") }
    var laborCostText by remember { mutableStateOf("") }
    val defaultNextKm = initialPart?.intervalKm?.let { currentOdometerKm + it }
    var nextDueKmText by remember { mutableStateOf(defaultNextKm?.toString() ?: "") }
    var nextDueDateMillis by remember { mutableStateOf<Long?>(null) }
    var notes by remember { mutableStateOf("") }

    var showPerformedDatePicker by remember { mutableStateOf(false) }
    var showNextDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    if (showPerformedDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromMillis(performedDateMillis),
            onDismiss = { showPerformedDatePicker = false },
            onConfirm = {
                performedDateMillis = JalaliCalendar.toMillis(it)
                showPerformedDatePicker = false
            }
        )
    }

    if (showNextDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromMillis(nextDueDateMillis ?: System.currentTimeMillis()),
            onDismiss = { showNextDatePicker = false },
            onConfirm = {
                nextDueDateMillis = JalaliCalendar.toMillis(it)
                showNextDatePicker = false
            }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialPart != null) "ثبت / ویرایش سرویس: ${initialPart.name}" else "ثبت سرویس یا قطعه جدید",
                style = MaterialTheme.typography.titleLarge,
                color = onSurface
            )

            // 1-tap optional quick suggestions only while adding a new service (user can freely type or edit)
            if (initialPart == null) {
                Text("انتخاب سریع (اختیاری):", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(TruckCatalog.serviceTemplates) { template ->
                        val active = partName == template.name
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    partName = template.name
                                    selectedType = template.partType
                                    val baseKm = performedKmText.toEnglishDigits().toLongOrNull() ?: currentOdometerKm
                                    nextDueKmText = (baseKm + template.defaultIntervalKm).toString()
                                    errorMsg = null
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = template.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else onSurface
                            )
                        }
                    }
                }
            }

            MatteTextField(
                value = partName,
                onValueChange = { partName = it; errorMsg = null },
                label = "نام سرویس یا قطعه",
                placeholder = "مثلاً روغن موتور یا سرویس کامل"
            )

            Text("بخش مرتبط کامیون", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TruckPartType.entries.forEach { t ->
                    val selected = t == selectedType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedType = t }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            t.shortTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else onSurface
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(
                    value = performedKmText.toPersianDigits(),
                    onValueChange = { performedKmText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "کیلومتر انجام",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteSubCard(
                    onClick = { showPerformedDatePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تاریخ انجام", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = onSurface, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            JalaliCalendar.fromMillis(performedDateMillis).formatNumeric(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurface
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(
                    value = partCostText.toPersianDigits(),
                    onValueChange = { partCostText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "هزینه قطعه (تومان)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteTextField(
                    value = laborCostText.toPersianDigits(),
                    onValueChange = { laborCostText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "دستمزد (تومان)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            val totalCostPreview = (partCostText.toEnglishDigits().toLongOrNull() ?: 0L) +
                (laborCostText.toEnglishDigits().toLongOrNull() ?: 0L)
            if (totalCostPreview > 0L) {
                Text(
                    text = "جمع کل سرویس: ${formatToman(totalCostPreview)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(
                    value = nextDueKmText.toPersianDigits(),
                    onValueChange = { nextDueKmText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "موعد بعدی (کیلومتر)",
                    placeholder = "اختیاری",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteSubCard(
                    onClick = { showNextDatePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("موعد بعدی (تاریخ)", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        nextDueDateMillis?.let { JalaliCalendar.fromMillis(it).formatNumeric() } ?: "انتخاب (اختیاری)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (nextDueDateMillis != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (nextDueDateMillis != null) onSurface else onSurfaceVar
                    )
                }
            }

            MatteTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "توضیح اختیاری",
                placeholder = "مثلاً برند فیلتر یا نام مکانیک"
            )

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = StatusOverdueRed)
            }

            OrangePrimaryButton(
                text = "ذخیره سرویس",
                onClick = {
                    val km = performedKmText.toEnglishDigits().toLongOrNull()
                    if (partName.isBlank()) {
                        errorMsg = "نام سرویس یا قطعه را بنویسید."
                    } else if (km == null) {
                        errorMsg = "کیلومتر انجام معتبر نیست."
                    } else {
                        onConfirm(
                            initialPart?.id,
                            partName.trim(),
                            selectedType,
                            km,
                            performedDateMillis,
                            partCostText.toEnglishDigits().toLongOrNull() ?: 0L,
                            laborCostText.toEnglishDigits().toLongOrNull() ?: 0L,
                            nextDueKmText.toEnglishDigits().toLongOrNull(),
                            nextDueDateMillis,
                            notes.trim()
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTireDialog(
    currentOdometerKm: Long,
    onDismiss: () -> Unit,
    onConfirm: (position: String, installedDateMillis: Long, installedKm: Long, cost: Long) -> Unit
) {
    var selectedPosition by remember { mutableStateOf(TirePosition.FRONT_LEFT.persianTitle) }
    var installedKmText by remember { mutableStateOf(currentOdometerKm.toString()) }
    var costText by remember { mutableStateOf("") }
    var installedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromMillis(installedDateMillis),
            onDismiss = { showDatePicker = false },
            onConfirm = {
                installedDateMillis = JalaliCalendar.toMillis(it)
                showDatePicker = false
            }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ثبت لاستیک", style = MaterialTheme.typography.titleLarge, color = onSurface)
            Text("جایگاه نصب", style = MaterialTheme.typography.labelMedium, color = onSurfaceVar)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TirePosition.entries.forEach { pos ->
                    val selected = pos.persianTitle == selectedPosition
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedPosition = pos.persianTitle }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            pos.persianTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else onSurface
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(
                    value = installedKmText.toPersianDigits(),
                    onValueChange = { installedKmText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "کیلومتر نصب",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteSubCard(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تاریخ نصب", style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        JalaliCalendar.fromMillis(installedDateMillis).formatNumeric(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurface
                    )
                }
            }

            MatteTextField(
                value = costText.toPersianDigits(),
                onValueChange = { costText = it.toEnglishDigits().filter { c -> c.isDigit() } },
                label = "هزینه (تومان)",
                keyboardType = KeyboardType.Number
            )

            OrangePrimaryButton(
                text = "ثبت لاستیک",
                onClick = {
                    onConfirm(
                        selectedPosition,
                        installedDateMillis,
                        installedKmText.toEnglishDigits().toLongOrNull() ?: currentOdometerKm,
                        costText.toEnglishDigits().toLongOrNull() ?: 0L
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartDetailBottomSheet(
    partType: TruckPartType,
    currentOdometerKm: Long,
    services: List<ServiceStatusSummary>,
    records: List<ServiceRecordEntity>,
    expenses: List<ExpenseEntity>,
    tires: List<TireEntity>,
    onDismiss: () -> Unit,
    onLogService: (ServicePartEntity?) -> Unit,
    onAddTire: () -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onDeleteTire: (Long) -> Unit
) {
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
                .heightIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = partType.persianTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurface
                )
                if (partType == TruckPartType.TIRES) {
                    OrangePrimaryButton(
                        text = "ثبت لاستیک",
                        onClick = onAddTire,
                        modifier = Modifier.heightIn(min = 42.dp)
                    )
                } else {
                    OrangePrimaryButton(
                        text = "ثبت سرویس",
                        onClick = { onLogService(null) },
                        modifier = Modifier.heightIn(min = 42.dp)
                    )
                }
            }

            if (partType == TruckPartType.TIRES) {
                Text("لاستیک‌های ثبت‌شده", style = MaterialTheme.typography.titleSmall, color = onSurfaceVar)
                if (tires.isEmpty()) {
                    Text(
                        "هنوز لاستیکی برای این بخش ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceVar
                    )
                } else {
                    tires.forEach { tire ->
                        val workedKm = (currentOdometerKm - tire.installedKm).coerceAtLeast(0L)
                        MatteSubCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tire.position, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                    Text(
                                        "نصب: ${JalaliCalendar.fromMillis(tire.installedDateMillis).formatNumeric()} • کارکرد واقعی: ${formatKm(workedKm)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = onSurfaceVar
                                    )
                                    if (tire.cost > 0) {
                                        Text(
                                            "هزینه: ${formatToman(tire.cost)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = onSurface
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteTire(tire.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = onSurfaceVar)
                                }
                            }
                        }
                    }
                }
            }

            if (services.isNotEmpty()) {
                Text("سرویس‌ها و قطعات این بخش", style = MaterialTheme.typography.titleSmall, color = onSurfaceVar)
                services.forEach { item ->
                    val actualWorked = (currentOdometerKm - item.part.lastPerformedKm).coerceAtLeast(0L)
                    MatteSubCard(onClick = { onLogService(item.part) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.part.name, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                Text(
                                    "کارکرد فعلی قطعه: ${formatKm(actualWorked)} • ${item.statusDescription}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onSurfaceVar
                                )
                            }
                            StatusPillBadge(status = item.status)
                        }
                    }
                }
            }

            if (records.isNotEmpty()) {
                Text("سوابق تعویض و سرویس", style = MaterialTheme.typography.titleSmall, color = onSurfaceVar)
                records.forEach { rec ->
                    MatteSubCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.partName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                                Text(
                                    "${JalaliCalendar.fromMillis(rec.performedDateMillis).formatNumeric()} • ${formatKm(rec.performedKm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onSurfaceVar
                                )
                                val total = rec.partCost + rec.laborCost
                                if (total > 0) {
                                    Text(
                                        "قطعه: ${formatToman(rec.partCost)} | دستمزد: ${formatToman(rec.laborCost)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = onSurface
                                    )
                                }
                                if (rec.notes.isNotBlank()) {
                                    Text(rec.notes, style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                                }
                            }
                            IconButton(onClick = { onDeleteRecord(rec.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف سابقه", tint = onSurfaceVar)
                            }
                        }
                    }
                }
            }

            if (expenses.isNotEmpty()) {
                Text("هزینه‌های مرتبط", style = MaterialTheme.typography.titleSmall, color = onSurfaceVar)
                expenses.forEach { exp ->
                    MatteSubCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(exp.title, style = MaterialTheme.typography.bodyMedium, color = onSurface)
                                Text(
                                    JalaliCalendar.fromMillis(exp.dateMillis).formatNumeric(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onSurfaceVar
                                )
                            }
                            Text(formatToman(exp.amount), style = MaterialTheme.typography.labelLarge, color = onSurface)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
