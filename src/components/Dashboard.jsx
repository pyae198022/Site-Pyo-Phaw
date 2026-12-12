import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowRight,
  CloudRain,
  CloudSun,
  Droplets,
  LocateFixed,
  Sprout,
  Sun,
  Thermometer,
  Wind,
  Wheat,
  RefreshCw,
  AlertCircle,
  CalendarDays,
  History,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { getWeatherDescription } from '../i18n/translations';
import { WeatherSkyArt } from './BrandArt';

const WEATHER_URL = 'https://api.open-meteo.com/v1/forecast';

function readPendingTasks(user) {
  try {
    const key = `site-pyo-phaw-farm-tools:${user?.id || user?.phone || user?.email || 'farmer'}`;
    const saved = JSON.parse(localStorage.getItem(key) || '{"tasks":[]}');
    return Array.isArray(saved.tasks) ? saved.tasks.filter((task) => !task.done) : [];
  } catch {
    return [];
  }
}

function WeatherCard({ token, user }) {
  const { t, lang } = useLanguage();
  const [weather, setWeather] = useState(null);
  const [location, setLocation] = useState('');
  const [status, setStatus] = useState('idle');
  const [message, setMessage] = useState('');

  const cropTasks = useMemo(() => readPendingTasks(user), [user]);

  const loadWeather = async (coords) => {
    setStatus('loading');
    setMessage('');
    try {
      const query = new URLSearchParams({
        latitude: String(coords.latitude),
        longitude: String(coords.longitude),
        current:
          'temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m',
        daily: 'weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max',
        timezone: 'auto',
        forecast_days: '3',
      });
      const response = await fetch(`${WEATHER_URL}?${query}`);
      if (!response.ok) throw new Error(t.dashboard.weatherErrorTitle);
      const data = await response.json();
      setWeather(data);
      setLocation(coords.label || '');
      setStatus('loaded');
      localStorage.setItem('site-pyo-phaw-location', JSON.stringify(coords));
    } catch (error) {
      setMessage(error.message || t.dashboard.weatherErrorTitle);
      setStatus('error');
    }
  };

  const askForLocation = () => {
    if (!navigator.geolocation) {
      setStatus('error');
      setMessage(t.onboarding.locationDenied);
      return;
    }
    setStatus('loading');
    setMessage(t.dashboard.checkingWeather);
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => loadWeather({ latitude: coords.latitude, longitude: coords.longitude }),
      () => {
        setStatus('error');
        setMessage(t.onboarding.locationDenied);
      },
      { enableHighAccuracy: false, timeout: 12000, maximumAge: 300000 },
    );
  };

  useEffect(() => {
    let active = true;
    const loadFarmWeather = async () => {
      try {
        const response = await fetch('/api/v1/farms', {
          headers: { Authorization: `Bearer ${token}` },
        });
        const farms = response.ok ? await response.json() : [];
        const farm = farms.find((item) => item.latitude != null && item.longitude != null);
        if (active && farm) {
          loadWeather({
            latitude: farm.latitude,
            longitude: farm.longitude,
            label: farm.name || '',
          });
          return;
        }
      } catch {
        /* Fall back to saved device location. */
      }
      try {
        const saved = JSON.parse(localStorage.getItem('site-pyo-phaw-location') || 'null');
        if (active && saved?.latitude != null && saved?.longitude != null) loadWeather(saved);
      } catch {
        /* Ignore invalid saved location. */
      }
    };
    loadFarmWeather();
    return () => {
      active = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [token]);

  const current = weather?.current;
  const rain =
    current?.precipitation > 0 || weather?.daily?.precipitation_probability_max?.[0] >= 60;
  const upcomingTask = cropTasks.find((task) => {
    const daysAway = (new Date(`${task.date}T12:00:00`) - new Date()) / 86400000;
    return daysAway >= -0.5 && daysAway <= 3;
  });
  const taskForecastIndex = upcomingTask
    ? weather?.daily?.time?.indexOf(upcomingTask.date) ?? -1
    : -1;
  const rainForTask =
    taskForecastIndex >= 0
      ? (taskForecastIndex === 0 && current?.precipitation > 0) ||
        weather?.daily?.precipitation_probability_max?.[taskForecastIndex] >= 60
      : rain;

  const displayLocation = location || t.dashboard.weatherLocationDefault;

  return (
    <section
      className="relative overflow-hidden rounded-2xl bg-[#163f2e] text-white shadow-[0_14px_34px_-14px_rgba(20,52,38,0.45)]"
      aria-labelledby="weather-title"
    >
      <div className="pointer-events-none absolute right-0 bottom-0 w-72 h-48 hidden sm:block">
        <WeatherSkyArt isRain={Boolean(rain)} />
      </div>

      <div className="relative p-5 sm:p-7 space-y-6">
        <div className="flex items-start justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider text-[#b7d1c1]">
              {t.dashboard.weatherLabel}
            </p>
            <h2 id="weather-title" className="mt-1 text-xl font-bold text-white">
              {displayLocation}
            </h2>
          </div>
          {status === 'loaded' && (
            <button
              type="button"
              onClick={askForLocation}
              className="inline-flex min-h-10 min-w-10 items-center justify-center gap-1.5 rounded-xl bg-white/10 px-3 text-xs font-semibold text-white hover:bg-white/18 transition-colors cursor-pointer"
              aria-label={t.dashboard.refreshWeather}
            >
              <RefreshCw size={15} aria-hidden="true" />
              <span className="hidden sm:inline">{t.dashboard.refreshWeather}</span>
            </button>
          )}
        </div>

        {status === 'loaded' && current ? (
          <>
            <div className="flex flex-wrap items-end justify-between gap-6">
              <div className="flex items-center gap-4">
                {current.is_day ? (
                  <Sun size={42} className="text-[#f3c15b] shrink-0" aria-hidden="true" />
                ) : (
                  <CloudSun size={42} className="text-[#f3c15b] shrink-0" aria-hidden="true" />
                )}
                <div>
                  <p className="text-5xl font-bold tracking-tight tabular-nums leading-none">
                    {Math.round(current.temperature_2m)}°C
                  </p>
                  <p className="mt-1.5 text-sm text-[#d2e5d8]">
                    {getWeatherDescription(current.weather_code, lang)}
                  </p>
                </div>
              </div>

              <dl className="grid grid-cols-2 sm:grid-cols-4 gap-x-6 gap-y-3 text-sm border-t sm:border-t-0 pt-4 sm:pt-0 border-white/12 w-full sm:w-auto">
                <div>
                  <dt className="text-xs text-[#b7d1c1] flex items-center gap-1.5">
                    <Thermometer size={13} aria-hidden="true" />
                    {t.dashboard.feelsLike}
                  </dt>
                  <dd className="font-semibold tabular-nums mt-0.5">
                    {Math.round(current.apparent_temperature)}°C
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-[#b7d1c1] flex items-center gap-1.5">
                    <Droplets size={13} aria-hidden="true" />
                    {t.dashboard.humidity}
                  </dt>
                  <dd className="font-semibold tabular-nums mt-0.5">
                    {current.relative_humidity_2m}%
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-[#b7d1c1] flex items-center gap-1.5">
                    <CloudRain size={13} aria-hidden="true" />
                    {t.dashboard.rain}
                  </dt>
                  <dd className="font-semibold tabular-nums mt-0.5">
                    {current.precipitation} mm
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-[#b7d1c1] flex items-center gap-1.5">
                    <Wind size={13} aria-hidden="true" />
                    {t.dashboard.wind}
                  </dt>
                  <dd className="font-semibold tabular-nums mt-0.5">
                    {Math.round(current.wind_speed_10m)} km/h
                  </dd>
                </div>
              </dl>
            </div>

            <div className="grid gap-3 lg:grid-cols-[1.2fr_1fr] items-stretch">
              <div className="rounded-xl bg-white/10 px-4 py-3 text-sm leading-relaxed text-white/95">
                <span className="font-semibold text-[#f3c15b]">{t.dashboard.farmTipLabel}: </span>
                {upcomingTask
                  ? `${upcomingTask.crop}: ${upcomingTask.title} (${upcomingTask.date}). ${
                      rainForTask ? t.dashboard.tipTaskRain : t.dashboard.tipTaskOk
                    }`
                  : rain
                    ? t.dashboard.tipRain
                    : t.dashboard.tipDry}
              </div>

              <div className="grid grid-cols-3 gap-2">
                {weather.daily.time.map((date, index) => (
                  <div
                    key={date}
                    className="rounded-xl bg-white/8 px-2.5 py-2.5 text-center border border-white/10"
                  >
                    <p className="text-[11px] font-medium text-[#b7d1c1]">
                      {index === 0
                        ? t.dashboard.today
                        : new Date(`${date}T12:00:00`).toLocaleDateString(
                            lang === 'my' ? 'my-MM' : 'en',
                            { weekday: 'short' },
                          )}
                    </p>
                    <p className="mt-1 text-sm font-bold tabular-nums">
                      {Math.round(weather.daily.temperature_2m_max[index])}°{' '}
                      <span className="font-normal text-white/65">
                        {Math.round(weather.daily.temperature_2m_min[index])}°
                      </span>
                    </p>
                    <p className="mt-0.5 text-[11px] text-[#cde0d4] tabular-nums">
                      {weather.daily.precipitation_probability_max[index]}%
                    </p>
                  </div>
                ))}
              </div>
            </div>
          </>
        ) : (
          <div className="rounded-xl border border-white/12 bg-white/6 p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div className="flex items-start gap-3">
              {status === 'error' ? (
                <AlertCircle className="mt-0.5 shrink-0 text-[#f3c15b]" size={20} aria-hidden="true" />
              ) : (
                <CloudSun className="mt-0.5 shrink-0 text-[#f3c15b]" size={20} aria-hidden="true" />
              )}
              <div>
                <p className="font-semibold text-sm sm:text-base text-white">
                  {status === 'loading'
                    ? t.dashboard.checkingWeather
                    : status === 'error'
                      ? t.dashboard.weatherErrorTitle
                      : t.dashboard.weatherPromptTitle}
                </p>
                <p className="mt-0.5 max-w-lg text-sm text-[#cde0d4]">
                  {message || t.dashboard.weatherPromptBody}
                </p>
              </div>
            </div>
            <button
              type="button"
              onClick={askForLocation}
              disabled={status === 'loading'}
              className="btn-gold shrink-0"
            >
              <LocateFixed size={17} aria-hidden="true" />
              {status === 'loading' ? t.dashboard.checkingWeather : t.dashboard.useLocationBtn}
            </button>
          </div>
        )}
      </div>
    </section>
  );
}

export default function Dashboard({ onNavigate }) {
  const { token, user } = useAuth();
  const { t } = useLanguage();
  const farmerName = user?.fullName || '';

  return (
    <div className="page-shell">
      <header>
        <p className="text-sm font-semibold text-[#1b4d38]">
          {t.dashboard.greeting}
          {farmerName ? ` · ${farmerName}` : ''}
        </p>
        <h1 className="mt-1 text-2xl sm:text-3xl font-bold text-[#17231b]">
          {t.dashboard.headline}
        </h1>
        <p className="mt-1.5 max-w-2xl text-sm sm:text-base text-[#515e54]">
          {t.dashboard.subheadline}
        </p>
      </header>

      <WeatherCard token={token} user={user} />

      <section aria-labelledby="farm-actions-title" className="space-y-4">
        <h2 id="farm-actions-title" className="text-lg sm:text-xl font-bold text-[#17231b]">
          {t.dashboard.actionsHeading}
        </h2>

        <div className="grid gap-4 md:grid-cols-2">
          <button
            type="button"
            onClick={() => onNavigate('cropType')}
            className="surface-card group relative overflow-hidden p-6 text-left transition-all hover:border-[#9eb7a7] hover:-translate-y-0.5 cursor-pointer flex flex-col justify-between min-h-[164px]"
          >
            <div className="flex items-start justify-between gap-4">
              <div>
                <h3 className="text-lg sm:text-xl font-bold text-[#17231b]">
                  {t.dashboard.cropAdviceTitle}
                </h3>
                <p className="mt-1.5 text-sm text-[#515e54] leading-relaxed">
                  {t.dashboard.cropAdviceDesc}
                </p>
              </div>
              <Sprout size={24} className="shrink-0 text-[#1b4d38]" aria-hidden="true" />
            </div>
            <span className="mt-5 inline-flex items-center gap-2 text-sm font-semibold text-[#1b4d38]">
              {t.dashboard.cropAdviceCta}
              <ArrowRight size={16} className="transition-transform group-hover:translate-x-1" aria-hidden="true" />
            </span>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('cropYield')}
            className="surface-card group relative overflow-hidden p-6 text-left transition-all hover:border-[#d9ba85] hover:-translate-y-0.5 cursor-pointer flex flex-col justify-between min-h-[164px]"
          >
            <div className="flex items-start justify-between gap-4">
              <div>
                <h3 className="text-lg sm:text-xl font-bold text-[#17231b]">
                  {t.dashboard.harvestTitle}
                </h3>
                <p className="mt-1.5 text-sm text-[#515e54] leading-relaxed">
                  {t.dashboard.harvestDesc}
                </p>
              </div>
              <Wheat size={24} className="shrink-0 text-[#b46914]" aria-hidden="true" />
            </div>
            <span className="mt-5 inline-flex items-center gap-2 text-sm font-semibold text-[#9c5710]">
              {t.dashboard.harvestCta}
              <ArrowRight size={16} className="transition-transform group-hover:translate-x-1" aria-hidden="true" />
            </span>
          </button>
        </div>

        <div className="surface-card divide-y divide-[#ece9df] sm:divide-y-0 sm:divide-x sm:grid sm:grid-cols-2">
          <button
            type="button"
            onClick={() => onNavigate('farmTools')}
            className="group flex items-center gap-4 p-4 sm:p-5 text-left hover:bg-[#faf9f6] transition-colors cursor-pointer rounded-t-2xl sm:rounded-tr-none sm:rounded-l-2xl"
          >
            <CalendarDays size={20} className="shrink-0 text-[#1b4d38]" aria-hidden="true" />
            <div className="min-w-0 flex-1">
              <p className="text-sm sm:text-base font-semibold text-[#17231b]">
                {t.dashboard.plannerCardTitle}
              </p>
              <p className="text-xs sm:text-sm text-[#515e54] mt-0.5 truncate">
                {t.dashboard.plannerCardDesc}
              </p>
            </div>
            <ArrowRight size={16} className="shrink-0 text-[#657268] group-hover:text-[#17231b] transition-colors" aria-hidden="true" />
          </button>

          <button
            type="button"
            onClick={() => onNavigate('predictionHistory')}
            className="group flex items-center gap-4 p-4 sm:p-5 text-left hover:bg-[#faf9f6] transition-colors cursor-pointer rounded-b-2xl sm:rounded-bl-none sm:rounded-r-2xl"
          >
            <History size={20} className="shrink-0 text-[#87553f]" aria-hidden="true" />
            <div className="min-w-0 flex-1">
              <p className="text-sm sm:text-base font-semibold text-[#17231b]">
                {t.dashboard.historyCardTitle}
              </p>
              <p className="text-xs sm:text-sm text-[#515e54] mt-0.5 truncate">
                {t.dashboard.historyCardDesc}
              </p>
            </div>
            <ArrowRight size={16} className="shrink-0 text-[#657268] group-hover:text-[#17231b] transition-colors" aria-hidden="true" />
          </button>
        </div>
      </section>
    </div>
  );
}
