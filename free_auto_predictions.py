#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Matchly Predictions - gunluk otomatik fikstur, analiz ve sonuc motoru.

Akis:
  1) ESPN acik API'sinden (ucretsiz, anahtar yok) fikstur + takim istatistikleri ceker
  2) Futbol icin Poisson, basketbol icin puan-farki tabanli gercek model calistirir
     (mainPick, oranlar, guven, Over/Under, KG, skor tahmini tamami veriden gelir)
  3) (Opsiyonel) LLM ile Turkce analiz metni uretir:
        - Gemini:        GEMINI_API_KEY (veya GEMINI_KEY)    [oncelik 1]
        - OpenAI uyumlu: AI_API_KEY (+ AI_BASE_URL, AI_MODEL) [oncelik 2]
        - GitHub Models: GITHUB_TOKEN + AI_PROVIDER=github-models
     Anahtar yoksa/istek basarisizsa GERCEK istatistiklerden sablon analiz yazilir.
  4) Bekleyen/bugun oynanan maclarin skorlarini ESPN'den alir, WON/LOST hesaplar,
     biten maclari docs/history.json'a ekler (gece settlement)
  5) docs/predictions.json, docs/basketpred, docs/history.json yazar
  6) ESPN bos donerse mevcut JSON'lar EZILMEZ (veri kaybi yok)
"""

from __future__ import annotations

import json
import math
import os
import re
import time
from datetime import datetime, timedelta, timezone
from pathlib import Path

import requests

# --------------------------------------------------------------------------- #
# Ayarlar
# --------------------------------------------------------------------------- #
BASE_DIR = Path(__file__).resolve().parent
DOCS_DIR = BASE_DIR / "docs"
FOOTBALL_PATH = DOCS_DIR / "predictions.json"
BASKETBALL_PATH = DOCS_DIR / "basketpred"
HISTORY_PATH = DOCS_DIR / "history.json"

VERSION = "v2.4.0"
TR_TZ = timezone(timedelta(hours=3))  # Turkiye sabit UTC+3

ESPN = "https://site.api.espn.com/apis/site/v2/sports"
ESPN_STANDINGS = "https://site.api.espn.com/apis/v2/sports"
# Dikkat: ESPN WAF "Mozilla/5.0 (bot)" gibi UA'lari 403 ile engelliyor; duz UA kullan.
HEADERS = {"User-Agent": "Mozilla/5.0", "Accept": "application/json"}
TIMEOUT = 20

DAYS_AHEAD = 7          # bugun .. +7 gun (TR takvimi)
MAX_FOOTBALL = 300      # yuksek/sinirsiz futbol ust limiti
MAX_BASKETBALL = 150    # yuksek/sinirsiz basketbol ust limiti
PER_DAY_FOOTBALL = 80
PER_DAY_BASKETBALL = 40
AI_MAX_CALLS = 150      # calisma basina AI cagrisi ust limiti
AI_DELAY = 1.0          # Hizli istek (Groq & GitHub Models sayesinde bekleme minimum)
AI_MAX_SECONDS = 900    # AI sure butcesi
DEFAULT_LEAGUE_AVG = 1.35
HOME_ADV = 1.10
AWAY_ADV = 0.93
NBA_HOME_COURT = 2.5
NBA_MARGIN_SD = 12.0

# Ust siralar once gelir; liglerin cogu sezon arasinda olsa da gunler bos kalmasin
FOOTBALL_LEAGUES = {
    "eng.1": "Premier League",
    "esp.1": "La Liga",
    "ita.1": "Serie A",
    "ger.1": "Bundesliga",
    "fra.1": "Ligue 1",
    "tur.1": "Süper Lig",
    "ned.1": "Eredivisie",
    "por.1": "Primeira Liga",
    "eng.2": "Championship",
    "sco.1": "Scottish Premiership",
    "esp.2": "La Liga 2",
    "ksa.1": "Saudi Pro League",
    "eng.3": "League One",
    "eng.4": "League Two",
    "eng.5": "National League",
    "fra.2": "Ligue 2",
    "sco.2": "Scottish Championship",
}
BASKETBALL_LEAGUES = {"nba": "NBA", "nbl": "NBL"}

FOOTBALL_PICKS = ("Home Win", "Draw", "Away Win", "Over 2.5", "Under 2.5")
BASKETBALL_PICKS = ("Home Win", "Away Win")


# --------------------------------------------------------------------------- #
# Yardimcilar
# --------------------------------------------------------------------------- #
def log(msg: str) -> None:
    print(msg, flush=True)


def get_json(url: str):
    """ESPN JSON cek; 4xx'te tekrar deneme yok, gecici hatada 2 deneme."""
    last_err = None
    for attempt in range(2):
        try:
            r = requests.get(url, headers=HEADERS, timeout=TIMEOUT)
            if r.status_code in (400, 403, 404):
                log(f"[warn] {r.status_code}: {url}")
                return None
            r.raise_for_status()
            return r.json()
        except Exception as e:  # noqa: BLE001
            last_err = e
            time.sleep(1.0 * (attempt + 1))
    log(f"[warn] istek basarisiz: {url} -> {last_err}")
    return None


import base64

def write_json_atomic(path: Path, payload) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    tmp = path.with_name(path.name + ".tmp")
    raw_json = json.dumps(payload, ensure_ascii=False)
    encoded = base64.b64encode(raw_json.encode("utf-8")).decode("utf-8")
    with open(tmp, "w", encoding="utf-8") as f:
        f.write(encoded)
    os.replace(tmp, path)


def read_json(path: Path):
    try:
        with open(path, "r", encoding="utf-8") as f:
            content = f.read().strip()
            try:
                decoded = base64.b64decode(content.encode("utf-8")).decode("utf-8")
                return json.loads(decoded)
            except Exception:
                return json.loads(content)
    except Exception:  # noqa: BLE001
        return None


def to_int(value):
    try:
        if value is None or value == "":
            return None
        return int(float(value))
    except Exception:  # noqa: BLE001
        return None


def parse_iso_utc(value: str):
    if not value:
        return None
    try:
        return datetime.fromisoformat(value.replace("Z", "+00:00")).astimezone(timezone.utc)
    except Exception:  # noqa: BLE001
        return None


def tr_date_key(dt_utc: datetime) -> str:
    return dt_utc.astimezone(TR_TZ).strftime("%Y-%m-%d")


def tr_time_str(dt_utc: datetime) -> str:
    return dt_utc.astimezone(TR_TZ).strftime("%H:%M")


def fair_odds(p: float, margin: float = 0.93) -> str:
    if not p or p <= 0:
        return "1.01"
    return f"{max(1.01, round(margin / p, 2)):.2f}"


# --------------------------------------------------------------------------- #
# ESPN veri cekme
# --------------------------------------------------------------------------- #
def fetch_scoreboard(sport_path: str, league: str, date_yyyymmdd: str):
    url = f"{ESPN}/{sport_path}/{league}/scoreboard?dates={date_yyyymmdd}"
    data = get_json(url)
    if not data:
        return []
    return data.get("events", []) or []


