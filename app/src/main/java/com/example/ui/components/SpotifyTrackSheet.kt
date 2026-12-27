package com.example.ui.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SpotifyTrackInfo
import com.example.spotify.SpotifyService
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyTrackSheet(
    track: SpotifyTrackInfo,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var resolvedPreviewUrl by remember(track.displayLabel, track.previewUrl) {
        mutableStateOf(track.previewUrl)
    }
    var isResolvingPreview by remember(track.displayLabel) { mutableStateOf(false) }
    var previewChecked by remember(track.displayLabel) { mutableStateOf(track.previewUrl != null) }

    var isBufferingAudio by remember { mutableStateOf(false) }
    var isPlayingAudio by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopAudio() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        isBufferingAudio = false
        isPlayingAudio = false
        playbackProgress = 0f
    }

    DisposableEffect(track.displayLabel) {
        onDispose {
            stopAudio()
        }
    }

    LaunchedEffect(track.displayLabel) {
        if (resolvedPreviewUrl == null && !previewChecked) {
            isResolvingPreview = true
            resolvedPreviewUrl = SpotifyService.resolvePreviewUrl(
                trackTitle = track.trackTitle,
                artistName = track.artistName,
                existingPreviewUrl = track.previewUrl
            )
            isResolvingPreview = false
            previewChecked = true
        }
    }

    LaunchedEffect(isPlayingAudio) {
        while (isPlayingAudio) {
            val mp = mediaPlayer
            if (mp != null && mp.isPlaying && mp.duration > 0) {
                playbackProgress = (mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f)
            }
            delay(200L)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            stopAudio()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = TwilightSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val headerAccent = if (track.isFavoriteTrack) LunarGold else SpotifyGreen
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = headerAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, headerAccent.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = if (track.isFavoriteTrack) Icons.Rounded.MusicNote else Icons.Rounded.GraphicEq,
                        contentDescription = if (track.isFavoriteTrack) s.profileFavMusicLabel else "Spotify",
                        tint = headerAccent,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (track.isFavoriteTrack) {
                            s.spotifyFavTrackSubtitle(track.listenerName)
                        } else {
                            s.spotifyTrackListenerSubtitle(track.listenerName)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = headerAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.trackTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (track.artistName.isNotBlank()) {
                        Text(
                            text = track.artistName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 30-second audio preview playback card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, TwilightOutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val previewUrl = resolvedPreviewUrl
                    Button(
                        onClick = {
                            if (isPlayingAudio || isBufferingAudio) {
                                stopAudio()
                            } else {
                                scope.launch {
                                    val urlToPlay = resolvedPreviewUrl ?: run {
                                        isResolvingPreview = true
                                        val fetched = SpotifyService.resolvePreviewUrl(
                                            trackTitle = track.trackTitle,
                                            artistName = track.artistName,
                                            existingPreviewUrl = null
                                        )
                                        isResolvingPreview = false
                                        previewChecked = true
                                        resolvedPreviewUrl = fetched
                                        fetched
                                    }
                                    if (urlToPlay == null) return@launch
                                    stopAudio()
                                    isBufferingAudio = true
                                    try {
                                        val player = MediaPlayer().apply {
                                            setAudioAttributes(
                                                AudioAttributes.Builder()
                                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                                    .build()
                                            )
                                            setDataSource(urlToPlay)
                                            setOnPreparedListener { mp ->
                                                isBufferingAudio = false
                                                isPlayingAudio = true
                                                mp.start()
                                            }
                                            setOnCompletionListener {
                                                stopAudio()
                                            }
                                            setOnErrorListener { _, _, _ ->
                                                stopAudio()
                                                true
                                            }
                                            prepareAsync()
                                        }
                                        mediaPlayer = player
                                    } catch (_: Exception) {
                                        stopAudio()
                                    }
                                }
                            }
                        },
                        enabled = !isResolvingPreview && (previewUrl != null || !previewChecked),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlayingAudio) ErrorCoral else SpotifyGreen,
                            contentColor = if (isPlayingAudio) Color.White else Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("spotify_preview_play_button")
                    ) {
                        if (isResolvingPreview || isBufferingAudio) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPlayingAudio) s.spotifyPreviewPauseBtn else s.spotifyPreviewPlayBtn,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isPlayingAudio) {
                        LinearProgressIndicator(
                            progress = { playbackProgress },
                            color = SpotifyGreen,
                            trackColor = TwilightOutlineSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    } else if (previewChecked && previewUrl == null) {
                        Text(
                            text = s.spotifyPreviewUnavailable,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!track.trackUrl.isNullOrBlank()) {
                OutlinedButton(
                    onClick = { SpotifyService.openTrackInSpotify(context, track.trackUrl) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SpotifyGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("spotify_open_in_app_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.spotifyOpenInAppBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
