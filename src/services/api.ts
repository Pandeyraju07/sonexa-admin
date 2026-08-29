import axios from 'axios';
import { Track, Artist, Playlist, Genre } from '../types/music';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';
const AUDIUS_DIRECT_URL = 'https://discoveryprovider.audius.co/v1';

export const apiClient = axios.create({
  baseURL: API_BASE,
  timeout: 8000,
});

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('tuneflow_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export function mapAudiusTrack(t: any): Track {
  const id = t.id || String(t.track_id);
  const artwork = t.artwork;
  const coverUrl = artwork?.['480x480'] || artwork?.['1000x1000'] || artwork?.['150x150'] ||
    'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500';
  const artistName = t.user?.name || t.user?.handle || 'Audius Artist';
  const streamUrl = `https://discoveryprovider.audius.co/v1/tracks/${id}/stream?app_name=TuneFlow`;

  return {
    id,
    title: t.title || 'Untitled Track',
    artist: artistName,
    album: t.genre || 'Music',
    durationMs: (t.duration || 180) * 1000,
    audioUrl: streamUrl,
    coverUrl,
    playsCount: t.play_count ? (t.play_count > 1000 ? `${(t.play_count / 1000).toFixed(1)}K` : String(t.play_count)) : '10K+',
    isLiked: false,
    provider: 'audius',
    genre: t.genre || 'Electronic',
    isPlayable: true
  };
}

