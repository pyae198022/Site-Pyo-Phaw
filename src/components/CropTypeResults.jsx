import React from 'react';
import { CheckCircle2, Sprout } from 'lucide-react';

export default function CropTypeResults({ result, inputs }) {
  if (!result) return null;
  const place = [inputs?.region, inputs?.seedingSeason].filter(Boolean).join(' · ');
  const alternatives = (result.topPredictions || []).filter(item => item.crop !== result.predictedCrop).slice(0, 3);
  return (
    <section className="space-y-4 animate-fade-in" aria-live="polite">
      <div className="rounded-3xl border border-[#dcebd9] bg-[#f3f8ef] p-6 sm:p-8">
        <p className="flex items-center gap-2 text-sm font-semibold text-forest-700"><CheckCircle2 size={18} /> YOUR CROP GUIDE · သီးနှံအကြံပြုချက်</p>
        <div className="mt-5 flex items-center gap-4">
          <span className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-white text-forest-700"><Sprout size={30} /></span>
          <div><h2 className="text-3xl font-bold text-gray-900">{result.predictedCrop}</h2><p className="mt-1 text-sm text-gray-600">This crop may suit the conditions you shared{place ? ` · ${place}` : ''}.</p></div>
        </div>
        {alternatives.length > 0 && <div className="mt-6 border-t border-[#dcebd9] pt-4"><p className="text-sm font-semibold text-gray-800">Other crops to consider</p><div className="mt-2 flex flex-wrap gap-2">{alternatives.map(item => <span key={item.crop} className="rounded-full bg-white px-3 py-2 text-sm text-gray-700">{item.crop}</span>)}</div></div>}
      </div>
      <p className="rounded-2xl bg-white px-5 py-4 text-sm leading-relaxed text-gray-600 ring-1 ring-gray-100">This is a helpful starting point. Local weather, seed quality, water access, and advice from nearby agriculture officers also matter.</p>
    </section>
  );
}
