import React, { useState } from 'react';
import { Calendar, MapPin, Ticket, Bell, Play, Share2, Check, Sparkles } from 'lucide-react';
import { usePlayer } from '../context/PlayerContext';

interface EventItem {
  id: string;
  title: string;
  artistName: string;
  bannerUrl: string;
  venue: string;
  city: string;
  date: string;
  time: string;
  priceStarting: string;
  status: string;
  category: string;
  lineup: string[];
  setlist: Array<{ id: string; title: string; artist: string; audioUrl: string; duration: string }>;
}

const EVENTS_DATA: EventItem[] = [
  {
    id: 'ev_diljit_mum',
    title: 'Diljit Dosanjh • Dil-Luminati Tour 2026',
    artistName: 'Diljit Dosanjh',
    bannerUrl: 'https://images.unsplash.com/photo-1540039155733-5bb30b53aa14?w=1200&q=80',
    venue: 'Jio World Garden, BKC',
    city: 'Mumbai',
    date: 'Sat, 24 Oct 2026',
    time: '7:00 PM IST',
    priceStarting: '₹1,999',
    status: 'SELLING_FAST',
    category: 'Stadium Tour',
    lineup: ['Diljit Dosanjh', 'Special Guest DJ', 'Live Dhol Band'],
    setlist: [
      { id: 'st_1', title: 'Lover', artist: 'Diljit Dosanjh', audioUrl: 'https://aac.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-320.mp4', duration: '3:12' },
      { id: 'st_2', title: 'GOAT', artist: 'Diljit Dosanjh', audioUrl: 'https://aac.saavncdn.com/832/Gully-Boy-Hindi-2019-20190124110321-320.mp4', duration: '3:44' },
      { id: 'st_3', title: 'Born to Shine', artist: 'Diljit Dosanjh', audioUrl: 'https://aac.saavncdn.com/492/Chand-Mera-Dil-Hindi-2024-20241021111624-320.mp4', duration: '3:33' },
    ]
  },
  {
    id: 'ev_arijit_del',
    title: 'Arijit Singh • Symphony World Tour Live',
    artistName: 'Arijit Singh',
    bannerUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=1200&q=80',
    venue: 'Jawaharlal Nehru Stadium',
    city: 'Delhi NCR',
    date: 'Sun, 15 Nov 2026',
    time: '6:30 PM IST',
    priceStarting: '₹2,499',
    status: 'SELLING_FAST',
    category: 'Stadium Tour',
    lineup: ['Arijit Singh', 'Royal Philharmonic Symphony'],
    setlist: [
      { id: 'st_5', title: 'Kesariya', artist: 'Arijit Singh', audioUrl: 'https://aac.saavncdn.com/492/Chand-Mera-Dil-Hindi-2024-20241021111624-320.mp4', duration: '4:28' },
      { id: 'st_6', title: 'Tum Hi Ho', artist: 'Arijit Singh', audioUrl: 'https://aac.saavncdn.com/712/Main-Vaapas-Aaunga-Hindi-2024-20240321154032-320.mp4', duration: '4:22' },
    ]
  },
  {
    id: 'ev_sunburn_goa',
    title: 'Sunburn Goa 2026 • Asia’s Premier Dance Festival',
    artistName: 'Various Global Artists',
    bannerUrl: 'https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=1200&q=80',
    venue: 'Vagator Beach Arena',
    city: 'Goa',
    date: '28-31 Dec 2026',
    time: '3:00 PM IST',
    priceStarting: '₹3,999',
    status: 'LIVE_NOW',
    category: 'Festival',
    lineup: ['Martin Garrix', 'Hardwell', 'Ritviz', 'Lost Stories', 'Nucleya'],
    setlist: [
      { id: 'st_8', title: 'Liggi', artist: 'Ritviz', audioUrl: 'https://aac.saavncdn.com/832/Gully-Boy-Hindi-2019-20190124110321-320.mp4', duration: '3:02' },
      { id: 'st_9', title: 'Sage', artist: 'Ritviz', audioUrl: 'https://aac.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-320.mp4', duration: '2:45' },
    ]
  },
  {
    id: 'ev_karan_blr',
    title: 'Karan Aujla • It Was All A Dream Arena Tour',
    artistName: 'Karan Aujla',
    bannerUrl: 'https://images.unsplash.com/photo-1501386761578-eac5c94b800a?w=1200&q=80',
    venue: 'Manpho Convention Center',
    city: 'Bengaluru',
    date: 'Fri, 18 Dec 2026',
    time: '7:30 PM IST',
    priceStarting: '₹1,499',
    status: 'UPCOMING',
    category: 'Stadium Tour',
    lineup: ['Karan Aujla', 'Ikky', 'Guest Crew'],
    setlist: [
      { id: 'st_10', title: 'Tauba Tauba', artist: 'Karan Aujla', audioUrl: 'https://aac.saavncdn.com/492/Chand-Mera-Dil-Hindi-2024-20241021111624-320.mp4', duration: '3:27' },
      { id: 'st_11', title: 'Softly', artist: 'Karan Aujla', audioUrl: 'https://aac.saavncdn.com/264/Love-Exit-Punjabi-2023-20230606132711-320.mp4', duration: '2:36' },
    ]
  }
];

