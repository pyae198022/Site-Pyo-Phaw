/**
 * Generates Myanmar seasonal milestone reminders from a crop name and sowing date.
 */

const CROP_DURATIONS_DAYS = {
  Paddy: 120,
  Maize: 105,
  Wheat: 110,
  'Sesamum(Early)': 85,
  'Sesamum(Late)': 110,
  'Sesamum(Summer)': 85,
  'Groundnut(Rain)': 115,
  'Groundnut(Winter)': 115,
  'Matpe(Blackgram)': 90,
  'Pedisein(Greengram)': 75,
  'Gram(Chick pea)': 100,
  'Pesingon(Pigeon pea)': 150,
  Onion: 110,
  Garlic: 120,
  Potato: 95,
  Chillie: 135,
  Sunflower: 95,
  Sugarcane: 300,
};

function addDays(isoDate, days) {
  const date = new Date(`${isoDate}T12:00:00`);
  if (Number.isNaN(date.getTime())) return isoDate;
  date.setDate(date.getDate() + days);
  return date.toISOString().slice(0, 10);
}

const MILESTONE_LABELS = {
  my: {
    basal: 'အခြေခံမြေသြဇာနှင့် ရေစစ်ဆေးရန်',
    weed: 'ပထမအကြိမ် ပေါင်းသင်ရန်',
    topdress: 'အပင်ပွား/အပွင့်ချိန် မြေသြဇာနှင့် ပိုးမွှားစစ်ဆေးရန်',
    preharvest: 'ရိတ်သိမ်းမီ စိုက်ခင်းစစ်ဆေးရန်',
    harvest: 'ရိတ်သိမ်းချိန် ပြင်ဆင်ရန်',
  },
  en: {
    basal: 'Check water & basal fertilizer',
    weed: 'First weeding',
    topdress: 'Top-dress fertilizer & pest check',
    preharvest: 'Pre-harvest field check',
    harvest: 'Prepare for harvest',
  },
};

export function generateCropCalendarTasks({
  cropName,
  farmName,
  sowingDate,
  lang = 'my',
}) {
  if (!sowingDate || !cropName) return [];
  const duration = CROP_DURATIONS_DAYS[cropName] || 105;
  const labels = MILESTONE_LABELS[lang] || MILESTONE_LABELS.my;
  const labelPrefix = farmName ? `${cropName} · ${farmName}` : cropName;

  const schedule = [
    { offset: 7, key: 'basal' },
    { offset: Math.round(duration * 0.25), key: 'weed' },
    { offset: Math.round(duration * 0.5), key: 'topdress' },
    { offset: Math.max(duration - 14, 15), key: 'preharvest' },
    { offset: duration, key: 'harvest' },
  ];

  return schedule.map(({ offset, key }) => ({
    id: crypto.randomUUID(),
    crop: labelPrefix,
    title: labels[key],
    date: addDays(sowingDate, offset),
    done: false,
  }));
}

export function estimateHarvestDate(cropName, sowingDate) {
  if (!sowingDate) return '';
  const duration = CROP_DURATIONS_DAYS[cropName] || 105;
  return addDays(sowingDate, duration);
}
