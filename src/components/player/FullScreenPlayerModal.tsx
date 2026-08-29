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
  Volume2, 
  VolumeX, 
  ListMusic 
} from 'lucide-react';
import { usePlayer } from '../../context/PlayerContext';

export const FullScreenPlayerModal: React.FC = () => {
  const {
    currentTrack,
    isPlaying,
    currentTime,
    duration,
    volume,
    isMuted,
    repeatMode,
    isShuffled,
    isFullScreenOpen,
    setFullScreenOpen,
    togglePlay,
    seek,
    setVolume,
    toggleMute,
    playNext,
    playPrevious,
    toggleShuffle,
    toggleRepeat,
    toggleFavorite,
    isLiked,
    setQueueOpen,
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

  return (
    <div className="fixed inset-0 z-50 bg-background/95 backdrop-blur-3xl flex flex-col justify-between p-6 md:p-12 animate-fade-in overflow-hidden">
      <div 
        className="absolute -top-40 -left-40 w-[600px] h-[600px] rounded-full blur-[140px] opacity-30 pointer-events-none"
        style={{ background: 'radial-gradient(circle, #7C3AED, #EC4899)' }}
      />

      <div className="flex items-center justify-between relative z-10">
        <button
          onClick={() => setFullScreenOpen(false)}
          className="p-3 rounded-full bg-white/5 hover:bg-white/10 text-white transition-colors"
        >
          <ChevronDown className="w-6 h-6" />
        </button>

        <div className="text-center">
          <p className="text-xs uppercase tracking-widest text-primary font-bold">Now Playing</p>
          <p className="text-sm font-semibold text-gray-300">Audius Catalog</p>
        </div>

        <button
          onClick={() => {
            setFullScreenOpen(false);
            setQueueOpen(true);
          }}
          className="p-3 rounded-full bg-white/5 hover:bg-white/10 text-white transition-colors"
        >
          <ListMusic className="w-6 h-6" />
        </button>
      </div>

      <div className="flex flex-col items-center justify-center my-auto max-w-lg mx-auto w-full relative z-10">
        <div className="w-64 h-64 sm:w-80 sm:h-80 md:w-96 md:h-96 rounded-2xl overflow-hidden shadow-2xl shadow-primary/20 border border-white/10 mb-8 transform hover:scale-[1.02] transition-transform duration-500">
          <img
            src={currentTrack.coverUrl}
            alt={currentTrack.title}
            className="w-full h-full object-cover"
          />
        </div>

        <div className="w-full flex items-center justify-between mb-6">
          <div className="min-w-0 pr-4">
            <h2 className="text-2xl sm:text-3xl font-bold text-white truncate tracking-tight">
              {currentTrack.title}
            </h2>
            <p className="text-base sm:text-lg text-gray-400 truncate mt-1">
              {currentTrack.artist}
            </p>
          </div>
          <button
            onClick={() => toggleFavorite(currentTrack)}
            className="p-3 rounded-full bg-white/5 hover:bg-white/10 transition-colors flex-shrink-0"
          >
            <Heart className={`w-6 h-6 ${liked ? 'fill-secondary text-secondary' : 'text-gray-300'}`} />
          </button>
        </div>

        <div className="w-full space-y-2 mb-6">
          <input
            type="range"
            min={0}
            max={duration || 100}
            value={currentTime}
            onChange={(e) => seek(Number(e.target.value))}
            className="w-full h-1.5 bg-surface-elevated rounded-lg appearance-none cursor-pointer"
            style={{
              background: `linear-gradient(to right, #7C3AED ${progressPercent}%, #282834 ${progressPercent}%)`,
            }}
          />
          <div className="flex items-center justify-between text-xs text-gray-400 font-mono">
            <span>{formatTime(currentTime)}</span>
            <span>{formatTime(duration)}</span>
          </div>
        </div>

        <div className="w-full flex items-center justify-between">
          <button
            onClick={toggleShuffle}
            className={`p-3 rounded-full transition-colors ${isShuffled ? 'text-primary bg-primary/20' : 'text-gray-400 hover:text-white'}`}
          >
            <Shuffle className="w-5 h-5" />
          </button>

          <button
            onClick={playPrevious}
            className="p-3 text-gray-300 hover:text-white transition-colors"
          >
            <SkipBack className="w-7 h-7 fill-current" />
          </button>

          <button
            onClick={togglePlay}
            className="w-16 h-16 rounded-full bg-primary hover:bg-primary-hover text-white flex items-center justify-center shadow-xl shadow-primary/40 hover:scale-105 active:scale-95 transition-all"
          >
            {isPlaying ? (
              <Pause className="w-8 h-8 fill-white" />
            ) : (
              <Play className="w-8 h-8 fill-white ml-1" />
            )}
          </button>

          <button
            onClick={playNext}
            className="p-3 text-gray-300 hover:text-white transition-colors"
          >
            <SkipForward className="w-7 h-7 fill-current" />
          </button>

          <button
            onClick={toggleRepeat}
            className={`p-3 rounded-full transition-colors ${repeatMode !== 'off' ? 'text-primary bg-primary/20' : 'text-gray-400 hover:text-white'}`}
          >
            {repeatMode === 'one' ? <Repeat1 className="w-4 h-4" /> : <Repeat className="w-4 h-4" />}
          </button>
        </div>
      </div>

      <div className="flex items-center justify-center gap-4 max-w-xs mx-auto w-full relative z-10">
        <button onClick={toggleMute} className="text-gray-400 hover:text-white">
          {isMuted ? <VolumeX className="w-5 h-5 text-red-400" /> : <Volume2 className="w-5 h-5" />}
        </button>
        <input
          type="range"
          min={0}
          max={1}
          step={0.01}
          value={isMuted ? 0 : volume}
          onChange={(e) => setVolume(Number(e.target.value))}
          className="w-full h-1 bg-surface-elevated rounded-lg appearance-none cursor-pointer"
          style={{
            background: `linear-gradient(to right, #7C3AED ${(isMuted ? 0 : volume) * 100}%, #282834 ${(isMuted ? 0 : volume) * 100}%)`,
          }}
        />
      </div>
    </div>
  );
};