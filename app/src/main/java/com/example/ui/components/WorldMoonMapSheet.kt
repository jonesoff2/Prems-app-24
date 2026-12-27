package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CountryCaptureStat
import com.example.data.CountryCatalog
import com.example.data.MoonCapture
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutline
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldMoonMapSheet(
    dayCaptures: List<MoonCapture>,
    bannedUserIds: Set<String>,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val validCaptures = remember(dayCaptures, bannedUserIds) {
        dayCaptures.filter { it.userId !in bannedUserIds }
    }
    val countryStats = remember(validCaptures, s.language) {
        CountryCatalog.buildCountryStats(validCaptures, s.language.toLocale())
    }
    var selectedCode by remember(countryStats) {
        mutableStateOf(countryStats.firstOrNull()?.countryCode)
    }
    val selectedStat = remember(countryStats, selectedCode) {
        countryStats.firstOrNull { it.countryCode == selectedCode } ?: countryStats.firstOrNull()
    }
    val maxCount = remember(countryStats) {
        (countryStats.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TwilightSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = NebulaCyan,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = s.worldMapTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.worldMapSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("world_map_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = s.close)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = s.worldMapCountriesCount(countryStats.size),
                    accent = NebulaCyan
                )
                StatusPill(
                    text = s.worldMapCapturesCount(countryStats.sumOf { it.count }),
                    accent = LunarGold
                )
            }

            // Interactive Equirectangular World Heatmap Canvas
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MidnightVoid,
                border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.38f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.78f)
                    .testTag("world_heatmap_canvas")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(countryStats) {
                            detectTapGestures { tapOffset ->
                                if (countryStats.isEmpty()) return@detectTapGestures
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                var bestCode: String? = null
                                var bestDist = Float.MAX_VALUE
                                val threshold = (minOf(w, h) * 0.14f).coerceAtLeast(36f)
                                countryStats.forEach { stat ->
                                    val px = ((stat.lon + 180f) / 360f) * w
                                    val py = ((90f - stat.lat) / 180f) * h
                                    val dist = hypot(tapOffset.x - px, tapOffset.y - py)
                                    if (dist < threshold && dist < bestDist) {
                                        bestDist = dist
                                        bestCode = stat.countryCode
                                    }
                                }
                                if (bestCode != null) {
                                    selectedCode = bestCode
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Subtle latitude & longitude graticules
                    val gridColor = TwilightOutlineSubtle.copy(alpha = 0.35f)
                    for (i in 1..5) {
                        val y = (h / 6f) * i
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }
                    for (j in 1..7) {
                        val x = (w / 8f) * j
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }

                    // Continents
                    val landFill = Color(0xFF1A2742)
                    val landStroke = TwilightOutline.copy(alpha = 0.7f)
                    CountryCatalog.continentPolygons.forEach { poly ->
                        if (poly.size >= 3) {
                            val path = Path()
                            poly.forEachIndexed { idx, (lon, lat) ->
                                val x = ((lon + 180f) / 360f) * w
                                val y = ((90f - lat) / 180f) * h
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            path.close()
                            drawPath(path, color = landFill)
                            drawPath(path, color = landStroke, style = Stroke(width = 1.2f))
                        }
                    }

                    // Heatmap glows & country dots
                    countryStats.forEach { stat ->
                        val cx = ((stat.lon + 180f) / 360f) * w
                        val cy = ((90f - stat.lat) / 180f) * h
                        val intensity = (stat.count.toFloat() / maxCount.toFloat()).coerceIn(0.25f, 1f)
                        val isSelected = stat.countryCode == selectedStat?.countryCode
                        val heatRadius = (16.dp.toPx() + 22.dp.toPx() * intensity)
                        val haloColor = if (isSelected) NebulaCyan else LunarGold

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    haloColor.copy(alpha = 0.55f * intensity + 0.15f),
                                    LunarGold.copy(alpha = 0.22f * intensity),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = heatRadius
                            ),
                            radius = heatRadius,
                            center = Offset(cx, cy)
                        )

                        drawCircle(
                            color = if (isSelected) SuccessMint else LunarGold,
                            radius = if (isSelected) 6.5.dp.toPx() else 4.5.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        if (isSelected) {
                            drawCircle(
                                color = Color.White,
                                radius = 9.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }
                }
            }

            if (countryStats.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Public,
                    title = s.worldMapEmptyTitle,
                    subtitle = s.worldMapEmptySub
                )
            } else {
                selectedStat?.let { sel ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NebulaCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("world_map_selected_country")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = sel.flagEmoji,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sel.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.worldMapCapturesCount(sel.count),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NebulaCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = sel.countryCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    countryStats.forEach { stat ->
                        CountryStatRow(
                            stat = stat,
                            maxCount = maxCount,
                            isSelected = stat.countryCode == selectedStat?.countryCode,
                            onClick = { selectedCode = stat.countryCode }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, TwilightOutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = SuccessMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = s.worldMapPrivacyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryStatRow(
    stat: CountryCaptureStat,
    maxCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val ratio = (stat.count.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) NebulaCyan.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) NebulaCyan.copy(alpha = 0.6f) else TwilightOutlineSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_map_country_${stat.countryCode}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stat.flagEmoji, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stat.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = s.worldMapCapturesCount(stat.count),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) NebulaCyan else LunarGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(TwilightOutlineSubtle.copy(alpha = 0.4f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(LunarGold, NebulaCyan)
                            )
                        )
                )
            }
        }
    }
}
