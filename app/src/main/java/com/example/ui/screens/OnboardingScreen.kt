package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.domain.TrailerType
import com.example.ui.components.OnboardingBrandCatalog
import com.example.ui.components.StudioAtmosphereBox
import com.example.util.toEnglishDigits

@Composable
fun OnboardingScreen(
    onCompleteSetup: (
        firstName: String,
        fullName: String,
        driverPhone: String,
        avatarId: String,
        avatarFilePath: String,
        brand: String,
        model: String,
        buildYear: Int,
        currentOdometerKm: Long,
        trailerType: String
    ) -> Unit
) {
    val brandOptions = remember { OnboardingBrandCatalog.options }
    val yearOptions = remember {
        (2025 downTo 2005).map { it.toString() } + (1404 downTo 1380).map { it.toString() }
    }

    // 0: Intro Splash, 1: Brand Red-Gradient Carousel, 2: Specs + Trailer, 3: Avatar+Name+Phone, 4: OTP, 5: Full Red Welcome
    var currentStep by remember { mutableIntStateOf(0) }

    var selectedBrandIndex by remember { mutableIntStateOf(0) }
    val selectedBrandOption = brandOptions[selectedBrandIndex]

    var selectedSeriesType by remember(selectedBrandIndex) {
        mutableStateOf(selectedBrandOption.series.first().typeName)
    }
    val currentSeriesObj = selectedBrandOption.series.firstOrNull { it.typeName == selectedSeriesType }
        ?: selectedBrandOption.series.first()

    var selectedVariant by remember(selectedBrandIndex, selectedSeriesType) {
        mutableStateOf(currentSeriesObj.variants.first())
    }
    var customModelName by remember { mutableStateOf("") }
    var selectedTrailerType by remember { mutableStateOf(TrailerType.TRANSIT) }
    var selectedYear by remember { mutableStateOf("2019") }
    var odometerText by remember { mutableStateOf("") }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var driverPhone by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf("driver_classic") }
    var avatarFilePath by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = currentStep in 1..4) {
        errorMessage = null
        currentStep -= 1
    }

    val fullName = remember(firstName, lastName) {
        listOf(firstName.trim(), lastName.trim()).filter { it.isNotEmpty() }.joinToString(" ")
    }
    val resolvedModel = remember(selectedSeriesType, selectedVariant, customModelName) {
        OnboardingBrandCatalog.combineModelName(selectedSeriesType, selectedVariant)
            .ifBlank { customModelName.trim() }
    }

    AnimatedContent(
        targetState = currentStep,
        transitionSpec = {
            if (targetState == 5 || initialState == 0) {
                fadeIn(tween(420)) togetherWith fadeOut(tween(340))
            } else {
                fadeIn(tween(240)) togetherWith fadeOut(tween(180))
            }
        },
        label = "onboardingStage"
    ) { step ->
        when (step) {
            0 -> {
                IntroSplashStage(
                    onContinue = { currentStep = 1 }
                )
            }

            5 -> {
                FullRedWelcomeStage(
                    fullName = fullName.ifBlank { "راننده عزیز" },
                    avatarId = selectedAvatarId,
                    avatarFilePath = avatarFilePath,
                    onFinished = {
                        val cleanOdo = odometerText.toEnglishDigits().filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val parsedYear = selectedYear.toEnglishDigits().toIntOrNull() ?: 2019
                        onCompleteSetup(
                            firstName.trim(),
                            fullName,
                            driverPhone.toEnglishDigits().trim(),
                            selectedAvatarId,
                            avatarFilePath,
                            selectedBrandOption.brand,
                            resolvedModel.ifBlank { selectedBrandOption.brand },
                            parsedYear,
                            cleanOdo,
                            selectedTrailerType.name
                        )
                    }
                )
            }

            1 -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    BrandCarouselStep(
                        initialBrandIndex = selectedBrandIndex,
                        onBrandFocused = { idx ->
                            if (selectedBrandIndex != idx) selectedBrandIndex = idx
                        },
                        onBrandSelectedAndProceed = { idx ->
                            selectedBrandIndex = idx
                            errorMessage = null
                            currentStep = 2
                        }
                    )

                    IconButton(
                        onClick = {
                            errorMessage = null
                            currentStep = 0
                        },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .safeDrawingPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f))
                            .border(
                                1.dp,
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.30f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "مرحله قبل",
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            else -> {
                val onSurface = MaterialTheme.colorScheme.onSurface
                val outlineColor = MaterialTheme.colorScheme.outline
                val surfaceColor = MaterialTheme.colorScheme.surface

                StudioAtmosphereBox(
                    modifier = Modifier.safeDrawingPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Minimal Back Arrow only (no 3-step bar and no app icon, as requested)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    errorMessage = null
                                    currentStep -= 1
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(surfaceColor)
                                    .border(1.dp, outlineColor, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "مرحله قبل",
                                    tint = onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (step) {

                                2 -> TruckSpecsStep(
                                    selectedBrand = selectedBrandOption.brand,
                                    selectedBrandEnglish = selectedBrandOption.englishTitle,
                                    seriesTypes = selectedBrandOption.series.map { it.typeName },
                                    selectedSeriesType = selectedSeriesType,
                                    onSeriesChange = { type ->
                                        selectedSeriesType = type
                                        errorMessage = null
                                    },
                                    variants = currentSeriesObj.variants,
                                    selectedVariant = selectedVariant,
                                    onVariantChange = { variant ->
                                        selectedVariant = variant
                                        errorMessage = null
                                    },
                                    customModelName = customModelName,
                                    onCustomModelChange = {
                                        customModelName = it
                                        errorMessage = null
                                    },
                                    selectedTrailerType = selectedTrailerType,
                                    onTrailerTypeChange = { selectedTrailerType = it },
                                    yearOptions = yearOptions,
                                    selectedYear = selectedYear,
                                    onYearChange = { selectedYear = it },
                                    odometerText = odometerText,
                                    onOdometerChange = {
                                        odometerText = it
                                        errorMessage = null
                                    },
                                    errorMessage = errorMessage,
                                    onNext = {
                                        val cleanOdo = odometerText
                                            .toEnglishDigits()
                                            .filter { it.isDigit() }
                                            .toLongOrNull()
                                        when {
                                            resolvedModel.isBlank() -> {
                                                errorMessage = "لطفاً نام مدل کامیون را وارد کنید."
                                            }
                                            cleanOdo == null || cleanOdo < 0L -> {
                                                errorMessage = "لطفاً کارکرد فعلی کامیون را وارد کنید."
                                            }
                                            else -> {
                                                errorMessage = null
                                                currentStep = 3
                                            }
                                        }
                                    }
                                )

                                3 -> DriverProfileStep(
                                    firstName = firstName,
                                    onFirstNameChange = {
                                        firstName = it
                                        errorMessage = null
                                    },
                                    lastName = lastName,
                                    onLastNameChange = {
                                        lastName = it
                                        errorMessage = null
                                    },
                                    phone = driverPhone,
                                    onPhoneChange = {
                                        driverPhone = it
                                        errorMessage = null
                                    },
                                    selectedAvatarId = selectedAvatarId,
                                    avatarFilePath = avatarFilePath,
                                    onSelectPresetAvatar = { id ->
                                        selectedAvatarId = id
                                        avatarFilePath = ""
                                    },
                                    onCustomPhotoPicked = { path ->
                                        selectedAvatarId = "custom_photo"
                                        avatarFilePath = path
                                    },
                                    errorMessage = errorMessage,
                                    onNext = {
                                        val phoneDigits = driverPhone.toEnglishDigits().filter { it.isDigit() }
                                        when {
                                            firstName.trim().isEmpty() -> {
                                                errorMessage = "لطفاً نام خود را وارد کنید."
                                            }
                                            phoneDigits.length < 10 -> {
                                                errorMessage = "لطفاً شماره تلفن معتبر وارد کنید."
                                            }
                                            else -> {
                                                errorMessage = null
                                                currentStep = 4
                                            }
                                        }
                                    }
                                )

                                4 -> OtpVerificationStep(
                                    phone = driverPhone,
                                    avatarId = selectedAvatarId,
                                    avatarFilePath = avatarFilePath,
                                    onEditPhone = {
                                        errorMessage = null
                                        currentStep = 3
                                    },
                                    onVerified = {
                                        currentStep = 5
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
