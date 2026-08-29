package com.sonexa.admin.data.repository

import android.content.Context
import android.net.Uri
import com.sonexa.admin.data.api.AdminRetrofitClient
import com.sonexa.admin.data.local.AdminSessionManager
import com.sonexa.admin.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class AdminRepository(
    private val context: Context,
    private val sessionManager: AdminSessionManager = AdminSessionManager.getInstance(context),
    private val api: com.sonexa.admin.data.api.AdminApiService = AdminRetrofitClient.api
) {

    suspend fun login(email: String, password: String): Result<AuthData> = withContext(Dispatchers.IO) {
        try {
            val response = api.adminLogin(LoginRequest(email.trim(), password))
            val body = response.body()
            val data = body?.data
            if (response.isSuccessful && body?.success == true && data?.token != null) {
                sessionManager.saveSession(
                    token = data.token,
                    refresh = data.refreshToken,
                    email = data.user?.email ?: email,
                    name = data.user?.name
                )
                Result.success(data)
            } else {
                Result.failure(Exception(body?.message ?: "Admin login failed (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() = sessionManager.clear()

    suspend fun stats(): Result<AdminStatsResponse> = apiCall { api.stats() }

    suspend fun dashboard(): Result<AdminDashboardResponse> = apiCall { api.dashboard() }

    suspend fun tracks(): Result<AdminTrackListResponse> = apiCall { api.tracks() }

    suspend fun deleteTrack(id: Long): Result<SimpleMessageResponse> = apiCall { api.deleteTrack(id) }

    suspend fun updateTrack(id: Long, body: UpdateTrackRequest): Result<AdminTrackResponse> =
        apiCall { api.updateTrack(id, body) }

    suspend fun artists(): Result<AdminArtistListResponse> = apiCall { api.artists() }

    suspend fun createArtist(name: String, genre: String): Result<AdminArtistResponse> =
        apiCall { api.createArtist(CreateArtistRequest(name = name, genre = genre)) }

    suspend fun albums(): Result<AdminAlbumListResponse> = apiCall { api.albums() }

    suspend fun createAlbum(title: String, artistName: String): Result<AdminAlbumResponse> =
        apiCall { api.createAlbum(CreateAlbumRequest(title = title, artistName = artistName)) }

    suspend fun genres(): Result<AdminGenreListResponse> = apiCall { api.genres() }

    suspend fun createGenre(name: String): Result<AdminGenreResponse> =
        apiCall { api.createGenre(CreateGenreRequest(name = name)) }

    suspend fun opsUsers(q: String? = null): Result<OpsUserListResponse> = apiCall { api.opsUsers(q) }

    suspend fun updateOpsUser(id: Long, body: UpdateOpsUserRequest): Result<OpsUserResponse> =
        apiCall { api.updateOpsUser(id, body) }

    suspend fun deleteOpsUser(id: Long): Result<SimpleMessageResponse> = apiCall { api.deleteOpsUser(id) }

    suspend fun opsPlaylists(): Result<OpsPlaylistListResponse> = apiCall { api.opsPlaylists() }

    suspend fun createOpsPlaylist(
        title: String,
        type: String,
        madeForYou: Boolean = false
    ): Result<OpsPlaylistResponse> = apiCall {
        api.createOpsPlaylist(
            CreateOpsPlaylistRequest(
                title = title,
                subtitle = type.replaceFirstChar { it.uppercase() },
                artworkType = type,
                type = type,
                madeForYou = madeForYou
            )
        )
    }

    suspend fun opsPodcasts(): Result<OpsPodcastListResponse> = apiCall { api.opsPodcasts() }

    suspend fun broadcast(
        audience: String,
        title: String,
        message: String,
        targetEmail: String? = null
    ): Result<SimpleMessageResponse> = apiCall {
        api.broadcastNotification(
            BroadcastNotificationRequest(audience, title, message, targetEmail)
        )
    }

    suspend fun analytics(): Result<AnalyticsOverviewResponse> = apiCall { api.analytics() }

    suspend fun aiOverview(): Result<AiOverviewResponse> = apiCall { api.aiOverview() }

    suspend fun systemSettings(): Result<SystemSettingsResponse> = apiCall { api.systemSettings() }

    suspend fun updateSystemSettings(body: UpdateSystemSettingsRequest): Result<SystemSettingsResponse> =
        apiCall { api.updateSystemSettings(body) }

    suspend fun storage(): Result<StorageOverviewResponse> = apiCall { api.storage() }

    suspend fun searchManagement(): Result<SearchManagementResponse> = apiCall { api.searchManagement() }

    suspend fun recommendations(): Result<RecommendationConfigResponse> = apiCall { api.recommendations() }

    suspend fun moderation(): Result<ModerationQueueResponse> = apiCall { api.moderation() }

    suspend fun subscriptions(): Result<SubscriptionOverviewResponse> = apiCall { api.subscriptions() }

    suspend fun uploadTrack(
        audioUri: Uri,
        coverUri: Uri?,
        title: String,
        artistName: String,
        albumTitle: String,
        durationMs: Long,
        trending: Boolean,
        genre: String? = null,
        subgenre: String? = null,
        language: String? = null,
        explicit: Boolean = false,
        description: String? = null,
        tags: String? = null,
        releaseType: String? = null,
        releaseDate: String? = null
    ): Result<AdminTrackResponse> = withContext(Dispatchers.IO) {
        try {
            val audioPart = uriToPart(audioUri, "file", "audio/*")
                ?: return@withContext Result.failure(Exception("Could not read audio file"))
            val coverPart = coverUri?.let { uriToPart(it, "cover", "image/*") }
            val response = api.uploadTrack(
                file = audioPart,
                cover = coverPart,
                title = title.toPlainBody(),
                artistName = artistName.toPlainBody(),
                albumTitle = albumTitle.toPlainBody(),
                durationMs = durationMs.toString().toPlainBody(),
                trending = trending.toString().toPlainBody(),
                genre = genre?.toPlainBody(),
                subgenre = subgenre?.toPlainBody(),
                language = language?.toPlainBody(),
                explicit = explicit.toString().toPlainBody(),
                description = description?.toPlainBody(),
                tags = tags?.toPlainBody(),
                releaseType = releaseType?.toPlainBody(),
                releaseDate = releaseDate?.toPlainBody()
            )
            val body = response.body()
            if (response.isSuccessful && body != null && body.success) Result.success(body)
            else Result.failure(Exception(body?.message ?: "Upload failed (${response.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun String.toPlainBody() =
        toRequestBody("text/plain".toMediaTypeOrNull())

    private fun uriToPart(uri: Uri, partName: String, mimeFallback: String): MultipartBody.Part? {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: mimeFallback
        val name = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) cursor.getString(idx) else null
        } ?: "upload.bin"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, name, body)
    }

    private suspend fun <T> apiCall(block: suspend () -> retrofit2.Response<T>): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                val response = block()
                val body = response.body()
                if (response.isSuccessful && body != null) Result.success(body)
                else Result.failure(Exception("Request failed (${response.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
