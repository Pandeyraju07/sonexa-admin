import React from 'react';
import { useNavigate } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Bell, Sparkles, User as UserIcon } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export const Header: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();

  const getGreeting = () => {
    const hour = new Date().getHours();
    if (hour < 12) return 'Good morning';
    if (hour < 18) return 'Good afternoon';
    return 'Good evening';
  };

  return (
    <header className="h-16 px-6 flex items-center justify-between border-b border-white/5 bg-background/80 backdrop-blur-md sticky top-0 z-30">
      <div className="flex items-center gap-3">
        <button
          onClick={() => navigate(-1)}
          className="w-9 h-9 rounded-full bg-surface-light flex items-center justify-center text-gray-300 hover:text-white hover:bg-surface-elevated transition-colors"
        >
          <ChevronLeft className="w-5 h-5" />
        </button>
        <button
          onClick={() => navigate(1)}
          className="w-9 h-9 rounded-full bg-surface-light flex items-center justify-center text-gray-300 hover:text-white hover:bg-surface-elevated transition-colors"
        >
          <ChevronRight className="w-5 h-5" />
        </button>
        <span className="hidden sm:inline font-semibold text-lg ml-2 bg-gradient-to-r from-white to-gray-400 bg-clip-text text-transparent">
          {getGreeting()}, {user?.name || 'Friend'}
        </span>
      </div>

      <div className="flex items-center gap-3">
        <button
          onClick={() => navigate('/search')}
          className="hidden md:flex items-center gap-2 px-3 py-1.5 rounded-full bg-surface-light border border-white/5 text-xs text-primary font-medium hover:bg-surface-elevated transition-colors"
        >
          <Sparkles className="w-3.5 h-3.5" />
          <span>Discover Audius</span>
        </button>

        <button 
          onClick={() => navigate('/profile')}
          className="flex items-center gap-2 p-1.5 pr-3 rounded-full bg-surface-light border border-white/5 hover:bg-surface-elevated transition-colors"
        >
          <img
            src={user?.avatarUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100'}
            alt="Avatar"
            className="w-7 h-7 rounded-full object-cover"
          />
          <span className="text-xs font-medium text-gray-200 hidden sm:inline">
            {user?.name || 'Raju'}
          </span>
        </button>
      </div>
    </header>
  );
};