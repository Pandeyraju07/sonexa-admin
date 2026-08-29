import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Search as SearchIcon, X, Music, Mic, ListMusic } from 'lucide-react';
import { Track, Artist, Playlist } from '../types/music';
import { musicApi } from '../services/api';
import { TrackRow } from '../components/cards/TrackRow';
import { HeroBrowseCard } from '../components/cards/HeroBrowseCard';

export const SearchPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialQuery = searchParams.get('q') || '';
  const [query, setQuery] = useState(initialQuery);
  const [activeFilter, setActiveFilter] = useState<'all' | 'songs' | 'artists' | 'playlists'>('all');
  const [results, setResults] = useState<{ tracks: Track[]; artists: Artist[]; playlists: Playlist[] }>({
    tracks: [],
    artists: [],
    playlists: []
  });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (initialQuery) {
      setQuery(initialQuery);
      performSearch(initialQuery);
    }
  }, [initialQuery]);

  const performSearch = async (searchTerm: string) => {
    if (!searchTerm.trim()) {
      setResults({ tracks: [], artists: [], playlists: [] });
      return;
    }
    setLoading(true);
    try {
      const data = await musicApi.search(searchTerm, 'all', 30);
      setResults(data);
    } catch (err) {
      console.error('Search failed', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSearchParams({ q: query });
    performSearch(query);
  };

  const handleHeroClick = (term: string) => {
    setQuery(term);
    setSearchParams({ q: term });
    performSearch(term);
  };

  return (
    <div className="space-y-6 pb-12 animate-fade-in">
      <div className="max-w-2xl">
        <form onSubmit={handleSearchSubmit} className="relative">
          <SearchIcon className="w-5 h-5 text-gray-400 absolute left-4 top-3.5" />
          <input
            type="text"
            placeholder="Search songs, artists, albums, or playlists..."
            value={query}
            onChange={(e) => {
              setQuery(e.target.value);
              if (e.target.value.length > 2) {
                performSearch(e.target.value);
              }
            }}
            className="w-full bg-surface border border-white/10 rounded-2xl pl-12 pr-10 py-3.5 text-sm sm:text-base text-white placeholder-gray-500 focus:outline-none focus:border-primary shadow-xl"
          />
          {query && (
            <button
              type="button"
              onClick={() => {
                setQuery('');
                setResults({ tracks: [], artists: [], playlists: [] });
                setSearchParams({});
              }}
              className="p-1.5 text-gray-400 hover:text-white absolute right-3 top-3 rounded-lg"
            >
              <X className="w-4 h-4" />
            </button>
          )}
        </form>
      </div>

      {query.trim() && (
        <div className="flex items-center gap-2 overflow-x-auto pb-1">
          {[
            { id: 'all', label: 'All' },
            { id: 'songs', label: 'Songs' },
            { id: 'artists', label: 'Artists' },
            { id: 'playlists', label: 'Playlists' },
          ].map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveFilter(tab.id as any)}
              className={`px-4 py-2 rounded-xl text-xs font-semibold whitespace-nowrap transition-all ${
                activeFilter === tab.id
                  ? 'bg-primary text-white shadow-lg shadow-primary/30'
                  : 'bg-surface text-gray-400 hover:text-white hover:bg-surface-light border border-white/5'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      )}

      {query.trim() ? (
        <div className="space-y-8">
          {loading ? (
            <div className="space-y-3">
              {Array.from({ length: 5 }).map((_, i) => (
                <div key={i} className="h-16 bg-surface rounded-xl animate-pulse" />
              ))}
            </div>
          ) : (
            <>
              {(activeFilter === 'all' || activeFilter === 'songs') && results.tracks.length > 0 && (
                <div>
                  <div className="flex items-center gap-2 mb-3">
                    <Music className="w-4 h-4 text-primary" />
                    <h3 className="text-lg font-bold text-white">Songs</h3>
                  </div>
                  <div className="bg-surface rounded-2xl border border-white/5 p-2 sm:p-4 space-y-1">
                    {results.tracks.map((track, i) => (
                      <TrackRow
                        key={track.id}
                        track={track}
                        index={i}
                        queueContext={results.tracks}
                      />
                    ))}
                  </div>
                </div>
              )}

              {(activeFilter === 'all' || activeFilter === 'artists') && results.artists.length > 0 && (
                <div>
                  <div className="flex items-center gap-2 mb-3">
                    <Mic className="w-4 h-4 text-secondary" />
                    <h3 className="text-lg font-bold text-white">Artists</h3>
                  </div>
                  <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                    {results.artists.map((artist) => (
                      <div
                        key={artist.id}
                        onClick={() => {
                          setQuery(artist.name);
                          performSearch(artist.name);
                        }}
                        className="group flex flex-col items-center text-center p-4 rounded-2xl bg-surface-light hover:bg-surface-elevated transition-all cursor-pointer border border-white/5"
                      >
                        <div className="w-24 h-24 rounded-full overflow-hidden mb-3 border-2 border-white/10 group-hover:border-primary transition-colors">
                          <img src={artist.imageUrl} alt={artist.name} className="w-full h-full object-cover" />
                        </div>
                        <h4 className="text-sm font-semibold text-white truncate max-w-full group-hover:text-primary">
                          {artist.name}
                        </h4>
                        <p className="text-xs text-gray-500 mt-0.5">Artist</p>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {(activeFilter === 'all' || activeFilter === 'playlists') && results.playlists.length > 0 && (
                <div>
                  <div className="flex items-center gap-2 mb-3">
                    <ListMusic className="w-4 h-4 text-blue-400" />
                    <h3 className="text-lg font-bold text-white">Playlists</h3>
                  </div>
                  <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                    {results.playlists.map((playlist) => (
                      <div
                        key={playlist.id}
                        onClick={() => {
                          setQuery(playlist.title);
                          performSearch(playlist.title);
                        }}
                        className="p-3 rounded-2xl bg-surface-light hover:bg-surface-elevated cursor-pointer transition-all border border-white/5"
                      >
                        <img src={playlist.coverUrl} alt={playlist.title} className="aspect-square rounded-xl object-cover mb-2" />
                        <p className="text-sm font-semibold text-white truncate">{playlist.title}</p>
                        <p className="text-xs text-gray-400 truncate">{playlist.subtitle}</p>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {results.tracks.length === 0 && results.artists.length === 0 && (
                <div className="py-16 text-center text-gray-400">
                  <p className="text-base font-semibold">No results found for "{query}"</p>
                  <p className="text-xs text-gray-500 mt-1">Try searching for keywords like "electronic", "rock", "pop", or "remix".</p>
                </div>
              )}
            </>
          )}
        </div>
      ) : (
        <div className="space-y-8">
          <div>
            <h3 className="text-lg font-bold text-white mb-3">Explore Categories</h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <HeroBrowseCard
                title="Music & Trending"
                gradient="bg-gradient-to-br from-pink-600 to-rose-700"
                imageUrl="https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=300"
                onClick={() => handleHeroClick('Trending')}
              />
              <HeroBrowseCard
                title="Electronic & House"
                gradient="bg-gradient-to-br from-purple-700 to-indigo-800"
                imageUrl="https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=300"
                onClick={() => handleHeroClick('Electronic')}
              />
              <HeroBrowseCard
                title="Hip-Hop & Rap"
                gradient="bg-gradient-to-br from-amber-600 to-red-600"
                imageUrl="https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=300"
                onClick={() => handleHeroClick('Hip-Hop')}
              />
              <HeroBrowseCard
                title="Chill & Lo-Fi Beats"
                gradient="bg-gradient-to-br from-teal-600 to-emerald-700"
                imageUrl="https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=300"
                onClick={() => handleHeroClick('Lofi')}
              />
            </div>
          </div>

          <div>
            <h3 className="text-lg font-bold text-white mb-3">Discover Something New</h3>
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-3">
              {[
                { tag: '#electronic', img: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=300' },
                { tag: '#pop hits', img: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=300' },
                { tag: '#synthwave', img: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=300' },
                { tag: '#rock', img: 'https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?w=300' },
                { tag: '#lofi study', img: 'https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=300' },
                { tag: '#remix', img: 'https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=300' },
              ].map((item, idx) => (
                <div
                  key={idx}
                  onClick={() => handleHeroClick(item.tag.replace('#', ''))}
                  className="group relative aspect-[3/4] rounded-2xl overflow-hidden cursor-pointer p-3 flex flex-col justify-between shadow-lg hover:scale-105 transition-transform"
                >
                  <img src={item.img} alt={item.tag} className="absolute inset-0 w-full h-full object-cover group-hover:scale-110 transition-transform duration-500" />
                  <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent" />
                  <span className="relative z-10 text-[11px] font-bold px-2 py-0.5 rounded-full bg-white/20 backdrop-blur-md text-white w-max">
                    Trending
                  </span>
                  <span className="relative z-10 text-sm font-bold text-white">
                    {item.tag}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};