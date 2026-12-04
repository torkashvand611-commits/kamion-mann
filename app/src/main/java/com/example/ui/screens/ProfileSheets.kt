package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserPreferences
import com.example.domain.TrailerType
import com.example.domain.TruckCatalog
import com.example.ui.components.DriverAvatarBadge
import com.example.ui.components.DriverAvatarCatalog
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.MatteSubCard
import com.example.ui.components.MatteTextField
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TintedIconBadge
import com.example.ui.components.savePickedAvatarToInternalStorage
import com.example.util.JalaliCalendar
import com.example.util.formatKm
import com.example.util.formatNumber
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditTruckBottomSheet(
    driverName: String,
    driverPhone: String,
    avatarId: String,
    avatarFilePath: String,
    brand: String,
    model: String,
    buildYear: Int,
    odometerKm: Long,
    trailerType: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, Long, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(driverName) }
    var phone by remember { mutableStateOf(driverPhone) }
    var currentAvatarId by remember { mutableStateOf(avatarId) }
    var currentAvatarFilePath by remember { mutableStateOf(avatarFilePath) }
    var br by remember { mutableStateOf(brand) }
    var md by remember { mutableStateOf(model) }
    var yr by remember { mutableStateOf(buildYear.toString()) }
    var odo by remember { mutableStateOf(odometerKm.toString()) }
    var selectedTrailer by remember { mutableStateOf(TrailerType.fromString(trailerType)) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = savePickedAvatarToInternalStorage(context, uri)
            if (!savedPath.isNullOrBlank()) {
                currentAvatarFilePath = savedPath
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("ویرایش مشخصات راننده و کامیون", style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DriverAvatarBadge(
                    avatarId = currentAvatarId,
                    avatarFilePath = currentAvatarFilePath,
                    size = 56.dp,
                    borderColor = MaterialTheme.colorScheme.primary,
                    borderWidth = 2.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("تصویر پروفایل", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "انتخاب از گالری یا آواتار آماده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = "انتخاب عکس از گالری",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "گالری",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(DriverAvatarCatalog.presets) { preset ->
                    val isSelected = currentAvatarFilePath.isBlank() && currentAvatarId == preset.id
                    DriverAvatarBadge(
                        avatarId = preset.id,
                        avatarFilePath = "",
                        size = 46.dp,
                        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        borderWidth = if (isSelected) 2.5.dp else 1.dp,
                        modifier = Modifier.clickable {
                            currentAvatarId = preset.id
                            currentAvatarFilePath = ""
                        }
                    )
                }
            }

            MatteTextField(value = name, onValueChange = { name = it }, label = "نام راننده")
            MatteTextField(
                value = phone.toPersianDigits(),
                onValueChange = { phone = it.toEnglishDigits().filter { c -> c.isDigit() } },
                label = "شماره تماس",
                placeholder = "۰۹۱۲.......",
                keyboardType = KeyboardType.Phone
            )
            MatteTextField(value = br, onValueChange = { br = it }, label = "برند")
            MatteTextField(value = md, onValueChange = { md = it }, label = "مدل")

            Text("نوع کشنده / تریلر", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TrailerType.entries.forEach { tType ->
                    val active = tType == selectedTrailer
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedTrailer = tType }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tType.persianTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MatteTextField(
                    value = yr.toPersianDigits(),
                    onValueChange = { yr = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "سال ساخت",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                MatteTextField(
                    value = odo.toPersianDigits(),
                    onValueChange = { odo = it.toEnglishDigits().filter { c -> c.isDigit() } },
                    label = "کیلومتر فعلی",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1.3f)
                )
            }
            odo.toEnglishDigits().toLongOrNull()?.takeIf { it > 0L }?.let { parsed ->
                Text(
                    text = formatKm(parsed),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            OrangePrimaryButton(
                text = "ذخیره تغییرات",
                onClick = {
                    onSave(
                        name.trim(),
                        phone.toEnglishDigits().trim(),
                        br.trim(),
                        md.trim(),
                        yr.toEnglishDigits().toIntOrNull() ?: buildYear,
                        odo.toEnglishDigits().toLongOrNull() ?: odometerKm,
                        currentAvatarId,
                        currentAvatarFilePath,
                        selectedTrailer.name
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DocumentsBottomSheet(
    documents: List<DocumentWithStatus>,
    onDismiss: () -> Unit,
    onSaveDocument: (title: String, expiryMillis: Long) -> Unit,
    onDeleteDocument: (Long) -> Unit
) {
    var selectedDocTitle by remember { mutableStateOf(TruckCatalog.defaultDocuments.first()) }
    var customTitle by remember { mutableStateOf("") }
    var expiryMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 60L * 24 * 60 * 60 * 1000) }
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
            Text("مدیریت مدارک و سررسیدها (یادآوری ۳۰ و ۷ روز قبل)", style = MaterialTheme.typography.titleLarge)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (TruckCatalog.defaultDocuments + "مورد دلخواه").forEach { docName ->
                    val active = selectedDocTitle == docName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedDocTitle = docName }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            docName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else onSurface
                        )
                    }
                }
            }

            if (selectedDocTitle == "مورد دلخواه") {
                MatteTextField(value = customTitle, onValueChange = { customTitle = it }, label = "عنوان مدرک یا سررسید")
            }

            MatteSubCard(onClick = { showDatePicker = true }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تاریخ انقضا / سررسید", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                    Text(
                        JalaliCalendar.fromMillis(expiryMillis).formatReadable(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = onSurface
                    )
                }
            }

            OrangePrimaryButton(
                text = "ثبت تاریخ",
                onClick = {
                    val finalTitle = if (selectedDocTitle == "مورد دلخواه") customTitle.trim() else selectedDocTitle
                    if (finalTitle.isNotBlank()) {
                        onSaveDocument(finalTitle, expiryMillis)
                        customTitle = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (documents.isNotEmpty()) {
                Text("مدارک و سررسیدهای ثبت‌شده", style = MaterialTheme.typography.titleSmall, color = onSurfaceVar)
                documents.forEach { item ->
                    MatteSubCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.doc.title, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                Text(
                                    "تاریخ: ${JalaliCalendar.fromMillis(item.doc.expiryDateMillis).formatNumeric()} (${formatNumber(item.daysLeft)} روز مانده)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onSurfaceVar
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPillBadge(status = item.status)
                                IconButton(onClick = { onDeleteDocument(item.doc.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = onSurfaceVar)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlertsSettingsBottomSheet(
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onToggleOdometerReminder: (Boolean) -> Unit,
    onSelectHour: (Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onTestNotification: () -> Unit
) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = surfaceColor,
        contentColor = onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("تنظیمات هشدار و صدا", style = MaterialTheme.typography.titleLarge)

            MatteSubCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("یادآوری هفتگی ثبت کیلومتر", style = MaterialTheme.typography.titleSmall)
                        Text("هر ۷ روز در صورت ثبت نشدن کیلومتر جدید", style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                    }
                    Switch(
                        checked = preferences.odometerReminderEnabled,
                        onCheckedChange = onToggleOdometerReminder,
                        colors = SwitchDefaults.colors(checkedThumbColor = onPrimary, checkedTrackColor = primary)
                    )
                }
            }

            MatteSubCard {
                Text(
                    "ساعت یادآوری: ${preferences.reminderHour.toString().toPersianDigits()}:۰۰",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(7, 8, 9, 10, 14, 18, 20).forEach { hr ->
                        val selected = preferences.reminderHour == hr
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary else surfaceColor)
                                .clickable { onSelectHour(hr) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${hr.toString().toPersianDigits()}:۰۰",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) onPrimary else onSurface
                            )
                        }
                    }
                }
            }

            MatteSubCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("صدای هشدار یادآوری", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = preferences.reminderSoundEnabled,
                        onCheckedChange = onToggleSound,
                        colors = SwitchDefaults.colors(checkedThumbColor = onPrimary, checkedTrackColor = primary)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("لرزش هنگام اعلان", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = preferences.reminderVibrationEnabled,
                        onCheckedChange = onToggleVibration,
                        colors = SwitchDefaults.colors(checkedThumbColor = onPrimary, checkedTrackColor = primary)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    OrangePrimaryButton(
                        text = "مجوز اعلان",
                        onClick = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                OrangePrimaryButton(
                    text = "تست اعلان",
                    onClick = onTestNotification,
                    modifier = Modifier.weight(1f)
                )
            }

            MatteSubCard(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    }
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TintedIconBadge(icon = Icons.Outlined.BatteryChargingFull, contentDescription = null)
                    Column {
                        Text("مستثنی کردن از بهینه‌سازی باتری", style = MaterialTheme.typography.titleSmall)
                        Text("برای اجرای مطمئن یادآوری‌ها هنگام بسته بودن برنامه", style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BackupAndSettingsSheet(
    showBackup: Boolean,
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectAiLimit: (Int) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = surfaceColor,
        contentColor = onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showBackup) {
                Text("پشتیبان‌گیری و بازیابی", style = MaterialTheme.typography.titleLarge)
                Text(
                    "همه اطلاعات روی حافظه امن گوشی نگهداری می‌شوند. می‌توانید فایل پشتیبان بسازید یا آن را بازیابی کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onSurfaceVar
                )
                OrangePrimaryButton(
                    text = "ساخت فایل پشتیبان (JSON)",
                    icon = Icons.Outlined.Backup,
                    testTag = "backup_export_button",
                    onClick = onExportBackup,
                    modifier = Modifier.fillMaxWidth()
                )
                MatteSubCard(onClick = onImportBackup, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, tint = onSurface)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("بازیابی از فایل پشتیبان", style = MaterialTheme.typography.labelLarge, color = onSurface)
                    }
                }
            } else {
                Text("تنظیمات عمومی", style = MaterialTheme.typography.titleLarge)
                MatteSubCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("حالت شب (رانندگی در شب)", style = MaterialTheme.typography.titleSmall)
                            Text("تغییر ظاهر برنامه به رنگ تیره و آرامش چشم", style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                        }
                        Switch(
                            checked = preferences.isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(checkedThumbColor = onPrimary, checkedTrackColor = primary)
                        )
                    }
                }
                MatteSubCard {
                    Text(
                        "سقف پرسش روزانه دستیار هوشمند: ${preferences.dailyAiLimit.toString().toPersianDigits()} پیام",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 50, 100).forEach { cap ->
                            val selected = preferences.dailyAiLimit == cap
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) primary else surfaceColor)
                                    .clickable { onSelectAiLimit(cap) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    cap.toString().toPersianDigits(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) onPrimary else onSurface
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
