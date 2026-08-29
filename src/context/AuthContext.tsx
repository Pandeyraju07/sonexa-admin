import React, { createContext, useContext, useState, useEffect } from 'react';
import { UserProfile } from '../types/music';

interface AuthContextType {
  user: UserProfile | null;
  isAuthenticated: boolean;
  login: (token: string, user: UserProfile) => void;
  logout: () => void;
  updateUser: (data: Partial<UserProfile>) => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserProfile | null>(() => {
    const saved = localStorage.getItem('tuneflow_user');
    return saved ? JSON.parse(saved) : {
      id: 'usr_raju_1',
      name: 'Raju Pandey',
      email: 'raju@tuneflow.app',
      avatarUrl: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200',
      playlistsCount: 4,
      favoritesCount: 18,
    };
  });

  const login = (token: string, userData: UserProfile) => {
    localStorage.setItem('tuneflow_token', token);
    localStorage.setItem('tuneflow_user', JSON.stringify(userData));
    setUser(userData);
  };

  const logout = () => {
    localStorage.removeItem('tuneflow_token');
    localStorage.removeItem('tuneflow_user');
    setUser(null);
  };

  const updateUser = (data: Partial<UserProfile>) => {
    if (!user) return;
    const updated = { ...user, ...data };
    localStorage.setItem('tuneflow_user', JSON.stringify(updated));
    setUser(updated);
  };

  return (
    <AuthContext.Provider value={{ user, isAuthenticated: !!user, login, logout, updateUser }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
};