import React from 'react';
import { Play, Pause } from 'lucide-react';
import { Track } from '../../types/music';
import { usePlayer } from '../../context/PlayerContext';

interface MediaCardProps {
  track: Track;
  queueContext?: Track[];
}

export const MediaCard: React.FC<MediaCardProps> = ({ track, queueContext }) => {
  const { currentTrack, isPlaying, playTrack, togglePlay } = usePlayer();
  const isCurrent = currentTrack?.id === track.id;

  const handlePlay = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (isCurrent) {
      togglePlay();
    } else {
      playTrack(track, queueContext);
    }
  };

  return (
    <div 
      onClick={() => playTrack(track, queueContext)}
      className="group relative p-3 rounded-2xl bg-surface-light hover:bg-surface-elevated transition-all duration-300 cursor-pointer flex flex-col border border-white/5 hover:border-white/10 hover:shadow-xl hover:shadow-primary/10"
    >
      <div className="relative aspect-square w-full rounded-xl overflow-hidden mb-3 bg-surface-elevated">
        <img
          src={track.coverUrl}
          alt={track.title}
          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
          loading="lazy"
        />
        <button
          onClick={handlePlay}
          className={`absolute bottom-2 right-2 w-10 h-10 rounded-full bg-primary text-white flex items-center justify-center shadow-lg shadow-primary/40 transform transition-all duration-300 ${
            isCurrent && isPlaying
              ? 'opacity-100 translate-y-0 scale-100'
              : 'opacity-0 translate-y-2 group-hover:opacity-100 group-hover:translate-y-0 group-hover:scale-100'
          }`}
        >
          {isCurrent && isPlaying ? (
            <Pause className="w-5 h-5 fill-white" />
          ) : (
            <Play className="w-5 h-5 fill-white ml-0.5" />
          )}
        </button>
      </div>

      <h4 className={`text-sm font-semibold truncate tracking-tight ${
        isCurrent ? 'text-primary' : 'text-white group-hover:text-primary-light'
      }`}>
        {track.title}
      </h4>
      <p className="text-xs text-gray-400 truncate mt-0.5">
        {track.artist}
      </p>
    </div>
  );
};