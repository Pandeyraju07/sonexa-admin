import React from 'react';
import { Play, Heart, Headphones } from 'lucide-react';
import { Track } from '../../types/music';
import { usePlayer } from '../../context/PlayerContext';

interface TrackRowProps {
  track: Track;
  index: number;
  queueContext?: Track[];
}

export const TrackRow: React.FC<TrackRowProps> = ({ track, index, queueContext }) => {
  const { currentTrack, isPlaying, playTrack, togglePlay, toggleFavorite, isLiked } = usePlayer();
  const isCurrent = currentTrack?.id === track.id;
  const liked = isLiked(track.id);

  const formatDuration = (ms: number) => {
    const totalSec = Math.floor(ms / 1000);
    const m = Math.floor(totalSec / 60);
    const s = totalSec % 60;
    return `${m}:${s < 10 ? '0' : ''}${s}`;
  };

  const handlePlayClick = () => {
    if (isCurrent) {
      togglePlay();
    } else {
      playTrack(track, queueContext);
    }
  };

  return (
    <div className={`group flex items-center justify-between p-2.5 sm:px-4 rounded-xl transition-all duration-200 ${
      isCurrent ? 'bg-primary/15 border border-primary/25 text-primary' : 'hover:bg-surface-light text-gray-300'
    }`}>
      <div className="flex items-center gap-3.5 min-w-0 flex-1">
        <div className="w-6 flex items-center justify-center text-xs font-semibold text-gray-500 flex-shrink-0">
          {isCurrent && isPlaying ? (
            <div className="flex items-end gap-0.5 h-4">
              <span className="w-1 bg-primary animate-pulse h-3 rounded-full" />
              <span className="w-1 bg-primary animate-pulse h-4 rounded-full" />
              <span className="w-1 bg-primary animate-pulse h-2 rounded-full" />
            </div>
          ) : (
            <>
              <span className="group-hover:hidden">{index + 1}</span>
              <button
                onClick={handlePlayClick}
                className="hidden group-hover:flex items-center justify-center text-white"
              >
                <Play className="w-4 h-4 fill-current" />
              </button>
            </>
          )}
        </div>

        <div className="w-10 h-10 rounded-lg overflow-hidden flex-shrink-0 bg-surface-elevated relative">
          <img
            src={track.coverUrl}
            alt={track.title}
            className="w-full h-full object-cover"
          />
        </div>

        <div className="min-w-0 pr-2">
          <p className={`text-sm font-semibold truncate cursor-pointer hover:underline ${
            isCurrent ? 'text-primary' : 'text-white'
          }`} onClick={handlePlayClick}>
            {track.title}
          </p>
          <p className="text-xs text-gray-400 truncate hover:text-gray-200">
            {track.artist}
          </p>
        </div>
      </div>

      {track.playsCount && (
        <div className="hidden md:flex items-center gap-1 text-xs text-gray-500 w-24">
          <Headphones className="w-3.5 h-3.5" />
          <span>{track.playsCount}</span>
        </div>
      )}

      <div className="flex items-center gap-3">
        <button
          onClick={() => toggleFavorite(track)}
          className="p-1.5 text-gray-400 hover:text-secondary transition-colors"
        >
          <Heart className={`w-4 h-4 ${liked ? 'fill-secondary text-secondary' : 'hover:text-white'}`} />
        </button>
        <span className="text-xs text-gray-500 font-mono w-10 text-right">
          {formatDuration(track.durationMs)}
        </span>
      </div>
    </div>
  );
};