def fetch_soccer_standings(league: str):
    """{team_id: {gp, gf, ga, name}} + lig ortalama golu dondurur."""
    data = get_json(f"{ESPN_STANDINGS}/soccer/{league}/standings")
    teams: dict[str, dict] = {}
    if not data:
        return teams, DEFAULT_LEAGUE_AVG
    for child in data.get("children", []) or []:
        entries = (child.get("standings") or {}).get("entries", []) or []
        for entry in entries:
            stats = {s.get("name"): s.get("value") for s in entry.get("stats", []) or []}
            gp = to_int(stats.get("gamesPlayed")) or 0
            if gp <= 0:
                continue
            team = entry.get("team") or {}
            tid = str(team.get("id") or "")
            if not tid:
                continue
            teams[tid] = {
                "name": team.get("displayName") or "",
                "gp": gp,
                "gf": float(stats.get("pointsFor") or 0),
                "ga": float(stats.get("pointsAgainst") or 0),
                "points": float(stats.get("points") or 0),
            }
    total_gp = sum(t["gp"] for t in teams.values())
    total_gf = sum(t["gf"] for t in teams.values())
    league_avg = (total_gf / total_gp) if total_gp else DEFAULT_LEAGUE_AVG
    return teams, max(0.8, min(2.2, league_avg))


def fetch_basketball_standings(league: str = "nba"):
    """{team_id: {pf, pa, name}} (mac basi ortalama sayi)."""
    data = get_json(f"{ESPN_STANDINGS}/basketball/{league}/standings")
    teams: dict[str, dict] = {}
    if not data:
        return teams
    for child in data.get("children", []) or []:
        entries = (child.get("standings") or {}).get("entries", []) or []
        for entry in entries:
            stats = {s.get("name"): s.get("value") for s in entry.get("stats", []) or []}
            team = entry.get("team") or {}
            tid = str(team.get("id") or "")
            pf = stats.get("avgPointsFor")
            pa = stats.get("avgPointsAgainst")
            if not tid or pf is None or pa is None:
                continue
            teams[tid] = {
                "name": team.get("displayName") or "",
                "pf": float(pf),
                "pa": float(pa),
            }
    return teams


def parse_competitor(comp: dict) -> dict:
    team = comp.get("team") or {}
    logo = team.get("logo") or ""
    if not logo:
        logos = team.get("logos") or []
        if logos and isinstance(logos[0], dict):
            logo = logos[0].get("href") or ""
    return {
        "id": str(team.get("id") or ""),
        "name": team.get("displayName") or team.get("name") or "Unknown",
        "score": to_int(comp.get("score")),
        "form": (comp.get("form") or "").strip(),
        "logo": logo,
    }


def parse_event(event: dict) -> dict | None:
    """ESPN event -> notr dict. Eksikse None."""
    try:
        competition = (event.get("competitions") or [{}])[0]
        competitors = competition.get("competitors") or []
        if len(competitors) < 2:
            return None
        home = next((c for c in competitors if c.get("homeAway") == "home"), None)
        away = next((c for c in competitors if c.get("homeAway") == "away"), None)
        if home is None or away is None:
            home, away = competitors[0], competitors[1]
        kickoff = parse_iso_utc(event.get("date") or "")
        if kickoff is None:
            return None

        status_block = competition.get("status") or event.get("status") or {}
        status_type = status_block.get("type") or {}
        state = (status_type.get("state") or "pre").lower()
        status_name = (status_type.get("name") or "").upper()

        home_c = parse_competitor(home)
        away_c = parse_competitor(away)
        return {
            "espn_id": str(event.get("id") or ""),
            "home": home_c,
            "away": away_c,
            "kickoff_utc": kickoff,
            "date_key": tr_date_key(kickoff),
            "time": tr_time_str(kickoff),
            "state": state,
            "status_name": status_name,
            "canceled": ("CANCEL" in status_name) or ("POSTPON" in status_name) or ("ABANDON" in status_name),
        }
    except Exception as e:  # noqa: BLE001
        log(f"[warn] event parse hatasi: {e}")
        return None


# --------------------------------------------------------------------------- #
# Tahmin modelleri
# --------------------------------------------------------------------------- #
def poisson_pmf(k: int, lam: float) -> float:
    return math.exp(-lam) * (lam ** k) / math.factorial(k)


def _rates(team_stats, league_avg: float):
    """Takim icin hucum/savunma gucu (lig ortalamasina gore)."""
    if not team_stats or team_stats.get("gp", 0) <= 0:
        return 1.0, 1.0, 0.0, 0.0
    gf_pg = team_stats["gf"] / team_stats["gp"]
    ga_pg = team_stats["ga"] / team_stats["gp"]
    att = max(0.35, min(2.5, gf_pg / league_avg))
    deff = max(0.35, min(2.5, ga_pg / league_avg))
    return att, deff, gf_pg, ga_pg


def football_model(home_stats, away_stats, league_avg: float):
    h_att, h_def, h_gf, h_ga = _rates(home_stats, league_avg)
    a_att, a_def, a_gf, a_ga = _rates(away_stats, league_avg)

    lam_h = max(0.15, h_att * a_def * league_avg * HOME_ADV)
    lam_a = max(0.15, a_att * h_def * league_avg * AWAY_ADV)

    max_goals = 8
    grid = [[poisson_pmf(i, lam_h) * poisson_pmf(j, lam_a)
             for j in range(max_goals + 1)] for i in range(max_goals + 1)]
    total_mass = sum(sum(row) for row in grid) or 1.0

    p_home = p_draw = p_away = p_over25 = p_btts = 0.0
    scores = []
    for i in range(max_goals + 1):
        for j in range(max_goals + 1):
            p = grid[i][j] / total_mass
            if i > j:
                p_home += p
            elif i == j:
                p_draw += p
            else:
                p_away += p
            if i + j > 2.5:
                p_over25 += p
            if i > 0 and j > 0:
                p_btts += p
            scores.append((i, j, p))
    scores.sort(key=lambda x: -x[2])

    p_over15 = sum(grid[i][j] for i in range(max_goals + 1) for j in range(max_goals + 1) if i + j > 1.5) / total_mass
    p_over35 = sum(grid[i][j] for i in range(max_goals + 1) for j in range(max_goals + 1) if i + j > 3.5) / total_mass

    # Zengin Market Seçenekleri (MS 1, MS X, MS 2, 1.5/2.5/3.5 Üst, KG VAR, Korner, Kart)
    candidates = [
        ("Home Win", p_home),
        ("Draw", p_draw),
        ("Away Win", p_away),
        ("Over 2.5 Goals", p_over25),
        ("Under 2.5 Goals", 1.0 - p_over25),
        ("Over 1.5 Goals", p_over15),
        ("Over 3.5 Goals", p_over35),
        ("BTTS Yes", p_btts),
        ("BTTS No", 1.0 - p_btts),
        ("Over 8.5 Corners", min(0.85, max(0.45, (h_att + a_att) * 0.42))),
        ("Over 3.5 Cards", min(0.80, max(0.40, (h_def + a_def) * 0.38))),
    ]

    # Maçın dinamiklerine göre en mantıklı baskın seçeneği belirle
    candidates.sort(key=lambda x: -x[1])
    best_candidate = candidates[0]

    # Çok düşük oranlı takımlarda sürpriz veya gol/korner opsiyonlarına şans ver
    if best_candidate[1] > 0.82 and len(candidates) > 1:
        main_pick, main_p = candidates[1] if candidates[1][1] >= 0.55 else best_candidate
    else:
        main_pick, main_p = best_candidate

    top_scores = scores[:4]
    best = top_scores[0]

    return {
        "lam_home": lam_h,
        "lam_away": lam_a,
        "p_home": p_home,
        "p_draw": p_draw,
        "p_away": p_away,
        "p_over25": p_over25,
        "p_btts": p_btts,
        "main_pick": main_pick,
        "main_prob": main_p,
        "predicted_score": f"{best[0]} - {best[1]}",
        "predicted_score_odds": fair_odds(best[2], 0.85),
        "correct_scores": [
            {
                "score": f"{i} - {j}",
                "probability": max(1, round(p * 100)),
                "odds": fair_odds(p, 0.85),
                "result": "PENDING",
                "isCorrect": False,
            }
            for (i, j, p) in top_scores
        ],
        "home_gf": h_gf,
        "home_ga": h_ga,
        "away_gf": a_gf,
        "away_ga": a_ga,
    }


