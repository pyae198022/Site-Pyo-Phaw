import React from 'react';
import { Wheat, Info } from 'lucide-react';

export default function CropYieldResults({ result, inputs }) {
  if (!result) return null;
  const acres = Number(inputs?.sownAcre);
  const perAcre = Number.isFinite(acres) && acres > 0 ? Number(result.predictedYield) / acres : null;
  return (
    <section className="space-y-4 animate-fade-in" aria-live="polite">
      <div className="rounded-3xl border border-[#f0e3c8] bg-[#fff9ed] p-6 sm:p-8">
        <p className="flex items-center gap-2 text-sm font-semibold text-[#8c5b14]"><Wheat size={18} /> HARVEST ESTIMATE · အထွက်နှုန်းခန့်မှန်းချက်</p>
        <div className="mt-5"><p className="text-sm font-medium text-gray-600">Possible production for {inputs?.cropType || 'your crop'}</p><div className="mt-1 flex items-baseline gap-2"><h2 className="text-5xl font-bold tracking-tight text-gray-900">{Number(result.predictedYield).toFixed(1)}</h2><span className="text-xl font-semibold text-gray-600">tons</span></div>
          <p className="mt-2 text-sm text-gray-600">{inputs?.region || 'Your region'}{Number.isFinite(acres) ? ` · ${acres.toLocaleString()} acres planted` : ''}{perAcre != null ? ` · about ${perAcre.toFixed(2)} tons per acre` : ''}</p>
        </div>
      </div>
      <div className="flex gap-3 rounded-2xl border border-blue-100 bg-blue-50 p-4 text-sm leading-relaxed text-blue-900"><Info className="mt-0.5 shrink-0" size={18} /><p>This is an estimate based on the information provided. Actual harvest can change with rainfall, pests, seed quality and field care.</p></div>
    </section>
  );
}
