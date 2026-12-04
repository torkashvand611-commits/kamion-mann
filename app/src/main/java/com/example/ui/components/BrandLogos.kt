package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class BrandSeriesOption(
    val typeName: String,
    val variants: List<String>
)

data class OnboardingBrandOption(
    val brand: String,
    val englishTitle: String,
    val subtitleFa: String,
    val series: List<BrandSeriesOption>
)

object OnboardingBrandCatalog {
    val options = listOf(
        // 1. ولوو (Volvo) – 8 مدل
        OnboardingBrandOption(
            brand = "ولوو",
            englishTitle = "VOLVO",
            subtitleFa = "ولوو",
            series = listOf(
                BrandSeriesOption("FH", listOf("500", "480", "460", "440", "420")),
                BrandSeriesOption("FM", listOf("460")),
                BrandSeriesOption("NH", listOf("12")),
                BrandSeriesOption("F", listOf("12"))
            )
        ),
        // 2. اسکانیا (Scania) – 8 مدل
        OnboardingBrandOption(
            brand = "اسکانیا",
            englishTitle = "SCANIA",
            subtitleFa = "اسکانیا",
            series = listOf(
                BrandSeriesOption("R", listOf("500", "450", "440", "420")),
                BrandSeriesOption("S", listOf("500")),
                BrandSeriesOption("G", listOf("410", "400")),
                BrandSeriesOption("P", listOf("380"))
            )
        ),
        // 3. مرسدس بنز (Mercedes-Benz) – 6 مدل
        OnboardingBrandOption(
            brand = "مرسدس بنز",
            englishTitle = "MERCEDES-BENZ",
            subtitleFa = "مرسدس بنز",
            series = listOf(
                BrandSeriesOption("Actros", listOf("1844", "1848", "1851", "3344")),
                BrandSeriesOption("Axor", listOf("1843")),
                BrandSeriesOption("مایلر کشنده", listOf("۱۹۲۴"))
            )
        ),
        // 4. داف (DAF) – 3 مدل
        OnboardingBrandOption(
            brand = "داف",
            englishTitle = "DAF",
            subtitleFa = "داف",
            series = listOf(
                BrandSeriesOption("XF", listOf("480", "530", "105.460"))
            )
        ),
        // 5. مان (MAN) – 3 مدل
        OnboardingBrandOption(
            brand = "مان",
            englishTitle = "MAN",
            subtitleFa = "مان",
            series = listOf(
                BrandSeriesOption("TGX", listOf("18.480", "18.500")),
                BrandSeriesOption("TGS", listOf("18.440"))
            )
        ),
        // 6. رنو (Renault) – 3 مدل
        OnboardingBrandOption(
            brand = "رنو",
            englishTitle = "RENAULT",
            subtitleFa = "رنو",
            series = listOf(
                BrandSeriesOption("T", listOf("480")),
                BrandSeriesOption("Premium", listOf("460")),
                BrandSeriesOption("Magnum", listOf("استاندارد"))
            )
        ),
        // 7. ایویکو (Iveco) – 3 مدل
        OnboardingBrandOption(
            brand = "ایویکو",
            englishTitle = "IVECO",
            subtitleFa = "ایویکو",
            series = listOf(
                BrandSeriesOption("Stralis", listOf("440", "480", "500"))
            )
        ),
        // 8. فاو (FAW) – 3 مدل
        OnboardingBrandOption(
            brand = "فاو (FAW)",
            englishTitle = "FAW",
            subtitleFa = "فاو",
            series = listOf(
                BrandSeriesOption("J6", listOf("460 (جفت محور)", "420")),
                BrandSeriesOption("J6P", listOf("تک محور"))
            )
        ),
        // 9. دانگ‌فنگ (Dongfeng) – 4 مدل
        OnboardingBrandOption(
            brand = "دانگ‌فنگ",
            englishTitle = "DONGFENG",
            subtitleFa = "دانگ‌فنگ",
            series = listOf(
                BrandSeriesOption("Alborz", listOf("تک محور", "جفت محور")),
                BrandSeriesOption("KX", listOf("480", "520"))
            )
        ),
        // 10. فوتون (Foton) – 3 مدل
        OnboardingBrandOption(
            brand = "فوتون",
            englishTitle = "FOTON",
            subtitleFa = "فوتون",
            series = listOf(
                BrandSeriesOption("Auman H4", listOf("430", "460")),
                BrandSeriesOption("Auman H5", listOf("490"))
            )
        ),
        // 11. جک (JAC) – 1 مدل
        OnboardingBrandOption(
            brand = "جک (JAC)",
            englishTitle = "JAC",
            subtitleFa = "جک",
            series = listOf(
                BrandSeriesOption("K7", listOf("490"))
            )
        ),
        // 12. امپاور (Empower) – 1 مدل
        OnboardingBrandOption(
            brand = "امپاور",
            englishTitle = "EMPOWER",
            subtitleFa = "امپاور",
            series = listOf(
                BrandSeriesOption("BD", listOf("500"))
            )
        ),
        // 13. دیما (Dima) – 1 مدل
        OnboardingBrandOption(
            brand = "دیما",
            englishTitle = "DIMA",
            subtitleFa = "دیما",
            series = listOf(
                BrandSeriesOption("HT", listOf("490"))
            )
        ),
        // 14. شک‌موتو (Shacman) – 1 مدل
        OnboardingBrandOption(
            brand = "شک‌موتو",
            englishTitle = "SHACMAN",
            subtitleFa = "شک‌موتو",
            series = listOf(
                BrandSeriesOption("X5000", listOf("520"))
            )
        ),
        // 15. دایون (Dayun) – 1 مدل
        OnboardingBrandOption(
            brand = "دایون",
            englishTitle = "DAYUN",
            subtitleFa = "دایون",
            series = listOf(
                BrandSeriesOption("N8V", listOf("430"))
            )
        ),
        // 16. سی‌اندسی (C&C)
        OnboardingBrandOption(
            brand = "سی‌اندسی (C&C)",
            englishTitle = "C&C",
            subtitleFa = "سی‌اندسی",
            series = listOf(
                BrandSeriesOption("U", listOf("480", "460")),
                BrandSeriesOption("U+", listOf("480")),
                BrandSeriesOption("سایر", listOf("مدل دلخواه"))
            )
        )
    )

