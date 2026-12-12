/**
 * Myanmar local agricultural weight conversions (metric tons <-> baskets / viss).
 * 1 metric ton = 1,000 kg; 1 Myanmar viss (ပိဿာ) = 1.63293 kg.
 * Standard Myanmar basket (တင်း) weights vary by crop.
 */

const KG_PER_TON = 1000;
const KG_PER_VISS = 1.63293;

// Standard kg per basket (တင်း) for basket-traded Myanmar crops
const KG_PER_BASKET = {
  Paddy: 20.865, // 46 lb standard Myanmar paddy basket
  Maize: 24.948, // 55 lb
  Wheat: 32.659, // 72 lb / 20 viss
  'Groundnut(Rain)': 11.34, // 25 lb unshelled
  'Groundnut(Winter)': 11.34,
  'Sesamum(Early)': 24.494, // 15 viss
  'Sesamum(Late)': 24.494,
  'Sesamum(Summer)': 24.494,
  Sunflower: 14.515, // 32 lb
  'Bocatepe(Cow Pea)': 32.659,
  'Butter Bean': 31.298,
  'Gram(Chick pea)': 31.298,
  'Matpe(Blackgram)': 32.659,
  'Panauk(Krishna mung)': 32.659,
  'Pebyugale(Duffin bean)': 31.298,
  'Pedisein(Greengram)': 32.659,
  'Pegya(Lima bean)': 31.298,
  'Pegyi(Lablab bean)': 31.298,
  'Pelun(Cow pea)': 32.659,
  'Pesingon(Pigeon pea)': 32.659,
  'Peyin(Rice bean)': 32.659,
  'Sadawpe(Garden pea)': 32.659,
  'Peboke(Soy bean)': 32.659,
};

/**
 * Converts predicted metric tons to local Myanmar units (baskets or viss).
 */
export function convertTonsToLocalUnit(tons, cropType, acres) {
  const numericTons = Number(tons);
  if (!Number.isFinite(numericTons) || numericTons < 0) return null;

  const basketKg = cropType ? KG_PER_BASKET[cropType] : null;
  const unitType = basketKg ? 'baskets' : 'viss';
  const kgPerUnit = basketKg || KG_PER_VISS;

  const quantity = (numericTons * KG_PER_TON) / kgPerUnit;
  const numericAcres = Number(acres);
  const perAcreQuantity =
    Number.isFinite(numericAcres) && numericAcres > 0
      ? quantity / numericAcres
      : null;

  return {
    unitType,
    quantity,
    perAcreQuantity,
    kgPerUnit,
  };
}
