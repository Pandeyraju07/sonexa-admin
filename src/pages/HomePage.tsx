import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, TrendingUp, Compass, Flame, Play, Mic, Radio, Headphones, Globe, BookOpen, ShieldAlert, Cpu, Briefcase, Smile, Heart, Zap } from 'lucide-react';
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
  language?: string;
  followerCount?: string;
  episodeAudioUrl?: string;
  episodeTitle?: string;
  durationLabel?: string;
}

const PODCAST_LANGUAGES = [
  { code: 'hindi', name: 'Hindi', native: 'à¤¹à¤¿à¤¨à¥à¤¦à¥€' },
  { code: 'all', name: 'All', native: 'All' },
  { code: 'english', name: 'English', native: 'English' },
  { code: 'tamil', name: 'Tamil', native: 'à®¤à®®à®¿à®´à¯' },
  { code: 'telugu', name: 'Telugu', native: 'à°¤à±†à°²à±à°—à±' },
  { code: 'bengali', name: 'Bengali', native: 'à¦¬à¦¾à¦‚à¦²à¦¾' },
  { code: 'marathi', name: 'Marathi', native: 'à¤®à¤°à¤¾à¤ à¥€' },
  { code: 'punjabi', name: 'Punjabi', native: 'à¨ªà©°à¨œà¨¾à¨¬à©€' },
  { code: 'spanish', name: 'Spanish', native: 'EspaÃ±ol' },
  { code: 'german', name: 'German', native: 'Deutsch' },
  { code: 'japanese', name: 'Japanese', native: 'æ—¥æœ¬èªž' },
];

const PODCAST_CATEGORIES = [
  { id: 'comedy', name: 'Comedy', icon: Smile, color: 'from-amber-600 to-amber-950' },
  { id: 'news', name: 'News', icon: Radio, color: 'from-sky-600 to-sky-950' },
  { id: 'business', name: 'Business', icon: Briefcase, color: 'from-emerald-600 to-emerald-950' },
  { id: 'technology', name: 'Technology', icon: Cpu, color: 'from-blue-600 to-blue-950' },
  { id: 'relationships', name: 'Relationships', icon: Heart, color: 'from-pink-600 to-pink-950' },
  { id: 'motivation', name: 'Motivation', icon: Zap, color: 'from-orange-600 to-orange-950' },
  { id: 'true_crime', name: 'True Crime', icon: ShieldAlert, color: 'from-red-600 to-red-950' },
  { id: 'stories', name: 'Stories', icon: BookOpen, color: 'from-teal-600 to-teal-950' },
];