    fun combineModelName(seriesType: String, variant: String): String {
        if (seriesType == "سایر" || variant == "مدل دلخواه") return ""
        return when {
            seriesType == "Magnum" -> "Magnum"
            seriesType == "J6P" -> "J6P ($variant)"
            seriesType == "Alborz" -> "Alborz ($variant)"
            seriesType == "مایلر کشنده" -> "Benz 1924 Tractor"
            seriesType in listOf("FH", "FM", "NH", "F", "R", "S", "G", "P", "T", "XF", "KX", "BD", "HT", "U", "U+") ->
                "$seriesType$variant"
            else -> "$seriesType $variant"
        }
    }

    fun englishTitleForBrand(brand: String): String {
        return options.firstOrNull {
            it.brand == brand || it.subtitleFa == brand || it.englishTitle.equals(brand, ignoreCase = true)
        }?.englishTitle ?: brand.uppercase()
    }
    @DrawableRes
    fun brandLogoDrawableRes(brand: String): Int? = when (brand) {
        "ولوو" -> R.drawable.logo_brand_volvo
        "اسکانیا" -> R.drawable.logo_brand_scania
        "مرسدس بنز" -> R.drawable.logo_brand_mercedes
        "داف" -> R.drawable.logo_brand_daf
        "مان" -> R.drawable.logo_brand_man
        "رنو" -> R.drawable.logo_brand_renault
        "ایویکو" -> R.drawable.logo_brand_iveco
        "فاو (FAW)" -> R.drawable.logo_brand_faw
        "دانگ‌فنگ" -> R.drawable.logo_brand_dongfeng
        "فوتون" -> R.drawable.logo_brand_foton
        "جک (JAC)" -> R.drawable.logo_brand_jac
        "امپاور" -> R.drawable.logo_brand_empower
        "دیما" -> R.drawable.logo_brand_dima
        "شک‌موتو" -> R.drawable.logo_brand_shacman
        "دایون" -> R.drawable.logo_brand_dayun
        "سی‌اندسی (C&C)" -> R.drawable.logo_brand_cc
        else -> null
    }
}

