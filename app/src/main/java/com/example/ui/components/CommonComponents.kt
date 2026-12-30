package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BlurCircular
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cyclone
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FilterTiltShift
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppBackdrop
import com.example.data.CardFrameSpec
import com.example.data.CardTheme
import com.example.data.CosmeticsCatalog
import com.example.data.FrameStyle
import com.example.data.RarityTier
import com.example.data.TrophyTier
import com.example.spotify.SpotifyService
import com.example.ui.theme.AuroraMintAccent
import com.example.ui.theme.CardAuroraTint
import com.example.ui.theme.CardCrimsonTint
import com.example.ui.theme.CardCyanTint
import com.example.ui.theme.CardEclipseTint
import com.example.ui.theme.CardEmeraldTint
import com.example.ui.theme.CardGoldTint
import com.example.ui.theme.CardSupernovaTint
import com.example.ui.theme.CardVioletTint
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MedalBronze
import com.example.ui.theme.MedalGold
import com.example.ui.theme.MedalSilver
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SupernovaOrange
import com.example.ui.theme.TwilightOutline
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class StarPoint(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val alpha: Float
)

fun backdropGradientColors(backdrop: AppBackdrop): List<Color> = when (backdrop) {
    AppBackdrop.MIDNIGHT -> listOf(Color(0xFF0A1122), MidnightVoid, Color(0xFF050810))
    AppBackdrop.NEBULA -> listOf(Color(0xFF0A1D38), Color(0xFF071124), Color(0xFF040914))
    AppBackdrop.AURORA -> listOf(Color(0xFF082624), Color(0xFF071720), Color(0xFF040B12))
    AppBackdrop.GALAXY -> listOf(Color(0xFF1A1038), Color(0xFF0D0922), Color(0xFF060512))
    AppBackdrop.ECLIPSE -> listOf(Color(0xFF280D16), Color(0xFF140812), Color(0xFF070409))
    AppBackdrop.GOLDEN -> listOf(Color(0xFF261D0C), Color(0xFF130F09), Color(0xFF070604))
}

fun backdropAccentColor(backdrop: AppBackdrop): Color = when (backdrop) {
    AppBackdrop.MIDNIGHT -> LunarGold
    AppBackdrop.NEBULA -> NebulaCyan
    AppBackdrop.AURORA -> AuroraMintAccent
    AppBackdrop.GALAXY -> CosmicViolet
    AppBackdrop.ECLIPSE -> ErrorCoral
    AppBackdrop.GOLDEN -> LunarGold
}

@Composable
fun CelestialBackdrop(
    backdrop: AppBackdrop = AppBackdrop.MIDNIGHT,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val stars = remember {
        val rng = Random(42)
        List(48) {
            StarPoint(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat() * 0.72f,
                radiusDp = 0.7f + rng.nextFloat() * 1.4f,
                alpha = 0.14f + rng.nextFloat() * 0.40f
            )
        }
    }
    val gradientColors = backdropGradientColors(backdrop)
    val glowPrimary = when (backdrop) {
        AppBackdrop.MIDNIGHT -> LunarGold
        AppBackdrop.NEBULA -> NebulaCyan
        AppBackdrop.AURORA -> AuroraMintAccent
        AppBackdrop.GALAXY -> CosmicViolet
        AppBackdrop.ECLIPSE -> ErrorCoral
        AppBackdrop.GOLDEN -> LunarGold
    }
    val glowSecondary = when (backdrop) {
        AppBackdrop.MIDNIGHT -> NebulaCyan
        AppBackdrop.NEBULA -> CosmicViolet
        AppBackdrop.AURORA -> NebulaCyan
        AppBackdrop.GALAXY -> ErrorCoral
        AppBackdrop.ECLIPSE -> LunarGold
        AppBackdrop.GOLDEN -> SupernovaOrange
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = gradientColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowPrimary.copy(alpha = 0.18f),
                        glowSecondary.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.10f),
                    radius = size.width * 0.78f
                ),
                center = Offset(size.width * 0.84f, size.height * 0.10f),
                radius = size.width * 0.78f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowSecondary.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.78f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.16f, size.height * 0.78f),
                radius = size.width * 0.65f
            )
            stars.forEach { star ->
                val x = star.xFraction * size.width
                val y = star.yFraction * size.height
                drawCircle(
                    color = glowPrimary.copy(alpha = star.alpha * 0.45f + 0.15f),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
        content()
    }
}

