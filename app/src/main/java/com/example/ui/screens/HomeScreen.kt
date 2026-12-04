package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ServicePartEntity
import com.example.domain.TruckPartType
import com.example.ui.components.DriverAvatarBadge
import com.example.ui.components.LogServiceDialog
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.QuickOdometerDialog
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.theme.BrandRed
import com.example.ui.theme.NavyInk
import com.example.ui.theme.WarmOrange
import com.example.util.JalaliCalendar
import com.example.util.formatNumber
import kotlin.math.abs

private sealed interface HomeUpcomingRow {
    val sortKey: Long
    data class ServiceRow(
        val summary: com.example.domain.ServiceStatusSummary,
        override val sortKey: Long
    ) : HomeUpcomingRow

    data class DocumentRow(
        val docStatus: HomeDocumentStatus,
        override val sortKey: Long
    ) : HomeUpcomingRow
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    isDarkMode: Boolean,
    driverFirstName: String,
    avatarId: String,
    avatarFilePath: String,
    onToggleDarkMode: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = state.profile ?: return

    var showOdometerDialog by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showAddExpenseSheet by remember { mutableStateOf(false) }
    var showAddReminderSheet by remember { mutableStateOf(false) }
    var serviceDialogPart by remember { mutableStateOf<Pair<ServicePartEntity?, TruckPartType>?>(null) }

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    if (showOdometerDialog) {
        QuickOdometerDialog(
            currentOdometerKm = profile.currentOdometerKm,
            onDismiss = { showOdometerDialog = false },
            onSave = { newKm ->
                viewModel.updateOdometer(newKm)
                showOdometerDialog = false
            }
        )
    }

    if (showAddExpenseSheet) {
        HomeQuickAddExpenseSheet(
            currentOdometerKm = profile.currentOdometerKm,
            onDismiss = { showAddExpenseSheet = false },
            onSave = { title, cat, amount, dateMillis, odoKm ->
                viewModel.addExpense(title, cat, amount, dateMillis, odoKm)
                showAddExpenseSheet = false
            }
        )
    }

    if (showAddReminderSheet) {
        HomeQuickAddReminderSheet(
            onDismiss = { showAddReminderSheet = false },
            onSave = { title, expiryMillis ->
                viewModel.upsertDocument(title, expiryMillis)
                showAddReminderSheet = false
            }
        )
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = surfaceColor,
            contentColor = onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("اعلان‌ها و یادآوری‌ها", style = MaterialTheme.typography.titleLarge)
                if (state.upcomingReminders.isEmpty()) {
                    MatteSubCard {
                        Text(
                            "همه سرویس‌ها و مدارک کامیون در وضعیت مطلوب هستند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurfaceVar
                        )
                    }
                } else {
                    state.upcomingReminders.forEach { reminder ->
                        MatteSubCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(reminder.title, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                    Text(reminder.subtitle, style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                                }
                                StatusPillBadge(status = reminder.status)
                            }
                        }
                    }
                }
                TextButton(
                    onClick = {
                        showNotificationsSheet = false
                        onNavigateToCalendar()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("مشاهده تقویم یادآوری‌ها", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    serviceDialogPart?.let { (existingPart, defaultType) ->
        LogServiceDialog(
            initialPart = existingPart,
            initialPartType = defaultType,
            currentOdometerKm = profile.currentOdometerKm,
            onDismiss = { serviceDialogPart = null },
            onConfirm = { partId, name, type, perfKm, perfDate, partCost, laborCost, nextKm, nextDate, notes ->
                viewModel.logService(
                    partId = partId ?: existingPart?.id,
                    partName = name,
                    partType = type,
                    performedKm = perfKm,
                    performedDateMillis = perfDate,
                    partCost = partCost,
                    laborCost = laborCost,
                    nextDueKm = nextKm,
                    nextDueDateMillis = nextDate,
                    notes = notes
                )
                serviceDialogPart = null
            }
        )
    }

    val upcomingItems = remember(state.serviceSummaries, state.documentStatuses) {
        val svcRows = state.serviceSummaries.map { summary ->
            val urgencyDays = (summary.remainingDays?.toLong()
                ?: summary.remainingKm?.div(300L)
                ?: 999L)
            HomeUpcomingRow.ServiceRow(summary = summary, sortKey = urgencyDays)
        }
        val docRows = state.documentStatuses.map { docItem ->
            HomeUpcomingRow.DocumentRow(docStatus = docItem, sortKey = docItem.daysLeft.toLong())
        }
        (svcRows + docRows).sortedBy { it.sortKey }
    }

    val displayFullName = profile.driverName.ifBlank {
        driverFirstName.ifBlank { "راننده عزیز" }
    }

    StudioAtmosphereBox(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Minimal Editorial Top Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Text(
                            text = "سلام",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurfaceVar
                        )
                        Text(
                            text = displayFullName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val pillShape = RoundedCornerShape(50)
                    Surface(
                        modifier = Modifier.shadow(
                            elevation = if (isLight) 6.dp else 2.dp,
                            shape = pillShape,
                            ambientColor = NavyInk.copy(alpha = 0.14f),
                            spotColor = NavyInk.copy(alpha = 0.18f)
                        ),
                        shape = pillShape,
                        color = surfaceColor,
                        border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outlineColor),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box {
                                IconButton(
                                    onClick = { showNotificationsSheet = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .testTag("home_notification_bell")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "اعلان‌ها",
                                        tint = onSurface,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                if (state.upcomingReminders.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 6.dp, end = 6.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(BrandRed)
                                    )
                                }
                            }

                            DriverAvatarBadge(
                                avatarId = avatarId,
                                avatarFilePath = avatarFilePath,
                                size = 40.dp,
                                borderColor = MaterialTheme.colorScheme.secondary,
                                borderWidth = 1.6.dp,
                                modifier = Modifier
                                    .clickable(onClick = onNavigateToProfile)
                                    .testTag("home_profile_avatar")
                            )
                        }
                    }
                }
            }

            // 2. Folder-Tab Hero Card ("کامیون" on right cutout + English Truck Specs + Studio Hero Image)
            item {
                TruckFolderHeroCard(
                    brand = profile.brand,
                    model = profile.model,
                    buildYear = profile.buildYear,
                    trailerType = profile.trailerType
                )
            }

            // 3. Odometer Row: "کیلومتر فعلی ۵۰۰,۰۰۰ کیلومتر" on Right + "کیلومتر وارد کنید" pill on Left
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "کیلومتر فعلی",
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVar
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${formatNumber(profile.currentOdometerKm)} کیلومتر",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = onSurface
                        )
                    }

