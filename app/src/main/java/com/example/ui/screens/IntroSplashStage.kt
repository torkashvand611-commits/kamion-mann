package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.theme.BackgroundMatteBlack
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private const val INTRO_TRUCK_ASPECT = 941f / 1672f
private const val RIGHT_HEADLIGHT_NX = 0.579f
private const val RIGHT_HEADLIGHT_NY = 0.679f

@Composable
fun IntroSplashStage(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val truckReveal = remember { Animatable(0f) }
    val headlightPulse = remember { Animatable(0f) }
    val logoFlight = remember { Animatable(0f) }
    val blurFraction = remember { Animatable(0f) }
    val titleReveal = remember { Animatable(0f) }
    val subtitleReveal = remember { Animatable(0f) }
    val ctaReveal = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        truckReveal.animateTo(1f, tween(durationMillis = 480, easing = LinearOutSlowInEasing))
        delay(120)
        headlightPulse.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        launch {
            headlightPulse.animateTo(0.18f, tween(durationMillis = 650))
        }
        launch {
            blurFraction.animateTo(1f, tween(durationMillis = 980, easing = FastOutSlowInEasing))
        }
        logoFlight.animateTo(1f, tween(durationMillis = 920, easing = FastOutSlowInEasing))
        delay(80)
        titleReveal.animateTo(1f, tween(durationMillis = 480, easing = LinearOutSlowInEasing))
        delay(120)
        subtitleReveal.animateTo(1f, tween(durationMillis = 480, easing = LinearOutSlowInEasing))
        delay(100)
        ctaReveal.animateTo(1f, tween(durationMillis = 380, easing = LinearOutSlowInEasing))
    }

    val blurDp = (24f * blurFraction.value).dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundMatteBlack)
            .onSizeChanged { containerSize = it }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = ctaReveal.value > 0.7f,
                onClick = onContinue
            )
    ) {
        // 1. Dark snowy Volvo FH photo that softly appears sharp then blurs behind the overlay logo
        val truckLayerModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = truckReveal.value
                val scale = lerp(1.06f, 1.0f, truckReveal.value)
                scaleX = scale
                scaleY = scale
            }
            .let { base ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0.5.dp) {
                    base.blur(radius = blurDp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                } else {
                    base
                }
            }

        Image(
            painter = painterResource(id = R.drawable.img_intro_truck),
            contentDescription = "کامیون من",
            contentScale = ContentScale.Crop,
            modifier = truckLayerModifier
        )

        // 2. Dark studio vignette + progressive frosted dark scrim as the truck blurs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BackgroundMatteBlack.copy(alpha = lerp(0.32f, 0.76f, blurFraction.value)),
                            BackgroundMatteBlack.copy(alpha = lerp(0.18f, 0.64f, blurFraction.value)),
                            BackgroundMatteBlack.copy(alpha = lerp(0.42f, 0.86f, blurFraction.value))
                        )
                    )
                )
        )

        // 3. Physical LTR coordinate layer so right-headlight -> center flight is exact across RTL locales
        if (containerSize.width > 0 && containerSize.height > 0) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val cw = containerSize.width.toFloat()
                    val ch = containerSize.height.toFloat()
                    val containerAspect = cw / ch

                    val drawnW: Float
                    val drawnH: Float
                    val cropOffsetX: Float
                    val cropOffsetY: Float
                    if (containerAspect > INTRO_TRUCK_ASPECT) {
                        drawnW = cw
                        drawnH = cw / INTRO_TRUCK_ASPECT
                        cropOffsetX = 0f
                        cropOffsetY = (ch - drawnH) / 2f
                    } else {
                        drawnH = ch
                        drawnW = ch * INTRO_TRUCK_ASPECT
                        cropOffsetX = (cw - drawnW) / 2f
                        cropOffsetY = 0f
                    }

                    val headlightX = cropOffsetX + drawnW * RIGHT_HEADLIGHT_NX
                    val headlightY = cropOffsetY + drawnH * RIGHT_HEADLIGHT_NY

                    val logoBoxSize = 112.dp
                    val logoPx = with(density) { logoBoxSize.toPx() }
                    val arcLiftPx = with(density) { 44.dp.toPx() }
                    val targetCenterOffsetPx = with(density) { 86.dp.toPx() }

                    val targetCenterX = cw / 2f
                    val targetCenterY = (ch / 2f) - targetCenterOffsetPx

                    val t = logoFlight.value
                    val currentCenterX = lerp(headlightX, targetCenterX, t)
                    val currentCenterY = lerp(headlightY, targetCenterY, t) - (sin(t * PI).toFloat() * arcLiftPx)
                    val currentScale = lerp(0.16f, 1.0f, t)
                    val logoAlpha = (t * 3.2f).coerceIn(0f, 1f)

                    // Subtle crimson headlight burst glow at origin
                    if (headlightPulse.value > 0.01f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        BrandRed.copy(alpha = 0.72f * headlightPulse.value * (1f - blurFraction.value * 0.65f)),
                                        BrandRed.copy(alpha = 0.22f * headlightPulse.value * (1f - blurFraction.value * 0.7f)),
                                        Color.Transparent
                                    ),
                                    center = Offset(headlightX, headlightY),
                                    radius = 96.dp.toPx()
                                ),
                                center = Offset(headlightX, headlightY),
                                radius = 96.dp.toPx()
                            )
                        }
                    }

                    // Sharp overlay brand logo flying out of the right red headlight to center overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(logoBoxSize)
                            .graphicsLayer {
                                translationX = currentCenterX - (logoPx / 2f)
                                translationY = currentCenterY - (logoPx / 2f)
                                scaleX = currentScale
                                scaleY = currentScale
                                alpha = logoAlpha
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Soft ambient crimson halo behind centered overlay logo
                        Box(
                            modifier = Modifier
                                .size(logoBoxSize)
                                .graphicsLayer { alpha = blurFraction.value * 0.55f }
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            BrandRed.copy(alpha = 0.45f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        Image(
                            painter = painterResource(id = R.drawable.app_brand_logo),
                            contentDescription = "لوگوی کامیون من",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = BrandRed, spotColor = BrandRed)
                                .clip(RoundedCornerShape(24.dp))
                        )
                    }
                }
            }
        }

        // 4. Staggered Persian Title, Subtitle & Red/White CTA Overlay (matches Wireframe 1)
        val titleRisePx = with(density) { 18.dp.toPx() }
        val subtitleRisePx = with(density) { 14.dp.toPx() }
        val titleBlockTopOffsetPx = with(density) { 4.dp.toPx() }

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
                    .widthIn(max = 420.dp)
                    .graphicsLayer { translationY = titleBlockTopOffsetPx }
            ) {
                Spacer(modifier = Modifier.height(52.dp))

                Text(
                    text = "کامیون من",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = MonochromeWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleReveal.value
                        translationY = (1f - titleReveal.value) * titleRisePx
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .graphicsLayer { alpha = titleReveal.value }
                        .background(BrandRed)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "مدیریت هوشمند سرویس‌ها، مدارک و هزینه‌ها",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MonochromeWhite.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = subtitleReveal.value
                        translationY = (1f - subtitleReveal.value) * subtitleRisePx
                    }
                )
            }

            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed,
                    contentColor = MonochromeWhite
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 260.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .graphicsLayer {
                        alpha = ctaReveal.value
                        translationY = (1f - ctaReveal.value) * 16f
                    }
                    .testTag("onboarding_intro_start")
            ) {
                Text(
                    text = "شروع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
