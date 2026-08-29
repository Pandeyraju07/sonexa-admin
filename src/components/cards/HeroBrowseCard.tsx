import React from 'react';

interface HeroBrowseCardProps {
  title: string;
  gradient: string;
  imageUrl: string;
  onClick: () => void;
}

export const HeroBrowseCard: React.FC<HeroBrowseCardProps> = ({ title, gradient, imageUrl, onClick }) => {
  return (
    <div
      onClick={onClick}
      className={`relative h-28 sm:h-36 rounded-2xl overflow-hidden p-4 cursor-pointer transition-transform duration-300 hover:scale-[1.03] shadow-lg ${gradient}`}
    >
      <h3 className="text-lg sm:text-xl font-bold text-white tracking-tight z-10 relative max-w-[60%]">
        {title}
      </h3>
      <div className="absolute -bottom-2 -right-4 w-20 h-20 sm:w-24 sm:h-24 rounded-xl overflow-hidden shadow-2xl transform rotate-[24deg] group-hover:rotate-[15deg] transition-transform duration-300 border border-white/20">
        <img src={imageUrl} alt={title} className="w-full h-full object-cover" />
      </div>
    </div>
  );
};