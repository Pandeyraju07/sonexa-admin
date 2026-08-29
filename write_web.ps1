$noBom = New-Object System.Text.UTF8Encoding($false)

$libraryPage = @"
import React, { useState, useEffect } from 'react';
import { Heart, ListMusic, History, Plus, Play, Sparkles } from 'lucide-react';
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
  const [playlists, setPlaylists] = useState<Playlist[]>(() => {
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
      {/* Header & Tabs */}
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
              className={\`px-4 py-2 rounded-xl text-xs font-semibold whitespace-nowrap transition-all \${
                tab === t.id
                  ? 'bg-primary text-white shadow-lg shadow-primary/30'
                  : 'bg-surface text-gray-400 hover:text-white border border-white/5'
              }\`}
            >
              {t.label} ({t.count})
            </button>
          ))}
        </div>
      </div>

      {/* Liked Songs Tab */}
      {tab === 'liked' && (
        <div className="space-y-6">
          {/* Liked Hero Card */}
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

      {/* Playlists Tab */}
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

      {/* History Tab */}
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
"@
[System.IO.File]::WriteAllText("D:\RAJU\FRONTEND\src\pages\LibraryPage.tsx", $libraryPage, $noBom)

$profilePage = @"
import React from 'react';
import { useAuth } from '../context/AuthContext';
import { usePlayer } from '../context/PlayerContext';
import { User, Heart, ListMusic, LogOut, Moon, Radio, ShieldCheck } from 'lucide-react';

export const ProfilePage: React.FC = () => {
  const { user, logout } = useAuth();
  const { favorites } = usePlayer();

  return (
    <div className="max-w-2xl mx-auto space-y-6 pb-12 animate-fade-in">
      {/* Profile Card */}
      <div className="p-6 sm:p-8 rounded-3xl bg-surface border border-white/10 flex flex-col sm:flex-row items-center gap-6 shadow-2xl">
        <img
          src={user?.avatarUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300'}
          alt="Avatar"
          className="w-24 h-24 rounded-full object-cover border-4 border-primary/30 shadow-xl"
        />
        <div className="text-center sm:text-left min-w-0 flex-1">
          <div className="flex items-center justify-center sm:justify-start gap-2">
            <h2 className="text-2xl font-extrabold text-white tracking-tight">{user?.name || 'TuneFlow User'}</h2>
            <ShieldCheck className="w-5 h-5 text-primary" />
          </div>
          <p className="text-xs text-gray-400 mt-1">{user?.email || 'user@tuneflow.app'}</p>
          <div className="flex items-center justify-center sm:justify-start gap-4 mt-3">
            <span className="text-xs font-semibold px-3 py-1 rounded-full bg-primary/20 text-primary border border-primary/30">
              TuneFlow Free Tier
            </span>
            <span className="text-xs text-gray-400">
              {favorites.length} Liked Tracks
            </span>
          </div>
        </div>
      </div>

      {/* Settings Grid */}
      <div className="bg-surface rounded-2xl border border-white/5 p-4 space-y-2">
        <h3 className="text-xs font-bold uppercase tracking-wider text-gray-500 px-3 py-1">Preferences</h3>
        
        <div className="flex items-center justify-between p-3 rounded-xl hover:bg-surface-light transition-colors">
          <div className="flex items-center gap-3">
            <Radio className="w-5 h-5 text-primary" />
            <div>
              <p className="text-sm font-semibold text-white">Streaming Audio Quality</p>
              <p className="text-xs text-gray-400">High Quality (320kbps MP3 / AAC direct from Audius)</p>
            </div>
          </div>
          <span className="text-xs font-bold text-primary">High</span>
        </div>

        <div className="flex items-center justify-between p-3 rounded-xl hover:bg-surface-light transition-colors">
          <div className="flex items-center gap-3">
            <Moon className="w-5 h-5 text-secondary" />
            <div>
              <p className="text-sm font-semibold text-white">Dark Theme</p>
              <p className="text-xs text-gray-400">TuneFlow signature dark mode</p>
            </div>
          </div>
          <span className="text-xs font-bold text-emerald-400">Enabled</span>
        </div>
      </div>

      {/* Logout button */}
      <button
        onClick={logout}
        className="w-full py-3 rounded-2xl bg-surface-light hover:bg-red-500/20 text-gray-300 hover:text-red-400 border border-white/5 transition-colors flex items-center justify-center gap-2 text-sm font-semibold"
      >
        <LogOut className="w-4 h-4" />
        <span>Log Out</span>
      </button>
    </div>
  );
};
"@
[System.IO.File]::WriteAllText("D:\RAJU\FRONTEND\src\pages\ProfilePage.tsx", $profilePage, $noBom)

$app = @"
import React, { useState } from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { PlayerProvider } from './context/PlayerContext';
import { AuthProvider } from './context/AuthContext';
import { Sidebar } from './components/layout/Sidebar';
import { Header } from './components/layout/Header';
import { MobileNav } from './components/layout/MobileNav';
import { BottomPlayer } from './components/player/BottomPlayer';
import { FullScreenPlayerModal } from './components/player/FullScreenPlayerModal';
import { QueueDrawer } from './components/player/QueueDrawer';
import { PlaylistModal } from './components/modals/PlaylistModal';
import { HomePage } from './pages/HomePage';
import { SearchPage } from './pages/SearchPage';
import { LibraryPage } from './pages/LibraryPage';
import { ProfilePage } from './pages/ProfilePage';
import { Playlist } from './types/music';

const queryClient = new QueryClient();

export function App() {
  const [isCreatePlaylistOpen, setCreatePlaylistOpen] = useState(false);

  const handleCreatePlaylist = (newPlaylist: Playlist) => {
    const existing = JSON.parse(localStorage.getItem('tuneflow_custom_playlists') || '[]');
    const updated = [newPlaylist, ...existing];
    localStorage.setItem('tuneflow_custom_playlists', JSON.stringify(updated));
  };

  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <PlayerProvider>
          <BrowserRouter>
            <div className="flex h-screen w-screen bg-background overflow-hidden select-none">
              {/* Sidebar (Desktop) */}
              <Sidebar onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />

              {/* Main Content Area */}
              <div className="flex-1 flex flex-col h-full min-w-0 overflow-hidden">
                <Header />
                <main className="flex-1 overflow-y-auto px-4 sm:px-8 pt-6 pb-28">
                  <Routes>
                    <Route path="/" element={<HomePage />} />
                    <Route path="/search" element={<SearchPage />} />
                    <Route path="/library" element={<LibraryPage onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />} />
                    <Route path="/favorites" element={<LibraryPage onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />} />
                    <Route path="/history" element={<LibraryPage onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />} />
                    <Route path="/profile" element={<ProfilePage />} />
                  </Routes>
                </main>
              </div>

              {/* Mobile Bottom Nav */}
              <MobileNav />

              {/* Global Persistent Player */}
              <BottomPlayer />

              {/* Overlays & Modals */}
              <FullScreenPlayerModal />
              <QueueDrawer />
              <PlaylistModal
                isOpen={isCreatePlaylistOpen}
                onClose={() => setCreatePlaylistOpen(false)}
                onCreate={handleCreatePlaylist}
              />
            </div>
          </BrowserRouter>
        </PlayerProvider>
      </AuthProvider>
    </QueryClientProvider>
  );
}

export default App;
"@
[System.IO.File]::WriteAllText("D:\RAJU\FRONTEND\src\App.tsx", $app, $noBom)

$main = @"
import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './index.css';

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
"@
[System.IO.File]::WriteAllText("D:\RAJU\FRONTEND\src\main.tsx", $main, $noBom)