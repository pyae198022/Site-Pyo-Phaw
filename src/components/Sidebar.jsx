import React from 'react';
import {
  LayoutDashboard,
  Sprout,
  Wheat,
  History,
  CalendarDays,
  LogOut,
  MapPin,
  Newspaper,
  BookOpen,
} from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { BrandMark } from './BrandArt';
import LanguageToggle from './LanguageToggle';

export default function Sidebar({ activePage, onNavigate, onLogout, user }) {
  const { t } = useLanguage();

  const items = [
    { id: 'dashboard', label: t.navFull.dashboard, icon: LayoutDashboard },
    { id: 'myFarms', label: t.navFull.myFarms, icon: MapPin },
    { id: 'cropType', label: t.navFull.cropType, icon: Sprout },
    { id: 'cropYield', label: t.navFull.cropYield, icon: Wheat },
    { id: 'farmTools', label: t.navFull.farmTools, icon: CalendarDays },
    { id: 'news', label: t.navFull.news, icon: Newspaper },
    { id: 'cropGuides', label: t.navFull.cropGuides, icon: BookOpen },
    { id: 'predictionHistory', label: t.navFull.predictionHistory, icon: History },
  ];

  const userDisplay = user?.fullName || user?.phone || user?.email || '';

  return (
    <aside className="flex h-full flex-col bg-[#f1efe8] border-r border-[#e4e1d8] text-[#17231b]">
      <div className="px-5 pt-6 pb-5 border-b border-[#e4e1d8]">
        <div className="flex items-center gap-3">
          <BrandMark className="h-9 w-9 shrink-0" />
          <div className="min-w-0">
            <p className="text-base font-bold tracking-tight text-[#17231b] truncate">
              {t.brandName}
            </p>
            <p className="text-xs text-[#515e54] truncate">{t.brandSub}</p>
          </div>
        </div>
      </div>

      <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto" aria-label="Main">
        {items.map(({ id, label, icon: Icon }) => {
          const active = activePage === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => onNavigate(id)}
              aria-current={active ? 'page' : undefined}
              className={`group relative flex min-h-12 w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-left text-[15px] leading-snug transition-all cursor-pointer ${
                active
                  ? 'bg-white font-semibold text-[#17231b] shadow-[0_1px_2px_rgba(23,35,27,0.06)] border border-[#e4e1d8]'
                  : 'font-medium text-[#515e54] hover:bg-white/60 hover:text-[#17231b]'
              }`}
            >
              {active && (
                <span
                  className="absolute left-0 top-2.5 bottom-2.5 w-1 rounded-r-full bg-[#1b4d38]"
                  aria-hidden="true"
                />
              )}
              <Icon
                size={18}
                strokeWidth={active ? 2.2 : 1.8}
                className={active ? 'text-[#1b4d38]' : 'text-[#657268] group-hover:text-[#17231b]'}
                aria-hidden="true"
              />
              <span className="truncate">{label}</span>
            </button>
          );
        })}
      </nav>

      <div className="border-t border-[#e4e1d8] p-4 space-y-3">
        <div className="flex items-center justify-between gap-2">
          <LanguageToggle />
        </div>
        {userDisplay && (
          <p className="text-xs font-medium text-[#515e54] truncate px-0.5" title={userDisplay}>
            {userDisplay}
          </p>
        )}
        <button
          type="button"
          onClick={onLogout}
          className="flex min-h-10 w-full items-center gap-2 rounded-xl px-3 text-sm font-medium text-[#515e54] hover:bg-white hover:text-[#17231b] transition-colors cursor-pointer"
        >
          <LogOut size={16} aria-hidden="true" />
          <span>{t.signOut}</span>
        </button>
      </div>
    </aside>
  );
}