def _normal_cdf(x: float) -> float:
    return 0.5 * (1.0 + math.erf(x / math.sqrt(2.0)))


def basketball_model(home_stats, away_stats, league_avg_pts: float = 228.0):
    h_pf = home_stats["pf"] if home_stats else league_avg_pts / 2
    h_pa = home_stats["pa"] if home_stats else league_avg_pts / 2
    a_pf = away_stats["pf"] if away_stats else league_avg_pts / 2
    a_pa = away_stats["pa"] if away_stats else league_avg_pts / 2

    exp_home = (h_pf + a_pa) / 2 + NBA_HOME_COURT
    exp_away = (a_pf + h_pa) / 2
    margin = exp_home - exp_away
    p_home = _normal_cdf(margin / NBA_MARGIN_SD)
    total = exp_home + exp_away

    main_pick = "Home Win" if p_home >= 0.5 else "Away Win"
    main_p = p_home if p_home >= 0.5 else 1.0 - p_home

    fav = None
    spread_val = abs(margin)
    return {
        "exp_home": exp_home,
        "exp_away": exp_away,
        "p_home": p_home,
        "p_away": 1.0 - p_home,
        "main_pick": main_pick,
        "main_prob": main_p,
        "margin": margin,
        "spread_value": spread_val,
        "fav": fav,
        "total": total,
        "total_line": int(round(total)) - 2 + 0.5 if total else 0.0,
    }


# --------------------------------------------------------------------------- #
# AI (LLM) analiz metni
# --------------------------------------------------------------------------- #
def _extract_json(text: str):
    if not text:
        return None
    cleaned = text.strip()
    cleaned = re.sub(r"^```(?:json)?", "", cleaned).strip()
    cleaned = re.sub(r"```$", "", cleaned).strip()
    start = cleaned.find("{")
    end = cleaned.rfind("}")
    if start == -1 or end == -1 or end <= start:
        return None
    try:
        return json.loads(cleaned[start:end + 1])
    except Exception:  # noqa: BLE001
        return None


