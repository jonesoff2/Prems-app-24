package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PremsCatalog
import com.example.data.TrophyDefinition
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.CelestialCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StatusPill
import com.example.ui.components.trophyIconForKey
import com.example.ui.components.trophyTierColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle

private enum class TrophyFilter { ALL, UNLOCKED, LOCKED }

@Composable
fun TrophiesScreen(
    profileState: UiState<UserProfile?>,
    isAdmin: Boolean = false,
    onOpenSettings: () -> Unit,
    onOpenProfileEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val profile = (profileState as? UiState.Success)?.data
    val unlockedSet = profile?.unlockedTrophies?.toSet().orEmpty()
    val totalCount = PremsCatalog.trophies.size
    val unlockedCount = PremsCatalog.trophies.count { it.id in unlockedSet }
    val completionFraction = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f

    var selectedTrophy by remember { mutableStateOf<TrophyDefinition?>(null) }
    var filter by remember { mutableStateOf(TrophyFilter.ALL) }
    val filteredTrophies = remember(filter, unlockedSet) {
        when (filter) {
            TrophyFilter.ALL -> PremsCatalog.trophies
            TrophyFilter.UNLOCKED -> PremsCatalog.trophies.filter { it.id in unlockedSet }
            TrophyFilter.LOCKED -> PremsCatalog.trophies.filter { it.id !in unlockedSet }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = s.trophiesTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = s.trophiesSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenProfileEdit,
                            modifier = Modifier.testTag("trophies_locker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Category,
                                contentDescription = "Casier",
                                tint = Color(0xFFFFD15C)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("trophies_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = s.settingsTitle,
                                tint = LunarGold
                            )
                        }
                    }
                }
            }

            // Luxury Trophy Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f)),
                    color = MidnightVoid,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_trophy_banner),
                            contentDescription = stringResource(R.string.home_trophy_banner_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MidnightVoid.copy(alpha = 0.25f),
                                            MidnightVoid.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "$unlockedCount / $totalCount ${s.trophiesUnlocked}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = LunarGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.trophiesCollectionPct((completionFraction * 100).toInt()),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = "${profile?.allTimePoints ?: 0} pts",
                                    accent = LunarGold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { completionFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = LunarGold,
                                trackColor = Color(0xFF232E47)
                            )
                        }
                    }
                }
            }

            // Player Summary Stats Card
            item {
                CelestialCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PlayerAvatar(
                            displayName = profile?.displayName ?: "P",
                            photoUrl = profile?.photoUrl,
                            avatarIcon = profile?.avatarIcon,
                            avatarPhotoBase64 = profile?.avatarPhotoBase64,
                            size = 50.dp,
                            borderColor = LunarGold.copy(alpha = 0.6f)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName?.ifBlank { s.homeDefaultPlayer } ?: s.homeDefaultPlayer,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.trophiesStatsLine(
                                    profile?.totalCaptures ?: 0L,
                                    profile?.firstPlaces ?: 0L,
                                    profile?.bestStreak ?: 0L
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if ((profile?.bestRank ?: 0L) > 0L) {
                                Text(
                                    text = s.trophiesBestRank(profile?.bestRank ?: 0L),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NebulaCyan
                                )
                            }
                        }
                    }
                }
            }

            // Filter Row (All / Unlocked / Locked)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        TrophyFilter.ALL to "${s.trophiesFilterAll} ($totalCount)",
                        TrophyFilter.UNLOCKED to "${s.trophiesFilterUnlocked} ($unlockedCount)",
                        TrophyFilter.LOCKED to "${s.trophiesFilterLocked} (${totalCount - unlockedCount})"
                    )
                    chips.forEach { (tab, label) ->
                        val active = filter == tab
                        FilterChip(
                            selected = active,
                            onClick = { filter = tab },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LunarGold,
                                selectedLabelColor = OnLunarGold
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("trophies_filter_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            if (isAdmin || PremsCatalog.ADMIN_TROPHY_ID in unlockedSet) {
                item {
                    val adminTrophy = PremsCatalog.adminTrophy
                    val isAdminTrophyUnlocked = adminTrophy.id in unlockedSet
                    val (locTitle, locDesc) = PremsCatalog.localizedTrophy(adminTrophy, s.language)
                    val bonusBadge = when (s.language) {
                        com.example.ui.i18n.AppLanguage.FR -> "HORS 200"
                        com.example.ui.i18n.AppLanguage.EN -> "BONUS"
                        com.example.ui.i18n.AppLanguage.FI -> "BONUS"
                    }
                    CelestialCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trophy_card_${adminTrophy.id}"),
                        highlighted = true,
                        onClick = { selectedTrophy = adminTrophy }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(LunarGold.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = trophyIconForKey(adminTrophy.iconKey),
                                    contentDescription = locTitle,
                                    tint = LunarGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = locTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LunarGold,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = LunarGold.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = bonusBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LunarGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (isAdminTrophyUnlocked) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = SuccessMint.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "OK",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SuccessMint,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = locDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Trophy List
            items(filteredTrophies, key = { it.id }) { trophy ->
                val isUnlocked = trophy.id in unlockedSet
                val progress = PremsCatalog.progressForTrophy(trophy, profile)
                val accent = trophyTierColor(trophy.tier)
                val (locTitle, locDesc) = PremsCatalog.localizedTrophy(trophy, s.language)
                CelestialCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isUnlocked) 1f else 0.78f)
                        .testTag("trophy_card_${trophy.id}"),
                    highlighted = isUnlocked,
                    onClick = { selectedTrophy = trophy }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isUnlocked) accent.copy(alpha = 0.2f) else TwilightOutlineSubtle
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) trophyIconForKey(trophy.iconKey) else Icons.Rounded.Lock,
                                contentDescription = locTitle,
                                tint = if (isUnlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = locTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = (if (isUnlocked) SuccessMint else TwilightOutlineSubtle).copy(alpha = if (isUnlocked) 0.16f else 1f)
                                ) {
                                    Text(
                                        text = if (isUnlocked) "OK" else trophy.tier.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUnlocked) SuccessMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = locDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!isUnlocked && progress > 0f) {
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = accent,
                                    trackColor = TwilightOutlineSubtle
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    selectedTrophy?.let { trophy ->
        val isUnlocked = trophy.id in unlockedSet
        val accent = trophyTierColor(trophy.tier)
        val (locTitle, locDesc) = PremsCatalog.localizedTrophy(trophy, s.language)
        AlertDialog(
            onDismissRequest = { selectedTrophy = null },
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = trophyIconForKey(trophy.iconKey),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = { Text(locTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(locDesc)
                    Text(
                        text = if (isUnlocked) {
                            s.trophiesStatusUnlocked
                        } else {
                            s.trophiesStatusLocked((PremsCatalog.progressForTrophy(trophy, profile) * 100).toInt())
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUnlocked) SuccessMint else LunarGold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTrophy = null }) {
                    Text(s.close)
                }
            }
        )
    }
}
