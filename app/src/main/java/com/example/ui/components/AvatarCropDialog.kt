package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TwilightOutline
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.TwilightSurfaceHigh
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private const val MAX_CROP_ZOOM = 4.0f
private const val ZOOM_STEP = 0.25f
private const val OUTPUT_AVATAR_SIZE = 256
private const val MAX_ENCODED_BASE64_LENGTH = 120_000
private const val TARGET_ENCODED_BASE64_LENGTH = 115_000

private data class CropDialogCopy(
    val title: String,
    val subtitle: String,
    val hint: String,
    val rotate: String,
    val center: String,
    val cancel: String,
    val confirm: String,
    val closeCd: String,
    val zoomOutCd: String,
    val zoomInCd: String
)

private fun cropDialogCopyFor(lang: AppLanguage): CropDialogCopy = when (lang) {
    AppLanguage.FR -> CropDialogCopy(
        title = "Recadrer la photo",
        subtitle = "Déplacez et zoomez pour choisir le cadrage exact.",
        hint = "Glissez l'image ou pincez pour zoomer",
        rotate = "Pivoter",
        center = "Centrer",
        cancel = "Annuler",
        confirm = "Valider",
        closeCd = "Fermer",
        zoomOutCd = "Dézoomer",
        zoomInCd = "Zoomer"
    )
    AppLanguage.EN -> CropDialogCopy(
        title = "Crop photo",
        subtitle = "Drag and zoom to choose the exact framing.",
        hint = "Drag image or pinch to zoom",
        rotate = "Rotate",
        center = "Center",
        cancel = "Cancel",
        confirm = "Confirm",
        closeCd = "Close",
        zoomOutCd = "Zoom out",
        zoomInCd = "Zoom in"
    )
    AppLanguage.FI -> CropDialogCopy(
        title = "Rajaa kuva",
        subtitle = "Vedä ja zoomaa valitaksesi tarkan rajauksen.",
        hint = "Vedä kuvaa tai zoomaa nipistämällä",
        rotate = "Käännä",
        center = "Keskitä",
        cancel = "Peruuta",
        confirm = "Vahvista",
        closeCd = "Sulje",
        zoomOutCd = "Loitonna",
        zoomInCd = "Lähennä"
    )
}

/**
 * Full-bleed modal dialog allowing users to pan, pinch-zoom, slider-zoom,
 * rotate by 90°, and re-center a photo inside a circular avatar mask before
 * exporting it as a compressed square Base64 JPEG.
 */
