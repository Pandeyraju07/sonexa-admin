import React from 'react';
import { 
  ChevronDown, 
  Play, 
  Pause, 
  SkipBack, 
  SkipForward, 
  Shuffle, 
  Repeat, 
  Repeat1, 
  Heart, 
  MessageSquare, 
  ListMusic, 
  Cast, 
  MoreHorizontal, 
  MoreVertical, 
  Menu, 
  ChevronUp 
} from 'lucide-react';
import { usePlayer } from '../../context/PlayerContext';

export const FullScreenPlayerModal: React.FC = () => {
  const {
    currentTrack,
    isPlaying,
    currentTime,
    duration,
    repeatMode,
    isShuffled,
    isFullScreenOpen,
    setFullScreenOpen,
    togglePlay,
    seek,
    playNext,
    playPrevious,
    toggleShuffle,
    toggleRepeat,
    toggleFavorite,
    isLiked,
    setQueueOpen,
    queue,
    queueIndex,
    playTrack
  } = usePlayer();

  if (!isFullScreenOpen || !currentTrack) return null;

  const formatTime = (sec: number) => {
    if (isNaN(sec)) return '0:00';
    const m = Math.floor(sec / 60);
    const s = Math.floor(sec % 60);
    return `${m}:${s < 10 ? '0' : ''}${s}`;
  };

  const progressPercent = duration > 0 ? (currentTime / duration) * 100 : 0;
  const liked = isLiked(currentTrack.id);
  const upNextTracks = queue.slice(queueIndex + 1, queueIndex + 4);

  return (
    <div className="fixed inset-0 z-50 bg-gradient-to-b from-[#170C28] via-[#0E061A] to-[#07030C] flex flex-col justify-between p-4 sm:p-6 md:p-8 animate-fade-in overflow-y-auto select-none">
      
      {/* 1. TOP HEADER */}
      <div className="flex items-center justify-between max-w-md mx-auto w-full">
        <button
          onClick={() => setFullScreenOpen(false)}
          className="p-2 text-white hover:text-gray-300 transition-colors"
        >
          <ChevronDown className="w-7 h-7" />
        </button>

        <div className="text-center">
          <p className="text-[10px] uppercase font-bold tracking-widest text-[#9E98AB]">
            Playing From
          </p>
          <p className="text-sm font-bold text-white truncate max-w-[200px]">
            {currentTrack.album || 'Daily Mix 1'}
          </p>
        </div>

        <button
          onClick={() => setQueueOpen(true)}
          className="p-2 text-white hover:text-gray-300 transition-colors"
        >
          <MoreVertical className="w-5 h-5" />
        </button>
      </div>

      {/* 2. CENTER CONTENT (Art, Title, Scrubber, Controls, Utilities) */}
      <div className="flex flex-col items-center justify-center max-w-md mx-auto w-full my-auto space-y-5">
        
        {/* Album Artwork Card */}
        <div className="w-64 h-64 sm:w-80 sm:h-80 rounded-[28px] overflow-hidden shadow-2xl shadow-black/80 bg-[#1F182E] border border-white/5">
          <img
            src={currentTrack.coverUrl}
            alt={currentTrack.title}
            className="w-full h-full object-cover"
          />
        </div>

        {/* Track Title, Artist & Spotify Green Heart */}
        <div className="w-full flex items-center justify-between pt-1">
          <div className="min-w-0 pr-4">
            <h2 className="text-xl sm:text-2xl font-bold text-white truncate tracking-tight">
              {currentTrack.title}
            </h2>
            <p className="text-sm sm:text-base text-[#AFA9BB] truncate mt-0.5">
              {currentTrack.artist}
            </p>
          </div>
          <button
            onClick={() => toggleFavorite(currentTrack)}
            className="p-2 text-gray-400 hover:text-white transition-colors flex-shrink-0"
          >
            <Heart
              className={`w-6 h-6 transition-all ${
                liked
                  ? 'fill-[#1ED760] text-[#1ED760] scale-110'
                  : 'text-[#AFA9BB] hover:text-white'
              }`}
            />
          </button>
        </div>

        {/* Sleek White Scrubber & Timestamps */}
        <div className="w-full space-y-1.5">
          <input
            type="range"
            min={0}
            max={duration || 100}
            value={currentTime}
            onChange={(e) => seek(Number(e.target.value))}
            className="w-full h-1 bg-white/20 rounded-lg appearance-none cursor-pointer"
            style={{
              background: `linear-gradient(to right, #FFFFFF ${progressPercent}%, rgba(255, 255, 255, 0.2) ${progressPercent}%)`,
            }}
          />
          <div className="flex items-center justify-between text-xs text-[#9E98AB] font-mono">
            <span>{formatTime(currentTime)}</span>
            <span>{formatTime(duration)}</span>
          </div>
        </div>

        {/* Main Playback Controls */}
        <div className="w-full flex items-center justify-between px-1">
          <button
            onClick={toggleShuffle}
            className={`p-2 transition-colors ${
              isShuffled ? 'text-[#1ED760]' : 'text-[#9E98AB] hover:text-white'
            }`}
          >
            <Shuffle className="w-5 h-5" />
          </button>

          <button
            onClick={playPrevious}
            className="p-2 text-white hover:text-gray-300 transition-colors"
          >
            <SkipBack className="w-8 h-8 fill-current" />
          </button>

          {/* Hero Pure White Circular Play/Pause Button */}
          <button
            onClick={togglePlay}
            className="w-16 h-16 rounded-full bg-white text-black flex items-center justify-center shadow-xl shadow-white/20 hover:scale-105 active:scale-95 transition-all"
          >
            {isPlaying ? (
              <Pause className="w-7 h-7 fill-black text-black" />
            ) : (
              <Play className="w-7 h-7 fill-black text-black ml-0.5" />
            )}
          </button>

          <button
            onClick={playNext}
            className="p-2 text-white hover:text-gray-300 transition-colors"
          >
            <SkipForward className="w-8 h-8 fill-current" />
          </button>

          <button
            onClick={toggleRepeat}
            className={`p-2 relative flex flex-col items-center transition-colors ${
              repeatMode !== 'off' ? 'text-[#1ED760]' : 'text-[#9E98AB] hover:text-white'
            }`}
          >
            {repeatMode === 'one' ? (
              <Repeat1 className="w-5 h-5" />
            ) : (
              <Repeat className="w-5 h-5" />
            )}
            {repeatMode !== 'off' && (
              <span className="w-1 h-1 bg-[#1ED760] rounded-full mt-0.5" />
            )}
          </button>
        </div>

        {/* 4 Utility Action Icons with Labels */}
        <div className="w-full flex items-center justify-around pt-2 text-[#9E98AB]">
          <button
            onClick={() => alert('Lyrics feature synchronized with track')}
            className="flex flex-col items-center gap-1 hover:text-white transition-colors"
          >
            <MessageSquare className="w-5 h-5" />
            <span className="text-[11px]">Lyrics</span>
          </button>

          <button
            onClick={() => {
              setFullScreenOpen(false);
              setQueueOpen(true);
            }}
            className="flex flex-col items-center gap-1 hover:text-white transition-colors"
          >
            <ListMusic className="w-5 h-5" />
            <span className="text-[11px]">Queue</span>
          </button>

          <button
            onClick={() => alert('Connect Cast / Bluetooth Speakers')}
            className="flex flex-col items-center gap-1 hover:text-white transition-colors"
          >
            <Cast className="w-5 h-5" />
            <span className="text-[11px]">Device</span>
          </button>

          <button
            onClick={() => {
              setFullScreenOpen(false);
              setQueueOpen(true);
            }}
            className="flex flex-col items-center gap-1 hover:text-white transition-colors"
          >
            <MoreHorizontal className="w-5 h-5" />
            <span className="text-[11px]">More</span>
          </button>
        </div>
      </div>

      {/* 3. "UP NEXT" DOCKED BOTTOM CARD */}
      <div className="max-w-md mx-auto w-full mt-3">
        <div className="rounded-t-3xl bg-[#181324] border border-[#282038] p-4 space-y-3 shadow-2xl">
          <div 
            onClick={() => {
              setFullScreenOpen(false);
              setQueueOpen(true);
            }}
            className="flex items-center gap-2 cursor-pointer text-[#9E98AB] hover:text-white transition-colors"
          >
            <ChevronUp className="w-4 h-4" />
            <span className="text-[11px] font-bold uppercase tracking-wider">
              Up Next
            </span>
          </div>

          <div className="space-y-2">
            {(upNextTracks.length > 0 ? upNextTracks : queue.slice(0, 3)).map((t, idx) => (
              <div
                key={`${t.id}-${idx}`}
                onClick={() => playTrack(t)}
                className="flex items-center justify-between p-1.5 rounded-xl hover:bg-white/5 cursor-pointer transition-colors group"
              >
                <div className="flex items-center gap-3 min-w-0 flex-1">
                  <img
                    src={t.coverUrl}
                    alt={t.title}
                    className="w-10 h-10 rounded-lg object-cover flex-shrink-0"
                  />
                  <div className="min-w-0 pr-2">
                    <p className="text-xs font-semibold text-white truncate group-hover:text-[#1ED760]">
                      {t.title}
                    </p>
                    <p className="text-[11px] text-[#9E98AB] truncate">
                      {t.artist}
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-2 text-[#6B6578]">
                  <Menu className="w-4 h-4" />
                  <MoreVertical className="w-4 h-4" />
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};