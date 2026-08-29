import React, { useState, useEffect } from 'react';
import { Heart, History, Plus, Play } from 'lucide-react';
import { Track, Playlist } from '../types/music';
import { musicApi } from '../services/api';
import { usePlayer } from '../context/PlayerContext';
import { TrackRow } from '../components/cards/TrackRow';

interface LibraryPageProps {
  onOpenCreatePlaylist: () => void;
}

export const LibraryPage: React.FC<LibraryPageProps> = ({ onOpenCreatePlaylist }) => {
  const [tab, setTab] = useState<'liked' | 'playlists' | 'history'>('liked');
  const { favorites, playTrack } = usePlayer();
  const [historyTracks, setHistoryTracks] = useState<Track[]>([]);
  const [playlists] = useState<Playlist[]>(() => {
    const saved = localStorage.getItem('tuneflow_custom_playlists');
    return saved ? JSON.parse(saved) : [
      {
        id: 'pl_1',
        title: '🔥 Electronic Beats',
        subtitle: 'My favorite synth & EDM',
        coverUrl: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500',
        tracks: []
      },
      {
        id: 'pl_2',
        title: '☕ Night Work Lo-Fi',
        subtitle: 'Late night focus vibes',
        coverUrl: 'https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=500',
        tracks: []
      }
    ];
  });

  useEffect(() => {
    musicApi.getHistory().then(setHistoryTracks).catch(() => {});
  }, []);

  return (
    <div className="space-y-6 pb-12 animate-fade-in">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-white/5 pb-4">
        <div>
          <h2 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight">
            Your Library
          </h2>
          <p className="text-xs text-gray-400 mt-0.5">Manage your favorites, playlists, and listening history</p>
        </div>

        <div className="flex items-center gap-2">
          {[
            { id: 'liked', label: 'Liked Songs', count: favorites.length },
            { id: 'playlists', label: 'Playlists', count: playlists.length },
            { id: 'history', label: 'History', count: historyTracks.length },
          ].map((t) => (
            <button
              key={t.id}
              onClick={() => setTab(t.id as any)}
              className={`px-4 py-2 rounded-xl text-xs font-semibold whitespace-nowrap transition-all ${
                tab === t.id
                  ? 'bg-primary text-white shadow-lg shadow-primary/30'
                  : 'bg-surface text-gray-400 hover:text-white border border-white/5'
              }`}
            >
              {t.label} ({t.count})
            </button>
          ))}
        </div>
      </div>

      {tab === 'liked' && (
        <div className="space-y-6">
          <div className="p-6 sm:p-8 rounded-3xl bg-gradient-to-br from-secondary/30 via-primary/20 to-surface border border-white/10 flex items-center justify-between shadow-2xl">
            <div className="flex items-center gap-5">
              <div className="w-20 h-20 sm:w-24 sm:h-24 rounded-2xl bg-gradient-to-tr from-secondary to-primary flex items-center justify-center shadow-lg shadow-secondary/30 flex-shrink-0">
                <Heart className="w-10 h-10 text-white fill-white" />
              </div>
              <div>
                <span className="text-xs uppercase tracking-widest font-bold text-secondary">Playlist</span>
                <h3 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">Liked Songs</h3>
                <p className="text-xs text-gray-300 mt-1">{favorites.length} tracks liked</p>
              </div>
            </div>
            {favorites.length > 0 && (
              <button
                onClick={() => playTrack(favorites[0], favorites)}
                className="w-14 h-14 rounded-full bg-secondary hover:bg-pink-600 text-white flex items-center justify-center shadow-xl shadow-secondary/40 hover:scale-105 transition-all"
              >
                <Play className="w-7 h-7 fill-white ml-1" />
              </button>
            )}
          </div>

          {favorites.length > 0 ? (
            <div className="bg-surface rounded-2xl border border-white/5 p-2 sm:p-4 space-y-1">
              {favorites.map((track, i) => (
                <TrackRow key={track.id} track={track} index={i} queueContext={favorites} />
              ))}
            </div>
          ) : (
            <div className="py-16 text-center text-gray-500">
              <Heart className="w-10 h-10 mx-auto mb-2 opacity-40 text-secondary" />
              <p className="text-base font-semibold text-gray-300">No liked songs yet</p>
              <p className="text-xs text-gray-500 mt-1">Click the heart icon on any track to save it here.</p>
            </div>
          )}
        </div>
      )}

      {tab === 'playlists' && (
        <div className="space-y-4">
          <div className="flex justify-end">
            <button
              onClick={onOpenCreatePlaylist}
              className="px-4 py-2 rounded-xl bg-primary hover:bg-primary-hover text-white text-xs font-semibold flex items-center gap-2 shadow-lg shadow-primary/30"
            >
              <Plus className="w-4 h-4" />
              <span>Create Playlist</span>
            </button>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-4">
            {playlists.map((p) => (
              <div
                key={p.id}
                className="p-3 rounded-2xl bg-surface-light hover:bg-surface-elevated cursor-pointer transition-all border border-white/5 group"
              >
                <div className="aspect-square rounded-xl overflow-hidden mb-3 bg-surface-elevated relative">
                  <img src={p.coverUrl} alt={p.title} className="w-full h-full object-cover group-hover:scale-105 transition-transform" />
                </div>
                <h4 className="text-sm font-semibold text-white truncate">{p.title}</h4>
                <p className="text-xs text-gray-400 truncate mt-0.5">{p.subtitle}</p>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'history' && (
        <div>
          {historyTracks.length > 0 ? (
            <div className="bg-surface rounded-2xl border border-white/5 p-2 sm:p-4 space-y-1">
              {historyTracks.map((track, i) => (
                <TrackRow key={track.id} track={track} index={i} queueContext={historyTracks} />
              ))}
            </div>
          ) : (
            <div className="py-16 text-center text-gray-500">
              <History className="w-10 h-10 mx-auto mb-2 opacity-40 text-blue-400" />
              <p className="text-base font-semibold text-gray-300">No listening history yet</p>
              <p className="text-xs text-gray-500 mt-1">Play any track to start building your listening history.</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};