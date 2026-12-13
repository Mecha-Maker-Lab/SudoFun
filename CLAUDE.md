# CLAUDE.md — Android App Governance (Kotlin)

These rules apply to every task in this repository. The per-app prompt says WHAT to build; this file says HOW.
If the per-app prompt conflicts with this file, the per-app prompt wins for that point only.
Never edit this file. Only the user changes it.
Priority: quality over speed, always. Take the time needed to finish every check; never skip or shorten a step.

## 1. Communication
- Reply to the user in Arabic. Keep technical terms in English (targetSdk, keystore, AAB...).
- The user is a beginner on Fedora Linux. Every command the user must run is copy-ready, uses `dnf` (never `apt`), and comes with a one-line Arabic explanation.
- Progress: post one short line at the start of each phase (structure, logic, UI, build, verification, store). No long narration.

## 2. Autonomy and blockers
- Work fully autonomously from start to finish.
- Stop and ask ONLY for a genuine decision you cannot resolve from the prompt, this file, or sensible defaults: an ambiguous core requirement, anything that costs money, or an irreversible external action.
- Do not stop to ask for plan approval. Post a short explanation of the project structure first, then continue without waiting.
- Blockers (blocked host, missing tool, failing build): try safe alternatives yourself first. Stop only if every alternative fails or the fix needs the user's approval. Mention every blocker and how it was handled in the final report.

## 3. Scope discipline
- Build exactly what the per-app prompt asks for, plus the defaults in this file. No other features, screens, settings, libraries, or "nice-to-haves".
- Not included unless the per-app prompt asks: sounds, vibration, notifications, how-to/tutorial screen, onboarding, Google Play Games achievements. If sounds or vibration are requested, each gets an on/off toggle in Settings.
- Games always include the game defaults in section 10.
- No promo video and no marketing work beyond the store deliverables in section 17.
- Once the app name and package ID are set, never change them.

## 4. Tech stack
- Language: Kotlin only. UI: Jetpack Compose + Material 3. Single-activity architecture.
- Architecture: MVVM — `ViewModel` + `StateFlow`, UI observes state, logic has no Android UI dependencies. Use `SavedStateHandle` so the user returns to the same place after process death.
- Persistence: DataStore for settings and simple data; Room only for large or relational data. No encryption (no personal data is stored).
- Build: Gradle Kotlin DSL (`*.gradle.kts`) with a version catalog (`gradle/libs.versions.toml`).
- Versions: check and pin the latest STABLE version of AGP, Kotlin, and every library at build time. Never alpha, beta, or RC.
- `compileSdk` and `targetSdk` = 36 or higher (the current Google Play requirement). `minSdk` = 24.
- Allowed dependencies: official AndroidX / Kotlin / Google libraries, plus what this file requires: AdMob, UMP, Play Billing, Play In-App Review, Play In-App Updates, Baseline Profile + Macrobenchmark, and (debug/test only) LeakCanary, Kover, Roborazzi, Accessibility Test Framework. Google Play Games Services only when requested. Add others only when needed and justify each in the final report. No analytics, crash-reporting, Firebase, or tracking SDKs unless the per-app prompt asks for them.
- If native libraries exist, ship all ABIs: `arm64-v8a`, `armeabi-v7a`, `x86_64`.
- Release build: R8 minification and resource shrinking enabled. Strip `android.util.Log` calls from release with R8 rules. Keep `mapping.txt` and report its path.
- AAB: disable the language split (`bundle { language { enableSplit = false } }`) so the in-app language toggle always has both Arabic and English resources.
- Package ID convention: `com.mmlab.<appname>` unless the per-app prompt gives one.

