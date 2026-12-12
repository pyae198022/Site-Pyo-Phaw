# Site Pyo Phaw (စိုက်ပျိုးဖော်) — Agricultural Decision Support System

**Site Pyo Phaw** is a farmer-first agricultural decision support platform built for Myanmar farmers. It combines a bilingual (**Myanmar / English**) mobile-friendly web application, a Spring Boot core API backed by PostgreSQL, a Python FastAPI machine-learning service, and live weather/climate data from Open-Meteo.

---

## Key Features

### Farmer Experience & UI/UX
- **Bilingual Interface (`မြန်မာ` / `EN`)**: Instant 1-tap language switching persisted on the device, with localized Myanmar names for all 15 regions/states, 33 crops, plain-language soil descriptions, water sources, seasons, and weather descriptions.
- **Phone-First Authentication & Onboarding**: Registration and sign-in with Myanmar mobile numbers (`09...` normalized to `+95...`), password visibility toggle, and a guided 2-step setup for farmer profile and first farm registration (with optional 1-tap GPS detection).
- **Live Farm Weather & Field Tip**: Fetches current conditions and a 3-day forecast via Open-Meteo based on registered farm coordinates or device location, paired with a daily field tip and upcoming task awareness.
- **Crop Advice (`သီးနှံအကြံပြုချက်`)**: Predicts suitable crops for a farmer's region, soil type, water source, planting season, and acreage, with auto-filled farm and regional climate defaults and direct handoff to harvest estimation.
- **Harvest Estimate (`အထွက်နှုန်းခန့်မှန်းချက်`)**: Estimates total production (in tons), average yield per acre, and binary yield potential (`High` / `Low`) using regression and classification models.
- **My Past Estimates (`ယခင်ခန့်မှန်းချက်များ`)**: Paginated, farmer-scoped history of saved predictions persisted by Spring Boot.
- **Farm Planner & Records (`ခြံလုပ်ငန်းနှင့် မှတ်တမ်းများ`)**: Local device tracker for crop task reminders, field work & harvest logs, MMK costs/sales balance, and crop problem notes with photo attachments.

### Machine Learning & Data Mining Backend
- **Trained Artifacts (`backend/models/`)**: Pre-trained `feature_engineering` scikit-learn/joblib models (`crop_type`, `crop_yield`, `yield_level`)—never retrained on the fly during inference.
- **Supported Input Vocabulary**:
  - **15 Myanmar Regions/States**: Ayeyarwady, Bago, Chin, Kachin, Kayah, Kayin, Magway, Mandalay, Mon, Nay Pyi Taw, Rakhine, Sagaing, Shan, Tanintharyi, Yangon.
  - **11 Soil Types**, **2 Water Sources** (`Irrigation`, `Rainfed`), **3 Seeding Seasons** (`Rainy`, `Summer`, `Winter`), and **33 Crop Types**.
- **Analytics & Evaluation Endpoints**: Historical crop trends, dataset statistics, descriptive mining (association rules), K-Means clustering (`K = 8` with `log1p` + Min-Max scaling, Hopkins statistic, Elbow, Silhouette), ROC/AUC, cross-validation, and feature importance.

---

## System Architecture

```text
┌──────────────────────────────────────────────────────────┐
│  Frontend: React 19 + Vite 8 + Tailwind CSS v4 (:5173)   │
│  • Bilingual Myanmar/English UI & mobile bottom nav      │
│  • Open-Meteo live forecast & ERA5 climate normals       │
└───────────────┬────────────────────────────┬─────────────┘
                │ /api/v1/*                  │ /api/*
                ▼                            ▼
┌───────────────────────────────┐  ┌───────────────────────┐
│  Core Backend (:8080)         │  │  ML Backend (:8000)   │
│  Spring Boot 3.2.4 (Java 21)  │─▶│  FastAPI + Uvicorn    │
│  • JWT auth & Myanmar phone   │  │  • scikit-learn/joblib│
│  • PostgreSQL + Flyway (V1–16)│  │  • Clustering & eval  │
│  • Farm, profile, history API │  │  • Historical trends  │
└───────────────────────────────┘  └───────────────────────┘
```

