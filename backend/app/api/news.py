"""News feed: Myanmar agriculture RSS + market/fertilizer price board.

External sources (fetched server-side to avoid browser CORS):
  - VOA Burmese agriculture RSS
  - Myanmar Economic Insights open CSV (prices incl. fertiliser, rice, fuel)

Local dev (from the `backend/` directory):
    uvicorn app.main:app --reload --reload-dir app --host 0.0.0.0 --port 8000
"""

from __future__ import annotations

import csv
import io
import logging
import re
import threading
import time
import urllib.request
import xml.etree.ElementTree as ET
from email.utils import parsedate_to_datetime
from typing import Any

from fastapi import APIRouter

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/news", tags=["news"])

VOA_RSS_URL = "https://burmese.voanews.com/api/z_ujqql-vomx-tpeviroo"
MEI_CSV_URL = "https://www.myanmareconomicinsights.com/api/data?format=csv"
USER_AGENT = "SitePyoPhaw/1.0 (+news-aggregator)"
CACHE_TTL_SECONDS = 15 * 60
HTTP_TIMEOUT_SECONDS = 12
# Hard cap on downloaded bodies so a misbehaving source cannot exhaust memory.
MAX_HTTP_BYTES = 5 * 1024 * 1024

# Price rows worth showing to farmers (matched against `key` and `label`).
PRICE_KEY_ALLOW = {
    "fertiliser",
    "fertilizer",
    "urea",
    "dap",
    "rice",
    "rice_coarse",
    "rice_low_grade",
    "rice_basket",
    "maize",
    "onion",
    "palm_oil",
    "petrol_local",
    "octane_92",
    "diesel",
    "crude_oil_local",
}
PRICE_LABEL_RE = re.compile(
    r"fertili[sz]er|urea|rice|paddy|maize|onion|palm oil|petrol|diesel|octane|fuel",
    re.IGNORECASE,
)

_cache_lock = threading.Lock()
_cache: dict[str, Any] = {"at": 0.0, "data": None}


def _http_get(url: str) -> bytes:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=HTTP_TIMEOUT_SECONDS) as resp:
        data = resp.read(MAX_HTTP_BYTES + 1)
        if len(data) > MAX_HTTP_BYTES:
            raise ValueError(f"Response from {url} exceeds {MAX_HTTP_BYTES} bytes")
        return data


def _strip_html(text: str) -> str:
    return re.sub(r"\s+", " ", re.sub(r"<[^>]+>", "", text or "")).strip()


def _parse_pub_date(raw: str | None) -> str | None:
    if not raw:
        return None
    try:
        return parsedate_to_datetime(raw).isoformat()
    except (TypeError, ValueError):
        return None


def _fetch_articles() -> list[dict[str, Any]]:
    xml_bytes = _http_get(VOA_RSS_URL)
    root = ET.fromstring(xml_bytes)
    items: list[dict[str, Any]] = []
    for item in root.findall("./channel/item"):
        title = _strip_html(item.findtext("title") or "")
        description = _strip_html(item.findtext("description") or "")
        link = (item.findtext("link") or "").strip()
        if not title or not link:
            continue
        items.append(
            {
                "title": title,
                "summary": description[:400],
                "url": link,
                "publishedAt": _parse_pub_date(item.findtext("pubDate")),
                "source": "VOA မြန်မာ",
                "sourceKey": "voa",
            }
        )
        if len(items) >= 30:
            break
    return items


def _fetch_prices() -> list[dict[str, Any]]:
    csv_bytes = _http_get(MEI_CSV_URL)
    text = csv_bytes.decode("utf-8-sig", errors="replace")
    reader = csv.DictReader(io.StringIO(text))
    prices: list[dict[str, Any]] = []
    seen: set[tuple[str, str]] = set()

    for row in reader:
        if (row.get("category") or "").strip().lower() != "prices":
            continue
        key = (row.get("key") or "").strip().lower()
        label = (row.get("label") or "").strip()
        if key not in PRICE_KEY_ALLOW and not PRICE_LABEL_RE.search(label):
            continue

        observed = (row.get("observed_on") or "").strip()
        dedupe = (key or label.lower(), observed)
        if dedupe in seen:
            continue
        seen.add(dedupe)

        raw_value = (row.get("value") or "").strip()
        try:
            value: float | int = float(raw_value)
            if value.is_integer():
                value = int(value)
        except ValueError:
            continue

        prices.append(
            {
                "observedOn": observed,
                "label": label,
                "location": (row.get("location") or "").strip() or None,
                "value": value,
                "unit": (row.get("unit") or "").strip() or None,
                "source": (row.get("source") or "").strip() or None,
                "sourceUrl": (row.get("source_url") or "").strip() or None,
                "note": (row.get("note") or "").strip() or None,
                "key": key or None,
            }
        )

    prices.sort(key=lambda p: p["observedOn"] or "", reverse=True)
    return prices[:40]


def _build_payload() -> dict[str, Any]:
    articles: list[dict[str, Any]] = []
    prices: list[dict[str, Any]] = []
    errors: list[str] = []

    try:
        articles = _fetch_articles()
    except Exception as exc:  # noqa: BLE001 — degrade gracefully per source
        logger.warning("VOA RSS fetch failed: %s", exc)
        errors.append("voa")

    try:
        prices = _fetch_prices()
    except Exception as exc:  # noqa: BLE001
        logger.warning("MEI price CSV fetch failed: %s", exc)
        errors.append("mei")

    return {
        "articles": articles,
        "prices": prices,
        "fetchedAt": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "sources": {
            "voa": "https://burmese.voanews.com/z/7436",
            "mei": "https://www.myanmareconomicinsights.com/c/prices",
        },
        "errors": errors,
    }


@router.get("")
def get_news(refresh: bool = False) -> dict[str, Any]:
    """Return cached agriculture news articles and market price rows."""
    now = time.time()
    with _cache_lock:
        cached = _cache.get("data")
        if cached is not None and not refresh and now - float(_cache.get("at") or 0) < CACHE_TTL_SECONDS:
            return cached

    payload = _build_payload()
    with _cache_lock:
        _cache["at"] = time.time()
        _cache["data"] = payload
    return payload