export const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { playTrack } = usePlayer();
  const [activeTab, setActiveTab] = useState<'music' | 'podcasts'>('music');
  const [selectedLanguage, setSelectedLanguage] = useState('hindi');
  const [selectedPodcastCategory, setSelectedPodcastCategory] = useState('All');
  const [trendingTracks, setTrendingTracks] = useState<Track[]>([]);
  const [quickAccess, setQuickAccess] = useState<Track[]>([]);
  const [genres, setGenres] = useState<Genre[]>([]);
  const [podcasts, setPodcasts] = useState<PodcastItem[]>([]);
  const [continueEpisode, setContinueEpisode] = useState<PodcastItem | null>(null);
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
        const query = selectedLanguage === 'all'
          ? (selectedPodcastCategory === 'All' ? 'top popular podcasts' : `${selectedPodcastCategory} podcast`)
          : `${selectedLanguage} ${selectedPodcastCategory === 'All' ? 'podcast' : selectedPodcastCategory}`;

        const resp = await fetch(`https://itunes.apple.com/search?term=${encodeURIComponent(query)}&media=podcast&entity=podcast&limit=18`);
        const data = await resp.json();
        const results = (data.results || []).map((r: any) => ({
          id: String(r.collectionId),
          title: r.collectionName || 'Podcast Show',
          host: r.artistName || 'Host',
          coverUrl: r.artworkUrl600 || r.artworkUrl100 || '',
          category: r.primaryGenreName || 'Podcasts',
          language: selectedLanguage.toUpperCase(),
          followerCount: '180K',
        }));

        // Guarantee TRS Hindi if Hindi
        if (selectedLanguage === 'hindi' && !results.some((p: any) => p.id === '1542452346')) {
          results.unshift({
            id: '1542452346',
            title: 'The Ranveer Show (TRS à¤¹à¤¿à¤‚à¤¦à¥€)',
            host: 'BeerBiceps (Ranveer Allahbadia)',
            coverUrl: 'https://is1-ssl.mzstatic.com/image/thumb/Podcasts126/v4/4a/12/f9/4a12f915-0557-0a2a-281b-5e60d2ecb3fb/mza_16382103562699898858.jpg/600x600bb.jpg',
            category: 'Society & Culture',
            language: 'HINDI',
            followerCount: '2.4M',
          });
        }

        setPodcasts(results);

        // Fetch first show episode for continue listening
        if (results.length > 0) {
          try {
            const epResp = await fetch(`https://itunes.apple.com/lookup?id=${results[0].id}&entity=podcastEpisode&limit=1`);
            const epData = await epResp.json();
            const firstEp = epData.results?.find((x: any) => x.wrapperType === 'podcastEpisode');
            if (firstEp && firstEp.episodeUrl) {
              setContinueEpisode({
                id: String(firstEp.trackId || results[0].id),
                title: results[0].title,
                host: results[0].host,
                coverUrl: firstEp.artworkUrl600 || results[0].coverUrl,
                category: results[0].category,
                episodeTitle: firstEp.trackName || 'Latest Episode',
                episodeAudioUrl: firstEp.episodeUrl,
                durationLabel: `${Math.round((firstEp.trackTimeMillis || 1800000) / 60000)} min`,
              });
            }
          } catch (e) {}
        }
      } catch (err) {
        console.error('Failed to load podcasts', err);
      } finally {
        setPodcastLoading(false);
      }
    }
    loadPodcasts();
  }, [selectedLanguage, selectedPodcastCategory]);

  const handlePlayPodcast = async (item: PodcastItem) => {
    try {
      if (item.episodeAudioUrl) {
        playTrack({
          id: item.id,
          title: item.episodeTitle || item.title,
          artist: item.host,
          album: item.title,
          audioUrl: item.episodeAudioUrl,
          coverUrl: item.coverUrl,
          durationMs: 1800000,
          provider: 'podcast',
          
        });
        return;
      }

      const lookup = await fetch(`https://itunes.apple.com/lookup?id=${item.id}&entity=podcastEpisode&limit=1`);
      const data = await lookup.json();
      const ep = data.results?.find((x: any) => x.wrapperType === 'podcastEpisode');
      if (ep && ep.episodeUrl) {
        playTrack({
          id: String(ep.trackId || item.id),
          title: ep.trackName || item.title,
          artist: item.host,
          album: item.title,
          audioUrl: ep.episodeUrl,
          coverUrl: item.coverUrl,
          durationMs: Math.round(ep.trackTimeMillis || 1800000),
          provider: 'podcast',
          
        });
      }
    } catch (err) {
      console.error('Failed to play episode', err);
    }
  };

  return (
    <div className="space-y-8 pb-16">
      {/* Top Segmented Content Switcher */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-extrabold tracking-tight text-white">Good evening</h1>
          <p className="text-sm text-zinc-400">Listen to something interesting</p>
        </div>

        {/* [ Music ] [ Podcasts ] Pill Switcher */}
        <div className="flex items-center gap-1 bg-zinc-900/90 border border-zinc-800 p-1 rounded-full shadow-inner">
          <button
            onClick={() => setActiveTab('music')}
            className={`px-5 py-2 rounded-full text-sm font-semibold transition-all duration-200 ${
              activeTab === 'music'
                ? 'bg-emerald-500 text-black shadow-md'
                : 'text-zinc-400 hover:text-white'
            }`}
          >
            Music
          </button>
          <button
            onClick={() => setActiveTab('podcasts')}
            className={`px-5 py-2 rounded-full text-sm font-semibold transition-all duration-200 ${
              activeTab === 'podcasts'
                ? 'bg-purple-600 text-white shadow-md'
                : 'text-zinc-400 hover:text-white'
            }`}
          >
            Podcasts
          </button>
        </div>
      </div>

      {activeTab === 'music' ? (
        /* MUSIC EXPERIENCE */
        <>
          {/* Quick Access Grid */}
          <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
            {quickAccess.map((track) => (
              <div
                key={track.id}
                onClick={() => playTrack(track, quickAccess)}
                className="flex items-center gap-3 bg-zinc-900/60 hover:bg-zinc-800/80 border border-zinc-800/50 rounded-lg p-2.5 transition group cursor-pointer"
              >
                <img
                  src={track.coverUrl || '/placeholder.png'}
                  alt={track.title}
                  className="w-12 h-12 rounded object-cover shadow"
                />
                <div className="flex-1 min-w-0">
                  <h3 className="text-sm font-bold text-white truncate">{track.title}</h3>
                  <p className="text-xs text-zinc-400 truncate">{track.artist}</p>
                </div>
                <button className="w-10 h-10 rounded-full bg-emerald-500 text-black flex items-center justify-center opacity-0 group-hover:opacity-100 transition shadow-lg shrink-0">
                  <Play size={18} fill="currentColor" />
                </button>
              </div>
            ))}
          </div>

          {/* Trending Music */}
          <section className="space-y-4">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Flame className="text-amber-500" size={22} />
                <h2 className="text-xl font-bold text-white">Trending Right Now</h2>
              </div>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
              {trendingTracks.slice(0, 12).map((track) => (
                <MediaCard
                  key={track.id}
                  track={track}
                  queueContext={trendingTracks}
                />
              ))}
            </div>
          </section>

          {/* Track List Section */}
          <section className="space-y-4">
            <h2 className="text-xl font-bold text-white">Recommended Songs</h2>
            <div className="space-y-1">
              {trendingTracks.slice(12, 22).map((track, idx) => (
                <TrackRow
                  key={track.id}
                  index={idx + 1}
                  track={track}
                  queueContext={trendingTracks}
                />
              ))}
            </div>
          </section>
        </>
      ) : (
        /* PODCAST ECOSYSTEM EXPERIENCE */
        <div className="space-y-8">
          {/* Continue Listening Card */}
          {continueEpisode && (
            <section className="space-y-3">
              <h2 className="text-lg font-bold text-white flex items-center gap-2">
                <Headphones className="text-purple-400" size={20} />
                Continue Listening
              </h2>
              <div
                onClick={() => handlePlayPodcast(continueEpisode)}
                className="flex items-center justify-between bg-purple-950/30 border border-purple-800/40 rounded-2xl p-4 hover:border-purple-600/60 transition cursor-pointer group"
              >
                <div className="flex items-center gap-4 min-w-0">
                  <img
                    src={continueEpisode.coverUrl}
                    alt={continueEpisode.title}
                    className="w-16 h-16 rounded-xl object-cover shadow-lg"
                  />
                  <div className="min-w-0">
                    <span className="text-xs font-bold text-purple-400 tracking-wide uppercase">
                      {continueEpisode.title}
                    </span>
                    <h3 className="text-base font-bold text-white truncate group-hover:text-purple-300 transition">
                      {continueEpisode.episodeTitle}
                    </h3>
                    <div className="flex items-center gap-3 mt-1 text-xs text-zinc-400">
                      <span>{continueEpisode.durationLabel} remaining</span>
                      <span>â€¢</span>
                      <div className="w-28 h-1.5 bg-zinc-800 rounded-full overflow-hidden">
                        <div className="w-[42%] h-full bg-purple-500 rounded-full" />
                      </div>
                      <span>42%</span>
                    </div>
                  </div>
                </div>

                <button className="w-12 h-12 rounded-full bg-white text-black flex items-center justify-center shadow-lg group-hover:scale-105 transition shrink-0 ml-4">
                  <Play size={20} fill="currentColor" />
                </button>
              </div>
            </section>
          )}

          {/* Explore by Language */}
          <section className="space-y-3">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-bold text-white flex items-center gap-2">
                <Globe className="text-purple-400" size={20} />
                Explore by Language
              </h2>
            </div>
            <div className="flex items-center gap-2 overflow-x-auto pb-2 scrollbar-none">
              {PODCAST_LANGUAGES.map((lang) => {
                const isSelected = selectedLanguage === lang.code;
                return (
                  <button
                    key={lang.code}
                    onClick={() => setSelectedLanguage(lang.code)}
                    className={`px-4 py-2 rounded-full text-xs font-bold shrink-0 transition-all ${
                      isSelected
                        ? 'bg-purple-600 text-white shadow-md'
                        : 'bg-zinc-900 border border-zinc-800 text-zinc-300 hover:border-zinc-700'
                    }`}
                  >
                    {lang.name} {lang.name !== lang.native ? `(${lang.native})` : ''}
                  </button>
                );
              })}
            </div>
          </section>

          {/* Trending Podcasts Carousel */}
          <section className="space-y-4">
            <h2 className="text-xl font-bold text-white">Trending Shows</h2>
            {podcastLoading ? (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {[...Array(6)].map((_, i) => (
                  <div key={i} className="space-y-2 animate-pulse">
                    <div className="aspect-square bg-zinc-900 rounded-2xl" />
                    <div className="h-4 bg-zinc-900 rounded w-3/4" />
                    <div className="h-3 bg-zinc-900 rounded w-1/2" />
                  </div>
                ))}
              </div>
            ) : (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {podcasts.map((show) => (
                  <div
                    key={show.id}
                    onClick={() => handlePlayPodcast(show)}
                    className="bg-zinc-900/60 hover:bg-zinc-800/80 border border-zinc-800/50 rounded-2xl p-3 space-y-3 transition cursor-pointer group"
                  >
                    <div className="relative aspect-square rounded-xl overflow-hidden bg-zinc-950">
                      <img
                        src={show.coverUrl}
                        alt={show.title}
                        className="w-full h-full object-cover group-hover:scale-105 transition duration-300"
                      />
                      <button className="absolute bottom-2 right-2 w-10 h-10 rounded-full bg-white text-black flex items-center justify-center opacity-0 group-hover:opacity-100 transition shadow-xl">
                        <Play size={18} fill="currentColor" />
                      </button>
                    </div>
                    <div>
                      <h3 className="text-sm font-bold text-white truncate group-hover:text-purple-400 transition">
                        {show.title}
                      </h3>
                      <p className="text-xs text-zinc-400 truncate mt-0.5">{show.host}</p>
                      <span className="inline-block mt-2 px-2 py-0.5 bg-purple-950/80 border border-purple-800/50 rounded text-[10px] font-semibold text-purple-300">
                        {show.category}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>

          {/* Explore Categories Visual Tiles */}
          <section className="space-y-4">
            <h2 className="text-xl font-bold text-white">Explore Categories</h2>
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
              {PODCAST_CATEGORIES.map((cat) => {
                const IconComponent = cat.icon;
                return (
                  <div
                    key={cat.id}
                    onClick={() => setSelectedPodcastCategory(cat.name)}
                    className={`h-20 rounded-xl bg-gradient-to-r ${cat.color} border border-white/10 p-4 flex items-center justify-between hover:scale-[1.02] transition cursor-pointer shadow-lg`}
                  >
                    <span className="text-base font-bold text-white">{cat.name}</span>
                    <IconComponent className="text-white/70" size={24} />
                  </div>
                );
              })}
            </div>
          </section>
        </div>
      )}
    </div>
  );
};