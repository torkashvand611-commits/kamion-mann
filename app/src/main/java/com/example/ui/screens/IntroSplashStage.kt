package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.OnboardingBrandCatalog
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import com.example.ui.theme.NavyInk
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private data class ScatterBrandSlot(
    val nx: Float,
    val ny: Float,
    val sizeDp: Dp,
    val targetAlpha: Float,
    val rotationDeg: Float,
    val waveDelayFraction: Float,
    val phaseRad: Float
)

private val WorldBrandScatterSlots = listOf(
    ScatterBrandSlot(0.14f, 0.11f, 52.dp, 0.16f, -12f, 0.00f, 0.0f),
    ScatterBrandSlot(0.50f, 0.08f, 48.dp, 0.13f, 6f, 0.05f, 1.1f),
    ScatterBrandSlot(0.86f, 0.12f, 54.dp, 0.16f, 14f, 0.03f, 2.2f),
    ScatterBrandSlot(0.28f, 0.22f, 44.dp, 0.12f, -8f, 0.08f, 0.7f),
    ScatterBrandSlot(0.73f, 0.23f, 46.dp, 0.13f, 9f, 0.06f, 1.9f),
    ScatterBrandSlot(0.10f, 0.34f, 50.dp, 0.14f, -16f, 0.10f, 2.8f),
    ScatterBrandSlot(0.90f, 0.35f, 50.dp, 0.14f, 15f, 0.09f, 0.4f),
    ScatterBrandSlot(0.13f, 0.56f, 48.dp, 0.13f, 10f, 0.11f, 1.5f),
    ScatterBrandSlot(0.88f, 0.57f, 48.dp, 0.13f, -11f, 0.12f, 2.5f),
    ScatterBrandSlot(0.26f, 0.69f, 46.dp, 0.14f, -7f, 0.07f, 0.9f),
    ScatterBrandSlot(0.74f, 0.70f, 46.dp, 0.14f, 8f, 0.08f, 2.0f),
    ScatterBrandSlot(0.12f, 0.81f, 52.dp, 0.15f, -14f, 0.04f, 1.3f),
    ScatterBrandSlot(0.50f, 0.78f, 44.dp, 0.12f, 5f, 0.13f, 2.7f),
    ScatterBrandSlot(0.88f, 0.82f, 52.dp, 0.15f, 12f, 0.05f, 0.2f),
    ScatterBrandSlot(0.32f, 0.91f, 48.dp, 0.13f, -9f, 0.10f, 1.7f),
    ScatterBrandSlot(0.69f, 0.91f, 48.dp, 0.13f, 11f, 0.09f, 2.9f)
)

@Composable
fun IntroSplashStage(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val brandOptions = remember { OnboardingBrandCatalog.options }

    val logoReveal = remember { Animatable(0f) }
    val brandsBurst = remember { Animatable(0f) }
    val titleReveal = remember { Animatable(0f) }
    var didAdvance by remember { mutableStateOf(false) }

    fun proceedOnce() {
        if (!didAdvance) {
            didAdvance = true
            onContinue()
        }
    }

    LaunchedEffect(Unit) {
        logoReveal.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
        delay(60)
        launch {
            brandsBurst.animateTo(1f, tween(durationMillis = 1150, easing = FastOutSlowInEasing))
        }
        delay(280)
        titleReveal.animateTo(1f, tween(durationMillis = 520, easing = LinearOutSlowInEasing))
        delay(1250)
        proceedOnce()
    }

    val driftTransition = rememberInfiniteTransition(label = "brandDrift")
    val driftPhase by driftTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftPhase"
    )

    // Warm Crimson-to-White vertical gradient splash with faint scattering world brands
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF931212),
                        0.42f to BrandRed,
                        0.78f to Color(0xFFED6B5B),
                        1.0f to Color(0xFFFDFCFB)
                    )
                )
            )
            .onSizeChanged { containerSize = it }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = titleReveal.value > 0.4f,
                onClick = { proceedOnce() }
            )
    ) {
        // Subtle Warm Autumn Glow aura behind the centered white mark
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            WarmOrange.copy(alpha = 0.24f * logoReveal.value),
                            Color.Transparent
                        )
                    )
                )
        )

        if (containerSize.width > 0 && containerSize.height > 0) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val cw = containerSize.width.toFloat()
                    val ch = containerSize.height.toFloat()
                    val centerOffsetY = with(density) { 46.dp.toPx() }
                    val originX = cw / 2f
                    val originY = (ch / 2f) - centerOffsetY
                    val floatAmpPx = with(density) { 5.dp.toPx() }

                    brandOptions.forEachIndexed { index, option ->
                        val slot = WorldBrandScatterSlots[index % WorldBrandScatterSlots.size]
                        val slotPx = with(density) { slot.sizeDp.toPx() }

                        val rawT = ((brandsBurst.value - slot.waveDelayFraction) / (1f - slot.waveDelayFraction))
                            .coerceIn(0f, 1f)
                        val easedT = FastOutSlowInEasing.transform(rawT)

                        val targetX = cw * slot.nx
                        val targetY = ch * slot.ny
                        val driftX = sin(driftPhase + slot.phaseRad) * floatAmpPx * easedT
                        val driftY = sin(driftPhase + slot.phaseRad + 1.4f) * floatAmpPx * easedT

                        val curX = lerp(originX, targetX, easedT) + driftX
                        val curY = lerp(originY, targetY, easedT) + driftY
                        val curScale = lerp(0.24f, 1.0f, easedT)
                        val curAlpha = (easedT * 1.4f).coerceAtMost(1f) * slot.targetAlpha
                        val markTint = if (slot.ny > 0.72f) NavyInk else MonochromeWhite

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .size(slot.sizeDp)
                                .graphicsLayer {
                                    translationX = curX - (slotPx / 2f)
                                    translationY = curY - (slotPx / 2f)
                                    scaleX = curScale
                                    scaleY = curScale
                                    rotationZ = lerp(0f, slot.rotationDeg, easedT)
                                    alpha = curAlpha
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            BrandLogoMark(
                                brand = option.brand,
                                size = slot.sizeDp,
                                primaryTint = markTint,
                                accentTint = if (slot.ny > 0.72f) BrandRed else WarmAmber,
                                cutoutTextTint = BrandRed,
                                useRealImage = false
                            )
                        }
                    }
                }
            }
        }

        val titleRisePx = with(density) { 18.dp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 400.dp)
            ) {
                // Pure white transparent brand emblem (no black frame)
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            val s = lerp(0.72f, 1.0f, logoReveal.value)
                            scaleX = s
                            scaleY = s
                            alpha = logoReveal.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MonochromeWhite.copy(alpha = 0.22f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_white_mark),
                        contentDescription = "لوگوی کامیون من",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(104.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "کامیون من",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = MonochromeWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleReveal.value
                        translationY = (1f - titleReveal.value) * titleRisePx
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "دستیار هوشمند نگهداری و حسابداری کشنده",
                    style = MaterialTheme.typography.titleSmall,
                    color = MonochromeWhite.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleReveal.value
                        translationY = (1f - titleReveal.value) * titleRisePx
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .graphicsLayer { alpha = titleReveal.value }
                        .background(WarmAmber)
                )
            }
        }
    }
}
