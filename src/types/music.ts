export interface Track {
  id: string;
  title: string;
  artist: string;
  album?: string;
  durationMs: number;
  audioUrl: string;
  coverUrl: string;
  playsCount?: string;
  isLiked?: boolean;
  provider?: string;
  providerTrackId?: string;
  genre?: string;
  isPlayable?: boolean;
}

export interface Artist {
  id: string;
  name: string;
  genre?: string;
  bio?: string;
  imageUrl: string;
  followersCount?: number;
  verified?: boolean;
}

export interface Album {
  id: string;
  title: string;
  artist: string;
  year?: string;
  coverUrl: string;
  trackCount?: number;
}

export interface Playlist {
  id: string;
  title: string;
  subtitle?: string;
  artworkType?: string;
  coverUrl: string;
  tracks?: Track[];
}

export interface Genre {
  id: string;
  name: string;
  color1: string;
  color2: string;
  imageUrl: string;
}

export interface UserProfile {
  id: string;
  name: string;
  email: string;
  avatarUrl?: string;
  playlistsCount?: number;
  favoritesCount?: number;
}

export type RepeatMode = 'off' | 'all' | 'one';