@Composable
fun BrandLogoMark(
    brand: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    primaryTint: Color = MaterialTheme.colorScheme.onSurface,
    accentTint: Color = MaterialTheme.colorScheme.primary,
    cutoutTextTint: Color = MaterialTheme.colorScheme.background,
    useRealImage: Boolean = true
) {
    val realDrawableRes = if (useRealImage) OnboardingBrandCatalog.brandLogoDrawableRes(brand) else null

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (realDrawableRes != null) {
            Image(
                painter = painterResource(id = realDrawableRes),
                contentDescription = "لوگوی $brand",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            return@Box
        }
        when (brand) {
            "ولوو" -> {
                // 1. Volvo Iron Mark: circular ring + diagonal upper-right arrow + horizontal crossbar
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val cx = w * 0.47f
                        val cy = h * 0.54f
                        val radius = w * 0.33f
                        val strokeW = (w * 0.056f).coerceAtLeast(2.5f)

                        drawCircle(primaryTint, radius, Offset(cx, cy), style = Stroke(strokeW))
                        drawCircle(primaryTint, radius * 0.80f, Offset(cx, cy), style = Stroke(strokeW * 0.42f))

                        val angle = -PI / 4.0
                        val startPt = Offset(
                            cx + (radius * 0.96f * cos(angle)).toFloat(),
                            cy + (radius * 0.96f * sin(angle)).toFloat()
                        )
                        val tipPt = Offset(
                            cx + (radius * 1.44f * cos(angle)).toFloat(),
                            cy + (radius * 1.44f * sin(angle)).toFloat()
                        )
                        drawLine(accentTint, startPt, tipPt, strokeW * 1.05f, cap = StrokeCap.Round)
                        val headLen = radius * 0.36f
                        drawLine(accentTint, tipPt, Offset(tipPt.x - headLen, tipPt.y + headLen * 0.08f), strokeW, cap = StrokeCap.Round)
                        drawLine(accentTint, tipPt, Offset(tipPt.x - headLen * 0.08f, tipPt.y + headLen), strokeW, cap = StrokeCap.Round)

                        val barW = radius * 1.92f
                        val barH = radius * 0.46f
                        drawRoundRect(
                            color = primaryTint,
                            topLeft = Offset(cx - barW / 2f, cy - barH / 2f),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    Text(
                        text = "VOLVO",
                        color = cutoutTextTint,
                        fontSize = (size.value * 0.145f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            "اسکانیا" -> {
                // 2. Scania crowned shield ring
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val cx = w / 2f
                        val cy = h / 2f
                        val r = w * 0.40f
                        val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                        drawCircle(primaryTint, r, Offset(cx, cy), style = Stroke(strokeW))
                        drawCircle(accentTint, r * 0.80f, Offset(cx, cy), style = Stroke(strokeW * 0.65f))
                        val crownY = cy - r * 0.25f
                        val crown = Path().apply {
                            moveTo(cx - r * 0.34f, crownY + r * 0.08f)
                            lineTo(cx - r * 0.22f, crownY - r * 0.18f)
                            lineTo(cx, crownY - r * 0.02f)
                            lineTo(cx + r * 0.22f, crownY - r * 0.18f)
                            lineTo(cx + r * 0.34f, crownY + r * 0.08f)
                        }
                        drawPath(crown, accentTint, style = Stroke(strokeW * 0.82f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    Text(
                        text = "SCANIA",
                        color = primaryTint,
                        fontSize = (size.value * 0.135f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            "مرسدس بنز" -> {
                // 3. Mercedes-Benz 3-pointed star inside ring
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val radius = w * 0.40f
                    val strokeW = (w * 0.052f).coerceAtLeast(2.4f)

                    drawCircle(primaryTint, radius, Offset(cx, cy), style = Stroke(strokeW))
                    val innerRadius = radius * 0.22f
                    val outerRadius = radius * 0.94f
                    val path = Path()
                    listOf(-90.0, 30.0, 150.0).forEachIndexed { idx, deg ->
                        val aOuter = deg * PI / 180.0
                        val aMid1 = (deg - 60.0) * PI / 180.0
                        val aMid2 = (deg + 60.0) * PI / 180.0
                        val pOuter = Offset(cx + (outerRadius * cos(aOuter)).toFloat(), cy + (outerRadius * sin(aOuter)).toFloat())
                        val pM1 = Offset(cx + (innerRadius * cos(aMid1)).toFloat(), cy + (innerRadius * sin(aMid1)).toFloat())
                        val pM2 = Offset(cx + (innerRadius * cos(aMid2)).toFloat(), cy + (innerRadius * sin(aMid2)).toFloat())
                        if (idx == 0) path.moveTo(pM1.x, pM1.y) else path.lineTo(pM1.x, pM1.y)
                        path.lineTo(pOuter.x, pOuter.y)
                        path.lineTo(pM2.x, pM2.y)
                    }
                    path.close()
                    drawPath(path, primaryTint)
                    drawCircle(accentTint, radius * 0.085f, Offset(cx, cy))
                }
            }

            "داف" -> {
                // 4. DAF bold rectangular frame with signature accent bar
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                        drawRoundRect(
                            color = primaryTint,
                            topLeft = Offset(w * 0.12f, h * 0.24f),
                            size = Size(w * 0.76f, h * 0.52f),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                            style = Stroke(strokeW)
                        )
                        drawRoundRect(
                            color = accentTint,
                            topLeft = Offset(w * 0.20f, h * 0.62f),
                            size = Size(w * 0.60f, h * 0.075f),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    Text(
                        text = "DAF",
                        color = primaryTint,
                        fontSize = (size.value * 0.26f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }
            }

            "مان" -> {
                // 5. MAN heavy crest with lion-arch bar
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val strokeW = (w * 0.05f).coerceAtLeast(2.2f)
                        drawCircle(primaryTint, w * 0.39f, Offset(w / 2f, h / 2f), style = Stroke(strokeW))
                        drawLine(
                            color = accentTint,
                            start = Offset(w * 0.24f, h * 0.67f),
                            end = Offset(w * 0.76f, h * 0.67f),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                    Text(
                        text = "MAN",
                        color = primaryTint,
                        fontSize = (size.value * 0.24f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            "رنو" -> {
                // 6. Renault classic faceted geometric diamond
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val strokeW = (w * 0.048f).coerceAtLeast(2.2f)
                    val rx = w * 0.34f
                    val ry = h * 0.45f

                    val outerDiamond = Path().apply {
                        moveTo(cx, cy - ry)
                        lineTo(cx + rx, cy)
                        lineTo(cx, cy + ry)
                        lineTo(cx - rx, cy)
                        close()
                    }
                    drawPath(outerDiamond, primaryTint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    val innerRx = rx * 0.36f
                    val innerRy = ry * 0.36f
                    val innerDiamond = Path().apply {
                        moveTo(cx, cy - innerRy)
                        lineTo(cx + innerRx, cy)
                        lineTo(cx, cy + innerRy)
                        lineTo(cx - innerRx, cy)
                        close()
                    }
                    drawPath(innerDiamond, accentTint, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    drawLine(primaryTint, Offset(cx - rx * 0.50f, cy - ry * 0.50f), Offset(cx + innerRx, cy), strokeW * 0.85f, cap = StrokeCap.Round)
                    drawLine(primaryTint, Offset(cx + rx * 0.50f, cy - ry * 0.50f), Offset(cx, cy + innerRy), strokeW * 0.85f, cap = StrokeCap.Round)
                    drawLine(primaryTint, Offset(cx + rx * 0.50f, cy + ry * 0.50f), Offset(cx - innerRx, cy), strokeW * 0.85f, cap = StrokeCap.Round)
                    drawLine(primaryTint, Offset(cx - rx * 0.50f, cy + ry * 0.50f), Offset(cx, cy - innerRy), strokeW * 0.85f, cap = StrokeCap.Round)
                }
            }

            "ایویکو" -> {
                // 7. Iveco bold horizontal frame + sleek IVECO wordmark
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val strokeW = (w * 0.05f).coerceAtLeast(2.2f)
                        drawRoundRect(
                            color = primaryTint,
                            topLeft = Offset(w * 0.08f, h * 0.28f),
                            size = Size(w * 0.84f, h * 0.44f),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                            style = Stroke(strokeW)
                        )
                        drawLine(accentTint, Offset(w * 0.16f, h * 0.35f), Offset(w * 0.84f, h * 0.35f), strokeW * 0.65f, cap = StrokeCap.Round)
                    }
                    Text(
                        text = "IVECO",
                        color = primaryTint,
                        fontSize = (size.value * 0.21f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                }
            }

            "فاو (FAW)" -> {
                // 8. FAW winged oval emblem
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                    drawOval(primaryTint, Offset(w * 0.10f, h * 0.25f), Size(w * 0.80f, h * 0.50f), style = Stroke(strokeW))
                    val wing = Path().apply {
                        moveTo(w * 0.20f, cy + h * 0.05f)
                        lineTo(cx, cy - h * 0.16f)
                        lineTo(w * 0.80f, cy + h * 0.05f)
                        lineTo(cx, cy + h * 0.14f)
                        close()
                    }
                    drawPath(wing, accentTint, style = Stroke(strokeW * 0.9f, join = StrokeJoin.Round))
                }
            }

            "دانگ‌فنگ" -> {
                // 9. Dongfeng iconic twin-swallow circular vortex emblem
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val r = w * 0.38f
                    val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                    drawCircle(primaryTint, r, Offset(cx, cy), style = Stroke(strokeW))
                    val arcLeft = Path().apply {
                        moveTo(cx - r * 0.65f, cy + r * 0.10f)
                        quadraticTo(cx - r * 0.15f, cy - r * 0.72f, cx + r * 0.35f, cy - r * 0.32f)
                        quadraticTo(cx - r * 0.05f, cy - r * 0.12f, cx - r * 0.22f, cy + r * 0.18f)
                        close()
                    }
                    val arcRight = Path().apply {
                        moveTo(cx + r * 0.65f, cy - r * 0.10f)
                        quadraticTo(cx + r * 0.15f, cy + r * 0.72f, cx - r * 0.35f, cy + r * 0.32f)
                        quadraticTo(cx + r * 0.05f, cy + r * 0.12f, cx + r * 0.22f, cy - r * 0.18f)
                        close()
                    }
                    drawPath(arcLeft, accentTint)
                    drawPath(arcRight, primaryTint)
                }
            }

            "فوتون" -> {
                // 10. Foton tri-faceted geometric diamond crest
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val strokeW = (w * 0.05f).coerceAtLeast(2.2f)
                    val outer = Path().apply {
                        moveTo(cx, h * 0.14f)
                        lineTo(w * 0.84f, cy)
                        lineTo(cx, h * 0.86f)
                        lineTo(w * 0.16f, cy)
                        close()
                    }
                    drawPath(outer, primaryTint, style = Stroke(strokeW, join = StrokeJoin.Round))
                    drawLine(accentTint, Offset(cx, h * 0.22f), Offset(cx, h * 0.78f), strokeW * 0.95f, cap = StrokeCap.Round)
                    drawLine(accentTint, Offset(w * 0.24f, cy), Offset(w * 0.76f, cy), strokeW * 0.95f, cap = StrokeCap.Round)
                }
            }

            "جک (JAC)" -> {
                // 11. JAC oval with five-point star shield
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val strokeW = (w * 0.05f).coerceAtLeast(2.2f)
                        drawOval(primaryTint, Offset(w * 0.10f, h * 0.22f), Size(w * 0.80f, h * 0.56f), style = Stroke(strokeW))
                        drawOval(accentTint, Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.44f), style = Stroke(strokeW * 0.55f))
                    }
                    Text(
                        text = "JAC",
                        color = primaryTint,
                        fontSize = (size.value * 0.24f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                }
            }

            "امپاور" -> {
                // 12. Empower bold geometric E / shield emblem
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val cx = w / 2f
                        val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                        val shield = Path().apply {
                            moveTo(w * 0.20f, h * 0.18f)
                            lineTo(w * 0.80f, h * 0.18f)
                            lineTo(w * 0.74f, h * 0.68f)
                            lineTo(cx, h * 0.86f)
                            lineTo(w * 0.26f, h * 0.68f)
                            close()
                        }
                        drawPath(shield, primaryTint, style = Stroke(strokeW, join = StrokeJoin.Round))
                        // Inner speed bars
                        drawLine(accentTint, Offset(w * 0.34f, h * 0.36f), Offset(w * 0.66f, h * 0.36f), strokeW * 0.9f, cap = StrokeCap.Round)
                        drawLine(accentTint, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.60f, h * 0.50f), strokeW * 0.9f, cap = StrokeCap.Round)
                        drawLine(accentTint, Offset(w * 0.34f, h * 0.64f), Offset(w * 0.66f, h * 0.64f), strokeW * 0.9f, cap = StrokeCap.Round)
                    }
                }
            }

            "دیما" -> {
                // 13. Dima hexagonal emblem
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val cx = w / 2f
                        val cy = h / 2f
                        val r = w * 0.40f
                        val strokeW = (w * 0.05f).coerceAtLeast(2.2f)
                        val hex = Path()
                        for (i in 0..5) {
                            val a = (60.0 * i - 30.0) * PI / 180.0
                            val px = cx + (r * cos(a)).toFloat()
                            val py = cy + (r * sin(a)).toFloat()
                            if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                        }
                        hex.close()
                        drawPath(hex, primaryTint, style = Stroke(strokeW, join = StrokeJoin.Round))
                        drawLine(accentTint, Offset(w * 0.30f, cy + r * 0.36f), Offset(w * 0.70f, cy + r * 0.36f), strokeW * 0.75f, cap = StrokeCap.Round)
                    }
                    Text(
                        text = "DIMA",
                        color = primaryTint,
                        fontSize = (size.value * 0.17f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            "شک‌موتو" -> {
                // 14. Shacman stylized S-wing inside circle
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val r = w * 0.39f
                    val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                    drawCircle(primaryTint, r, Offset(cx, cy), style = Stroke(strokeW))
                    val sPath = Path().apply {
                        moveTo(cx + r * 0.45f, cy - r * 0.45f)
                        lineTo(cx - r * 0.35f, cy - r * 0.18f)
                        lineTo(cx + r * 0.35f, cy + r * 0.18f)
                        lineTo(cx - r * 0.45f, cy + r * 0.45f)
                    }
                    drawPath(sPath, accentTint, style = Stroke(strokeW * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            "دایون" -> {
                // 15. Dayun winged shield emblem
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val cx = w / 2f
                        val strokeW = (w * 0.05f).coerceAtLeast(2.2f)
                        drawOval(primaryTint, Offset(w * 0.10f, h * 0.24f), Size(w * 0.80f, h * 0.52f), style = Stroke(strokeW))
                        val vMark = Path().apply {
                            moveTo(w * 0.24f, h * 0.36f)
                            lineTo(cx, h * 0.66f)
                            lineTo(w * 0.76f, h * 0.36f)
                        }
                        drawPath(vMark, accentTint, style = Stroke(strokeW * 1.05f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }

            else -> {
                // 16. C&C bold twin-arc monogram
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val strokeW = (w * 0.052f).coerceAtLeast(2.2f)
                        drawRoundRect(
                            color = primaryTint,
                            topLeft = Offset(w * 0.12f, h * 0.20f),
                            size = Size(w * 0.76f, h * 0.60f),
                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                            style = Stroke(strokeW)
                        )
                        drawCircle(accentTint, w * 0.07f, Offset(w * 0.50f, h * 0.70f))
                    }
                    Text(
                        text = "C&C",
                        color = primaryTint,
                        fontSize = (size.value * 0.24f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
