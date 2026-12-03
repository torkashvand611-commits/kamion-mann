package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MatteCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.components.TintedIconBadge
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.toPersianDigits
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = JalaliCalendar.today()

    val primary = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurface = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    StudioAtmosphereBox(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Clean Top Header with Today Pill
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(surfaceColor)
                            .border(1.dp, outlineColor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "میانگین ${state.avgDailyKm.roundToInt().toString().toPersianDigits()} کم/روز",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Shamsi Monthly Calendar Card
            item {
                MatteCard(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.previousMonth() },
                            modifier = Modifier
                                .size(38.dp)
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
                            style = MaterialTheme.typography.titleLarge,
                            color = onSurface
                        )
                        IconButton(
                            onClick = { viewModel.nextMonth() },
                            modifier = Modifier
                                .size(38.dp)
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

                    Spacer(modifier = Modifier.height(14.dp))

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

                    // Month days grid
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
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> primary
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
                                                    color = if (isSelected) onPrimary else onSurface
                                                )
                                                if (dots.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        dots.take(3).forEach { dotType ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isSelected) onPrimary else dotType.dotColor)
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
                    HorizontalDivider(thickness = 0.6.dp, color = outlineColor)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Legend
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

            // 3. Selected Day Events Card (Grouped cleanly)
            item {
                MatteCard(contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "رویدادهای ${state.selectedDate.formatReadable()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.selectedDayEvents.isEmpty()) {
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
                    } else {
                        state.selectedDayEvents.forEachIndexed { index, ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(ev.type.dotColor)
                                    )
                                    Column {
                                        Text(ev.title, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                        Text(ev.subtitle, style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                                    }
                                }
                                if (ev.status != null) {
                                    StatusPillBadge(status = ev.status)
                                }
                            }
                            if (index < state.selectedDayEvents.lastIndex) {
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

            // 4. Upcoming Reminders Grouped Card
            item {
                MatteCard(contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "یادآوری‌های نزدیک",
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.upcomingReminders.isEmpty()) {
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
                    } else {
                        val list = state.upcomingReminders.take(5)
                        list.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = onSurface)
                                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
                                }
                                StatusPillBadge(status = item.status)
                            }
                            if (index < list.lastIndex) {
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
