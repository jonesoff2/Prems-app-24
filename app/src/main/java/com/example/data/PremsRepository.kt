package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.notifications.DailyReminderScheduler
import com.example.spotify.SpotifyService
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Locale

private const val ADMIN_ROLE_VERSION = 2L

class PremsRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Utilisateur non connecté avec Google.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeIsAdmin(userId: String): Flow<Boolean> = flow {
        val path = "admins/$userId"
        emitAll(
            db.collection("admins").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.exists() && snapshot.getLong("roleVersion") == ADMIN_ROLE_VERSION
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "user_profiles/$userId"
        emitAll(
            db.collection("user_profiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observePublicProfiles(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "user_profiles"
        emitAll(
            db.collection("user_profiles")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCapturesForDay(dateKey: String): Flow<List<MoonCapture>> = flow {
        val uid = requireUserId()
        val path = "moon_captures"
        emitAll(
            db.collection("moon_captures")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MoonCapture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.capturedAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCapturesForMonth(monthKey: String): Flow<List<MoonCapture>> = flow {
        val uid = requireUserId()
        val path = "moon_captures"
        emitAll(
            db.collection("moon_captures")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("monthKey", monthKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MoonCapture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCapturesForYear(yearKey: String): Flow<List<MoonCapture>> = flow {
        val uid = requireUserId()
        val path = "moon_captures"
        emitAll(
            db.collection("moon_captures")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("yearKey", yearKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MoonCapture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllPublicCaptures(): Flow<List<MoonCapture>> = flow {
        val uid = requireUserId()
        val path = "moon_captures"
        emitAll(
            db.collection("moon_captures")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MoonCapture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeUserSettings(userId: String): Flow<UserSettings?> = flow {
        val path = "users/$userId/private/settings"
        emitAll(
            db.collection("users").document(userId)
                .collection("private").document("settings")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observePendingReportsForAdmin(): Flow<List<MoonReport>> = flow {
        val uid = requireUserId()
        val path = "moon_reports"
        emitAll(
            db.collection("moon_reports")
                .whereEqualTo("status", "PENDING")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MoonReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCapturePhotosForAdmin(): Flow<List<CapturePhoto>> = flow {
        val uid = requireUserId()
        val path = "capture_photos"
        emitAll(
            db.collection("capture_photos")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CapturePhoto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeGameEvents(): Flow<List<GameEvent>> = flow {
        val uid = requireUserId()
        val path = "game_events"
        emitAll(
            db.collection("game_events")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GameEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createGameEvent(
        title: String,
        description: String,
        bonusPoints: Long
    ): Result<Unit> {
        val docRef = db.collection("game_events").document()
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            val cleanDesc = description.trim().take(300)
            require(cleanTitle.length >= 2) { "Title too short" }
            require(cleanDesc.isNotEmpty()) { "Description required" }
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "bonusPoints" to bonusPoints.coerceIn(0L, PremsCatalog.MAX_EVENT_BONUS_POINTS),
                    "status" to "ACTIVE",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun setGameEventStatus(eventId: String, status: String): Result<Unit> {
        val docRef = db.collection("game_events").document(eventId)
        return try {
            requireUserId()
            val safeStatus = if (status == "ENDED") "ENDED" else "ACTIVE"
            docRef.update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteGameEvent(eventId: String): Result<Unit> {
        val docRef = db.collection("game_events").document(eventId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCapturePhoto(photoId: String): Result<Unit> {
        val docRef = db.collection("capture_photos").document(photoId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun applyBan(
        targetUserId: String,
        banStatus: String,
        bannedUntilMs: Long,
        banReason: String
    ): Result<Unit> {
        val profileRef = db.collection("user_profiles").document(targetUserId)
        return try {
            requireUserId()
            val safeStatus = when (banStatus) {
                "PERM", "TEMP", "NONE" -> banStatus
                else -> "NONE"
            }
            val safeUntil = if (safeStatus == "TEMP") bannedUntilMs.coerceAtLeast(0L) else 0L
            val cleanReason = banReason.trim().take(240)
            val payload = mutableMapOf<String, Any>(
                "banStatus" to safeStatus,
                "bannedUntilMs" to safeUntil,
                "banReason" to if (safeStatus == "NONE") "" else cleanReason,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profileRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, profileRef.path)
            Result.failure(e)
        }
    }

    /**
     * Admin-only: adjusts a player's lunarPoints and/or allTimePoints (ranking points), floored at 0.
     * Works on any player profile including the admin's own profile.
     */
    suspend fun adjustPlayerPoints(
        targetUserId: String,
        lunarDelta: Long,
        rankingDelta: Long
    ): Result<Pair<Long, Long>> {
        val profileRef = db.collection("user_profiles").document(targetUserId)
        return try {
            requireUserId()
            require(lunarDelta != 0L || rankingDelta != 0L) { "No adjustment specified" }
            val result = db.runTransaction { tx ->
                val snap = tx.get(profileRef)
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profil introuvable.")
                val newLunar = (existing.lunarPoints + lunarDelta).coerceIn(0L, 10_000_000L)
                val newRanking = (existing.allTimePoints + rankingDelta).coerceIn(0L, 100_000_000L)
                tx.update(
                    profileRef,
                    mapOf(
                        "lunarPoints" to newLunar,
                        "allTimePoints" to newRanking,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                newLunar to newRanking
            }.await()
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, profileRef.path)
            Result.failure(e)
        }
    }

    /**
     * Admin-only: grants one or more Shop cosmetic items to a player (including the admin themselves).
     */
    suspend fun giveShopItems(
        targetUserId: String,
        itemIds: List<String>
    ): Result<UserProfile> {
        val profileRef = db.collection("user_profiles").document(targetUserId)
        return try {
            requireUserId()
            val validCatalogIds = PremsCatalog.shopItems.map { it.id }.toSet()
            val sanitizedIds = itemIds.filter { it in validCatalogIds }.distinct()
            require(sanitizedIds.isNotEmpty()) { "Aucun cosmétique valide sélectionné." }
            val updated = db.runTransaction { tx ->
                val snap = tx.get(profileRef)
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profil introuvable.")
                val newShop = (existing.unlockedShopItems + sanitizedIds)
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_SHOP_ITEMS)
                val extraTrophies = PremsCatalog.computeProfileMilestoneTrophies(
                    alreadyUnlocked = existing.unlockedTrophies.toSet(),
                    totalCaptures = existing.totalCaptures,
                    firstPlaces = existing.firstPlaces,
                    bestRank = existing.bestRank,
                    bestStreak = existing.bestStreak,
                    allTimePoints = existing.allTimePoints,
                    lunarPoints = existing.lunarPoints,
                    spotifyLinked = existing.spotifyLinked,
                    cardCustomized = true,
                    hasFeaturedTrophy = !existing.featuredTrophyId.isNullOrBlank(),
                    hasFavoriteMusic = !existing.favoriteTrackTitle.isNullOrBlank(),
                    hasCustomBio = !existing.cardBio.isNullOrBlank(),
                    shopItemsCount = newShop.size,
                    hasCustomBackdrop = existing.resolvedAppBackdrop() != AppBackdrop.MIDNIGHT
                ).map { it.id }
                val mergedTrophies = (existing.unlockedTrophies + extraTrophies)
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)
                tx.update(
                    profileRef,
                    mapOf(
                        "unlockedShopItems" to newShop,
                        "unlockedTrophies" to mergedTrophies,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                existing.copy(
                    unlockedShopItems = newShop,
                    unlockedTrophies = mergedTrophies
                )
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, profileRef.path)
            Result.failure(e)
        }
    }

    /**
     * Links the user's Spotify account to their public profile and grants the one-time +10 lunar points reward.
     * Returns true if the +10 bonus was newly awarded, false if already claimed previously.
     */
    suspend fun linkSpotifyAndClaimBonus(
        spotifyDisplayName: String,
        currentTrack: String?,
        currentArtist: String?,
        currentTrackId: String?,
        currentTrackUrl: String?,
        currentPreviewUrl: String?
    ): Result<Boolean> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val initialSnap = docRef.get().await()
            if (!initialSnap.exists()) {
                ensureUserProfile("Chasseur Lunaire", null).getOrThrow()
            }
            val safeName = spotifyDisplayName.trim().ifBlank { "Spotify" }.take(80)
            val safeTrack = currentTrack?.trim().orEmpty().take(140)
            val safeArtist = currentArtist?.trim().orEmpty().take(140)
            val safeTrackId = currentTrackId?.trim().orEmpty().take(64)
            val safeUrl = currentTrackUrl?.trim()?.takeIf { it.startsWith("https://open.spotify.com/") }.orEmpty().take(300)
            val safePreview = currentPreviewUrl?.trim()?.takeIf { it.startsWith("https://") }.orEmpty().take(500)
            val nowMs = System.currentTimeMillis()

            val bonusAwarded = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profil introuvable.")
                val shouldAwardBonus = !existing.spotifyBonusClaimed
                val newLunar = if (shouldAwardBonus) {
                    existing.lunarPoints.coerceAtLeast(0L) + PremsCatalog.SPOTIFY_LINK_BONUS_LUNAR_POINTS
                } else {
                    existing.lunarPoints.coerceAtLeast(0L)
                }
                val unlocked = (existing.unlockedTrophies + PremsCatalog.computeProfileMilestoneTrophies(
                    alreadyUnlocked = existing.unlockedTrophies.toSet(),
                    totalCaptures = existing.totalCaptures,
                    firstPlaces = existing.firstPlaces,
                    bestRank = existing.bestRank,
                    bestStreak = existing.bestStreak,
                    allTimePoints = existing.allTimePoints,
                    lunarPoints = newLunar,
                    spotifyLinked = true,
                    cardCustomized = !existing.cardBio.isNullOrBlank() || (existing.cardTheme != null && existing.cardTheme != "gold"),
                    hasFeaturedTrophy = !existing.featuredTrophyId.isNullOrBlank(),
                    hasFavoriteMusic = !existing.favoriteTrackTitle.isNullOrBlank(),
                    hasCustomBio = !existing.cardBio.isNullOrBlank(),
                    shopItemsCount = existing.unlockedShopItems.size,
                    hasCustomBackdrop = existing.resolvedAppBackdrop() != AppBackdrop.MIDNIGHT
                ).map { it.id })
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)
                val updates = mutableMapOf<String, Any>(
                    "spotifyLinked" to true,
                    "spotifyDisplayName" to safeName,
                    "spotifyCurrentTrack" to safeTrack,
                    "spotifyCurrentArtist" to safeArtist,
                    "spotifyCurrentTrackId" to safeTrackId,
                    "spotifyCurrentTrackUrl" to safeUrl,
                    "spotifyCurrentPreviewUrl" to safePreview,
                    "spotifyUpdatedAtMs" to nowMs,
                    "spotifyBonusClaimed" to true,
                    "unlockedTrophies" to unlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (shouldAwardBonus) {
                    updates["lunarPoints"] = newLunar
                }
                tx.update(docRef, updates)
                shouldAwardBonus
            }.await()
            Result.success(bonusAwarded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSpotifyPlayback(
        currentTrack: String?,
        currentArtist: String?,
        currentTrackId: String?,
        currentTrackUrl: String?,
        currentPreviewUrl: String?
    ): Result<Unit> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val safeTrack = currentTrack?.trim().orEmpty().take(140)
            val safeArtist = currentArtist?.trim().orEmpty().take(140)
            val safeTrackId = currentTrackId?.trim().orEmpty().take(64)
            val safeUrl = currentTrackUrl?.trim()?.takeIf { it.startsWith("https://open.spotify.com/") }.orEmpty().take(300)
            val safePreview = currentPreviewUrl?.trim()?.takeIf { it.startsWith("https://") }.orEmpty().take(500)
            docRef.update(
                mapOf(
                    "spotifyLinked" to true,
                    "spotifyCurrentTrack" to safeTrack,
                    "spotifyCurrentArtist" to safeArtist,
                    "spotifyCurrentTrackId" to safeTrackId,
                    "spotifyCurrentTrackUrl" to safeUrl,
                    "spotifyCurrentPreviewUrl" to safePreview,
                    "spotifyUpdatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unlinkSpotify(): Result<Unit> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "spotifyLinked" to false,
                    "spotifyDisplayName" to "",
                    "spotifyCurrentTrack" to "",
                    "spotifyCurrentArtist" to "",
                    "spotifyCurrentTrackId" to "",
                    "spotifyCurrentTrackUrl" to "",
                    "spotifyCurrentPreviewUrl" to "",
                    "spotifyUpdatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun isVerifiedAdmin(uid: String): Boolean {
        val snap = db.collection("admins").document(uid).get().await()
        return snap.exists() && snap.getLong("roleVersion") == ADMIN_ROLE_VERSION
    }

    suspend fun grantAdminTrophyIfMissing(): Result<UserProfile?> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            if (!isVerifiedAdmin(uid)) return Result.success(null)
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val updated = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction null
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: return@runTransaction null
                if (PremsCatalog.ADMIN_TROPHY_ID in existing.unlockedTrophies) {
                    return@runTransaction existing
                }
                val nextTrophies = (existing.unlockedTrophies + PremsCatalog.ADMIN_TROPHY_ID)
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)
                tx.update(
                    docRef,
                    mapOf(
                        "unlockedTrophies" to nextTrophies,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                existing.copy(unlockedTrophies = nextTrophies)
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimAdminWithCode(rawCode: String, displayName: String): Result<Unit> {
        var docPath = "admins/unknown"
        return try {
            val uid = requireUserId()
            val trimmed = rawCode.trim()
            require(trimmed.isNotEmpty()) { "Empty admin code" }
            val digest = sha256Hex(trimmed)
            val docRef = db.collection("admins").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists() && snapshot.getLong("roleVersion") == ADMIN_ROLE_VERSION) {
                runCatching { grantAdminTrophyIfMissing() }
                return Result.success(Unit)
            }
            val payload = mapOf(
                "userId" to uid,
                "displayName" to displayName.trim().ifBlank { "Admin" }.take(60),
                "codeHash" to digest,
                "roleVersion" to ADMIN_ROLE_VERSION,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (snapshot.exists()) {
                // Upgrade a legacy pre-reset admin doc atomically only if the submitted codeHash matches rules
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            runCatching { grantAdminTrophyIfMissing() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun ensureUserProfile(
        displayNameFallback: String,
        photoUrl: String?,
        pendingSignup: PendingSignupProfile? = null,
        blockedGoogleNames: Set<String> = emptySet()
    ): Result<UserProfile> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val neutralFallback = displayNameFallback.trim().ifBlank { "Chasseur Lunaire" }.take(PremsCatalog.MAX_PSEUDO_LENGTH)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) {
                    val existingTrimmed = existing.displayName.trim()
                    val isLeakedGoogleName = existing.profileEditCount == 0L &&
                        blockedGoogleNames.any { it.isNotBlank() && it.equals(existingTrimmed, ignoreCase = true) }

                    if (pendingSignup != null) {
                        val draftPseudo = pendingSignup.pseudo.trim().take(PremsCatalog.MAX_PSEUDO_LENGTH)
                        val draftFirstName = pendingSignup.firstName.trim().take(50).takeIf { it.isNotEmpty() }
                        val freeAvatarKey = pendingSignup.avatarIcon.trim().takeIf { key ->
                            key.isNotEmpty() && !key.startsWith("admin_") && PremsCatalog.shopItems.none {
                                it.category == ShopItemCategory.AVATAR_ICON && it.cosmeticKey == key
                            }
                        }?.take(32)
                        val draftPhoto = pendingSignup.avatarPhotoBase64?.takeIf { it.isNotBlank() }?.take(120_000)
                        val draftFavTitle = pendingSignup.favoriteTrackTitle.trim().take(120).takeIf { it.isNotEmpty() }
                        val draftFavArtist = if (draftFavTitle != null) pendingSignup.favoriteTrackArtist.trim().take(120) else null
                        val draftFavUrl = if (draftFavTitle != null) pendingSignup.favoriteTrackUrl.trim().takeIf { it.startsWith("https://open.spotify.com/") }?.take(300) else null
                        val draftFavPreview = if (draftFavTitle != null) pendingSignup.favoriteTrackPreviewUrl.trim().takeIf { it.startsWith("https://") }?.take(500) else null

                        val updates = mutableMapOf<String, Any>(
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        val targetName = when {
                            draftPseudo.isNotEmpty() -> draftPseudo
                            isLeakedGoogleName || existingTrimmed.isEmpty() -> neutralFallback
                            else -> existing.displayName
                        }
                        val willRename = targetName != existing.displayName
                        if (willRename) {
                            updates["displayName"] = targetName
                            if (draftPseudo.isNotEmpty()) {
                                updates["profileEditCount"] = existing.profileEditCount + 1L
                            }
                        }
                        val targetFirstName = draftFirstName ?: draftPseudo.takeIf { it.isNotEmpty() }
                        if (targetFirstName != null && targetFirstName != existing.firstName) {
                            updates["firstName"] = targetFirstName
                        }
                        val resolvedAvatarIcon = freeAvatarKey ?: existing.avatarIcon ?: "moon"
                        val resolvedPhotoB64 = if (draftPhoto != null) draftPhoto else ""
                        if (draftPhoto != null) {
                            updates["avatarPhotoBase64"] = draftPhoto
                            if (freeAvatarKey != null) {
                                updates["avatarIcon"] = freeAvatarKey
                            }
                        } else if (freeAvatarKey != null) {
                            updates["avatarIcon"] = freeAvatarKey
                            // Clear any previous imported photo so the tutorial icon always shows in normal mode
                            if (!existing.avatarPhotoBase64.isNullOrEmpty()) {
                                updates["avatarPhotoBase64"] = ""
                            }
                        }
                        if (draftFavTitle != null) {
                            updates["favoriteTrackTitle"] = draftFavTitle
                            updates["favoriteTrackArtist"] = draftFavArtist.orEmpty()
                            updates["favoriteTrackUrl"] = draftFavUrl.orEmpty()
                            updates["favoriteTrackPreviewUrl"] = draftFavPreview.orEmpty()
                        }
                        if (updates.size > 1) {
                            docRef.update(updates).await()
                            return Result.success(
                                existing.copy(
                                    displayName = if (willRename) targetName else existing.displayName,
                                    profileEditCount = if (willRename && draftPseudo.isNotEmpty()) existing.profileEditCount + 1L else existing.profileEditCount,
                                    firstName = targetFirstName ?: existing.firstName,
                                    avatarIcon = resolvedAvatarIcon,
                                    avatarPhotoBase64 = if (draftPhoto != null || freeAvatarKey != null) resolvedPhotoB64 else existing.avatarPhotoBase64,
                                    favoriteTrackTitle = draftFavTitle ?: existing.favoriteTrackTitle,
                                    favoriteTrackArtist = draftFavArtist ?: existing.favoriteTrackArtist,
                                    favoriteTrackUrl = draftFavUrl ?: existing.favoriteTrackUrl,
                                    favoriteTrackPreviewUrl = draftFavPreview ?: existing.favoriteTrackPreviewUrl
                                )
                            )
                        }
                    } else if (isLeakedGoogleName || existingTrimmed.isEmpty()) {
                        // Scrub any Google name/email previously written by an older build
                        docRef.update(
                            mapOf(
                                "displayName" to neutralFallback,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                        return Result.success(existing.copy(displayName = neutralFallback))
                    }
                    return Result.success(existing)
                }
            }

            val draftPseudo = pendingSignup?.pseudo?.trim()?.take(PremsCatalog.MAX_PSEUDO_LENGTH).orEmpty()
            val safeName = if (draftPseudo.isNotEmpty()) {
                draftPseudo
            } else {
                neutralFallback
            }
            val safeFirstName = pendingSignup?.firstName?.trim()?.take(50)?.takeIf { it.isNotEmpty() }
                ?: draftPseudo.takeIf { it.isNotEmpty() }
            val freeAvatarKey = pendingSignup?.avatarIcon?.trim()?.takeIf { key ->
                key.isNotEmpty() && !key.startsWith("admin_") && PremsCatalog.shopItems.none {
                    it.category == ShopItemCategory.AVATAR_ICON && it.cosmeticKey == key
                }
            }?.take(32) ?: "moon"
            val safeAvatarPhotoB64 = pendingSignup?.avatarPhotoBase64?.takeIf { it.isNotBlank() }?.take(120_000)
            // Do not override the chosen tutorial icon/photo with a Google account photo URL
            val safePhoto = if (pendingSignup != null) null else photoUrl?.takeIf { it.isNotBlank() }?.take(600)
            val safeFavTitle = pendingSignup?.favoriteTrackTitle?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
            val safeFavArtist = if (safeFavTitle != null) pendingSignup.favoriteTrackArtist.trim().take(120) else null
            val safeFavUrl = if (safeFavTitle != null) pendingSignup.favoriteTrackUrl.trim().takeIf { it.startsWith("https://open.spotify.com/") }?.take(300) else null
            val safeFavPreview = if (safeFavTitle != null) pendingSignup.favoriteTrackPreviewUrl.trim().takeIf { it.startsWith("https://") }?.take(500) else null

            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "visibility" to "PUBLIC",
                "displayName" to safeName,
                "firstName" to safeFirstName,
                "photoUrl" to safePhoto,
                "avatarIcon" to freeAvatarKey,
                "avatarPhotoBase64" to safeAvatarPhotoB64,
                "favoriteTrackTitle" to safeFavTitle,
                "favoriteTrackArtist" to safeFavArtist,
                "favoriteTrackUrl" to safeFavUrl,
                "favoriteTrackPreviewUrl" to safeFavPreview,
                "totalCaptures" to 0L,
                "firstPlaces" to 0L,
                "currentStreak" to 0L,
                "bestStreak" to 0L,
                "bestRank" to 0L,
                "allTimePoints" to 0L,
                "lunarPoints" to 0L,
                "profileEditCount" to 0L,
                "unlockedTrophies" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    visibility = "PUBLIC",
                    displayName = safeName,
                    firstName = safeFirstName,
                    photoUrl = safePhoto,
                    avatarIcon = freeAvatarKey,
                    avatarPhotoBase64 = safeAvatarPhotoB64,
                    favoriteTrackTitle = safeFavTitle,
                    favoriteTrackArtist = safeFavArtist,
                    favoriteTrackUrl = safeFavUrl,
                    favoriteTrackPreviewUrl = safeFavPreview,
                    lunarPoints = 0L,
                    profileEditCount = 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    data class ProfileUpdateResult(
        val profile: UserProfile,
        val nameChanged: Boolean,
        val cardChanged: Boolean,
        val chargedPoints: Long
    )

    /**
     * Atomically updates displayName, avatarIcon, custom avatarPhotoBase64, player card styling,
     * app backdrop, favorite track, and country code inside a Firestore transaction.
     * - Changing displayName (up to 14 chars), unlocked cosmetics, bio, music, or country is FREE for every user.
     */
    suspend fun updateProfileIdentity(
        newName: String,
        newAvatarIcon: String?,
        newAvatarPhotoBase64: String?,
        newCardTheme: String? = null,
        newCardBio: String? = null,
        newFeaturedTrophyId: String? = null,
        newFavoriteTrackTitle: String? = null,
        newFavoriteTrackArtist: String? = null,
        newFavoriteTrackUrl: String? = null,
        newFavoriteTrackPreviewUrl: String? = null,
        newAppBackdrop: String? = null,
        newCountryCode: String? = null,
        newCardFrame: String? = null
    ): Result<ProfileUpdateResult> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = newName.trim().take(PremsCatalog.MAX_PSEUDO_LENGTH)
            val cleanAvatar = newAvatarIcon?.trim()?.takeIf { it.isNotEmpty() }?.take(32)
            val cleanPhotoB64 = newAvatarPhotoBase64?.take(120_000)
            val cleanTheme = newCardTheme?.let { CosmeticsCatalog.themeByKey(it).key }
            val cleanFrame = newCardFrame?.let { CosmeticsCatalog.frameByKey(it).key }
            val cleanBackdrop = newAppBackdrop?.let { AppBackdrop.fromKey(it).key }
            val cleanCountry = newCountryCode?.let { raw ->
                val trimmed = raw.trim().uppercase(Locale.ROOT)
                if (trimmed.isEmpty()) "" else CountryCatalog.normalizeCode(trimmed) ?: ""
            }
            val cleanBio = newCardBio?.trim()?.take(100)
            val cleanFeatured = newFeaturedTrophyId?.trim()?.take(64)
            val cleanFavTitle = newFavoriteTrackTitle?.trim()?.take(120)
            val cleanFavArtist = when {
                cleanFavTitle != null && cleanFavTitle.isEmpty() -> ""
                else -> newFavoriteTrackArtist?.trim()?.take(120)
            }
            val cleanFavUrl = when {
                cleanFavTitle != null && cleanFavTitle.isEmpty() -> ""
                else -> newFavoriteTrackUrl?.trim()?.let { if (it.startsWith("https://open.spotify.com/")) it.take(300) else "" }
            }
            val cleanFavPreview = when {
                cleanFavTitle != null && cleanFavTitle.isEmpty() -> ""
                else -> newFavoriteTrackPreviewUrl?.trim()?.let { if (it.startsWith("https://")) it.take(500) else "" }
            }
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path

            var snap = docRef.get().await()
            if (!snap.exists()) {
                val fallbackName = cleanName.ifBlank { "Chasseur Lunaire" }
                ensureUserProfile(fallbackName, null).getOrThrow()
                snap = docRef.get().await()
            }
            val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: throw IllegalStateException("Profil introuvable.")

            val themeSpec = cleanTheme?.let { CosmeticsCatalog.themeByKey(it) }
            val frameSpec = cleanFrame?.let { CosmeticsCatalog.frameByKey(it) }
            val adminAvatarSpec = cleanAvatar?.let { CosmeticsCatalog.exclusiveAvatarByKey(it) }?.takeIf { it.adminOnly }
            val requiresAdmin = (themeSpec?.adminOnly == true) || (frameSpec?.adminOnly == true) || (adminAvatarSpec != null)
            if (requiresAdmin && !isVerifiedAdmin(uid)) {
                throw IllegalStateException("ADMIN_ONLY_COSMETIC")
            }

            if (themeSpec != null) {
                val reqShopId = themeSpec.shopItemId
                if (reqShopId != null && reqShopId !in existing.unlockedShopItems) {
                    throw IllegalStateException("COSMETIC_NOT_OWNED")
                }
            }
            if (frameSpec != null) {
                val reqShopId = frameSpec.shopItemId
                if (reqShopId != null && reqShopId !in existing.unlockedShopItems) {
                    throw IllegalStateException("COSMETIC_NOT_OWNED")
                }
            }
            if (cleanBackdrop != null) {
                val reqShopId = AppBackdrop.fromKey(cleanBackdrop).shopItemId
                if (reqShopId != null && reqShopId !in existing.unlockedShopItems) {
                    throw IllegalStateException("COSMETIC_NOT_OWNED")
                }
            }
            if (cleanAvatar != null) {
                val avatarShopItem = PremsCatalog.shopItems.firstOrNull {
                    it.category == ShopItemCategory.AVATAR_ICON && it.cosmeticKey == cleanAvatar
                }
                if (avatarShopItem != null && avatarShopItem.id !in existing.unlockedShopItems) {
                    throw IllegalStateException("COSMETIC_NOT_OWNED")
                }
            }

            val requestedRename = cleanName.isNotEmpty()
            val finalCleanName = if (requestedRename) cleanName else existing.displayName
            val effectiveNameChanged = requestedRename && finalCleanName != existing.displayName
            val currentLunar = existing.lunarPoints.coerceAtLeast(0L)
            val charged = 0L
            val newLunar = currentLunar
            val newEditCount = if (effectiveNameChanged) {
                existing.profileEditCount + 1L
            } else {
                existing.profileEditCount
            }

            val themeChanged = cleanTheme != null && cleanTheme != (existing.cardTheme ?: "gold")
            val frameChanged = cleanFrame != null && cleanFrame != (existing.cardFrame ?: "none")
            val backdropChanged = cleanBackdrop != null && cleanBackdrop != (existing.appBackdrop ?: "midnight")
            val countryChanged = cleanCountry != null && cleanCountry != existing.countryCode.orEmpty()
            val bioChanged = cleanBio != null && cleanBio != existing.cardBio.orEmpty()
            val safeFeatured = cleanFeatured?.takeIf { it.isEmpty() || it in existing.unlockedTrophies }
            val featuredChanged = safeFeatured != null && safeFeatured != existing.featuredTrophyId.orEmpty()
            val favMusicChanged = (cleanFavTitle != null && cleanFavTitle != existing.favoriteTrackTitle.orEmpty()) ||
                (cleanFavArtist != null && cleanFavArtist != existing.favoriteTrackArtist.orEmpty()) ||
                (cleanFavUrl != null && cleanFavUrl != existing.favoriteTrackUrl.orEmpty()) ||
                (cleanFavPreview != null && cleanFavPreview != existing.favoriteTrackPreviewUrl.orEmpty())
            val cardChanged = themeChanged || frameChanged || backdropChanged || countryChanged || bioChanged || featuredChanged || favMusicChanged

            val resolvedTheme = cleanTheme ?: existing.cardTheme ?: "gold"
            val resolvedFrame = cleanFrame ?: existing.cardFrame ?: "none"
            val resolvedBackdrop = cleanBackdrop ?: existing.appBackdrop ?: "midnight"
            val resolvedCountry = cleanCountry ?: existing.countryCode
            val resolvedBio = cleanBio ?: existing.cardBio
            val resolvedFeatured = safeFeatured ?: existing.featuredTrophyId
            val resolvedPhoto = cleanPhotoB64 ?: existing.avatarPhotoBase64
            val resolvedFavTitle = cleanFavTitle ?: existing.favoriteTrackTitle
            val resolvedFavArtist = cleanFavArtist ?: existing.favoriteTrackArtist
            val resolvedFavUrl = cleanFavUrl ?: existing.favoriteTrackUrl
            val resolvedFavPreview = cleanFavPreview ?: existing.favoriteTrackPreviewUrl

            val extraTrophies = PremsCatalog.computeProfileMilestoneTrophies(
                alreadyUnlocked = existing.unlockedTrophies.toSet(),
                totalCaptures = existing.totalCaptures,
                firstPlaces = existing.firstPlaces,
                bestRank = existing.bestRank,
                bestStreak = existing.bestStreak,
                allTimePoints = existing.allTimePoints,
                lunarPoints = newLunar,
                spotifyLinked = existing.spotifyLinked,
                cardCustomized = resolvedTheme != "gold" ||
                    resolvedFrame != "none" ||
                    !resolvedBio.isNullOrBlank() ||
                    !resolvedFavTitle.isNullOrBlank() ||
                    cleanAvatar != null ||
                    !resolvedPhoto.isNullOrBlank(),
                hasFeaturedTrophy = !resolvedFeatured.isNullOrBlank(),
                hasFavoriteMusic = !resolvedFavTitle.isNullOrBlank(),
                hasCustomBio = !resolvedBio.isNullOrBlank(),
                shopItemsCount = existing.unlockedShopItems.size,
                hasCustomBackdrop = AppBackdrop.fromKey(resolvedBackdrop) != AppBackdrop.MIDNIGHT
            ).map { it.id }
            val mergedTrophies = (existing.unlockedTrophies + extraTrophies)
                .distinct()
                .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)

            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (effectiveNameChanged) {
                updates["displayName"] = finalCleanName
                updates["profileEditCount"] = newEditCount
            }
            if (cleanAvatar != null) {
                updates["avatarIcon"] = cleanAvatar
            }
            if (cleanPhotoB64 != null) {
                updates["avatarPhotoBase64"] = cleanPhotoB64
            }
            if (cleanTheme != null) {
                updates["cardTheme"] = cleanTheme
            }
            if (cleanFrame != null) {
                updates["cardFrame"] = cleanFrame
            }
            if (cleanBackdrop != null) {
                updates["appBackdrop"] = cleanBackdrop
            }
            if (cleanCountry != null) {
                updates["countryCode"] = cleanCountry
            }
            if (cleanBio != null) {
                updates["cardBio"] = cleanBio
            }
            if (safeFeatured != null) {
                updates["featuredTrophyId"] = safeFeatured
            }
            if (cleanFavTitle != null) {
                updates["favoriteTrackTitle"] = cleanFavTitle
            }
            if (cleanFavArtist != null) {
                updates["favoriteTrackArtist"] = cleanFavArtist
            }
            if (cleanFavUrl != null) {
                updates["favoriteTrackUrl"] = cleanFavUrl
            }
            if (cleanFavPreview != null) {
                updates["favoriteTrackPreviewUrl"] = cleanFavPreview
            }
            if (extraTrophies.isNotEmpty()) {
                updates["unlockedTrophies"] = mergedTrophies
            }
            if (updates.size > 1) {
                docRef.update(updates).await()
            }

            val updatedProfile = existing.copy(
                displayName = if (effectiveNameChanged) finalCleanName else existing.displayName,
                avatarIcon = cleanAvatar ?: existing.avatarIcon,
                avatarPhotoBase64 = resolvedPhoto,
                cardTheme = resolvedTheme,
                cardFrame = resolvedFrame,
                appBackdrop = resolvedBackdrop,
                countryCode = resolvedCountry,
                cardBio = resolvedBio,
                featuredTrophyId = resolvedFeatured,
                favoriteTrackTitle = resolvedFavTitle,
                favoriteTrackArtist = resolvedFavArtist,
                favoriteTrackUrl = resolvedFavUrl,
                favoriteTrackPreviewUrl = resolvedFavPreview,
                unlockedTrophies = mergedTrophies,
                lunarPoints = newLunar,
                profileEditCount = newEditCount
            )
            Result.success(
                ProfileUpdateResult(
                    profile = updatedProfile,
                    nameChanged = effectiveNameChanged,
                    cardChanged = cardChanged,
                    chargedPoints = charged
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }



    suspend fun buyShopItem(item: ShopItemDefinition): Result<UserProfile> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val updated = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profil introuvable.")
                if (item.id in existing.unlockedShopItems) {
                    throw IllegalStateException("ALREADY_OWNED")
                }
                if (existing.lunarPoints < item.price) {
                    throw IllegalStateException("INSUFFICIENT_LUNAR_POINTS")
                }
                val newLunar = existing.lunarPoints - item.price
                val newUnlocked = (existing.unlockedShopItems + item.id).take(PremsCatalog.MAX_UNLOCKED_SHOP_ITEMS)
                val newBackdrop = if (item.category == ShopItemCategory.BACKDROP) item.cosmeticKey else (existing.appBackdrop ?: "midnight")
                val newTheme = if (item.category == ShopItemCategory.CARD_THEME) item.cosmeticKey else (existing.cardTheme ?: "gold")
                val newFrame = if (item.category == ShopItemCategory.CARD_FRAME) item.cosmeticKey else (existing.cardFrame ?: "none")
                val newAvatarIcon = if (item.category == ShopItemCategory.AVATAR_ICON) item.cosmeticKey else existing.avatarIcon
                val newAvatarPhoto = if (item.category == ShopItemCategory.AVATAR_ICON) "" else existing.avatarPhotoBase64

                val extraTrophies = PremsCatalog.computeProfileMilestoneTrophies(
                    alreadyUnlocked = existing.unlockedTrophies.toSet(),
                    totalCaptures = existing.totalCaptures,
                    firstPlaces = existing.firstPlaces,
                    bestRank = existing.bestRank,
                    bestStreak = existing.bestStreak,
                    allTimePoints = existing.allTimePoints,
                    lunarPoints = newLunar,
                    spotifyLinked = existing.spotifyLinked,
                    cardCustomized = true,
                    hasFeaturedTrophy = !existing.featuredTrophyId.isNullOrBlank(),
                    hasFavoriteMusic = !existing.favoriteTrackTitle.isNullOrBlank(),
                    hasCustomBio = !existing.cardBio.isNullOrBlank(),
                    shopItemsCount = newUnlocked.size,
                    hasCustomBackdrop = AppBackdrop.fromKey(newBackdrop) != AppBackdrop.MIDNIGHT
                ).map { it.id }
                val mergedTrophies = (existing.unlockedTrophies + extraTrophies)
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)

                val updates = mutableMapOf<String, Any>(
                    "lunarPoints" to newLunar,
                    "unlockedShopItems" to newUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (extraTrophies.isNotEmpty()) {
                    updates["unlockedTrophies"] = mergedTrophies
                }
                when (item.category) {
                    ShopItemCategory.BACKDROP -> updates["appBackdrop"] = newBackdrop
                    ShopItemCategory.CARD_THEME -> updates["cardTheme"] = newTheme
                    ShopItemCategory.CARD_FRAME -> updates["cardFrame"] = newFrame
                    ShopItemCategory.AVATAR_ICON -> {
                        updates["avatarIcon"] = item.cosmeticKey
                        updates["avatarPhotoBase64"] = ""
                    }
                }
                tx.update(docRef, updates)
                existing.copy(
                    lunarPoints = newLunar,
                    unlockedShopItems = newUnlocked,
                    appBackdrop = newBackdrop,
                    cardTheme = newTheme,
                    cardFrame = newFrame,
                    avatarIcon = newAvatarIcon,
                    avatarPhotoBase64 = newAvatarPhoto,
                    unlockedTrophies = mergedTrophies
                )
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun equipShopCosmetic(item: ShopItemDefinition): Result<UserProfile> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val updated = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profil introuvable.")
                if (item.id !in existing.unlockedShopItems) {
                    throw IllegalStateException("COSMETIC_NOT_OWNED")
                }
                val newBackdrop = if (item.category == ShopItemCategory.BACKDROP) item.cosmeticKey else (existing.appBackdrop ?: "midnight")
                val newTheme = if (item.category == ShopItemCategory.CARD_THEME) item.cosmeticKey else (existing.cardTheme ?: "gold")
                val newFrame = if (item.category == ShopItemCategory.CARD_FRAME) item.cosmeticKey else (existing.cardFrame ?: "none")
                val newAvatarIcon = if (item.category == ShopItemCategory.AVATAR_ICON) item.cosmeticKey else existing.avatarIcon
                val newAvatarPhoto = if (item.category == ShopItemCategory.AVATAR_ICON) "" else existing.avatarPhotoBase64
                val extraTrophies = PremsCatalog.computeProfileMilestoneTrophies(
                    alreadyUnlocked = existing.unlockedTrophies.toSet(),
                    totalCaptures = existing.totalCaptures,
                    firstPlaces = existing.firstPlaces,
                    bestRank = existing.bestRank,
                    bestStreak = existing.bestStreak,
                    allTimePoints = existing.allTimePoints,
                    lunarPoints = existing.lunarPoints,
                    spotifyLinked = existing.spotifyLinked,
                    cardCustomized = true,
                    hasFeaturedTrophy = !existing.featuredTrophyId.isNullOrBlank(),
                    hasFavoriteMusic = !existing.favoriteTrackTitle.isNullOrBlank(),
                    hasCustomBio = !existing.cardBio.isNullOrBlank(),
                    shopItemsCount = existing.unlockedShopItems.size,
                    hasCustomBackdrop = AppBackdrop.fromKey(newBackdrop) != AppBackdrop.MIDNIGHT
                ).map { it.id }
                val mergedTrophies = (existing.unlockedTrophies + extraTrophies)
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)

                val updates = mutableMapOf<String, Any>(
                    "unlockedTrophies" to mergedTrophies,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                when (item.category) {
                    ShopItemCategory.BACKDROP -> updates["appBackdrop"] = newBackdrop
                    ShopItemCategory.CARD_THEME -> updates["cardTheme"] = newTheme
                    ShopItemCategory.CARD_FRAME -> updates["cardFrame"] = newFrame
                    ShopItemCategory.AVATAR_ICON -> {
                        updates["avatarIcon"] = item.cosmeticKey
                        updates["avatarPhotoBase64"] = ""
                    }
                }
                tx.update(docRef, updates)
                existing.copy(
                    appBackdrop = newBackdrop,
                    cardTheme = newTheme,
                    cardFrame = newFrame,
                    avatarIcon = newAvatarIcon,
                    avatarPhotoBase64 = newAvatarPhoto,
                    unlockedTrophies = mergedTrophies
                )
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes the signed-in player's Firestore data, local Spotify/reminder state,
     * and Firebase Auth user account. Must delete Firestore documents while still authenticated.
     */
    suspend fun deleteCurrentAccount(context: Context): Result<Unit> {
        var docPath = "user_profiles/unknown"
        return try {
            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Utilisateur non connecté."))
            val uid = user.uid

            val capturesSnap = db.collection("moon_captures").whereEqualTo("userId", uid).get().await()
            for (doc in capturesSnap.documents) {
                docPath = doc.reference.path
                doc.reference.delete().await()
            }

            val photosSnap = db.collection("capture_photos").whereEqualTo("userId", uid).get().await()
            for (doc in photosSnap.documents) {
                docPath = doc.reference.path
                doc.reference.delete().await()
            }

            val reportsSnap = db.collection("moon_reports").whereEqualTo("userId", uid).get().await()
            for (doc in reportsSnap.documents) {
                docPath = doc.reference.path
                doc.reference.delete().await()
            }

            val settingsRef = db.collection("users").document(uid).collection("private").document("settings")
            docPath = settingsRef.path
            try {
                settingsRef.delete().await()
            } catch (_: Exception) { /* Ignore if absent */ }

            val adminRef = db.collection("admins").document(uid)
            docPath = adminRef.path
            try {
                adminRef.delete().await()
            } catch (_: Exception) { /* Ignore if absent */ }

            val profileRef = db.collection("user_profiles").document(uid)
            docPath = profileRef.path
            profileRef.delete().await()

            SpotifyService.clearSession(context)
            DailyReminderScheduler.cancelDailyReminder(context)

            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(IllegalStateException("REAUTH_REQUIRED", e))
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserSettings(
        enabled: Boolean,
        reminderTimes: List<Pair<Int, Int>>,
        languageCode: String
    ): Result<Unit> {
        var docPath = "users/unknown/private/settings"
        return try {
            val uid = requireUserId()
            val normalized = UserSettings.normalizeReminderTimes(reminderTimes)
            val first = normalized.first()
            val serializedTimes = normalized.map { (h, m) -> UserSettings.formatReminderTime(h, m) }
            val safeLang = if (languageCode in setOf("fr", "en", "fi")) languageCode else "fr"
            val docRef = db.collection("users").document(uid).collection("private").document("settings")
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "notificationsEnabled" to enabled,
                        "reminderHour" to first.first.toLong(),
                        "reminderMinute" to first.second.toLong(),
                        "reminderTimes" to serializedTimes,
                        "languageCode" to safeLang,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "notificationsEnabled" to enabled,
                        "reminderHour" to first.first.toLong(),
                        "reminderMinute" to first.second.toLong(),
                        "reminderTimes" to serializedTimes,
                        "languageCode" to safeLang,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Deducts 10 points when Gemini rejects a photo, strictly clamped at 0.
     * Returns Pair(actualDeducted, newTotalPoints).
     */
    suspend fun applyRejectionPenalty(currentProfile: UserProfile): Result<Pair<Long, Long>> {
        var docPath = "user_profiles/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("user_profiles").document(uid)
            docPath = docRef.path
            val currentPoints = currentProfile.allTimePoints.coerceAtLeast(0L)
            val newPoints = (currentPoints - PremsCatalog.REJECTION_PENALTY_POINTS).coerceAtLeast(0L)
            val actualDeducted = currentPoints - newPoints
            if (actualDeducted > 0L) {
                docRef.update(
                    mapOf(
                        "allTimePoints" to newPoints,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(actualDeducted to newPoints)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitMoonReport(
        bitmap: Bitmap,
        verification: MoonVerificationResult,
        penaltyPoints: Long,
        userNote: String,
        currentProfile: UserProfile
    ): Result<Unit> {
        var docPath = "moon_reports"
        return try {
            val uid = requireUserId()
            val thumbnailB64 = encodeThumbnailBase64(bitmap)
            val docRef = db.collection("moon_reports").document()
            docPath = docRef.path
            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to currentProfile.displayName.trim().ifBlank { "Chasseur Lunaire" }.take(60),
                "dateKey" to PremsCatalog.currentDateKey(),
                "aiComment" to verification.comment.trim().ifBlank { "Rejected by AI" }.take(280),
                "aiConfidence" to verification.confidence.coerceIn(0, 100).toLong(),
                "userNote" to userNote.trim().take(280).takeIf { it.isNotEmpty() },
                "photoBase64" to thumbnailB64,
                "penaltyPoints" to penaltyPoints.coerceIn(0L, 10L),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun approveReport(report: MoonReport, adminNote: String): Result<Unit> {
        var docPath = "moon_reports/${report.id}"
        return try {
            requireUserId()
            val reportRef = db.collection("moon_reports").document(report.id)
            reportRef.update(
                linkedMapOf<String, Any?>(
                    "status" to "APPROVED",
                    "adminNote" to adminNote.trim().take(280).takeIf { it.isNotEmpty() },
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
            ).await()

            // Refund deducted penalty + register validated capture if not already captured that day
            val captureDocId = "${report.dateKey}_${report.userId}"
            val captureRef = db.collection("moon_captures").document(captureDocId)
            docPath = captureRef.path
            val captureExists = captureRef.get().await().exists()

            val profileRef = db.collection("user_profiles").document(report.userId)
            val profileSnap = profileRef.get().await()
            val targetProfile = profileSnap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            val awardCapturePoints = if (!captureExists) 100L else 0L
            val refund = report.penaltyPoints.coerceIn(0L, 10L)

            if (!captureExists) {
                val monthKey = report.dateKey.take(7)
                val yearKey = report.dateKey.take(4)
                val phase = PremsCatalog.computeCurrentMoonPhase().first
                val safeCountry = CountryCatalog.normalizeCode(targetProfile?.countryCode)
                captureRef.set(
                    linkedMapOf<String, Any?>(
                        "userId" to report.userId,
                        "visibility" to "PUBLIC",
                        "displayName" to report.displayName.trim().ifBlank { "Chasseur Lunaire" }.take(60),
                        "dateKey" to report.dateKey,
                        "monthKey" to monthKey,
                        "yearKey" to yearKey,
                        "moonPhase" to phase,
                        "clarityScore" to 75L,
                        "aiComment" to (adminNote.trim().take(280).ifBlank { "Approved by admin" }),
                        "points" to awardCapturePoints,
                        "rankBonusApplied" to false,
                        "captureHour" to PremsCatalog.currentHour().toLong(),
                        "countryCode" to safeCountry,
                        "capturedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null } as Map<String, Any>
                ).await()

                // Also archive the approved thumbnail in capture_photos for admin gallery
                if (report.photoBase64.isNotBlank()) {
                    try {
                        db.collection("capture_photos").document(captureDocId).set(
                            mapOf(
                                "captureId" to captureDocId,
                                "userId" to report.userId,
                                "displayName" to report.displayName.trim().ifBlank { "Chasseur Lunaire" }.take(60),
                                "dateKey" to report.dateKey,
                                "moonPhase" to phase,
                                "clarityScore" to 75L,
                                "photoBase64" to report.photoBase64.take(310_000),
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } catch (_: Exception) { /* Non-fatal */ }
                }
            }

            if (targetProfile != null) {
                docPath = profileRef.path
                val updatedPoints = (targetProfile.allTimePoints + refund + awardCapturePoints).coerceAtLeast(0L)
                val updatedCaptures = targetProfile.totalCaptures + if (!captureExists) 1L else 0L
                val yesterdayKey = PremsCatalog.yesterdayDateKey()
                val newStreak = if (!captureExists) {
                    when (targetProfile.lastCaptureDateKey) {
                        yesterdayKey -> (targetProfile.currentStreak + 1L).coerceAtLeast(1L)
                        report.dateKey -> targetProfile.currentStreak.coerceAtLeast(1L)
                        else -> 1L
                    }
                } else {
                    targetProfile.currentStreak
                }
                val newBestStreak = maxOf(targetProfile.bestStreak, newStreak)
                val lunarEarned = if (!captureExists) {
                    PremsCatalog.computeLunarPointsReward(newStreak.toInt()).first
                } else {
                    0L
                }
                val updatedLunar = targetProfile.lunarPoints + lunarEarned
                val unlocked = (targetProfile.unlockedTrophies + if (updatedCaptures >= 1L) listOf("first_moon") else emptyList())
                    .distinct()
                    .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)
                profileRef.update(
                    mapOf(
                        "allTimePoints" to updatedPoints,
                        "lunarPoints" to updatedLunar,
                        "totalCaptures" to updatedCaptures,
                        "currentStreak" to newStreak,
                        "bestStreak" to newBestStreak,
                        "lastCaptureDateKey" to report.dateKey,
                        "lastCaptureAt" to FieldValue.serverTimestamp(),
                        "unlockedTrophies" to unlocked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun rejectReport(report: MoonReport, adminNote: String): Result<Unit> {
        val reportRef = db.collection("moon_reports").document(report.id)
        return try {
            requireUserId()
            reportRef.update(
                linkedMapOf<String, Any?>(
                    "status" to "REJECTED",
                    "adminNote" to adminNote.trim().take(280).takeIf { it.isNotEmpty() },
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, reportRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitMoonCapture(
        verification: MoonVerificationResult,
        currentProfile: UserProfile,
        capturedBitmap: Bitmap? = null,
        eventBonusPoints: Long = 0L,
        countryCode: String? = null
    ): Result<CaptureRewardSummary> {
        val dateKey = PremsCatalog.currentDateKey()
        val monthKey = PremsCatalog.currentMonthKey()
        val yearKey = PremsCatalog.currentYearKey()
        val captureHour = PremsCatalog.currentHour()
        var docPath = "moon_captures"

        return try {
            val uid = requireUserId()
            val captureDocId = "${dateKey}_$uid"
            val captureRef = db.collection("moon_captures").document(captureDocId)
            docPath = captureRef.path

            val alreadyExists = captureRef.get().await().exists()
            if (alreadyExists) {
                return Result.failure(IllegalStateException("Vous avez déjà validé votre capture aujourd'hui."))
            }

            val todaysCaptures = db.collection("moon_captures")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("dateKey", dateKey)
                .get()
                .await()
                .size()
            val dailyRank = todaysCaptures + 1

            val yesterdayKey = PremsCatalog.yesterdayDateKey()
            val newStreak = when (currentProfile.lastCaptureDateKey) {
                yesterdayKey -> (currentProfile.currentStreak + 1L).toInt()
                dateKey -> currentProfile.currentStreak.toInt().coerceAtLeast(1)
                else -> 1
            }
            val bestStreak = maxOf(currentProfile.bestStreak, newStreak.toLong())
            val totalCaptures = currentProfile.totalCaptures + 1L
            val firstPlaces = currentProfile.firstPlaces + if (dailyRank == 1) 1L else 0L
            val bestRank = if (currentProfile.bestRank == 0L) {
                dailyRank.toLong()
            } else {
                minOf(currentProfile.bestRank, dailyRank.toLong())
            }

            val (baseEarnedPoints, rankBonusApplied) = PremsCatalog.computePointsForCapture(
                dailyRank = dailyRank,
                clarityScore = verification.clarityScore,
                newStreak = newStreak
            )
            val earnedPoints = (baseEarnedPoints + eventBonusPoints.coerceIn(0L, PremsCatalog.MAX_EVENT_BONUS_POINTS)).coerceIn(1L, 500L)
            val newAllTimePoints = currentProfile.allTimePoints + earnedPoints

            val (earnedLunarPoints, streakBonusLunarPoints) = PremsCatalog.computeLunarPointsReward(newStreak)
            val newLunarPoints = currentProfile.lunarPoints.coerceAtLeast(0L) + earnedLunarPoints

            val safeName = currentProfile.displayName.trim().ifBlank { "Chasseur Lunaire" }.take(60)
            val safePhoto = currentProfile.photoUrl?.takeIf { it.isNotBlank() }?.take(600)
            val safeAvatarIcon = currentProfile.avatarIcon?.trim()?.takeIf { it.isNotEmpty() }?.take(32)
            val safePhase = verification.moonPhase.trim().ifBlank { PremsCatalog.computeCurrentMoonPhase().first }.take(40)
            val safeComment = verification.comment.trim().ifBlank { "Superbe observation lunaire !" }.take(280)
            val safeClarity = verification.clarityScore.coerceIn(1, 100)
            val safeCountry = CountryCatalog.normalizeCode(countryCode ?: currentProfile.countryCode)

            val capturePayload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "visibility" to "PUBLIC",
                "displayName" to safeName,
                "photoUrl" to safePhoto,
                "avatarIcon" to safeAvatarIcon,
                "dateKey" to dateKey,
                "monthKey" to monthKey,
                "yearKey" to yearKey,
                "moonPhase" to safePhase,
                "clarityScore" to safeClarity.toLong(),
                "aiComment" to safeComment,
                "points" to earnedPoints,
                "rankBonusApplied" to rankBonusApplied,
                "captureHour" to captureHour.toLong(),
                "countryCode" to safeCountry,
                "capturedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            captureRef.set(capturePayload).await()

            // Save compressed thumbnail for admin photo inspection (owner/admin only)
            if (capturedBitmap != null) {
                try {
                    val thumbB64 = encodeThumbnailBase64(capturedBitmap)
                    db.collection("capture_photos").document(captureDocId).set(
                        mapOf(
                            "captureId" to captureDocId,
                            "userId" to uid,
                            "displayName" to safeName,
                            "dateKey" to dateKey,
                            "moonPhase" to safePhase,
                            "clarityScore" to safeClarity.toLong(),
                            "photoBase64" to thumbB64,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (_: Exception) { /* Non-fatal if thumbnail save fails */ }
            }

            val newlyUnlocked = PremsCatalog.computeNewTrophies(
                alreadyUnlocked = currentProfile.unlockedTrophies.toSet(),
                totalCaptures = totalCaptures,
                firstPlaces = firstPlaces,
                dailyRank = dailyRank,
                newStreak = newStreak,
                clarityScore = safeClarity,
                captureHour = captureHour,
                allTimePoints = newAllTimePoints,
                lunarPoints = newLunarPoints,
                moonPhase = safePhase,
                hasActiveEvent = eventBonusPoints > 0L,
                spotifyLinked = currentProfile.spotifyLinked,
                cardCustomized = !currentProfile.cardBio.isNullOrBlank() || (currentProfile.cardTheme != null && currentProfile.cardTheme != "gold") || currentProfile.avatarIcon != null || !currentProfile.avatarPhotoBase64.isNullOrBlank(),
                hasFeaturedTrophy = !currentProfile.featuredTrophyId.isNullOrBlank(),
                hasFavoriteMusic = !currentProfile.favoriteTrackTitle.isNullOrBlank(),
                hasCustomBio = !currentProfile.cardBio.isNullOrBlank(),
                hasCountry = safeCountry != null,
                shopItemsCount = currentProfile.unlockedShopItems.size,
                hasCustomBackdrop = currentProfile.resolvedAppBackdrop() != AppBackdrop.MIDNIGHT
            )
            val mergedTrophies = (currentProfile.unlockedTrophies + newlyUnlocked.map { it.id })
                .distinct()
                .take(PremsCatalog.MAX_UNLOCKED_TROPHIES)

            val profileRef = db.collection("user_profiles").document(uid)
            docPath = profileRef.path
            val profileUpdates = mutableMapOf<String, Any>(
                "totalCaptures" to totalCaptures,
                "firstPlaces" to firstPlaces,
                "currentStreak" to newStreak.toLong(),
                "bestStreak" to bestStreak,
                "bestRank" to bestRank,
                "allTimePoints" to newAllTimePoints,
                "lunarPoints" to newLunarPoints,
                "lastCaptureDateKey" to dateKey,
                "lastCaptureAt" to FieldValue.serverTimestamp(),
                "unlockedTrophies" to mergedTrophies,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeCountry != null && currentProfile.countryCode.isNullOrBlank()) {
                profileUpdates["countryCode"] = safeCountry
            }
            profileRef.update(profileUpdates).await()

            val savedCapture = MoonCapture(
                id = captureDocId,
                userId = uid,
                visibility = "PUBLIC",
                displayName = safeName,
                photoUrl = safePhoto,
                avatarIcon = safeAvatarIcon,
                dateKey = dateKey,
                monthKey = monthKey,
                yearKey = yearKey,
                moonPhase = safePhase,
                clarityScore = safeClarity.toLong(),
                aiComment = safeComment,
                points = earnedPoints,
                rankBonusApplied = rankBonusApplied,
                captureHour = captureHour.toLong(),
                countryCode = safeCountry
            )

            Result.success(
                CaptureRewardSummary(
                    capture = savedCapture,
                    dailyRank = dailyRank,
                    earnedPoints = earnedPoints,
                    earnedLunarPoints = earnedLunarPoints,
                    streakBonusLunarPoints = streakBonusLunarPoints,
                    newStreak = newStreak,
                    newlyUnlockedTrophies = newlyUnlocked,
                    moonPhase = safePhase,
                    clarityScore = safeClarity,
                    aiComment = safeComment
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun encodeThumbnailBase64(bitmap: Bitmap): String {
        val maxSide = 480
        val largest = maxOf(bitmap.width, bitmap.height)
        val scaled = if (largest > maxSide) {
            val scale = maxSide.toFloat() / largest.toFloat()
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 58, out)
        val bytes = out.toByteArray()
        return Base64.encodeToString(bytes, Base64.NO_WRAP).take(310_000)
    }
}
