import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowRight,
  CloudRain,
  CloudSun,
  Droplets,
  LocateFixed,
  Sprout,
  Sun,
  Wind,
  Wheat,
  RefreshCw,
  AlertCircle,
  CalendarDays,
  History,
  Check,
  CheckCircle2,
  Clock,
  Plus,
  MapPin,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { getShortWeekday, getWeatherDescription } from '../i18n/translations';
import {
  farmToolsKeyFor,
  pickActiveFarm,
  readFarmToolsStore,
  writeFarmToolsStore,
} from '../services/farmStore';
import {
  getTaskWeatherStatus,
  getWeatherTodoItems,
} from '../services/weatherTaskRecommendations';
import { getConditionTheme, getTemperatureTheme } from '../services/weatherTheme';
import { InfoBanner } from './PageHeader';
import { NewsCardPreview } from './NewsPage';
import { GuidesCardPreview } from './CropGuidesPage';

const WEATHER_URL = 'https://api.open-meteo.com/v1/forecast';
const GUIDE_KEY = 'site-pyo-phaw-guide-dismissed';

function StartHereGuide() {
  const { t, lang } = useLanguage();
  const [open, setOpen] = useState(() => {
    try {
      return localStorage.getItem(GUIDE_KEY) !== '1';
    } catch {
      return true;
    }
  });

  if (!open) return null;

  const steps = [t.dashboard.howTo1, t.dashboard.howTo2, t.dashboard.howTo3];
  const numerals = lang === 'my' ? ['၁', '၂', '၃'] : ['1', '2', '3'];

  return (
    <section className="surface-card p-4 sm:p-5 space-y-3.5" aria-labelledby="start-here-title">
      <h2 id="start-here-title" className="text-lg font-bold text-[#17231b]">
        {t.dashboard.howToTitle}
      </h2>
      <ol className="space-y-3">
        {steps.map((text, index) => (
          <li key={text} className="flex items-start gap-3">
            <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#1b4d38] text-base font-bold text-white">
              {numerals[index]}
            </span>
            <p className="pt-1 text-base leading-relaxed text-[#17231b]">{text}</p>
          </li>
        ))}
      </ol>
      <button
        type="button"
        onClick={() => {
          try {
            localStorage.setItem(GUIDE_KEY, '1');
          } catch {
            /* Keep the guide visible if storage is blocked. */
          }
          setOpen(false);
        }}
        className="btn-secondary w-full sm:w-auto"
      >
        {t.dashboard.howToDismiss}
      </button>
    </section>
  );
}

