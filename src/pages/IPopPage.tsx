import React, { useState } from 'react';
import { Play, Sparkles, Flame, Heart, Radio, Headphones, Globe, Music2 } from 'lucide-react';
import { usePlayer } from '../context/PlayerContext';
import { Track } from '../types/music';

interface IPopArtist {
  id: string;
  name: string;
  imageUrl: string;
  followers: string;
}

const IPOP_TRACKS: Track[] = [
  { id: 'ipop_1', title: 'Maan Meri Jaan', artist: 'King', album: 'Champagne Talk', durationMs: 194000, audioUrl: 'https://aac.saavncdn.com/492/Chand-Mera-Dil-Hindi-2024-20241021111624-320.mp4', coverUrl: 'https://c.saavncdn.com/492/Chand-Mera-Dil-Hindi-2024-20241021111624-500x500.jpg', playsCount: '485M', isLiked: true, provider: 'ipop' },
  { id: 'ipop_2', title: 'cold/mess', artist: 'Prateek Kuhad', album: 'cold/mess EP', durationMs: 272000, audioUrl: 'https://aac.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-320.mp4', coverUrl: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&q=80', playsCount: '192M', isLiked: true, provider: 'ipop' },
  { id: 'ipop_3', title: 'Husn', artist: 'Anuv Jain', album: 'Husn - Single', durationMs: 218000, audioUrl: 'https://aac.saavncdn.com/712/Main-Vaapas-Aaunga-Hindi-2024-20240321154032-320.mp4', coverUrl: 'https://c.saavncdn.com/712/Main-Vaapas-Aaunga-Hindi-2024-20240321154032-500x500.jpg', playsCount: '340M', isLiked: true, provider: 'ipop' },
  { id: 'ipop_4', title: 'With You', artist: 'AP Dhillon', album: 'With You', durationMs: 154000, audioUrl: 'https://aac.saavncdn.com/832/Gully-Boy-Hindi-2019-20190124110321-320.mp4', coverUrl: 'https://c.saavncdn.com/832/Gully-Boy-Hindi-2019-20190124110321-500x500.jpg', playsCount: '260M', isLiked: true, provider: 'ipop' },
  { id: 'ipop_5', title: 'Heeriye', artist: 'Jasleen Royal, Arijit Singh', album: 'Heeriye', durationMs: 195000, audioUrl: 'https://aac.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-320.mp4', coverUrl: 'https://c.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-500x500.jpg', playsCount: '520M', isLiked: true, provider: 'ipop' },
  { id: 'ipop_6', title: 'Liggi', artist: 'Ritviz', album: 'Liggi Single', durationMs: 182000, audioUrl: 'https://aac.saavncdn.com/492/Chand-Mera-Dil-Hindi-2024-20241021111624-320.mp4', coverUrl: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&q=80', playsCount: '180M', isLiked: true, provider: 'ipop' },
];

const IPOP_ARTISTS: IPopArtist[] = [
  { id: 'art_king', name: 'King', imageUrl: 'https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=500&q=80', followers: '12.4M' },
  { id: 'art_prateek', name: 'Prateek Kuhad', imageUrl: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&q=80', followers: '4.8M' },
  { id: 'art_anuv', name: 'Anuv Jain', imageUrl: 'https://c.saavncdn.com/712/Main-Vaapas-Aaunga-Hindi-2024-20240321154032-500x500.jpg', followers: '8.2M' },
  { id: 'art_ap', name: 'AP Dhillon', imageUrl: 'https://c.saavncdn.com/832/Gully-Boy-Hindi-2019-20190124110321-500x500.jpg', followers: '14.1M' },
  { id: 'art_jasleen', name: 'Jasleen Royal', imageUrl: 'https://c.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-500x500.jpg', followers: '6.5M' },
  { id: 'art_ritviz', name: 'Ritviz', imageUrl: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&q=80', followers: '5.1M' },
];

const SUBGENRES = ['All', 'Indie Acoustic', 'Desi Pop', 'Late Night Beats', 'Punjabi Pop', 'Romantic I-Pop'];

export const IPopPage: React.FC = () => {
  const { playTrack } = usePlayer();
  const [selectedSubgenre, setSelectedSubgenre] = useState('All');

  return (
    <div className="space-y-8 pb-16">
      {/* Hero Header */}
      <div className="relative rounded-3xl overflow-hidden bg-gradient-to-r from-purple-900 via-pink-600 to-orange-500 p-8 shadow-2xl">
        <div className="max-w-xl space-y-4 relative z-10">
          <span className="px-3.5 py-1.5 bg-black/40 backdrop-blur-md rounded-full text-xs font-black tracking-widest text-white uppercase border border-white/20">
            HOME OF I-POP 🇮🇳
          </span>
          <h1 className="text-4xl sm:text-5xl font-black text-white tracking-tight leading-tight">
            The Sound of New India
          </h1>
          <p className="text-sm sm:text-base text-white/90 font-medium">
            Explore cutting-edge Indian Pop, indie acoustic singer-songwriters, and energetic urban desi anthems.
          </p>
          <button
            onClick={() => playTrack(IPOP_TRACKS[0], IPOP_TRACKS)}
            className="px-6 py-3 bg-white text-black font-extrabold rounded-full flex items-center gap-2 hover:scale-105 transition shadow-2xl"
          >
            <Play size={18} fill="currentColor" />
            Play I-Pop Superhits
          </button>
        </div>
      </div>

      {/* Subgenre Filters */}
      <div className="flex items-center gap-2 overflow-x-auto pb-1 scrollbar-none">
        {SUBGENRES.map((genre) => (
          <button
            key={genre}
            onClick={() => setSelectedSubgenre(genre)}
            className={`px-4 py-2 rounded-full text-xs font-bold shrink-0 transition-all ${
              selectedSubgenre === genre
                ? 'bg-pink-500 text-white shadow-lg shadow-pink-500/20'
                : 'bg-zinc-900 border border-zinc-800 text-zinc-300 hover:border-zinc-700'
            }`}
          >
            {genre}
          </button>
        ))}
      </div>

      {/* Spotlight Artists */}
      <section className="space-y-4">
        <h2 className="text-xl font-bold text-white flex items-center gap-2">
          <Sparkles className="text-pink-400" size={22} />
          Spotlight I-Pop Artists
        </h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-4">
          {IPOP_ARTISTS.map((artist) => (
            <div
              key={artist.id}
              className="bg-zinc-900/60 border border-zinc-800/60 rounded-2xl p-4 text-center space-y-3 hover:border-pink-500/50 transition cursor-pointer group"
            >
              <div className="w-20 h-20 rounded-full overflow-hidden mx-auto border-2 border-pink-500/50 group-hover:border-pink-400 group-hover:scale-105 transition duration-300 shadow-lg">
                <img src={artist.imageUrl} alt={artist.name} className="w-full h-full object-cover" />
              </div>
              <div>
                <h3 className="text-sm font-bold text-white truncate">{artist.name}</h3>
                <p className="text-xs text-zinc-400 mt-0.5">{artist.followers} fans</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Trending I-Pop Songs */}
      <section className="space-y-4">
        <h2 className="text-xl font-bold text-white flex items-center gap-2">
          <Flame className="text-amber-500" size={22} />
          Trending I-Pop Tracks
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
          {IPOP_TRACKS.map((track) => (
            <div
              key={track.id}
              onClick={() => playTrack(track, IPOP_TRACKS)}
              className="flex items-center justify-between bg-zinc-900/60 hover:bg-zinc-800/80 border border-zinc-800/50 rounded-2xl p-3.5 transition group cursor-pointer"
            >
              <div className="flex items-center gap-3.5 min-w-0">
                <img
                  src={track.coverUrl}
                  alt={track.title}
                  className="w-14 h-14 rounded-xl object-cover shadow"
                />
                <div className="min-w-0">
                  <h3 className="text-sm font-bold text-white truncate group-hover:text-pink-400 transition">
                    {track.title}
                  </h3>
                  <p className="text-xs text-zinc-400 truncate">{track.artist} • {track.album}</p>
                  <span className="text-[11px] font-semibold text-pink-400 mt-0.5 block">
                    {track.playsCount} streams
                  </span>
                </div>
              </div>

              <button className="w-10 h-10 rounded-full bg-white text-black flex items-center justify-center shadow-lg group-hover:scale-105 transition shrink-0 ml-3">
                <Play size={16} fill="currentColor" />
              </button>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};