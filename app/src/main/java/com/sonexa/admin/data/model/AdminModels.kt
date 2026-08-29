package com.sonexa.admin.data.model

import com.google.gson.annotations.SerializedName

data class ApiEnvelope<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null
)

data class AuthData(
    @SerializedName("token") val token: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null,
    @SerializedName("user") val user: AdminUser? = null
)

data class AdminUser(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = ""
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class AdminStatsResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("tracks") val tracks: Long = 0,
    @SerializedName("artists") val artists: Long = 0,
    @SerializedName("albums") val albums: Long = 0,
    @SerializedName("genres") val genres: Long = 0
)

data class ChartPointDto(
    @SerializedName("label") val label: String = "",
    @SerializedName("value") val value: Double = 0.0
)

data class NamedMetricDto(
    @SerializedName("name") val name: String = "",
    @SerializedName("value") val value: String = "",
    @SerializedName("delta") val delta: String = ""
)

data class ActivityItemDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("subtitle") val subtitle: String = "",
    @SerializedName("timeAgo") val timeAgo: String = "",
    @SerializedName("type") val type: String = ""
)

data class KpiBlockDto(
    @SerializedName("totalUsers") val totalUsers: Long = 0,
    @SerializedName("activeUsersToday") val activeUsersToday: Long = 0,
    @SerializedName("premiumUsers") val premiumUsers: Long = 0,
    @SerializedName("songs") val songs: Long = 0,
    @SerializedName("albums") val albums: Long = 0,
    @SerializedName("artists") val artists: Long = 0,
    @SerializedName("playlists") val playlists: Long = 0,
    @SerializedName("podcasts") val podcasts: Long = 0,
    @SerializedName("aiRequests") val aiRequests: Long = 0,
    @SerializedName("revenue") val revenue: String = "₹0",
    @SerializedName("storageUsed") val storageUsed: String = "0 GB",
    @SerializedName("streamingSessions") val streamingSessions: Long = 0
)

data class TodayBlockDto(
    @SerializedName("revenue") val revenue: String = "₹0",
    @SerializedName("streams") val streams: Long = 0,
    @SerializedName("aiRequests") val aiRequests: Long = 0,
    @SerializedName("newUsers") val newUsers: Long = 0
)

data class ServerStatusDto(
    @SerializedName("status") val status: String = "HEALTHY",
    @SerializedName("apiLatencyMs") val apiLatencyMs: String = "—",
    @SerializedName("uptime") val uptime: String = "—",
    @SerializedName("maintenanceMode") val maintenanceMode: Boolean = false,
    @SerializedName("version") val version: String = "1.0.0"
)

data class AdminDashboardResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("welcomeTitle") val welcomeTitle: String = "Welcome Admin",
    @SerializedName("kpis") val kpis: KpiBlockDto = KpiBlockDto(),
    @SerializedName("today") val today: TodayBlockDto = TodayBlockDto(),
    @SerializedName("dailyStreams") val dailyStreams: List<ChartPointDto> = emptyList(),
    @SerializedName("newUsers") val newUsers: List<ChartPointDto> = emptyList(),
    @SerializedName("revenue") val revenue: List<ChartPointDto> = emptyList(),
    @SerializedName("aiUsage") val aiUsage: List<ChartPointDto> = emptyList(),
    @SerializedName("deviceDistribution") val deviceDistribution: List<NamedMetricDto> = emptyList(),
    @SerializedName("topGenres") val topGenres: List<NamedMetricDto> = emptyList(),
    @SerializedName("topArtists") val topArtists: List<NamedMetricDto> = emptyList(),
    @SerializedName("topSongs") val topSongs: List<NamedMetricDto> = emptyList(),
    @SerializedName("recentActivities") val recentActivities: List<ActivityItemDto> = emptyList(),
    @SerializedName("pendingReports") val pendingReports: List<ActivityItemDto> = emptyList(),
    @SerializedName("recentUploads") val recentUploads: List<ActivityItemDto> = emptyList(),
    @SerializedName("serverStatus") val serverStatus: ServerStatusDto = ServerStatusDto()
)

data class AdminTrackDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("artistName") val artistName: String = "",
    @SerializedName("albumTitle") val albumTitle: String = "",
    @SerializedName("durationMs") val durationMs: Long = 0,
    @SerializedName("audioUrl") val audioUrl: String = "",
    @SerializedName("coverUrl") val coverUrl: String = "",
    @SerializedName("playsCount") val playsCount: String = "0",
    @SerializedName("trending") val trending: Boolean = false,
    @SerializedName("genre") val genre: String? = null,
    @SerializedName("subgenre") val subgenre: String? = null,
    @SerializedName("language") val language: String? = null,
    @SerializedName("explicitContent") val explicitContent: Boolean = false,
    @SerializedName("description") val description: String? = null,
    @SerializedName("tags") val tags: String? = null,
    @SerializedName("releaseType") val releaseType: String? = null,
    @SerializedName("releaseDate") val releaseDate: String? = null
)

