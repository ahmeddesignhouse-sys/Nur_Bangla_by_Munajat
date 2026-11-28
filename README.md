# Nur Bangla (`com.noorbangla.islam`) — v1.14 (versionCode 15)

Islamic Prayer Times, Quran, Qibla, Tasbih, Hijri Calendar, Dua, 99 Names, Ramadan, Zakat, Hajj & Umrah, Worldwide Mosque & Halal Finder, and Daily Hadith & Ayah Share Studio for Android.

Developed by Bulbul Ahmed © 2026.

## v1.14 Highlights
- **Per-Track Background Music Play/Pause Audition**: Every one of the 5 bundled royalty-free music tracks in the Share sheet now has its own Play/Pause audition button playing the full track from the start at the user's current volume setting (default 30%, 10/20/30/40%). Playing only one track at a time, auditioning never changes the selected track, and playback stops automatically when selecting a track, opening full-screen preview, starting video export, or closing the Share sheet.
- **10 New International-Standard Share Card Designs (Total 40)**: Added 10 distinct gallery/editorial/architectural layouts alongside the 30 classic designs — **Editorial Gallery**, **Nocturne Split Ribbon**, **Andalusian Mihrab Arch**, **Botanical Parchment**, **Mashrabiya Light**, **Aurora Glass**, **Ottoman Illuminated Folio**, **Sunlit Terracotta**, **Kufic Minimalist**, and **Pearl Crescent Horizon** — each with its own layout geometry, ornament craft, palette story, and typographic hierarchy across PNG, MP4 video, all 3 languages (EN/BN/HI), and all 7 font sizes.
- **XXXL & XXXXL Text Sizes (Total 7 Sizes)**: Added `XXXL` (1.62×) and `XXXXL` (1.80×) to the text size picker (`Small`, `Medium`, `Large`, `Extra Large`, `XXL` default, `XXXL`, `XXXXL`) with automatic zero-clipping expansion up to 6400 px for PNG cards and synchronized scrolling for Ayah videos.
- **Ayah Video ≥ 30s with Audio-Synced Upward Scrolling Text**: Ayah videos automatically extend contiguous same-surah ayats from `ayahs_catalog.json` (never skipping, jumping surahs, or inventing) so real EveryAyah Tajweed recitation reaches at least ~30 seconds, remove the 90s mid-ayat cutoff (never cutting recitation off mid-ayat), highlight the currently recited ayat, and scroll long/XXXL/XXXXL passages smoothly upward in sync with the EveryAyah audio (both in exported MP4 and live Full-Screen Preview). Reciter name + `EveryAyah.com` credit stays on the video and share caption.
- **Mosque Accuracy Fix (Overpass-Primary Worldwide + Tagarpar Data Fix)**: Fixed the live search race where Nominatim could cancel still-running Overpass mirrors — Overpass is now strictly Phase 1 across all 5 mirrors, with Nominatim used ONLY as Phase 2 fallback if all 5 Overpass mirrors fail. Removed the wrong Dhaka 1215 `Baitul Atik Jam-E-Masjid` entry from the offline fallback catalog and added `Tagarpar Baitul Atik Jaame Mosque` (`23.6361532, 90.4850554`, Tagarpar, Fatullah, Narayanganj) strictly as an in-radius helper sorted by Haversine distance ascending (never pinned, never overriding live results).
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
