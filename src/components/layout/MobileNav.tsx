import React from 'react';
import { NavLink } from 'react-router-dom';
import { Home, Search, Library, User } from 'lucide-react';

export const MobileNav: React.FC = () => {
  const navClass = ({ isActive }: { isActive: boolean }) =>
    `flex flex-col items-center justify-center flex-1 py-2 gap-1 text-xs transition-colors ${
      isActive ? 'text-primary font-semibold' : 'text-gray-400 hover:text-gray-200'
    }`;

  return (
    <nav className="md:hidden fixed bottom-0 left-0 right-0 z-40 bg-surface/95 backdrop-blur-xl border-t border-white/10 flex items-center justify-around h-16 px-2">
      <NavLink to="/" className={navClass}>
        <Home className="w-5 h-5" />
        <span>Home</span>
      </NavLink>
      <NavLink to="/search" className={navClass}>
        <Search className="w-5 h-5" />
        <span>Search</span>
      </NavLink>
      <NavLink to="/library" className={navClass}>
        <Library className="w-5 h-5" />
        <span>Library</span>
      </NavLink>
      <NavLink to="/profile" className={navClass}>
        <User className="w-5 h-5" />
        <span>Profile</span>
      </NavLink>
    </nav>
  );
};