package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CardFrameSpec
import com.example.data.CardThemeSpec
import com.example.data.CosmeticsCatalog
import com.example.data.PremsCatalog
import com.example.data.RarityTier
import com.example.data.UserProfile
import com.example.spotify.MusicSearchResult
import com.example.spotify.SpotifyService
import com.example.ui.components.AvatarCatalog
import com.example.ui.components.AvatarCropDialog
import com.example.ui.components.AvatarIconSpec
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PublicAvatarCatalog
import com.example.ui.components.StatusPill
import com.example.ui.components.cardFrameBorder
import com.example.ui.components.cardThemeAccentForKey
import com.example.ui.components.cardThemeGradientForKey
import com.example.ui.components.trophyIconForKey
import com.example.ui.components.trophyTierColor
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import kotlin.math.min

private enum class LockerTab(val key: String) {
    ALL("all"),
    AVATAR("avatar"),
    THEMES("themes"),
    FRAMES("frames"),
    BIO("bio"),
    TROPHY("trophy"),
    MUSIC("music")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    profile: UserProfile,
    isAdmin: Boolean = false,
    isFirstTimeWelcome: Boolean = false,
    onSave: (
        newName: String,
        newAvatarIcon: String?,
        newAvatarPhotoBase64: String?,
        newCardTheme: String?,
        newCardFrame: String?,
        newCardBio: String?,
        newFeaturedTrophyId: String?,
        newFavoriteTrackTitle: String?,
        newFavoriteTrackArtist: String?,
        newFavoriteTrackUrl: String?,
        newFavoriteTrackPreviewUrl: String?,
        newAppBackdrop: String?,
        newCountryCode: String?,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val ownedShopItems = remember(profile.unlockedShopItems) {
        profile.unlockedShopItems.toSet()
    }
    val currentLunar = profile.lunarPoints.coerceAtLeast(0L)

    var activeLockerTab by remember { mutableStateOf(LockerTab.ALL) }
    var ownedOnly by remember { mutableStateOf(false) }

    val initialIcon = remember(profile.userId, profile.avatarIcon, ownedShopItems, isAdmin) {
        val raw = profile.avatarIcon ?: PublicAvatarCatalog.first().key
        val spec = AvatarCatalog.firstOrNull { it.key == raw }
        if (spec == null || (spec.adminOnly && !isAdmin) || (spec.shopItemId != null && spec.shopItemId !in ownedShopItems)) {
            PublicAvatarCatalog.first().key
        } else {
            raw
        }
    }
    var selectedIcon by remember(profile.userId, profile.avatarIcon) {
        mutableStateOf(initialIcon)
    }
    val initialPhoto = profile.avatarPhotoBase64?.takeIf { it.isNotBlank() }
    var customPhotoB64 by remember(profile.userId, profile.avatarPhotoBase64) {
        mutableStateOf(initialPhoto)
    }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    val initialTheme = remember(profile.userId, profile.cardTheme, ownedShopItems) {
        profile.resolvedCardThemeSpec().key
    }
    var selectedThemeKey by remember(profile.userId, profile.cardTheme) {
        mutableStateOf(initialTheme)
    }
    val initialFrame = remember(profile.userId, profile.cardFrame, ownedShopItems) {
        profile.resolvedCardFrameSpec().key
    }
    var selectedFrameKey by remember(profile.userId, profile.cardFrame) {
        mutableStateOf(initialFrame)
    }
    val initialBio = profile.cardBio.orEmpty()
    var cardBio by remember(profile.userId, profile.cardBio) {
        mutableStateOf(initialBio)
    }
    val initialFeaturedId = profile.featuredTrophyId?.takeIf { it.isNotBlank() }
    var selectedFeaturedId by remember(profile.userId, profile.featuredTrophyId) {
        mutableStateOf(initialFeaturedId)
    }
    val initialFavTitle = profile.favoriteTrackTitle.orEmpty()
    val initialFavArtist = profile.favoriteTrackArtist.orEmpty()
    val initialFavUrl = profile.favoriteTrackUrl.orEmpty()
    val initialFavPreview = profile.favoriteTrackPreviewUrl.orEmpty()
    var favTitle by remember(profile.userId, profile.favoriteTrackTitle) {
        mutableStateOf(initialFavTitle)
    }
    var favArtist by remember(profile.userId, profile.favoriteTrackArtist) {
        mutableStateOf(initialFavArtist)
    }
    var favUrl by remember(profile.userId, profile.favoriteTrackUrl) {
        mutableStateOf(initialFavUrl)
    }
    var favPreviewUrl by remember(profile.userId, profile.favoriteTrackPreviewUrl) {
        mutableStateOf(initialFavPreview)
    }
    var musicQuery by remember { mutableStateOf("") }
    var musicSearchResults by remember { mutableStateOf<List<MusicSearchResult>>(emptyList()) }
    var musicSearchRan by remember { mutableStateOf(false) }
    var isSearchingMusic by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val unlockedTrophies = remember(profile.unlockedTrophies) {
        val set = profile.unlockedTrophies.toSet()
        val regular = PremsCatalog.trophies.filter { it.id in set }
        if (PremsCatalog.ADMIN_TROPHY_ID in set) {
            listOf(PremsCatalog.adminTrophy) + regular
        } else {
            regular
        }
    }

    val avatarChanged = selectedIcon != initialIcon || customPhotoB64.orEmpty() != initialPhoto.orEmpty()
    val favMusicChanged = favTitle.trim() != initialFavTitle.trim() ||
        favArtist.trim() != initialFavArtist.trim() ||
        favUrl.trim() != initialFavUrl.trim() ||
        favPreviewUrl.trim() != initialFavPreview.trim()
    val cardChanged = selectedThemeKey != initialTheme ||
        selectedFrameKey != initialFrame ||
        cardBio.trim() != initialBio.trim() ||
        selectedFeaturedId.orEmpty() != initialFeaturedId.orEmpty() ||
        favMusicChanged
    val canSave = !isSaving && (avatarChanged || cardChanged)

    val selectedThemeSpec = remember(selectedThemeKey) { CosmeticsCatalog.themeByKey(selectedThemeKey) }
    val selectedFrameSpec = remember(selectedFrameKey) { CosmeticsCatalog.frameByKey(selectedFrameKey) }
    val previewAccent = cardThemeAccentForKey(selectedThemeKey)
    val previewGradient = cardThemeGradientForKey(selectedThemeKey)
    val previewFeaturedTrophy = remember(selectedFeaturedId) {
        PremsCatalog.trophyById(selectedFeaturedId)
    }

    val availableAvatars = remember(isAdmin) {
        if (isAdmin) AvatarCatalog.sortedByDescending { it.adminOnly } else PublicAvatarCatalog
    }
    val availableThemes = remember(isAdmin) {
        if (isAdmin) CosmeticsCatalog.adminThemes + CosmeticsCatalog.themes else CosmeticsCatalog.themes
    }
    val availableFrames = remember(isAdmin) {
        if (isAdmin) CosmeticsCatalog.adminFrames + CosmeticsCatalog.frames else CosmeticsCatalog.frames
    }

    val ownedAvatarCount = remember(availableAvatars, ownedShopItems, isAdmin) {
        availableAvatars.count { (it.adminOnly && isAdmin) || (!it.adminOnly && (it.shopItemId == null || it.shopItemId in ownedShopItems)) }
    }
    val ownedThemeCount = remember(availableThemes, ownedShopItems, isAdmin) {
        availableThemes.count { (it.adminOnly && isAdmin) || (!it.adminOnly && (it.shopItemId == null || it.shopItemId in ownedShopItems)) }
    }
    val ownedFrameCount = remember(availableFrames, ownedShopItems, isAdmin) {
        availableFrames.count { (it.adminOnly && isAdmin) || (!it.adminOnly && (it.shopItemId == null || it.shopItemId in ownedShopItems)) }
    }

    val displayedAvatars = remember(availableAvatars, ownedOnly, ownedShopItems, isAdmin) {
        if (ownedOnly) {
            availableAvatars.filter { (it.adminOnly && isAdmin) || (!it.adminOnly && (it.shopItemId == null || it.shopItemId in ownedShopItems)) }
        } else {
            availableAvatars
        }
    }
    val displayedThemes = remember(availableThemes, ownedOnly, ownedShopItems, isAdmin) {
        if (ownedOnly) {
            availableThemes.filter { (it.adminOnly && isAdmin) || (!it.adminOnly && (it.shopItemId == null || it.shopItemId in ownedShopItems)) }
        } else {
            availableThemes
        }
    }
    val displayedFrames = remember(availableFrames, ownedOnly, ownedShopItems, isAdmin) {
        if (ownedOnly) {
            availableFrames.filter { (it.adminOnly && isAdmin) || (!it.adminOnly && (it.shopItemId == null || it.shopItemId in ownedShopItems)) }
        } else {
            availableFrames
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingCropUri = uri
            errorMsg = null
        }
    }

    val titleText = if (isFirstTimeWelcome) s.profileWelcomeTitle else when (s.language) {
        AppLanguage.FR -> "Casier"
        AppLanguage.EN -> "Locker"
        AppLanguage.FI -> "Kaappi"
    }
    val tabThemesLabel = when (s.language) {
        AppLanguage.FR -> "Thèmes"
        AppLanguage.EN -> "Themes"
        AppLanguage.FI -> "Teemat"
    }
    val tabFramesLabel = when (s.language) {
        AppLanguage.FR -> "Cadres"
        AppLanguage.EN -> "Frames"
        AppLanguage.FI -> "Kehykset"
    }
    val tabBioLabel = when (s.language) {
        AppLanguage.FR -> "Bio"
        AppLanguage.EN -> "Bio"
        AppLanguage.FI -> "Bio"
    }
    val tabTrophyLabel = when (s.language) {
        AppLanguage.FR -> "Succès"
        AppLanguage.EN -> "Trophy"
        AppLanguage.FI -> "Palkinto"
    }
    val tabMusicLabel = when (s.language) {
        AppLanguage.FR -> "Musique"
        AppLanguage.EN -> "Music"
        AppLanguage.FI -> "Musiikki"
    }
    val ownedToggleLabel = when (s.language) {
        AppLanguage.FR -> if (ownedOnly) "Possédés" else "Tous"
        AppLanguage.EN -> if (ownedOnly) "Owned" else "All items"
        AppLanguage.FI -> if (ownedOnly) "Omistetut" else "Kaikki"
    }
    val framesSectionTitle = when (s.language) {
        AppLanguage.FR -> "Cadres lumineux"
        AppLanguage.EN -> "Glowing frames"
        AppLanguage.FI -> "Valokehykset"
    }
    val bioSectionTitle = when (s.language) {
        AppLanguage.FR -> "Bio de carte"
        AppLanguage.EN -> "Card bio"
        AppLanguage.FI -> "Kortin bio"
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = TwilightSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
        ) {
            // PINNED HEADER + LIVE MINI PLAYER CARD PREVIEW
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = s.lunarPointsBalance(currentLunar), accent = LunarGold)
                    }
                }

                // Live compact Player Card preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(previewGradient))
                        .cardFrameBorder(selectedFrameSpec, cornerRadius = 20.dp)
                        .testTag("locker_live_preview_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerAvatar(
                            displayName = profile.displayName.ifBlank { s.homeDefaultPlayer },
                            photoUrl = profile.photoUrl,
                            avatarIcon = selectedIcon,
                            avatarPhotoBase64 = customPhotoB64,
                            size = 62.dp,
                            borderColor = previewAccent,
                            isListeningOnSpotify = profile.spotifyTrackInfo() != null
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = profile.displayName.trim().ifBlank { s.homeDefaultPlayer },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (cardBio.isNotBlank()) {
                                Text(
                                    text = cardBio.trim(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = previewAccent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, previewAccent.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "${selectedThemeSpec.label(s.language)} • ${selectedFrameSpec.label(s.language)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = previewAccent,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (previewFeaturedTrophy != null) {
                                    val (tTitle, _) = PremsCatalog.localizedTrophy(previewFeaturedTrophy, s.language)
                                    val tColor = trophyTierColor(previewFeaturedTrophy.tier)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = tColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, tColor.copy(alpha = 0.42f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = trophyIconForKey(previewFeaturedTrophy.iconKey),
                                                contentDescription = null,
                                                tint = tColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = tTitle,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = tColor,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (favTitle.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SpotifyGreen.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = SpotifyGreen,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = favTitle.trim(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter chip row + Owned-only toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = ownedOnly,
                        onClick = { ownedOnly = !ownedOnly },
                        label = { Text(ownedToggleLabel, maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (ownedOnly) Icons.Rounded.CheckCircle else Icons.Rounded.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SuccessMint.copy(alpha = 0.22f),
                            selectedLabelColor = SuccessMint,
                            selectedLeadingIconColor = SuccessMint
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = ownedOnly,
                            selectedBorderColor = SuccessMint
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("locker_filter_owned_only")
                    )

                    val tabs = listOf(
                        LockerTab.ALL to s.lockerTabAll,
                        LockerTab.AVATAR to s.lockerTabAvatar,
                        LockerTab.THEMES to tabThemesLabel,
                        LockerTab.FRAMES to tabFramesLabel,
                        LockerTab.BIO to tabBioLabel,
                        LockerTab.TROPHY to tabTrophyLabel,
                        LockerTab.MUSIC to tabMusicLabel
                    )
                    tabs.forEach { (tab, label) ->
                        val active = activeLockerTab == tab
                        FilterChip(
                            selected = active,
                            onClick = { activeLockerTab = tab },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LunarGold.copy(alpha = 0.22f),
                                selectedLabelColor = LunarGold
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                selectedBorderColor = LunarGold
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("locker_tab_${tab.key}")
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = TwilightOutlineSubtle)

            val showAvatar = activeLockerTab == LockerTab.ALL || activeLockerTab == LockerTab.AVATAR
            val showThemes = activeLockerTab == LockerTab.ALL || activeLockerTab == LockerTab.THEMES
            val showFrames = activeLockerTab == LockerTab.ALL || activeLockerTab == LockerTab.FRAMES
            val showBio = activeLockerTab == LockerTab.ALL || activeLockerTab == LockerTab.BIO
            val showTrophy = activeLockerTab == LockerTab.ALL || activeLockerTab == LockerTab.TROPHY
            val showMusic = activeLockerTab == LockerTab.ALL || activeLockerTab == LockerTab.MUSIC

            // SCROLLABLE CATALOG GRIDS & CONTROLS
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. PROFILE ICONS & PHOTO (44 icons)
                if (showAvatar) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LockerSectionHeader(
                            icon = Icons.Rounded.AutoAwesome,
                            title = s.profileChooseIconLabel,
                            progress = "$ownedAvatarCount / ${availableAvatars.size}",
                            accent = NebulaCyan
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isSaving,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_import_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(s.profileImportPhotoBtn, maxLines = 1)
                            }
                            if (customPhotoB64 != null) {
                                OutlinedButton(
                                    onClick = { customPhotoB64 = null },
                                    enabled = !isSaving,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_remove_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = s.profileRemovePhotoBtn,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        displayedAvatars.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { spec ->
                                    val isOwned = (spec.adminOnly && isAdmin) || (!spec.adminOnly && (spec.shopItemId == null || spec.shopItemId in ownedShopItems))
                                    val isSelected = customPhotoB64 == null && selectedIcon == spec.key
                                    LockerAvatarTile(
                                        spec = spec,
                                        isOwned = isOwned,
                                        isSelected = isSelected,
                                        enabled = !isSaving,
                                        onClick = {
                                            if (isOwned) {
                                                selectedIcon = spec.key
                                                customPhotoB64 = null
                                                errorMsg = null
                                            } else {
                                                errorMsg = "${s.shopNotOwnedError} (${s.lockerShopLockedHint(spec.price)})"
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    if (activeLockerTab == LockerTab.ALL) {
                        HorizontalDivider(color = TwilightOutlineSubtle)
                    }
                }

                // 2. CARD THEMES & GRADIENTS (40 themes)
                if (showThemes) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LockerSectionHeader(
                            icon = Icons.Rounded.Palette,
                            title = s.profileCardThemeLabel,
                            progress = "$ownedThemeCount / ${availableThemes.size}",
                            accent = previewAccent
                        )

                        displayedThemes.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { theme ->
                                    val isOwned = (theme.adminOnly && isAdmin) || (!theme.adminOnly && (theme.shopItemId == null || theme.shopItemId in ownedShopItems))
                                    val isSelected = selectedThemeKey == theme.key
                                    LockerThemeTile(
                                        theme = theme,
                                        label = theme.label(s.language),
                                        isOwned = isOwned,
                                        isSelected = isSelected,
                                        enabled = !isSaving,
                                        onClick = {
                                            if (isOwned) {
                                                selectedThemeKey = theme.key
                                                errorMsg = null
                                            } else {
                                                errorMsg = "${s.shopNotOwnedError} (${s.lockerShopLockedHint(theme.price)})"
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    if (activeLockerTab == LockerTab.ALL) {
                        HorizontalDivider(color = TwilightOutlineSubtle)
                    }
                }

                // 3. GLOWING CARD FRAMES & BORDERS (32 frames)
                if (showFrames) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LockerSectionHeader(
                            icon = Icons.Rounded.ViewInAr,
                            title = framesSectionTitle,
                            progress = "$ownedFrameCount / ${availableFrames.size}",
                            accent = LunarGold
                        )

                        displayedFrames.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { frame ->
                                    val isOwned = (frame.adminOnly && isAdmin) || (!frame.adminOnly && (frame.shopItemId == null || frame.shopItemId in ownedShopItems))
                                    val isSelected = selectedFrameKey == frame.key
                                    LockerFrameTile(
                                        frame = frame,
                                        label = frame.label(s.language),
                                        isOwned = isOwned,
                                        isSelected = isSelected,
                                        enabled = !isSaving,
                                        onClick = {
                                            if (isOwned) {
                                                selectedFrameKey = frame.key
                                                errorMsg = null
                                            } else {
                                                errorMsg = "${s.shopNotOwnedError} (${s.lockerShopLockedHint(frame.price)})"
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    if (activeLockerTab == LockerTab.ALL) {
                        HorizontalDivider(color = TwilightOutlineSubtle)
                    }
                }

                // 4. CARD BIO
                if (showBio) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LockerSectionHeader(
                            icon = Icons.Rounded.EditNote,
                            title = bioSectionTitle,
                            progress = "${cardBio.length} / 100",
                            accent = previewAccent
                        )
                        OutlinedTextField(
                            value = cardBio,
                            onValueChange = { if (it.length <= 100) cardBio = it },
                            label = { Text(s.profileCardBioLabel) },
                            placeholder = { Text(s.profileCardBioHint) },
                            maxLines = 2,
                            enabled = !isSaving,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_card_bio_input")
                        )
                    }
                    if (activeLockerTab == LockerTab.ALL) {
                        HorizontalDivider(color = TwilightOutlineSubtle)
                    }
                }

                // 5. FEATURED TROPHY
                if (showTrophy) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LockerSectionHeader(
                            icon = Icons.Rounded.EmojiEvents,
                            title = s.profileCardTrophyLabel,
                            progress = "${unlockedTrophies.size}",
                            accent = LunarGold
                        )
                        if (unlockedTrophies.isEmpty()) {
                            Text(
                                text = s.profileCardTrophyNoneUnlocked,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedFeaturedId == null,
                                    onClick = { if (!isSaving) selectedFeaturedId = null },
                                    label = { Text(s.profileCardTrophyNone, maxLines = 1) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_card_trophy_none")
                                )
                                unlockedTrophies.forEach { trophy ->
                                    val active = selectedFeaturedId == trophy.id
                                    val tColor = trophyTierColor(trophy.tier)
                                    val (tTitle, _) = PremsCatalog.localizedTrophy(trophy, s.language)
                                    FilterChip(
                                        selected = active,
                                        onClick = { if (!isSaving) selectedFeaturedId = trophy.id },
                                        label = { Text(tTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = trophyIconForKey(trophy.iconKey),
                                                contentDescription = null,
                                                tint = tColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = tColor.copy(alpha = 0.22f),
                                            selectedLabelColor = tColor
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = active,
                                            selectedBorderColor = tColor
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("profile_card_trophy_${trophy.id}")
                                    )
                                }
                            }
                        }
                    }
                    if (activeLockerTab == LockerTab.ALL) {
                        HorizontalDivider(color = TwilightOutlineSubtle)
                    }
                }

                // 6. FAVORITE MUSIC
                if (showMusic) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = SpotifyGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.profileFavMusicLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (favTitle.isNotBlank() || favArtist.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        favTitle = ""
                                        favArtist = ""
                                        favUrl = ""
                                        favPreviewUrl = ""
                                    },
                                    enabled = !isSaving,
                                    modifier = Modifier.testTag("profile_fav_music_clear_button")
                                ) {
                                    Text(s.profileFavMusicClearBtn, color = ErrorCoral)
                                }
                            }
                        }

                        profile.spotifyTrackInfo()?.let { currentSp ->
                            OutlinedButton(
                                onClick = {
                                    favTitle = currentSp.trackTitle
                                    favArtist = currentSp.artistName
                                    favUrl = currentSp.trackUrl.orEmpty()
                                    favPreviewUrl = currentSp.previewUrl.orEmpty()
                                },
                                enabled = !isSaving,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SpotifyGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_fav_music_use_spotify_button")
                            ) {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${s.profileFavMusicUseSpotifyBtn}: ${currentSp.trackTitle}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = musicQuery,
                                onValueChange = {
                                    if (it.length <= 80) {
                                        musicQuery = it
                                        if (it.isBlank()) {
                                            musicSearchResults = emptyList()
                                            musicSearchRan = false
                                        }
                                    }
                                },
                                placeholder = { Text(s.profileFavMusicSearchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                singleLine = true,
                                enabled = !isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_fav_music_search_input")
                            )
                            Button(
                                onClick = {
                                    val q = musicQuery.trim()
                                    if (q.length < 2) return@Button
                                    scope.launch {
                                        isSearchingMusic = true
                                        musicSearchResults = SpotifyService.searchTracks(q)
                                        musicSearchRan = true
                                        isSearchingMusic = false
                                    }
                                },
                                enabled = !isSaving && !isSearchingMusic && musicQuery.trim().length >= 2,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = previewAccent,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("profile_fav_music_search_button")
                            ) {
                                if (isSearchingMusic) {
                                    CircularProgressIndicator(
                                        color = OnLunarGold,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(Icons.Rounded.Search, contentDescription = s.profileFavMusicSearchBtn, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        if (musicSearchRan && musicSearchResults.isEmpty() && !isSearchingMusic) {
                            Text(
                                text = s.profileFavMusicNoResults,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (musicSearchResults.isNotEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                musicSearchResults.forEachIndexed { idx, item ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, TwilightOutlineSubtle),
                                        onClick = {
                                            favTitle = item.trackTitle
                                            favArtist = item.artistName
                                            favUrl = ""
                                            favPreviewUrl = item.previewUrl.orEmpty()
                                            musicSearchResults = emptyList()
                                            musicSearchRan = false
                                            musicQuery = ""
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("profile_fav_music_result_$idx")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = previewAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.trackTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (item.artistName.isNotBlank()) {
                                                    Text(
                                                        text = item.artistName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = favTitle,
                            onValueChange = {
                                if (it.length <= 120) {
                                    favTitle = it
                                    if (favUrl.isNotBlank() && it.trim() != initialFavTitle.trim()) favUrl = ""
                                    if (favPreviewUrl.isNotBlank() && it.trim() != initialFavTitle.trim()) favPreviewUrl = ""
                                }
                            },
                            label = { Text(s.profileFavMusicTitleLabel) },
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_fav_music_title_input")
                        )
                        OutlinedTextField(
                            value = favArtist,
                            onValueChange = {
                                if (it.length <= 120) {
                                    favArtist = it
                                    if (favPreviewUrl.isNotBlank() && it.trim() != initialFavArtist.trim()) favPreviewUrl = ""
                                }
                            },
                            label = { Text(s.profileFavMusicArtistLabel) },
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_fav_music_artist_input")
                        )
                    }
                }
            }

            // PINNED FOOTER: ERROR + SAVE + DISMISS
            HorizontalDivider(color = TwilightOutlineSubtle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TwilightSurface)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorCoral,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_edit_later_button")
                    ) {
                        Text(if (isFirstTimeWelcome) s.profileSkipForNow else s.cancel)
                    }
                    Button(
                        onClick = {
                            isSaving = true
                            errorMsg = null
                            val iconArg = if (avatarChanged) selectedIcon else null
                            val photoArg = if (avatarChanged) customPhotoB64.orEmpty() else null
                            val themeArg = if (selectedThemeKey != initialTheme) selectedThemeKey else null
                            val frameArg = if (selectedFrameKey != initialFrame) selectedFrameKey else null
                            val bioArg = if (cardBio.trim() != initialBio.trim()) cardBio.trim() else null
                            val trophyArg = if (selectedFeaturedId.orEmpty() != initialFeaturedId.orEmpty()) selectedFeaturedId.orEmpty() else null
                            val favTitleArg = if (favMusicChanged) favTitle.trim() else null
                            val favArtistArg = if (favMusicChanged) favArtist.trim() else null
                            val favUrlArg = if (favMusicChanged) favUrl.trim() else null
                            val favPreviewArg = if (favMusicChanged) favPreviewUrl.trim() else null
                            // Keep newName empty and backdrop/country null so Casier never overwrites them.
                            onSave(
                                "",
                                iconArg,
                                photoArg,
                                themeArg,
                                frameArg,
                                bioArg,
                                trophyArg,
                                favTitleArg,
                                favArtistArg,
                                favUrlArg,
                                favPreviewArg,
                                null,
                                null
                            ) { ok, err ->
                                isSaving = false
                                if (ok) {
                                    onDismiss()
                                } else {
                                    errorMsg = err
                                }
                            }
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessMint,
                            contentColor = OnLunarGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("profile_edit_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = OnLunarGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = s.profileSaveChangesFreeBtn,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    pendingCropUri?.let { uri ->
        AvatarCropDialog(
            imageUri = uri,
            onDismiss = { pendingCropUri = null },
            onCropped = { encoded ->
                customPhotoB64 = encoded
                errorMsg = null
                pendingCropUri = null
            },
            onError = {
                errorMsg = s.profilePhotoImportError
                Toast.makeText(context, s.profilePhotoImportError, Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun LockerSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    progress: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
        ) {
            Text(
                text = progress,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun LockerAvatarTile(
    spec: AvatarIconSpec,
    isOwned: Boolean,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    Box(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) spec.tint.copy(alpha = 0.24f)
                else spec.bgColor.copy(alpha = if (isOwned) 0.88f else 0.45f)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("profile_icon_${spec.key}"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> spec.tint
                    spec.shopItemId != null -> Color(spec.rarity.hex).copy(alpha = if (isOwned) 0.45f else 0.25f)
                    else -> TwilightOutlineSubtle
                }
            ),
            modifier = Modifier.matchParentSize()
        ) {}
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.key,
            tint = if (isOwned) spec.tint else spec.tint.copy(alpha = 0.45f),
            modifier = Modifier.size(28.dp)
        )
        if (spec.adminOnly) {
            AdminCornerPill(modifier = Modifier.align(Alignment.TopStart))
        } else if (spec.shopItemId != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(spec.rarity.hex))
            )
        }
        if (!isOwned) {
            LockedPriceCorner(
                price = spec.price,
                contentDesc = s.shopNotOwnedError,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        } else if (isSelected) {
            SelectedCheckCorner(
                bgColor = spec.tint,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
private fun LockerThemeTile(
    theme: CardThemeSpec,
    label: String,
    isOwned: Boolean,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val accent = Color(theme.accentHex)
    val gradient = listOf(Color(theme.topHex), Color(theme.midHex), Color(theme.bottomHex))
    Box(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(gradient))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("profile_card_theme_${theme.key}")
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> accent
                    theme.shopItemId != null -> Color(theme.rarity.hex).copy(alpha = if (isOwned) 0.5f else 0.25f)
                    else -> TwilightOutlineSubtle
                }
            ),
            modifier = Modifier.matchParentSize()
        ) {}
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isOwned) 0.95f else 0.45f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
                color = if (isOwned) Color.White else Color.White.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        if (theme.adminOnly) {
            AdminCornerPill(modifier = Modifier.align(Alignment.TopStart))
        }
        if (!isOwned) {
            LockedPriceCorner(
                price = theme.price,
                contentDesc = s.shopNotOwnedError,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        } else if (isSelected) {
            SelectedCheckCorner(
                bgColor = accent,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
private fun LockerFrameTile(
    frame: CardFrameSpec,
    label: String,
    isOwned: Boolean,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val primary = Color(frame.primaryHex)
    Box(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF101626).copy(alpha = if (isOwned) 0.95f else 0.55f))
            .cardFrameBorder(frame, cornerRadius = 14.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("profile_card_frame_${frame.key}")
    ) {
        if (isSelected) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = primary.copy(alpha = 0.14f),
                modifier = Modifier.matchParentSize()
            ) {}
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
                color = if (isOwned) Color.White else Color.White.copy(alpha = 0.62f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        if (frame.adminOnly) {
            AdminCornerPill(modifier = Modifier.align(Alignment.TopStart))
        }
        if (!isOwned) {
            LockedPriceCorner(
                price = frame.price,
                contentDesc = s.shopNotOwnedError,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        } else if (isSelected) {
            SelectedCheckCorner(
                bgColor = primary,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
private fun LockedPriceCorner(
    price: Long,
    contentDesc: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(3.dp)
            .clip(RoundedCornerShape(50))
            .background(TwilightSurface.copy(alpha = 0.92f))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = contentDesc,
            tint = LunarGold,
            modifier = Modifier.size(9.dp)
        )
        Text(
            text = price.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = LunarGold,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AdminCornerPill(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = LunarGold.copy(alpha = 0.92f),
        modifier = modifier.padding(3.dp)
    ) {
        Text(
            text = "ADMIN",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
            color = OnLunarGold,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun SelectedCheckCorner(
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .size(16.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = OnLunarGold,
            modifier = Modifier.size(11.dp)
        )
    }
}

internal fun decodeAndCompressAvatar(context: Context, uri: Uri): String? {
    return try {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxSide = maxOf(info.size.width, info.size.height)
                if (maxSide > 768) {
                    val sample = (maxSide / 512).coerceAtLeast(1)
                    decoder.setTargetSampleSize(sample)
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } ?: return null

        val side = min(raw.width, raw.height)
        val x = (raw.width - side) / 2
        val y = (raw.height - side) / 2
        val square = Bitmap.createBitmap(raw, x, y, side, side)
        val targetSize = min(side, 256)
        val scaled = if (side != targetSize) {
            Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
        } else {
            square
        }

        var quality = 72
        var encoded = ""
        while (quality >= 35) {
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            if (encoded.length <= 115_000) break
            quality -= 10
        }

        if (scaled !== square) scaled.recycle()
        if (square !== raw) square.recycle()
        if (raw !== scaled && !raw.isRecycled) raw.recycle()

        encoded.takeIf { it.isNotBlank() && it.length <= 120_000 }
    } catch (_: Exception) {
        null
    }
}
