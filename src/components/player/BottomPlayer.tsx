import React from 'react';
import { 
  Play, 
  Pause, 
  SkipBack, 
  SkipForward, 
  Shuffle, 
  Repeat, 
  Repeat1, 
  Volume2, 
  VolumeX, 
  Heart, 
  ListMusic, 
  Maximize2 
} from 'lucide-react';
import { usePlayer } from '../../context/PlayerContext';

export const BottomPlayer: React.FC = () => {
  const {
    currentTrack,
    isPlaying,
    currentTime,
    duration,
    volume,
    isMuted,
    repeatMode,
    isShuffled,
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
    setFullScreenOpen,
    setQueueOpen,
    isQueueOpen,
  } = usePlayer();

  if (!currentTrack) return null;

  const formatTime = (sec: number) => {
    if (isNaN(sec)) return '0:00';
    const m = Math.floor(sec / 60);
    const s = Math.floor(sec % 60);
    return `${m}:${s < 10 ? '0' : ''}${s}`;
  };

  const progressPercent = duration > 0 ? (currentTime / duration) * 100 : 0;
  const liked = isLiked(currentTrack.id);

  return (
    <div className="fixed bottom-16 md:bottom-0 left-0 right-0 h-20 bg-surface/95 backdrop-blur-2xl border-t border-white/10 px-4 md:px-8 flex items-center justify-between z-40 transition-all">
      <div className="flex items-center gap-3 w-1/4 min-w-[180px]">
        <div 
          onClick={() => setFullScreenOpen(true)}
          className="relative group cursor-pointer w-12 h-12 rounded-lg overflow-hidden flex-shrink-0 bg-surface-elevated"
        >
          <img
            src={currentTrack.coverUrl}
            alt={currentTrack.title}
            className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-300"
          />
          <div className="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 flex items-center justify-center transition-opacity">
            <Maximize2 className="w-4 h-4 text-white" />
          </div>
        </div>

        <div className="min-w-0">
          <h4 
            onClick={() => setFullScreenOpen(true)}
            className="text-sm font-semibold text-white truncate hover:underline cursor-pointer"
          >
            {currentTrack.title}
          </h4>
          <p className="text-xs text-gray-400 truncate">{currentTrack.artist}</p>
        </div>

        <button
          onClick={() => toggleFavorite(currentTrack)}
          className="p-2 text-gray-400 hover:text-secondary transition-colors"
        >
          <Heart className={`w-4 h-4 ${liked ? 'fill-secondary text-secondary' : ''}`} />
        </button>
      </div>

      <div className="flex flex-col items-center gap-1.5 w-2/4 max-w-xl">
        <div className="flex items-center gap-4 md:gap-6">
          <button
            onClick={toggleShuffle}
            className={`p-1.5 rounded-full hover:text-white transition-colors ${
              isShuffled ? 'text-primary' : 'text-gray-400'
            }`}
            title="Shuffle"
          >
            <Shuffle className="w-4 h-4" />
          </button>

          <button
            onClick={playPrevious}
            className="p-1.5 text-gray-300 hover:text-white transition-colors"
            title="Previous"
          >
            <SkipBack className="w-5 h-5 fill-current" />
          </button>

          <button
            onClick={togglePlay}
            className="w-10 h-10 rounded-full bg-primary hover:bg-primary-hover text-white flex items-center justify-center shadow-lg shadow-primary/30 transition-all hover:scale-105 active:scale-95"
            title={isPlaying ? 'Pause' : 'Play'}
          >
            {isPlaying ? (
              <Pause className="w-5 h-5 fill-white" />
            ) : (
              <Play className="w-5 h-5 fill-white ml-0.5" />
            )}
          </button>

          <button
            onClick={playNext}
            className="p-1.5 text-gray-300 hover:text-white transition-colors"
            title="Next"
          >
            <SkipForward className="w-5 h-5 fill-current" />
          </button>

          <button
            onClick={toggleRepeat}
            className={`p-1.5 rounded-full hover:text-white transition-colors ${
              repeatMode !== 'off' ? 'text-primary' : 'text-gray-400'
            }`}
            title={`Repeat: ${repeatMode}`}
          >
            {repeatMode === 'one' ? <Repeat1 className="w-4 h-4" /> : <Repeat className="w-4 h-4" />}
          </button>
        </div>

        <div className="w-full flex items-center gap-3">
          <span className="text-[11px] text-gray-400 font-mono w-9 text-right">
            {formatTime(currentTime)}
          </span>
          <div className="flex-1 relative flex items-center group">
            <input
              type="range"
              min={0}
              max={duration || 100}
              value={currentTime}
              onChange={(e) => seek(Number(e.target.value))}
              className="w-full h-1 bg-surface-light rounded-lg appearance-none cursor-pointer focus:outline-none"
              style={{
                background: `linear-gradient(to right, #7C3AED ${progressPercent}%, #282834 ${progressPercent}%)`,
              }}
            />
          </div>
          <span className="text-[11px] text-gray-400 font-mono w-9">
            {formatTime(duration)}
          </span>
        </div>
      </div>

      <div className="flex items-center justify-end gap-3 w-1/4 hidden md:flex">
        <button
          onClick={() => setQueueOpen(!isQueueOpen)}
          className={`p-2 rounded-lg transition-colors ${
            isQueueOpen ? 'bg-primary/20 text-primary' : 'text-gray-400 hover:text-white'
          }`}
          title="Queue"
        >
          <ListMusic className="w-4 h-4" />
        </button>

        <button
          onClick={toggleMute}
          className="p-2 text-gray-400 hover:text-white transition-colors"
          title={isMuted ? 'Unmute' : 'Mute'}
        >
          {isMuted || volume === 0 ? (
            <VolumeX className="w-4 h-4 text-red-400" />
          ) : (
            <Volume2 className="w-4 h-4" />
          )}
        </button>

        <input
          type="range"
          min={0}
          max={1}
          step={0.01}
          value={isMuted ? 0 : volume}
          onChange={(e) => setVolume(Number(e.target.value))}
          className="w-20 h-1 bg-surface-light rounded-lg appearance-none cursor-pointer"
          style={{
            background: `linear-gradient(to right, #7C3AED ${(isMuted ? 0 : volume) * 100}%, #282834 ${(isMuted ? 0 : volume) * 100}%)`,
          }}
        />

        <button
          onClick={() => setFullScreenOpen(true)}
          className="p-2 text-gray-400 hover:text-white transition-colors"
          title="Full Screen Player"
        >
          <Maximize2 className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
};