class AiClient:
    """Gemini veya OpenAI uyumlu endpoint uzerinden analiz metni uretir."""

    def __init__(self) -> None:
        self.provider_pref = (os.getenv("AI_PROVIDER") or "auto").lower().strip()
        self.gemini_key = os.getenv("GEMINI_API_KEY") or os.getenv("GEMINI_KEY")
        self.gemini_models = [m.strip() for m in (
            os.getenv("GEMINI_MODEL") or "gemini-2.5-flash,gemini-2.0-flash,gemini-flash-latest"
        ).split(",") if m.strip()]
        self.groq_key = os.getenv("GROQ_API_KEY")
        self.groq_model = os.getenv("GROQ_MODEL") or "llama-3.3-70b-versatile"
        self.openai_key = os.getenv("AI_API_KEY") or os.getenv("OPENAI_API_KEY")
        self.openai_base = (os.getenv("AI_BASE_URL") or "https://api.openai.com/v1").rstrip("/")
        self.openai_model = os.getenv("AI_MODEL") or "gpt-4o-mini"
        self.github_token = os.getenv("GITHUB_TOKEN")
        # GitHub Models: Actions'ta GITHUB_TOKEN + models:read ile ücretsiz çalışır; fallback olarak da kullanılabilir.
        self.use_github = bool(self.github_token) and self.provider_pref in ("auto", "github-models", "github")
        self.github_model = os.getenv("GITHUB_MODEL") or os.getenv("AI_MODEL") or "openai/gpt-4o-mini"
        self.consecutive_failures = 0
        self.enabled = bool(self.gemini_key or self.groq_key or self.openai_key or self.use_github)
        self._gemini_model_index = 0
        self._discovered = None
        self.model_ok: dict = {}
        self.delay = float(os.getenv("AI_DELAY") or AI_DELAY)
        self.max_calls = int(os.getenv("AI_MAX_CALLS") or AI_MAX_CALLS)
        self.calls = 0
        self.ok = 0
        self.failed = 0
        self.last_error = None
        self.errors: list = []
        self.max_seconds = float(os.getenv("AI_MAX_SECONDS") or AI_MAX_SECONDS)
        self.first_call_ts = None

    def status(self) -> dict:
        """Tanilama: workflow loguna erismeden (public docs JSON uzerinden) gorulebilsin."""
        return {"provider": self.describe(), "calls": self.calls, "ok": self.ok,
                "failed": self.failed, "last_error": self.last_error,
                "errors": self.errors, "model_ok": self.model_ok,
                "models": self._discovered[:4] if self._discovered else []}

    def describe(self) -> str:
        parts = []
        if self.gemini_key:
            parts.append(f"Gemini ({self.gemini_models[0]})")
        if self.groq_key:
            parts.append(f"Groq ({self.groq_model})")
        if self.use_github:
            parts.append(f"GitHub Models ({self.github_model})")
        if self.openai_key:
            parts.append(f"OpenAI-uyumlu ({self.openai_model})")
        return " + ".join(parts) if parts else "yok (istatistik tabanli sablon analiz)"

    def _discover_gemini_models(self) -> list:
        """Key ile erisilebilen guncel Gemini modellerini API'den bulur (model adlari zamanla degisiyor)."""
        if self._discovered is not None:
            return self._discovered
        found: list = []
        try:
            r = requests.get("https://generativelanguage.googleapis.com/v1beta/models",
                             headers={"x-goog-api-key": self.gemini_key}, params={"pageSize": 1000}, timeout=30)
            if r.status_code == 200:
                for m in r.json().get("models", []):
                    name = (m.get("name") or "").replace("models/", "")
                    methods = m.get("supportedGenerationMethods") or []
                    if "generateContent" not in methods or "gemini" not in name:
                        continue
                    if any(bad in name for bad in ("embedding", "image", "tts", "audio", "live", "vision", "learnlm")):
                        continue
                    found.append(name)
            else:
                self.last_error = f"model listesi: {r.status_code}"
        except Exception as e:  # noqa: BLE001
            log(f"[warn] Gemini model listesi alinamadi: {e}")

        def score(name: str) -> float:
            s = 0.0
            if "flash" in name:
                s += 100
            if "latest" in name:
                s += 40
            if "preview" in name:
                s -= 25
            if "lite" in name:
                s -= 5
            num = re.search(r"gemini-(\d+)(?:\.(\d+))?", name)
            if num:
                s += float(num.group(1) + "." + (num.group(2) or "0")) * 10
            return -s

        found.sort(key=score)
        ordered = found + [m for m in self.gemini_models if m not in found]
        self._discovered = ordered
        return ordered

    def _note_error(self, msg: str) -> None:
        self.last_error = msg
        if msg not in self.errors and len(self.errors) < 6:
            self.errors.append(msg)
        log(f"[warn] {msg}")

    def _gemini(self, prompt: str):
        if not self.gemini_key:
            return None
        candidates = self._discover_gemini_models()
        body = {
            "contents": [{"role": "user", "parts": [{"text": prompt}]}],
            "generationConfig": {"temperature": 0.4, "responseMimeType": "application/json"},
        }
        top = sorted(candidates[:4], key=lambda m: -self.model_ok.get(m, 0))  # daha once cevap veren model once
        for model in top:
            url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
            try:
                r = requests.post(url, json=body, headers={"x-goog-api-key": self.gemini_key}, timeout=45)
            except Exception as e:  # noqa: BLE001
                self._note_error(f"gemini {model}: {str(e)[:200]}")
                continue
            if r.status_code == 404:
                self._note_error(f"gemini {model}: 404 (model yok)")
                continue
            if r.status_code in (400, 401, 403):
                self._note_error(f"gemini {model}: {r.status_code} {r.text[:180]}")
                return None  # anahtar/istek hatasi; model degistirmek cozmez
            if r.status_code == 429:
                # kota: baska modelde kota olabilir, kisa bekleyip sonraki adayi dene
                self._note_error(f"gemini {model}: 429 {r.text[:180]}")
                time.sleep(3)
                continue
            if r.status_code >= 500:
                self._note_error(f"gemini {model}: {r.status_code} {r.text[:120]}")
                time.sleep(3)
                continue
            try:
                r.raise_for_status()
                parts = r.json()["candidates"][0]["content"]["parts"]
                self.model_ok[model] = self.model_ok.get(model, 0) + 1
                return "".join(p.get("text", "") for p in parts)
            except Exception as e:  # noqa: BLE001
                self._note_error(f"gemini {model}: {str(e)[:200]}")
        return None

    def _openai_compatible(self, base: str, key: str, model: str, prompt: str):
        url = f"{base}/chat/completions"
        headers = {"Authorization": f"Bearer {key}", "Content-Type": "application/json"}
        body = {
            "model": model,
            "messages": [
                {"role": "system", "content": "Sen profesyonel bir spor analistisin. Sadece verilen gercek verilere dayanirsin, uydurma bilgi vermezsin."},
                {"role": "user", "content": prompt},
            ],
            "temperature": 0.4,
        }
        try:
            r = requests.post(url, json=body, headers=headers, timeout=45)
            if r.status_code == 400 and "response_format" in r.text:
                r.raise_for_status()
            if r.status_code == 429:
                time.sleep(10)
                r = requests.post(url, json=body, headers=headers, timeout=45)
            r.raise_for_status()
            data = r.json()
            return data["choices"][0]["message"]["content"]
        except Exception as e:  # noqa: BLE001
            self.last_error = f"{base}: {str(e)[:200]}"
            log(f"[warn] AI endpoint hatasi ({base}): {e}")
            return None

    def _ask_llm(self, prompt: str):
        # Öncelik: AI_PROVIDER ile seçilen; sonra kalanlar fallback (Gemini kota yerse GitHub Models devreye girer).
        order = []
        if self.provider_pref in ("github-models", "github"):
            order = ["github", "groq", "gemini", "openai"]
        elif self.provider_pref in ("groq",):
            order = ["groq", "gemini", "github", "openai"]
        elif self.provider_pref in ("openai", "openai-compatible"):
            order = ["openai", "groq", "gemini", "github"]
        elif self.provider_pref in ("gemini",):
            order = ["gemini", "groq", "github", "openai"]
        else:  # auto: Gemini -> Groq -> GitHub Models -> OpenAI
            order = ["gemini", "groq", "github", "openai"]

        for provider in order:
            if provider == "gemini" and self.gemini_key:
                text = self._gemini(prompt)
                if text:
                    return text
            elif provider == "groq" and self.groq_key:
                text = self._openai_compatible("https://api.groq.com/openai/v1", self.groq_key, self.groq_model, prompt)
                if text:
                    return text
            elif provider == "openai" and self.openai_key:
                text = self._openai_compatible(self.openai_base, self.openai_key, self.openai_model, prompt)
                if text:
                    return text
            elif provider == "github" and self.use_github and self.github_token:
                text = self._openai_compatible("https://models.github.ai/inference", self.github_token,
                                               self.github_model, prompt)
                if text:
                    return text
        return None

    def analyse(self, prompt: str):
        """LLM'den {'analysis': ...} JSON'u ister; basarisizsa None."""
        if not self.enabled or self.consecutive_failures >= 3 or self.calls >= self.max_calls:
            return None
        now = time.time()
        if self.first_call_ts is None:
            self.first_call_ts = now
        elif now - self.first_call_ts > self.max_seconds:
            self.last_error = self.last_error or "AI sure butcesi doldu"
            self.consecutive_failures = 3  # kalan maclar modele dussun
            return None
        if self.calls > 0:
            time.sleep(self.delay)
        self.calls += 1
        text = self._ask_llm(prompt)
        parsed = _extract_json(text) if text else None
        analysis = None
        if isinstance(parsed, dict):
            analysis = parsed.get("analysis") or parsed.get("yorum") or parsed.get("text")
        elif isinstance(text, str) and text.strip():
            # JSON gelmediyse duz metni de kullanilabilir
            analysis = re.sub(r"```(?:json)?|```", "", text).strip()
        if analysis and len(analysis) > 20:
            self.consecutive_failures = 0
            self.ok += 1
            return analysis.strip()
        self.consecutive_failures += 1
        self.failed += 1
        if not self.last_error:
            self.last_error = "bos veya gecersiz yanit"
        return None


