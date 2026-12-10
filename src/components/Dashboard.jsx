import React, { useEffect, useState } from 'react';
import {
  ArrowRight, CloudRain, CloudSun, Droplets, LocateFixed, MapPin,
  Sprout, Sun, Thermometer, Wind, Wheat, RefreshCw, AlertCircle,
} from 'lucide-react';

const WEATHER_URL = 'https://api.open-meteo.com/v1/forecast';
const WEATHER_CODES = {
  0: 'Clear sky', 1: 'Mostly clear', 2: 'Partly cloudy', 3: 'Cloudy',
  45: 'Foggy', 48: 'Foggy', 51: 'Light drizzle', 53: 'Drizzle', 55: 'Heavy drizzle',
  61: 'Light rain', 63: 'Rain', 65: 'Heavy rain', 71: 'Light snow', 73: 'Snow',
  75: 'Heavy snow', 80: 'Rain showers', 81: 'Rain showers', 82: 'Heavy showers',
  95: 'Thunderstorm', 96: 'Thunderstorm', 99: 'Strong thunderstorm',
};

function WeatherCard() {
  const [weather, setWeather] = useState(null);
  const [location, setLocation] = useState('Your farm location');
  const [status, setStatus] = useState('idle');
  const [message, setMessage] = useState('');

  const loadWeather = async (coords) => {
    setStatus('loading');
    setMessage('');
    try {
      const query = new URLSearchParams({
        latitude: String(coords.latitude), longitude: String(coords.longitude),
        current: 'temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m',
        daily: 'weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max',
        timezone: 'auto', forecast_days: '3',
      });
      const response = await fetch(`${WEATHER_URL}?${query}`);
      if (!response.ok) throw new Error('Weather could not be loaded. Please try again.');
      const data = await response.json();
      setWeather(data);
      setLocation('Current location');
      setStatus('loaded');
      localStorage.setItem('site-pyo-phaw-location', JSON.stringify(coords));
    } catch (error) {
      setMessage(error.message || 'Weather could not be loaded.');
      setStatus('error');
    }
  };

  const askForLocation = () => {
    if (!navigator.geolocation) {
      setStatus('error');
      setMessage('Location is not available on this device.');
      return;
    }
    setStatus('loading');
    setMessage('Allow location access to see weather for your farm.');
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => loadWeather({ latitude: coords.latitude, longitude: coords.longitude }),
      () => {
        setStatus('error');
        setMessage('Location access was not available. Allow it in your browser settings and try again.');
      },
      { enableHighAccuracy: false, timeout: 12000, maximumAge: 300000 },
    );
  };

  useEffect(() => {
    try {
      const saved = JSON.parse(localStorage.getItem('site-pyo-phaw-location') || 'null');
      if (saved?.latitude && saved?.longitude) loadWeather(saved);
    } catch { /* Ignore invalid saved location. */ }
  }, []);

  const current = weather?.current;
  const rain = current?.precipitation > 0 || (weather?.daily?.precipitation_probability_max?.[0] >= 60);

  return (
    <section className="overflow-hidden rounded-3xl bg-[#123b2c] text-white shadow-lg" aria-labelledby="weather-title">
      <div className="grid lg:grid-cols-[1.2fr_0.8fr]">
        <div className="p-6 sm:p-8">
          <div className="flex items-start justify-between gap-4">
            <div>
              <p className="text-sm font-semibold text-[#cde8ce]">ရာသီဥတု · WEATHER</p>
              <h2 id="weather-title" className="mt-1 text-2xl font-bold">Today on your farm</h2>
              <p className="mt-2 flex items-center gap-1.5 text-sm text-white/75"><MapPin size={15} />{location}</p>
            </div>
            {status === 'loaded' && <button type="button" onClick={askForLocation} className="rounded-xl p-2 text-white/80 hover:bg-white/10" aria-label="Refresh weather"><RefreshCw size={18} /></button>}
          </div>

          {status === 'loaded' && current ? (
            <>
              <div className="mt-8 flex flex-wrap items-center gap-x-8 gap-y-5">
                <div className="flex items-center gap-3">
                  {current.is_day ? <Sun size={44} className="text-[#f4bd59]" /> : <CloudSun size={44} className="text-[#f4bd59]" />}
                  <div><p className="text-5xl font-bold tracking-tight">{Math.round(current.temperature_2m)}°</p><p className="text-white/75">{WEATHER_CODES[current.weather_code] || 'Current conditions'}</p></div>
                </div>
                <div className="grid grid-cols-2 gap-x-6 gap-y-3 text-sm text-white/85">
                  <span className="flex items-center gap-2"><Thermometer size={16} />Feels {Math.round(current.apparent_temperature)}°</span>
                  <span className="flex items-center gap-2"><Droplets size={16} />Humidity {current.relative_humidity_2m}%</span>
                  <span className="flex items-center gap-2"><CloudRain size={16} />Rain {current.precipitation} mm</span>
                  <span className="flex items-center gap-2"><Wind size={16} />Wind {Math.round(current.wind_speed_10m)} km/h</span>
                </div>
              </div>
              <div className="mt-7 rounded-2xl bg-white/10 px-4 py-3 text-sm">
                <span className="font-semibold text-[#f4d793]">Farm tip · </span>
                {rain ? 'Rain may come today. Check your field drainage and postpone spraying.' : 'No heavy rain expected today. A good time to check soil moisture before watering.'}
              </div>
              <div className="mt-5 flex gap-3 overflow-x-auto pb-1">
                {weather.daily.time.map((date, index) => (
                  <div key={date} className="min-w-[100px] rounded-xl border border-white/15 px-3 py-2.5 text-center">
                    <p className="text-xs text-white/65">{index === 0 ? 'Today' : new Date(`${date}T12:00:00`).toLocaleDateString('en', { weekday: 'short' })}</p>
                    <p className="mt-1 text-sm font-semibold">{Math.round(weather.daily.temperature_2m_max[index])}° <span className="font-normal text-white/60">{Math.round(weather.daily.temperature_2m_min[index])}°</span></p>
                    <p className="mt-1 text-[11px] text-white/65">Rain {weather.daily.precipitation_probability_max[index]}%</p>
                  </div>
                ))}
              </div>
              <p className="mt-3 text-[11px] text-white/45">Live forecast · Open-Meteo · {weather.timezone}</p>
            </>
          ) : (
            <div className="mt-8 rounded-2xl border border-white/15 bg-white/5 p-5">
              <div className="flex items-start gap-3">
                {status === 'error' ? <AlertCircle className="mt-0.5 shrink-0 text-[#f4bd59]" size={21} /> : <CloudSun className="mt-0.5 shrink-0 text-[#f4bd59]" size={21} />}
                <div><p className="font-semibold">{status === 'loading' ? 'Finding local weather…' : status === 'error' ? 'Could not get your weather' : 'See weather for your farm'}</p><p className="mt-1 max-w-lg text-sm leading-relaxed text-white/70">{message || 'Share your location to get today’s weather and a simple field tip. Your location stays on this device.'}</p></div>
              </div>
              <button type="button" onClick={askForLocation} disabled={status === 'loading'} className="mt-4 inline-flex min-h-12 items-center gap-2 rounded-xl bg-[#f3bd59] px-5 font-bold text-[#253622] hover:bg-[#ffd37e] disabled:opacity-60"><LocateFixed size={18} />{status === 'loading' ? 'Checking…' : 'Use my location'}</button>
            </div>
          )}
        </div>
        <div className="hidden lg:flex items-center justify-center bg-[radial-gradient(circle_at_50%_35%,rgba(243,189,89,.22),transparent_42%)] p-8" aria-hidden="true">
          <div className="relative flex h-64 w-64 items-center justify-center rounded-full border border-white/10 bg-white/[0.03]"><div className="absolute h-48 w-48 rounded-full border border-white/10" /><div className="absolute h-32 w-32 rounded-full border border-white/10" /><Sun size={92} strokeWidth={1.1} className="text-[#f4bd59]" /><Sprout size={60} strokeWidth={1.3} className="absolute bottom-7 right-5 text-[#b7d7a4]" /></div>
        </div>
      </div>
    </section>
  );
}

