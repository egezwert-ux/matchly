# Matchly Predictions

Android (Kotlin/Compose) + Python otomatik tahmin motoru.

## Python motoru (free_auto_predictions.py)

- ESPN verisi: 17 futbol ligi, NBA, NBL; her gun en az bir mac (round-robin dagitma)
- Model: futbol Poisson, basketbol normal CDF margin
- H2H (head-to-head): iki takim arasinda tarihsel/sonraki maclari prompt'a girer
- LLM analiz (Gemini, OpenAI uyumlu, GitHub Models): yalnizca mevcut veriden, Ingilizce JSON {"analysis": "..."} yanit verir
- Settlement: biten maclar docs/history.json'a eklenir
- Ciktilar: docs/predictions.json, docs/basketpred, docs/history.json

## Android uygulama

- Takim/device saati TR (UTC+3) ile calisir
- Form rozetleri (W/D/L), gecis performans ekrani, rekabeti rekabalar, AdMob/Billing entegrasyonu

## Ekran goruntuleri

![Ekran 1](docs/screenshots/923ad4ec-ae85-46a0-9d4d-5c9bf445a0b5-ea5eecef.png)
![Ekran 2](docs/screenshots/0995bc0f-8068-4d22-9d92-3cf7c0f41b08-654953b8.png)

Workflow (.github/workflows/daily_predictions.yml) gece 3 kez (06:00/10:00/16:00 UTC) veri + AI analizi ucretir, commit/push yapar.
