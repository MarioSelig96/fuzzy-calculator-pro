# Tambour Calculator – Reel Calculator (Fuzzy Calculator Pro)

*Also known as: Tambour Calculator · Reel Calculator · Reel build-up calculator · Schwarte Rechner · Tambour Rechner – live at [reelcalc.app](https://reelcalc.app).*

**English** · [Deutsch](README.de.md)

A calculator for the paper industry. At the winder it answers three questions:

1. **How much reel build-up do I need** for a given number of sets (rolls) of a given diameter, including waste and splices?
2. **How do I distribute an existing build-up** across the sets so that everything stays within the target tolerances and the last set ends up as close to target as possible?
3. **How do I best splice several partial reels (stubs) together**, with as few splices and as little waste as possible? That is the job of the *Splice Bot*.

Live version: **https://reelcalc.app**. The app interface is available in German and English (*Parameters → Language*).

The app is a single HTML file with no dependencies, no build step and no framework. It runs as an installable PWA and works offline after the first visit. All inputs stay in the device's `localStorage`.

---

## Contents

- [Features](#features)
- [Terms](#terms)
- [The calculation in brief](#the-calculation-in-brief)
- [Detailed calculations and strategy](docs/CALCULATIONS.md) ([Deutsch](docs/RECHENWEGE.md))
- [Self-hosting](#self-hosting)
- [Android app (APK)](#android-app-apk)
- [Project layout](#project-layout)
- [What is not in this repository](#what-is-not-in-this-repository)
- [License](#license)

---

## Features

| Area | What it does |
|---|---|
| **Sets** | Rows of *count × roll diameter*. For each row the app shows the build-up for that row alone and cumulated. |
| **Waste in the reel / Splice** | *From–to* ranges (measured from the spool) that are lost on the reel. They are added as ring areas. |
| **Required reel build-up** | Main result with reel diameter, "fits / too large" and a utilisation bar against the max. reel diameter. |
| **Change build-up** | Set a new build-up and get the set diameters back, either *proportional* or *balance* (all equal). Individual values can be fixed; the others compensate. The target limits always apply. |
| **Optimal setting** | Keeps the number of sets and brings the *last* set as close to target as possible. All values are rounded to a grid. |
| **Splice Bot** | Exact optimisation over all groupings of up to 12 partial reels. It shows the least waste for every sensible number of splices, plus the next-best groupings (number adjustable) (e.g. so a stub does not have to be moved to the other winder). It also suggests the change size for the next PM reel. Constraints ("A not with B", "A alone", "A runs first", winder per reel, max. splices) are taken into account exactly. |
| **Different diameters** | Several target diameters from one reel (up to 6, each with automatic min/max like the Splice Bot, optional fixed count). Tries all count combinations and shows the 3 options with the least waste, with exact diameters; one tap puts an option into the main calculator. |
| **Combination width calculator** | Roll widths (cm) with a count per row, max. rolls per combination (knives) (these rolls are always included, more are allowed if that saves waste – e.g. re-running reject rolls at a grade change), narrowest and maximum combination width: shows the 3 combinations with the least waste (maximum width − combination). If none fits, it shows how many cm the closest one is below or above. |
| **Running metres calculator** | From known sets (number, Ø, running metres), the running metres for other sets and diameters. For a defect (e.g. a hole) at a known running metre, it suggests the reel change size at which the defect lands within the tolerance range of a set – ideally in the middle – so the set is ended there instead of splicing. |
| **Core width allowance** | Width × per mille / 1000. |
| **Parameters** | Core Ø, spool Ø, correction factor, max. reel Ø, unit, language. Submenu **Design**: font size (4 steps), 13 colour designs (Slate Steel, Deep Ocean, Midnight, Aurora, Sunset, Daylight, Neon HUD, Glass, Control panel, Paper, Black & Gold, Brutal and Graphite – Daylight, Paper and Brutal are light), layout and "Add to home screen". |
| **Layout** | Every section (waste and splice separately) can be moved by the ⠿ handle at its top right (or with the arrow keys). Tap the handle to make a section half width (two side by side), compact (no hints) or collapsed – so e.g. the build-up result fits on screen without scrolling. Everything is saved on the device; *Design → Restore default order* resets it. |
| **What’s new** | Button in the header (✦) with all new features and updates in German and English; a red dot marks news you have not seen yet. |
| **Patterns (t)** | Second tab of the combination width calculator: split an order in tonnes per roll width with a minimum edge trim per side over several cutting patterns (as in the paper technologist exam). Shows the 3 solutions with the least edge waste, t and kg per width and the complete calculation. |
| **Set timer** | Wind a set virtually: speed, ramp-up/down and target Ø; running metres automatically from the running metres calculator. Shows percent, Ø, metres, time left and finish time, keeps running with the app closed; draggable mini display on the main page. |
| **History** | Every calculated result (build-up, Splice Bot, running metres, different diameters, combination width) is saved automatically – only locally on the device, the last 300. Filter by calculator, tap to load the inputs again. |

## Terms

| English | German (in the app) | Meaning |
|---|---|---|
| **Reel** (parent reel) | Tambour | Large reel from the paper machine (PM), wound on a reel spool. |
| **Spool Ø (K)** | Eisen-Ø | Diameter of the reel spool, i.e. the empty reel. |
| **Build-up (s)** | Schwarte | Radial thickness of the paper on the reel: `s = (reel Ø − spool Ø) / 2`. |
| **Set** | Stange | A finished set of rolls from the winder, wound on a core. |
| **Core (H)** | Hülse | Inner diameter of the set (paper core). |
| **Roll Ø (d)** | RoDu | Roll diameter of a set. |
| **Target (D)** | Soll | Desired set diameter. |
| **Waste** | Ausschuss | Unusable paper, e.g. the bottom layers next to the spool. |
| **Splice** | Klebestelle | Joint where two reels are spliced together. |
| **Partial reel / stub** | Abriss-Tambour / Stumpen | Partly unwound reel with remaining build-up. |
| **Splice limit** | Klebegrenze | Remaining build-up from which splicing is worth it. Below it, the remainder is waste. |
| **Winder** | Rollenschneider | Machine that cuts and winds the reel into sets. |
| **Correction factor (F)** | Korrekturfaktor | Empirical factor for the difference in winding hardness between reel and set. 1 = no difference. |

## The calculation in brief

The basic idea: **paper is conserved.** The cross-sectional area of the paper on the reel equals the sum of the cross-sectional areas of all sets. A ring with outer Ø *a* and inner Ø *i* has the area π/4 · (a² − i²). The factor π/4 cancels everywhere, so the app works directly with "diameter squared".

```
Paper            A = Σ  count · (roll Ø² − core²)
Net build-up     s₀ = (√(A + K²) − K) / 2 · F
Ring per waste/splice range (from–to, measured from the spool):
                 ring = (K + 2·to)² − (K + 2·from)²
Total build-up   s  = (√((K + 2·s₀)² + Σ ring) − K) / 2
Reel Ø              = K + 2·s
```

**Example:** core 15, spool 50, factor 1, 10 sets of 125, waste 0–3.

- A = 10 · (125² − 15²) = 154,000
- s₀ = (√(154,000 + 2,500) − 50) / 2 = **172.8**
- Reel Ø without waste = 395.6
- Ring 0–3 = 56² − 50² = 636
- s = (√(395.6² + 636) − 50) / 2 = **173.2**, i.e. reel Ø 396.4

The back-calculations (change build-up, optimal setting, Splice Bot) solve the same equation in the other direction. How exactly, where bisection and rounding come in, and how the Splice Bot finds its plans is described in **[docs/CALCULATIONS.md](docs/CALCULATIONS.md)**.

## Self-hosting

There is nothing to build. Any static web server can serve the files:

```bash
git clone https://github.com/MarioSelig96/tambour-calculator.git
cd tambour-calculator
python3 -m http.server 8000
# → http://localhost:8000
```

- Offline mode (service worker) needs `https://` or `localhost`.
- The **unit** is display only. You can calculate in any unit as long as all inputs use the same one. The app scales the fixed tolerances (e.g. "target −5 cm / +5 mm") according to the entered unit `mm`, `cm` or `m`. Without a unit it assumes cm.
- After changing the files, bump the cache name in `sw.js` (`fuzzycalc-vNN`) so installed apps fetch the update.

## Android app (APK)

### Download

The ready-made APK is attached to every [release](https://github.com/MarioSelig96/tambour-calculator/releases/latest) (`FuzzyCalculatorPro.apk`). Copy it to the phone, open it and allow "Install unknown apps" for the file manager or browser when asked. Android 7.0 or newer is required.

The APK contains the same `index.html` as the web version and runs completely offline. It needs no internet permission.

### Build it yourself

The APK is built **without Gradle and without Android Studio**, only with the command-line tools of the Android SDK. The script is [`android/build.sh`](android/build.sh).

**Requirements** (Linux or macOS; on Windows use WSL):

| What | Version |
|---|---|
| JDK | 17 or newer (`javac`, `jar`, `keytool` in the `PATH`) |
| Android SDK build-tools | 35.0.1 |
| Android SDK platform | android-35 |

Install the SDK parts with the [command-line tools](https://developer.android.com/studio#command-line-tools-only):

```bash
# example for Ubuntu/Debian
sudo apt install openjdk-17-jdk-headless unzip
mkdir -p ~/Android/Sdk/cmdline-tools && cd ~/Android/Sdk/cmdline-tools
# download "Command line tools only" from developer.android.com, then:
unzip ~/Downloads/commandlinetools-linux-*.zip && mv cmdline-tools latest
yes | ~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager --licenses
~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager "build-tools;35.0.1" "platforms;android-35"
```

**Build:**

```bash
git clone https://github.com/MarioSelig96/tambour-calculator.git
cd tambour-calculator
export ANDROID_HOME=~/Android/Sdk          # only if the SDK is somewhere else than ~/Android/Sdk
VERSION_CODE=1 VERSION_NAME=1.0 android/build.sh
# → FuzzyCalculatorPro.apk in the repository folder
```

What the script does: it copies `index.html` and the images into the APK assets, compiles the resources (`aapt2`), compiles the small WebView wrapper (`android/src/…/MainActivity.java`, with `javac` + `d8`), aligns the APK (`zipalign`) and signs it (`apksigner`).

**Signing:** On the first run the script creates its own keystore `android/tambourcalc.keystore` (password `selfbuild`, or set your own with `KS_PASS=…`). Keep this file: every later update must be signed with the same key. Because your key differs from the one of the official release, Android will not install your build *over* the official app (and the other way round). Uninstall the other version first, which deletes the saved inputs on the phone. You can also put `KS`, `KS_ALIAS` and `KS_PASS` into `android/keystore.env`; that file and every `*.keystore` are ignored by git.

## Project layout

```
index.html            Complete app: HTML, CSS and JavaScript in one file
sw.js                 Service worker: network first, cache fallback (works offline)
manifest.json         PWA manifest (name, icons, colours)
*.png / *.jpg         Icons and button graphics
docs/CALCULATIONS.md  Detailed derivation of all calculations (English)
docs/RECHENWEGE.md    The same in German
android/              Android wrapper (WebView): manifest, MainActivity.java, icons, build.sh
```

The most important functions in `index.html`:

| Function | Purpose |
|---|---|
| `schwarte(A, K, F)` | Paper area → net build-up |
| `paperFor(c, s)` | Inverse: build-up (incl. waste/splices) → paper area |
| `update()` | Main calculator |
| `scCalc()`, `distribute()`, `editRow()` | Change build-up (proportional / balance / fixed rows) |
| `optCalc()` | Optimal setting (last set on target) |
| `abCalc()` | Splice Bot (k-best DP over subsets, alternatives, PM change sizes) |
| `dmCalc()` | Different diameters (search over count combinations, least waste) |
| `kbCalc()` | Combination width calculator (roll widths between narrowest and maximum width, least waste) |
| `kfCalc()` | Patterns in tonnes (textbook rule, least edge waste) |
| `stProfile()` | Set timer (trapezoid/triangle profile with ramps) |
| `histRecord()`, `histRender()` | History (local only, `localStorage` key `fuzzypro-history`) |
| `schwForPaper(c, P, L)` | Paper area → build-up on a reel with loss ring L |
| `L(de, en)`, `I18N` | Language: texts with numbers via `L()`, fixed texts via the `I18N` table |

## Privacy

Legal notice and privacy policy of the website: [reelcalc.app/en/legal-notice](https://reelcalc.app/en/legal-notice/) · [reelcalc.app/en/privacy](https://reelcalc.app/en/privacy/) (with a contact form).

The app contains no tracking, no analytics and no cookies. All calculations run on the device; inputs and history stay in the browser's or app's storage (localStorage). The app sends no data to a server. The former optional Claude assistant (AI) in the Splice Bot was removed in version 3.43; constraints are entered by hand since then.

## License

[MIT](LICENSE): free to use, modify and share, including commercially. The only condition is that the license notice is kept. No warranty: the results are calculation aids and do not replace checks at the machine.
