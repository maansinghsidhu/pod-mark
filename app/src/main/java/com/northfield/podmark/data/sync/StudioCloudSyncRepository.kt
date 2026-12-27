package com.northfield.podmark.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.podmark.BuildConfig
import com.northfield.podmark.R
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.Episode
import com.northfield.podmark.domain.PodcastShow
import com.northfield.podmark.domain.SponsorScript
import com.northfield.podmark.domain.ThumbnailExperiment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val statusNote: String? = null,
)

class StudioCloudSyncRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthSnapshot() {
        val firebaseAvailable = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!firebaseAvailable) {
            _state.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInUid = null,
                    signedInEmail = null,
                )
            }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInUid = user?.uid,
                signedInEmail = user?.email,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        val firebaseAvailable = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!firebaseAvailable) {
            return@withContext Result.failure(IllegalStateException("Cloud sync unavailable in local offline preview."))
        }
        val webClientId = resolveWebClientId()
        if (webClientId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing Google OAuth web client ID."))
        }
        return@withContext runCatching {
            val credentialManager = CredentialManager.create(appContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
            val auth = getTenantAuth() ?: error("FirebaseAuth unavailable")
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Sign-in returned empty user")
            _state.update {
                it.copy(
                    isFirebaseConfigured = true,
                    signedInUid = user.uid,
                    signedInEmail = user.email,
                    statusNote = "Signed in as ${user.email ?: user.uid}",
                )
            }
            user.uid
        }.onFailure { err ->
            _state.update { it.copy(statusNote = err.message ?: "Google sign-in failed.") }
        }
    }

    fun signOut() {
        runCatching { getTenantAuth()?.signOut() }
        _state.update {
            it.copy(
                signedInUid = null,
                signedInEmail = null,
                statusNote = "Signed out of cloud sync.",
            )
        }
    }

    suspend fun syncAllRecords(
        shows: List<PodcastShow>,
        episodes: List<Episode>,
        markers: List<CueMarker>,
        scripts: List<SponsorScript>,
        experiments: List<ThumbnailExperiment>,
    ): Result<Long> = withContext(Dispatchers.IO) {
        val firebaseAvailable = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        val uid = getTenantAuth()?.currentUser?.uid
        if (!firebaseAvailable || uid.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Sign in with Google Pro Sync first."))
        }
        _state.update { it.copy(isSyncing = true, statusNote = null) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val batch = db.batch()
            val userRoot = db.collection("users").document(uid)

            shows.forEach { show ->
                val ref = userRoot.collection("records").document("shows")
                    .collection("items").document(show.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to show.id,
                        "name" to show.name,
                        "hostName" to show.hostName,
                        "defaultWpm" to show.defaultWpm,
                        "createdAtEpochMs" to show.createdAtEpochMs,
                    ),
                )
            }
            episodes.forEach { ep ->
                val ref = userRoot.collection("records").document("episodes")
                    .collection("items").document(ep.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to ep.id,
                        "showId" to ep.showId,
                        "title" to ep.title,
                        "durationMs" to ep.durationMs,
                        "createdAtEpochMs" to ep.createdAtEpochMs,
                    ),
                )
            }
            markers.take(250).forEach { m ->
                val ref = userRoot.collection("records").document("timestamp_markers")
                    .collection("items").document(m.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to m.id,
                        "episodeId" to m.episodeId,
                        "elapsedMs" to m.elapsedMs,
                        "category" to m.category.name,
                        "label" to m.label,
                        "note" to m.note,
                    ),
                )
            }
            scripts.forEach { s ->
                val ref = userRoot.collection("records").document("sponsor_reads")
                    .collection("items").document(s.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to s.id,
                        "sponsorName" to s.sponsorName,
                        "title" to s.title,
                        "targetSeconds" to s.targetSeconds,
                        "targetWpm" to s.targetWpm,
                        "isCompleted" to s.isCompleted,
                    ),
                )
            }
            experiments.forEach { exp ->
                val ref = userRoot.collection("records").document("ab_tests")
                    .collection("items").document(exp.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to exp.id,
                        "titleA" to exp.titleA,
                        "titleB" to exp.titleB,
                        "durationBadgeText" to exp.durationBadgeText,
                        "aiCritiqueSummary" to exp.aiCritiqueSummary,
                    ),
                )
            }
            val now = System.currentTimeMillis()
            batch.set(
                userRoot.collection("backups").document("latest"),
                mapOf(
                    "updatedAtEpochMs" to now,
                    "markerCount" to markers.size,
                    "episodeCount" to episodes.size,
                ),
            )
            batch.commit().await()
            _state.update {
                it.copy(
                    isSyncing = false,
                    lastSyncEpochMs = now,
                    statusNote = "Synced ${markers.size} cues across ${episodes.size} episodes.",
                )
            }
            now
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusNote = err.message ?: "Cloud sync failed.",
                )
            }
        }
    }

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun resolveWebClientId(): String {
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        return if (resId != 0) appContext.getString(resId) else ""
    }
}
