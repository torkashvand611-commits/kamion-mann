package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DriverAvatarBadge
import com.example.ui.components.DriverAvatarCatalog
import com.example.ui.components.savePickedAvatarToInternalStorage
import com.example.ui.theme.BrandRed
import com.example.ui.theme.MonochromeWhite
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DriverProfileStep(
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    selectedAvatarId: String,
    avatarFilePath: String,
    onSelectPresetAvatar: (String) -> Unit,
    onCustomPhotoPicked: (String) -> Unit,
    errorMessage: String?,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            savePickedAvatarToInternalStorage(context, uri)?.let { savedPath ->
                onCustomPhotoPicked(savedPath)
            }
        }
    }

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
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Selected Avatar Preview with Gallery Photo Picker Badge
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                DriverAvatarBadge(
                    avatarId = selectedAvatarId,
                    avatarFilePath = avatarFilePath,
                    size = 104.dp,
                    borderColor = primary,
                    borderWidth = 2.5.dp
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(primary)
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = "انتخاب عکس از گالری",
                        tint = MonochromeWhite,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Text(
                text = "آواتار یا تصویر پروفایل خود را انتخاب کنید",
                style = MaterialTheme.typography.labelLarge,
                color = onSurfaceVar,
                textAlign = TextAlign.Center
            )

            // Horizontal Strip: Gallery Picker + 6 Built-in Driver Avatars
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                item {
                    val isGalleryActive = selectedAvatarId == "custom_photo" && avatarFilePath.isNotBlank()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(4.dp)
                            .testTag("avatar_gallery_pick")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(surfaceColor)
                                .border(
                                    width = if (isGalleryActive) 2.2.dp else 1.2.dp,
                                    color = if (isGalleryActive) primary else outlineColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddAPhoto,
                                contentDescription = "گالری",
                                tint = primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "گالری",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isGalleryActive) primary else onSurfaceVar,
                            fontWeight = if (isGalleryActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                items(DriverAvatarCatalog.presets) { preset ->
                    val active = selectedAvatarId == preset.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectPresetAvatar(preset.id) }
                            .padding(4.dp)
                            .testTag("avatar_${preset.id}")
                    ) {
                        DriverAvatarBadge(
                            avatarId = preset.id,
                            avatarFilePath = "",
                            size = 54.dp,
                            borderColor = if (active) primary else outlineColor,
                            borderWidth = if (active) 2.4.dp else 1.1.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) primary else onSurfaceVar,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // First Name + Last Name (Notched Pill Borders)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NotchedPillTextField(
                    label = "نام",
                    value = firstName,
                    onValueChange = onFirstNameChange,
                    placeholder = "مثلاً محمد",
                    testTag = "onboarding_driver_name",
                    modifier = Modifier.weight(1f)
                )
                NotchedPillTextField(
                    label = "نام خانوادگی",
                    value = lastName,
                    onValueChange = onLastNameChange,
                    placeholder = "رضایی",
                    testTag = "onboarding_driver_last_name",
                    modifier = Modifier.weight(1.15f)
                )
            }

            NotchedPillTextField(
                label = "تلفن",
                value = phone,
                onValueChange = { input ->
                    val filtered = input.toEnglishDigits().filter { it.isDigit() || it == '+' }
                    if (filtered.length <= 13) onPhoneChange(filtered)
                },
                placeholder = "09.....",
                keyboardType = KeyboardType.Phone,
                forceLtrInput = true,
                isError = errorMessage != null && phone.isBlank(),
                testTag = "onboarding_driver_phone"
            )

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
                testTag = "onboarding_profile_next"
            )
        }
    }
}

