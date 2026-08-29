package com.sonexa.admin.data.api

import com.sonexa.admin.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminApiService {

    @POST("auth/admin/login")
    suspend fun adminLogin(@Body body: LoginRequest): Response<ApiEnvelope<AuthData>>

    @GET("admin/stats")
    suspend fun stats(): Response<AdminStatsResponse>

    @GET("admin/ops/dashboard")
    suspend fun dashboard(): Response<AdminDashboardResponse>

    @GET("admin/tracks")
    suspend fun tracks(): Response<AdminTrackListResponse>

    @Multipart
    @POST("admin/tracks/upload")
    suspend fun uploadTrack(
        @Part file: MultipartBody.Part,
        @Part cover: MultipartBody.Part?,
        @Part("title") title: RequestBody,
        @Part("artistName") artistName: RequestBody,
        @Part("albumTitle") albumTitle: RequestBody,
        @Part("durationMs") durationMs: RequestBody,
        @Part("trending") trending: RequestBody,
        @Part("genre") genre: RequestBody?,
        @Part("subgenre") subgenre: RequestBody?,
        @Part("language") language: RequestBody?,
        @Part("explicit") explicit: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part("tags") tags: RequestBody?,
        @Part("releaseType") releaseType: RequestBody?,
        @Part("releaseDate") releaseDate: RequestBody?
    ): Response<AdminTrackResponse>

    @PUT("admin/tracks/{id}")
    suspend fun updateTrack(
        @Path("id") id: Long,
        @Body body: UpdateTrackRequest
    ): Response<AdminTrackResponse>

    @DELETE("admin/tracks/{id}")
    suspend fun deleteTrack(@Path("id") id: Long): Response<SimpleMessageResponse>

    @GET("admin/artists")
    suspend fun artists(): Response<AdminArtistListResponse>

    @POST("admin/artists")
    suspend fun createArtist(@Body body: CreateArtistRequest): Response<AdminArtistResponse>

    @GET("admin/albums")
    suspend fun albums(): Response<AdminAlbumListResponse>

    @POST("admin/albums")
    suspend fun createAlbum(@Body body: CreateAlbumRequest): Response<AdminAlbumResponse>

    @GET("admin/genres")
    suspend fun genres(): Response<AdminGenreListResponse>

    @POST("admin/genres")
    suspend fun createGenre(@Body body: CreateGenreRequest): Response<AdminGenreResponse>

    @GET("admin/ops/users")
    suspend fun opsUsers(@Query("q") q: String? = null): Response<OpsUserListResponse>

    @PUT("admin/ops/users/{id}")
    suspend fun updateOpsUser(
        @Path("id") id: Long,
        @Body body: UpdateOpsUserRequest
    ): Response<OpsUserResponse>

    @DELETE("admin/ops/users/{id}")
    suspend fun deleteOpsUser(@Path("id") id: Long): Response<SimpleMessageResponse>

    @GET("admin/ops/playlists")
    suspend fun opsPlaylists(): Response<OpsPlaylistListResponse>

    @POST("admin/ops/playlists")
    suspend fun createOpsPlaylist(@Body body: CreateOpsPlaylistRequest): Response<OpsPlaylistResponse>

    @GET("admin/ops/podcasts")
    suspend fun opsPodcasts(): Response<OpsPodcastListResponse>

    @POST("admin/ops/notifications/broadcast")
    suspend fun broadcastNotification(@Body body: BroadcastNotificationRequest): Response<SimpleMessageResponse>

    @GET("admin/ops/analytics")
    suspend fun analytics(): Response<AnalyticsOverviewResponse>

    @GET("admin/ops/ai")
    suspend fun aiOverview(): Response<AiOverviewResponse>

    @GET("admin/ops/system")
    suspend fun systemSettings(): Response<SystemSettingsResponse>

    @PUT("admin/ops/system")
    suspend fun updateSystemSettings(@Body body: UpdateSystemSettingsRequest): Response<SystemSettingsResponse>

    @GET("admin/ops/storage")
    suspend fun storage(): Response<StorageOverviewResponse>

    @GET("admin/ops/search")
    suspend fun searchManagement(): Response<SearchManagementResponse>

    @GET("admin/ops/recommendations")
    suspend fun recommendations(): Response<RecommendationConfigResponse>

    @GET("admin/ops/moderation")
    suspend fun moderation(): Response<ModerationQueueResponse>

    @GET("admin/ops/subscriptions")
    suspend fun subscriptions(): Response<SubscriptionOverviewResponse>
}