def head_to_head_text(events, history_matches, home_name, away_name) -> str:
    """Event listesinden ve history'ten iki takim arasinda olan yonlu mac sayilarini der."""
    if not events and not history_matches:
        return ""
    id_by_name: dict[str, str] = {}
    for ev in events:
        id_by_name.setdefault(ev["home"]["name"], ev["home"]["id"])
        id_by_name.setdefault(ev["away"]["name"], ev["away"]["id"])
    h_id = id_by_name.get(home_name)
    a_id = id_by_name.get(away_name)
    if h_id is None or a_id is None:
        return ""
    total = home_wins = away_wins = draws = 0
    for ev in events:
        h, a = ev["home"]["id"], ev["away"]["id"]
        if {h, a} != {h_id, a_id}:
            continue
        total += 1
        if h == h_id and a == a_id:
            home_wins += 1
        elif h == a_id and a == h_id:
            away_wins += 1
    for hm in history_matches:
        h_name = hm.get("homeTeam") or ""
        a_name = hm.get("awayTeam") or ""
        if {h_name, a_name} != {home_name, away_name}:
            continue
        parts = (hm.get("result") or {}).get("finalScore") or ""
        bits = [p.strip() for p in parts.split("-")]
        if len(bits) != 2 or not bits[0] or not bits[1]:
            continue
        total += 1
        if bits[0] == bits[1]:
            draws += 1
        elif (bits[0] > bits[1]) == (h_name == home_name):
            home_wins += 1
        else:
            away_wins += 1
    if not total:
        return ""
    return (f"Head-to-head: {total} meeting(s) between {home_name} and {away_name} "
            f"(home wins {home_wins}, away wins {away_wins}, draws {draws}).")


def build_football_prompt(league, home, away, kickoff_tr, form_h, form_a, model, stats_available: bool, h2h: str = "") -> str:
    return f"""Write a short pre-match football analysis in ENGLISH based ONLY on these REAL match data.

Match: {home} - {away} ({league}), kickoff: {kickoff_tr} (Turkey time, UTC+3)
Recent form (most recent first): {home}: {form_h or 'unknown'} | {away}: {form_a or 'unknown'}
{h2h if h2h else 'none'}
Season stats (per match):
  {home}: {model['home_gf']:.2f} goals scored, {model['home_ga']:.2f} goals conceded
  {away}: {model['away_gf']:.2f} goals scored, {model['away_ga']:.2f} goals conceded
Poisson model:
  Expected goals: {home} {model['lam_home']:.2f} - {model['lam_away']:.2f} {away}
  Probabilities: Home %{model['p_home']*100:.0f}, Draw %{model['p_draw']*100:.0f}, Away %{model['p_away']*100:.0f}
  Both teams to score: %{model['p_btts']*100:.0f} | Over 2.5: %{model['p_over25']*100:.0f}
  Most likely score: {model['predicted_score']}
  Model pick: {model['main_pick']} (confidence %{model['main_prob']*100:.0f})

Rules:
- 2-3 sentences in natural English analyst tone; use ONLY the numbers above.
- Do NOT invent injuries, weather, referees or any info not given.
- Do not tell people to bet; describe the likely scenario.
- If a head-to-head record is provided above, reference it in the analysis.
- Reply with ONLY this JSON: {{"analysis": "..."}}"""


def build_basketball_prompt(league, home, away, kickoff_tr, form_h, form_a, model, h2h: str = "") -> str:
    return f"""Write a short pre-match basketball analysis in ENGLISH based ONLY on these REAL match data.

Match: {home} - {away} ({league}), kickoff: {kickoff_tr} (Turkey time, UTC+3)
Recent form (most recent first): {home}: {form_h or 'unknown'} | {away}: {form_a or 'unknown'}
{h2h if h2h else 'none'}
Season stats (points per game):
  {home}: {model['home_pf']:.1f} scored, {model['home_pa']:.1f} allowed
  {away}: {model['away_pf']:.1f} scored, {model['away_pa']:.1f} allowed
Model: expected score {home} {model['exp_home']:.1f} - {model['exp_away']:.1f} {away}
  Home win probability: %{model['p_home']*100:.0f}
  Expected total points: {model['total']:.1f}
  Model pick: {model['main_pick']} (confidence %{model['main_prob']*100:.0f})

Rules:
- 2-3 sentences in English; use ONLY the numbers above, do NOT invent injuries or transfers.
- If a head-to-head record is provided above, reference it in the analysis.
- Reply with ONLY this JSON: {{"analysis": "..."}}"""


def fallback_football_analysis(home, away, form_h, form_a, model, h2h: str = "") -> str:
    parts = []
    if form_h or form_a:
        parts.append(f"Form: {home} {form_h or '-'} , {away} {form_a or '-'}.")
    parts.append(
        f"{home} average {model['home_gf']:.2f} goals scored and {model['home_ga']:.2f} conceded per game; "
        f"{away} average {model['away_gf']:.2f} scored and {model['away_ga']:.2f} conceded."
    )
    parts.append(
        f"The Poisson model projects {model['lam_home']:.2f}-{model['lam_away']:.2f} expected goals and gives "
        f"{model['main_pick']} a %{model['main_prob']*100:.0f} probability "
        f"(most likely score {model['predicted_score']}, BTTS %{model['p_btts']*100:.0f}, Over 2.5 %{model['p_over25']*100:.0f})."
    )
    if h2h:
        parts.append(h2h)
    return " ".join(parts)


def fallback_basketball_analysis(home, away, form_h, form_a, model, h2h: str = "") -> str:
    parts = []
    if form_h or form_a:
        parts.append(f"Form: {home} {form_h or '-'} , {away} {form_a or '-'}.")
    parts.append(
        f"{home} average {model['home_pf']:.1f} points scored and {model['home_pa']:.1f} allowed per game; "
        f"{away} average {model['away_pf']:.1f} scored and {model['away_pa']:.1f} allowed. "
        f"The model projects a {model['exp_home']:.1f}-{model['exp_away']:.1f} scoreline "
        f"(home win probability %{model['p_home']*100:.0f}, total {model['total']:.1f} points)."
    )
    if h2h:
        parts.append(h2h)
    return " ".join(parts)


# --------------------------------------------------------------------------- #
# Sonuc degerlendirme (settlement)
# --------------------------------------------------------------------------- #
def evaluate_pick(pick: str, home_score: int | None, away_score: int | None):
    """mainPick'i gercek skora gore degerlendirir. None: karar verilemiyor."""
    if home_score is None or away_score is None:
        return None
    p = (pick or "").strip().lower()
    total = home_score + away_score

    if "home win" in p or p in ("1", "ms1", "ev sahibi"):
        return home_score > away_score
    if "away win" in p or p in ("2", "ms2", "deplasman"):
        return away_score > home_score
    if "draw" in p or p == "x":
        return home_score == away_score

    m = re.search(r"(over|under|ust|alt)\s*(\d+(?:\.\d+)?)", p)
    if m:
        line = float(m.group(2))
        over = m.group(1) in ("over", "ust")
        return total > line if over else total < line

    if "btts" in p or "kg" in p:
        both = home_score > 0 and away_score > 0
        wants_no = ("no" in p) or ("yok" in p) or ("ng" in p)
        return (not both) if wants_no else both

    return None


