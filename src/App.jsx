import React, { useEffect, useRef, useState } from 'react';
import Sidebar from './components/Sidebar';
import Dashboard from './components/Dashboard';
import CropTypePrediction from './components/CropTypePrediction';
import CropYieldPrediction from './components/CropYieldPrediction';
import PredictionHistory from './components/PredictionHistory';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import { useAuth } from './context/AuthContext';
import { useLanguage } from './context/LanguageContext';
import LanguageToggle from './components/LanguageToggle';
import { BrandMark } from './components/BrandArt';
import ProfileCompletion from './components/onboarding/ProfileCompletion';
import FirstFarm from './components/onboarding/FirstFarm';
import FarmTools from './components/FarmTools';
import MyFarms from './components/MyFarms';
import NewsPage from './components/NewsPage';
import CropGuidesPage from './components/CropGuidesPage';
import CropGuideDetailPage from './components/CropGuideDetailPage';
import {
  LayoutDashboard,
  Sprout,
  Wheat,
  CalendarDays,
  LogOut,
  Newspaper,
} from 'lucide-react';

const PAGES = {
  dashboard: 'dashboard',
  myFarms: 'myFarms',
  cropType: 'cropType',
  cropYield: 'cropYield',
  predictionHistory: 'predictionHistory',
  farmTools: 'farmTools',
  news: 'news',
  cropGuides: 'cropGuides',
  cropGuideDetail: 'cropGuideDetail',
  profileCompletion: 'profileCompletion',
  firstFarm: 'firstFarm',
  login: 'login',
  register: 'register',
};

