package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PeriodArchiveSummary
import com.example.data.PremsCatalog
import com.example.data.RankedEntry
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CardGoldTint
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MedalGold
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TwilightOutline
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.TwilightSurfaceHigh

@Composable
fun ArchivePeriodNavigatorBar(
    label: String,
    isCompleted: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenPicker: () -> Unit,
    onResetToCurrent: () -> Unit,
    resetLabel: String,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val badgeColor = if (isCompleted) LunarGold else NebulaCyan
    val badgeText = if (isCompleted) s.lbArchiveClosedBadge else s.lbArchiveLiveBadge

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = TwilightSurface,
            border = BorderStroke(1.dp, if (isCompleted) LunarGold.copy(alpha = 0.45f) else TwilightOutlineSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("lb_archive_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = s.lbArchivePrevCd,
                        tint = TextPrimary
                    )
                }

                Surface(
                    onClick = onOpenPicker,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lb_archive_picker_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = s.lbArchiveChoosePeriodCd,
                            tint = badgeColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    enabled = canGoNext,
                    modifier = Modifier.testTag("lb_archive_next_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = s.lbArchiveNextCd,
                        tint = if (canGoNext) TextPrimary else TextSecondary.copy(alpha = 0.35f)
                    )
                }
            }
        }

        if (isCompleted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onResetToCurrent,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("lb_archive_back_current_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = NebulaCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = resetLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = NebulaCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun PeriodChampionHeroCard(
    periodKey: String,
    isYearly: Boolean,
    winner: RankedEntry?,
    onOpenWinner: (RankedEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val title = if (isYearly) {
        PremsCatalog.formatPremsOfYearTitle(periodKey, s.language)
    } else {
        PremsCatalog.formatPremsOfMonthTitle(periodKey, s.language)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, MedalGold.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (winner != null) {
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenWinner(winner) }
                } else {
                    Modifier
                }
            )
            .testTag("lb_archive_champion_card_$periodKey")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            CardGoldTint,
                            TwilightSurface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = MedalGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LunarGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    StatusPill(text = s.lbArchiveClosedBadge, accent = MedalGold)
                }

                if (winner != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerAvatar(
                            displayName = winner.displayName,
                            photoUrl = winner.photoUrl,
                            avatarIcon = winner.avatarIcon,
                            avatarPhotoBase64 = winner.avatarPhotoBase64,
                            size = 54.dp,
                            borderColor = MedalGold,
                            isListeningOnSpotify = winner.spotifyTrackInfo != null
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = winner.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.lbArchiveWinnerStats(
                                    winner.points,
                                    winner.firstPlaces,
                                    winner.capturesCount
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = LunarGold.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MedalGold,
                            modifier = Modifier
                        ) {
                            Text(
                                text = s.lbPremsBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnLunarGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = s.lbArchiveNoWinner,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ArchiveRecapRowCard(
    summary: PeriodArchiveSummary,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val title = if (summary.isYearly) {
        PremsCatalog.formatPremsOfYearTitle(summary.periodKey, s.language)
    } else {
        PremsCatalog.formatPremsOfMonthTitle(summary.periodKey, s.language)
    }
    val periodLabel = if (summary.isYearly) {
        "${s.lbSeasonPrefix} ${summary.periodKey}"
    } else {
        PremsCatalog.formatMonthLabel(summary.periodKey, s.language)
    }
    val winner = summary.winner

    CelestialCard(
        onClick = onSelect,
        highlighted = isSelected,
        modifier = modifier
            .fillMaxWidth()
            .testTag("lb_archive_recap_${if (summary.isYearly) "year" else "month"}_${summary.periodKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (winner != null) {
                PlayerAvatar(
                    displayName = winner.displayName,
                    photoUrl = winner.photoUrl,
                    avatarIcon = winner.avatarIcon,
                    avatarPhotoBase64 = winner.avatarPhotoBase64,
                    size = 44.dp,
                    borderColor = if (summary.isCompleted) MedalGold else NebulaCyan,
                    isListeningOnSpotify = winner.spotifyTrackInfo != null
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(TwilightSurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (summary.isCompleted) title else periodLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.isCompleted) LunarGold else NebulaCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (winner != null) {
                    Text(
                        text = winner.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = s.lbArchiveWinnerStats(
                            winner.points,
                            winner.firstPlaces,
                            winner.capturesCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = s.lbArchiveNoWinner,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) LunarGold else TwilightSurfaceHigh,
                border = if (isSelected) null else BorderStroke(1.dp, TwilightOutline)
            ) {
                Text(
                    text = s.lbArchiveViewRanking,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) OnLunarGold else TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun ArchivePeriodPickerDialog(
    title: String,
    summaries: List<PeriodArchiveSummary>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 460.dp)
                .heightIn(max = 540.dp),
            shape = RoundedCornerShape(24.dp),
            color = MidnightDeep,
            border = BorderStroke(1.dp, TwilightOutline)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = LunarGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("lb_archive_picker_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.close,
                            tint = TextSecondary
                        )
                    }
                }
                HorizontalDivider(color = TwilightOutlineSubtle)

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(summaries, key = { "${it.isYearly}_${it.periodKey}" }) { summary ->
                        val isSelected = summary.periodKey == selectedKey
                        val periodLabel = if (summary.isYearly) {
                            "${s.lbSeasonPrefix} ${summary.periodKey}"
                        } else {
                            PremsCatalog.formatMonthLabel(summary.periodKey, s.language)
                        }
                        val winner = summary.winner
                        val badgeColor = if (summary.isCompleted) LunarGold else NebulaCyan
                        val badgeText = if (summary.isCompleted) s.lbArchiveClosedBadge else s.lbArchiveLiveBadge

                        Surface(
                            onClick = {
                                onSelect(summary.periodKey)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) CardGoldTint else TwilightSurface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) LunarGold else TwilightOutlineSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lb_archive_option_${summary.periodKey}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (winner != null) {
                                    PlayerAvatar(
                                        displayName = winner.displayName,
                                        photoUrl = winner.photoUrl,
                                        avatarIcon = winner.avatarIcon,
                                        avatarPhotoBase64 = winner.avatarPhotoBase64,
                                        size = 38.dp,
                                        borderColor = badgeColor
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(TwilightSurfaceHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = periodLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        StatusPill(text = badgeText, accent = badgeColor)
                                    }
                                    Text(
                                        text = if (winner != null) {
                                            "${s.lbPremsBadge} : ${winner.displayName} (${winner.points} pts)"
                                        } else {
                                            s.lbArchiveNoWinner
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (winner != null && summary.isCompleted) LunarGold else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = LunarGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