@Composable
fun CelestialCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (highlighted) LunarGold.copy(alpha = 0.48f) else TwilightOutlineSubtle
    val containerColor = if (highlighted) Color(0xFF171F34) else TwilightSurface.copy(alpha = 0.90f)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = if (highlighted) 4.dp else 1.dp
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = if (highlighted) 4.dp else 1.dp
        ) {
            Column(content = content)
        }
    }
}

data class AvatarIconSpec(
    val key: String,
    val icon: ImageVector,
    val tint: Color,
    val bgColor: Color,
    val shopItemId: String? = null,
    val rarity: RarityTier = RarityTier.COMMON,
    val price: Long = 0L,
    val adminOnly: Boolean = false
)

fun avatarVectorForKey(iconKey: String): ImageVector = when (iconKey) {
    "telescope_pro" -> Icons.Rounded.FilterTiltShift
    "comet" -> Icons.Rounded.AutoAwesome
    "planet" -> Icons.Rounded.Public
    "compass" -> Icons.Rounded.Explore
    "camera" -> Icons.Rounded.CameraAlt
    "wind" -> Icons.Rounded.Air
    "prism" -> Icons.Rounded.Flare
    "lamp" -> Icons.Rounded.Lightbulb
    "snow" -> Icons.Rounded.AcUnit
    "eco" -> Icons.Rounded.Eco
    "anchor" -> Icons.Rounded.Anchor
    "key" -> Icons.Rounded.Key
    "shield" -> Icons.Rounded.Shield
    "flame" -> Icons.Rounded.LocalFireDepartment
    "diamond" -> Icons.Rounded.Diamond
    "track" -> Icons.Rounded.TrackChanges
    "cyclone" -> Icons.Rounded.Cyclone
    "flight" -> Icons.Rounded.Flight
    "pulse" -> Icons.Rounded.GraphicEq
    "spark" -> Icons.Rounded.AutoAwesome
    "radar" -> Icons.Rounded.Radar
    "sun" -> Icons.Rounded.WbSunny
    "hex" -> Icons.Rounded.Hexagon
    "water" -> Icons.Rounded.Water
    "crown" -> Icons.Rounded.WorkspacePremium
    "infinity" -> Icons.Rounded.AllInclusive
    "rocket" -> Icons.Rounded.RocketLaunch
    "visibility" -> Icons.Rounded.Visibility
    "trophy" -> Icons.Rounded.EmojiEvents
    "blur" -> Icons.Rounded.BlurCircular
    "bolt" -> Icons.Rounded.Bolt
    "night" -> Icons.Rounded.NightlightRound
    "admin_shield" -> Icons.Rounded.AdminPanelSettings
    "admin_seal" -> Icons.Rounded.VerifiedUser
    "admin_gavel" -> Icons.Rounded.Gavel
    else -> Icons.Rounded.Stars
}

val AvatarCatalog: List<AvatarIconSpec> = buildList {
    // 12 free starter avatars
    add(AvatarIconSpec("moon", Icons.Rounded.Bedtime, Color(0xFFFFD86B), Color(0xFF282314)))
    add(AvatarIconSpec("nightlight", Icons.Rounded.NightlightRound, Color(0xFFC5B4FF), Color(0xFF1F1D36)))
    add(AvatarIconSpec("stars", Icons.Rounded.Stars, Color(0xFF68E1FD), Color(0xFF122738)))
    add(AvatarIconSpec("rocket", Icons.Rounded.RocketLaunch, Color(0xFFFF8F6B), Color(0xFF331D1A)))
    add(AvatarIconSpec("public", Icons.Rounded.Public, Color(0xFF5CE6B4), Color(0xFF122B28)))
    add(AvatarIconSpec("bolt", Icons.Rounded.Bolt, Color(0xFFFFE45E), Color(0xFF2B2814)))
    add(AvatarIconSpec("flame", Icons.Rounded.LocalFireDepartment, Color(0xFFFF9B54), Color(0xFF332016)))
    add(AvatarIconSpec("crown", Icons.Rounded.WorkspacePremium, Color(0xFFFFD15C), Color(0xFF2E2614)))
    add(AvatarIconSpec("explore", Icons.Rounded.Explore, Color(0xFF7AD7F0), Color(0xFF142833)))
    add(AvatarIconSpec("diamond", Icons.Rounded.Diamond, Color(0xFF9EE8FF), Color(0xFF162938)))
    add(AvatarIconSpec("flare", Icons.Rounded.Flare, Color(0xFFFF7BA9), Color(0xFF331A26)))
    add(AvatarIconSpec("camera", Icons.Rounded.CameraAlt, Color(0xFFD6DEEB), Color(0xFF1E2636)))
    // 32 exclusive shop avatars
    CosmeticsCatalog.exclusiveAvatars.forEach { spec ->
        add(
            AvatarIconSpec(
                key = spec.key,
                icon = avatarVectorForKey(spec.iconKey),
                tint = Color(spec.tintHex),
                bgColor = Color(spec.bgHex),
                shopItemId = spec.shopItemId,
                rarity = spec.rarity,
                price = spec.price,
                adminOnly = false
            )
        )
    }
    // Exclusive Admin-only avatars
    CosmeticsCatalog.adminAvatars.forEach { spec ->
        add(
            AvatarIconSpec(
                key = spec.key,
                icon = avatarVectorForKey(spec.iconKey),
                tint = Color(spec.tintHex),
                bgColor = Color(spec.bgHex),
                shopItemId = null,
                rarity = spec.rarity,
                price = 0L,
                adminOnly = true
            )
        )
    }
}