During local development, [vite.config.js](file:///Users/pyaesone/Downloads/agri-decision-support/vite.config.js) proxies `/api/v1` to `http://localhost:8080` (Spring Boot) and `/api` to `http://localhost:8000` (FastAPI). Predictions requested from the frontend are routed through Spring Boot (`/api/v1/predictions/*`) so every request is authenticated, validated, and persisted to PostgreSQL before calling the ML service.

---

## Repository Structure

```text
agri-decision-support/
├── index.html                  # HTML entry with Inter & Noto Sans Myanmar fonts
├── package.json                # Frontend dependencies & scripts (Vite, Tailwind v4, oxlint)
├── vite.config.js              # Dev server proxy (/api/v1 -> :8080, /api -> :8000)
├── src/
│   ├── App.jsx                 # App shell, onboarding gate, desktop sidebar & mobile bottom bar
│   ├── index.css               # Design tokens, accessible form/control styles, layout utilities
│   ├── assets/                 # Real Myanmar farmer photography & icons
│   ├── context/
│   │   ├── AuthContext.jsx     # JWT session & auth API integration
│   │   └── LanguageContext.jsx # Myanmar ('my') / English ('en') state
│   ├── i18n/translations.js    # Complete UI copy & localized Myanmar crop/region/soil labels
│   ├── hooks/                  # Prediction defaults hook (farm + Open-Meteo climate normals)
│   ├── pages/                  # LoginPage & RegisterPage
│   ├── components/             # Dashboard, PredictionForm, Results, History, FarmTools, onboarding
│   └── services/               # apiService.js, climateService.js, predictionDefaults.js
├── spring-backend/
│   ├── pom.xml                 # Spring Boot 3.2.4, Java 21, Security, JPA, Flyway, PostgreSQL
│   └── src/main/
│       ├── resources/
│       │   ├── application.yml # Server, datasource, Flyway, JWT, ML service & CORS config
│       │   └── db/migration/   # Flyway SQL migrations (V1–V16, Myanmar locations & crops)
│       └── java/com/agripredict/
│           ├── auth/           # Registration, JWT login, Myanmar phone normalization
│           ├── config/         # SecurityConfig & CORS
│           ├── farmer/         # Profiles, farms, farm crops, weather, ML prediction orchestration
│           └── location/       # Regions & townships query APIs
├── backend/
│   ├── requirements.txt        # FastAPI, Uvicorn, Pydantic, scikit-learn, pandas, pytest, boto3
│   ├── app/
│   │   ├── main.py             # FastAPI app & CORS setup
│   │   ├── api/predict.py      # /api/health, /predict/*, /historical, /clustering/*, /evaluation/*
│   │   └── services/           # Model loader, preprocessing, prediction, clustering, evaluation
│   ├── models/                 # Trained joblib models, preprocessors & metrics manifests
│   ├── data/                   # Cleaned agricultural dataset & clustering reference data
│   └── tests/                  # FastAPI integration tests
└── docs/phase-2/               # Database specification, ERD & implementation checklist
```

---

## Local Development Setup

### Prerequisites
- **Node.js** 18+ and **npm**
- **Java 21** (with Maven wrapper `./mvnw` included in `spring-backend/`)
- **PostgreSQL** 15+
- **Python 3.12+**

### 1. Start the Python ML Backend (`:8000`)

```bash
cd backend
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --reload-dir app --host 0.0.0.0 --port 8000
```

Verify health at `http://localhost:8000/api/health`.

### 2. Start PostgreSQL & the Spring Boot Backend (`:8080`)

Create a PostgreSQL database (default `sait_pyo_phaw`) and supply the required environment variables—at minimum the database credentials and a Base64-encoded 32+ byte `AGRI_PREDICT_JWT_SECRET`:

```bash
export AGRI_PREDICT_DB_URL="jdbc:postgresql://localhost:5432/sait_pyo_phaw"
export AGRI_PREDICT_DB_USERNAME="sait_pyo_phaw"
export AGRI_PREDICT_DB_PASSWORD="your-db-password"
export AGRI_PREDICT_JWT_SECRET="$(openssl rand -base64 32)"
export AGRI_PREDICT_ML_SERVICE_URL="http://localhost:8000/api"

cd spring-backend
./mvnw spring-boot:run
```

Flyway runs migrations `V1` through `V16` automatically on startup (including Myanmar region/township and crop seed data).

### 3. Start the React Frontend (`:5173`)

```bash
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

### Optional Frontend Environment Variables
- `VITE_API_BASE_URL`: Override the FastAPI ML base URL in production (defaults to `/api`).
- `VITE_SPRING_API_BASE_URL`: Override the Spring Boot base URL in production (defaults to same-origin `/api/v1`).

---

## API Overview

### Spring Boot Core API (`/api/v1`)
| Domain | Endpoints |
|---|---|
| **Auth** | `POST /api/v1/auth/register`, `POST /api/v1/auth/login` |
| **Farmer Profile** | `GET /api/v1/farmer/profile`, `POST /api/v1/farmer/profile`, `PUT /api/v1/farmer/profile` |
| **Farms** | `GET /api/v1/farms`, `POST /api/v1/farms`, `GET /api/v1/farms/{farmId}`, `PUT /api/v1/farms/{farmId}`, `DELETE /api/v1/farms/{farmId}` |
| **Locations** | `GET /api/v1/locations/regions`, `GET /api/v1/locations/townships?regionId=...` |
| **Predictions & History** | `POST /api/v1/predictions/crop-type`, `POST /api/v1/predictions/crop-yield`, `POST /api/v1/predictions/yield-level`, `GET /api/v1/predictions/history` |
| **Farm Crops & Varieties** | `GET/POST/PUT /api/v1/farm-crops`, `GET/POST/PUT /api/v1/crop-varieties` |
| **Weather** | `GET /api/v1/weather/farm`, `GET /api/v1/weather/region`, `GET /api/v1/weather/forecasts`, `GET /api/v1/weather/historical` |

### FastAPI ML & Analytics API (`/api`)
- `GET /api/health` — Model load status and variant availability.
- `POST /api/predict/crop-type`, `POST /api/predict/crop-yield`, `POST /api/predict/yield-level` — Direct ML inference.
- `GET /api/compare`, `GET /api/historical`, `GET /api/historical/overview`, `GET /api/stats`, `GET /api/descriptive-mining` — Data mining and historical trends.
- `GET /api/clustering/*`, `GET /api/evaluation/*` — K-Means clustering profiles and Chapter 4 ROC/AUC, cross-validation, and feature importance metrics.

---

## Build, Lint & Test Commands

```bash
# Frontend lint & production bundle
npm run lint
npm run build

# Spring Boot test suite
cd spring-backend && ./mvnw test

# Python FastAPI integration tests
cd backend && pytest
```

---

## Image Attribution

Authentication pages use real Myanmar agricultural photography from Wikimedia Commons:
- `src/assets/myanmar-farmer.jpg`: *"A farmer near Kalaw"* (CC BY 2.0)
- `src/assets/myanmar-paddy.jpg`: *"Workers in a paddy field in burma"* (CC BY-SA 4.0)
