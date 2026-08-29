import { useState } from 'react';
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
import { LiveEventsPage } from './pages/LiveEventsPage';
import { IPopPage } from './pages/IPopPage';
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
              <Sidebar onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />

              <div className="flex-1 flex flex-col h-full min-w-0 overflow-hidden">
                <Header />
                <main className="flex-1 overflow-y-auto px-4 sm:px-8 pt-6 pb-28">
                  <Routes>
                    <Route path="/" element={<HomePage />} />
                    <Route path="/search" element={<SearchPage />} />
                    <Route path="/live-events" element={<LiveEventsPage />} />
                    <Route path="/ipop" element={<IPopPage />} />
                    <Route path="/library" element={<LibraryPage onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />} />
                    <Route path="/favorites" element={<LibraryPage onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />} />
                    <Route path="/history" element={<LibraryPage onOpenCreatePlaylist={() => setCreatePlaylistOpen(true)} />} />
                    <Route path="/profile" element={<ProfilePage />} />
                  </Routes>
                </main>
              </div>

              <MobileNav />
              <BottomPlayer />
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