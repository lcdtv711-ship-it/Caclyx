package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.math.SpokenMathParser
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun VoiceCalculatorScreen(
    angleMode: AngleMode,
    precision: Int,
    onSaveCalculation: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalCalcyxColors.current

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val speechAvailable = remember {
        runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
    }
    var isListening by remember { mutableStateOf(false) }
    var spokenText by remember { mutableStateOf("twenty five plus sixteen times two") }
    var expression by remember { mutableStateOf(SpokenMathParser.toMathExpression("twenty five plus sixteen times two")) }
    var statusText by remember {
        mutableStateOf(
            if (speechAvailable) "Tap the microphone to speak a math phrase, or type below."
            else "Device speech recognizer unavailable here. Use the manual spoken-phrase or expression input below."
        )
    }

    val speechRecognizer = remember {
        if (speechAvailable) runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                statusText = "Listening... speak clearly (e.g. '25 plus 16 times 2')"
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                statusText = "Speech recognition paused (code $error). Try again or edit manually below."
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull().orEmpty()
                if (top.isNotBlank()) {
                    spokenText = top
                    expression = SpokenMathParser.toMathExpression(top)
                    statusText = "Recognized speech. Review or edit expression below."
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    spokenText = partial
                    expression = SpokenMathParser.toMathExpression(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted && speechRecognizer != null) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            runCatching { speechRecognizer.startListening(intent) }
                .onFailure { statusText = "Could not start microphone listener. Use manual input below." }
        } else if (!granted) {
            statusText = "Microphone permission denied. Manual text-entry fallback is ready below."
        }
    }

    val intentSpeechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val top = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!top.isNullOrBlank()) {
                spokenText = top
                expression = SpokenMathParser.toMathExpression(top)
                statusText = "Speech captured via system recognizer."
            }
        }
    }

    val evalResult = remember(expression, angleMode, precision) {
        if (expression.isBlank()) null
        else MathEngine.evaluate(expression, angleMode, precision = precision)
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("voice_calculator_screen")
        ) {
            CalcyxTopBar(
                title = "Voice Calculator",
                subtitle = "On-device speech & phrase math parser",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(borderColor = ext.goldBorder, contentPadding = PaddingValues(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = ext.goldAccent)
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Microphone Trigger Card
                GlassCard(contentPadding = PaddingValues(18.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(if (isListening) MaterialTheme.colorScheme.error else ext.keyAccentStart)
                                .clickable {
                                    if (!hasAudioPermission) {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    } else if (isListening) {
                                        runCatching { speechRecognizer?.stopListening() }
                                        isListening = false
                                    } else if (speechRecognizer != null) {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                                        }
                                        runCatching { speechRecognizer.startListening(intent) }
                                            .onFailure {
                                                statusText = "Live speech recognizer unavailable; using manual fallback."
                                            }
                                    } else {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        }
                                        runCatching { intentSpeechLauncher.launch(intent) }
                                            .onFailure {
                                                statusText = "No speech service installed on this device. Use manual phrase input below."
                                            }
                                    }
                                }
                                .testTag("voice_mic_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isListening) "Stop listening" else "Start voice input",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isListening) "Listening... Tap to stop" else "Tap Microphone to Speak",
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (speechAvailable) {
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    }
                                    runCatching { intentSpeechLauncher.launch(intent) }
                                        .onFailure { statusText = "System speech prompt unavailable here." }
                                }
                            ) {
                                Text("Use System Voice Dialog")
                            }
                        }
                    }
                }

                // Spoken Phrase & Manual Fallback
                GlassCard {
                    OutlinedTextField(
                        value = spokenText,
                        onValueChange = {
                            spokenText = it
                            expression = SpokenMathParser.toMathExpression(it)
                        },
                        label = { Text("Recognized / Spoken Phrase (Manual Fallback)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("voice_spoken_input")
                    )

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "square root of 144",
                            "20 percent of 500",
                            "sine of 30 plus cosine of 60",
                            "12 squared minus 44"
                        ).forEach { phrase ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ext.keyOperatorFill)
                                    .border(1.dp, ext.glassBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        spokenText = phrase
                                        expression = SpokenMathParser.toMathExpression(phrase)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(phrase, style = MaterialTheme.typography.labelSmall, color = ext.keyAccentStart)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = expression,
                        onValueChange = { expression = it },
                        label = { Text("Editable Math Expression") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.fillMaxWidth().testTag("voice_expression_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = when (evalResult) {
                            is MathResult.Success -> "= ${evalResult.formatted}"
                            is MathResult.Error -> evalResult.message
                            null -> "Enter or speak an expression"
                        },
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (evalResult is MathResult.Success) 30.sp else 16.sp,
                        color = if (evalResult is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("voice_result_text")
                    )

                    if (evalResult is MathResult.Success) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSaveCalculation(expression, evalResult.formatted, "Voice")
                                statusText = "Saved voice calculation to History!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ext.keyAccentStart, contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save to History")
                        }
                    }
                }
            }
        }
    }
}