@Composable
fun OtpVerificationStep(
    phone: String,
    avatarId: String,
    avatarFilePath: String,
    onEditPhone: () -> Unit,
    onVerified: () -> Unit
) {
    val expectedCode = remember(phone) {
        val tail = phone.filter { it.isDigit() }.takeLast(4)
        if (tail.length == 4) tail else "4829"
    }
    var otpInput by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }
    var secondsLeft by remember { mutableIntStateOf(60) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
    }

    fun tryVerify(code: String) {
        val clean = code.toEnglishDigits().filter { it.isDigit() }
        if (clean.length < 4) {
            otpError = "لطفاً کد ۴ رقمی را کامل وارد کنید."
            return
        }
        if (clean == expectedCode) {
            otpError = null
            onVerified()
        } else {
            otpError = "کد وارد شده صحیح نیست."
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            DriverAvatarBadge(
                avatarId = avatarId,
                avatarFilePath = avatarFilePath,
                size = 82.dp,
                borderColor = primary,
                borderWidth = 2.dp
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "تایید شماره تلفن",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "کد تایید ۴ رقمی برای شماره ${phone.ifBlank { "ثبت‌شده" }.toPersianDigits()} ارسال شد",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onSurfaceVar,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onEditPhone) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("ویرایش شماره", color = primary, fontWeight = FontWeight.SemiBold)
                }
            }

            // 4-Digit OTP Boxes (LTR physical digit order)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(contentAlignment = Alignment.Center) {
                    BasicTextField(
                        value = otpInput,
                        onValueChange = { raw ->
                            val clean = raw.toEnglishDigits().filter { it.isDigit() }.take(4)
                            otpInput = clean
                            otpError = null
                            if (clean.length == 4) {
                                tryVerify(clean)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        cursorBrush = SolidColor(Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .testTag("onboarding_otp_input"),
                        decorationBox = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0 until 4) {
                                    val charStr = otpInput.getOrNull(i)?.toString() ?: ""
                                    val isFocusedSlot = otpInput.length == i
                                    val boxBorder = when {
                                        otpError != null -> MaterialTheme.colorScheme.error
                                        isFocusedSlot -> primary
                                        charStr.isNotEmpty() -> onSurface
                                        else -> outlineColor
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(surfaceColor)
                                            .border(if (isFocusedSlot) 2.dp else 1.2.dp, boxBorder, RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = charStr.toPersianDigits(),
                                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                            color = onSurface
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(primary.copy(alpha = 0.09f))
                    .border(0.8.dp, primary.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .clickable {
                        otpInput = expectedCode
                        tryVerify(expectedCode)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("otp_autofill_chip"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                Text(
                    text = "کد تایید شما: ${expectedCode.toPersianDigits()} (برای درج لمس کنید)",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (otpError != null) {
                Text(
                    text = otpError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (secondsLeft > 0) {
                Text(
                    text = "ارسال مجدد کد تا ${secondsLeft.toString().toPersianDigits()} ثانیه دیگر",
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurfaceVar
                )
            } else {
                TextButton(onClick = { secondsLeft = 60 }) {
                    Text("ارسال مجدد کد تایید", color = primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PillRedActionButton(
                text = "تایید",
                onClick = { tryVerify(otpInput) },
                testTag = "onboarding_submit_button"
            )
        }
    }
}

@Composable
fun FullRedWelcomeStage(
    fullName: String,
    avatarId: String,
    avatarFilePath: String,
    onFinished: () -> Unit
) {
    val avatarScale = remember { Animatable(0.45f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            avatarScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        contentAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        delay(1450)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandRed),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer { alpha = contentAlpha.value }
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = avatarScale.value
                    scaleY = avatarScale.value
                }
            ) {
                DriverAvatarBadge(
                    avatarId = avatarId,
                    avatarFilePath = avatarFilePath,
                    size = 132.dp,
                    borderColor = MonochromeWhite,
                    borderWidth = 4.dp,
                    backgroundColor = MonochromeWhite,
                    primaryTint = Color(0xFF0E0E11),
                    accentTint = BrandRed
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = fullName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp
                ),
                color = MonochromeWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "خوش آمدید!",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MonochromeWhite.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "داشبورد هوشمند کامیون شما آماده است",
                style = MaterialTheme.typography.bodyMedium,
                color = MonochromeWhite.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )
        }
    }
}