export const musicApi = {
  getTrending: async (limit = 25): Promise<Track[]> => {
    try {
      const res = await apiClient.get('/music/trending');
      if (res.data?.tracks?.length) return res.data.tracks;
      if (res.data?.data?.length) return res.data.data;
    } catch {}
    const direct = await axios.get(`${AUDIUS_DIRECT_URL}/tracks/trending?app_name=TuneFlow&limit=${limit}`);
    return (direct.data?.data || []).map(mapAudiusTrack);
  },

  search: async (query: string, type = 'all', limit = 30): Promise<{ tracks: Track[]; artists: Artist[]; playlists: Playlist[] }> => {
    if (!query.trim()) return { tracks: [], artists: [], playlists: [] };
    try {
      const res = await apiClient.get('/search', { params: { q: query, type, limit } });
      if (res.data?.data) {
        return {
          tracks: res.data.data.tracks || [],
          artists: res.data.data.artists || [],
          playlists: res.data.data.playlists || []
        };
      }
    } catch {}
    const [tRes, aRes, pRes] = await Promise.allSettled([
      axios.get(`${AUDIUS_DIRECT_URL}/tracks/search?query=${encodeURIComponent(query)}&app_name=TuneFlow&limit=${limit}`),
      axios.get(`${AUDIUS_DIRECT_URL}/users/search?query=${encodeURIComponent(query)}&app_name=TuneFlow&limit=6`),
      axios.get(`${AUDIUS_DIRECT_URL}/playlists/search?query=${encodeURIComponent(query)}&app_name=TuneFlow&limit=6`)
    ]);

    const tracks = tRes.status === 'fulfilled' ? (tRes.value.data?.data || []).map(mapAudiusTrack) : [];
    const artists = aRes.status === 'fulfilled' ? (aRes.value.data?.data || []).map((u: any) => ({
      id: u.id || String(u.user_id),
      name: u.name || u.handle || 'Artist',
      imageUrl: u.profile_picture?.['480x480'] || u.profile_picture?.['150x150'] || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=500',
      followersCount: u.follower_count || 0,
      verified: u.is_verified || false
    })) : [];
    const playlists = pRes.status === 'fulfilled' ? (pRes.value.data?.data || []).map((p: any) => ({
      id: p.id || String(p.playlist_id),
      title: p.playlist_name || 'Playlist',
      subtitle: p.description || 'Curated on Audius',
      coverUrl: p.artwork?.['480x480'] || p.artwork?.['150x150'] || 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500'
    })) : [];

    return { tracks, artists, playlists };
  },

  getTrack: async (id: string): Promise<Track | null> => {
    try {
      const res = await apiClient.get(`/music/tracks/${id}`);
      if (res.data?.track) return res.data.track;
    } catch {}
    try {
      const direct = await axios.get(`${AUDIUS_DIRECT_URL}/tracks/${id}?app_name=TuneFlow`);
      if (direct.data?.data) return mapAudiusTrack(direct.data.data);
    } catch {}
    return null;
  },

  getArtistTracks: async (artistId: string): Promise<Track[]> => {
    try {
      const direct = await axios.get(`${AUDIUS_DIRECT_URL}/users/${artistId}/tracks?app_name=TuneFlow&limit=25`);
      return (direct.data?.data || []).map(mapAudiusTrack);
    } catch {
      return [];
    }
  },

  getPlaylistTracks: async (playlistId: string): Promise<Track[]> => {
    try {
      const direct = await axios.get(`${AUDIUS_DIRECT_URL}/playlists/${playlistId}/tracks?app_name=TuneFlow`);
      return (direct.data?.data || []).map(mapAudiusTrack);
    } catch {
      return [];
    }
  },

  getFavorites: async (): Promise<Track[]> => {
    try {
      const res = await apiClient.get('/favorites');
      if (res.data?.data) return res.data.data;
    } catch {}
    const local = localStorage.getItem('tuneflow_favorites');
    return local ? JSON.parse(local) : [];
  },

  toggleFavorite: async (track: Track): Promise<boolean> => {
    const localFavs = JSON.parse(localStorage.getItem('tuneflow_favorites') || '[]');
    const exists = localFavs.some((t: Track) => t.id === track.id);
    let newFavs: Track[];
    if (exists) {
      newFavs = localFavs.filter((t: Track) => t.id !== track.id);
      try { await apiClient.delete(`/favorites/${track.id}`); } catch {}
    } else {
      newFavs = [{ ...track, isLiked: true }, ...localFavs];
      try { await apiClient.post('/favorites', { trackId: track.id }); } catch {}
    }
    localStorage.setItem('tuneflow_favorites', JSON.stringify(newFavs));
    return !exists;
  },

  getHistory: async (): Promise<Track[]> => {
    try {
      const res = await apiClient.get('/history');
      if (res.data?.data) return res.data.data;
    } catch {}
    const local = localStorage.getItem('tuneflow_history');
    return local ? JSON.parse(local) : [];
  },

  recordHistory: async (track: Track): Promise<void> => {
    const local = JSON.parse(localStorage.getItem('tuneflow_history') || '[]');
    const filtered = local.filter((t: Track) => t.id !== track.id);
    const updated = [track, ...filtered].slice(0, 30);
    localStorage.setItem('tuneflow_history', JSON.stringify(updated));
    try {
      await apiClient.post('/history', { trackId: track.id });
    } catch {}
  },

  getGenres: async (): Promise<Genre[]> => {
    return [
      { id: '1', name: 'Electronic', color1: '#7C3AED', color2: '#EC4899', imageUrl: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=300' },
      { id: '2', name: 'Pop', color1: '#2563EB', color2: '#06B6D4', imageUrl: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=300' },
      { id: '3', name: 'Hip-Hop', color1: '#D97706', color2: '#EF4444', imageUrl: 'https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=300' },
      { id: '4', name: 'Rock', color1: '#059669', color2: '#10B981', imageUrl: 'https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?w=300' },
      { id: '5', name: 'Ambient & Chill', color1: '#8B5CF6', color2: '#6366F1', imageUrl: 'https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=300' },
      { id: '6', name: 'Lo-Fi Beats', color1: '#EC4899', color2: '#F43F5E', imageUrl: 'https://images.unsplash.com/photo-1518895949257-7621c3c786d7?w=300' },
      { id: '7', name: 'House & Techno', color1: '#4F46E5', color2: '#7C3AED', imageUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=300' },
      { id: '8', name: 'Acoustic & Folk', color1: '#F59E0B', color2: '#D97706', imageUrl: 'https://images.unsplash.com/photo-1465847899084-d164df4dedc6?w=300' }
    ];
  }
};