const CITIES = ['All', 'Mumbai', 'Delhi NCR', 'Bengaluru', 'Goa', 'Pune', 'Hyderabad', 'London', 'Dubai'];

export const LiveEventsPage: React.FC = () => {
  const { playTrack } = usePlayer();
  const [selectedCity, setSelectedCity] = useState('All');
  const [remindedIds, setRemindedIds] = useState<Set<string>>(new Set());
  const [bookingModalEvent, setBookingModalEvent] = useState<EventItem | null>(null);
  const [selectedTier, setSelectedTier] = useState('silver');
  const [bookingSuccess, setBookingSuccess] = useState(false);

  const filteredEvents = EVENTS_DATA.filter(
    (e) => selectedCity === 'All' || e.city.toLowerCase() === selectedCity.toLowerCase()
  );

  const toggleReminder = (id: string) => {
    setRemindedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handlePlaySetlist = (event: EventItem) => {
    if (event.setlist.length > 0) {
      const first = event.setlist[0];
      playTrack({
        id: first.id,
        title: first.title,
        artist: first.artist,
        album: event.title,
        audioUrl: first.audioUrl,
        coverUrl: event.bannerUrl,
        durationMs: 200000,
        provider: 'live_event',
      });
    }
  };

  return (
    <div className="space-y-8 pb-16">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <span className="px-3 py-1 bg-orange-500/20 text-orange-400 border border-orange-500/30 rounded-full text-xs font-bold uppercase tracking-wider">
              Live Concerts & Tours 🎟️
            </span>
          </div>
          <h1 className="text-3xl font-extrabold tracking-tight text-white mt-2">
            Discover Live Events & Stadium Tours
          </h1>
          <p className="text-sm text-zinc-400">
            Book passes for top music artists, arena shows, and festivals.
          </p>
        </div>

        {/* City Filter Pills */}
        <div className="flex items-center gap-2 overflow-x-auto pb-1 scrollbar-none">
          {CITIES.map((city) => (
            <button
              key={city}
              onClick={() => setSelectedCity(city)}
              className={`px-4 py-2 rounded-full text-xs font-bold shrink-0 transition-all ${
                selectedCity === city
                  ? 'bg-orange-500 text-white shadow-lg shadow-orange-500/20'
                  : 'bg-zinc-900 border border-zinc-800 text-zinc-300 hover:border-zinc-700'
              }`}
            >
              {city}
            </button>
          ))}
        </div>
      </div>

      {/* Featured Tours Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {filteredEvents.map((event) => {
          const isReminded = remindedIds.has(event.id);
          return (
            <div
              key={event.id}
              className="bg-zinc-900/80 border border-zinc-800/80 rounded-2xl overflow-hidden hover:border-orange-500/50 transition group flex flex-col justify-between shadow-xl"
            >
              {/* Event Banner */}
              <div className="relative h-56 overflow-hidden bg-zinc-950">
                <img
                  src={event.bannerUrl}
                  alt={event.title}
                  className="w-full h-full object-cover group-hover:scale-105 transition duration-500"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-zinc-950 via-zinc-950/40 to-transparent" />

                {/* Status Badge & Reminder */}
                <div className="absolute top-4 left-4 right-4 flex items-center justify-between">
                  <span
                    className={`px-3 py-1 rounded-md text-[11px] font-extrabold tracking-wide uppercase ${
                      event.status === 'LIVE_NOW'
                        ? 'bg-emerald-500 text-black'
                        : 'bg-orange-500 text-white'
                    }`}
                  >
                    {event.status.replace('_', ' ')}
                  </span>

                  <button
                    onClick={() => toggleReminder(event.id)}
                    className={`w-9 h-9 rounded-full flex items-center justify-center backdrop-blur-md transition ${
                      isReminded ? 'bg-amber-400 text-black' : 'bg-black/60 text-white hover:bg-black/80'
                    }`}
                  >
                    <Bell size={16} fill={isReminded ? 'currentColor' : 'none'} />
                  </button>
                </div>

                {/* Bottom Details Overlay */}
                <div className="absolute bottom-4 left-4 right-4">
                  <h3 className="text-xl font-black text-white drop-shadow truncate">{event.title}</h3>
                  <div className="flex items-center gap-4 text-xs text-zinc-300 mt-1">
                    <span className="flex items-center gap-1">
                      <Calendar size={13} className="text-orange-400" />
                      {event.date}
                    </span>
                    <span className="flex items-center gap-1">
                      <MapPin size={13} className="text-orange-400" />
                      {event.venue}, {event.city}
                    </span>
                  </div>
                </div>
              </div>

              {/* Action Bar */}
              <div className="p-4 bg-zinc-900/60 flex items-center justify-between border-t border-zinc-800/50">
                <div>
                  <span className="text-[11px] text-zinc-400 uppercase tracking-wider block">Price Starting</span>
                  <span className="text-base font-extrabold text-white">{event.priceStarting}</span>
                </div>

                <div className="flex items-center gap-2">
                  <button
                    onClick={() => handlePlaySetlist(event)}
                    className="px-3.5 py-2 rounded-xl bg-zinc-800 hover:bg-zinc-700 text-white text-xs font-semibold flex items-center gap-1.5 transition"
                  >
                    <Play size={14} fill="currentColor" />
                    Setlist Preview
                  </button>

                  <button
                    onClick={() => {
                      setBookingModalEvent(event);
                      setBookingSuccess(false);
                    }}
                    className="px-4 py-2 rounded-xl bg-orange-500 hover:bg-orange-600 text-white text-xs font-bold flex items-center gap-1.5 shadow-lg shadow-orange-500/20 transition"
                  >
                    <Ticket size={14} />
                    Book Tickets
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Ticket Booking Modal */}
      {bookingModalEvent && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-fade-in">
          <div className="bg-zinc-900 border border-zinc-800 rounded-3xl max-w-lg w-full p-6 space-y-6 shadow-2xl relative">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-xl font-bold text-white">Select Ticket Tier</h3>
                <p className="text-xs text-zinc-400">{bookingModalEvent.title}</p>
              </div>
              <button
                onClick={() => setBookingModalEvent(null)}
                className="w-8 h-8 rounded-full bg-zinc-800 text-zinc-400 hover:text-white flex items-center justify-center"
              >
                ✕
              </button>
            </div>

            {bookingSuccess ? (
              <div className="py-8 text-center space-y-3">
                <div className="w-16 h-16 bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 rounded-full flex items-center justify-center mx-auto">
                  <Check size={32} />
                </div>
                <h4 className="text-lg font-bold text-white">Tickets Confirmed! 🎟️</h4>
                <p className="text-xs text-zinc-400">
                  Your VIP E-Pass has been generated and sent to your registered email.
                </p>
                <button
                  onClick={() => setBookingModalEvent(null)}
                  className="mt-4 px-6 py-2.5 bg-zinc-800 hover:bg-zinc-700 text-white text-xs font-bold rounded-full"
                >
                  Done
                </button>
              </div>
            ) : (
              <>
                <div className="space-y-3">
                  {[
                    { id: 'silver', name: 'Silver Phase 1 (General Access)', price: bookingModalEvent.priceStarting, desc: 'General standing and food court zone' },
                    { id: 'gold', name: 'Gold Fanpit (Stagefront)', price: '₹3,499', desc: 'Front-of-stage standing + 1 complimentary drink' },
                    { id: 'vip', name: 'VIP Platinum Lounge', price: '₹7,999', desc: 'Elevated viewing deck, unlimited drinks & artist merch pack' },
                  ].map((tier) => (
                    <div
                      key={tier.id}
                      onClick={() => setSelectedTier(tier.id)}
                      className={`p-4 rounded-xl border cursor-pointer transition flex items-center justify-between ${
                        selectedTier === tier.id
                          ? 'bg-orange-500/10 border-orange-500 text-white'
                          : 'bg-zinc-800/40 border-zinc-800 text-zinc-300 hover:border-zinc-700'
                      }`}
                    >
                      <div>
                        <span className="text-sm font-bold block">{tier.name}</span>
                        <span className="text-xs text-zinc-400">{tier.desc}</span>
                      </div>
                      <span className="text-base font-extrabold text-orange-400">{tier.price}</span>
                    </div>
                  ))}
                </div>

                <button
                  onClick={() => setBookingSuccess(true)}
                  className="w-full py-3.5 bg-orange-500 hover:bg-orange-600 text-white font-bold rounded-2xl shadow-xl shadow-orange-500/20 transition"
                >
                  Proceed to Checkout →
                </button>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
};