val PublicAvatarCatalog: List<AvatarIconSpec> = AvatarCatalog.filter { !it.adminOnly }

fun avatarSpecForKey(key: String?): AvatarIconSpec? =
    key?.let { k -> AvatarCatalog.firstOrNull { it.key == k } }

@Composable
fun PlayerAvatar(
    displayName: String,
    photoUrl: String?,
    avatarIcon: String? = null,
    avatarPhotoBase64: String? = null,
    size: Dp = 44.dp,
    borderColor: Color = TwilightOutline,
    isListeningOnSpotify: Boolean = false
) {
    val customBitmap = remember(avatarPhotoBase64) {
        if (avatarPhotoBase64.isNullOrBlank()) null
        else try {
            val bytes = Base64.decode(avatarPhotoBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
    val iconSpec = avatarSpecForKey(avatarIcon)
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "?"
    val resolvedBorderColor = when {
        isListeningOnSpotify -> SpotifyGreen
        customBitmap != null -> borderColor
        else -> iconSpec?.tint?.copy(alpha = 0.72f) ?: borderColor
    }
    val resolvedBorderWidth = if (isListeningOnSpotify) 2.5.dp else 1.5.dp

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(iconSpec?.bgColor ?: Color(0xFF1E2942)),
        contentAlignment = Alignment.Center
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "Avatar de $displayName",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else if (iconSpec != null) {
            Icon(
                imageVector = iconSpec.icon,
                contentDescription = "Avatar de $displayName",
                tint = iconSpec.tint,
                modifier = Modifier.size(size * 0.56f)
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = LunarGold,
                fontWeight = FontWeight.Bold
            )
            if (!photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Avatar de $displayName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            shape = CircleShape,
            border = BorderStroke(resolvedBorderWidth, resolvedBorderColor)
        ) {}
    }
}

@Composable
fun RankBadge(rank: Int, modifier: Modifier = Modifier) {
    val (bg, fg) = when {
        rank <= 0 -> Color(0xFF1B2438) to MaterialTheme.colorScheme.onSurfaceVariant
        rank == 1 -> MedalGold.copy(alpha = 0.2f) to MedalGold
        rank == 2 -> MedalSilver.copy(alpha = 0.2f) to MedalSilver
        rank == 3 -> MedalBronze.copy(alpha = 0.2f) to MedalBronze
        else -> Color(0xFF1B2438) to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (rank > 0) "#$rank" else "—",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
fun MoonPhaseMiniIcon(illumination: Double, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        drawCircle(color = Color(0xFF1E2840), radius = r)
        val clamped = illumination.coerceIn(0.0, 1.0).toFloat()
        val glowAlpha = 0.5f + 0.5f * clamped
        drawArc(
            color = LunarGold.copy(alpha = glowAlpha),
            startAngle = -90f,
            sweepAngle = 180f + 180f * clamped * sin((clamped * PI).toFloat()).coerceAtLeast(0f),
            useCenter = true
        )
    }
}

fun trophyIconForKey(key: String): ImageVector = when (key) {
    "moon" -> Icons.Rounded.Bedtime
    "crown" -> Icons.Rounded.WorkspacePremium
    "medal" -> Icons.Rounded.EmojiEvents
    "flame" -> Icons.Rounded.LocalFireDepartment
    "stars" -> Icons.Rounded.Stars
    "telescope" -> Icons.Rounded.Visibility
    "spark" -> Icons.Rounded.AutoAwesome
    "alarm" -> Icons.Rounded.NotificationsActive
    "admin_shield" -> Icons.Rounded.AdminPanelSettings
    else -> Icons.Rounded.EmojiEvents
}

fun trophyTierColor(tier: TrophyTier): Color = when (tier) {
    TrophyTier.BRONZE -> MedalBronze
    TrophyTier.SILVER -> MedalSilver
    TrophyTier.GOLD -> MedalGold
    TrophyTier.COSMIC -> NebulaCyan
}

fun cardThemeAccent(theme: CardTheme): Color = when (theme) {
    CardTheme.GOLD -> LunarGold
    CardTheme.CYAN -> NebulaCyan
    CardTheme.EMERALD -> SuccessMint
    CardTheme.VIOLET -> CosmicViolet
    CardTheme.CRIMSON -> ErrorCoral
    CardTheme.ECLIPSE -> MoonSilver
    CardTheme.AURORA -> AuroraMintAccent
    CardTheme.SUPERNOVA -> SupernovaOrange
}

fun cardThemeAccentForKey(themeKey: String?): Color =
    Color(CosmeticsCatalog.themeByKey(themeKey).accentHex)

fun cardThemeGradient(theme: CardTheme): List<Color> = when (theme) {
    CardTheme.GOLD -> listOf(CardGoldTint, MidnightVoid)
    CardTheme.CYAN -> listOf(CardCyanTint, MidnightVoid)
    CardTheme.EMERALD -> listOf(CardEmeraldTint, MidnightVoid)
    CardTheme.VIOLET -> listOf(CardVioletTint, MidnightVoid)
    CardTheme.CRIMSON -> listOf(CardCrimsonTint, MidnightVoid)
    CardTheme.ECLIPSE -> listOf(CardEclipseTint, MidnightVoid)
    CardTheme.AURORA -> listOf(CardAuroraTint, MidnightVoid)
    CardTheme.SUPERNOVA -> listOf(CardSupernovaTint, MidnightVoid)
}

fun cardThemeGradientForKey(themeKey: String?): List<Color> {
    val spec = CosmeticsCatalog.themeByKey(themeKey)
    return listOf(Color(spec.topHex), Color(spec.midHex), Color(spec.bottomHex))
}

fun Modifier.cardFrameBorder(
    frame: CardFrameSpec,
    cornerRadius: Dp = 20.dp
): Modifier = drawWithContent {
    drawContent()
    val r = cornerRadius.toPx()
    val primary = Color(frame.primaryHex)
    val secondary = Color(frame.secondaryHex)
    val strokePx = frame.strokeDp.dp.toPx()
    when (frame.style) {
        FrameStyle.NONE -> {
            drawRoundRect(
                color = primary,
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        FrameStyle.SOLID -> {
            drawRoundRect(
                color = primary,
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = strokePx)
            )
        }
        FrameStyle.DOUBLE -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(primary, secondary, primary)),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = strokePx)
            )
            val inset = strokePx + 3.dp.toPx()
            drawRoundRect(
                color = secondary.copy(alpha = 0.72f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(
                    (size.width - inset * 2f).coerceAtLeast(0f),
                    (size.height - inset * 2f).coerceAtLeast(0f)
                ),
                cornerRadius = CornerRadius((r - inset).coerceAtLeast(4f), (r - inset).coerceAtLeast(4f)),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        FrameStyle.GLOW -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(primary.copy(alpha = 0.38f), secondary.copy(alpha = 0.30f))),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = strokePx + 5.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.linearGradient(listOf(primary, secondary, primary)),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = strokePx)
            )
        }
        FrameStyle.GRADIENT -> {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(primary, secondary, primary),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = strokePx)
            )
        }
        FrameStyle.DASHED -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(primary, secondary)),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(
                    width = strokePx,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                )
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    CelestialCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(LunarGold.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LunarGold,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatMiniBadge(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF131B2E),
        border = BorderStroke(1.dp, TwilightOutlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SpotifyNowPlayingChip(
    trackText: String,
    trackUrl: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasValidUrl = !trackUrl.isNullOrBlank() && trackUrl.startsWith("https://open.spotify.com/")
    val isInteractive = onClick != null || hasValidUrl
    Surface(
        modifier = modifier.then(
            if (isInteractive) {
                Modifier
                    .minimumInteractiveComponentSize()
                    .clickable {
                        if (onClick != null) {
                            onClick()
                        } else {
                            SpotifyService.openTrackInSpotify(context, trackUrl)
                        }
                    }
            } else {
                Modifier
            }
        ),
        shape = RoundedCornerShape(50),
        color = SpotifyGreen.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.48f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = "Spotify",
                tint = SpotifyGreen,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = trackText,
                style = MaterialTheme.typography.labelSmall,
                color = SpotifyGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
