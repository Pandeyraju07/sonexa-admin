import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, TrendingUp, Compass, Flame, Play } from 'lucide-react';
import { Track, Genre } from '../types/music';
import { musicApi } from '../services/api';
import { usePlayer } from '../context/PlayerContext';
import { MediaCard } from '../components/cards/MediaCard';
import { TrackRow } from '../components/cards/TrackRow';

export const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { playTrack } = usePlayer();
  const [trendingTracks, setTrendingTracks] = useState<Track[]>([]);
  const [quickAccess, setQuickAccess] = useState<Track[]>([]);
  const [genres, setGenres] = useState<Genre[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadHome() {
      setLoading(true);
      try {
        const [trending, genreList] = await Promise.all([
          musicApi.getTrending(30),
          musicApi.getGenres(),
        ]);
        setTrendingTracks(trending);
        setQuickAccess(trending.slice(0, 6));
        setGenres(genreList);
      } catch (err) {
        console.error('Failed to load home feed', err);
      } finally {
        setLoading(false);
      }
    }
    loadHome();
  }, []);

  return (
    <div className="space-y-8 pb-12 animate-fade-in">
      <div className="relative rounded-3xl overflow-hidden bg-gradient-to-r from-primary/30 via-secondary/20 to-surface border border-white/10 p-6 sm:p-10 flex flex-col md:flex-row items-center justify-between gap-6 shadow-2xl">
        <div className="max-w-xl space-y-3 text-center md:text-left z-10">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-primary/20 border border-primary/30 text-xs font-semibold text-primary">
            <Sparkles className="w-3.5 h-3.5" />
            <span>TuneFlow Decentralized Streaming</span>
          </div>
          <h2 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight leading-tight">
            Stream Millions of Real Tracks on Audius
          </h2>
          <p className="text-sm sm:text-base text-gray-300">
            Enjoy high-fidelity legal music, discover underground and verified artists, and sync your favorite tracks across web and mobile.
          </p>
          <div className="pt-2 flex items-center justify-center md:justify-start gap-4">
            <button
              onClick={() => {
                if (trendingTracks.length > 0) playTrack(trendingTracks[0], trendingTracks);
              }}
              className="px-6 py-3 rounded-full bg-primary hover:bg-primary-hover text-white font-semibold text-sm shadow-xl shadow-primary/30 flex items-center gap-2 hover:scale-105 transition-all"
            >
              <Play className="w-4 h-4 fill-white" />
              <span>Play Trending Now</span>
            </button>
            <button
              onClick={() => navigate('/search')}
              className="px-5 py-3 rounded-full bg-surface-elevated hover:bg-white/10 text-white font-medium text-sm border border-white/10 transition-colors"
            >
              Explore Genres
            </button>
          </div>
        </div>

        <div className="relative w-48 h-48 sm:w-56 sm:h-56 flex-shrink-0">
          <div className="absolute inset-0 bg-gradient-to-tr from-primary to-secondary rounded-3xl transform rotate-6 opacity-40 blur-xl animate-pulse-slow" />
          <img
            src={trendingTracks[0]?.coverUrl || 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500'}
            alt="Featured Album"
            className="w-full h-full object-cover rounded-3xl shadow-2xl relative z-10 border border-white/20"
          />
        </div>
      </div>

      <div>
        <h3 className="text-lg font-bold text-white mb-3">Quick Picks</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {quickAccess.map((track) => (
            <div
              key={track.id}
              onClick={() => playTrack(track, trendingTracks)}
              className="group flex items-center gap-3 bg-surface-light hover:bg-surface-elevated rounded-xl p-2 cursor-pointer transition-all duration-200 border border-white/5 hover:border-white/10"
            >
              <img
                src={track.coverUrl}
                alt={track.title}
                className="w-14 h-14 rounded-lg object-cover flex-shrink-0"
              />
              <div className="min-w-0 flex-1">
                <p className="text-sm font-semibold text-white truncate group-hover:text-primary transition-colors">
                  {track.title}
                </p>
                <p className="text-xs text-gray-400 truncate">{track.artist}</p>
              </div>
              <button className="w-9 h-9 rounded-full bg-primary text-white flex items-center justify-center opacity-0 group-hover:opacity-100 mr-2 shadow-lg transition-opacity flex-shrink-0">
                <Play className="w-4 h-4 fill-white ml-0.5" />
              </button>
            </div>
          ))}
        </div>
      </div>

      <div>
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <Flame className="w-5 h-5 text-secondary" />
            <h3 className="text-xl font-bold text-white tracking-tight">Trending on Audius</h3>
          </div>
          <button
            onClick={() => navigate('/search')}
            className="text-xs font-semibold text-gray-400 hover:text-primary transition-colors"
          >
            See All
          </button>
        </div>

        {loading ? (
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="aspect-square bg-surface-light rounded-2xl animate-pulse" />
            ))}
          </div>
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
            {trendingTracks.slice(0, 6).map((track) => (
              <MediaCard key={track.id} track={track} queueContext={trendingTracks} />
            ))}
          </div>
        )}
      </div>

      <div>
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <TrendingUp className="w-5 h-5 text-primary" />
            <h3 className="text-xl font-bold text-white tracking-tight">Popular Charts</h3>
          </div>
        </div>
        <div className="bg-surface rounded-2xl border border-white/5 p-2 sm:p-4 space-y-1">
          {trendingTracks.slice(6, 16).map((track, index) => (
            <TrackRow
              key={track.id}
              track={track}
              index={index}
              queueContext={trendingTracks}
            />
          ))}
        </div>
      </div>

      <div>
        <div className="flex items-center gap-2 mb-4">
          <Compass className="w-5 h-5 text-primary-light" />
          <h3 className="text-xl font-bold text-white tracking-tight">Browse Genres & Moods</h3>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-4">
          {genres.map((genre) => (
            <div
              key={genre.id}
              onClick={() => navigate(`/search?q=${encodeURIComponent(genre.name)}`)}
              className="relative h-28 rounded-2xl overflow-hidden p-4 cursor-pointer hover:scale-[1.03] transition-transform duration-300 shadow-md flex items-end"
              style={{
                background: `linear-gradient(135deg, ${genre.color1}, ${genre.color2})`,
              }}
            >
              <h4 className="text-base sm:text-lg font-bold text-white z-10 drop-shadow-md">
                {genre.name}
              </h4>
              <img
                src={genre.imageUrl}
                alt={genre.name}
                className="absolute -right-4 -bottom-4 w-20 h-20 rounded-xl object-cover transform rotate-12 shadow-xl border border-white/20"
              />
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};