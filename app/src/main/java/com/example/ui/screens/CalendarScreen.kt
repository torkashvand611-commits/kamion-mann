package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.ReminderKind
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.components.TintedIconBadge
import com.example.ui.theme.NavyInk
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.formatNumber
import com.example.util.toPersianDigits
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = JalaliCalendar.today()

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onSecondary = MaterialTheme.colorScheme.onSecondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurface = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    StudioAtmosphereBox(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Frosted Top Header with Avg Daily Km Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "تقویم و یادآوری‌ها",
                            style = MaterialTheme.typography.headlineSmall,
                            color = onSurface
                        )
                        Text(
                            text = "امروز ${today.formatReadable()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVar
                        )
                    }
                    Surface(
                        modifier = Modifier.shadow(
                            elevation = if (isLight) 4.dp else 1.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = NavyInk.copy(alpha = 0.12f),
                            spotColor = NavyInk.copy(alpha = 0.16f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, if (isLight) Color.White.copy(alpha = 0.85f) else outlineColor),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Text(
                            text = "میانگین ${formatNumber(state.avgDailyKm.roundToInt())} کیلومتر در روز",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // 2. Frosted Shamsi Monthly Calendar Card
            item {
                MatteCard(
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.previousMonth() },
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(
                                    elevation = if (isLight) 4.dp else 1.dp,
                                    shape = CircleShape,
                                    ambientColor = NavyInk.copy(alpha = 0.14f)
                                )
                                .clip(CircleShape)
                                .background(subSurface)
                                .testTag("calendar_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "ماه قبل",
                                tint = onSurface
                            )
                        }
                        Text(
                            text = "${JalaliCalendar.monthName(state.currentMonth)} ${state.currentMonthYear.toString().toPersianDigits()}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = onSurface
                        )
                        IconButton(
                            onClick = { viewModel.nextMonth() },
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(
                                    elevation = if (isLight) 4.dp else 1.dp,
                                    shape = CircleShape,
                                    ambientColor = NavyInk.copy(alpha = 0.14f)
                                )
                                .clip(CircleShape)
                                .background(subSurface)
                                .testTag("calendar_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = "ماه بعد",
                                tint = onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weekday headers (شنبه تا جمعه)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        JalaliCalendar.weekdayShortNames.forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = onSurfaceVar,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val firstDayOffset = JalaliCalendar.weekdayIndex(
                        JalaliDate(state.currentMonthYear, state.currentMonth, 1)
                    )
                    val totalDays = JalaliCalendar.daysInMonth(state.currentMonthYear, state.currentMonth)
                    val totalCells = firstDayOffset + totalDays
                    val rows = (totalCells + 6) / 7

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (col in 0..6) {
                                    val cellIndex = row * 7 + col
                                    val dayNumber = cellIndex - firstDayOffset + 1
                                    if (dayNumber in 1..totalDays) {
                                        val isSelected = state.selectedDate.year == state.currentMonthYear &&
                                            state.selectedDate.month == state.currentMonth &&
                                            state.selectedDate.day == dayNumber
                                        val isToday = today.year == state.currentMonthYear &&
                                            today.month == state.currentMonth &&
                                            today.day == dayNumber
                                        val dots = state.dayDots[dayNumber].orEmpty()

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.shadow(
                                                            elevation = 6.dp,
                                                            shape = CircleShape,
                                                            ambientColor = secondary.copy(alpha = 0.45f),
                                                            spotColor = secondary.copy(alpha = 0.55f)
                                                        )
                                                    } else Modifier
                                                )
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> secondary
                                                        isToday -> subSurface
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                                    color = if (isToday && !isSelected) primary else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable { viewModel.selectDay(dayNumber) }
                                                .testTag("calendar_day_$dayNumber"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = dayNumber.toString().toPersianDigits(),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) onSecondary else onSurface
                                                )
                                                if (dots.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        dots.take(3).forEach { dotType ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isSelected) onSecondary else dotType.dotColor)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.6.dp, color = outlineColor.copy(alpha = 0.65f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CalendarEventType.entries.forEach { t ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(t.dotColor)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(t.label, style = MaterialTheme.typography.labelSmall, color = onSurfaceVar)
                            }
                        }
                    }
                }
            }

            // 3. Timeline Header & Selected Day Floating Event Cards (matching Frosted Reminder reference)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.selectedDate.formatReadable(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = onSurface
                        )
                        val countLabel = if (state.selectedDate == today) {
                            "امروز • ${formatNumber(state.selectedDayEvents.size)} مورد"
                        } else {
                            "${formatNumber(state.selectedDayEvents.size)} رویداد"
                        }
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = onSurfaceVar
                        )
                    }

                    if (state.selectedDayEvents.isEmpty()) {
                        MatteCard(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TintedIconBadge(
                                    icon = Icons.Outlined.EventAvailable,
                                    contentDescription = null,
                                    tint = onSurfaceVar
                                )
                                Text(
                                    text = "برای این روز رویداد یا سرویسی ثبت نشده است.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = onSurfaceVar
                                )
                            }
                        }
                    } else {
                        state.selectedDayEvents.forEachIndexed { idx, ev ->
                            val eventIcon = when (ev.type) {
                                CalendarEventType.SERVICE -> serviceIconForItem(ev.title, isDocument = false)
                                CalendarEventType.DOCUMENT -> serviceIconForItem(ev.title, isDocument = true)
                                CalendarEventType.EXPENSE -> Icons.Outlined.ReceiptLong
                                CalendarEventType.INCOME -> Icons.Outlined.AccountBalanceWallet
                            }
                            TimelineEventCardRow(
                                title = ev.title,
                                subtitle = ev.subtitle,
                                dotColor = ev.type.dotColor,
                                icon = eventIcon,
                                status = ev.status,
                                showBottomLine = idx < state.selectedDayEvents.lastIndex
                            )
                        }
                    }
                }
            }

            // 4. Upcoming Reminders Timeline Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "یادآوری‌های نزدیک",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = onSurface
                        )
                        Text(
                            text = "${formatNumber(state.upcomingReminders.size)} یادآور",
                            style = MaterialTheme.typography.labelMedium,
                            color = onSurfaceVar
                        )
                    }

                    if (state.upcomingReminders.isEmpty()) {
                        MatteCard(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TintedIconBadge(
                                    icon = Icons.Outlined.NotificationsNone,
                                    contentDescription = null,
                                    tint = onSurfaceVar
                                )
                                Text(
                                    text = "همه سرویس‌ها و مدارک در وضعیت عادی هستند.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = onSurfaceVar
                                )
                            }
                        }
                    } else {
                        val list = state.upcomingReminders.take(6)
                        list.forEachIndexed { idx, item ->
                            TimelineEventCardRow(
                                title = item.title,
                                subtitle = item.subtitle,
                                dotColor = item.status.color,
                                icon = serviceIconForItem(item.title, isDocument = item.kind == ReminderKind.DOCUMENT),
                                status = item.status,
                                showBottomLine = idx < list.lastIndex
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineEventCardRow(
    title: String,
    subtitle: String,
    dotColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    status: com.example.domain.PartStatus?,
    showBottomLine: Boolean
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Timeline rail with ring dot
        Column(
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(2.5.dp, dotColor, CircleShape)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .width(2.dp)
                    .background(if (showBottomLine) outlineColor.copy(alpha = 0.65f) else Color.Transparent)
            )
        }

        // Elevated frosted card
        MatteCard(
            modifier = Modifier.weight(1f),
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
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
                        tint = dotColor,
                        badgeSize = 38.dp,
                        iconSize = 19.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVar
                        )
                    }
                }
                if (status != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPillBadge(status = status)
                }
            }
        }
    }
}