function App() {
  const [activePage, setActivePage] = useState(PAGES.dashboard);
  const [preselectedCrop, setPreselectedCrop] = useState(null);
  const [selectedGuideId, setSelectedGuideId] = useState(null);
  const [onboardingChecked, setOnboardingChecked] = useState(false);
  const mainRef = useRef(null);
  const { user, token, isAuthenticated, logout } = useAuth();
  const { t } = useLanguage();

  const navigate = (page, options = {}) => {
    if (options.cropType) {
      setPreselectedCrop(options.cropType);
    }
    if (options.guideId) {
      setSelectedGuideId(options.guideId);
    }
    setActivePage(page);
  };

  useEffect(() => {
    mainRef.current?.scrollTo({ top: 0 });
  }, [activePage]);

  const checkOnboardingState = async () => {
    if (!token) return;
    try {
      const profileRes = await fetch('/api/v1/farmer/profile', {
        headers: { Authorization: `Bearer ${token}` },
      });

      let hasProfile = false;
      if (profileRes.ok) {
        const profile = await profileRes.json();
        hasProfile = !!profile?.id;
      } else if (profileRes.status === 401) {
        logout();
        return;
      }

      let hasFarms = false;
      if (hasProfile) {
        const farmsRes = await fetch('/api/v1/farms', {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (farmsRes.ok) {
          const farms = await farmsRes.json();
          hasFarms = Array.isArray(farms) && farms.length > 0;
        } else if (farmsRes.status === 401) {
          logout();
          return;
        }
      }

      if (!hasProfile) {
        setActivePage(PAGES.profileCompletion);
      } else if (!hasFarms) {
        setActivePage(PAGES.firstFarm);
      } else {
        setActivePage(PAGES.dashboard);
      }
    } catch {
      // Keep current page on transient network errors.
    } finally {
      setOnboardingChecked(true);
    }
  };

  useEffect(() => {
    if (isAuthenticated && token) {
      checkOnboardingState();
    } else {
      setOnboardingChecked(false);
      setActivePage(PAGES.login);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated, token]);

  const pageMeta = {
    dashboard: { title: t.navFull.dashboard },
    myFarms: { title: t.navFull.myFarms },
    cropType: { title: t.navFull.cropType },
    cropYield: { title: t.navFull.cropYield },
    predictionHistory: { title: t.navFull.predictionHistory },
    farmTools: { title: t.navFull.farmTools },
    news: { title: t.navFull.news },
    cropGuides: { title: t.navFull.cropGuides },
    cropGuideDetail: { title: t.cropGuides.pageTitle },
    profileCompletion: { title: t.navFull.profileCompletion },
    firstFarm: { title: t.navFull.firstFarm },
  };

  const renderPage = () => {
    switch (activePage) {
      case PAGES.dashboard:
        return <Dashboard onNavigate={navigate} />;
      case PAGES.myFarms:
        return <MyFarms />;
      case PAGES.cropType:
        return (
          <CropTypePrediction
            onEstimateYield={(crop) => navigate(PAGES.cropYield, { cropType: crop })}
          />
        );
      case PAGES.cropYield:
        return <CropYieldPrediction key={preselectedCrop || 'default'} initialCrop={preselectedCrop} />;
      case PAGES.predictionHistory:
        return <PredictionHistory />;
      case PAGES.farmTools:
        return <FarmTools />;
      case PAGES.news:
        return <NewsPage />;
      case PAGES.cropGuides:
        return (
          <CropGuidesPage
            onOpenGuide={(id) => navigate(PAGES.cropGuideDetail, { guideId: id })}
          />
        );
      case PAGES.cropGuideDetail:
        return (
          <CropGuideDetailPage
            key={selectedGuideId || 'none'}
            guideId={selectedGuideId}
            onBack={() => navigate(PAGES.cropGuides)}
          />
        );
      case PAGES.profileCompletion:
        return <ProfileCompletion onComplete={() => checkOnboardingState()} />;
      case PAGES.firstFarm:
        return <FirstFarm onComplete={() => checkOnboardingState()} />;
      default:
        return <Dashboard onNavigate={navigate} />;
    }
  };

  if (!isAuthenticated) {
    if (activePage === PAGES.register) {
      return <RegisterPage onNavigate={navigate} />;
    }
    return <LoginPage onNavigate={navigate} />;
  }

  if (!onboardingChecked) {
    return (
      <div className="min-h-dvh flex flex-col items-center justify-center gap-4 bg-[#f7f6f2] px-6 text-center">
        <BrandMark className="h-11 w-11" />
        <p className="text-sm font-medium text-[#515e54]">{t.loading}</p>
      </div>
    );
  }

  const isOnboarding =
    activePage === PAGES.profileCompletion || activePage === PAGES.firstFarm;
  const meta = pageMeta[activePage] || pageMeta.dashboard;

  if (isOnboarding) {
    return (
      <div className="min-h-dvh bg-[#f7f6f2] flex flex-col">
        <header className="flex items-center justify-between px-4 sm:px-8 py-4 border-b border-[#e4e1d8] bg-white">
          <div className="flex items-center gap-2.5">
            <BrandMark className="h-8 w-8" />
            <span className="text-sm font-bold text-[#17231b]">{t.brandName}</span>
          </div>
          <div className="flex items-center gap-2">
            <LanguageToggle />
            <button
              type="button"
              onClick={() => logout()}
              className="btn-secondary min-h-9 px-3 py-1.5 text-xs"
            >
              <LogOut size={14} aria-hidden="true" />
              <span className="hidden sm:inline">{t.signOut}</span>
            </button>
          </div>
        </header>
        <main className="flex-1 flex items-start sm:items-center justify-center p-4 sm:p-8">
          <div key={activePage} className="w-full max-w-lg animate-fade-in">
            {renderPage()}
          </div>
        </main>
      </div>
    );
  }

  const mobileNavItems = [
    { id: PAGES.dashboard, label: t.nav.dashboard, icon: LayoutDashboard },
    { id: PAGES.cropType, label: t.nav.cropType, icon: Sprout },
    { id: PAGES.cropYield, label: t.nav.cropYield, icon: Wheat },
    { id: PAGES.farmTools, label: t.nav.farmTools, icon: CalendarDays },
    { id: PAGES.news, label: t.nav.news, icon: Newspaper },
  ];

  return (
    <div className="flex h-dvh overflow-hidden bg-[#f7f6f2]">
      <a href="#main-content" className="skip-link">
        {t.skipToContent}
      </a>

      {/* Desktop Left Rail */}
      <div className="hidden lg:block w-64 shrink-0">
        <Sidebar
          activePage={activePage}
          onNavigate={navigate}
          onLogout={logout}
          user={user}
        />
      </div>

      <div className="flex-1 flex flex-col overflow-hidden min-w-0">
        {/* Mobile Top Bar */}
        <header className="lg:hidden flex items-center justify-between gap-2 px-4 py-2.5 bg-white/95 backdrop-blur-md border-b border-[#e4e1d8]">
          <div className="flex items-center gap-2.5 min-w-0">
            <BrandMark className="h-8 w-8 shrink-0" />
            <p className="text-sm font-bold text-[#17231b] truncate">{meta.title}</p>
          </div>
          <div className="flex items-center gap-1.5 shrink-0">
            <LanguageToggle />
            <button
              type="button"
              onClick={() => logout()}
              className="inline-flex h-10 w-10 items-center justify-center rounded-xl text-[#515e54] hover:bg-[#f1efe8] hover:text-[#17231b] cursor-pointer"
              aria-label={t.signOut}
              title={t.signOut}
            >
              <LogOut size={17} aria-hidden="true" />
            </button>
          </div>
        </header>

        <main
          id="main-content"
          ref={mainRef}
          className="flex-1 overflow-y-auto pb-24 lg:pb-8"
          tabIndex={-1}
        >
          <div key={activePage} className="animate-fade-in">
            {renderPage()}
          </div>
        </main>

        {/* Mobile Bottom Tab Bar */}
        <nav
          aria-label="Mobile navigation"
          className="lg:hidden fixed inset-x-0 bottom-0 z-40 border-t border-[#e4e1d8] bg-white/95 backdrop-blur-md bottom-nav-safe pt-1"
        >
          <ul className="grid grid-cols-5 max-w-lg mx-auto">
            {mobileNavItems.map(({ id, label, icon: Icon }) => {
              const active = activePage === id;
              return (
                <li key={id}>
                  <button
                    type="button"
                    onClick={() => navigate(id)}
                    aria-current={active ? 'page' : undefined}
                    className={`relative flex min-h-16 w-full flex-col items-center justify-center gap-1 px-1 py-1.5 text-center transition-colors cursor-pointer ${
                      active ? 'text-[#1b4d38] font-bold' : 'text-[#515e54] font-semibold'
                    }`}
                  >
                    {active && (
                      <span
                        className="absolute top-0 w-8 h-1 rounded-full bg-[#1b4d38]"
                        aria-hidden="true"
                      />
                    )}
                    <Icon size={24} strokeWidth={active ? 2.4 : 1.9} aria-hidden="true" />
                    <span className="text-[13px] leading-tight line-clamp-2 max-w-full px-0.5">
                      {label}
                    </span>
                  </button>
                </li>
              );
            })}
          </ul>
        </nav>
      </div>
    </div>
  );
}

export default App;
