import { useEffect, useMemo, useState } from 'react';
import { fetchFarms, REGIONS } from '../services/apiService';
import { fetchAnnualClimate, geocodeByName } from '../services/climateService';

// Matches DEFAULT_INPUTS.year and the newest year in the training dataset.
const CLIMATE_YEAR = 2023;

// Prefills prediction form fields from the authenticated farmer's first ACTIVE
// farm: region + township (location), areaAcres (sown area), and yearly
// climate normals at the farm coordinates (temperature, rainfall, humidity).
// Returns plain values; apply them with mergePredictionDefaults
// (src/services/predictionDefaults.js) so user-edited fields are never
// overwritten.
export default function usePredictionDefaults() {
  const [base, setBase] = useState(null);
  const [climate, setClimate] = useState(null);

  useEffect(() => {
    let cancelled = false;

    fetchFarms()
      .then((farms) => {
        if (cancelled || !Array.isArray(farms) || farms.length === 0) return;
        const farm = farms[0];
        const region = farm?.regionName;
        // The ML model only accepts the trained dataset regions.
        if (!region || !REGIONS.includes(region)) return;
        setBase({
          region,
          township: farm.townshipName || null,
          areaAcres: farm.areaAcres != null ? Number(farm.areaAcres) : null,
          latitude: farm.latitude != null ? Number(farm.latitude) : null,
          longitude: farm.longitude != null ? Number(farm.longitude) : null,
        });
      })
      .catch(() => {});

    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    if (!base) return;
    let cancelled = false;

    (async () => {
      let coords = null;
      if (base.latitude != null && base.longitude != null) {
        coords = { latitude: base.latitude, longitude: base.longitude };
      } else {
        // Farm has no GPS: fall back to the region centroid.
        coords = await geocodeByName(base.region);
      }
      if (!coords || cancelled) return;
      const normals = await fetchAnnualClimate(coords, CLIMATE_YEAR);
      if (!normals || cancelled) return;
      setClimate(normals);
    })().catch(() => {});

    return () => {
      cancelled = true;
    };
  }, [base]);

  return useMemo(
    () => ({
      region: base?.region || null,
      regionHint: base?.township ? `Your farm · ${base.township} township` : null,
      sownAcre: base?.areaAcres ?? null,
      avgTemperature: climate?.avgTemperature ?? null,
      totalRainfall: climate?.totalRainfall ?? null,
      avgHumidity: climate?.avgHumidity ?? null,
    }),
    [base, climate]
  );
}
