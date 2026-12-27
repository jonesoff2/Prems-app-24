package com.example.spotify

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

private val Context.spotifyPrefs by preferencesDataStore(name = "prems_spotify_prefs")

data class SpotifyPlaybackState(
    val trackId: String? = null,
    val trackName: String? = null,
    val artistName: String? = null,
    val trackUrl: String? = null,
    val previewUrl: String? = null,
    val isPlaying: Boolean = false
)

data class SpotifyLinkSnapshot(
    val spotifyDisplayName: String,
    val playback: SpotifyPlaybackState
)

data class MusicSearchResult(
    val trackTitle: String,
    val artistName: String,
    val previewUrl: String? = null
)

object SpotifyService {
    const val REDIRECT_URI = "prems://spotify-callback"
    private const val SCOPES = "user-read-private user-read-currently-playing"
    private const val AUTH_ENDPOINT = "https://accounts.spotify.com/authorize"
    private const val TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token"
    private const val ME_ENDPOINT = "https://api.spotify.com/v1/me"
    private const val CURRENTLY_PLAYING_ENDPOINT = "https://api.spotify.com/v1/me/player/currently-playing"

    private val KEY_CODE_VERIFIER = stringPreferencesKey("pkce_verifier")
    private val KEY_STATE = stringPreferencesKey("oauth_state")
    private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
    private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    private val KEY_EXPIRES_AT_MS = longPreferencesKey("expires_at_ms")
    private val KEY_DISPLAY_NAME = stringPreferencesKey("spotify_display_name")

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private fun configuredClientId(): String {
        return try {
            BuildConfig.SPOTIFY_CLIENT_ID.trim()
        } catch (_: Exception) {
            ""
        }
    }

    fun isConfigured(): Boolean {
        val id = configuredClientId()
        return id.isNotEmpty() && id != "MY_SPOTIFY_CLIENT_ID"
    }

    fun isCallbackUri(uri: Uri?): Boolean {
        return uri != null && uri.scheme == "prems" && uri.host == "spotify-callback"
    }

    suspend fun startAuthorization(context: Context): Result<Intent> {
        val clientId = configuredClientId()
        if (clientId.isEmpty() || clientId == "MY_SPOTIFY_CLIENT_ID") {
            return Result.failure(IllegalStateException("SPOTIFY_NOT_CONFIGURED"))
        }

        val verifier = generateRandomUrlSafe(64)
        val state = generateRandomUrlSafe(24)
        val challenge = sha256Base64Url(verifier)

        context.spotifyPrefs.edit { prefs ->
            prefs[KEY_CODE_VERIFIER] = verifier
            prefs[KEY_STATE] = state
        }

        val authUri = Uri.parse(AUTH_ENDPOINT).buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("scope", SCOPES)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("state", state)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("show_dialog", "true")
            .build()

        return Result.success(
            Intent(Intent.ACTION_VIEW, authUri).apply {
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
        )
    }

    suspend fun handleCallbackUri(context: Context, uri: Uri): Result<SpotifyLinkSnapshot> = withContext(Dispatchers.IO) {
        withTimeout(30_000L) {
        try {
            val clientId = configuredClientId()
            if (clientId.isEmpty() || clientId == "MY_SPOTIFY_CLIENT_ID") {
                return@withTimeout Result.failure(IllegalStateException("SPOTIFY_NOT_CONFIGURED"))
            }

            val errorParam = uri.getQueryParameter("error")
            if (!errorParam.isNullOrBlank()) {
                return@withTimeout Result.failure(IllegalStateException("SPOTIFY_AUTH_DENIED: $errorParam"))
            }

            val code = uri.getQueryParameter("code")
            val returnedState = uri.getQueryParameter("state")
            if (code.isNullOrBlank()) {
                return@withTimeout Result.failure(IllegalStateException("SPOTIFY_MISSING_CODE"))
            }

            val prefs = context.spotifyPrefs.data.first()
            val expectedState = prefs[KEY_STATE]
            val verifier = prefs[KEY_CODE_VERIFIER]
            if (expectedState.isNullOrBlank() || returnedState != expectedState || verifier.isNullOrBlank()) {
                return@withTimeout Result.failure(IllegalStateException("SPOTIFY_INVALID_STATE"))
            }

            val body = FormBody.Builder()
                .add("client_id", clientId)
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", REDIRECT_URI)
                .add("code_verifier", verifier)
                .build()

            val tokenRequest = Request.Builder()
                .url(TOKEN_ENDPOINT)
                .post(body)
                .build()

            val tokenJson = httpClient.newCall(tokenRequest).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errDesc = try {
                        val json = JSONObject(raw)
                        json.optString("error_description").ifBlank { json.optString("error") }
                    } catch (_: Exception) {
                        ""
                    }
                    throw IllegalStateException(
                        if (errDesc.isNotBlank()) "Spotify: $errDesc" else "SPOTIFY_TOKEN_FAILED_${resp.code}"
                    )
                }
                JSONObject(raw)
            }

            val accessToken = tokenJson.getString("access_token")
            val refreshToken = tokenJson.optString("refresh_token", "")
            val expiresInSec = tokenJson.optLong("expires_in", 3600L)
            val expiresAtMs = System.currentTimeMillis() + (expiresInSec - 60L).coerceAtLeast(30L) * 1000L

            val displayName = fetchDisplayName(accessToken).ifBlank { "Spotify" }
            val playback = fetchCurrentlyPlaying(accessToken).getOrDefault(SpotifyPlaybackState())

            context.spotifyPrefs.edit { editPrefs ->
                editPrefs.remove(KEY_CODE_VERIFIER)
                editPrefs.remove(KEY_STATE)
                editPrefs[KEY_ACCESS_TOKEN] = accessToken
                if (refreshToken.isNotBlank()) {
                    editPrefs[KEY_REFRESH_TOKEN] = refreshToken
                }
                editPrefs[KEY_EXPIRES_AT_MS] = expiresAtMs
                editPrefs[KEY_DISPLAY_NAME] = displayName
            }

            Result.success(SpotifyLinkSnapshot(spotifyDisplayName = displayName, playback = playback))
        } catch (e: TimeoutCancellationException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        }
    }

