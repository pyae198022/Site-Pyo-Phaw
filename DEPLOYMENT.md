# Deployment Guide — Site Pyo Phaw

Free-tier stack: **Vercel** (frontend) → **Render** (2 free services) → **Neon** (free Postgres) + **Backblaze B2** (model files).

```
Browser ──► Vercel (static React + rewrites)
              ├─ /api/v1/*  ──► Render: agri-spring-api  (Docker, Spring Boot) ──► Neon Postgres
              └─ /api/*     ──► Render: agri-ml-api      (Python, FastAPI)     ──► B2 (models)
```

The rewrites in `vercel.json` make every API call **same-origin** from the
browser: no CORS issues, no `VITE_*` env vars, and the hardcoded `/api/v1/…`
paths in `src/` keep working untouched.

---

## 0. Replace placeholders

After you know your service names, run (from the repo root):

```bash
sed -i '' \
  -e 's/YOUR_SPRING_SERVICE/agri-spring-api/g' \
  -e 's/YOUR_ML_SERVICE/agri-ml-api/g' \
  -e 's/YOUR_VERCEL_APP/YOUR_ACTUAL_VERCEL_APP_NAME/g' \
  render.yaml vercel.json
```

Commit and push before applying the Render blueprint.

## 1. Neon (free Postgres)

1. Create a free project at <https://neon.tech> → note the **pooled** or
   **direct** JDBC host, database name, user, password.
2. Connection string format:
   `jdbc:postgresql://<host>:5432/<db>?sslmode=require`
3. Nothing else to do: **Flyway is enabled** — Spring runs migrations
   `V1`–`V23` automatically on first boot against an empty database.

> Local dev is unaffected: without `AGRI_PREDICT_DB_URL` it falls back to
> `localhost:5432/sait_pyo_phaw`.

## 2. Render (2 free web services)

1. Render → **New → Blueprint** → connect this repo → it reads `render.yaml`.
2. Set the `sync: false` env vars (dashboard prompts you):

   | Service | Variable | Value |
   |---|---|---|
   | agri-spring-api | `AGRI_PREDICT_DB_URL` | your Neon JDBC URL (above) |
   | agri-spring-api | `AGRI_PREDICT_DB_USERNAME` | Neon user |
   | agri-spring-api | `AGRI_PREDICT_DB_PASSWORD` | Neon password |
   | agri-spring-api | `AGRI_PREDICT_JWT_SECRET` | `openssl rand -base64 48` (run locally) |
   | agri-ml-api | `B2_ENDPOINT_URL` | e.g. `https://s3.us-west-002.backblazeb2.com` |
   | agri-ml-api | `B2_ACCESS_KEY_ID` | B2 application key ID |
   | agri-ml-api | `B2_SECRET_ACCESS_KEY` | B2 application key |
   | agri-ml-api | `B2_BUCKET_NAME` | your model bucket |
   | agri-ml-api | `B2_REGION` | e.g. `us-west-002` |

3. Apply. First build: Spring ≈ 3–5 min (Maven), ML ≈ 2 min.
4. Health checks: Spring `/actuator/health`, ML `/api/health`.

## 3. Vercel (frontend)

1. Import the repo in Vercel → **Framework: Vite** → build `npm run build`,
   output `dist`.
2. No environment variables needed (rewrites handle the API).
3. Deploy, then put the real app URL into
   `AGRI_PREDICT_CORS_ALLOWED_ORIGINS` on Render (already filled if you ran
   the `sed` above) and redeploy the Spring service.

## 4. Verify

- `https://<your-app>.vercel.app/` loads, login/register work.
- `curl https://<spring>.onrender.com/actuator/health` → `{"status":"UP"}`
- `curl https://<ml>.onrender.com/api/health` → ok
- First prediction after idle → slow (~1 min cold start), subsequent fast.
- News feed loads (ML service fetches VOA/MEI server-side).

---

## Free-tier limits you must know

| Limit | Impact / mitigation |
|---|---|
| **750 instance-hours/month per Render workspace** (shared by both services) | Spring always-on ≈ 720 h. ML sleeps when idle (no traffic pinger — keep it that way) and wakes on demand. Do **not** add uptime monitors to both services. |
| **512 MB RAM / 0.1 CPU** | JVM heap capped at 60% via `JAVA_TOOL_OPTIONS`. DB pool = 5. |
| **Ephemeral disk** | ML re-downloads **537 MB** from B2 on every cold start (~60 s). |
| **Spin-down** | Idle ~15 min → sleeps; next request takes ~1 min (Spring `connect-timeout` is set to 150 s to survive this). |
| **crop-type model OOM** | `crop_type` RandomForest is **434 MB on disk, ~800 MB RAM** — it **cannot** load on a 512 MB instance. crop-type prediction will fail on Render free; crop-yield (102 MB) and yield-level (784 KB) work. To enable crop-type: Render paid instance (≥ 1 GB) or trim/retrain the model. |
| **Neon free** | 0.5 GB storage, 24/7 compute ends after inactivity (project auto-suspend) — fine for this app; Spring retries connections via Hikari. |
| **Vercel Hobby** | 100 GB bandwidth/month; rewrites count toward it. |

## Security posture (this deploy)

- Same-origin API via rewrites; explicit CSP + HSTS + nosniff + frame-deny
  headers on all frontend routes.
- Auth: stateless JWT (HS256, ≥ 32-byte Base64 secret), BCrypt(12),
  password min 8 chars, per-IP rate limit on login/register (429 after
  15/min, configurable via `AGRI_PREDICT_AUTH_RATE_LIMIT_PER_MINUTE`).
- Spring: `anyRequest().denyAll()` default, actuator health only, no
  Swagger, CORS allowlist, all queries parameterized.
- FastAPI: `APP_ENV=production` drops localhost origins; news fetches use
  hardcoded URLs with a 5 MB / 12 s cap; secrets only from env.
- Never commit `.env` files or real credentials; use Render's dashboard
  for `sync: false` values.
