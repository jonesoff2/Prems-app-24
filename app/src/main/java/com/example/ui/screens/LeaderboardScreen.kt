package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CountryCatalog
import com.example.data.LeaderboardPeriod
import com.example.data.MoonCapture
import com.example.data.PeriodArchiveSummary
import com.example.data.PremsCatalog
import com.example.data.RankedEntry
import com.example.data.SpotifyTrackInfo
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.ArchivePeriodNavigatorBar
import com.example.ui.components.ArchivePeriodPickerDialog
import com.example.ui.components.ArchiveRecapRowCard
import com.example.ui.components.CelestialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PeriodChampionHeroCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RankBadge
import com.example.ui.components.SpotifyNowPlayingChip
import com.example.ui.components.StatusPill
import com.example.ui.components.cardThemeAccentForKey
import com.example.ui.components.trophyIconForKey
import com.example.ui.components.trophyTierColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LunarGold
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.MedalBronze
import com.example.ui.theme.MedalGold
import com.example.ui.theme.MedalSilver
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface

@Composable
fun LeaderboardScreen(
    selectedPeriod: LeaderboardPeriod,
    entriesState: UiState<List<RankedEntry>>,
    allTimeEntriesState: UiState<List<RankedEntry>> = UiState.Loading,
    allProfiles: List<UserProfile>,
    dayCaptures: List<MoonCapture>,
    bannedUserIds: Set<String>,
    todayDateKey: String,
    currentMonthKey: String,
    currentYearKey: String,
    selectedMonthKey: String = currentMonthKey,
    selectedYearKey: String = currentYearKey,
    monthlyArchives: List<PeriodArchiveSummary> = emptyList(),
    yearlyArchives: List<PeriodArchiveSummary> = emptyList(),
    onSelectPeriod: (LeaderboardPeriod) -> Unit,
    onSelectMonth: (String) -> Unit = {},
    onSelectYear: (String) -> Unit = {},
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    onOpenPlayerCard: (UserProfile) -> Unit,
    onOpenWorldMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }
    val activeCountriesCount = remember(dayCaptures, bannedUserIds, s.language) {
        CountryCatalog.buildCountryStats(
            captures = dayCaptures.filter { it.userId !in bannedUserIds },
            locale = s.language.toLocale()
        ).size
    }
    var searchQuery by remember { mutableStateOf("") }
    val trimmedQuery = searchQuery.trim()
    val searchResults = remember(trimmedQuery, allProfiles) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            val nowMs = System.currentTimeMillis()
            allProfiles
                .filter { !it.isCurrentlyBanned(nowMs) && it.displayName.contains(trimmedQuery, ignoreCase = true) }
                .sortedWith(
                    compareByDescending<UserProfile> { it.displayName.equals(trimmedQuery, ignoreCase = true) }
                        .thenByDescending { it.displayName.startsWith(trimmedQuery, ignoreCase = true) }
                        .thenByDescending { it.allTimePoints }
                )
        }
    }

    val isSelectedMonthCompleted = selectedMonthKey < currentMonthKey
    val isSelectedYearCompleted = selectedYearKey < currentYearKey
    val periodLabel = when (selectedPeriod) {
        LeaderboardPeriod.DAY -> PremsCatalog.formatFriendlyDate(todayDateKey, s.language)
        LeaderboardPeriod.MONTH -> PremsCatalog.formatMonthLabel(selectedMonthKey, s.language)
        LeaderboardPeriod.YEAR -> "${s.lbSeasonPrefix} $selectedYearKey"
        LeaderboardPeriod.ALL_TIME -> s.lbAllTimeLabel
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
                Column {
                    Text(
                        text = s.lbTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$periodLabel • ${s.lbSubtitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive Live Country Heatmap Trigger Card
            item {
                CelestialCard(
                    onClick = onOpenWorldMap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lb_open_world_map")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(NebulaCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = NebulaCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = s.worldMapButtonLabel(activeCountriesCount),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.worldMapSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NebulaCyan.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Heatmap",
                                style = MaterialTheme.typography.labelSmall,
                                color = NebulaCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Player Search by Pseudo -> opens FULL PlayerCardSheet
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { if (it.length <= 60) searchQuery = it },
                    placeholder = { Text(s.lbSearchPlaceholder) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = s.close)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_player_search_input")
                )
            }

            if (trimmedQuery.isNotEmpty()) {
                item {
                    Text(
                        text = s.lbSearchResultsHeader(searchResults.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = LunarGold
                    )
                }
                if (searchResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Search,
                            title = s.lbSearchNoResult,
                            subtitle = s.lbSearchPlaceholder
                        )
                    }
                } else {
                    items(searchResults, key = { "search_${it.userId}" }) { profile ->
                        PlayerSearchResultCard(
                            profile = profile,
                            onClick = { onOpenPlayerCard(profile) }
                        )
                    }
                }
            } else {

            // Segmented Period Selector (Day / Month / Year / All-time)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, TwilightOutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            LeaderboardPeriod.DAY to s.lbPeriodDay,
                            LeaderboardPeriod.MONTH to s.lbPeriodMonth,
                            LeaderboardPeriod.YEAR to s.lbPeriodYear,
                            LeaderboardPeriod.ALL_TIME to s.lbPeriodAll
                        )
                        tabs.forEach { (period, label) ->
                            val selected = selectedPeriod == period
                            Surface(
                                onClick = { onSelectPeriod(period) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) LunarGold else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lb_tab_${period.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) OnLunarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            fun openEntryProfile(entry: RankedEntry) {
                val profile = allProfiles.firstOrNull { it.userId == entry.userId }
                    ?: UserProfile(
                        userId = entry.userId,
                        displayName = entry.displayName,
                        photoUrl = entry.photoUrl,
                        avatarIcon = entry.avatarIcon,
                        avatarPhotoBase64 = entry.avatarPhotoBase64
                    )
                onOpenPlayerCard(profile)
            }

            if (selectedPeriod == LeaderboardPeriod.DAY) {
                item {
                    LeaderboardSectionHeader(
                        title = s.lbDailySectionTitle,
                        badge = PremsCatalog.formatFriendlyDate(todayDateKey, s.language),
                        accent = LunarGold,
                        tag = "lb_daily_section_header"
                    )
                }
            }

            if (selectedPeriod == LeaderboardPeriod.MONTH) {
                item {
                    ArchivePeriodNavigatorBar(
                        label = PremsCatalog.formatMonthLabel(selectedMonthKey, s.language),
                        isCompleted = isSelectedMonthCompleted,
                        canGoNext = selectedMonthKey < currentMonthKey,
                        onPrevious = { onSelectMonth(PremsCatalog.shiftMonthKey(selectedMonthKey, -1)) },
                        onNext = {
                            val next = PremsCatalog.shiftMonthKey(selectedMonthKey, 1)
                            onSelectMonth(if (next > currentMonthKey) currentMonthKey else next)
                        },
                        onOpenPicker = { showMonthPicker = true },
                        onResetToCurrent = { onSelectMonth(currentMonthKey) },
                        resetLabel = s.lbArchiveBackToCurrentMonth
                    )
                }
                if (isSelectedMonthCompleted && entriesState is UiState.Success) {
                    item {
                        PeriodChampionHeroCard(
                            periodKey = selectedMonthKey,
                            isYearly = false,
                            winner = entriesState.data.firstOrNull(),
                            onOpenWinner = ::openEntryProfile
                        )
                    }
                }
            }

            if (selectedPeriod == LeaderboardPeriod.YEAR) {
                item {
                    ArchivePeriodNavigatorBar(
                        label = "${s.lbSeasonPrefix} $selectedYearKey",
                        isCompleted = isSelectedYearCompleted,
                        canGoNext = selectedYearKey < currentYearKey,
                        onPrevious = { onSelectYear(PremsCatalog.shiftYearKey(selectedYearKey, -1)) },
                        onNext = {
                            val next = PremsCatalog.shiftYearKey(selectedYearKey, 1)
                            onSelectYear(if (next > currentYearKey) currentYearKey else next)
                        },
                        onOpenPicker = { showYearPicker = true },
                        onResetToCurrent = { onSelectYear(currentYearKey) },
                        resetLabel = s.lbArchiveBackToCurrentYear
                    )
                }
                if (isSelectedYearCompleted && entriesState is UiState.Success) {
                    item {
                        PeriodChampionHeroCard(
                            periodKey = selectedYearKey,
                            isYearly = true,
                            winner = entriesState.data.firstOrNull(),
                            onOpenWinner = ::openEntryProfile
                        )
                    }
                }
            }

            when (entriesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = LunarGold)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.EmojiEvents,
                            title = s.lbLoadErrorTitle,
                            subtitle = entriesState.message
                        )
                    }
                }

                is UiState.Success -> {
                    val entries = entriesState.data
                    val showAllTimeSub = selectedPeriod != LeaderboardPeriod.ALL_TIME
                    if (entries.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.EmojiEvents,
                                title = s.lbUnrankedEmptyTitle,
                                subtitle = s.lbUnrankedEmptySub
                            )
                        }
                    } else {
                        item {
                            PodiumRow(
                                entries = entries.take(3),
                                showAllTimeSub = showAllTimeSub,
                                onSelectSpotifyTrack = onSelectSpotifyTrack,
                                onOpenEntry = ::openEntryProfile
                            )
                        }

                        val rest = entries.drop(3)
                        if (rest.isNotEmpty()) {
                            items(rest, key = { "period_${selectedPeriod.name}_${it.userId}" }) { entry ->
                                RankedRowCard(
                                    entry = entry,
                                    showAllTimeSub = showAllTimeSub,
                                    onSelectSpotifyTrack = onSelectSpotifyTrack,
                                    onOpenEntry = { openEntryProfile(entry) }
                                )
                            }
                        }
                    }
                }
            }

            // On the daily leaderboard view, also show the full All-Time Points ranking right below
            if (selectedPeriod == LeaderboardPeriod.DAY) {
                item {
                    Spacer(Modifier.height(4.dp))
                    LeaderboardSectionHeader(
                        title = s.lbAllTimeSectionTitle,
                        badge = s.lbAllTimeLabel,
                        accent = NebulaCyan,
                        tag = "lb_alltime_section_header"
                    )
                }
                when (allTimeEntriesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = NebulaCyan)
                            }
                        }
                    }

                    is UiState.Error -> {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.EmojiEvents,
                                title = s.lbLoadErrorTitle,
                                subtitle = allTimeEntriesState.message
                            )
                        }
                    }

                    is UiState.Success -> {
                        val allEntries = allTimeEntriesState.data
                        if (allEntries.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.EmojiEvents,
                                    title = s.lbUnrankedEmptyTitle,
                                    subtitle = s.lbUnrankedEmptySub
                                )
                            }
                        } else {
                            item {
                                PodiumRow(
                                    entries = allEntries.take(3),
                                    showAllTimeSub = false,
                                    onSelectSpotifyTrack = onSelectSpotifyTrack,
                                    onOpenEntry = ::openEntryProfile
                                )
                            }

                            val allRest = allEntries.drop(3)
                            if (allRest.isNotEmpty()) {
                                items(allRest, key = { "alltime_${it.userId}" }) { entry ->
                                    RankedRowCard(
                                        entry = entry,
                                        showAllTimeSub = false,
                                        onSelectSpotifyTrack = onSelectSpotifyTrack,
                                        onOpenEntry = { openEntryProfile(entry) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Past completed months recap section
            if (selectedPeriod == LeaderboardPeriod.MONTH) {
                val pastMonths = monthlyArchives.filter { it.isCompleted }
                item {
                    Spacer(Modifier.height(6.dp))
                    LeaderboardSectionHeader(
                        title = s.lbArchiveMonthlyRecapTitle,
                        badge = "${pastMonths.size}",
                        accent = LunarGold,
                        tag = "lb_monthly_recap_header"
                    )
                }
                if (pastMonths.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.WorkspacePremium,
                            title = s.lbArchiveNoWinner,
                            subtitle = s.lbArchiveNoPastMonths
                        )
                    }
                } else {
                    items(pastMonths, key = { "recap_m_${it.periodKey}" }) { summary ->
                        ArchiveRecapRowCard(
                            summary = summary,
                            isSelected = summary.periodKey == selectedMonthKey,
                            onSelect = { onSelectMonth(summary.periodKey) }
                        )
                    }
                }
            }

            // Past completed years recap section
            if (selectedPeriod == LeaderboardPeriod.YEAR) {
                val pastYears = yearlyArchives.filter { it.isCompleted }
                item {
                    Spacer(Modifier.height(6.dp))
                    LeaderboardSectionHeader(
                        title = s.lbArchiveYearlyRecapTitle,
                        badge = "${pastYears.size}",
                        accent = LunarGold,
                        tag = "lb_yearly_recap_header"
                    )
                }
                if (pastYears.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.WorkspacePremium,
                            title = s.lbArchiveNoWinner,
                            subtitle = s.lbArchiveNoPastYears
                        )
                    }
                } else {
                    items(pastYears, key = { "recap_y_${it.periodKey}" }) { summary ->
                        ArchiveRecapRowCard(
                            summary = summary,
                            isSelected = summary.periodKey == selectedYearKey,
                            onSelect = { onSelectYear(summary.periodKey) }
                        )
                    }
                }
            }

            // Hall of Fame recap on All-Time view
            if (selectedPeriod == LeaderboardPeriod.ALL_TIME) {
                val hallItems = (yearlyArchives.filter { it.isCompleted } + monthlyArchives.filter { it.isCompleted }.take(6))
                if (hallItems.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        LeaderboardSectionHeader(
                            title = s.lbArchiveHallOfFameTitle,
                            badge = "${hallItems.size}",
                            accent = LunarGold,
                            tag = "lb_hall_of_fame_header"
                        )
                    }
                    items(hallItems, key = { "hof_${it.isYearly}_${it.periodKey}" }) { summary ->
                        ArchiveRecapRowCard(
                            summary = summary,
                            isSelected = false,
                            onSelect = {
                                if (summary.isYearly) {
                                    onSelectYear(summary.periodKey)
                                    onSelectPeriod(LeaderboardPeriod.YEAR)
                                } else {
                                    onSelectMonth(summary.periodKey)
                                    onSelectPeriod(LeaderboardPeriod.MONTH)
                                }
                            }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    if (showMonthPicker) {
        val monthPickerOptions = monthlyArchives.ifEmpty {
            listOf(
                PeriodArchiveSummary(
                    periodKey = currentMonthKey,
                    isYearly = false,
                    isCompleted = false,
                    winner = null,
                    participantsCount = 0
                )
            )
        }
        ArchivePeriodPickerDialog(
            title = s.lbArchivePickerTitleMonth,
            summaries = monthPickerOptions,
            selectedKey = selectedMonthKey,
            onSelect = { onSelectMonth(it) },
            onDismiss = { showMonthPicker = false }
        )
    }

    if (showYearPicker) {
        val yearPickerOptions = yearlyArchives.ifEmpty {
            listOf(
                PeriodArchiveSummary(
                    periodKey = currentYearKey,
                    isYearly = true,
                    isCompleted = false,
                    winner = null,
                    participantsCount = 0
                )
            )
        }
        ArchivePeriodPickerDialog(
            title = s.lbArchivePickerTitleYear,
            summaries = yearPickerOptions,
            selectedKey = selectedYearKey,
            onSelect = { onSelectYear(it) },
            onDismiss = { showYearPicker = false }
        )
    }
}

@Composable
private fun LeaderboardSectionHeader(
    title: String,
    badge: String,
    accent: Color,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        StatusPill(text = badge, accent = accent)
    }
}

@Composable
private fun PlayerSearchResultCard(
    profile: UserProfile,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val accent = cardThemeAccentForKey(profile.resolvedCardThemeSpec().key)
    val featuredTrophy = remember(profile.featuredTrophyId) {
        PremsCatalog.trophyById(profile.featuredTrophyId?.takeIf { it.isNotBlank() })
    }
    val trackInfo = profile.spotifyTrackInfo()

    CelestialCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("player_search_result_${profile.userId}"),
        onClick = onClick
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
                avatarIcon = profile.avatarIcon,
                avatarPhotoBase64 = profile.avatarPhotoBase64,
                size = 46.dp,
                borderColor = accent,
                isListeningOnSpotify = trackInfo != null
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = profile.displayName.ifBlank { s.homeDefaultPlayer },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${profile.allTimePoints} pts • ${profile.unlockedTrophies.size}/${PremsCatalog.trophies.size} ${s.trophiesUnlocked}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (featuredTrophy != null) {
                    val (tTitle, _) = PremsCatalog.localizedTrophy(featuredTrophy, s.language)
                    val tColor = trophyTierColor(featuredTrophy.tier)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = trophyIconForKey(featuredTrophy.iconKey),
                            contentDescription = null,
                            tint = tColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = tTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = tColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
            ) {
                Text(
                    text = s.lbSearchTapForCard,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun PodiumRow(
    entries: List<RankedEntry>,
    showAllTimeSub: Boolean,
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    onOpenEntry: (RankedEntry) -> Unit
) {
    val first = entries.getOrNull(0)
    val second = entries.getOrNull(1)
    val third = entries.getOrNull(2)

    CelestialCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            PodiumSlot(
                entry = second,
                rank = 2,
                medalColor = MedalSilver,
                pedestalHeight = 68.dp,
                showAllTimeSub = showAllTimeSub,
                onSelectSpotifyTrack = onSelectSpotifyTrack,
                onOpenEntry = onOpenEntry,
                modifier = Modifier.weight(1f)
            )
            PodiumSlot(
                entry = first,
                rank = 1,
                medalColor = MedalGold,
                pedestalHeight = 96.dp,
                showAllTimeSub = showAllTimeSub,
                onSelectSpotifyTrack = onSelectSpotifyTrack,
                onOpenEntry = onOpenEntry,
                modifier = Modifier.weight(1.15f)
            )
            PodiumSlot(
                entry = third,
                rank = 3,
                medalColor = MedalBronze,
                pedestalHeight = 52.dp,
                showAllTimeSub = showAllTimeSub,
                onSelectSpotifyTrack = onSelectSpotifyTrack,
                onOpenEntry = onOpenEntry,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PodiumSlot(
    entry: RankedEntry?,
    rank: Int,
    medalColor: Color,
    pedestalHeight: androidx.compose.ui.unit.Dp,
    showAllTimeSub: Boolean,
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    onOpenEntry: (RankedEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    Column(
        modifier = if (entry != null) {
            modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenEntry(entry) }
                .testTag("lb_podium_slot_$rank")
        } else {
            modifier
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (entry != null) {
            if (rank == 1) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = s.lbPremsBadge,
                    tint = MedalGold,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.height(4.dp))
            }
            val trackInfo = entry.spotifyTrackInfo
            Box(
                modifier = if (trackInfo != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectSpotifyTrack(trackInfo) }
                } else {
                    Modifier
                }
            ) {
                PlayerAvatar(
                    displayName = entry.displayName,
                    photoUrl = entry.photoUrl,
                    avatarIcon = entry.avatarIcon,
                    avatarPhotoBase64 = entry.avatarPhotoBase64,
                    size = if (rank == 1) 60.dp else 48.dp,
                    borderColor = medalColor,
                    isListeningOnSpotify = trackInfo != null
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = entry.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${entry.points} pts",
                style = MaterialTheme.typography.labelMedium,
                color = medalColor,
                fontWeight = FontWeight.Bold
            )
            if (showAllTimeSub) {
                Text(
                    text = s.lbTotalPointsRankLabel(entry.allTimePoints, entry.allTimeRank),
                    style = MaterialTheme.typography.labelSmall,
                    color = NebulaCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trackInfo != null) {
                Spacer(Modifier.height(4.dp))
                SpotifyNowPlayingChip(
                    trackText = trackInfo.displayLabel,
                    trackUrl = trackInfo.trackUrl,
                    onClick = { onSelectSpotifyTrack(trackInfo) }
                )
            }
        } else {
            Text(
                text = "—",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(medalColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (rank == 1) s.lbPremsBadge else "#$rank",
                style = if (rank == 1) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = medalColor
            )
        }
    }
}

@Composable
private fun RankedRowCard(
    entry: RankedEntry,
    showAllTimeSub: Boolean,
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    onOpenEntry: () -> Unit
) {
    val s = LocalAppStrings.current
    val trackInfo = entry.spotifyTrackInfo
    CelestialCard(
        onClick = onOpenEntry,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lb_ranked_row_${entry.userId}"),
        highlighted = entry.isCurrentUser
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RankBadge(rank = entry.rank)
            Box(
                modifier = if (trackInfo != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectSpotifyTrack(trackInfo) }
                } else {
                    Modifier
                }
            ) {
                PlayerAvatar(
                    displayName = entry.displayName,
                    photoUrl = entry.photoUrl,
                    avatarIcon = entry.avatarIcon,
                    avatarPhotoBase64 = entry.avatarPhotoBase64,
                    size = 42.dp,
                    borderColor = if (entry.isCurrentUser) LunarGold else TwilightOutlineSubtle,
                    isListeningOnSpotify = trackInfo != null
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.isCurrentUser) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LunarGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = s.lbYouBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = LunarGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (trackInfo != null) {
                    Spacer(Modifier.height(4.dp))
                    SpotifyNowPlayingChip(
                        trackText = trackInfo.displayLabel,
                        trackUrl = trackInfo.trackUrl,
                        onClick = { onSelectSpotifyTrack(trackInfo) }
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.points} pts",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (entry.isCurrentUser) LunarGold else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                if (showAllTimeSub) {
                    Text(
                        text = s.lbTotalPointsRankLabel(entry.allTimePoints, entry.allTimeRank),
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaCyan,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
