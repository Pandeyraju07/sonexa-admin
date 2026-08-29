import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, TrendingUp, Compass, Flame, Play, Mic, Radio, Headphones } from 'lucide-react';
import { Track, Genre } from '../types/music';
import { musicApi } from '../services/api';
import { usePlayer } from '../context/PlayerContext';
import { MediaCard } from '../components/cards/MediaCard';
import { TrackRow } from '../components/cards/TrackRow';

interface PodcastItem {
  id: string;
  title: string;
  host: string;
  coverUrl: string;
  category: string;
  episodeAudioUrl?: string;
  episodeTitle?: string;
}

const PODCAST_CATEGORIES = [
  'Hindi (हिंदी)', 'All', 'Hindi Stories', 'Technology', 'Business', 'Comedy', 'True Crime', 'Health', 'Science', 'News'
];

export const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { playTrack } = usePlayer();
  const [activeTab, setActiveTab] = useState<'music' | 'podcasts'>('music');
  const [selectedPodcastCategory, setSelectedPodcastCategory] = useState('All');
  const [trendingTracks, setTrendingTracks] = useState<Track[]>([]);
  const [quickAccess, setQuickAccess] = useState<Track[]>([]);
  const [genres, setGenres] = useState<Genre[]>([]);
  const [podcasts, setPodcasts] = useState<PodcastItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [podcastLoading, setPodcastLoading] = useState(false);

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

  useEffect(() => {
    async function loadPodcasts() {
      setPodcastLoading(true);
      try {
        const query = selectedPodcastCategory === 'All' ? 'top podcasts' : selectedPodcastCategory;
        const resp = await fetch(`https://itunes.apple.com/search?term=${encodeURIComponent(query)}&media=podcast&entity=podcast&limit=24`);
        const json = await resp.json();
        const list: PodcastItem[] = (json.results || []).map((p: any) => ({
          id: `pod_${p.collectionId}`,
          title: p.collectionName || 'Podcast Show',
          host: p.artistName || 'Creator',
          coverUrl: p.artworkUrl600 || p.artworkUrl100 || '',
          category: p.primaryGenreName || 'General',
        }));
        setPodcasts(list);
      } catch (e) {
        console.error('Failed to fetch podcasts', e);
      } finally {
        setPodcastLoading(false);
      }
    }
    if (activeTab === 'podcasts') {
      loadPodcasts();
    }
  }, [activeTab, selectedPodcastCategory]);

  const playPodcastShow = async (pod: PodcastItem) => {
    try {
      const rawId = pod.id.replace('pod_', '');
      const resp = await fetch(`https://itunes.apple.com/lookup?id=${rawId}&entity=podcastEpisode&limit=1`);
      const json = await resp.json();
      const ep = (json.results || []).find((r: any) => r.wrapperType === 'podcastEpisode');
      if (ep && ep.episodeUrl) {
        const tr: Track = {
          id: `ep_${ep.trackId || ep.episodeGuid || pod.id}`,
          title: ep.trackName || pod.title,
          artist: pod.host,
          album: pod.title,
          audioUrl: ep.episodeUrl,
          coverUrl: pod.coverUrl,
          durationMs: Math.floor((ep.trackTimeMillis || 1800000) / 1000),
          isLiked: false,
          playsCount: 'Podcast',
          provider: 'podcast',
          
        };
        playTrack(tr);
      }
    } catch (e) {
      console.error('Failed to play podcast episode', e);
    }
  };

  return (
    <div className="space-y-8 pb-12 animate-fade-in max-w-7xl mx-auto">
      
      {/* Top Filter Chips: Music / Podcasts */}
      <div className="flex items-center gap-3">
        <button
          onClick={() => setActiveTab('music')}
          className={`flex items-center gap-2 px-5 py-2.5 rounded-full font-bold text-sm transition-all ${
            activeTab === 'music'
              ? 'bg-primary text-white shadow-lg shadow-primary/30'
              : 'bg-white/5 text-gray-400 hover:text-white hover:bg-white/10'
          }`}
        >
          <Headphones className="w-4 h-4" />
          <span>Music</span>
        </button>
        <button
          onClick={() => setActiveTab('podcasts')}
          className={`flex items-center gap-2 px-5 py-2.5 rounded-full font-bold text-sm transition-all ${
            activeTab === 'podcasts'
              ? 'bg-purple-600 text-white shadow-lg shadow-purple-600/30'
              : 'bg-white/5 text-gray-400 hover:text-white hover:bg-white/10'
          }`}
        >
          <Mic className="w-4 h-4" />
          <span>Podcasts & Shows</span>
        </button>
      </div>

      {activeTab === 'music' ? (
        <>
          {/* Hero Banner */}
          <div className="relative rounded-3xl overflow-hidden bg-gradient-to-r from-primary/30 via-secondary/20 to-surface border border-white/10 p-6 sm:p-10 flex flex-col md:flex-row items-center justify-between gap-6 shadow-2xl">
            <div className="max-w-xl space-y-3 text-center md:text-left z-10">
              <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-primary/20 border border-primary/30 text-xs font-semibold text-primary">
                <Sparkles className="w-3.5 h-3.5" />
                <span>TuneFlow Decentralized Streaming</span>
              </div>
              <h2 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight leading-tight">
                Stream Millions of Real Tracks
              </h2>
              <p className="text-sm sm:text-base text-gray-300">
                Enjoy high-fidelity legal music, discover underground and verified artists, and sync your favorite tracks across web and mobile.
              </p>
              <div className="pt-2 flex flex-wrap items-center justify-center md:justify-start gap-3">
                <button
                  onClick={() => trendingTracks[0] && playTrack(trendingTracks[0], trendingTracks)}
                  className="flex items-center gap-2 bg-primary hover:bg-primary/90 text-white px-6 py-3 rounded-full font-bold shadow-lg shadow-primary/25 transition-transform hover:scale-105 active:scale-95"
                >
                  <Play className="w-5 h-5 fill-current" />
                  <span>Play Trending Now</span>
                </button>
                <button
                  onClick={() => navigate('/search')}
                  className="flex items-center gap-2 bg-white/10 hover:bg-white/20 text-white px-5 py-3 rounded-full font-semibold border border-white/10 transition-colors"
                >
                  <Compass className="w-4 h-4" />
                  <span>Explore Genres</span>
                </button>
              </div>
            </div>

            <div className="relative z-10 flex-shrink-0">
              <div className="w-48 h-48 sm:w-60 sm:h-60 rounded-2xl overflow-hidden shadow-2xl border-2 border-white/15 transform md:rotate-3 hover:rotate-0 transition-transform duration-300">
                <img
                  src={trendingTracks[0]?.coverUrl || 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=600'}
                  alt="Trending Track"
                  className="w-full h-full object-cover"
                />
              </div>
            </div>
          </div>

          {/* Quick Access */}
          {quickAccess.length > 0 && (
            <div className="space-y-4">
              <h3 className="text-xl font-bold text-white flex items-center gap-2">
                <span>Jump Back In</span>
              </h3>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                {quickAccess.map((track) => (
                  <div
                    key={track.id}
                    onClick={() => playTrack(track, quickAccess)}
                    className="flex items-center gap-3 p-2.5 rounded-xl bg-surface/70 hover:bg-surface border border-white/5 hover:border-primary/40 cursor-pointer group transition-all duration-200 shadow-md"
                  >
                    <img
                      src={track.coverUrl}
                      alt={track.title}
                      className="w-14 h-14 rounded-lg object-cover flex-shrink-0"
                    />
                    <div className="min-w-0 flex-1">
                      <p className="font-semibold text-white text-sm truncate group-hover:text-primary transition-colors">
                        {track.title}
                      </p>
                      <p className="text-xs text-gray-400 truncate">{track.artist}</p>
                    </div>
                    <button className="w-9 h-9 rounded-full bg-primary text-white flex items-center justify-center opacity-0 group-hover:opacity-100 group-hover:scale-105 transition-all shadow-md mr-1">
                      <Play className="w-4 h-4 fill-current ml-0.5" />
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Trending Grid */}
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-xl font-bold text-white flex items-center gap-2">
                <Flame className="w-5 h-5 text-red-500" />
                <span>Trending Worldwide</span>
              </h3>
              <button onClick={() => navigate('/search')} className="text-xs font-semibold text-primary hover:underline">
                View All
              </button>
            </div>

            {loading ? (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {Array.from({ length: 6 }).map((_, i) => (
                  <div key={i} className="aspect-square bg-surface rounded-2xl animate-pulse" />
                ))}
              </div>
            ) : (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {trendingTracks.slice(0, 12).map((track) => (
                  <MediaCard key={track.id} track={track} queueContext={trendingTracks} />
                ))}
              </div>
            )}
          </div>
        </>
      ) : (
        /* PODCASTS TAB */
        <div className="space-y-6 animate-fade-in">
          
          {/* Podcast Category Pills */}
          <div className="flex items-center gap-2.5 overflow-x-auto pb-1">
            {PODCAST_CATEGORIES.map((cat) => (
              <button
                key={cat}
                onClick={() => setSelectedPodcastCategory(cat)}
                className={`px-5 py-2 rounded-full text-xs sm:text-sm font-semibold transition-all whitespace-nowrap ${
                  selectedPodcastCategory === cat
                    ? 'bg-purple-600 text-white shadow-lg shadow-purple-600/30'
                    : 'bg-[#1F1A28] text-gray-300 hover:text-white hover:bg-[#282133]'
                }`}
              >
                {cat}
              </button>
            ))}
          </div>

          {/* Hero Featured Podcast Banner */}
          {podcasts.length > 0 && (
            <div className="relative rounded-3xl overflow-hidden bg-gradient-to-r from-purple-950/80 via-indigo-950/60 to-surface border border-white/10 p-6 sm:p-8 flex flex-col md:flex-row items-center justify-between gap-6 shadow-2xl">
              <div className="max-w-xl space-y-3 z-10">
                <span className="text-[10px] font-extrabold tracking-widest text-purple-300 uppercase px-2.5 py-1 rounded-md bg-purple-500/20 border border-purple-400/30">
                  Featured Podcast
                </span>
                <h3 className="text-2xl sm:text-3xl font-extrabold text-white">
                  {podcasts[0].title}
                </h3>
                <p className="text-sm text-gray-300 line-clamp-2">
                  Hosted by {podcasts[0].host} ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¢ Category: {podcasts[0].category}
                </p>
                <div className="pt-2">
                  <button
                    onClick={() => playPodcastShow(podcasts[0])}
                    className="flex items-center gap-2 bg-white text-black px-6 py-2.5 rounded-full font-bold shadow-lg hover:scale-105 transition-transform"
                  >
                    <Play className="w-4 h-4 fill-black ml-0.5" />
                    <span>Listen to Latest Episode</span>
                  </button>
                </div>
              </div>

              <div className="w-36 h-36 sm:w-44 sm:h-44 rounded-2xl overflow-hidden shadow-2xl border-2 border-white/20 flex-shrink-0">
                <img
                  src={podcasts[0].coverUrl}
                  alt={podcasts[0].title}
                  className="w-full h-full object-cover"
                />
              </div>
            </div>
          )}

          {/* Podcasts Grid */}
          <div className="space-y-4">
            <h3 className="text-xl font-bold text-white">
              Top Shows in {selectedPodcastCategory}
            </h3>

            {podcastLoading ? (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {Array.from({ length: 12 }).map((_, i) => (
                  <div key={i} className="aspect-square bg-surface rounded-2xl animate-pulse" />
                ))}
              </div>
            ) : (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {podcasts.map((pod) => (
                  <div
                    key={pod.id}
                    onClick={() => playPodcastShow(pod)}
                    className="group p-3 rounded-2xl bg-[#14101F] hover:bg-[#1C162B] border border-[#221B30] hover:border-purple-500/40 cursor-pointer transition-all duration-200 shadow-md flex flex-col justify-between"
                  >
                    <div className="aspect-square rounded-xl overflow-hidden mb-3 relative bg-[#1F182E]">
                      <img
                        src={pod.coverUrl}
                        alt={pod.title}
                        className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                      />
                      <button className="absolute bottom-2 right-2 w-9 h-9 rounded-full bg-white text-black flex items-center justify-center opacity-0 group-hover:opacity-100 group-hover:scale-105 transition-all shadow-xl">
                        <Play className="w-4 h-4 fill-black ml-0.5" />
                      </button>
                    </div>
                    <div>
                      <h4 className="text-sm font-bold text-white truncate group-hover:text-purple-400 transition-colors">
                        {pod.title}
                      </h4>
                      <p className="text-xs text-gray-400 truncate mt-0.5">
                        {pod.host}
                      </p>
                      <span className="inline-block text-[10px] text-purple-300/80 bg-purple-500/10 px-2 py-0.5 rounded-full mt-2">
                        {pod.category}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};