                    val pillShape = RoundedCornerShape(50)
                    Surface(
                        modifier = Modifier
                            .shadow(
                                elevation = if (isLight) 6.dp else 2.dp,
                                shape = pillShape,
                                ambientColor = NavyInk.copy(alpha = 0.14f),
                                spotColor = NavyInk.copy(alpha = 0.18f)
                            )
                            .clip(pillShape)
                            .clickable { showOdometerDialog = true }
                            .testTag("home_quick_odometer_button"),
                        shape = pillShape,
                        color = surfaceColor,
                        border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outlineColor),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "کیلومتر وارد کنید",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Speed,
                                    contentDescription = "ثبت کیلومتر",
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Three Quick Action White Tiles: سرویس جدید • هزینه جدید • یادآور جدید
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickActionTile(
                        title = "سرویس جدید",
                        icon = Icons.Outlined.Build,
                        accentColor = BrandRed,
                        onClick = { serviceDialogPart = null to TruckPartType.ENGINE },
                        testTag = "home_add_service_button",
                        modifier = Modifier.weight(1f)
                    )
                    HomeQuickActionTile(
                        title = "هزینه جدید",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        accentColor = if (isLight) NavyInk else Color(0xFF93C5FD),
                        onClick = { showAddExpenseSheet = true },
                        testTag = "home_add_expense_button",
                        modifier = Modifier.weight(1f)
                    )
                    HomeQuickActionTile(
                        title = "یادآور جدید",
                        icon = Icons.Outlined.Notifications,
                        accentColor = WarmOrange,
                        onClick = { showAddReminderSheet = true },
                        testTag = "home_add_reminder_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Section Header: "نزدیک‌ترین سرویس و یادآوری"
            item {
                Text(
                    text = "نزدیک‌ترین سرویس و یادآوری",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (upcomingItems.isEmpty()) {
                item {
                    MatteCard(contentPadding = PaddingValues(18.dp)) {
                        Text(
                            text = "هنوز سرویس یا یادآوری ثبت نشده است. از دکمه‌های بالا سرویس یا یادآور جدید اضافه کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurfaceVar
                        )
                    }
                }
            } else {
                items(
                    items = upcomingItems,
                    key = { row ->
                        when (row) {
                            is HomeUpcomingRow.ServiceRow -> "svc_${row.summary.part.id}"
                            is HomeUpcomingRow.DocumentRow -> "doc_${row.docStatus.doc.id}"
                        }
                    }
                ) { row ->
                    when (row) {
                        is HomeUpcomingRow.ServiceRow -> {
                            val s = row.summary
                            UpcomingServiceOrReminderCard(
                                title = s.part.name,
                                partType = s.part.partType,
                                status = s.status,
                                primaryLabel = if (s.part.lastPerformedKm > 0L) "کیلومتر قبلی" else null,
                                primaryValue = if (s.part.lastPerformedKm > 0L) "${formatNumber(s.part.lastPerformedKm)} کیلومتر" else null,
                                secondaryLabel = "تاریخ قبلی",
                                secondaryValue = JalaliCalendar.fromMillis(s.part.lastPerformedDateMillis).formatNumeric(),
                                remainingValueText = formatServiceRemainingShort(s),
                                progressFraction = s.progressFraction,
                                isDocument = false,
                                onClick = {
                                    val pt = runCatching { TruckPartType.valueOf(s.part.partType) }
                                        .getOrDefault(TruckPartType.ENGINE)
                                    serviceDialogPart = s.part to pt
                                },
                                testTag = "service_row_${s.part.id}"
                            )
                        }

                        is HomeUpcomingRow.DocumentRow -> {
                            val d = row.docStatus
                            val remLabel = when {
                                d.daysLeft < 0 -> "${formatNumber(abs(d.daysLeft))} روز گذشته"
                                d.daysLeft == 0 -> "امروز"
                                else -> "${formatNumber(d.daysLeft)} روز"
                            }
                            UpcomingServiceOrReminderCard(
                                title = d.doc.title,
                                partType = null,
                                status = d.status,
                                primaryLabel = null,
                                primaryValue = null,
                                secondaryLabel = "تاریخ سررسید",
                                secondaryValue = JalaliCalendar.fromMillis(d.doc.expiryDateMillis).formatNumeric(),
                                remainingValueText = remLabel,
                                progressFraction = d.progressFraction,
                                isDocument = true,
                                onClick = onNavigateToCalendar,
                                testTag = "doc_row_${d.doc.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}
