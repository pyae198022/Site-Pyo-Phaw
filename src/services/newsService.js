const ENDPOINT = '/api/news';

let inflight = null;
let lastPayload = null;

/**
 * Fetch Myanmar agriculture news + market/fertilizer prices from the FastAPI
 * proxy. Dedupes concurrent callers; results are also server-cached.
 */
export async function fetchNews({ refresh = false } = {}) {
  if (inflight && !refresh) return inflight;

  const url = refresh ? `${ENDPOINT}?refresh=1` : ENDPOINT;
  inflight = (async () => {
    try {
      const res = await fetch(url, { headers: { Accept: 'application/json' } });
      if (!res.ok) throw new Error(`news_http_${res.status}`);
      const data = await res.json();
      lastPayload = data;
      return data;
    } finally {
      inflight = null;
    }
  })();

  return inflight;
}

export function getCachedNews() {
  return lastPayload;
}
