package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.OnboardingBrandCatalog
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun BrandCarouselStep(
    initialBrandIndex: Int,
    onBrandFocused: (Int) -> Unit,
    onBrandSelectedAndProceed: (Int) -> Unit
) {
    val brandOptions = remember { OnboardingBrandCatalog.options }
    val pagerState = rememberPagerState(
        initialPage = initialBrandIndex.coerceIn(0, brandOptions.lastIndex),
        pageCount = { brandOptions.size }
    )
    val scope = rememberCoroutineScope()
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    LaunchedEffect(pagerState.currentPage) {
        onBrandFocused(pagerState.currentPage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp)
        ) {
            Text(
                text = "کامیون خود را انتخاب کنید.",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "با کشیدن به چپ و راست برند را پیدا کرده و برای ادامه روی لوگو بزنید",
                style = MaterialTheme.typography.bodySmall,
                color = onSurfaceVar,
                textAlign = TextAlign.Center
            )
        }

        // Striking Crimson Red Gradient Showcase containing the swipeable brand logos
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            shadowElevation = 12.dp,
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                BrandRed,
                                Color(0xFFA80002),
                                Color(0xFF1D0406)
                            )
                        )
                    )
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val itemWidth = 156.dp
                    val sidePadding = ((maxWidth - itemWidth) / 2).coerceAtLeast(60.dp)

                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = sidePadding),
                        pageSpacing = 14.dp,
                        beyondViewportPageCount = 2,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val option = brandOptions[page]
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        val focusFraction = (1f - pageOffset.coerceIn(0f, 1f))
                        val scale = lerp(0.68f, 1.06f, focusFraction)
                        val alpha = lerp(0.40f, 1.0f, focusFraction)
                        val isCentered = pagerState.currentPage == page

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    this.alpha = alpha
                                }
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    if (isCentered) Color.White.copy(alpha = 0.12f) else Color.Transparent
                                )
                                .border(
                                    width = if (isCentered) 1.2.dp else 0.dp,
                                    color = if (isCentered) Color.White.copy(alpha = 0.34f) else Color.Transparent,
                                    shape = RoundedCornerShape(26.dp)
                                )
                                .clickable {
                                    if (isCentered) {
                                        onBrandSelectedAndProceed(page)
                                    } else {
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 16.dp)
                                .testTag("brand_${option.brand}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BrandLogoMark(
                                brand = option.brand,
                                size = 112.dp,
                                primaryTint = MonochromeWhite,
                                accentTint = Color(0xFFFFD4D4),
                                cutoutTextTint = Color(0xFF9E0002)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = option.englishTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp
                                ),
                                color = MonochromeWhite,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.subtitleFa,
                                style = MaterialTheme.typography.labelMedium,
                                color = MonochromeWhite.copy(alpha = if (isCentered) 0.94f else 0.72f),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Bottom counter badge inside gradient stage
                Text(
                    text = "${(pagerState.currentPage + 1).toString().toPersianDigits()} از ${brandOptions.size.toString().toPersianDigits()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MonochromeWhite.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact page dots for 16 brands
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                brandOptions.forEachIndexed { idx, _ ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .width(if (active) 18.dp else 6.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (active) primary else outlineColor)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            Text(
                text = "برای انتخاب «${brandOptions[pagerState.currentPage].subtitleFa}» روی لوگو ضربه بزنید",
                style = MaterialTheme.typography.labelMedium,
                color = primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onBrandSelectedAndProceed(pagerState.currentPage) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("onboarding_brand_tap_hint")
            )
        }
    }
}

@Composable
fun TruckSpecsStep(
    selectedBrand: String,
    selectedBrandEnglish: String,
    seriesTypes: List<String>,
    selectedSeriesType: String,
    onSeriesChange: (String) -> Unit,
    variants: List<String>,
    selectedVariant: String,
    onVariantChange: (String) -> Unit,
    customModelName: String,
    onCustomModelChange: (String) -> Unit,
    yearOptions: List<String>,
    selectedYear: String,
    onYearChange: (String) -> Unit,
    odometerText: String,
    onOdometerChange: (String) -> Unit,
    errorMessage: String?,
    onNext: () -> Unit
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val needsCustomModel = selectedSeriesType == "سایر" || selectedVariant == "مدل دلخواه"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 430.dp)
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Large Brand Logo at Top Center
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrandLogoMark(
                    brand = selectedBrand,
                    size = 124.dp,
                    primaryTint = onSurface,
                    accentTint = primary
                )
                Text(
                    text = "$selectedBrandEnglish • $selectedBrand",
                    style = MaterialTheme.typography.titleSmall,
                    color = onSurfaceVar,
                    fontWeight = FontWeight.Bold
                )
            }

            // Row 1: نوع + تیپ (Notched border labels directly on pill border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NotchedPillDropdown(
                    label = "نوع",
                    selectedValue = selectedSeriesType,
                    options = seriesTypes,
                    onSelect = onSeriesChange,
                    modifier = Modifier.weight(1f)
                )
                NotchedPillDropdown(
                    label = "تیپ",
                    selectedValue = selectedVariant,
                    options = variants,
                    onSelect = onVariantChange,
                    forceLtrValue = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (needsCustomModel) {
                NotchedPillTextField(
                    label = "نام مدل",
                    value = customModelName,
                    onValueChange = onCustomModelChange,
                    placeholder = "مثلاً کینگ‌لانگ ۴۶۰"
                )
            }

            // Row 2: سال ساخت + کارکرد (Notched border labels directly on pill border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NotchedPillDropdown(
                    label = "سال ساخت",
                    selectedValue = selectedYear,
                    options = yearOptions,
                    onSelect = onYearChange,
                    forceLtrValue = true,
                    testTag = "onboarding_year",
                    modifier = Modifier.weight(1f)
                )
                NotchedPillTextField(
                    label = "کارکرد",
                    value = odometerText,
                    onValueChange = { input ->
                        val digits = input.toEnglishDigits().filter { it.isDigit() }
                        if (digits.length <= 9) onOdometerChange(digits)
                    },
                    placeholder = "900000",
                    suffix = "km",
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    forceLtrInput = true,
                    isError = errorMessage != null,
                    testTag = "onboarding_odometer",
                    modifier = Modifier.weight(1.1f)
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PillRedActionButton(
                text = "بعدی",
                onClick = onNext,
                testTag = "onboarding_specs_next"
            )
        }
    }
}