def apply_result(match: dict, home_score: int, away_score: int, canceled: bool = False) -> None:
    """Mac dict'ini sonuc bilgisiyle gunceller."""
    result = match.get("result") or {}
    if canceled:
        match["status"] = "CANCELLED"
        result["finalScore"] = ""
        result["isCorrect"] = None
        match["result"] = result
        return
    outcome = evaluate_pick((match.get("prediction") or {}).get("mainPick", ""), home_score, away_score)
    match["status"] = "WON" if outcome else "LOST"
    result["finalScore"] = f"{home_score} - {away_score}"
    result["isCorrect"] = bool(outcome)
    match["result"] = result
    for option in match.get("correctScoreOptions") or []:
        actual = f"{home_score} - {away_score}"
        is_correct = (option.get("score") or "").strip() == actual
        option["isCorrect"] = is_correct
        option["result"] = "WON" if is_correct else "LOST"


# --------------------------------------------------------------------------- #
# Fikstur -> mac listesi
# --------------------------------------------------------------------------- #
def match_status_from_event(parsed: dict):
    """ESPN state -> (status, home_score, away_score, is_finished)."""
    h, a = parsed["home"]["score"], parsed["away"]["score"]
    if parsed["canceled"]:
        return "CANCELLED", h, a, True
    if parsed["state"] == "post" and h is not None and a is not None:
        return None, h, a, True  # status evaluate_pick ile belirlenecek
    return "PENDING", h, a, False


def build_match(parsed: dict, sport_code: str, league_code: str, league_name: str,
                sport: str, model: dict, analysis: str, analysis_source: str,
                is_match_of_the_day: bool) -> dict:
    home, away = parsed["home"], parsed["away"]
    kickoff: datetime = parsed["kickoff_utc"]
    base_status, h_score, a_score, finished = match_status_from_event(parsed)

    if sport == "FOOTBALL":
        prediction = {
            "mainPick": model["main_pick"],
            "odds": fair_odds(model["main_prob"]),
            "confidence": max(30, min(95, round(model["main_prob"] * 100))),
            "overUnder": "Over 2.5" if model["p_over25"] >= 0.5 else "Under 2.5",
            "btts": "Yes" if model["p_btts"] >= 0.5 else "No",
            "card": "",
            "corner": "",
        }
        predicted_score = {"score": model["predicted_score"], "odds": model["predicted_score_odds"]}
        correct_scores = model.get("correct_scores") or []
        avg_goals = round(model["lam_home"] + model["lam_away"], 2)
    else:
        prediction = {
            "mainPick": model["main_pick"],
            "odds": fair_odds(model["main_prob"], 0.95),
            "confidence": max(30, min(95, round(model["main_prob"] * 100))),
        }
        predicted_score = None
        correct_scores = None
        avg_goals = round(model["total"], 1)

    match = {
        "id": f"espn_{parsed['espn_id']}",
        "league": league_name,
        "homeTeam": home["name"],
        "awayTeam": away["name"],
        "homeLogo": home.get("logo") or "",
        "awayLogo": away.get("logo") or "",
        "sport": sport,
        "date": parsed["date_key"],
        "time": parsed["time"],
        "kickoff_utc": kickoff.strftime("%Y-%m-%dT%H:%M:%SZ"),
        "kickoff_timestamp": int(kickoff.timestamp()),
        "status": "PENDING",
        "access_type": "FREE" if is_match_of_the_day else "CREDIT",
        "riskLevel": "LOW" if prediction["confidence"] >= 60 else ("MEDIUM" if prediction["confidence"] >= 45 else "HIGH"),
        "isMatchOfTheDay": bool(is_match_of_the_day),
        "credit_cost": 20 if sport == "FOOTBALL" else 25,
        "prediction": prediction,
        "homeForm": home["form"],
        "awayForm": away["form"],
        "avgGoals": avg_goals,
        "analysis": analysis,
        "analysis_source": analysis_source,  # "ai" (LLM) veya "model" (istatistik sablonu)
        "result": {"finalScore": "", "isCorrect": None},
        # uygulamanin bilmedigi (ignoreUnknownKeys) yardimci alanlar - settlement icin
        "espn_id": parsed["espn_id"],
        "league_code": league_code,
        "sport_code": sport_code,
    }
    if predicted_score:
        match["predictedScore"] = predicted_score
    if correct_scores:
        match["correctScoreOptions"] = correct_scores
    if sport == "BASKETBALL":
        match["spread"] = f"{home['name']} -{model['spread_value']:.1f}" if model["margin"] > 0 \
            else f"{away['name']} -{model['spread_value']:.1f}"
        match["totalPoints"] = f"Over {model['total_line']:.1f}"
        match["firstHalf"] = model["main_pick"]

    if finished:
        if base_status == "CANCELLED":
            apply_result(match, 0, 0, canceled=True)
        elif h_score is not None and a_score is not None:
            apply_result(match, h_score, a_score)
    return match


def _collect_targets(sport_path: str, leagues: dict, start_offset: int, tag: str):
    """Scoreboard'lardan yaklasan (pre) maclari toplar. start_offset=-1 NBA'in TR sabahi maclari icin."""
    today_tr = datetime.now(TR_TZ).date()
    dates = [(today_tr + timedelta(days=offset)) for offset in range(start_offset, DAYS_AHEAD + 1)]
    events = []
    for league_code, league_name in leagues.items():
        for d in dates:
            ymd = d.strftime("%Y%m%d")
            raw = fetch_scoreboard(sport_path, league_code, ymd)
            if not raw:
                continue
            for ev in raw:
                parsed = parse_event(ev)
                # sadece henuz oynanmamis maclar listelenir; bitenler settlement adiminda islenir
                if parsed and parsed["state"] == "pre" and not parsed["canceled"]:
                    events.append((league_code, league_name, parsed))
            log(f"[{tag}] {league_code} {ymd}: {len(raw)} mac")
    return events, today_tr


def collect_football_targets():
    return _collect_targets("soccer", FOOTBALL_LEAGUES, 0, "fb")


def collect_basketball_targets():
    return _collect_targets("basketball", BASKETBALL_LEAGUES, -1, "bb")


def prioritize_and_cap(events, today_tr, cap: int, per_day: int = 10, league_rank: dict | None = None):
    """Her gune en az bir mac dusurecek sekilde gunlere round-robin dagit; lig sirasi ve saatle sec."""
    rank = league_rank or {}
    seen = set()
    unique = []
    for item in events:
        eid = item[2]["espn_id"]
        if eid in seen:
            continue
        seen.add(eid)
        unique.append(item)

    by_day: dict[str, list] = {}
    for item in unique:
        by_day.setdefault(item[2]["date_key"], []).append(item)
    for day in by_day:
        by_day[day].sort(key=lambda it: (rank.get(it[0], 99), it[2]["kickoff_utc"]))

    days = sorted(by_day)
    picked = []
    for n in range(per_day):
        for day in days:
            if len(picked) >= cap:
                break
            if n < len(by_day[day]):
                picked.append(by_day[day][n])
        if len(picked) >= cap:
            break
    picked.sort(key=lambda it: it[2]["kickoff_utc"])
    return picked


