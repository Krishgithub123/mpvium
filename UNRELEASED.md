### Added
- Added built-in **Dynamic Crop** as an optional aspect-ratio mode alongside Fit Screen, Stretch, and Crop to automatically detect and crop black bars without external Lua scripts (automatically falling back from `HW+` to `HW` while active).
- Added per-folder custom folder icon color overrides (via each folder card's menu or single-folder selection bar) with a Material 3 Expressive color picker and Reset to theme option.
- Added a **Next episode** prompt chip with remaining seconds and swipe-to-dismiss in place of the bottom-right action pill during ending credits (with a **Next episode prompt** toggle in Settings → Player → Seeking).
- Added pull-based announcement and update notifications with a **Notifications** inbox in Home's menu, configurable check frequency (Every 6/12/24 hours or Never) in Settings → About, per-show TMDB episode release subscriptions in Series Detail, local notification support, and a D-Pad-navigable in-app dialog fallback.
- Added a separate **mpvium GitHub** coexist APK (`mpvium-github-universal`) to GitHub releases with its own package ID (`app.aryan447.mpvium.github`) so stable GitHub and Play Store builds can be installed side-by-side.
- Added optional two-finger trackpad swipe gestures (off by default in Settings → Player → Gestures) for seeking, volume, and brightness.
- Added a notification dot beside the **mpvium** wordmark on Home after app updates that prompts to open the online changelog (`mpvium.pages.dev/changelog`).
- Added a **Compact folders** setting (off by default) under Settings → Appearance → File browser for a borderless, tighter folder list layout, and automatically hid the bottom navigation bar when only a single tab is enabled.
- Added horizontal swipe-to-dismiss on the player's Skip Intro / Skip Recap chip and a **Skip intro and recap** toggle in Settings → Player → Seeking to disable the prompt and its intro lookups.
- Added long-press tooltips on icon-only buttons across player controls, track sheets, hero actions, and library filter bars to show each icon's label.
- Added an Add to Library button beside Paste and Play in Network → Stream Link so stream URLs can be titled and added to your Titles tab and Home featured banners.
- Added a 4-second Marked Watched · Undo pill in Series Detail when returning from a video that just crossed the watched threshold.
- Added Quiet Next Episode Pre-Warm during the last 20 seconds of playback to resolve the next playlist item's metadata and saved state in the background for hitch-free transitions.
- Added subtle edge scrim breathing so player gradient scrims glide in slightly before controls and fade out softly afterward.
- Added Smart Controls Auto-Fade so player controls dismiss ~1.2s after finishing a seek instead of lingering for the full timeout.
- Added Instant Resume Frame Snapshots so library thumbnails for in-progress local videos reflect the exact scene where you paused or exited.
- Added Fine-Scrubbing Gear Shift on the seekbar: sliding your finger upward while scrubbing shifts to 0.5× and 0.25× precision with a Fine Scrubbing indicator.
- Added drag-away seekbar scrub cancellation: sliding your finger downward away from the seekbar snaps back to where you started.
- Added a morphing aspect-ratio preview pill when cycling Fit, Crop, Stretch, or custom aspect ratios.
- Added elastic rubber-band overscroll and boundary haptic feedback when swiping brightness or volume past 0% or 100%.
- Added a focusable TV "Now Playing" Resume Pill at the top of the Android TV library Home screen to jump back into your most recently paused video.
- Added Gentle Sleep Timer Fade-Out, smoothly lowering playback volume over the final 15 seconds before pausing and restoring your volume level afterward.
- Added double-tap-to-reset on player Speed, Video Zoom, Subtitle Delay/Speed, and Audio Delay controls to snap back to neutral defaults.
- Added a TV "Jump to Chapter" D-Pad Preview Strip: pressing Up on Android TV while controls are hidden peeks a scrubbable chapter strip.
- Added Multi-Version Episode Grouping in Series Detail to collapse duplicate episode files into a single card with a version picker pill.
- Added a Night / Clear Dialogue audio preset (in the Audio sheet and Settings → Audio) using libmpv dynamic range compression to boost quiet dialogue and tame loud peaks.
- Added a 3-second Audio Disconnected · Resume pill when headphones unplug or Bluetooth disconnects and pauses playback.
- Added a live subtitle scale multiplier (`1.15×`) and one-tap Reset chip to the pinch-to-resize subtitle preview pill.
- Added Tap-to-Peek End-Time Clock: tapping the player duration timer now cycles through Total, Remaining, and speed-adjusted "Ends HH:MM" wall-clock time.
- Added Volume-Zero Auto-Subtitles in Settings → Subtitles to automatically enable subtitles when volume hits 0% and restore your previous state when raised.
- Added muted Motion Preview on media cards (after 1.5s D-Pad focus on Android TV or press-and-hold on mobile/tablet), automatically suppressed for unwatched episodes in Spoiler-Free Show Mode, with a toggle in Settings → Appearance.
- Added Spoiler-Free Show Mode (global toggle in Settings → Appearance and per-series toggle in Series Detail overflow menu) to blur unwatched episode thumbnails, hide synopses, and mask titles to Episode XX until watched.
- Added an optional touch-only One-Handed Thumb Arc quick menu in Settings → Player Controls, positioned safely inside system gesture insets with customizable corner and up to 5 radial actions.
- Added a non-blocking translucent glass Side-Peek Drawer for Chapters and Up-Next Queue on landscape phones, tablets, and Android TV.
- Added Dark-Room Comfort mode (in the player More sheet and Settings → Player → Display) to softly cap pure-white subtitle luminance and HUD brightness without altering video playback.
- Added "What Did They Say?" Clarify Rewind, a customizable button, gesture, and TV remote mapping that rewinds 8 seconds and temporarily enables subtitles for 10 seconds.
- Added Time-Aware Resume Context Rewind, stepping back 3–10 seconds based on how long ago you last watched a video, with a 2-second pill to jump back to the exact saved spot and a toggle in Settings → Player.
- Added an Undo pill for 4 seconds after jumping more than 25 seconds via seekbar tap, scrub, or gesture, with a toggle in Settings → Player → Seek.
- Added Watch Together sync playback, chapter navigation, remote sleep timer, moment bookmarks, searchable peer title filtering, and automatic Wi-Fi reconnect to Companion Mode.
- Added Companion Mode over local Wi-Fi/LAN with mDNS discovery, 4-digit PIN pairing, phone remote control (haptic jog wheel and touchpad), bidirectional library browsing and streaming between phone and tablet/TV, seamless playback handoff, second-screen track/subtitle/MediaInfo/Anime4K controls, URL throwing, and Late-Night Private Audio.
- Added an optional Support link in About that opens the website's support page.

- Added Android Media3 (ExoPlayer) native playback support for hardware Dolby Vision, with an Auto mode in Settings → Decoder → Playback Engine and an in-player engine switcher in the Decoder sheet.
- Added Smart Subtitle Contrast Boost toggle in the Subtitles sheet for a subtle dark backdrop pill behind subtitles on bright scenes.
- Added a 4-second Subtitle Delay Quick-Nudge pill (-0.5s / +0.5s) after adjusting subtitle delay.
- Added optional 3-second auto-countdown with one-tap Cancel on the Smart Intro/Recap Skip chip.
- Added per-series audio and subtitle language memory so episodes automatically prefer your last selected track language.
- Added tap-to-preview MediaInfo technical sheet on Movie and Series Detail metadata lines, plus Resume remaining time, Start Over, and swipe-down-to-dismiss on phones.
- Added long-press Play Next and Add to Queue actions on Movie and Episode cards, a floating Scroll-to-Top pill on long library grids, and haptic pull-to-refresh feedback.
- Added an All Episodes shortcut in the hold menu of the first Speed Binge item to jump straight to the series page.
- YouTube playlist links now load every video into the player queue, so next, previous, shuffle, and repeat work across the playlist.
- Added an optional Support link in About that opens the website's support page.
- Added four keyless subtitle sources — SubtitleCat, Moviesubtitles.org, Tvsubtitles, and MySubs — to online subtitle search, with a Keyless Sources filter in Settings → Subtitles.
## Unreleased

<!-- Scratch pad. One short line per user-facing change while you work.
     At release time these are rewritten into the announcement style used in
     CHANGELOG.md — see AGENTS.md → "What's New". -->

### Added

- Dual app icon switcher (Portal & Classic) in Appearance settings with dynamic zoom-through mask reveal splash screen.
## Added
- Added a Stream Quality selector (Auto, Highest, Data Saver, 4K, 2K, 1080p, 720p, 480p, 240p, 144p) in the player menu for YouTube and network streams.
- Zen player layout in Settings → Player controls → Layout Style (Modern, Zen, Classic) with floating frosted-glass pills, an expandable `...` single-line clean title pill, customizable action shortcuts with swipe/long-press alternate actions, seekbar style, and custom script buttons.
- Added the **Lumen** player layout in Settings → Player controls → Layout Style with a minimalist Material 3 floating dock, smooth timeline slider with chapter markers and scrub preview, morphing play/pause button, inline tabular timers, and balanced portrait, landscape, and TV controls.
- Player UI background option in Settings → Player controls → Appearance to choose between Glass, Blur, Light, and None across Modern, Zen, Lumen, and Classic layouts.
- Added a borderless **Light** player button background option with a **Light background opacity** slider (0%–100% in 10% steps) that appears when **Light** is selected.
- Added a **Banner scroll animation** setting (**Default** or **Faded**) in **Settings → Appearance → Home**. **Faded** replaces the horizontal slide with an in-place cross-dissolve, gentle depth zoom, staggered title drift, and a smooth swipe-synced GPU blur (Android 12+) while keeping the seamless bottom `#000000` fade locked.
- Added **TheSubtitleDB** (`thesubtitledb.org`) and **Addic7ed.com** as keyless online subtitle sources (available in **Settings → Subtitles → Keyless Sources**).
- Added **Default subtitle size** in Settings → Subtitles (`20%`–`150%` in `5%` steps), switched pinch-to-resize and the in-player subtitle scale slider to `1%` integer `%` steps (`20%`–`150%`, replacing `×`), and limited subtitle vertical position to `1`–`100`.
- Added an optional **Cinema doodle background** toggle in Settings → Appearance → Home with a conditional **Doodle opacity** slider (`1%`–`100%`, default `10%`) and a soft vertical fade-in below the hero banner so there is no hard edge between the banner and doodle pattern.
- Automatically lift subtitles above the seekbar and playback controls when the player UI is visible and subtitles fall below the seekbar, with a toggle in Settings → Subtitles → Avoid seekbar overlap.
- Added an optional Precise volume setting (on by default) under Player → Gestures so touch gestures can adjust volume in 1% steps while hardware volume buttons keep using system volume steps.
- A unified slider to configure the player controls auto-hide delay, including a "Never" option to keep controls visible until manually toggled.
- Added **Glow** style option for the player seekbar, volume slider, and brightness slider with a luminous gradient fill, soft bloom, and glowing tip.
- Added local `.m3u` and `.m3u8` playlist file visibility and search in the built-in file manager.
- Added Media3 pipe (`|`) URL parameter parsing for HTTP headers (`Cookie`, `Referer`, `Origin`, `User-Agent`) and ClearKey DRM (`drmScheme=clearkey&drmLicense=<KID>:<KEY>`), automatically routing pipe-parameter streams to Media3.
- Added an in-player video quality selector button and resolution picker (Auto, 1080p, 720p, 540p, etc.) in Media3 controls for multi-quality `.m3u8` and `.mpd` streams.
- Added **Show title logo in player** setting under Settings → Player (off by default) to replace the player title text with the show or movie's official logo.
- Added **Episode ratings** (star + score) on the horizontal season episode cards in Series Detail, across from each episode number (controlled by **Show poster ratings**).
- Added a **Rating source** picker and optional **OMDb** (official IMDb per-episode ratings) and **Series Graph** (all-season community ratings with required attribution link) API keys in Settings → Appearance, plus keyless IMDb overall ratings for movies and shows via Agregarr with TMDB fallback and source labels; cached ratings now refresh once every time you open the app.
- Added **App font** in Settings → Appearance → Theme to pick **JetBrains Mono** (default), system default, or any custom font from your subtitle fonts directory (with live font previews), applying everywhere in the app except subtitle fonts.
- The **Glass** theme's bottom navigation, side rail, and selection bar now bend, softly blur, and enrich the content scrolling behind them, settings cards and tiles refract the theme glow, and the Modern player's pills and action shortcuts become clear glass, all with a bright rim light and soft shadow (Android 12+; edge refraction on Android 13+).

### Changed

- Swipe-to-seek (and trackpad scroll seeking) now matches double-tap speed for larger jumps (`≥ 10 s`) by using fast keyframes when Precise Seeking is off, keeps short nudges (`< 10 s`) exact so HEVC/4K clips do not snap back, skips the unnecessary pause/resume cycle during preview-only swipes, and enables native Media3 scrubbing mode during seekbar drags.
- Extended **Avoid seekbar overlap** (lifting subtitles above player controls) to **Zen** and **Lumen** layouts in addition to **Modern**, with dynamic bottom-dock height tracking across inset and orientation changes and extra clearance above rounded docks.
- Applied **Seekbar Style** (`Standard`, `Wavy`, `Thick`, `Glow`) and **Chapters in seekbar** settings to the **Lumen** layout (with its own **Seekbar Style (Lumen)** preference), and applied `Thick` and `Wavy` styles to the **Modern** layout's inline volume and brightness bars so all bar style settings work across every layout.
- App builds now use `1.7.0-dev.<commitCount>` versioning with auto-incrementing `versionCode` and versioned CI artifact names.
- Defaulted **Subtitle scope** to **Global** and **Persist subtitle position** to on so moved or resized subtitles are remembered across videos and restarts, and applied saved subtitle scale and vertical position on Media3 as well.
- Defaulted **Save position every** to **15 s** and **Time-aware resume rewind** to off so videos resume from the exact timestamp where you left off.
- Rounded the **Lumen** seekbar ends and switched its vertical bar thumb to a circular dot so there is no flat edge at the end of the track.
- Removed button backgrounds and borders around the **Lumen** layout's top-bar buttons (Back, Lock, PiP), skip buttons (Replay 10s, Forward 10s), and speed label for a cleaner bare-icon look while keeping the floating dock and morphing Play/Pause button.
- Restored the upstream `aryan447/mpvium` seeking protocol across seekbar drags, swipe-to-seek, trackpad seeks, and Media3 seek parameters while keeping all seekbar appearance, Lumen, subtitle, font, ratings, and home screen changes intact.
- Sped up online subtitle search by streaming results as each provider responds (instead of waiting for the slowest scraper), cutting scraper timeouts from 8 s to 5 s (3 s connect), running Cinemeta movie/series and TMDB lookups in parallel, cancelling superseded searches, lowering autocomplete debounce from 300 ms to 180 ms, and adding a 5-minute in-memory search cache.
- Player episode headers now prefer official episode titles fetched from TMDB, keeping the locally parsed filename title as a fallback.
- Replaced the bottom navigation tab labels switch with a three-way **Tab labels** setting (Always, Selected tab, Never; defaulting to **Selected tab**) plus a **Compact navigation bar** toggle (on by default) that hugs the tabs when labels are hidden or selected-only.
- Home featured hero banners now auto-advance every 5 seconds and prioritize movies and series with backdrop/poster artwork.
- Home featured hero banner now shows your most recently played movie or TV show as the first entry.
- Removed YouTube link playback and the YouTube URL placeholder from Play Store builds, keeping YouTube playback available in standard GitHub releases.
- Hid the external Support / Buy Me a Coffee link in About on Play Store builds.
- Online subtitle results now show the season and episode (or season, for a pack) instead of video tags like 1080p, NF, and x264, which do not describe a subtitle.
- Enabled AMOLED Black Mode by default for dark themes.
- The A-B loop close button now clears active points first and collapses only when none are set.
- Changed the default app theme on new installs to Aura, and renamed the classic purple theme to Orchid.
- Positioned the Modern player's Seek Undo pill beside the top-left pill (matching the top-right 8dp gap) when no top custom buttons are present, or just above the bottom-right action shortcuts pill matching its height and shape.
- Updated the "What Did They Say?" Clarify Rewind icon to an ear icon so it is distinct from Captions and Rewind 10s.
- Redesigned both Movie Detail and Series Detail pages across phones, tablets, and Android TV with a full-bleed hero (distinct portrait hero artwork on phones and landscape backdrops on TV/landscape tablets), inline MORE synopsis pill, compact technical badges, season dropdown with horizontal episode cards, and smooth scale-and-fade open/close transitions.
- Updated the Standard-style vertical volume and brightness sliders to match the Modern player's clean pill seekbar without a thumb dot.
- Updated the Home screen to default to a swipeable full-bleed featured hero carousel (featuring both TV shows and movies) with parallax transitions and capsule page indicators, with Speed Binge turned off by default.
- Enabled official transparent title logos from TMDB on the Home hero carousel, Movie/Series Detail hero screens, and in-player HUD by default (configurable in Settings → Player → Titles & continuity), falling back cleanly to text when unavailable.
- Made the Home screen edge-to-edge, removed the category filter chips, unified top actions into a 3-dot menu, made featured and detail Play buttons theme-aware, preferred textless backdrop art on hero banners, and removed the extra season/episode badge pill.
- Replaced the Home hero banner's top tint and artwork-colored bottom scrim with a smooth, multi-stop pure black (`#000000`) bottom fade starting at ~60% of the banner height so the vibrant top artwork dissolves seamlessly into a pure `#000000` Home background across phones, tablets, and TV.
- Changed Series Detail's **Grid** episode view from a horizontal scrolling row (which clipped the rightmost card) to a responsive 2–4 column vertical grid with top-aligned `16:9` thumbnails and uniform card heights per row.

### Fixed

- Fixed newly downloaded movies and web series not appearing on Home until opened and played from Browse Files by verifying the MediaStore video signature on resume, holding a strong MediaStore observer, and scanning recent files in `Download`, `Movies`, and `DCIM` automatically.

- Fixed the **Lumen** seekbar dot sitting slightly above the track by drawing the thumb dot and track inside the same centered `Canvas`.
- Fixed Home and detail hero banners slicing off the top of faces and heads on landscape tablets by top-aligning hero backdrop crops and increasing the tablet landscape carousel height (`0.62 → 0.72` of screen height, up to `540 dp`).
- Fixed per-title subtitle slider saves using the embedded `media-title` instead of `force-media-title`, and protected short saved resume positions (1–4 s) from being dropped on Media3/MPV startup or lag behind the poll loop on quit.
- Fixed videos forgetting where you left off and restarting from `0:00` by loading the saved position before starting Media3/ExoPlayer, issuing an exact seek with retry on `PLAYBACK_RESTART` for libmpv, preserving the saved spot during HEVC hardware handoff on MediaTek devices, and serializing checkpoint saves so exit/stop races cannot overwrite a saved position.
- Holding visible subtitles now reliably enters subtitle drag mode across letterboxed, cropped, and zoomed videos (accounting for multi-line text above the baseline, margins, and small thumb jitter) instead of accidentally activating 2× playback speed.
- Added the Aspect Ratio button by default to the Classic portrait, Modern, and Zen player control layouts (tap cycles Fit/Stretch/Crop/Dynamic Crop; long-press opens preset and custom ratios).
- Online subtitle search now includes season and episode numbers (for example `Panchayat S01E01`) in the search query and subtitle result titles.
- Added **Audio output** (`Auto (AudioTrack)`, `AudioTrack`, `AAudio`, `OpenSL ES`) and **Keep audio active when paused** (default on; uses slightly more battery while paused) in Settings → Audio, and moved pause/resume audio focus, MediaSession updates, and polling JNI calls off the main and mpv event threads to reduce play/pause skips across HW, HW+, and SW decoders.
- Fixed the Back button in the Classic layout's portrait top bar expanding over the video and blocking taps on the seekbar, pause, and skip buttons.
- Fixed the One-Handed Thumb Arc menu keeping its old height above the controls after switching between the Classic and Zen player layouts.
- Seeking in WebDAV streams reuses the open connection instead of reconnecting on every seek.
- Only the seekbar redraws as playback advances while player controls are shown, instead of the whole controls layout.
- HEVC videos on phones where libmpv can't use the hardware decoder (such as MediaTek Helio G99) now switch to the Android engine and play in hardware instead of falling back to software, when Playback Engine is set to Auto.
- Fixed the movie **Resume** button on Home and Movie Detail showing the full runtime as time left, and episode progress bars in Series Detail looking almost empty.
- Seeking in WebDAV streams reuses the open connection instead of reconnecting on every seek.
- Only the seekbar redraws as playback advances while player controls are shown, instead of the whole controls layout.
- Library card thumbnails take a quarter of the memory, so more stay loaded instead of reloading while you scroll.
- Fixed playback position reverting to an older checkpoint when returning from background playback and immediately closing the player with the X button.
- Fixed a ~1-second delay before subtitle track checkboxes ticked when toggling subtitles in the Subtitles sheet.
- Fixed PGS and VOBSUB bitmap subtitles appearing too high on cropped widescreen videos by matching image-subtitle resolution to the video frame.
- Fixed the One-Handed Thumb Arc menu staying visible on screen when player controls are hidden, and improved its spacing above the bottom controls.

- Fixed single-episode series pulling unrelated videos from the same folder into the Now Playing queue.
- Fixed player UI freezing when tapping the title chevron on a single-episode series with no chapters.
- Settings no longer crashes when opened or tapped on Play Store builds.
- Fixed a crash when opening Settings → Companion Mode caused by a missing preference theme composition local.
- Reduced battery drain during video playback by stopping background position polling, overlay recompositions, and 1 Hz notification updates while controls are hidden, and matching the display refresh rate to the video on Android 11+.
- Opening the on-screen keyboard when the Settings search field is clicked.
- Modern and TV layouts now respect the configured controls auto-hide delay setting instead of using hardcoded values.
- Fixed incorrect settings search navigation in TV layout, where results could lead to the wrong settings (Player Layout screen only).
- A-B loop buttons keep a stable width when timestamps are set.
- Fixed the Movie and Series Detail hero gradient turning into a washed-out light-grey fog, tightened its height to keep artwork clear, and fixed the MORE/LESS synopsis pill overlapping text.
- Fixed a crash when tapping or using gestures on the video while playing with the Media3 decoder.
- Fixed hero ratings showing when **Show poster ratings** is disabled, fixed official title logo fetching, and fixed the MediaInfo preview sheet requiring two swipes to dismiss.
- Fixed local `.m3u` playlist playback by parsing playlist entries, `#EXTINF` titles, and UTF-8 BOMs directly into the player queue instead of passing raw playlist files to the decoder.
- Fixed Media3 seekbar scrubbing flashing a loading indicator on every drag frame and triggering transient Source errors.
- Fixed stutter right after app launch and when switching between Home and Titles tabs by eliminating duplicate startup library scans, batching metadata updates, and preserving tab state.
- Fixed the video metadata cache being wiped on startup for libraries with more than 999 videos, reduced memory and per-frame allocations during thumbnail loading, folder browsing, WebDAV seeking, and wavy seekbar playback, and stopped idle background polling when Media3 or Frame Navigation is paused.
- Fixed stutter, brief audio mute, and skipping when pausing and resuming videos by removing the 80ms volume-ramping micro-fade, serializing Play/Pause toggles with immediate icon feedback, and debouncing pause checkpoint saves so quick toggles avoid main-thread stalls.
## Added

- Extensions system in Library with built-in movie/series catalog discovery, Stremio add-on support, direct HTTP/HTTPS stream playback, and Save to Library (Titles & Speed Binge).

## Changed

## Fixed