data class AdminTrackListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("tracks") val tracks: List<AdminTrackDto> = emptyList()
)

data class AdminTrackResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("track") val track: AdminTrackDto? = null
)

data class SimpleMessageResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = ""
)

data class AdminArtistDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("genre") val genre: String = "",
    @SerializedName("bio") val bio: String? = null,
    @SerializedName("imageUrl") val imageUrl: String = "",
    @SerializedName("verified") val verified: Boolean = false,
    @SerializedName("followersCount") val followersCount: Int = 0
)

data class AdminArtistListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("artists") val artists: List<AdminArtistDto> = emptyList()
)

data class AdminArtistResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("artist") val artist: AdminArtistDto? = null
)

data class CreateArtistRequest(
    @SerializedName("name") val name: String,
    @SerializedName("genre") val genre: String = "Pop",
    @SerializedName("bio") val bio: String? = null,
    @SerializedName("imageUrl") val imageUrl: String? = null
)

data class AdminAlbumDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("artistName") val artistName: String = "",
    @SerializedName("year") val year: String = "",
    @SerializedName("coverUrl") val coverUrl: String = "",
    @SerializedName("trackCount") val trackCount: Int = 0
)

data class AdminAlbumListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("albums") val albums: List<AdminAlbumDto> = emptyList()
)

data class AdminAlbumResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("album") val album: AdminAlbumDto? = null
)

data class CreateAlbumRequest(
    @SerializedName("title") val title: String,
    @SerializedName("artistName") val artistName: String = "Various Artists",
    @SerializedName("year") val year: String = "2026",
    @SerializedName("coverUrl") val coverUrl: String? = null,
    @SerializedName("trackCount") val trackCount: Int = 0
)

data class UpdateTrackRequest(
    @SerializedName("title") val title: String? = null,
    @SerializedName("artistName") val artistName: String? = null,
    @SerializedName("albumTitle") val albumTitle: String? = null,
    @SerializedName("trending") val trending: Boolean? = null
)

data class AdminGenreDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("color1") val color1: String = "#6B3CE9",
    @SerializedName("color2") val color2: String = "#E534B2",
    @SerializedName("sortOrder") val sortOrder: Int = 0
)

data class AdminGenreListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("genres") val genres: List<AdminGenreDto> = emptyList()
)

data class CreateGenreRequest(
    @SerializedName("name") val name: String,
    @SerializedName("color1") val color1: String = "#6B3CE9",
    @SerializedName("color2") val color2: String = "#E534B2",
    @SerializedName("sortOrder") val sortOrder: Int = 0
)

data class AdminGenreResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("genre") val genre: AdminGenreDto? = null
)

data class OpsUserDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("role") val role: String = "USER",
    @SerializedName("premium") val premium: Boolean = false,
    @SerializedName("enabled") val enabled: Boolean = true,
    @SerializedName("emailVerified") val emailVerified: Boolean = false,
    @SerializedName("provider") val provider: String = "LOCAL",
    @SerializedName("createdAt") val createdAt: String = ""
)

data class OpsUserListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("users") val users: List<OpsUserDto> = emptyList(),
    @SerializedName("total") val total: Long = 0
)

data class UpdateOpsUserRequest(
    @SerializedName("premium") val premium: Boolean? = null,
    @SerializedName("enabled") val enabled: Boolean? = null,
    @SerializedName("role") val role: String? = null
)

data class OpsUserResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("user") val user: OpsUserDto? = null
)

data class OpsPlaylistDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("subtitle") val subtitle: String = "",
    @SerializedName("artworkType") val artworkType: String = "",
    @SerializedName("coverUrl") val coverUrl: String = "",
    @SerializedName("madeForYou") val madeForYou: Boolean = false,
    @SerializedName("type") val type: String = "featured"
)

data class OpsPlaylistListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("playlists") val playlists: List<OpsPlaylistDto> = emptyList()
)

data class CreateOpsPlaylistRequest(
    @SerializedName("title") val title: String,
    @SerializedName("subtitle") val subtitle: String = "",
    @SerializedName("artworkType") val artworkType: String = "featured",
    @SerializedName("type") val type: String = "featured",
    @SerializedName("madeForYou") val madeForYou: Boolean = false
)