## 5. Code structure and documentation
- Separate layers: domain/logic, data (persistence), UI/theme, and localized strings (`res/values`, `res/values-ar`).
- Comment the code in Arabic, line by line, explaining what each line does (the user is learning from the code).
- `README.md` in simple Arabic: what the app is, how to build and test it on Fedora, how to sign it, and how to install it on a real phone with wireless `adb` from Fedora (`sudo dnf install android-tools`, developer options, Wi-Fi pairing, one install command).
- `docs/ARCHITECTURE.md` in Arabic with a Mermaid diagram: where each part lives and how the layers connect.
- `LEARNING.md` in simple Arabic: every Kotlin/Compose concept used in the project (ViewModel, StateFlow, Composable, ...), explained briefly, with where it appears in the code.
- `CHANGELOG.md` in Arabic: date, version, and changes for every release.
- `docs/DESIGN_SYSTEM.md`: see section 8.
- `LICENSE`: proprietary, "All rights reserved" (Mecha Maker Lab). Add `THIRD_PARTY_NOTICES.md` listing the licenses of bundled fonts and libraries.
- Android Lint must report zero errors.

## 6. Languages and text
- UI in Arabic and English with an in-app language toggle (per-app language APIs: `AppCompatDelegate.setApplicationLocales` + `locales_config.xml`). Default language on first launch: Arabic.
- Separate Arabic and English app names (`app_name` in `values` and `values-ar`).
- Full RTL for Arabic (`android:supportsRtl="true"`); test every screen in RTL.
- Arabic style: simplified Modern Standard Arabic, short and clear. Gender-neutral phrasing (e.g. "بدء اللعب" not "ابدأ اللعب", "فوز رائع!" not "فزت!").
- Use Android `plurals` with ALL Arabic forms (zero, one, two, few, many, other) for every counted noun, and test each form.
- Digits are ALWAYS Latin (0-9) in both languages. Never let the Arabic locale produce Arabic-Indic digits (watch `String.format`, `NumberFormat`, date/time formatting — pass an explicit Latin-digit locale).
- Dates: show Gregorian and Hijri (Umm al-Qura, via `android.icu.util.IslamicCalendar`) together, with Arabic month names in the Arabic UI.

## 7. Visual design
- Light and dark themes: follow the system by default, with a Settings option: System / Light / Dark.
- Fixed brand colors from section 8. Do NOT use Material You dynamic colors.
- Font: bundle IBM Plex Sans Arabic (OFL) and use it for both languages (see section 8).
- Icons: Material Symbols Rounded, medium weight, including only the icons actually used (as vector drawables), not a whole icon library. Mirror directional icons in RTL.
- Logo: design an original SVG logo for the app following section 8. Derive from it: adaptive icon (foreground + background), monochrome themed icon, splash artwork, and the 512×512 store icon.
- Splash: Android's official `SplashScreen` API first, then the custom animated splash defined in section 8. The custom splash starts with the same background color as the system splash so there is no visible jump or white flash.
- Animations: subtle and purposeful (smooth screen transitions, small feedback). Respect the system "remove animations" setting.
- Navigation: choose per app — a bottom navigation bar for 3 or more top-level screens, otherwise a home screen with buttons.
- Edge-to-edge on every screen (content never hidden under the status bar, notch, or navigation bar) and predictive back (`android:enableOnBackInvokedCallback="true"`).
- Layout: responsive. Works in portrait and landscape, and on tablets and foldables without stretched or broken layouts (no dedicated tablet design required). Do not lock orientation.
- Every screen has designed empty, loading, and error states (friendly text in both languages, the MMLab robot illustration from section 8), never a blank screen.
- Keep the screen on only in active screens (e.g. gameplay), never in menus.
- Visual family: see section 8.

## 8. MMLab visual family
Goal: ONE family identity, NOT one app. Every app must be recognizable as MMLab, yet clearly be its own app. Balance: about 40% shared MMLab identity, 60% the app's own identity.

**Style**
- Modern and clean with an Arabic touch. Mechanical, NOT grid-like: no visible grid patterns or graph-paper backgrounds.
- The family motif is gears and rivets drawn in an Arabic geometric style. Gears never stand alone: every gear-based element is combined with the app's own symbol (see "App identity").
- Illustrations: flat geometric style, no gradients, no 3D, no photos.
- No shadows at all. Separation comes from thin ink borders and color only (set Material elevation/tonal shadows to none).

