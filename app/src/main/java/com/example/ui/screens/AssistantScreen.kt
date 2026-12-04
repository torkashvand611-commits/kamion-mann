package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.AssistantLogType
import com.example.data.ai.ParsedLogDraft
import com.example.domain.ExpenseCategory
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.MatteCard
import com.example.ui.components.MatteSubCard
import com.example.ui.components.MatteTextField
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.StudioAtmosphereBox
import com.example.ui.components.TintedIconBadge
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusSoonYellow
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import java.util.Locale

@Composable
fun AssistantScreen(
    viewModel: AssistantViewModel,
    onQuickOpenFinance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val faLocale = Locale("fa", "IR")
                val res = instance?.setLanguage(faLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    instance?.setLanguage(Locale.getDefault())
                }
                ttsReady = true
            }
        }
        instance
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
            speechRecognizer?.destroy()
        }
    }

    fun startVoiceRecognition() {
        if (speechRecognizer == null) {
            inputText = ""
            viewModel.sendMessage("تشخیص گفتار روی این دستگاه فعال نیست؛ لطفاً پیام را بنویسید.")
            return
        }
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                viewModel.setListening(true, "در حال شنیدن...")
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                viewModel.setListening(false)
            }
            override fun onError(error: Int) {
                viewModel.setListening(false)
            }
            override fun onResults(results: Bundle?) {
                viewModel.setListening(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    viewModel.sendMessage(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) {
                    viewModel.setListening(true, partial)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurface = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    StudioAtmosphereBox(modifier = modifier) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(bottom = 96.dp)
        ) {
            // Clean Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TintedIconBadge(
                        icon = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        badgeSize = 40.dp,
                        iconSize = 20.dp
                    )
                    Column {
                        Text(
                            text = "دستیار هوشمند",
                            style = MaterialTheme.typography.titleLarge,
                            color = onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (state.isOnline) StatusNormalGreen else StatusSoonYellow)
                            )
                            Text(
                                text = if (state.isOnline) "آماده ثبت سریع و پاسخ فنی" else "حالت آفلاین",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSurfaceVar
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(surfaceColor)
                        .border(0.8.dp, outlineColor, RoundedCornerShape(14.dp))
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${state.dailyUsed.toString().toPersianDigits()}/${state.dailyLimit.toString().toPersianDigits()} امروز",
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVar
                    )
                }
            }

            // Status Banner
            state.statusBanner?.let { banner ->
                MatteCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    borderColor = StatusNormalGreen,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = StatusNormalGreen)
                            Text(banner, style = MaterialTheme.typography.bodyMedium, color = onSurface)
                        }
                        TextButton(onClick = { viewModel.clearBanner() }) {
                            Text("بستن", color = primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Offline Quick-Form Bar
            if (!state.isOnline) {
                MatteCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    borderColor = outlineColor,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(
                        text = "بدون اینترنت هم می‌توانید سریع ثبت کنید:",
                        style = MaterialTheme.typography.labelMedium,
                        color = onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OrangePrimaryButton(
                        text = "باز کردن فرم ثبت هزینه، سوخت و درآمد",
                        onClick = onQuickOpenFinance,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Quick Suggestion Chips (easy 1-tap voice/text examples)
            if (state.messages.size <= 1) {
                val quickPrompts = listOf(
                    "تعویض روغن موتور ۴ میلیون تومان",
                    "سوخت‌گیری ۴۰۰ لیتر گازوئیل",
                    "چراغ چک موتور روشن شده چکار کنم؟",
                    "درآمد بار تهران به اصفهان ۳۰ میلیون"
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickPrompts) { prompt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(surfaceColor)
                                .border(0.8.dp, outlineColor, RoundedCornerShape(18.dp))
                                .clickable { viewModel.sendMessage(prompt) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = onSurface
                            )
                        }
                    }
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    AssistantMessageBubble(
                        message = msg,
                        currentOdometerKm = state.currentOdometerKm,
                        onReadAloud = {
                            if (ttsReady) {
                                tts.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, msg.id)
                            }
                        },
                        onConfirmDraft = { logType, title, amt, odo, liters, cat, date, orig, dest ->
                            viewModel.confirmDraft(msg.id, logType, title, amt, odo, liters, cat, date, orig, dest)
                        },
                        onActionClick = { action ->
                            viewModel.executeSuggestedAction(action)
                        }
                    )
                }

                if (state.isLoading) {
                    item {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = primary,
                                strokeWidth = 2.5.dp
                            )
                            Text("در حال بررسی...", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVar)
                        }
                    }
                }
            }

            // Voice listening indicator
            if (state.isListening) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(primary.copy(alpha = 0.08f))
                        .border(1.dp, primary, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = state.partialSpeechText.ifBlank { "صحبت کنید... مثال: تعویض روغن موتور ۴ میلیون تومان ۳۲۰ هزار کیلومتر" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurface
                    )
                }
            }

            // Sleek Docked Pill Composer Bar (Mic + Borderless Field + Circular Send)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(28.dp),
                color = surfaceColor,
                border = BorderStroke(0.8.dp, outlineColor),
                tonalElevation = 0.dp,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (state.isListening) StatusOverdueRed else primary)
                            .clickable {
                                if (state.isListening) {
                                    speechRecognizer?.stopListening()
                                    viewModel.setListening(false)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        startVoiceRecognition()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("assistant_mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                            contentDescription = if (state.isListening) "توقف ضبط" else "صحبت با دستیار",
                            tint = onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                "بپرسید یا بگویید چه ثبت شود...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = onSurfaceVar.copy(alpha = 0.65f)
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = onSurface,
                            unfocusedTextColor = onSurface,
                            cursorColor = primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("assistant_text_input")
                    )

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (inputText.isNotBlank()) primary else subSurface)
                            .testTag("assistant_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "ارسال پیام",
                            tint = if (inputText.isNotBlank()) onPrimary else onSurfaceVar,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantMessageBubble(
    message: ChatMessageItem,
    currentOdometerKm: Long,
    onReadAloud: () -> Unit,
    onConfirmDraft: (
        logType: AssistantLogType,
        title: String,
        amountToman: Long?,
        odometerKm: Long?,
        liters: Double?,
        category: ExpenseCategory,
        dateMillis: Long,
        origin: String,
        destination: String
    ) -> Unit,
    onActionClick: (com.example.data.ai.SuggestedAction) -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val subSurfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.Start else Alignment.End
    ) {
        MatteCard(
            containerColor = if (message.isUser) subSurfaceColor else surfaceColor,
            borderColor = when {
                message.isDangerousWarning -> StatusOverdueRed
                message.isError -> StatusOverdueRed.copy(alpha = 0.6f)
                else -> outlineColor.copy(alpha = 0.55f)
            },
            cornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth(if (message.pendingDraft != null) 1f else 0.90f),
            contentPadding = PaddingValues(14.dp)
        ) {
            if (message.isDangerousWarning) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StatusOverdueRed.copy(alpha = 0.14f))
                        .padding(8.dp)
                ) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = StatusOverdueRed)
                    Text(
                        "هشدار ایمنی — ابتدا توقف امن",
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusOverdueRed
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = onSurface
            )

            if (!message.isUser && !message.isError) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(subSurfaceColor)
                            .clickable { onReadAloud() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("assistant_read_aloud"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                            contentDescription = "بخوان",
                            tint = onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("بخوان", style = MaterialTheme.typography.labelSmall, color = onSurface)
                    }
                }
            }

            message.pendingDraft?.let { draft ->
                Spacer(modifier = Modifier.height(10.dp))
                DraftConfirmationCard(
                    draft = draft,
                    isConfirmed = message.isDraftConfirmed,
                    currentOdometerKm = currentOdometerKm,
                    onConfirm = onConfirmDraft
                )
            }

            if (message.suggestedActions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    message.suggestedActions.forEach { action ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(subSurfaceColor)
                                .border(1.dp, outlineColor, RoundedCornerShape(10.dp))
                                .clickable { onActionClick(action) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DraftConfirmationCard(
    draft: ParsedLogDraft,
    isConfirmed: Boolean,
    currentOdometerKm: Long,
    onConfirm: (
        logType: AssistantLogType,
        title: String,
        amountToman: Long?,
        odometerKm: Long?,
        liters: Double?,
        category: ExpenseCategory,
        dateMillis: Long,
        origin: String,
        destination: String
    ) -> Unit
) {
    var selectedType by remember(draft) { mutableStateOf(draft.logType) }
    var title by remember(draft) { mutableStateOf(draft.title) }
    var amountText by remember(draft) { mutableStateOf(draft.amountToman?.toString() ?: "") }
    var odoText by remember(draft) {
        mutableStateOf(
            draft.odometerKm?.toString()
                ?: if ("odometerKm" in draft.unclearFields) "" else currentOdometerKm.toString()
        )
    }
    var litersText by remember(draft) { mutableStateOf(draft.liters?.toString() ?: "") }
    var origin by remember(draft) { mutableStateOf(draft.origin ?: "") }
    var destination by remember(draft) { mutableStateOf(draft.destination ?: "") }
    var dateMillis by remember(draft) { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var selectedCategory by remember(draft) {
        mutableStateOf(
            draft.expenseCategory?.let { runCatching { ExpenseCategory.valueOf(it) }.getOrNull() }
                ?: ExpenseCategory.SERVICE
        )
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromMillis(dateMillis),
            onDismiss = { showDatePicker = false },
            onConfirm = {
                dateMillis = JalaliCalendar.toMillis(it)
                showDatePicker = false
            }
        )
    }

    val primary = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    MatteSubCard(contentPadding = PaddingValues(12.dp)) {
        Text(
            text = if (isConfirmed) "ثبت و تأیید شد ✓" else "خلاصه ثبت (قبل از ذخیره بررسی کنید)",
            style = MaterialTheme.typography.titleSmall,
            color = if (isConfirmed) StatusNormalGreen else onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                AssistantLogType.SERVICE to "سرویس",
                AssistantLogType.EXPENSE to "هزینه",
                AssistantLogType.FUEL to "سوخت",
                AssistantLogType.INCOME to "درآمد"
            ).forEach { (type, label) ->
                val active = type == selectedType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) primary else surfaceColor)
                        .clickable(enabled = !isConfirmed) { selectedType = type }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) onPrimary else onSurface
                    )
                }
            }
        }

        if (selectedType == AssistantLogType.EXPENSE) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf(
                    ExpenseCategory.SERVICE,
                    ExpenseCategory.SALARY,
                    ExpenseCategory.REPAIR,
                    ExpenseCategory.PARTS,
                    ExpenseCategory.OIL_FILTER,
                    ExpenseCategory.OTHER
                ).forEach { cat ->
                    val active = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) MaterialTheme.colorScheme.secondary else surfaceColor)
                            .clickable(enabled = !isConfirmed) { selectedCategory = cat }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            cat.persianTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onSecondary else onSurfaceVar
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        MatteTextField(
            value = title,
            onValueChange = { if (!isConfirmed) title = it },
            label = "عنوان",
            isError = title.isBlank()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MatteTextField(
                value = amountText.toPersianDigits(),
                onValueChange = { if (!isConfirmed) amountText = it.filter { c -> c.isDigit() } },
                label = "مبلغ (تومان)",
                placeholder = "نامشخص — وارد کنید",
                keyboardType = KeyboardType.Number,
                isError = amountText.isBlank(),
                modifier = Modifier.weight(1f)
            )
            if (selectedType != AssistantLogType.INCOME) {
                MatteTextField(
                    value = odoText.toPersianDigits(),
                    onValueChange = { if (!isConfirmed) odoText = it.filter { c -> c.isDigit() } },
                    label = "کیلومتر",
                    placeholder = "نامشخص — وارد کنید",
                    keyboardType = KeyboardType.Number,
                    isError = odoText.isBlank(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (selectedType == AssistantLogType.FUEL) {
            Spacer(modifier = Modifier.height(8.dp))
            MatteTextField(
                value = litersText.toPersianDigits(),
                onValueChange = { if (!isConfirmed) litersText = it },
                label = "مقدار سوخت (لیتر)",
                placeholder = "مثلاً ۴۰۰",
                keyboardType = KeyboardType.Decimal,
                isError = litersText.isBlank()
            )
        }

        if (selectedType == AssistantLogType.INCOME) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MatteTextField(
                    value = origin,
                    onValueChange = { if (!isConfirmed) origin = it },
                    label = "مبدأ (اختیاری)",
                    modifier = Modifier.weight(1f)
                )
                MatteTextField(
                    value = destination,
                    onValueChange = { if (!isConfirmed) destination = it },
                    label = "مقصد (اختیاری)",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceColor)
                .clickable(enabled = !isConfirmed) { showDatePicker = true }
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("تاریخ:", style = MaterialTheme.typography.bodySmall, color = onSurfaceVar)
            Text(JalaliCalendar.fromMillis(dateMillis).formatNumeric(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = onSurface)
        }

        if (!isConfirmed) {
            Spacer(modifier = Modifier.height(10.dp))
            OrangePrimaryButton(
                text = "تأیید و ثبت نهایی",
                testTag = "assistant_confirm_draft",
                onClick = {
                    onConfirm(
                        selectedType,
                        title.ifBlank { "ثبت جدید" },
                        amountText.toLongOrNull(),
                        odoText.toLongOrNull(),
                        litersText.toDoubleOrNull(),
                        selectedCategory,
                        dateMillis,
                        origin.trim(),
                        destination.trim()
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
