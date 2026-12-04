package com.example.ui.screens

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
import androidx.compose.foundation.layout.safeDrawingPadding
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
import com.example.domain.TrailerType
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.OnboardingBrandCatalog
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import com.example.ui.theme.NavyInk
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmOrange
import com.example.util.formatNumber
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

    LaunchedEffect(pagerState.currentPage) {
        onBrandFocused(pagerState.currentPage)
    }

    // Full-screen Warm Autumn Glow Crimson gradient (no card boxes around logos)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BrandRed,
                        Color(0xFFA2171A),
                        NavyInk
                    )
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        WarmOrange.copy(alpha = 0.24f),
                        Color.Transparent
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 72.dp),
            contentAlignment = Alignment.Center
        ) {
            val itemWidth = 196.dp
            val sidePadding = ((maxWidth - itemWidth) / 2).coerceAtLeast(64.dp)

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = sidePadding),
                pageSpacing = 18.dp,
                beyondViewportPageCount = 2,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val option = brandOptions[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                val focusFraction = (1f - pageOffset.coerceIn(0f, 1f))
                val scale = lerp(0.72f, 1.10f, focusFraction)
                val alpha = lerp(0.36f, 1.0f, focusFraction)
                val isCentered = pagerState.currentPage == page

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            if (isCentered) {
                                onBrandSelectedAndProceed(page)
                            } else {
                                scope.launch { pagerState.animateScrollToPage(page) }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 20.dp)
                        .testTag("brand_${option.brand}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(188.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MonochromeWhite.copy(alpha = 0.96f),
                                        MonochromeWhite.copy(alpha = 0.78f),
                                        MonochromeWhite.copy(alpha = 0.22f),
                                        Color.Transparent
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        BrandLogoMark(
                            brand = option.brand,
                            size = 134.dp,
                            primaryTint = NavyInk,
                            accentTint = BrandRed,
                            cutoutTextTint = MonochromeWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = option.englishTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp
                        ),
                        color = MonochromeWhite,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = option.subtitleFa,
                        style = MaterialTheme.typography.titleSmall,
                        color = MonochromeWhite.copy(alpha = if (isCentered) 0.94f else 0.72f),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                brandOptions.forEachIndexed { idx, _ ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .width(if (active) 20.dp else 6.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) WarmAmber else MonochromeWhite.copy(alpha = 0.32f)
                            )
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            Text(
                text = "${(pagerState.currentPage + 1).toString().toPersianDigits()} از ${brandOptions.size.toString().toPersianDigits()} • برای ادامه لمس کنید",
                style = MaterialTheme.typography.labelMedium,
                color = MonochromeWhite.copy(alpha = 0.88f),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onBrandSelectedAndProceed(pagerState.currentPage) }
                    .padding(horizontal = 16.dp, vertical = 4.dp)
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
    selectedTrailerType: TrailerType,
    onTrailerTypeChange: (TrailerType) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrandLogoMark(
                    brand = selectedBrand,
                    size = 116.dp,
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

            // Row 1: نوع + تیپ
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

            // Row 2: نوع کشنده (Trailer Type)
            NotchedPillDropdown(
                label = "نوع کشنده / تریلر",
                selectedValue = selectedTrailerType.persianTitle,
                options = TrailerType.entries.map { it.persianTitle },
                onSelect = { label ->
                    onTrailerTypeChange(TrailerType.fromString(label))
                },
                testTag = "onboarding_trailer_type"
            )

            // Row 3: سال ساخت + کارکرد
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NotchedPillDropdown(
                    label = "سال ساخت",
                    selectedValue = selectedYear.toPersianDigits(),
                    options = yearOptions.map { it.toPersianDigits() },
                    onSelect = { picked -> onYearChange(picked.toEnglishDigits()) },
                    forceLtrValue = false,
                    testTag = "onboarding_year",
                    modifier = Modifier.weight(0.95f)
                )
                NotchedPillTextField(
                    label = "کارکرد",
                    value = odometerText.toPersianDigits(),
                    onValueChange = { input ->
                        val digits = input.toEnglishDigits().filter { it.isDigit() }
                        if (digits.length <= 9) onOdometerChange(digits)
                    },
                    placeholder = "۹۰۰۰۰۰",
                    suffix = "کیلومتر",
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    forceLtrInput = false,
                    isError = errorMessage != null,
                    testTag = "onboarding_odometer",
                    modifier = Modifier.weight(1.25f)
                )
            }

            val parsedOdo = odometerText.toEnglishDigits().toLongOrNull()
            if (parsedOdo != null && parsedOdo > 0L) {
                Text(
                    text = "کارکرد ثبتی: ${formatNumber(parsedOdo)} کیلومتر",
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurfaceVar,
                    fontWeight = FontWeight.Medium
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