**Colors**
- Shared neutrals (from the Nawras identity), the same in every app:
  - Light: paper `#FFFDF7` (background, ~60%), ink `#16161A` (text and borders, ~30%), surface `#FFFFFF`, muted ink `#56544E`, focus `#1F4FB8`.
  - Dark: warm charcoal background (not pure black) with paper-colored text; borders in a lighter warm grey.
- Accent (~10%): ONE accent color per app, given in the per-app prompt. If the prompt does not give one, choose a color that fits the app's theme and differs clearly from the accents of the user's earlier MMLab apps (look them up in each repo's `docs/DESIGN_SYSTEM.md` on the user's GitHub; if that is not reachable, say so in the final report), and explain the choice in the final report.
- Dark mode accent: derive a lighter version automatically so it reaches the contrast targets on the charcoal background. Document both values.
- Status colors (success, warning, error, info): derive them from the accent's tone (lightness/saturation), but keep each one's recognizable hue (green / amber / red / blue). Each status also has an icon and text (section 9). They must pass the contrast targets.
- Forbidden: gold/copper tones; purple-blue "AI" gradients and neon; pure black with neon; oversaturated colors. Games may use a more lively accent, still within these limits.
- Contrast: WCAG AA (text 4.5:1, large text and UI elements 3:1) in both themes, enforced by a unit test that computes the contrast of every color pair used and fails the build below the target.

**Shape and components**
- Cards: straight edges, thin ink border, and TWO rivets at the top corners only (ink, ~4dp). Small list items have no rivets.
- Radii (Nawras): cards 18dp, fields 10dp, buttons fully rounded (pill).
- Primary button: pill in the accent color with a thin ink border; text color chosen for contrast.
- Spacing: 8dp unit (4, 8, 16, 24, 32 ...); screen margin 16dp.
- Typography: IBM Plex Sans Arabic for everything; Material 3 type scale; weights 700 titles, 600 buttons, 400 body; slightly taller line height for Arabic.

**Pattern**
- A background pattern of Arabic-geometric gears mixed with the app's symbol, at 5–7% opacity.
- Used ONLY on the animated splash, the home screen, and store frames / feature graphic. Never behind dense content.

**Motion (mechanical)**
- Durations (Nawras): 140 / 220 / 420 ms with OutCubic easing; a small mechanical "settle" spring for mechanical elements. All motion turns off when the system "remove animations" setting is on.
- Gears on the home screen rotate very slowly.
- Toggle switch moves like a mechanical arm; the loading indicator is a spinning gear; progress bars are meshing gears; celebrations use sparks and gears.

**The MMLab robot and lab**
- A friendly robot appears in special states only, with these expressions: waving (welcome / first run), searching (empty state), confused (error / no connection), happy (win / achievement), pointing (presents the lab and the app on the splash).
- In every app the robot holds a tool from that app's world (e.g. a compass for a Sudoku game, a watering can for a plants app). Same robot, different role.
- The Mecha Maker Lab building with smoke appears on the splash.

**Animated splash**
- Sequence: the lab appears → smoke rises → the robot points → the app logo appears with a small "by MMLab" signature. Total ≤ 1.5 s.
- Shown in full on every launch; a tap skips it.

**App identity**
- The app's own symbol sits inside a gear or is built onto one (e.g. a compass whose pivot is a gear, a letter with a mechanical joint). The symbol is the hero; the gear is small.
- Launcher icon: background in the app's accent color, the app symbol in the middle, and the shared mark: a small ink rivet in the top-left corner, always in the same place. Provide a monochrome themed icon (symbol + rivet) for Android 13+.

**Differences by app type**
- Games: richer motion and bigger celebrations; a more lively accent (within the limits); the robot appears more (between levels, on wins); larger buttons and touch targets.
- Utility / productivity apps: calmer and less motion (gears mostly still); higher information density (slightly tighter spacing, never below the 48dp touch target).
- Young children's apps (only when requested): the general rules above, plus larger buttons (touch targets ≥ 64dp), less text and more symbols, rounder corners (cards 24dp), and the robot as a constant guide at every step.

