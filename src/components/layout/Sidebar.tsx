import React from 'react';
import { NavLink } from 'react-router-dom';
import { 
  Home, 
  Search, 
  Library, 
  Heart, 
  History, 
  PlusCircle,
  Headphones,
  Ticket,
  Sparkles
} from 'lucide-react';

interface SidebarProps {
  onOpenCreatePlaylist: () => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ onOpenCreatePlaylist }) => {
  const navLinkClass = ({ isActive }: { isActive: boolean }) =>
    `flex items-center gap-4 px-4 py-3 rounded-xl font-medium text-sm transition-all duration-200 ${
      isActive
        ? 'bg-primary/20 text-primary border border-primary/30 shadow-[0_0_15px_rgba(124,58,237,0.2)]'
        : 'text-gray-400 hover:text-gray-100 hover:bg-surface-light'
    }`;

  return (
    <aside className="w-64 bg-surface flex flex-col h-full border-r border-white/5 select-none hidden md:flex">
      <div className="p-6 flex items-center gap-3">
        <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-primary to-secondary flex items-center justify-center shadow-lg shadow-primary/30">
          <Headphones className="w-5 h-5 text-white" />
        </div>
        <div>
          <h1 className="text-xl font-bold tracking-tight bg-gradient-to-r from-white via-gray-200 to-primary bg-clip-text text-transparent">
            Sonexa
          </h1>
          <p className="text-[10px] text-primary/80 font-semibold uppercase tracking-widest">
            Music Stream
          </p>
        </div>
      </div>

      <div className="px-3 space-y-1.5">
        <NavLink to="/" className={navLinkClass}>
          <Home className="w-5 h-5" />
          <span>Home</span>
        </NavLink>
        <NavLink to="/search" className={navLinkClass}>
          <Search className="w-5 h-5" />
          <span>Search & Browse</span>
        </NavLink>
        <NavLink to="/live-events" className={navLinkClass}>
          <Ticket className="w-5 h-5 text-orange-400" />
          <span>Live Events 🎟️</span>
        </NavLink>
        <NavLink to="/ipop" className={navLinkClass}>
          <Sparkles className="w-5 h-5 text-pink-400" />
          <span>Home of I-Pop 🇮🇳</span>
        </NavLink>
        <NavLink to="/library" className={navLinkClass}>
          <Library className="w-5 h-5" />
          <span>Your Library</span>
        </NavLink>
      </div>

      <div className="my-5 mx-6 border-t border-white/5" />

      <div className="px-6 mb-2">
        <span className="text-[11px] font-bold text-gray-500 uppercase tracking-wider">Discover</span>
      </div>
      <div className="px-3 space-y-1.5">
        <NavLink to="/favorites" className={navLinkClass}>
          <Heart className="w-5 h-5 text-secondary" />
          <span>Liked Songs</span>
        </NavLink>
        <NavLink to="/history" className={navLinkClass}>
          <History className="w-5 h-5 text-blue-400" />
          <span>Recent History</span>
        </NavLink>
      </div>

      <div className="mt-6 flex-1 px-6 flex flex-col min-h-0">
        <div className="flex items-center justify-between mb-3">
          <span className="text-[11px] font-bold text-gray-500 uppercase tracking-wider">Playlists</span>
          <button
            onClick={onOpenCreatePlaylist}
            className="text-gray-400 hover:text-primary transition-colors p-1 rounded-lg hover:bg-white/5"
            title="Create Playlist"
          >
            <PlusCircle className="w-4 h-4" />
          </button>
        </div>
        <div className="flex-1 overflow-y-auto space-y-2 pr-2 text-sm text-gray-400">
          <NavLink to="/ipop" className="block truncate py-1.5 px-3 rounded-lg hover:text-white hover:bg-white/5 transition-colors">
            🔥 I-Pop Superhits 2026
          </NavLink>
          <NavLink to="/live-events" className="block truncate py-1.5 px-3 rounded-lg hover:text-white hover:bg-white/5 transition-colors">
            🎟️ Dil-Luminati Stadium Tour
          </NavLink>
          <NavLink to="/search?q=acoustic" className="block truncate py-1.5 px-3 rounded-lg hover:text-white hover:bg-white/5 transition-colors">
            🌿 Indie India Acoustic
          </NavLink>
          <NavLink to="/search?q=punjabi" className="block truncate py-1.5 px-3 rounded-lg hover:text-white hover:bg-white/5 transition-colors">
            ⚡ Pop Punjabi Heat
          </NavLink>
        </div>
      </div>

      <div className="p-4 m-3 rounded-xl bg-surface-light border border-white/5 flex items-center gap-3">
        <div className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
        <p className="text-xs text-gray-400">
          Powered by <span className="text-white font-medium">Sonexa Cloud</span>
        </p>
      </div>
    </aside>
  );
};