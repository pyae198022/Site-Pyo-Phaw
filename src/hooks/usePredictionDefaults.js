import { useEffect, useMemo, useState } from 'react';
import { fetchFarms, REGIONS } from '../services/apiService';
import { fetchAnnualClimate, geocodeByName } from '../services/climateService';
import { pickActiveFarm } from '../services/farmStore';

const CLIMATE_YEAR = 2023;

export default function usePredictionDefaults() {
  const [base, setBase] = useState(null);
  const [climate, setClimate] = useState(null);

  useEffect(() => {
    let cancelled = false;

    fetchFarms()
      .then((farms) => {
        if (cancelled || !Array.isArray(farms) || farms.length === 0) return;
        const farm = pickActiveFarm(farms);
        const region = farm?.regionName;
        if (!region || !REGIONS.includes(region)) return;
        setBase({
          farmName: farm.name || null,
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
      regionHint: base?.farmName
        ? `${base.farmName}${base.township ? ` · ${base.township}` : ''}`
        : base?.township || null,
      sownAcre: base?.areaAcres ?? null,
      avgTemperature: climate?.avgTemperature ?? null,
      totalRainfall: climate?.totalRainfall ?? null,
      avgHumidity: climate?.avgHumidity ?? null,
    }),
    [base, climate],
  );
}