    suspend fun hasLocalSession(context: Context): Boolean {
        val prefs = context.spotifyPrefs.data.first()
        return !prefs[KEY_ACCESS_TOKEN].isNullOrBlank() || !prefs[KEY_REFRESH_TOKEN].isNullOrBlank()
    }

    suspend fun refreshPlayback(context: Context): Result<SpotifyPlaybackState> = withContext(Dispatchers.IO) {
        try {
            val token = ensureValidAccessToken(context)
                ?: return@withContext Result.failure(IllegalStateException("SPOTIFY_NO_SESSION"))

            val firstTry = fetchCurrentlyPlaying(token)
            if (firstTry.isSuccess) return@withContext firstTry

            val err = firstTry.exceptionOrNull()
            if (err?.message == "SPOTIFY_HTTP_401") {
                val refreshed = refreshAccessToken(context)
                    ?: return@withContext Result.failure(IllegalStateException("SPOTIFY_SESSION_EXPIRED"))
                return@withContext fetchCurrentlyPlaying(refreshed)
            }
            firstTry
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resolvePreviewUrl(
        trackTitle: String,
        artistName: String,
        existingPreviewUrl: String?
    ): String? = withContext(Dispatchers.IO) {
        val direct = existingPreviewUrl?.trim()?.takeIf { it.startsWith("https://") }
        if (direct != null) return@withContext direct
        val query = "$trackTitle $artistName".trim()
        if (query.isEmpty()) return@withContext null
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&media=music&entity=song&limit=1"
            val req = Request.Builder().url(url).get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val raw = resp.body?.string().orEmpty()
                val results = JSONObject(raw).optJSONArray("results") ?: return@withContext null
                val first = results.optJSONObject(0) ?: return@withContext null
                val preview = first.optString("previewUrl", "").trim()
                preview.takeIf { it.startsWith("https://") }?.take(500)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun searchTracks(query: String): List<MusicSearchResult> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext emptyList()
        try {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&media=music&entity=song&limit=6"
            val req = Request.Builder().url(url).get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val raw = resp.body?.string().orEmpty()
                val results = JSONObject(raw).optJSONArray("results") ?: return@withContext emptyList()
                buildList {
                    for (i in 0 until results.length()) {
                        val obj = results.optJSONObject(i) ?: continue
                        val title = obj.optString("trackName", "").trim().take(120)
                        val artist = obj.optString("artistName", "").trim().take(120)
                        val preview = obj.optString("previewUrl", "").trim()
                            .takeIf { it.startsWith("https://") }
                            ?.take(500)
                        if (title.isNotEmpty()) {
                            add(
                                MusicSearchResult(
                                    trackTitle = title,
                                    artistName = artist,
                                    previewUrl = preview
                                )
                            )
                        }
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun extractTrackId(explicitId: String?, trackUrl: String?): String? {
        val direct = explicitId?.trim()?.takeIf { it.isNotEmpty() }
        if (direct != null) return direct
        val url = trackUrl?.trim().orEmpty()
        val marker = "/track/"
        val idx = url.indexOf(marker)
        if (idx < 0) return null
        val tail = url.substring(idx + marker.length).substringBefore('?').substringBefore('/').trim()
        return tail.takeIf { it.isNotEmpty() }?.take(64)
    }

    suspend fun clearSession(context: Context) {
        context.spotifyPrefs.edit { it.clear() }
    }

    fun openTrackInSpotify(context: Context, url: String?) {
        val clean = url?.trim().orEmpty()
        if (!clean.startsWith("https://open.spotify.com/")) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if no handler available
        }
    }

    private suspend fun ensureValidAccessToken(context: Context): String? {
        val prefs = context.spotifyPrefs.data.first()
        val token = prefs[KEY_ACCESS_TOKEN]
        val expiresAt = prefs[KEY_EXPIRES_AT_MS] ?: 0L
        if (!token.isNullOrBlank() && System.currentTimeMillis() < expiresAt) {
            return token
        }
        return refreshAccessToken(context)
    }

    private suspend fun refreshAccessToken(context: Context): String? {
        val clientId = configuredClientId()
        if (clientId.isEmpty() || clientId == "MY_SPOTIFY_CLIENT_ID") return null
        val prefs = context.spotifyPrefs.data.first()
        val refreshToken = prefs[KEY_REFRESH_TOKEN] ?: return null
        if (refreshToken.isBlank()) return null

        val body = FormBody.Builder()
            .add("client_id", clientId)
            .add("grant_type", "refresh_token")
            .add("refresh_token", refreshToken)
            .build()

        val req = Request.Builder()
            .url(TOKEN_ENDPOINT)
            .post(body)
            .build()

        return try {
            val json = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                JSONObject(resp.body?.string().orEmpty())
            }
            val newAccess = json.optString("access_token", "")
            if (newAccess.isBlank()) return null
            val newRefresh = json.optString("refresh_token", "")
            val expiresInSec = json.optLong("expires_in", 3600L)
            val expiresAtMs = System.currentTimeMillis() + (expiresInSec - 60L).coerceAtLeast(30L) * 1000L

            context.spotifyPrefs.edit { editPrefs ->
                editPrefs[KEY_ACCESS_TOKEN] = newAccess
                if (newRefresh.isNotBlank()) {
                    editPrefs[KEY_REFRESH_TOKEN] = newRefresh
                }
                editPrefs[KEY_EXPIRES_AT_MS] = expiresAtMs
            }
            newAccess
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchDisplayName(accessToken: String): String {
        val req = Request.Builder()
            .url(ME_ENDPOINT)
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()
        return try {
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return ""
                val json = JSONObject(resp.body?.string().orEmpty())
                json.optString("display_name", "").ifBlank { json.optString("id", "") }.take(80)
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun fetchCurrentlyPlaying(accessToken: String): Result<SpotifyPlaybackState> {
        val req = Request.Builder()
            .url(CURRENTLY_PLAYING_ENDPOINT)
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()
        return try {
            httpClient.newCall(req).execute().use { resp ->
                if (resp.code == 204) {
                    return Result.success(SpotifyPlaybackState(isPlaying = false))
                }
                if (resp.code == 401) {
                    return Result.failure(IllegalStateException("SPOTIFY_HTTP_401"))
                }
                if (!resp.isSuccessful) {
                    return Result.failure(IllegalStateException("SPOTIFY_HTTP_${resp.code}"))
                }
                val raw = resp.body?.string().orEmpty()
                if (raw.isBlank()) {
                    return Result.success(SpotifyPlaybackState(isPlaying = false))
                }
                val json = JSONObject(raw)
                val isPlaying = json.optBoolean("is_playing", false)
                val item = json.optJSONObject("item")
                if (!isPlaying || item == null) {
                    return Result.success(SpotifyPlaybackState(isPlaying = false))
                }
                val trackId = item.optString("id", "").trim().take(64).ifBlank { null }
                val trackName = item.optString("name", "").trim().take(140)
                val artistsArray = item.optJSONArray("artists")
                val artistNames = buildList {
                    if (artistsArray != null) {
                        for (i in 0 until artistsArray.length()) {
                            val name = artistsArray.optJSONObject(i)?.optString("name", "")?.trim().orEmpty()
                            if (name.isNotEmpty()) add(name)
                        }
                    }
                }.joinToString(", ").take(140)
                val rawUrl = item.optJSONObject("external_urls")?.optString("spotify", "")?.trim().orEmpty()
                val safeUrl = rawUrl.takeIf { it.startsWith("https://open.spotify.com/") }?.take(300)
                val rawPreview = item.optString("preview_url", "").trim()
                val safePreview = rawPreview.takeIf { it.isNotEmpty() && it != "null" && it.startsWith("https://") }?.take(500)
                if (trackName.isBlank()) {
                    Result.success(SpotifyPlaybackState(isPlaying = false))
                } else {
                    Result.success(
                        SpotifyPlaybackState(
                            trackId = extractTrackId(trackId, safeUrl),
                            trackName = trackName,
                            artistName = artistNames,
                            trackUrl = safeUrl,
                            previewUrl = safePreview,
                            isPlaying = true
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateRandomUrlSafe(lengthBytes: Int): String {
        val bytes = ByteArray(lengthBytes)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    private fun sha256Base64Url(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }
}