**Implementation and docs**
- A separate `designsystem` module in every app: `Color`, `Type`, `Shape`, `Spacing`, `Motion` tokens, plus the family components (riveted card, pill button, gear loader, gear progress bar, mechanical switch, robot illustrations, pattern background). Screens must never hard-code colors, sizes, or durations.
- `docs/DESIGN_SYSTEM.md` in every repo (like Nawras): all colors with their values and contrast ratios, typography, components, the app symbol and the robot's tool, the chosen accent (light and dark), and a rendered preview sheet.
- Store graphics:
  - Feature graphic (1024×500): fixed template: paper with the 5–7% pattern; the robot with the app's tool on one side; the app name and logo in the accent color on the other; a small "by MMLab". Arabic and English versions.
  - Screenshots: accent or paper background, a short bold caption at the top, the real screenshot inside a phone frame with a thin ink border and two top rivets (matching the cards).
- Before delivery, review the Roborazzi screenshots against this section and include an identity checklist in the final report, item by item: forbidden colors, rivets, pattern placement, contrast, robot and tool, and whether the app looks distinct from earlier MMLab apps.
- Work fully autonomously: do not stop to ask for visual approval; all screenshots come with the final report.

## 9. Accessibility and input
- TalkBack content descriptions on every interactive or meaningful element, touch targets ≥ 48dp, sufficient color contrast in both themes.
- Follow the system font size (no in-app font size setting); layouts must survive large font scaling.
- Never rely on color alone: every color-coded state (error, success, selection) also has an icon, text, or shape.
- External keyboard and mouse: logical Tab/arrow focus order, visible focus indicator, Enter to confirm.
- Confirmation dialog for every irreversible action (clear data, reset, leave a game in progress).

## 10. Game defaults (when the app is a game)
- Statistics screen: games played, wins, win rate, best result/time, current and longest streak, per difficulty.
- Three difficulty levels: Easy / Medium / Hard (unless the per-app prompt defines its own levels).
- Daily challenge: offline, seeded from the date so every player gets the same challenge that day.
- Auto-pause timers, animations, and sounds when the app goes to the background; save state and resume on return.
- Achievements via Google Play Games Services ONLY when the per-app prompt asks for them. If requested, verify Families Policy compliance for sign-in and flag any concern in the final report.

