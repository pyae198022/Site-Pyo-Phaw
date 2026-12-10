import React from 'react';
import { LayoutDashboard, Sprout, Wheat, History, Leaf } from 'lucide-react';

const items = [
  { id: 'dashboard', label: 'Home', myanmar: 'ပင်မစာမျက်နှာ', icon: LayoutDashboard },
  { id: 'cropType', label: 'Crop advice', myanmar: 'သီးနှံအကြံပြုချက်', icon: Sprout },
  { id: 'cropYield', label: 'Harvest estimate', myanmar: 'အထွက်နှုန်းခန့်မှန်းချက်', icon: Wheat },
  { id: 'predictionHistory', label: 'My estimates', myanmar: 'ယခင်ခန့်မှန်းချက်များ', icon: History },
];

export default function Sidebar({ activePage, onNavigate }) {
  return (
    <aside className="flex h-full flex-col bg-[#173d2f] text-white">
      <div className="border-b border-white/10 px-5 py-6">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-[#f0b849] text-[#173d2f]"><Leaf size={24} aria-hidden="true" /></div>
          <div><h1 className="text-lg font-bold tracking-tight">Site Pyo Phaw</h1><p className="text-xs font-medium text-[#c8d9cf]">စိုက်ပျိုးရေးအကူအညီ</p></div>
        </div>
      </div>
      <nav className="flex-1 space-y-2 px-3 py-5" aria-label="Main">
        <p className="px-3 pb-2 text-xs font-semibold text-[#b9cabe]">YOUR FARM · သင့်ခြံ</p>
        {items.map(({ id, label, myanmar, icon: Icon }) => {
          const active = activePage === id;
          return <button key={id} type="button" onClick={() => onNavigate(id)} aria-current={active ? 'page' : undefined} className={`flex min-h-14 w-full items-center gap-3 rounded-xl px-3 text-left transition ${active ? 'bg-white font-semibold text-[#173d2f]' : 'text-white/85 hover:bg-white/10 hover:text-white'}`}>
            <Icon size={20} /><span className="min-w-0"><span className="block text-sm">{label}</span><span className={`block text-[11px] ${active ? 'text-[#567160]' : 'text-white/55'}`}>{myanmar}</span></span>
          </button>;
        })}
      </nav>
      <div className="border-t border-white/10 px-5 py-4"><p className="text-xs leading-relaxed text-[#c8d9cf]">Weather, crop guidance and harvest estimates for farmers in Myanmar.</p><p className="mt-2 text-[11px] text-white/45">ရာသီဥတုနှင့် စိုက်ပျိုးရေးအကြံပြုချက်</p></div>
    </aside>
  );
}