@Composable
fun AvatarCropDialog(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onCropped: (String) -> Unit,
    onError: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val copy = cropDialogCopyFor(LocalAppStrings.current.language)

    var sourceBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(imageUri) { mutableStateOf(true) }
    var isExporting by remember { mutableStateOf(false) }

    var zoom by remember(imageUri) { mutableFloatStateOf(1f) }
    var offset by remember(imageUri) { mutableStateOf(Offset.Zero) }
    var rotationSteps by remember(imageUri) { mutableIntStateOf(0) }
    var rotationTargetDeg by remember(imageUri) { mutableFloatStateOf(0f) }
    var viewportPx by remember(imageUri) { mutableFloatStateOf(0f) }

    val animatedRotation by animateFloatAsState(
        targetValue = rotationTargetDeg,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "avatar_crop_rotation"
    )

    LaunchedEffect(imageUri) {
        isLoading = true
        val decoded = withContext(Dispatchers.IO) {
            decodeBitmapForCropping(context, imageUri)
        }
        if (decoded == null) {
            isLoading = false
            onError()
            onDismiss()
        } else {
            sourceBitmap = decoded
            isLoading = false
        }
    }

    DisposableEffect(sourceBitmap) {
        val bmp = sourceBitmap
        onDispose {
            if (bmp != null && !bmp.isRecycled) {
                bmp.recycle()
            }
        }
    }

    fun clampOffsetFor(
        rawOffset: Offset,
        targetZoom: Float,
        targetRotationSteps: Int,
        bitmap: Bitmap,
        vp: Float
    ): Offset {
        if (vp <= 0f) return Offset.Zero
        val bounds = computeCropBounds(bitmap.width, bitmap.height, targetRotationSteps, targetZoom, vp)
        return Offset(
            x = rawOffset.x.coerceIn(-bounds.maxOffsetX, bounds.maxOffsetX),
            y = rawOffset.y.coerceIn(-bounds.maxOffsetY, bounds.maxOffsetY)
        )
    }

    fun applyZoom(newZoomValue: Float) {
        val bmp = sourceBitmap ?: return
        val clampedZoom = newZoomValue.coerceIn(1f, MAX_CROP_ZOOM)
        val ratio = if (zoom > 0f) clampedZoom / zoom else 1f
        val scaledOffset = offset * ratio
        zoom = clampedZoom
        offset = clampOffsetFor(scaledOffset, clampedZoom, rotationSteps, bmp, viewportPx)
    }

    Dialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightVoid.copy(alpha = 0.96f))
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                color = MidnightDeep,
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = copy.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.3).sp
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = copy.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { if (!isExporting) onDismiss() },
                            enabled = !isExporting,
                            modifier = Modifier.testTag("crop_close_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(TwilightSurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = copy.closeCd,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = TwilightOutlineSubtle, thickness = 1.dp)

                    // Scrollable central area so short viewports never clip buttons
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val density = LocalDensity.current

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 380.dp)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MidnightVoid)
                                .border(1.dp, TwilightOutline, RoundedCornerShape(24.dp))
                        ) {
                            val boxSizePx = with(density) { maxWidth.toPx() }
                            LaunchedEffect(boxSizePx, sourceBitmap) {
                                if (boxSizePx > 0f) {
                                    viewportPx = boxSizePx
                                    sourceBitmap?.let { bmp ->
                                        offset = clampOffsetFor(offset, zoom, rotationSteps, bmp, boxSizePx)
                                    }
                                }
                            }

                            val bmp = sourceBitmap
                            val imageBitmap = remember(bmp) { bmp?.asImageBitmap() }

                            if (isLoading || bmp == null || imageBitmap == null) {
                                CircularProgressIndicator(
                                    color = LunarGold,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .align(Alignment.Center),
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(bmp, boxSizePx) {
                                            detectTransformGestures { centroid, pan, zoomChange, _ ->
                                                if (isExporting || boxSizePx <= 0f) return@detectTransformGestures
                                                val newZoom = (zoom * zoomChange).coerceIn(1f, MAX_CROP_ZOOM)
                                                val actualRatio = if (zoom > 0f) newZoom / zoom else 1f
                                                val center = Offset(boxSizePx / 2f, boxSizePx / 2f)
                                                val focal = centroid - center
                                                val newOffset = (offset - focal) * actualRatio + focal + pan
                                                zoom = newZoom
                                                offset = clampOffsetFor(newOffset, newZoom, rotationSteps, bmp, boxSizePx)
                                            }
                                        }
                                        .pointerInput(bmp, boxSizePx) {
                                            detectTapGestures(
                                                onDoubleTap = { tapPos ->
                                                    if (isExporting || boxSizePx <= 0f) return@detectTapGestures
                                                    if (zoom > 1.15f) {
                                                        zoom = 1f
                                                        offset = Offset.Zero
                                                    } else {
                                                        val targetZoom = 2.0f
                                                        val ratio = targetZoom / zoom
                                                        val center = Offset(boxSizePx / 2f, boxSizePx / 2f)
                                                        val focal = tapPos - center
                                                        val newOffset = (offset - focal) * ratio + focal
                                                        zoom = targetZoom
                                                        offset = clampOffsetFor(newOffset, targetZoom, rotationSteps, bmp, boxSizePx)
                                                    }
                                                }
                                            )
                                        }
                                ) {
                                    val vp = size.width
                                    val baseScale = computeBaseFillScale(bmp.width, bmp.height, rotationSteps, vp)
                                    val totalScale = baseScale * zoom

                                    withTransform({
                                        translate(left = vp / 2f + offset.x, top = vp / 2f + offset.y)
                                        rotate(degrees = animatedRotation, pivot = Offset.Zero)
                                        scale(scaleX = totalScale, scaleY = totalScale, pivot = Offset.Zero)
                                    }) {
                                        drawImage(
                                            image = imageBitmap,
                                            srcOffset = IntOffset.Zero,
                                            srcSize = IntSize(bmp.width, bmp.height),
                                            dstOffset = IntOffset(-bmp.width / 2, -bmp.height / 2),
                                            dstSize = IntSize(bmp.width, bmp.height),
                                            filterQuality = FilterQuality.High
                                        )
                                    }

                                    val strokeWidthPx = 2.2.dp.toPx()
                                    val radius = (min(size.width, size.height) - strokeWidthPx) / 2f
                                    val circleCenter = Offset(size.width / 2f, size.height / 2f)

                                    val scrimPath = Path().apply {
                                        fillType = PathFillType.EvenOdd
                                        addRect(Rect(0f, 0f, size.width, size.height))
                                        addOval(
                                            Rect(
                                                left = circleCenter.x - radius,
                                                top = circleCenter.y - radius,
                                                right = circleCenter.x + radius,
                                                bottom = circleCenter.y + radius
                                            )
                                        )
                                    }
                                    drawPath(
                                        path = scrimPath,
                                        color = Color.Black.copy(alpha = 0.56f)
                                    )
                                    drawCircle(
                                        color = LunarGold,
                                        radius = radius,
                                        center = circleCenter,
                                        style = Stroke(width = strokeWidthPx)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Hint label
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenWith,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = copy.hint,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(22.dp))

                        // Zoom slider container
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = TwilightSurface,
                            border = BorderStroke(1.dp, TwilightOutline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { applyZoom(zoom - ZOOM_STEP) },
                                    enabled = !isLoading && !isExporting && zoom > 1.001f,
                                    modifier = Modifier.testTag("crop_zoom_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ZoomOut,
                                        contentDescription = copy.zoomOutCd,
                                        tint = if (zoom > 1.001f) TextPrimary else TextSecondary.copy(alpha = 0.5f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Slider(
                                    value = zoom,
                                    onValueChange = { applyZoom(it) },
                                    valueRange = 1f..MAX_CROP_ZOOM,
                                    enabled = !isLoading && !isExporting,
                                    colors = SliderDefaults.colors(
                                        thumbColor = LunarGold,
                                        activeTrackColor = LunarGold,
                                        inactiveTrackColor = TwilightOutline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("crop_zoom_slider")
                                )
                                IconButton(
                                    onClick = { applyZoom(zoom + ZOOM_STEP) },
                                    enabled = !isLoading && !isExporting && zoom < MAX_CROP_ZOOM - 0.001f,
                                    modifier = Modifier.testTag("crop_zoom_in_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ZoomIn,
                                        contentDescription = copy.zoomInCd,
                                        tint = if (zoom < MAX_CROP_ZOOM - 0.001f) TextPrimary else TextSecondary.copy(alpha = 0.5f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = String.format(Locale.US, "%.1f×", zoom),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = LunarGold,
                                    modifier = Modifier
                                        .widthIn(min = 42.dp)
                                        .padding(end = 10.dp),
                                    textAlign = TextAlign.End,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Rotate & Center action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val bmp = sourceBitmap ?: return@OutlinedButton
                                    val nextSteps = (rotationSteps + 1) % 4
                                    // Rotate pan offset 90° clockwise so the framed focal point follows the image
                                    val rotatedOffset = Offset(x = -offset.y, y = offset.x)
                                    rotationSteps = nextSteps
                                    rotationTargetDeg += 90f
                                    offset = clampOffsetFor(rotatedOffset, zoom, nextSteps, bmp, viewportPx)
                                },
                                enabled = !isLoading && !isExporting,
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.dp, TwilightOutline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = TwilightSurface,
                                    contentColor = TextPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("crop_rotate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = copy.rotate,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    zoom = 1f
                                    offset = Offset.Zero
                                },
                                enabled = !isLoading && !isExporting,
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.dp, TwilightOutline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = TwilightSurface,
                                    contentColor = TextPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("crop_center_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = copy.center,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Bottom Cancel & Confirm bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isExporting,
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, TwilightOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = TwilightSurface,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("crop_cancel_button")
                        ) {
                            Text(
                                text = copy.cancel,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                val bmp = sourceBitmap ?: return@Button
                                if (viewportPx <= 0f || isExporting) return@Button
                                isExporting = true
                                val snapshotZoom = zoom
                                val snapshotOffset = offset
                                val snapshotRotation = rotationSteps
                                val snapshotViewport = viewportPx
                                scope.launch {
                                    val encoded = withContext(Dispatchers.IO) {
                                        renderCroppedAvatarBase64(
                                            source = bmp,
                                            viewportPx = snapshotViewport,
                                            zoom = snapshotZoom,
                                            offsetX = snapshotOffset.x,
                                            offsetY = snapshotOffset.y,
                                            rotationSteps = snapshotRotation,
                                            outputSize = OUTPUT_AVATAR_SIZE
                                        )
                                    }
                                    isExporting = false
                                    if (encoded != null) {
                                        onCropped(encoded)
                                    } else {
                                        onError()
                                        onDismiss()
                                    }
                                }
                            },
                            enabled = !isLoading && !isExporting && sourceBitmap != null,
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LunarGold,
                                contentColor = OnLunarGold,
                                disabledContainerColor = LunarGold.copy(alpha = 0.45f),
                                disabledContentColor = OnLunarGold.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("crop_confirm_button")
                        ) {
                            if (isExporting) {
                                CircularProgressIndicator(
                                    color = OnLunarGold,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.4.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = copy.confirm,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal data class CropBounds(
    val baseScale: Float,
    val totalScale: Float,
    val maxOffsetX: Float,
    val maxOffsetY: Float
)

internal fun computeBaseFillScale(
    imageWidth: Int,
    imageHeight: Int,
    rotationSteps: Int,
    viewportPx: Float
): Float {
    val isSwapped = (rotationSteps % 2) != 0
    val effW = (if (isSwapped) imageHeight else imageWidth).coerceAtLeast(1).toFloat()
    val effH = (if (isSwapped) imageWidth else imageHeight).coerceAtLeast(1).toFloat()
    return max(viewportPx / effW, viewportPx / effH)
}

internal fun computeCropBounds(
    imageWidth: Int,
    imageHeight: Int,
    rotationSteps: Int,
    zoom: Float,
    viewportPx: Float
): CropBounds {
    val isSwapped = (rotationSteps % 2) != 0
    val effW = (if (isSwapped) imageHeight else imageWidth).coerceAtLeast(1).toFloat()
    val effH = (if (isSwapped) imageWidth else imageHeight).coerceAtLeast(1).toFloat()
    val baseScale = max(viewportPx / effW, viewportPx / effH)
    val totalScale = baseScale * zoom.coerceAtLeast(1f)
    val maxOffsetX = ((effW * totalScale - viewportPx) / 2f).coerceAtLeast(0f)
    val maxOffsetY = ((effH * totalScale - viewportPx) / 2f).coerceAtLeast(0f)
    return CropBounds(
        baseScale = baseScale,
        totalScale = totalScale,
        maxOffsetX = maxOffsetX,
        maxOffsetY = maxOffsetY
    )
}

internal fun renderCroppedAvatarBase64(
    source: Bitmap,
    viewportPx: Float,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    rotationSteps: Int,
    outputSize: Int = OUTPUT_AVATAR_SIZE
): String? {
    if (source.isRecycled || viewportPx <= 0f || outputSize <= 0) return null
    return try {
        val normalizedSteps = ((rotationSteps % 4) + 4) % 4
        val bounds = computeCropBounds(source.width, source.height, normalizedSteps, zoom, viewportPx)
        val clampedX = offsetX.coerceIn(-bounds.maxOffsetX, bounds.maxOffsetX)
        val clampedY = offsetY.coerceIn(-bounds.maxOffsetY, bounds.maxOffsetY)
        val scaleFactor = outputSize.toFloat() / viewportPx

        val output = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(output)
        canvas.drawColor(AndroidColor.BLACK)

        val matrix = Matrix().apply {
            postTranslate(-source.width / 2f, -source.height / 2f)
            postRotate((normalizedSteps * 90).toFloat())
            postScale(bounds.totalScale * scaleFactor, bounds.totalScale * scaleFactor)
            postTranslate(
                outputSize / 2f + clampedX * scaleFactor,
                outputSize / 2f + clampedY * scaleFactor
            )
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, matrix, paint)

        var quality = 82
        var encoded = ""
        while (quality >= 35) {
            val baos = ByteArrayOutputStream()
            output.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            if (encoded.length <= TARGET_ENCODED_BASE64_LENGTH) break
            quality -= 10
        }

        if (!output.isRecycled) output.recycle()
        encoded.takeIf { it.isNotBlank() && it.length <= MAX_ENCODED_BASE64_LENGTH }
    } catch (_: Exception) {
        null
    }
}

private fun decodeBitmapForCropping(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxSide = max(info.size.width, info.size.height)
                if (maxSide > 1440) {
                    decoder.setTargetSampleSize((maxSide / 1024).coerceAtLeast(1))
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
            }
        } else {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val maxSide = max(boundsOpts.outWidth, boundsOpts.outHeight)
            while (maxSide / sampleSize > 1440) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val exifRotation = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    when (ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            } catch (_: Exception) {
                0f
            }

            if (exifRotation != 0f) {
                val matrix = Matrix().apply { postRotate(exifRotation) }
                val rotated = Bitmap.createBitmap(
                    decoded,
                    0,
                    0,
                    decoded.width,
                    decoded.height,
                    matrix,
                    true
                )
                if (rotated !== decoded && !decoded.isRecycled) decoded.recycle()
                rotated
            } else {
                decoded
            }
        }
    } catch (_: Exception) {
        null
    }
}
