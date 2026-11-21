# Nur Bangla (`com.noorbangla.islam`) — v1.10 (versionCode 11)

Islamic Prayer Times, Quran, Qibla, Tasbih, Hijri Calendar, Dua, 99 Names, Ramadan, Zakat, Hajj & Umrah, Worldwide Mosque & Halal Finder, and Daily Hadith & Ayah Share Studio for Android.

Developed by Bulbul Ahmed © 2026.

## v1.10 Highlights
- **Melodic Islamic / Arabian Video Background Music & Volume Control**: Replaced static v1.9 drone tracks with two original 30-second seamless-loop melodic CC0 compositions — **আরবিয়ান উদ মেলোডি / Arabian Oud Melody** (plucked Oud + breathy Ney flute in Maqam Hijaz) and **শান্ত নাশিদ টোন / Calm Nasheed Tone** (warm male vocal-formant nasheed melody + soft humming choir), plus selectable **10% / 20% / 30% / 40%** volume (default **30%**) mixed directly into the exported MP4 AAC track.
- **Full-Screen Video Preview Popup**: Fixed clipped preview button label; tapping **"প্রিভিউ দেখুন / Preview Video"** opens a full-screen Dialog with Ken Burns zoom animation, live audio at the chosen volume, top-right **✕** and bottom **বন্ধ করুন / Close** controls, and immediate `MediaPlayer` cleanup on close.
- **Nearest Mosque Guaranteed #1**: Removed Overpass `out center 50;` truncation (which dropped nearby 25 m mosques in dense areas), added `building=mosque` and `relation` queries, enabled high-accuracy GPS (`PRIORITY_HIGH_ACCURACY`) with accuracy strip & `> ±100 m` warning, started radius probing at **500 m → 1 km → 2 km → 5 km → 10 km → 20 km**, added metres formatting (`< 1 km`), highlighted **সবচেয়ে কাছের মসজিদ / Nearest Mosque** top card, cache-age banner, and live diagnostic header.
- **Halal Restaurants (Bangladesh & Worldwide)**: Never drops any restaurant for missing `diet:halal` tags. Inside Bangladesh, every restaurant is labeled **হালাল / Halal** nearest-first with a clear banner (**বাংলাদেশে সব রেস্টুরেন্টই হালাল**); outside Bangladesh, halal-tagged places appear first and all other eateries appear below with **"Halal tag নেই — যাচাই করে নিন"**.
- **Worldwide Accuracy**: Mosque & Halal finders, Qibla great-circle bearing + `GeomagneticField` declination, and Prayer Times (GPS timezone with DST + region-aware Auto calculation method shown on Home) work accurately in any country; Dhaka/Narayanganj offline fallback is strictly restricted to the Dhaka/Narayanganj region.
- **App Link in BOTH Share Sheet AND Settings Tab**: Single constant `AppLinks.APP_DOWNLOAD_URL`, tap to open & long-press to copy (zero QR code), now also shown under **"GitHub repo and app link to download"** in Settings.
- **Google Play Store Compliant Release**: Zero self-update code, zero `REQUEST_INSTALL_PACKAGES` permission, 100% free APIs (no API keys, no billing).

## Bundled Background Music — Source & License
The two bundled Story/Reels background audio tracks in `app/src/main/res/raw/` are 100% original, royalty-free melodic compositions created specifically for Nur Bangla and dedicated to the public domain under **CC0 1.0 Universal (Public Domain Dedication)** (zero copyrighted samples, zero drums, zero attribution required):

| Resource | Display Name (Bangla / English) | Size | Format | Composition & License |
|---|---|---|---|---|
| `res/raw/bg_arabian_oud.m4a` | আরবিয়ান উদ মেলোডি / Arabian Oud Melody | ~359 KB | 44.1 kHz Mono AAC (96 kbps), 30s seamless loop, peak -4.5 dBFS | Original Karplus-Strong plucked Arabian Oud & breathy Ney flute multi-phrase melody in Maqam Hijaz (96 BPM, 48 beats, no drums) — **CC0 1.0 Universal**. |
| `res/raw/bg_nasheed_calm.m4a` | শান্ত নাশিদ টোন / Calm Nasheed Tone | ~359 KB | 44.1 kHz Mono AAC (96 kbps), 30s seamless loop, peak -4.5 dBFS | Original vocal-formant peaceful male Nasheed melody with soft humming choir harmony in D Nahawand (80 BPM, 40 beats, no drums) — **CC0 1.0 Universal**. |
