#!/usr/bin/env python3
"""
Matchly TikTok Video & Card Generator
Automatically creates 1080x1920 (9:16 format) high-resolution social media cards
and captions for TikTok / Instagram Reels / Shorts automation.
"""
from __future__ import annotations

import json
import os
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

BASE_DIR = Path(__file__).resolve().parent
DOCS_DIR = BASE_DIR / "docs"
FOOTBALL_PATH = DOCS_DIR / "predictions.json"
OUTPUT_IMAGE_PATH = DOCS_DIR / "tiktok_daily_card.png"
OUTPUT_CAPTION_PATH = DOCS_DIR / "tiktok_caption.txt"


import base64

def load_predictions():
    if not FOOTBALL_PATH.exists():
        return {}
    with open(FOOTBALL_PATH, "r", encoding="utf-8") as f:
        content = f.read().strip()
        try:
            decoded = base64.b64decode(content.encode("utf-8")).decode("utf-8")
            return json.loads(decoded)
        except Exception:
            return json.loads(content)


def create_tiktok_card():
    data = load_predictions()
    matches = data.get("matches", [])
    if not matches:
        print("[warn] Görsel için maç verisi bulunamadı.")
        return

    # En yüksek güvenli ilk maçı seç
    top_match = max(matches, key=lambda m: (m.get("prediction", {}).get("confidence", 0), m.get("kickoff_timestamp", 0)))

    home = top_match.get("homeTeam", "Home")
    away = top_match.get("awayTeam", "Away")
    league = top_match.get("league", "Football")
    time = top_match.get("time", "20:00")
    pred = top_match.get("prediction", {})
    pick = pred.get("mainPick", "Home Win")
    odds = pred.get("odds", "1.85")
    confidence = pred.get("confidence", 85)

    # 1080x1920 Canvas (TikTok / Shorts / Reels Format)
    width, height = 1080, 1920
    img = Image.new("RGB", (width, height), color=(9, 14, 26))
    draw = ImageDraw.Draw(img)

    # Arka Plan Gradient & Desenler
    for y in range(height):
        r = int(9 + (15 - 9) * (y / height))
        g = int(14 + (29 - 14) * (y / height))
        b = int(26 + (49 - 26) * (y / height))
        draw.line([(0, y), (width, y)], fill=(r, g, b))

    # Dekoratif Neon Çerçeveler
    draw.rectangle([40, 40, width - 40, height - 40], outline=(0, 255, 159), width=4)
    draw.rectangle([60, 60, width - 60, height - 60], outline=(59, 130, 246), width=2)

    # Varsayılan Fontlar (Varsa truetype, yoksa varsayılan)
    try:
        title_font = ImageFont.truetype("arial.ttf", 54)
        header_font = ImageFont.truetype("arial.ttf", 72)
        team_font = ImageFont.truetype("arial.ttf", 64)
        odds_font = ImageFont.truetype("arial.ttf", 90)
        footer_font = ImageFont.truetype("arial.ttf", 40)
    except Exception:
        title_font = header_font = team_font = odds_font = footer_font = ImageFont.load_default()

    # 1. Başlık
    draw.text((width // 2, 180), "GÜNÜN YAPAY ZEKA TAHMİNİ ⚽🔥", font=title_font, fill=(0, 255, 159), anchor="mm")
    draw.text((width // 2, 260), f"🏆 {league} • ⏰ {time}", font=title_font, fill=(255, 255, 255), anchor="mm")

    # 2. Maç Kartı Kutusu
    draw.rounded_rectangle([100, 380, width - 100, 1080], radius=40, fill=(19, 29, 49), outline=(0, 255, 159), width=3)

    # Takım İsimleri
    draw.text((width // 2, 480), home, font=team_font, fill=(255, 255, 255), anchor="mm")
    draw.text((width // 2, 570), "VS", font=title_font, fill=(255, 152, 0), anchor="mm")
    draw.text((width // 2, 660), away, font=team_font, fill=(255, 255, 255), anchor="mm")

    # Ayraç Çizgisi
    draw.line([(180, 740), (width - 180, 740)], fill=(255, 255, 255, 50), width=2)

    # 3. AI Tahmini & Oran Kutusu
    draw.text((width // 2, 820), "YAPAY ZEKA TERCİHİ", font=title_font, fill=(255, 215, 0), anchor="mm")
    draw.text((width // 2, 920), f"🎯 {pick.upper()}", font=header_font, fill=(0, 255, 159), anchor="mm")
    draw.text((width // 2, 1010), f"ORAN: @{odds}  |  GÜVEN: %{confidence}", font=odds_font, fill=(255, 255, 255), anchor="mm")

    # 4. Alt Kısım - Çağrı ve İndirme Linki
    draw.rounded_rectangle([120, 1180, width - 120, 1420], radius=30, fill=(255, 152, 0), outline=(255, 255, 255), width=2)
    draw.text((width // 2, 1260), "📲 UYGULAMAYI İNDİR", font=header_font, fill=(0, 0, 0), anchor="mm")
    draw.text((width // 2, 1340), "Google Play: Matchly Predictions", font=title_font, fill=(0, 0, 0), anchor="mm")

    # Footer Hashtag'ler
    draw.text((width // 2, 1580), "🤖 %100 Otopilot AI Analiz Altyapısı", font=footer_font, fill=(255, 255, 255), anchor="mm")
    draw.text((width // 2, 1660), "#iddaa #futbol #tahmin #analiz #matchly #ai", font=footer_font, fill=(0, 255, 159), anchor="mm")

    # Kaydet
    img.save(OUTPUT_IMAGE_PATH)
    print(f"[ok] TikTok görsel kartı üretildi: {OUTPUT_IMAGE_PATH}")

    # Caption dosyası üret
    caption_text = (
        f"Günün AI Tahmini Geldi! ⚽🔥\n\n"
        f"🏆 {league}: {home} vs {away}\n"
        f"🎯 AI Tercihi: {pick}\n"
        f"📊 Oran: @{odds} (%{confidence} Güven)\n\n"
        f"📲 Daha fazla banko maç ve AI Kuponu için Matchly uygulamasını indirin!\n\n"
        f"#iddaa #futbol #tahmin #analiz #matchly #ai #kupon"
    )

    with open(OUTPUT_CAPTION_PATH, "w", encoding="utf-8") as f:
        f.write(caption_text)
    print(f"[ok] TikTok açıklama dosyası üretildi: {OUTPUT_CAPTION_PATH}")

    # App Icon üret
    create_app_icon()

    # Otomatik Telegram Paylaşımı
    send_telegram_post()


def create_app_icon():
    img = Image.new("RGB", (512, 512), color=(9, 14, 26))
    draw = ImageDraw.Draw(img)
    draw.rounded_rectangle([20, 20, 492, 492], radius=100, fill=(19, 29, 49), outline=(0, 255, 159), width=8)
    try:
        font = ImageFont.truetype("arial.ttf", 220)
    except Exception:
        font = ImageFont.load_default()
    draw.text((256, 256), "M", font=font, fill=(0, 255, 159), anchor="mm")
    icon_path = DOCS_DIR / "app_icon.png"
    img.save(icon_path)
    print(f"[ok] App Icon üretildi: {icon_path}")


def send_telegram_post():
    bot_token = os.getenv("TELEGRAM_BOT_TOKEN")
    chat_id = os.getenv("TELEGRAM_CHAT_ID")
    if not bot_token or not chat_id:
        return

    if not OUTPUT_IMAGE_PATH.exists() or not OUTPUT_CAPTION_PATH.exists():
        return

    import requests
    with open(OUTPUT_CAPTION_PATH, "r", encoding="utf-8") as f:
        caption = f.read()

    url = f"https://api.telegram.org/bot{bot_token}/sendPhoto"
    try:
        with open(OUTPUT_IMAGE_PATH, "rb") as photo_file:
            files = {"photo": photo_file}
            data = {"chat_id": chat_id, "caption": caption}
            r = requests.post(url, files=files, data=data, timeout=30)
            if r.status_code == 200:
                print("[ok] Telegram kanalına otomatik paylaşım yapıldı!")
            else:
                print(f"[warn] Telegram hatası: {r.status_code} {r.text[:150]}")
    except Exception as e:
        print(f"[warn] Telegram gönderilemedi: {e}")


if __name__ == "__main__":
    create_tiktok_card()