export default function Dashboard({ onNavigate }) {
  return (
    <div className="page-shell space-y-7 sm:space-y-9">
      <header className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-sm font-semibold text-forest-700">မင်္ဂလာပါ · MINGALABA</p>
          <h1 className="mt-1 text-3xl font-bold tracking-tight text-gray-900 sm:text-4xl">Your farm, at a glance</h1>
          <p className="mt-2 max-w-2xl text-base leading-relaxed text-gray-600">Easy weather updates and growing advice, all in one place.</p>
        </div>
        <span className="w-fit rounded-full bg-white px-4 py-2 text-sm font-medium text-gray-600 shadow-sm">စိုက်ပျိုးရေးအကူအညီ · Farmer support</span>
      </header>

      <WeatherCard />

      <section aria-labelledby="farm-actions-title">
        <div className="mb-4"><p className="text-sm font-semibold text-forest-700">သင့်အတွက် အကူအညီများ</p><h2 id="farm-actions-title" className="mt-1 text-xl font-bold text-gray-900">What would you like help with?</h2></div>
        <div className="grid gap-4 md:grid-cols-2">
          <button type="button" onClick={() => onNavigate('cropType')} className="group flex min-h-[180px] items-center gap-5 rounded-3xl border border-[#dcebd9] bg-[#f3f8ef] p-5 text-left transition hover:-translate-y-0.5 hover:shadow-md sm:p-7">
            <span className="flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl bg-[#dcebd9] text-forest-700"><Sprout size={32} /></span>
            <span className="min-w-0 flex-1"><span className="block text-xl font-bold text-gray-900">What should I plant?</span><span className="mt-1 block text-sm text-gray-600">Get crop ideas for your soil and growing conditions.</span><span className="mt-4 inline-flex items-center gap-2 font-semibold text-forest-700">Find suitable crops <ArrowRight size={17} className="transition group-hover:translate-x-1" /></span></span>
          </button>
          <button type="button" onClick={() => onNavigate('cropYield')} className="group flex min-h-[180px] items-center gap-5 rounded-3xl border border-[#f0e3c8] bg-[#fff9ed] p-5 text-left transition hover:-translate-y-0.5 hover:shadow-md sm:p-7">
            <span className="flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl bg-[#f7e9c9] text-[#8c5b14]"><Wheat size={32} /></span>
            <span className="min-w-0 flex-1"><span className="block text-xl font-bold text-gray-900">How much might I harvest?</span><span className="mt-1 block text-sm text-gray-600">Estimate your farm’s crop production before harvest.</span><span className="mt-4 inline-flex items-center gap-2 font-semibold text-[#8c5b14]">Estimate my harvest <ArrowRight size={17} className="transition group-hover:translate-x-1" /></span></span>
          </button>
        </div>
      </section>

      <section className="rounded-3xl border border-gray-200 bg-white p-5 sm:p-7">
        <div className="flex items-start gap-4">
          <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-blue-50 text-blue-700"><MapPin size={24} /></span>
          <div className="flex-1"><h2 className="font-bold text-gray-900">A little help getting started</h2><p className="mt-1 text-sm leading-relaxed text-gray-600">For a better crop or harvest estimate, add your farm’s location, soil, and planted area. You can ask someone you trust to help with setup.</p></div>
          <button type="button" onClick={() => onNavigate('predictionHistory')} className="hidden shrink-0 items-center gap-1 text-sm font-semibold text-forest-700 sm:flex">My past estimates <ArrowRight size={16} /></button>
        </div>
        <button type="button" onClick={() => onNavigate('predictionHistory')} className="mt-4 inline-flex min-h-11 items-center gap-2 rounded-xl border border-gray-200 px-4 text-sm font-semibold text-gray-700 sm:hidden">My past estimates <ArrowRight size={16} /></button>
      </section>
      <p className="text-center text-xs text-gray-400">Site Pyo Phaw · စိုက်ပျိုးရေးအတွက် နေ့စဉ်အကူအညီ</p>
    </div>
  );
}
