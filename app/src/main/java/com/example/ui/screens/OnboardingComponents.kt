package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandRed
import com.example.ui.theme.NavyInk

/**
 * Pill-shaped outlined input where the label breaks and sits directly ON the top border stroke,
 * matching the hand-drawn wireframe aesthetic.
 */
@Composable
fun NotchedPillTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    forceLtrInput: Boolean = false,
    isError: Boolean = false,
    testTag: String? = null
) {
    val bgMaskColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        value.isNotBlank() -> primary.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.outline
    }

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    Box(modifier = modifier.fillMaxWidth()) {
        // Capsule Bordered Input Body (offset down 9.dp so label overlaps the top border line cleanly)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 9.dp)
                .heightIn(min = 52.dp)
                .shadow(
                    elevation = if (isLight) 5.dp else 2.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = NavyInk.copy(alpha = 0.14f),
                    spotColor = NavyInk.copy(alpha = 0.18f)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(surfaceColor)
                .border(1.3.dp, borderColor, RoundedCornerShape(26.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val fieldBlock: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = onSurfaceVar.copy(alpha = 0.52f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = onSurface,
                                fontWeight = FontWeight.Bold
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                            cursorBrush = SolidColor(primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                        )
                    }
                    if (!suffix.isNullOrBlank()) {
                        Text(
                            text = suffix,
                            style = MaterialTheme.typography.labelMedium,
                            color = primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }

            if (forceLtrInput) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    fieldBlock()
                }
            } else {
                fieldBlock()
            }
        }

        // Notched Label resting directly on the top border line
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (isError) MaterialTheme.colorScheme.error else onSurfaceVar,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp)
                .background(bgMaskColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp)
        )
    }
}

/**
 * Pill-shaped outlined dropdown selector where the label sits directly ON the top border stroke.
 */
@Composable
fun NotchedPillDropdown(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    forceLtrValue: Boolean = false,
    testTag: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val bgMaskColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val borderColor = if (expanded) primary else MaterialTheme.colorScheme.outline

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    Box(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 9.dp)) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .shadow(
                        elevation = if (isLight) 5.dp else 2.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = NavyInk.copy(alpha = 0.14f),
                        spotColor = NavyInk.copy(alpha = 0.18f)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { expanded = true }
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
                shape = RoundedCornerShape(26.dp),
                color = surfaceColor,
                border = BorderStroke(1.3.dp, borderColor),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (forceLtrValue) LayoutDirection.Ltr else LocalLayoutDirection.current
                    ) {
                        Text(
                            text = selectedValue,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = label,
                        tint = primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(surfaceColor)
                    .heightIn(max = 280.dp)
            ) {
                options.forEach { option ->
                    val isSelected = option == selectedValue
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) primary else onSurface
                            )
                        },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }

        // Notched Label resting directly on the top border line
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (expanded) primary else onSurfaceVar,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp)
                .background(bgMaskColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp)
        )
    }
}

@Composable
fun PillRedActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        modifier = modifier
            .widthIn(max = 270.dp)
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = RoundedCornerShape(50),
                ambientColor = BrandRed.copy(alpha = 0.35f),
                spotColor = BrandRed.copy(alpha = 0.45f)
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
