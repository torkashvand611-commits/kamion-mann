package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.TrailerType
import com.example.ui.components.DriverAvatarBadge
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.OnboardingBrandCatalog
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.components.TintedIconBadge
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import com.example.ui.theme.NavyInk
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmOrange
import com.example.util.JalaliCalendar
import com.example.util.formatNumber
import com.example.util.toPersianDigits

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = state.profile

    var showEditTruckSheet by remember { mutableStateOf(false) }
    var showDocumentsSheet by remember { mutableStateOf(false) }
    var showAlertsSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showAppSettingsSheet by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onSecondary = MaterialTheme.colorScheme.onSecondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    if (showEditTruckSheet && profile != null) {
        EditTruckBottomSheet(
            driverName = profile.driverName,
            driverPhone = state.preferences.driverPhone,
            avatarId = state.preferences.avatarId,
            avatarFilePath = state.preferences.avatarFilePath,
            brand = profile.brand,
            model = profile.model,
            buildYear = profile.buildYear,
            odometerKm = profile.currentOdometerKm,
            trailerType = profile.trailerType,
            onDismiss = { showEditTruckSheet = false },
            onSave = { name, phone, br, md, yr, odo, avId, avPath, trType ->
                viewModel.updateProfile(name, phone, br, md, yr, odo, trType)
                viewModel.setDriverAvatar(avId, avPath)
                showEditTruckSheet = false
            }
        )
    }

    if (showDocumentsSheet) {
        DocumentsBottomSheet(
            documents = state.documents,
            onDismiss = { showDocumentsSheet = false },
            onSaveDocument = { title, expiryMillis ->
                viewModel.upsertDocument(title = title, expiryDateMillis = expiryMillis)
            },
            onDeleteDocument = { viewModel.deleteDocument(it) }
        )
    }

    if (showAlertsSheet) {
        AlertsSettingsBottomSheet(
            preferences = state.preferences,
            onDismiss = { showAlertsSheet = false },
            onToggleOdometerReminder = { viewModel.setOdometerReminderEnabled(it) },
            onSelectHour = { viewModel.setReminderHour(it) },
            onToggleSound = { viewModel.setSoundEnabled(it) },
            onToggleVibration = { viewModel.setVibrationEnabled(it) },
            onTestNotification = { viewModel.testReminderNow() }
        )
    }

    if (showBackupSheet || showAppSettingsSheet) {
        BackupAndSettingsSheet(
            showBackup = showBackupSheet,
            preferences = state.preferences,
            onDismiss = {
                showBackupSheet = false
                showAppSettingsSheet = false
            },
            onExportBackup = {
                val todayStr = JalaliCalendar.today().formatNumeric().replace("/", "-")
                exportLauncher.launch("kamioun-man-backup-$todayStr.json")
            },
            onImportBackup = {
                importLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onToggleDarkMode = { viewModel.setDarkMode(it) },
            onSelectAiLimit = { viewModel.setDailyAiLimit(it) }
        )
    }

    StudioAtmosphereBox(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar ("پروفایل" + floating circular bell button)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "پروفایل",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = onSurface
                    )
                    Surface(
                        modifier = Modifier.shadow(
                            elevation = if (isLight) 6.dp else 2.dp,
                            shape = CircleShape,
                            ambientColor = NavyInk.copy(alpha = 0.14f)
                        ),
                        shape = CircleShape,
                        color = surfaceColor,
                        border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outlineColor),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        IconButton(
                            onClick = { showAlertsSheet = true },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "تنظیمات اعلان",
                                tint = onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            state.feedbackMessage?.let { msg ->
                item {
                    MatteCard(borderColor = StatusNormalGreen, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = StatusNormalGreen)
                                Text(msg, style = MaterialTheme.typography.bodyMedium, color = onSurface)
                            }
                            TextButton(onClick = { viewModel.clearFeedback() }) {
                                Text("بستن", color = primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Frosted Profile Card with Overlapping Avatar, Truck Pill Badge & 3 Stat Tiles
            item {
                val trailerTitle = TrailerType.fromString(profile?.trailerType).persianTitle
                val engBrand = profile?.brand?.let { OnboardingBrandCatalog.englishTitleForBrand(it) }.orEmpty()
                val truckPillLabel = listOf(engBrand, profile?.model.orEmpty(), trailerTitle)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")

                Box(modifier = Modifier.fillMaxWidth()) {
                    MatteCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 36.dp),
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 48.dp, bottom = 18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = profile?.driverName ?: "راننده عزیز",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(secondary)
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = truckPillLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = onSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (state.preferences.driverPhone.isNotBlank()) {
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = state.preferences.driverPhone.toPersianDigits(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onSurfaceVar
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfileStatTile(
                                value = formatNumber(profile?.currentOdometerKm ?: 0L),
                                label = "کیلومتر",
                                modifier = Modifier.weight(1.3f)
                            )
                            ProfileStatTile(
                                value = formatNumber(state.serviceCount),
                                label = "سرویس‌ها",
                                modifier = Modifier.weight(0.85f)
                            )
                            ProfileStatTile(
                                value = formatNumber(state.documents.size),
                                label = "مدارک",
                                modifier = Modifier.weight(0.85f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Deep Navy Status Strip (matching Frosted Profile dark banner strip)
                        val stripBg = if (isLight) NavyInk else Color(0xFF1E293B)
                        val hasExpiring = state.expiringDocuments.isNotEmpty()
                        val firstDoc = state.expiringDocuments.firstOrNull()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(stripBg)
                                .clickable { showDocumentsSheet = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (hasExpiring) Icons.Outlined.WarningAmber else Icons.Outlined.Badge,
                                    contentDescription = "مدارک",
                                    tint = if (hasExpiring) WarmAmber else MonochromeWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (hasExpiring) {
                                            "${formatNumber(state.expiringDocuments.size)} مدرک یا سررسید نزدیک"
                                        } else {
                                            "همه مدارک و سررسیدها مرتب است"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MonochromeWhite
                                    )
                                    Text(
                                        text = if (firstDoc != null) {
                                            "${firstDoc.doc.title} • ${formatNumber(firstDoc.daysLeft)} روز مانده"
                                        } else {
                                            "ثبت بیمه، کارت سلامت، چک و قسط"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MonochromeWhite.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MonochromeWhite)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (hasExpiring) "بررسی" else "مدیریت",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyInk
                                )
                            }
                        }
                    }

                    // Overlapping Circular Avatar centered at top edge
                    DriverAvatarBadge(
                        avatarId = state.preferences.avatarId,
                        avatarFilePath = state.preferences.avatarFilePath,
                        size = 72.dp,
                        borderColor = MaterialTheme.colorScheme.surface,
                        borderWidth = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .shadow(
                                elevation = if (isLight) 8.dp else 3.dp,
                                shape = CircleShape,
                                ambientColor = NavyInk.copy(alpha = 0.22f)
                            )
                            .clickable { showEditTruckSheet = true }
                            .testTag("profile_avatar_badge")
                    )
                }
            }

            // Rounded Grouped Settings Menu Card
            item {
                MatteCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.setDarkMode(!state.preferences.isDarkMode) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("profile_dark_mode_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TintedIconBadge(
                            icon = Icons.Outlined.DarkMode,
                            contentDescription = "حالت شب",
                            tint = if (isLight) NavyInk else WarmAmber
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("حالت شب", style = MaterialTheme.typography.titleSmall, color = onSurface)
                            Text(
                                text = if (state.preferences.isDarkMode) "تم تیره مخصوص شب فعال است" else "تم روشن فعال است",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSurfaceVar
                            )
                        }
                        Switch(
                            checked = state.preferences.isDarkMode,
                            onCheckedChange = { viewModel.setDarkMode(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = onPrimary, checkedTrackColor = primary),
                            modifier = Modifier.testTag("profile_dark_mode_switch")
                        )
                    }
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Outlined.LocalShipping,
                        iconTint = BrandRed,
                        title = "مشخصات کامیون و کشنده",
                        testTag = "profile_menu_truck",
                        onClick = { showEditTruckSheet = true }
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Outlined.Badge,
                        iconTint = WarmOrange,
                        title = "مدارک، کارت سلامت و سررسیدها",
                        badgeCount = state.expiringDocuments.size,
                        testTag = "profile_menu_documents",
                        onClick = { showDocumentsSheet = true }
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Outlined.NotificationsActive,
                        iconTint = if (isLight) NavyInk else WarmAmber,
                        title = "تنظیمات هشدار و صدا",
                        testTag = "profile_menu_alerts",
                        onClick = { showAlertsSheet = true }
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Outlined.Backup,
                        iconTint = StatusNormalGreen,
                        title = "پشتیبان‌گیری",
                        testTag = "profile_menu_backup",
                        onClick = { showBackupSheet = true }
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Outlined.Settings,
                        iconTint = onSurfaceVar,
                        title = "تنظیمات دستیار",
                        testTag = "profile_menu_settings",
                        onClick = { showAppSettingsSheet = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    MatteSubCard(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    )
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    badgeCount: Int = 0,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TintedIconBadge(icon = icon, contentDescription = title, tint = iconTint)
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StatusOverdueRed)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    badgeCount.toString().toPersianDigits(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MonochromeWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
