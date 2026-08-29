package com.sonexa.admin.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sonexa.admin.data.local.AdminSessionManager
import com.sonexa.admin.data.model.*
import com.sonexa.admin.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Ready<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class AdminAuthViewModel(application: Application) : AndroidViewModel(application) {
    private val session = AdminSessionManager.getInstance(application)
    private val repo = AdminRepository(application)

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun isLoggedIn() = session.isLoggedIn()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            _error.value = null
            repo.login(email, password).fold(
                onSuccess = {
                    _busy.value = false
                    onSuccess()
                },
                onFailure = {
                    _busy.value = false
                    _error.value = it.message ?: "Login failed"
                }
            )
        }
    }

    fun logout(onDone: () -> Unit) {
        repo.logout()
        onDone()
    }

    fun clearError() {
        _error.value = null
    }
}

class AdminDashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AdminRepository(application)
    private val _dashboard = MutableStateFlow<UiState<AdminDashboardResponse>>(UiState.Loading)
    val dashboard: StateFlow<UiState<AdminDashboardResponse>> = _dashboard.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _dashboard.value = UiState.Loading
            repo.dashboard().fold(
                onSuccess = { _dashboard.value = UiState.Ready(it) },
                onFailure = {
                    // Fallback to basic stats if ops endpoint unavailable
                    repo.stats().fold(
                        onSuccess = { s ->
                            _dashboard.value = UiState.Ready(
                                AdminDashboardResponse(
                                    success = true,
                                    kpis = KpiBlockDto(
                                        songs = s.tracks,
                                        artists = s.artists,
                                        albums = s.albums
                                    )
                                )
                            )
                        },
                        onFailure = { e -> _dashboard.value = UiState.Error(e.message ?: "Failed") }
                    )
                }
            )
        }
    }
}

class AdminTracksViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AdminRepository(application)
    private val _tracks = MutableStateFlow<UiState<List<AdminTrackDto>>>(UiState.Loading)
    val tracks: StateFlow<UiState<List<AdminTrackDto>>> = _tracks.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _tracks.value = UiState.Loading
            repo.tracks().fold(
                onSuccess = { _tracks.value = UiState.Ready(it.tracks) },
                onFailure = { _tracks.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            repo.deleteTrack(id).fold(
                onSuccess = {
                    _message.value = it.message
                    refresh()
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun toggleTrending(track: AdminTrackDto) {
        viewModelScope.launch {
            repo.updateTrack(track.dbId, UpdateTrackRequest(trending = !track.trending)).fold(
                onSuccess = { refresh() },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

class AdminUploadViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AdminRepository(application)
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun upload(
        audioUri: Uri,
        coverUri: Uri?,
        title: String,
        artistName: String,
        albumTitle: String,
        trending: Boolean,
        genre: String? = null,
        subgenre: String? = null,
        language: String? = null,
        explicit: Boolean = false,
        description: String? = null,
        tags: String? = null,
        releaseType: String? = null,
        releaseDate: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            _message.value = null
            repo.uploadTrack(
                audioUri = audioUri,
                coverUri = coverUri,
                title = title,
                artistName = artistName,
                albumTitle = albumTitle,
                durationMs = 180_000L,
                trending = trending,
                genre = genre,
                subgenre = subgenre,
                language = language,
                explicit = explicit,
                description = description,
                tags = tags,
                releaseType = releaseType,
                releaseDate = releaseDate
            ).fold(
                onSuccess = {
                    _busy.value = false
                    _message.value = it.message.ifBlank { "Uploaded" }
                    onSuccess()
                },
                onFailure = {
                    _busy.value = false
                    _message.value = it.message ?: "Upload failed"
                }
            )
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

class AdminCatalogExtrasViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AdminRepository(application)
    private val _artists = MutableStateFlow<UiState<List<AdminArtistDto>>>(UiState.Loading)
    val artists: StateFlow<UiState<List<AdminArtistDto>>> = _artists.asStateFlow()
    private val _albums = MutableStateFlow<UiState<List<AdminAlbumDto>>>(UiState.Loading)
    val albums: StateFlow<UiState<List<AdminAlbumDto>>> = _albums.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun loadArtists() {
        viewModelScope.launch {
            _artists.value = UiState.Loading
            repo.artists().fold(
                onSuccess = { _artists.value = UiState.Ready(it.artists) },
                onFailure = { _artists.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadAlbums() {
        viewModelScope.launch {
            _albums.value = UiState.Loading
            repo.albums().fold(
                onSuccess = { _albums.value = UiState.Ready(it.albums) },
                onFailure = { _albums.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun createArtist(name: String, genre: String) {
        viewModelScope.launch {
            repo.createArtist(name, genre).fold(
                onSuccess = {
                    _message.value = it.message
                    loadArtists()
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun createAlbum(title: String, artistName: String) {
        viewModelScope.launch {
            repo.createAlbum(title, artistName).fold(
                onSuccess = {
                    _message.value = it.message
                    loadAlbums()
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

class AdminUsersViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AdminRepository(application)
    private val _users = MutableStateFlow<UiState<List<OpsUserDto>>>(UiState.Loading)
    val users: StateFlow<UiState<List<OpsUserDto>>> = _users.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init { search("") }

    fun search(q: String) {
        viewModelScope.launch {
            _users.value = UiState.Loading
            repo.opsUsers(q.ifBlank { null }).fold(
                onSuccess = { _users.value = UiState.Ready(it.users) },
                onFailure = { _users.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun setPremium(user: OpsUserDto, premium: Boolean) {
        viewModelScope.launch {
            repo.updateOpsUser(user.dbId, UpdateOpsUserRequest(premium = premium)).fold(
                onSuccess = { search("") },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun setEnabled(user: OpsUserDto, enabled: Boolean) {
        viewModelScope.launch {
            repo.updateOpsUser(user.dbId, UpdateOpsUserRequest(enabled = enabled)).fold(
                onSuccess = {
                    _message.value = if (enabled) "User enabled" else "User suspended"
                    search("")
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun delete(user: OpsUserDto) {
        viewModelScope.launch {
            repo.deleteOpsUser(user.dbId).fold(
                onSuccess = {
                    _message.value = it.message
                    search("")
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun clearMessage() { _message.value = null }
}

class AdminOpsExtrasViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AdminRepository(application)
    private val _analytics = MutableStateFlow<UiState<AnalyticsOverviewResponse>>(UiState.Loading)
    val analytics: StateFlow<UiState<AnalyticsOverviewResponse>> = _analytics.asStateFlow()
    private val _ai = MutableStateFlow<UiState<AiOverviewResponse>>(UiState.Loading)
    val ai: StateFlow<UiState<AiOverviewResponse>> = _ai.asStateFlow()
    private val _system = MutableStateFlow<UiState<SystemSettingsResponse>>(UiState.Loading)
    val system: StateFlow<UiState<SystemSettingsResponse>> = _system.asStateFlow()
    private val _storage = MutableStateFlow<UiState<StorageOverviewResponse>>(UiState.Loading)
    val storage: StateFlow<UiState<StorageOverviewResponse>> = _storage.asStateFlow()
    private val _search = MutableStateFlow<UiState<SearchManagementResponse>>(UiState.Loading)
    val search: StateFlow<UiState<SearchManagementResponse>> = _search.asStateFlow()
    private val _recs = MutableStateFlow<UiState<RecommendationConfigResponse>>(UiState.Loading)
    val recs: StateFlow<UiState<RecommendationConfigResponse>> = _recs.asStateFlow()
    private val _moderation = MutableStateFlow<UiState<ModerationQueueResponse>>(UiState.Loading)
    val moderation: StateFlow<UiState<ModerationQueueResponse>> = _moderation.asStateFlow()
    private val _subs = MutableStateFlow<UiState<SubscriptionOverviewResponse>>(UiState.Loading)
    val subs: StateFlow<UiState<SubscriptionOverviewResponse>> = _subs.asStateFlow()
    private val _playlists = MutableStateFlow<UiState<List<OpsPlaylistDto>>>(UiState.Loading)
    val playlists: StateFlow<UiState<List<OpsPlaylistDto>>> = _playlists.asStateFlow()
    private val _podcasts = MutableStateFlow<UiState<List<OpsPodcastDto>>>(UiState.Loading)
    val podcasts: StateFlow<UiState<List<OpsPodcastDto>>> = _podcasts.asStateFlow()
    private val _genres = MutableStateFlow<UiState<List<AdminGenreDto>>>(UiState.Loading)
    val genres: StateFlow<UiState<List<AdminGenreDto>>> = _genres.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun loadAnalytics() {
        viewModelScope.launch {
            _analytics.value = UiState.Loading
            repo.analytics().fold(
                onSuccess = { _analytics.value = UiState.Ready(it) },
                onFailure = { _analytics.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadAi() {
        viewModelScope.launch {
            _ai.value = UiState.Loading
            repo.aiOverview().fold(
                onSuccess = { _ai.value = UiState.Ready(it) },
                onFailure = { _ai.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadSystem() {
        viewModelScope.launch {
            _system.value = UiState.Loading
            repo.systemSettings().fold(
                onSuccess = { _system.value = UiState.Ready(it) },
                onFailure = { _system.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun setMaintenance(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateSystemSettings(UpdateSystemSettingsRequest(maintenanceMode = enabled)).fold(
                onSuccess = {
                    _system.value = UiState.Ready(it)
                    _message.value = if (enabled) "Maintenance mode ON" else "Maintenance mode OFF"
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun toggleFlag(key: String, value: Boolean) {
        viewModelScope.launch {
            repo.updateSystemSettings(UpdateSystemSettingsRequest(featureFlags = mapOf(key to value))).fold(
                onSuccess = { _system.value = UiState.Ready(it) },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun loadStorage() {
        viewModelScope.launch {
            _storage.value = UiState.Loading
            repo.storage().fold(
                onSuccess = { _storage.value = UiState.Ready(it) },
                onFailure = { _storage.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadSearch() {
        viewModelScope.launch {
            _search.value = UiState.Loading
            repo.searchManagement().fold(
                onSuccess = { _search.value = UiState.Ready(it) },
                onFailure = { _search.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadRecs() {
        viewModelScope.launch {
            _recs.value = UiState.Loading
            repo.recommendations().fold(
                onSuccess = { _recs.value = UiState.Ready(it) },
                onFailure = { _recs.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadModeration() {
        viewModelScope.launch {
            _moderation.value = UiState.Loading
            repo.moderation().fold(
                onSuccess = { _moderation.value = UiState.Ready(it) },
                onFailure = { _moderation.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadSubs() {
        viewModelScope.launch {
            _subs.value = UiState.Loading
            repo.subscriptions().fold(
                onSuccess = { _subs.value = UiState.Ready(it) },
                onFailure = { _subs.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadPlaylists() {
        viewModelScope.launch {
            _playlists.value = UiState.Loading
            repo.opsPlaylists().fold(
                onSuccess = { _playlists.value = UiState.Ready(it.playlists) },
                onFailure = { _playlists.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun createPlaylist(title: String, type: String) {
        viewModelScope.launch {
            repo.createOpsPlaylist(title, type, madeForYou = type.equals("ai", true)).fold(
                onSuccess = {
                    _message.value = it.message
                    loadPlaylists()
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun loadPodcasts() {
        viewModelScope.launch {
            _podcasts.value = UiState.Loading
            repo.opsPodcasts().fold(
                onSuccess = { _podcasts.value = UiState.Ready(it.podcasts) },
                onFailure = { _podcasts.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            _genres.value = UiState.Loading
            repo.genres().fold(
                onSuccess = { _genres.value = UiState.Ready(it.genres) },
                onFailure = { _genres.value = UiState.Error(it.message ?: "Failed") }
            )
        }
    }

    fun createGenre(name: String) {
        viewModelScope.launch {
            repo.createGenre(name).fold(
                onSuccess = {
                    _message.value = it.message
                    loadGenres()
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun broadcast(audience: String, title: String, message: String, email: String?) {
        viewModelScope.launch {
            repo.broadcast(audience, title, message, email).fold(
                onSuccess = { _message.value = it.message },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun clearMessage() { _message.value = null }
}