data class OpsPlaylistResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("playlist") val playlist: OpsPlaylistDto? = null
)

data class OpsPodcastDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("dbId") val dbId: Long = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("host") val host: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("coverUrl") val coverUrl: String = ""
)

data class OpsPodcastListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("podcasts") val podcasts: List<OpsPodcastDto> = emptyList()
)

data class BroadcastNotificationRequest(
    @SerializedName("audience") val audience: String = "everyone",
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String = "",
    @SerializedName("targetEmail") val targetEmail: String? = null
)

data class AnalyticsOverviewResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("totalStreams") val totalStreams: Long = 0,
    @SerializedName("completionRate") val completionRate: String = "—",
    @SerializedName("skipRate") val skipRate: String = "—",
    @SerializedName("repeatRate") val repeatRate: String = "—",
    @SerializedName("avgSessionLength") val avgSessionLength: String = "—",
    @SerializedName("mostSearched") val mostSearched: List<NamedMetricDto> = emptyList(),
    @SerializedName("mostPlayedArtists") val mostPlayedArtists: List<NamedMetricDto> = emptyList(),
    @SerializedName("countryAnalytics") val countryAnalytics: List<NamedMetricDto> = emptyList(),
    @SerializedName("deviceAnalytics") val deviceAnalytics: List<NamedMetricDto> = emptyList(),
    @SerializedName("streamsTrend") val streamsTrend: List<ChartPointDto> = emptyList()
)

data class AiOverviewResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("conversations") val conversations: Long = 0,
    @SerializedName("djRequests") val djRequests: Long = 0,
    @SerializedName("playlistGenerations") val playlistGenerations: Long = 0,
    @SerializedName("moodDetections") val moodDetections: Long = 0,
    @SerializedName("voiceCommands") val voiceCommands: Long = 0,
    @SerializedName("failedRequests") val failedRequests: Long = 0,
    @SerializedName("apiCost") val apiCost: String = "₹0",
    @SerializedName("tokensUsed") val tokensUsed: Long = 0,
    @SerializedName("recentRequests") val recentRequests: List<ActivityItemDto> = emptyList()
)

data class SystemSettingsResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("appVersion") val appVersion: String = "1.0.0",
    @SerializedName("maintenanceMode") val maintenanceMode: Boolean = false,
    @SerializedName("featureFlags") val featureFlags: Map<String, Boolean> = emptyMap(),
    @SerializedName("aiProviders") val aiProviders: Map<String, String> = emptyMap(),
    @SerializedName("storageSettings") val storageSettings: Map<String, String> = emptyMap()
)

data class UpdateSystemSettingsRequest(
    @SerializedName("maintenanceMode") val maintenanceMode: Boolean? = null,
    @SerializedName("featureFlags") val featureFlags: Map<String, Boolean>? = null
)

data class StorageOverviewResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("uploadedAudio") val uploadedAudio: String = "—",
    @SerializedName("images") val images: String = "—",
    @SerializedName("cache") val cache: String = "—",
    @SerializedName("cdnUsage") val cdnUsage: String = "—",
    @SerializedName("breakdown") val breakdown: List<NamedMetricDto> = emptyList()
)

data class SearchManagementResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("trendingSearches") val trendingSearches: List<String> = emptyList(),
    @SerializedName("blockedKeywords") val blockedKeywords: List<String> = emptyList(),
    @SerializedName("searchAnalytics") val searchAnalytics: List<NamedMetricDto> = emptyList()
)

data class RecommendationConfigResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("weights") val weights: Map<String, Double> = emptyMap(),
    @SerializedName("trendingLogic") val trendingLogic: String = "",
    @SerializedName("aiRankingEnabled") val aiRankingEnabled: Boolean = true,
    @SerializedName("moodRankingEnabled") val moodRankingEnabled: Boolean = true
)

data class ModerationQueueResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("reportedSongs") val reportedSongs: List<ActivityItemDto> = emptyList(),
    @SerializedName("reportedPlaylists") val reportedPlaylists: List<ActivityItemDto> = emptyList(),
    @SerializedName("reportedComments") val reportedComments: List<ActivityItemDto> = emptyList(),
    @SerializedName("copyrightClaims") val copyrightClaims: List<ActivityItemDto> = emptyList()
)

data class SubscriptionOverviewResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("plans") val plans: List<NamedMetricDto> = emptyList(),
    @SerializedName("mrr") val mrr: String = "₹0",
    @SerializedName("refunds") val refunds: String = "₹0",
    @SerializedName("renewals") val renewals: Long = 0,
    @SerializedName("coupons") val coupons: List<NamedMetricDto> = emptyList()
)
