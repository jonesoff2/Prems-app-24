package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.MoonVerificationResult
import com.example.data.PremsCatalog
import com.example.ui.CaptureFlowState
import com.example.ui.components.CelestialCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import java.util.concurrent.Executors

@Composable
fun CameraCaptureScreen(
    captureState: CaptureFlowState,
    onPhotoCaptured: (Bitmap) -> Unit,
    onSubmitReport: (Bitmap, MoonVerificationResult, Long, String) -> Unit,
    onRetry: () -> Unit,
    onDoneToLeaderboard: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val s = LocalAppStrings.current
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (captureState) {
            is CaptureFlowState.Idle -> {
                if (hasCameraPermission) {
                    LiveCameraView(
                        onPhotoCaptured = onPhotoCaptured,
                        onClose = onClose
                    )
                } else {
                    CameraPermissionPrompt(
                        onRequestPermission = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        onClose = onClose
                    )
                }
            }

            is CaptureFlowState.Preview,
            is CaptureFlowState.Verifying -> {
                val bmp = when (captureState) {
                    is CaptureFlowState.Preview -> captureState.bitmap
                    is CaptureFlowState.Verifying -> captureState.bitmap
                    else -> return@Box
                }
                ResultOverlayShell(
                    bitmap = bmp,
                    onClose = onClose
                ) {
                    VerifyingCard()
                }
            }

            is CaptureFlowState.Accepted -> {
                val summary = captureState.summary
                ResultOverlayShell(
                    bitmap = captureState.bitmap,
                    onClose = onClose
                ) {
                    CelestialCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SuccessMint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessMint,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = if (summary.dailyRank == 1 && summary.earnedPoints > 0L) {
                                    s.homePremsNumberOne
                                } else {
                                    s.camAcceptedTitle
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = SuccessMint,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = summary.aiComment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ResultMetricChip(s.camRankLabel, "#${summary.dailyRank}", LunarGold, Modifier.weight(1f))
                                ResultMetricChip(s.camClarityLabel, "${summary.clarityScore}%", NebulaCyan, Modifier.weight(1f))
                                ResultMetricChip(
                                    s.camPointsLabel,
                                    if (summary.earnedPoints > 0) "+${summary.earnedPoints}" else "0",
                                    SuccessMint,
                                    Modifier.weight(1f)
                                )
                            }

                            StatusPill(text = summary.moonPhase, accent = LunarGold)

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = s.camLunarPointsEarned(summary.earnedLunarPoints),
                                    accent = LunarGold
                                )
                                if (summary.streakBonusLunarPoints > 0L) {
                                    StatusPill(
                                        text = s.camStreakBonusLunar(summary.streakBonusLunarPoints, summary.newStreak),
                                        accent = SuccessMint
                                    )
                                }
                            }

                            if (summary.newlyUnlockedTrophies.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = LunarGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = s.camTrophiesUnlockedHeader,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LunarGold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = summary.newlyUnlockedTrophies.joinToString(" • ") {
                                                PremsCatalog.localizedTrophy(it, s.language).first
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onDoneToLeaderboard,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LunarGold,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("cam_done_button")
                            ) {
                                Text(
                                    text = s.camDone,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            is CaptureFlowState.Rejected -> {
                var showReportDialog by remember { mutableStateOf(false) }

                ResultOverlayShell(
                    bitmap = captureState.bitmap,
                    onClose = onClose
                ) {
                    CelestialCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(ErrorCoral.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorCoral,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = s.camRejectedTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ErrorCoral,
                                textAlign = TextAlign.Center
                            )

                            StatusPill(
                                text = if (captureState.deductedPoints > 0L) {
                                    s.camPenaltyApplied(captureState.deductedPoints, captureState.newTotalPoints)
                                } else {
                                    s.camPenaltyFloorZero
                                },
                                accent = ErrorCoral
                            )

                            Text(
                                text = captureState.result.comment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = s.camConfidence(captureState.result.confidence),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (captureState.reportSubmitted) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SuccessMint.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = s.camReportSentTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SuccessMint,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = s.camReportSentBody,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { showReportDialog = true },
                                    enabled = !captureState.isSubmittingReport,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaCyan),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("cam_report_problem_button")
                                ) {
                                    if (captureState.isSubmittingReport) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = NebulaCyan,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(s.camReportProblemBtn, maxLines = 1)
                                    }
                                }
                            }

                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LunarGold,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("cam_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(s.camRetry, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (showReportDialog) {
                    var note by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showReportDialog = false },
                        title = { Text(s.camReportDialogTitle) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = s.camReportDialogBody,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedTextField(
                                    value = note,
                                    onValueChange = { if (it.length <= 280) note = it },
                                    label = { Text(s.camReportNoteLabel) },
                                    maxLines = 3,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("cam_report_note_input")
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showReportDialog = false
                                    onSubmitReport(
                                        captureState.bitmap,
                                        captureState.result,
                                        captureState.deductedPoints,
                                        note
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LunarGold,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier.testTag("cam_report_confirm_button")
                            ) {
                                Text(s.camReportSubmit, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showReportDialog = false }) {
                                Text(s.cancel)
                            }
                        }
                    )
                }
            }

            is CaptureFlowState.Error -> {
                val content: @Composable () -> Unit = {
                    CelestialCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ErrorCoral,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = s.camSubmitError,
                                style = MaterialTheme.typography.titleLarge,
                                color = ErrorCoral
                            )
                            Text(
                                text = captureState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LunarGold,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("cam_error_retry_button")
                            ) {
                                Text(s.camRetry, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (captureState.bitmap != null) {
                    ResultOverlayShell(bitmap = captureState.bitmap, onClose = onClose, card = content)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MidnightVoid)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveCameraView(
    onPhotoCaptured: (Bitmap) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(0f) }
    var isTakingPhoto by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    LaunchedEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                imageCapture = capture
                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )
            } catch (e: Exception) {
                Log.e("PremsCamera", "Failed to bind CameraX", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Moon Viewfinder Reticle Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val radius = (size.minDimension * 0.28f)
            drawCircle(
                color = LunarGold.copy(alpha = 0.65f),
                radius = radius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            val tick = 22.dp.toPx()
            val half = radius + 16.dp.toPx()
            val left = center.x - half
            val right = center.x + half
            val top = center.y - half
            val bottom = center.y + half
            val stroke = 3.dp.toPx()
            val bracketColor = LunarGold

            drawLine(bracketColor, Offset(left, top), Offset(left + tick, top), strokeWidth = stroke)
            drawLine(bracketColor, Offset(left, top), Offset(left, top + tick), strokeWidth = stroke)
            drawLine(bracketColor, Offset(right, top), Offset(right - tick, top), strokeWidth = stroke)
            drawLine(bracketColor, Offset(right, top), Offset(right, top + tick), strokeWidth = stroke)
            drawLine(bracketColor, Offset(left, bottom), Offset(left + tick, bottom), strokeWidth = stroke)
            drawLine(bracketColor, Offset(left, bottom), Offset(left, bottom - tick), strokeWidth = stroke)
            drawLine(bracketColor, Offset(right, bottom), Offset(right - tick, bottom), strokeWidth = stroke)
            drawLine(bracketColor, Offset(right, bottom), Offset(right, bottom - tick), strokeWidth = stroke)
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MidnightVoid.copy(alpha = 0.55f))
                    .testTag("cam_close_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = s.close, tint = Color.White)
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightVoid.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.4f))
            ) {
                Text(
                    text = s.camHintAnyTime,
                    style = MaterialTheme.typography.labelMedium,
                    color = LunarGold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }

            IconButton(
                onClick = {
                    val next = !torchEnabled
                    torchEnabled = next
                    camera?.cameraControl?.enableTorch(next)
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MidnightVoid.copy(alpha = 0.55f))
                    .testTag("cam_flash_button")
            ) {
                Icon(
                    imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                    contentDescription = "Flash",
                    tint = if (torchEnabled) LunarGold else Color.White
                )
            }
        }

        // Bottom Controls (live camera only — no gallery import)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MidnightVoid.copy(alpha = 0.65f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1×", style = MaterialTheme.typography.labelSmall, color = Color.White)
                Slider(
                    value = zoomRatio,
                    onValueChange = { value ->
                        zoomRatio = value
                        camera?.cameraControl?.setLinearZoom(value)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = LunarGold,
                        activeTrackColor = LunarGold,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text("MAX", style = MaterialTheme.typography.labelSmall, color = LunarGold)
            }

            Surface(
                onClick = {
                    val capture = imageCapture ?: return@Surface
                    if (isTakingPhoto) return@Surface
                    isTakingPhoto = true
                    capture.takePicture(
                        cameraExecutor,
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val bitmap = image.toRotatedBitmap()
                                image.close()
                                isTakingPhoto = false
                                if (bitmap != null) {
                                    ContextCompat.getMainExecutor(context).execute {
                                        onPhotoCaptured(bitmap)
                                    }
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                Log.e("PremsCamera", "Photo capture failed", exception)
                                isTakingPhoto = false
                            }
                        }
                    )
                },
                shape = CircleShape,
                color = LunarGold,
                modifier = Modifier
                    .size(78.dp)
                    .border(4.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    .testTag("cam_shutter_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isTakingPhoto) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = OnLunarGold,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = s.homeCaptureCta,
                            tint = OnLunarGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionPrompt(
    onRequestPermission: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(LunarGold.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = LunarGold,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = s.camPermissionTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = s.camPermissionBody,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LunarGold, contentColor = OnLunarGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("cam_grant_permission_button")
        ) {
            Text(s.camPermissionCta, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onClose,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(s.close)
        }
    }
}

@Composable
private fun ResultOverlayShell(
    bitmap: Bitmap,
    onClose: () -> Unit,
    card: @Composable () -> Unit
) {
    val s = LocalAppStrings.current
    Box(modifier = Modifier.fillMaxSize().background(MidnightVoid)) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = s.homeCaptureCta,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightVoid.copy(alpha = 0.62f))
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(MidnightVoid.copy(alpha = 0.6f))
        ) {
            Icon(Icons.Rounded.Close, contentDescription = s.close, tint = Color.White)
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp)
        ) {
            card()
        }
    }
}

@Composable
private fun VerifyingCard() {
    val s = LocalAppStrings.current
    CelestialCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = LunarGold, strokeWidth = 3.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = LunarGold, modifier = Modifier.size(18.dp))
                Text(
                    text = s.camVerifying,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = s.camVerifyingSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ResultMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, TwilightOutlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun ImageProxy.toRotatedBitmap(): Bitmap? {
    val buffer = planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val rotation = imageInfo.rotationDegrees
    if (rotation == 0) return raw
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
}
