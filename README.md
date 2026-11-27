# Nur Bangla (`com.noorbangla.islam`) — v1.13 (versionCode 14)

Islamic Prayer Times, Quran, Qibla, Tasbih, Hijri Calendar, Dua, 99 Names, Ramadan, Zakat, Hajj & Umrah, Worldwide Mosque & Halal Finder, and Daily Hadith & Ayah Share Studio for Android.

Developed by Bulbul Ahmed © 2026.

## v1.13 Highlights
- **Full Contiguous Ayah Passage Sharing**: Sharing the day's Ayah now automatically builds a complete contiguous passage from the same surah (starting with the day's ayat + consecutive following ayats from `ayahs_catalog.json`, never skipping ayats or jumping surahs), showing the Surah name + ayah number range, full Arabic, and full translation with zero clipping across all 30 designs, 12 themes, and 5 font sizes. Single-item share rule preserved (Hadith OR Ayah passage, never both).
- **User-Approved Bundled Video Background Music (VibeWave & Mixkit — 5 Tracks + No Music)**: Five real royalty-free MP3 tracks (96 kbps 44.1 kHz Stereo, ~9.25 MB total) — **Garden Oasis Echoes** (default), **Shadows of the Cypress**, **Whispering Nightingales**, **Persian Santur in Rain**, and **Serene Moments** — plus **No Music**, with selectable 10% / 20% / 30% / 40% volume (default 30%), seamless looping for 15/30/60s, AAC audio muxed into MP4, and full-screen video preview.
- **EveryAyah Quran Recitation Audio in Shared Ayah Videos**: Shared Ayah MP4 videos (and full-screen Ayah video preview) now play real reciter Tajweed MP3 audio from `everyayah.com/data` (default Mishary Rashid Alafasy or user's selected reciter in Settings) at full volume with soft (~10%) background music underneath, auto-extending video length up to 90s so recitation is never cut off mid-ayat, with reciter credit printed on the video and in the caption, and clean music-only fallback if offline.
- **Accurate Nearest-First Mosque Discovery (Worldwide)**: Expanded Overpass query to also capture mosques tagged `amenity=place_of_worship` with masjid/mosque names missing `religion=muslim`, increased high-accuracy GPS fix window, merged nearby verified Dhaka/Narayanganj catalog mosques (including Baitul Atik Jam-E-Masjid, Dhaka 1215) strictly by Haversine straight-line distance ascending (never pinning any mosque), and surfaced live GPS coordinates + mirror + count + nearest distance in the diagnostic header.
- **Google Play Store Compliant Release**: Zero self-update code, zero `REQUEST_INSTALL_PACKAGES` permission, 100% free APIs (no API keys, no billing).

## Bundled Background Music — Source & License
The five bundled Story/Reels background music tracks in `app/src/main/res/raw/` are user-approved, 100% royalty-free MP3 tracks (commercial use permitted, no attribution required) compressed cleanly to 96 kbps 44.1 kHz Stereo MP3 (~9.25 MB combined):

| Resource | Display Name | Size | Format | Source & License |
|---|---|---|---|---|
| `res/raw/bg_garden_oasis_echoes.mp3` | Garden Oasis Echoes (Main / Default) | ~1.78 MB (1,864,560 B) | 44.1 kHz Stereo MP3 (96 kbps, 2m 35s) | VibeWave (`vibewave.net`), royalty-free |
| `res/raw/bg_shadows_of_the_cypress.mp3` | Shadows of the Cypress | ~2.02 MB (2,118,471 B) | 44.1 kHz Stereo MP3 (96 kbps, 2m 56s) | VibeWave (`vibewave.net`), royalty-free |
| `res/raw/bg_whispering_nightingales.mp3` | Whispering Nightingales | ~2.01 MB (2,104,678 B) | 44.1 kHz Stereo MP3 (96 kbps, 2m 55s) | VibeWave (`vibewave.net`), royalty-free |
| `res/raw/bg_persian_santur_in_rain.mp3` | Persian Santur in Rain | ~2.08 MB (2,186,180 B) | 44.1 kHz Stereo MP3 (96 kbps, 3m 02s) | VibeWave (`vibewave.net`), royalty-free |
| `res/raw/bg_serene_moments.mp3` | Serene Moments | ~1.36 MB (1,422,882 B) | 44.1 kHz Stereo MP3 (96 kbps, 1m 58s) | Mixkit (`mixkit.co`), royalty-free |

## Ayah Video Recitation Audio — Source
Real human Tajweed Quran recitation MP3s streamed/cached on demand from **EveryAyah.com** (`https://everyayah.com/data`), credited dynamically by reciter name on every Ayah video and share caption (never TTS or synthesized voice).
