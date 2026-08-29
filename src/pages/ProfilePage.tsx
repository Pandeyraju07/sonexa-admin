import React from 'react';
import { useAuth } from '../context/AuthContext';
import { usePlayer } from '../context/PlayerContext';
import { LogOut, Moon, Radio, ShieldCheck } from 'lucide-react';

export const ProfilePage: React.FC = () => {
  const { user, logout } = useAuth();
  const { favorites } = usePlayer();

  return (
    <div className="max-w-2xl mx-auto space-y-6 pb-12 animate-fade-in">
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