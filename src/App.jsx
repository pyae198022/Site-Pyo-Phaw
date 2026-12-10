import React, { useEffect, useRef, useState } from 'react';
import Sidebar from './components/Sidebar';
import Dashboard from './components/Dashboard';
import CropTypePrediction from './components/CropTypePrediction';
import CropYieldPrediction from './components/CropYieldPrediction';
import PredictionHistory from './components/PredictionHistory';
import { Menu, X } from 'lucide-react';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import { useAuth } from './context/AuthContext';
import ProfileCompletion from './components/onboarding/ProfileCompletion';
import FirstFarm from './components/onboarding/FirstFarm';

const PAGES = {
  dashboard: 'dashboard',
  cropType: 'cropType',
  cropYield: 'cropYield',
  predictionHistory: 'predictionHistory',
  cropCategories: 'cropCategories',
  officialCrops: 'officialCrops',
  cropVarieties: 'cropVarieties',
  farmCropManagement: 'farmCropManagement',
  profileCompletion: 'profileCompletion',
  firstFarm: 'firstFarm',
  login: 'login',
  register: 'register',
};

const PAGE_META = {
  dashboard: { title: 'Home · ပင်မစာမျက်နှာ', crumb: 'Your farm' },
  cropType: { title: 'Crop advice · သီးနှံအကြံပြုချက်', crumb: 'Get advice' },
  cropYield: { title: 'Harvest estimate · အထွက်နှုန်း', crumb: 'Plan ahead' },
  predictionHistory: { title: 'My estimates · ယခင်ခန့်မှန်းချက်များ', crumb: 'Your activity' },
  cropCategories: { title: 'Crop Categories', crumb: 'Manage' },
  officialCrops: { title: 'Official Crops', crumb: 'Manage' },
  cropVarieties: { title: 'Crop Varieties', crumb: 'Manage' },
  farmCropManagement: { title: 'Farm Crop Mgmt', crumb: 'Manage' },
  profileCompletion: { title: 'Complete Profile', crumb: 'Onboarding' },
  firstFarm: { title: 'Register First Farm', crumb: 'Onboarding' },
};

function App() {
  const [activePage, setActivePage] = useState(PAGES.dashboard);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [onboardingChecked, setOnboardingChecked] = useState(false);
  const mainRef = useRef(null);
  const { user, token, isAuthenticated, logout } = useAuth();

  const navigate = (page) => {
    setActivePage(page);
    setSidebarOpen(false);
  };

  useEffect(() => {
    mainRef.current?.scrollTo({ top: 0 });
  }, [activePage]);

  useEffect(() => {
    const onKey = (e) => {
      if (e.key === 'Escape') setSidebarOpen(false);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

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
    } catch (_err) {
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

  const renderPage = () => {
    switch (activePage) {
      case PAGES.dashboard:
        return <Dashboard onNavigate={navigate} />;
      case PAGES.cropType:
        return <CropTypePrediction />;
      case PAGES.cropYield:
        return <CropYieldPrediction />;
      case PAGES.predictionHistory:
        return <PredictionHistory />;
      case PAGES.profileCompletion:
        return <ProfileCompletion onComplete={() => checkOnboardingState()} />;
      case PAGES.firstFarm:
        return <FirstFarm onComplete={() => checkOnboardingState()} />;
      default:
        return <Dashboard onNavigate={navigate} />;
    }
  };

  const meta = PAGE_META[activePage] || PAGE_META.dashboard;

  if (!isAuthenticated) {
    if (activePage === PAGES.register) {
      return <RegisterPage onNavigate={navigate} />;
    }
    return <LoginPage onNavigate={navigate} />;
  }

  if (!onboardingChecked) {
    return <div className="min-h-screen flex items-center justify-center">Loading...</div>;
  }

  return (
    <div className="flex h-screen overflow-hidden bg-[#f4f6f1]">
      <a
        href="#main-content"
        className="skip-link"
      >
        Skip to content
      </a>

      {sidebarOpen && (
        <div
          className="fixed inset-0 z-40 bg-forest-950/40 backdrop-blur-sm lg:hidden"
          onClick={() => setSidebarOpen(false)}
          aria-hidden="true"
        />
      )}

      <div
        className={`fixed inset-y-0 left-0 z-50 w-72 transform transition-transform duration-300 ease-in-out lg:relative lg:translate-x-0 ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <Sidebar activePage={activePage} onNavigate={navigate} />
      </div>

      <div className="flex-1 flex flex-col overflow-hidden min-w-0">
        <header className="lg:hidden flex items-center justify-between px-4 py-3 bg-white/90 backdrop-blur border-b border-gray-200/80">
          <button
            type="button"
            onClick={() => setSidebarOpen(!sidebarOpen)}
            className="p-2 rounded-lg hover:bg-gray-100 transition-colors"
            aria-label={sidebarOpen ? 'Close menu' : 'Open menu'}
            aria-expanded={sidebarOpen}
          >
            {sidebarOpen ? <X size={22} /> : <Menu size={22} />}
          </button>
          <div className="text-center min-w-0">
            <p className="text-sm font-bold text-forest-800 truncate">{meta.title}</p>
            <p className="text-[11px] text-gray-400">{meta.crumb}</p>
          </div>
          <div className="w-10" />
        </header>

        <header className="hidden lg:flex items-center justify-between px-8 py-3.5 bg-white/75 backdrop-blur-md border-b border-gray-200/70">
          <div>
            <p className="text-[11px] font-medium text-gray-400 uppercase tracking-wider">
              {meta.crumb}
            </p>
            <h2 className="text-sm font-semibold text-gray-800">{meta.title}</h2>
          </div>
          <div>
              <p className="text-xs text-gray-400">Site Pyo Phaw · Farmer support</p>
            <button
              type="button"
              onClick={() => logout()}
              className="ml-4 px-3 py-1 rounded-xs text-xs font-medium text-forest-600 hover:text-forest-800 transition-colors"
              aria-label="Sign out"
            >
              Sign out
            </button>
          </div>
          <div className="w-10" />
        </header>

        <main
          id="main-content"
          ref={mainRef}
          className="flex-1 overflow-y-auto"
          tabIndex={-1}
        >
          <div key={activePage} className="animate-fade-in">
            {renderPage()}
          </div>
        </main>
      </div>
    </div>
  );
}

export default App;