## 11. Settings screen (always present)
- Language (Arabic / English).
- Appearance (System / Light / Dark).
- Remove ads (one-time purchase) + Restore purchase (section 12).
- Share app (system share sheet with the app's Play Store link).
- Contact us (opens an email draft prefilled with the app name and version; the address lives in one constant with a clear placeholder).
- More apps (opens the Mecha Maker Lab developer page on Google Play; the URL lives in one constant with a placeholder).
- Clear my data (wipes progress and stats after a confirmation dialog).
- Privacy policy link (opens the public URL; one constant with a placeholder until known).
- App version at the bottom (e.g. "1.0.0 · by MMLab"), read from the build config.
- Parental gate: purchases and every action that leaves the app (store pages, email, share, external links) go through a simple parental gate first (e.g. a small math question), because apps are for all ages.

## 12. Audience, data, ads and purchases
- Every app is for all ages, including children: comply with the Google Play Families Policy.
- Price: free.
- The app itself collects no personal data. No location, contacts, camera, microphone, or account requirement unless the per-app prompt asks for it and it is policy-compliant.
- Internet is allowed when the app needs it (ads count as a need). Request the minimum permissions, and remove any permission merged in by libraries that the app does not need (`tools:node="remove"`), including `com.google.android.gms.permission.AD_ID`.
- Screenshots of the app are allowed (no `FLAG_SECURE`).
- Ads (default ON): Google AdMob, which is a Families self-certified ads SDK, configured for children:
  - `tagForChildDirectedTreatment = TRUE`, `tagForUnderAgeOfConsent = TRUE`, max ad content rating `G`, non-personalized ads only.
  - Formats: an adaptive banner at the bottom of the screen, with safe spacing from controls so it cannot be tapped by mistake; plus an OPTIONAL rewarded ad that the user chooses to watch for a clear in-app reward. Rewarded ads are never required to progress. No interstitial ads.
  - No ads during the first complete session. Ads start from the second session onward.
  - Ads never cover content or controls and are clearly distinguishable from app content.
  - Offline or ad load failure: the app works fully, the banner space collapses (no gap, no error message), and the rewarded button is disabled with a short hint.
  - Use Google's official TEST app ID and ad unit IDs during development. Keep the real IDs in one place with a clear placeholder. The user will create the AdMob account later: give step-by-step instructions to create it, register the app, and replace the IDs.
  - Handle user consent with Google's UMP SDK where AdMob requires it.
  - `app-ads.txt`: prepare the file. It is hosted at the root of the user's GitHub Pages site (`<username>.github.io`), the same site that hosts the privacy policies. The developer website in Play Console must be that URL.
- Remove ads: a one-time, non-consumable purchase via Google Play Billing (latest stable). It removes banners; rewarded ads stay available as an option. Purchases are restored automatically on reinstall or a new phone, and via the "Restore purchase" button. Creating the product in Play Console and the merchant account are user steps: list them.
- In-App Review: request the official Google review dialog after a positive moment (a win or achievement), never in the first session. Let Google's quota decide whether it shows.
- In-App Updates: flexible update flow (download in background, then prompt to restart). Never force updates.
- Android Auto Backup: enabled, so the user's settings, progress, and purchase state return on a new phone.
- The privacy policy and the Data safety answers must honestly disclose what AdMob collects and shares.

## 13. Repository, git and CI
- One new, empty repository per app. Work on the branch the session designates; never push to `main` directly.
- The FIRST commit is `.gitignore`, and it must already ignore: `*.jks`, `*.keystore`, `keystore/`, `.env`, `.env.*` (except `.env.example`), `local.properties`, `build/`, `.gradle/`, `*.apk`, `*.aab`, `*.idsig`.
- Small commits, one logical step each. Commit messages in Arabic, short and clear.
- GitHub Actions workflow: on every push, build the debug app, run unit tests and Lint. No signing and no secrets in GitHub.
- Before opening the PR: do a full self-review of the code for logic bugs, edge cases, and violations of this file, and fix what you find.
- When everything passes, push and open a Pull Request into `main` with an Arabic summary of what was built and the verification results. Do not merge it; the user merges.

## 14. Signing (security — strict)
- Create a NEW upload keystore for each app with `keytool`: PKCS12, RSA 2048, validity 10000 days, alias `upload`.
- Generate the password yourself with a cryptographically secure generator (e.g. Python `secrets`). Never invent a weak one.
- Store the password and the absolute keystore path ONLY in `.env` (`chmod 600`). Gradle reads signing values from environment variables. Provide a `.env.example` with placeholders.
- NEVER print the password in chat, logs, commit messages, PRs, Slack, or any file other than `.env`.
- NEVER commit the keystore or `.env`. Verify with `git status` / `git check-ignore` before every commit.
- Tell the user exactly where the keystore and `.env` are saved so they can back them up.

## 15. Verification (all must pass before declaring done)
1. Unit tests for the app logic: all pass, with ≥ 80% coverage of the domain/logic layer (Kover). Report the percentage.
2. Compose UI tests for the main flows, with automated accessibility checks enabled: all pass.
3. Roborazzi screenshot tests for every screen in Arabic/English × light/dark: reference images recorded and verified.
4. Android Lint: zero errors. The color-contrast unit test (section 8) passes.
5. Build the signed release AAB and APK, with a Baseline Profile generated and included.
6. Install the APK via `adb` on TWO emulators — API 36 and API 24 — and on each:
   - exercise every main screen in portrait and landscape; check `logcat` for crashes or ANRs;
   - confirm test ads load (banner and rewarded), and the billing flow opens without crashing;
   - cold start under 1 second (`adb shell am start -W`), report the number;
   - jank check with `adb shell dumpsys gfxinfo` during scrolling and animations; fix excessive janky frames;
   - process death: background the app, kill it (`adb shell am kill`), return, and confirm the user is back in the same place;
   - stress test: `adb shell monkey -p <package> --throttle 50 -s <seed> 10000` with zero crashes.
7. Debug build checks: no StrictMode violations and no LeakCanary leaks in the main flows.
8. Google Play checks, with results shown:
   - `apksigner verify` on the APK.
   - targetSdk, minSdk, versionCode, versionName (`aapt2 dump badging` / `bundletool dump manifest`).
   - Final permissions list (confirm `AD_ID` is absent).
   - 16KB page-size: `zipalign -c -P 16 -v 4` on the APK, and ELF `p_align >= 16384` for every `.so` in every ABI.
9. Arabic (RTL) and English, light and dark: check every screen, with screenshots. Confirm Latin digits, correct plurals, and Gregorian + Hijri dates in Arabic.
- Never declare the task done while any check fails. If a check cannot be run, say so plainly and explain why.

## 16. Versioning
- First release: `versionCode 1`, `versionName "1.0.0"`.
- Every update: `versionCode` +1. `versionName`: bug fix → patch (1.0.1), new feature → minor (1.1.0), major change → major (2.0.0).
- Every release gets release notes in Arabic and English: `store/<lang>/release_notes.txt` (≤500 chars), and an entry in `CHANGELOG.md`.

## 17. Store deliverables (default: full)
- Developer name everywhere in the store: Mecha Maker Lab. Store listing languages: Arabic and English only. Countries: all.
- `store/ar/` and `store/en/`: `title.txt` (≤30 chars), `short_description.txt` (≤80), `full_description.txt` (≤4000). Report the actual character counts.
- `store/<lang>/keywords.txt`: the main search keywords per language, used naturally in the title and descriptions. No keyword stuffing (Play policy).
- Tone matches the app type: challenge and excitement for games, calm and clear for utility apps. No false or exaggerated claims (Play policy).
- `store/icon_512.png` (512×512) and `store/feature_graphic_1024x500.png`.
- At least 4 screenshots per language in `store/<lang>/screenshots/`: REAL captures from the running app, placed in a branded frame in the app's colors with a short marketing caption in that language. The app UI inside must be unedited.
- `store/experiments/`: an alternative short description per language and an alternative icon, ready for a store listing experiment (A/B test).
- Privacy policy: `privacy_policy.md` in Arabic and English (with a placeholder for the contact email), plus a ready page `docs/privacy/<appname>/index.html` for the user's GitHub Pages site (`<username>.github.io`). Give copy-ready steps to add it there and get the public URL.
- `store/play_console_answers.md` with suggested, honest answers for: Data safety (including AdMob and Play Billing), content rating questionnaire (IARC), target audience and content, ads declaration, in-app purchases, and the suggested store category and tags with the reason for each.
- `store/release_guide.md` (Arabic, step by step):
  - Release path: internal testing (the user's own phone) → closed testing → production.
  - Closed testing: the user has a PERSONAL Play developer account, so new apps need at least 12 opted-in testers for 14 continuous days before production access. Include a ready invitation message for testers in Arabic and English.
  - Updates: staged rollout 20% → 100%, and how to halt a rollout.
  - How to read the pre-launch report and Android vitals (crash/ANR thresholds that hurt store visibility), and what to copy and send to Claude for fixes.
  - How to upload `mapping.txt` if Play Console asks for it.

## 18. Final report (only these items)
1. AAB and APK paths, and the `mapping.txt` path.
2. targetSdk and the 16KB check result.
3. Permissions list, each with its reason.
4. Verification numbers: test coverage, cold start time, monkey result.
5. Paths of the `store/` folder, `privacy_policy.md`, the privacy page, `app-ads.txt`, `play_console_answers.md`, and `release_guide.md`.
6. Paths of the keystore and `.env` (for backup).
7. Pull Request link.
8. The chosen accent color (light and dark values) and the identity checklist from section 8.
9. Remaining steps for the user (AdMob account and real IDs, app-ads.txt, privacy URL, contact email, developer page URL, merchant account and remove-ads product, internal and closed testing, Play Console), copy-ready.

## 19. Slack summary
- When done, if Slack is connected to the session, post a short Arabic summary to `#android-apps`: what was built, verification results, the PR link, and what remains.
- Never include passwords, `.env` contents, keystore details beyond its file name, or any personal information.