function WeatherCard({ token, weather, onWeatherLoaded }) {
  const { t, lang } = useLanguage();
  const [location, setLocation] = useState('');
  const [status, setStatus] = useState(weather ? 'loaded' : 'idle');
  const [message, setMessage] = useState('');

  const loadWeather = async (coords) => {
    setStatus('loading');
    setMessage('');
    try {
      const query = new URLSearchParams({
        latitude: String(coords.latitude),
        longitude: String(coords.longitude),
        current:
          'temperature_2m,relative_humidity_2m,is_day,precipitation,weather_code,wind_speed_10m',
        daily: 'temperature_2m_max,temperature_2m_min,precipitation_probability_max',
        timezone: 'auto',
        forecast_days: '3',
      });
      const response = await fetch(`${WEATHER_URL}?${query}`);
      if (!response.ok) throw new Error(t.dashboard.weatherErrorTitle);
      const data = await response.json();
      onWeatherLoaded(data);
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
    setMessage('');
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
        const activeFarm = pickActiveFarm(farms);
        const farmWithCoords =
          activeFarm?.latitude != null && activeFarm?.longitude != null
            ? activeFarm
            : farms.find((item) => item.latitude != null && item.longitude != null);
        if (active && farmWithCoords) {
          loadWeather({
            latitude: farmWithCoords.latitude,
            longitude: farmWithCoords.longitude,
            label: farmWithCoords.name || '',
          });
          return;
        }
        if (active && activeFarm?.name) {
          setLocation(activeFarm.name);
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
  const displayLocation = location || t.dashboard.weatherLocationDefault;
  const heat = getTemperatureTheme(current?.temperature_2m);
  const condition = getConditionTheme(current?.weather_code, current?.is_day ?? true);
  const heatLabels = {
    cold: t.dashboard.tempCold,
    mild: t.dashboard.tempMild,
    warm: t.dashboard.tempWarm,
    hot: t.dashboard.tempHot,
  };

  return (
    <section
      className="rounded-2xl bg-forest-900 text-white shadow-[var(--shadow-elevated)] p-5 sm:p-6 space-y-5"
      aria-labelledby="weather-title"
    >
      <div className="flex items-center justify-between gap-4">
        <div className="min-w-0">
          <p className="text-xs font-medium text-forest-200">{t.dashboard.weatherLabel}</p>
          <h2 id="weather-title" className="text-lg font-bold text-white truncate">
            {displayLocation}
          </h2>
        </div>
        {status === 'loaded' && (
          <button
            type="button"
            onClick={askForLocation}
            className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-white/10 text-white hover:bg-white/20 transition-colors cursor-pointer shrink-0"
            aria-label={t.dashboard.refreshWeather}
            title={t.dashboard.refreshWeather}
          >
            <RefreshCw size={16} aria-hidden="true" />
          </button>
        )}
      </div>

      {status === 'loaded' && current ? (
        <>
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div className="flex items-center gap-3.5">
              {current.is_day ? (
                <Sun size={40} className="shrink-0" style={{ color: condition.color }} aria-hidden="true" />
              ) : (
                <CloudSun size={40} className="shrink-0" style={{ color: condition.color }} aria-hidden="true" />
              )}
              <div>
                <div className="flex items-center gap-2.5">
                  <p
                    className="text-4xl font-bold tracking-tight tabular-nums leading-none"
                    style={{ color: heat.color }}
                  >
                    {Math.round(current.temperature_2m)}°C
                  </p>
                  <span className="inline-flex items-center gap-1.5 rounded-full bg-white/10 px-2.5 py-1 text-xs font-semibold text-white/90">
                    <span
                      className="h-2 w-2 shrink-0 rounded-full"
                      style={{ backgroundColor: heat.color }}
                      aria-hidden="true"
                    />
                    {heatLabels[heat.key]}
                  </span>
                </div>
                <p className="mt-1.5 text-sm text-forest-100">
                  {getWeatherDescription(current.weather_code, lang)}
                </p>
              </div>
            </div>

            <dl className="grid grid-cols-3 gap-3 sm:gap-6 rounded-xl bg-white/10 px-3 py-3 border border-white/15">
              <div>
                <dt className="text-sm text-forest-100 flex items-center gap-1">
                  <Droplets size={14} aria-hidden="true" />
                  <span>{t.dashboard.humidity}</span>
                </dt>
                <dd className="text-sm font-bold tabular-nums mt-0.5">
                  {current.relative_humidity_2m}%
                </dd>
              </div>
              <div>
                <dt className="text-sm text-forest-100 flex items-center gap-1">
                  <CloudRain
                    size={14}
                    aria-hidden="true"
                    style={
                      current.precipitation > 0 ? { color: 'var(--color-cond-rain)' } : undefined
                    }
                  />
                  <span>{t.dashboard.rain}</span>
                </dt>
                <dd className="text-sm font-bold tabular-nums mt-0.5">
                  {current.precipitation} mm
                </dd>
              </div>
              <div>
                <dt className="text-sm text-forest-100 flex items-center gap-1">
                  <Wind size={14} aria-hidden="true" />
                  <span>{t.dashboard.wind}</span>
                </dt>
                <dd className="text-sm font-bold tabular-nums mt-0.5">
                  {Math.round(current.wind_speed_10m)} km/h
                </dd>
              </div>
            </dl>
          </div>

          <div className="grid grid-cols-3 gap-2.5 pt-4 border-t border-white/15">
            {weather.daily.time.map((date, index) => {
              const dayHeat = getTemperatureTheme(weather.daily.temperature_2m_max[index]);
              const rainChance = weather.daily.precipitation_probability_max[index];
              return (
                <div
                  key={date}
                  className="rounded-xl bg-white/10 px-3 py-2 text-center border border-white/15"
                >
                  <p className="text-xs font-medium text-forest-200">
                    {index === 0 ? t.dashboard.today : getShortWeekday(date, lang)}
                  </p>
                  <p
                    className="mt-0.5 text-sm font-bold tabular-nums"
                    style={{ color: dayHeat.color }}
                  >
                    {Math.round(weather.daily.temperature_2m_max[index])}°{' '}
                    <span className="text-xs font-normal text-white/70">
                      / {Math.round(weather.daily.temperature_2m_min[index])}°
                    </span>
                  </p>
                  <p
                    className="mt-0.5 text-xs tabular-nums leading-snug text-forest-200"
                    style={rainChance >= 60 ? { color: 'var(--color-cond-rain)' } : undefined}
                  >
                    {t.dashboard.rainChance} {rainChance}%
                  </p>
                </div>
              );
            })}
          </div>
        </>
      ) : (
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pt-1">
          <div className="flex items-center gap-2.5">
            {status === 'error' ? (
              <AlertCircle className="shrink-0 text-harvest-300" size={19} aria-hidden="true" />
            ) : (
              <CloudSun className="shrink-0 text-harvest-300" size={19} aria-hidden="true" />
            )}
            <p className="text-sm font-medium text-forest-100">
              {status === 'loading'
                ? t.dashboard.checkingWeather
                : status === 'error'
                  ? message || t.dashboard.weatherErrorTitle
                  : t.dashboard.weatherPromptTitle}
            </p>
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
    </section>
  );
}

function TodayTodosSection({ weather, user, onNavigate }) {
  const { t } = useLanguage();
  const storeKey = farmToolsKeyFor(user);
  const [store, setStore] = useState(() => readFarmToolsStore(storeKey));

  const weatherTodos = useMemo(() => getWeatherTodoItems(weather), [weather]);
  const pendingTasks = useMemo(
    () => (Array.isArray(store.tasks) ? store.tasks.filter((task) => !task.done).slice(0, 3) : []),
    [store.tasks],
  );

  if (weatherTodos.length === 0 && pendingTasks.length === 0) {
    return null;
  }

  const toggleTask = (id) => {
    const next = {
      ...store,
      tasks: (store.tasks || []).map((task) =>
        task.id === id ? { ...task, done: !task.done } : task,
      ),
    };
    try {
      writeFarmToolsStore(storeKey, next);
      setStore(next);
    } catch {
      // Ignore storage write errors
    }
  };

  const recBadge = (tone) => {
    if (tone === 'good') {
      return {
        label: t.todayTodos.badgeGood,
        cls: 'bg-[#eff7f1] text-[#184c32] border-[#cde2d2]',
        Icon: CheckCircle2,
      };
    }
    if (tone === 'avoid') {
      return {
        label: t.todayTodos.badgeAvoid,
        cls: 'bg-[#fdf8eb] text-[#724b10] border-[#efe0b3]',
        Icon: Clock,
      };
    }
    return {
      label: t.todayTodos.badgeDo,
      cls: 'bg-[#f2f6fc] text-[#1e3a6e] border-[#d3e1f5]',
      Icon: CheckCircle2,
    };
  };

  const taskStatusBadge = (status) => {
    if (status === 'delay') {
      return {
        label: t.todayTodos.taskDelay,
        cls: 'bg-[#fef4f4] text-[#8d1c1c] border-[#f4c7c7]',
      };
    }
    if (status === 'caution') {
      return {
        label: t.todayTodos.taskCaution,
        cls: 'bg-[#fdf8eb] text-[#724b10] border-[#efe0b3]',
      };
    }
    if (status === 'good') {
      return {
        label: t.todayTodos.taskGood,
        cls: 'bg-[#eff7f1] text-[#184c32] border-[#cde2d2]',
      };
    }
    return null;
  };

  return (
    <section aria-labelledby="today-todo-title" className="space-y-3">
      <div className="flex items-center justify-between gap-3">
        <h2 id="today-todo-title" className="text-lg font-bold text-[#17231b]">
          {t.todayTodos.title}
        </h2>
        <button
          type="button"
          onClick={() => onNavigate('farmTools')}
          className="inline-flex min-h-9 items-center gap-1 rounded-xl px-2.5 text-xs font-semibold text-[#1b4d38] hover:bg-[#ece9df] transition-colors cursor-pointer"
        >
          <Plus size={14} aria-hidden="true" />
          {t.todayTodos.addTask}
        </button>
      </div>

      <div className="surface-card divide-y divide-[#ece9df]">
        {pendingTasks.length > 0 && (
          <ul className="divide-y divide-[#ece9df]" aria-label={t.todayTodos.yourTasks}>
            {pendingTasks.map((task) => {
              const status = weather ? getTaskWeatherStatus(task, weather) : null;
              const badge = taskStatusBadge(status);
              return (
                <li
                  key={task.id}
                  className="flex items-center justify-between gap-3 px-4 py-3.5 sm:px-5"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <button
                      type="button"
                      onClick={() => toggleTask(task.id)}
                      aria-label={`Mark ${task.title} complete`}
                      className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full border-2 border-[#b7bfb5] text-transparent hover:border-[#1b4d38] transition-colors cursor-pointer"
                    >
                      <Check size={15} aria-hidden="true" />
                    </button>
                    <div className="min-w-0">
                      <p className="text-sm sm:text-base font-semibold text-[#17231b] truncate">
                        {task.title}
                      </p>
                      <p className="text-xs text-[#515e54] truncate">
                        {task.crop} · {task.date}
                      </p>
                    </div>
                  </div>
                  {badge && (
                    <span
                      className={`shrink-0 rounded-full border px-2.5 py-0.5 text-[11px] font-semibold ${badge.cls}`}
                    >
                      {badge.label}
                    </span>
                  )}
                </li>
              );
            })}
          </ul>
        )}

        {weatherTodos.length > 0 && (
          <ul className="divide-y divide-[#ece9df]" aria-label={t.todayTodos.weatherPicks}>
            {weatherTodos.map((item) => {
              const badge = recBadge(item.tone);
              const StatusIcon = badge.Icon;
              const text = t.todayTodos.items[item.id] || item.id;
              return (
                <li
                  key={item.id}
                  className="flex items-center justify-between gap-3 px-4 py-3.5 sm:px-5"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <StatusIcon
                      size={18}
                      className={`shrink-0 ${
                        item.tone === 'avoid'
                          ? 'text-[#9c5710]'
                          : item.tone === 'good'
                            ? 'text-[#1b4d38]'
                            : 'text-[#1e3a6e]'
                      }`}
                      aria-hidden="true"
                    />
                    <span className="text-sm sm:text-base font-medium text-[#17231b]">
                      {text}
                    </span>
                  </div>
                  <span
                    className={`shrink-0 rounded-full border px-2.5 py-0.5 text-[11px] font-semibold ${badge.cls}`}
                  >
                    {badge.label}
                  </span>
                </li>
              );
            })}
          </ul>
        )}
      </div>
    </section>
  );
}

export default function Dashboard({ onNavigate }) {
  const { token, user } = useAuth();
  const { t } = useLanguage();
  const [weather, setWeather] = useState(null);
  const farmerName = user?.fullName || '';
  const userKey = user?.id || user?.phone || user?.email || 'farmer';

  return (
    <div className="page-shell">
      <header className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <p className="text-base font-semibold text-[#1b4d38]">
            {t.dashboard.greeting}
            {farmerName ? ` · ${farmerName}` : ''}
          </p>
          <h1 className="mt-0.5 text-2xl sm:text-3xl font-bold text-[#17231b]">
            {t.dashboard.headline}
          </h1>
          <p className="mt-1.5 max-w-xl text-base leading-relaxed text-[#515e54]">
            {t.dashboard.subheadline}
          </p>
        </div>
        <button
          type="button"
          onClick={() => onNavigate('myFarms')}
          className="btn-secondary"
        >
          <MapPin size={15} className="text-[#1b4d38]" aria-hidden="true" />
          {t.myFarms.manageFarmsLink}
        </button>
      </header>

      <StartHereGuide />

      <WeatherCard token={token} weather={weather} onWeatherLoaded={setWeather} />

      <TodayTodosSection
        key={userKey}
        weather={weather}
        user={user}
        onNavigate={onNavigate}
      />

      <NewsCardPreview onNavigate={onNavigate} />

      <GuidesCardPreview onNavigate={onNavigate} />

      <section aria-label={t.dashboard.actionsHeading} className="space-y-3">
        <div>
          <h2 className="text-lg font-bold text-[#17231b]">{t.dashboard.actionsHeading}</h2>
          <p className="mt-0.5 text-base text-[#515e54]">{t.dashboard.actionsSub}</p>
        </div>
        <div className="grid gap-3">
          <button
            type="button"
            onClick={() => onNavigate('cropType')}
            className="surface-card group p-5 text-left transition-colors hover:border-[#9eb7a7] cursor-pointer flex items-start gap-4 border-l-8 border-l-[#1b4d38]"
          >
            <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-[#e7f2eb] text-[#1b4d38]">
              <Sprout size={26} aria-hidden="true" />
            </span>
            <span className="min-w-0 flex-1">
              <span className="block text-lg font-bold text-[#17231b]">
                {t.dashboard.cropAdviceTitle}
              </span>
              <span className="mt-1 block text-base leading-relaxed text-[#515e54]">
                {t.dashboard.cropAdviceDesc}
              </span>
              <span className="mt-3 inline-flex items-center gap-1.5 text-base font-bold text-[#1b4d38]">
                {t.dashboard.cropAdviceCta}
                <ArrowRight size={18} aria-hidden="true" />
              </span>
            </span>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('cropYield')}
            className="surface-card group p-5 text-left transition-colors hover:border-[#d9ba85] cursor-pointer flex items-start gap-4 border-l-8 border-l-[#e5a03c]"
          >
            <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-[#fbf3df] text-[#9c5710]">
              <Wheat size={26} aria-hidden="true" />
            </span>
            <span className="min-w-0 flex-1">
              <span className="block text-lg font-bold text-[#17231b]">
                {t.dashboard.harvestTitle}
              </span>
              <span className="mt-1 block text-base leading-relaxed text-[#515e54]">
                {t.dashboard.harvestDesc}
              </span>
              <span className="mt-3 inline-flex items-center gap-1.5 text-base font-bold text-[#9c5710]">
                {t.dashboard.harvestCta}
                <ArrowRight size={18} aria-hidden="true" />
              </span>
            </span>
          </button>
        </div>

        <div className="grid gap-3 sm:grid-cols-2">
          <button
            type="button"
            onClick={() => onNavigate('farmTools')}
            className="surface-card group flex items-start gap-3 p-4 text-left hover:bg-[#faf9f6] transition-colors cursor-pointer"
          >
            <CalendarDays size={22} className="mt-0.5 shrink-0 text-[#1b4d38]" aria-hidden="true" />
            <span className="min-w-0">
              <span className="block text-base font-bold text-[#17231b]">
                {t.dashboard.plannerCardTitle}
              </span>
              <span className="mt-0.5 block text-sm leading-relaxed text-[#515e54]">
                {t.dashboard.plannerCardDesc}
              </span>
            </span>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('predictionHistory')}
            className="surface-card group flex items-start gap-3 p-4 text-left hover:bg-[#faf9f6] transition-colors cursor-pointer"
          >
            <History size={22} className="mt-0.5 shrink-0 text-[#87553f]" aria-hidden="true" />
            <span className="min-w-0">
              <span className="block text-base font-bold text-[#17231b]">
                {t.dashboard.historyCardTitle}
              </span>
              <span className="mt-0.5 block text-sm leading-relaxed text-[#515e54]">
                {t.dashboard.historyCardDesc}
              </span>
            </span>
          </button>
        </div>
      </section>

      <InfoBanner title={t.dashboard.helperBannerTitle}>
        {t.dashboard.helperBannerBody}
      </InfoBanner>
    </div>
  );
}