# --------------------------------------------------------------------------- #
# Settlement (mevcut JSON'daki bekleyen maclar)
# --------------------------------------------------------------------------- #
def settle_existing(existing_payload: dict, sport_path: str, history_out: list) -> int:
    """Mevcut JSON'daki PENDING maclari ESPN skorlariyla sonuclandirir."""
    if not isinstance(existing_payload, dict):
        return 0
    matches = existing_payload.get("matches") or []
    by_league_date: dict[tuple[str, str], dict] = {}
    settled_count = 0

    for match in matches:
        if match.get("status") in ("WON", "LOST", "CANCELLED"):
            continue
        league_code = match.get("league_code") or guess_league_code(match.get("league"), sport_path)
        date_key = match.get("date") or ""
        if not league_code or not date_key:
            continue
        key = (league_code, date_key)
        if key not in by_league_date:
            raw = fetch_scoreboard(sport_path, league_code, date_key.replace("-", ""))
            lookup = {}
            for ev in raw or []:
                parsed = parse_event(ev)
                if parsed:
                    lookup[parsed["espn_id"]] = parsed
            by_league_date[key] = lookup
        lookup = by_league_date[key]

        espn_id = match.get("espn_id")
        if not espn_id:
            mid = str(match.get("id") or "")
            espn_id = mid.replace("espn_", "") if mid.startswith("espn_") else ""
        parsed = lookup.get(str(espn_id))
        if not parsed:
            continue
        if parsed["canceled"]:
            apply_result(match, 0, 0, canceled=True)
            settled_count += 1
            history_out.append(match)
        elif parsed["state"] == "post" and parsed["home"]["score"] is not None and parsed["away"]["score"] is not None:
            apply_result(match, parsed["home"]["score"], parsed["away"]["score"])
            settled_count += 1
            history_out.append(match)
    return settled_count


def guess_league_code(league_name: str, sport_path: str):
    if sport_path == "basketball":
        return "nba"
    for code, name in FOOTBALL_LEAGUES.items():
        if name.lower() == (league_name or "").lower():
            return code
    return None


# --------------------------------------------------------------------------- #
# Ana akis
# --------------------------------------------------------------------------- #
def run() -> int:
    DOCS_DIR.mkdir(parents=True, exist_ok=True)
    ai = AiClient()
    log(f"[info] AI saglayici: {ai.describe()}")

    existing_fb = read_json(FOOTBALL_PATH) or {}
    existing_bb = read_json(BASKETBALL_PATH) or {}
    history_payload = read_json(HISTORY_PATH) or {}
    history_entries = list(history_payload.get("matches") or [])
    history_by_id = {h.get("id"): h for h in history_entries if h.get("id")}

    # 1) Mevcut bekleyen maclarin sonuclarini topla (gece settlement)
    settled_new: list = []
    fb_settled = settle_existing(existing_fb, "soccer", settled_new)
    bb_settled = settle_existing(existing_bb, "basketball", settled_new)
    log(f"[settle] Futbol: {fb_settled}, Basketbol: {bb_settled} mac sonuclandi")

    # Ayni mac icin onceki AI analizini tekrar kullan (kota tasarrufu)
    prev_ai: dict[str, str] = {}
    for payload in (existing_fb, existing_bb):
        for m in payload.get("matches") or []:
            if m.get("id") and m.get("analysis_source") == "ai" and m.get("analysis"):
                prev_ai[m["id"]] = m["analysis"]

    football_rank = {code: i for i, code in enumerate(FOOTBALL_LEAGUES)}
    basketball_rank = {code: i for i, code in enumerate(BASKETBALL_LEAGUES)}

    # 2) Futbol fiksturleri
    fb_events, today_tr = collect_football_targets()
    fb_h2h_events: dict[str, list] = {}
    for league_code, league_name, parsed in fb_events:
        fb_h2h_events.setdefault(league_code, []).append(parsed)
    fb_events = prioritize_and_cap(fb_events, today_tr, MAX_FOOTBALL, PER_DAY_FOOTBALL, football_rank)
    standings_cache: dict[str, tuple[dict, float]] = {}
    fb_matches: list[dict] = []
    for league_code, league_name, parsed in fb_events:
        if league_code not in standings_cache:
            standings_cache[league_code] = fetch_soccer_standings(league_code)
        teams, league_avg = standings_cache[league_code]
        home_stats = teams.get(parsed["home"]["id"])
        away_stats = teams.get(parsed["away"]["id"])
        model = football_model(home_stats, away_stats, league_avg)
        match_id = f"espn_{parsed['espn_id']}"
        h2h = head_to_head_text(fb_h2h_events.get(league_code, []), history_entries,
                                parsed["home"]["name"], parsed["away"]["name"])
        analysis, source = prev_ai.get(match_id), "ai"
        if not analysis:
            prompt = build_football_prompt(
                league_name, parsed["home"]["name"], parsed["away"]["name"],
                f"{parsed['date_key']} {parsed['time']}", parsed["home"]["form"], parsed["away"]["form"],
                model, bool(home_stats and away_stats),
                h2h,
            )
            analysis = ai.analyse(prompt)
            if not analysis:
                analysis = fallback_football_analysis(
                    parsed["home"]["name"], parsed["away"]["name"],
                    parsed["home"]["form"], parsed["away"]["form"], model, h2h,
                )
                source = "model"
        fb_matches.append(build_match(parsed, "soccer", league_code, league_name, "FOOTBALL", model, analysis, source, False))

    if fb_matches:
        # gunun maci = bugunun en yuksek guvenli maci (bugun yoksa en yakin gun)
        today_key = today_tr.strftime("%Y-%m-%d")
        today_matches = [m for m in fb_matches if m["date"] == today_key] or fb_matches
        motd = max(today_matches, key=lambda m: (m["prediction"]["confidence"], m["kickoff_timestamp"]))
        for m in fb_matches:
            m["isMatchOfTheDay"] = (m is motd)
            m["access_type"] = "FREE" if m is motd else "CREDIT"

    # 3) Basketbol fiksturleri
    bb_events, _ = collect_basketball_targets()
    bb_h2h_events: dict[str, list] = {}
    for league_code, league_name, parsed in bb_events:
        bb_h2h_events.setdefault(league_code, []).append(parsed)
    bb_events = prioritize_and_cap(bb_events, today_tr, MAX_BASKETBALL, PER_DAY_BASKETBALL, basketball_rank)
    bb_matches: list[dict] = []
    bb_standings_cache: dict[str, dict] = {}
    for league_code, league_name, parsed in bb_events:
        if league_code not in bb_standings_cache:
            bb_standings_cache[league_code] = fetch_basketball_standings(league_code)
        teams = bb_standings_cache[league_code]
        h_stats = teams.get(parsed["home"]["id"])
        a_stats = teams.get(parsed["away"]["id"])
        model = basketball_model(h_stats, a_stats)
        model["home_pf"] = h_stats["pf"] if h_stats else 114.0
        model["home_pa"] = h_stats["pa"] if h_stats else 114.0
        model["away_pf"] = a_stats["pf"] if a_stats else 114.0
        model["away_pa"] = a_stats["pa"] if a_stats else 114.0
        match_id = f"espn_{parsed['espn_id']}"
        h2h = head_to_head_text(bb_h2h_events.get(league_code, []), history_entries,
                                parsed["home"]["name"], parsed["away"]["name"])
        analysis, source = prev_ai.get(match_id), "ai"
        if not analysis:
            prompt = build_basketball_prompt(
                league_name, parsed["home"]["name"], parsed["away"]["name"],
                f"{parsed['date_key']} {parsed['time']}", parsed["home"]["form"], parsed["away"]["form"], model,
                h2h,
            )
            analysis = ai.analyse(prompt)
            if not analysis:
                analysis = fallback_basketball_analysis(parsed["home"]["name"], parsed["away"]["name"],
                                                         parsed["home"]["form"], parsed["away"]["form"],
                                                         model, h2h)
                source = "model"
        bb_matches.append(build_match(parsed, "basketball", league_code, league_name, "BASKETBALL", model, analysis, source, False))

    # 4) Biten maclari history'ye ekle (tam mac objesi - uygulama gecmis performans ekrani bunu okuyor)
    def add_history(match: dict):
        if match.get("status") in ("WON", "LOST", "CANCELLED") and match.get("id"):
            history_by_id[match["id"]] = match
    for m in fb_matches + bb_matches:
        add_history(m)
    for entry in settled_new:
        add_history(entry)
    all_history = [h for h in history_by_id.values()
                   if h.get("id") and h.get("prediction") and h.get("sport")]  # eski ozet formati at
    all_history.sort(key=lambda h: (h.get("date") or "", h.get("id") or ""), reverse=True)
    all_history = all_history[:500]
    write_json_atomic(HISTORY_PATH, {"updated_at": datetime.now(timezone.utc).isoformat(), "matches": all_history})

    # 5) Yazma (bos veriyle ezme!)
    now_iso = datetime.now(timezone.utc).isoformat()
    if fb_matches:
        fb_payload = {
            "version": VERSION,
            "updated_at": now_iso,
            "summary": f"Daily AI Football Predictions · {len(fb_matches)} matches",
            "ai": ai.status(),
            "matches": fb_matches,
        }
        write_json_atomic(FOOTBALL_PATH, fb_payload)
        log(f"[ok] Futbol yazildi: {len(fb_matches)} mac")
    else:
        log("[warn] ESPN'den futbol fiksturu gelmedi; mevcut predictions.json korunuyor")
        if existing_fb:
            # yalnizca settlement guncellemesini yaz
            existing_fb["updated_at"] = now_iso
            write_json_atomic(FOOTBALL_PATH, existing_fb)

    if bb_matches:
        bb_payload = {
            "version": VERSION,
            "updated_at": now_iso,
            "summary": f"Daily AI Basketball Predictions · {len(bb_matches)} matches",
            "ai": ai.status(),
            "matches": bb_matches,
        }
        write_json_atomic(BASKETBALL_PATH, bb_payload)
        log(f"[ok] Basketbol yazildi: {len(bb_matches)} mac")
    else:
        log("[warn] ESPN'den basketbol fiksturu gelmedi; mevcut basketpred korunuyor")
        if existing_bb:
            existing_bb["updated_at"] = now_iso
            write_json_atomic(BASKETBALL_PATH, existing_bb)

    log(f"[done] Futbol {len(fb_matches)} / Basketbol {len(bb_matches)} mac | AI: {ai.describe()} | history: {len(all_history)}")

    # 6) Push notification (OneSignal)
    if fb_matches or bb_matches:
        send_push_notification(len(fb_matches) + len(bb_matches))

    # Sağlık Raporu (Health Check) & Telegram Uyarısı
    if not fb_matches:
        send_telegram_health_alert("⚠️ KRİTİK UYARI: Matchly Bot çalıştı ancak ESPN API'den futbol maçı alınamadı!")
    else:
        send_telegram_health_alert(f"🩺 Matchly Sağlık Raporu: Bot başarıyla çalıştı ✅\n- Futbol: {len(fb_matches)} maç\n- Basketbol: {len(bb_matches)} maç\n- AI: {ai.describe()}")

    return 0


