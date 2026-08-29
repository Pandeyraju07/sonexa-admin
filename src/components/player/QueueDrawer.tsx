import React from 'react';
import { X, Trash2, Play, Music } from 'lucide-react';
import { usePlayer } from '../../context/PlayerContext';

export const QueueDrawer: React.FC = () => {
  const { queue, queueIndex, currentTrack, isQueueOpen, setQueueOpen, playTrack, removeFromQueue, clearQueue } = usePlayer();

  if (!isQueueOpen) return null;

  return (
    <div className="fixed inset-y-0 right-0 w-80 md:w-96 bg-surface/95 backdrop-blur-2xl border-l border-white/10 z-50 flex flex-col p-6 shadow-2xl animate-slide-up">
      <div className="flex items-center justify-between pb-4 border-b border-white/10">
        <div className="flex items-center gap-2">
          <Music className="w-5 h-5 text-primary" />
          <h3 className="font-bold text-lg text-white">Play Queue</h3>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={clearQueue}
            className="p-2 text-gray-400 hover:text-red-400 rounded-lg hover:bg-white/5 transition-colors"
            title="Clear Queue"
          >
            <Trash2 className="w-4 h-4" />
          </button>
          <button
            onClick={() => setQueueOpen(false)}
            className="p-2 text-gray-400 hover:text-white rounded-lg hover:bg-white/5 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>
      </div>

      {currentTrack && (
        <div className="mt-4 mb-4">
          <span className="text-[11px] font-bold uppercase tracking-wider text-primary">Now Playing</span>
          <div className="mt-2 p-2.5 rounded-xl bg-primary/10 border border-primary/20 flex items-center gap-3">
            <img src={currentTrack.coverUrl} alt={currentTrack.title} className="w-10 h-10 rounded-lg object-cover" />
            <div className="min-w-0 flex-1">
              <p className="text-sm font-semibold text-white truncate">{currentTrack.title}</p>
              <p className="text-xs text-gray-400 truncate">{currentTrack.artist}</p>
            </div>
          </div>
        </div>
      )}

      <span className="text-[11px] font-bold uppercase tracking-wider text-gray-400 mb-2">Next In Queue</span>
      <div className="flex-1 overflow-y-auto space-y-2 pr-1">
        {queue.map((track, idx) => {
          const isCurrent = idx === queueIndex;
          return (
            <div
              key={`${track.id}-${idx}`}
              className={`group flex items-center gap-3 p-2 rounded-xl transition-colors ${
                isCurrent ? 'bg-primary/20 border border-primary/30' : 'hover:bg-surface-light'
              }`}
            >
              <button
                onClick={() => playTrack(track)}
                className="w-8 h-8 rounded-lg overflow-hidden flex-shrink-0 relative flex items-center justify-center bg-surface-elevated"
              >
                <img src={track.coverUrl} alt={track.title} className="w-full h-full object-cover group-hover:opacity-40" />
                <Play className="w-3.5 h-3.5 fill-white absolute opacity-0 group-hover:opacity-100" />
              </button>
              <div className="min-w-0 flex-1" onClick={() => playTrack(track)}>
                <p className={`text-xs font-semibold truncate cursor-pointer ${isCurrent ? 'text-primary' : 'text-gray-200'}`}>
                  {track.title}
                </p>
                <p className="text-[11px] text-gray-400 truncate">{track.artist}</p>
              </div>
              <button
                onClick={() => removeFromQueue(idx)}
                className="opacity-0 group-hover:opacity-100 p-1.5 text-gray-400 hover:text-red-400 transition-opacity"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            </div>
          );
        })}
      </div>
    </div>
  );
};