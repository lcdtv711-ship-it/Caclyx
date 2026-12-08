package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.math.OcrMathNormalizer
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@Composable
fun CameraMathScannerScreen(
    angleMode: AngleMode,
    precision: Int,
    onSaveCalculation: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ext = LocalCalcyxColors.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var rawRecognizedText by remember { mutableStateOf("") }
    var editableExpression by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Capture a printed expression or select an image from your device.") }
    var isProcessing by remember { mutableStateOf(false) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }

    val recognizer = remember {
        runCatching { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }.getOrNull()
    }

    fun processBitmap(bitmap: Bitmap, rotation: Int = 0) {
        if (recognizer == null) {
            statusMessage = "On-device OCR engine unavailable. Enter or edit the expression manually below."
            return
        }
        isProcessing = true
        val image = InputImage.fromBitmap(bitmap, rotation)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                isProcessing = false
                rawRecognizedText = visionText.text
                val extracted = OcrMathNormalizer.extractMathExpression(visionText.text)
                if (extracted.isNotBlank()) {
                    editableExpression = extracted
                    statusMessage = "Expression recognized on-device. Verify or edit before saving."
                } else {
                    statusMessage = "No math expression detected. Try closer framing or enter manually below."
                }
            }
            .addOnFailureListener { e ->
                isProcessing = false
                statusMessage = "OCR failed (${e.localizedMessage ?: "error"}). Enter expression manually below."
            }
    }

    fun processImageUri(uri: Uri) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.onSuccess { bmp ->
            if (bmp != null) {
                processBitmap(bmp, 0)
            } else {
                statusMessage = "Could not decode selected image."
            }
        }.onFailure {
            statusMessage = "Failed to open selected image."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            statusMessage = "Camera permission denied. You can still select an image or type expressions manually."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            processImageUri(uri)
        }
    }

    val evalResult = remember(editableExpression, angleMode, precision) {
        if (editableExpression.isBlank()) null
        else MathEngine.evaluate(editableExpression, angleMode, precision = precision)
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("camera_scanner_screen")
        ) {
            CalcyxTopBar(
                title = "Math Scanner",
                subtitle = "100% offline on-device OCR",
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
                            text = "Offline On-Device Recognition: Works best for clear printed arithmetic without internet or cloud AI. Complex handwritten fractions may need manual correction below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentPadding = PaddingValues(6.dp)
                ) {
                    if (hasCameraPermission && cameraError == null) {
                        Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))) {
                            AndroidView(
                                factory = { ctx ->
                                    val previewView = PreviewView(ctx)
                                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                    cameraProviderFuture.addListener({
                                        try {
                                            val cameraProvider = cameraProviderFuture.get()
                                            val preview = Preview.Builder().build().also {
                                                it.surfaceProvider = previewView.surfaceProvider
                                            }
                                            val capture = ImageCapture.Builder().build()
                                            imageCaptureRef = capture
                                            cameraProvider.unbindAll()
                                            cameraProvider.bindToLifecycle(
                                                lifecycleOwner,
                                                CameraSelector.DEFAULT_BACK_CAMERA,
                                                preview,
                                                capture
                                            )
                                        } catch (e: Exception) {
                                            Log.w("CalcyxScanner", "Camera bind failed", e)
                                            cameraError = "Camera preview unavailable on this device/emulator. Use Select Image or type below."
                                        }
                                    }, ContextCompat.getMainExecutor(ctx))
                                    previewView
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = ext.goldAccent)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = cameraError ?: "Enable Camera to scan printed expressions live, or select a photo from your device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (cameraError == null) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier.testTag("grant_camera_btn")
                                ) {
                                    Text("Enable Camera")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val cap = imageCaptureRef
                            if (!hasCameraPermission) {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            } else if (cap != null) {
                                isProcessing = true
                                cap.takePicture(
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                            val bmp = imageProxyToBitmap(imageProxy)
                                            val rot = imageProxy.imageInfo.rotationDegrees
                                            imageProxy.close()
                                            if (bmp != null) {
                                                processBitmap(bmp, rot)
                                            } else {
                                                isProcessing = false
                                                statusMessage = "Failed to capture frame."
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            isProcessing = false
                                            statusMessage = "Capture failed: ${exception.message}"
                                        }
                                    }
                                )
                            } else {
                                statusMessage = "Camera is not ready. Use Select Image or enter expression below."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.keyAccentStart, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.weight(1f).testTag("capture_math_btn")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isProcessing) "Scanning..." else "Capture")
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("pick_math_image_btn")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Select Image")
                    }
                }

                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.goldAccent
                )

                if (rawRecognizedText.isNotBlank()) {
                    GlassCard(contentPadding = PaddingValues(12.dp)) {
                        Text("Raw OCR Text", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(rawRecognizedText, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                    }
                }

                GlassCard {
                    OutlinedTextField(
                        value = editableExpression,
                        onValueChange = { editableExpression = it },
                        label = { Text("Recognized / Editable Expression") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.fillMaxWidth().testTag("scanner_expression_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("+", "-", "*", "/", "(", ")", "^", "sqrt(").forEach { sym ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.keyOperatorFill)
                                    .border(1.dp, ext.glassBorder, RoundedCornerShape(10.dp))
                                    .clickable { editableExpression += sym }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(sym, fontFamily = JetBrainsMonoFontFamily, color = ext.keyAccentStart)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = when (evalResult) {
                            is MathResult.Success -> "= ${evalResult.formatted}"
                            is MathResult.Error -> evalResult.message
                            null -> "Enter or scan an expression above"
                        },
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (evalResult is MathResult.Success) 30.sp else 16.sp,
                        color = if (evalResult is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("scanner_result_text")
                    )
                    if (evalResult is MathResult.Success) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSaveCalculation(editableExpression, evalResult.formatted, "Scanner")
                                statusMessage = "Saved calculation to History!"
                            },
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

private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
    val buffer = imageProxy.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val rotation = imageProxy.imageInfo.rotationDegrees
    if (rotation == 0) return bmp
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
}