def send_telegram_health_alert(status_msg: str):
    bot_token = os.getenv("TELEGRAM_BOT_TOKEN")
    chat_id = os.getenv("TELEGRAM_CHAT_ID")
    if not bot_token or not chat_id:
        return
    url = f"https://api.telegram.org/bot{bot_token}/sendMessage"
    try:
        requests.post(url, json={"chat_id": chat_id, "text": status_msg}, timeout=15)
    except Exception:
        pass


def send_push_notification(total_matches: int):
    onesignal_key = os.getenv("ONESIGNAL_REST_API_KEY") or os.getenv("ONESIGNAL_API_KEY")
    app_id = os.getenv("ONESIGNAL_APP_ID") or "09a76635-b5ee-42bf-9c6a-1c05641217a4"
    if not onesignal_key:
        return
    url = "https://onesignal.com/api/v1/notifications"
    headers = {
        "Authorization": f"Basic {onesignal_key}",
        "Content-Type": "application/json; charset=utf-8"
    }
    payload = {
        "app_id": app_id,
        "included_segments": ["All"],
        "headings": {
            "tr": "Günün Yeni AI Tahminleri Hazır! ⚽🔥",
            "en": "Today's AI Predictions Are Ready! ⚽🔥",
            "de": "Neue KI-Vorhersagen sind bereit! ⚽🔥",
            "fr": "Les prédictions IA sont prêtes! ⚽🔥",
            "es": "¡Predicciones IA listos para hoy! ⚽🔥",
            "it": "Pronostici AI pronti per oggi! ⚽🔥",
            "pt": "Prognósticos de IA prontos! ⚽🔥",
            "hi": "आज की AI भविष्यवाणियाँ तैयार हैं! ⚽🔥",
            "zh-Hans": "今日AI比赛预测已就绪！⚽🔥"
        },
        "contents": {
            "tr": "Günün yapay zeka analizli banko tahminleri ve kuponları güncellendi. Hemen incele!",
            "en": "Today's AI-analyzed match predictions and combos are updated. Check them now!",
            "de": "Aktualisierte KI-Spiele und Wettscheine sind verfügbar. Jetzt ansehen!",
            "fr": "Les nouveaux pronostics et combinés analysés par l'IA sont arrivés!",
            "es": "Nuevos pronósticos y combinados analizados por IA disponibles. ¡Míralos ya!",
            "it": "Nuove analisi e schedine generate dall'IA aggiornate. Scoprile subito!",
            "pt": "Novas análises de jogos e bilhetes atualizados por IA. Confira agora!",
            "hi": "आज के AI विश्लेषण किए गए मैच और कूपन अपडेट हो गए हैं। अभी देखें!",
            "zh-Hans": "最新AI分析比赛与过关投注组合已更新，即刻查看！"
        }
    }
    try:
        r = requests.post(url, json=payload, headers=headers, timeout=15)
        if r.status_code == 200:
            log("[ok] OneSignal Push bildirimi basariyla gonderildi")
        else:
            log(f"[warn] OneSignal Push hatasi: {r.status_code} {r.text[:150]}")
    except Exception as e:  # noqa: BLE001
        log(f"[warn] OneSignal Push gonderilemedi: {e}")


if __name__ == "__main__":
    raise SystemExit(run())
