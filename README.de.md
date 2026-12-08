# Tambour Calculator – Schwarte Rechner (Fuzzy Calculator Pro)

*Auch bekannt als: Tambour Rechner · Schwarte Rechner · Tambour Calculator · Reel Calculator – online unter [reelcalc.app](https://reelcalc.app).*

[English](README.md) · **Deutsch**

Ein Rechner für die Papierindustrie. Er beantwortet am Rollenschneider drei Fragen:

1. **Wie viel Tambourschwarte brauche ich** für eine bestimmte Anzahl Stangen (Rollen) mit einem bestimmten Durchmesser, inklusive Ausschuss und Klebestellen?
2. **Wie verteile ich eine vorhandene Schwarte** so auf die Stangen, dass alles innerhalb der Soll-Toleranzen bleibt und die letzte Stange möglichst genau auf Soll kommt?
3. **Wie klebe ich mehrere Abriss-Tamboure (Stumpen) am besten zusammen**, mit möglichst wenig Klebestellen und möglichst wenig Ausschuss? Das macht der *Klebestellen-Bot*.

Live-Version: **https://reelcalc.app**. Die Oberfläche gibt es auf Deutsch und Englisch (*Parameter → Sprache*).

Die App ist eine einzelne HTML-Datei ohne Abhängigkeiten, ohne Build-Schritt und ohne Framework. Sie läuft als installierbare PWA und funktioniert nach dem ersten Öffnen auch offline. Alle Eingaben bleiben im `localStorage` des Geräts.

---

## Inhalt

- [Funktionen](#funktionen)
- [Begriffe](#begriffe)
- [Kurzfassung der Rechnung](#kurzfassung-der-rechnung)
- [Ausführliche Rechenwege und Strategie](docs/RECHENWEGE.md) ([English](docs/CALCULATIONS.md))
- [Selbst betreiben](#selbst-betreiben)
- [Android-App (APK)](#android-app-apk)
- [Projektaufbau](#projektaufbau)
- [Was nicht in diesem Repository ist](#was-nicht-in-diesem-repository-ist)
- [Lizenz](#lizenz)

---

## Funktionen

| Bereich | Was er macht |
|---|---|
| **Stangen** | Zeilen aus *Anzahl × Rollendurchmesser*. Je Zeile zeigt die App die Schwarte einzeln und kumuliert. |
| **Ausschuss im Tambour / Klebestelle** | Bereiche *von–bis* (gemessen vom Eisen aus), die auf dem Tambour verloren gehen. Sie werden als Ringfläche aufgeschlagen. |
| **Benötigte Tambourschwarte** | Großes Ergebnis mit Tambourdurchmesser, „passt / zu groß“ und Auslastungsbalken gegen den max. Tambourdurchmesser. |
| **Schwarte ändern** | Gibt eine neue Schwarte vor und rechnet die Stangendurchmesser zurück, entweder *proportional* oder *Balance* (alle gleich groß). Einzelne Werte lassen sich festsetzen, die anderen gleichen aus. Die Soll-Grenzen gelten dabei immer. |
| **Optimal-Einstellung** | Bei gleicher Stangenanzahl kommt die *letzte* Stange so nah wie möglich an das Soll. Alle Werte werden auf ein Raster gerundet. |
| **Klebestellen-Bot** | Exakte Optimierung über alle Gruppierungen von bis zu 12 Abriss-Tambouren. Er zeigt für jede sinnvolle Anzahl Klebestellen den geringsten Ausschuss, dazu die nächstbesten Aufteilungen (Anzahl einstellbar) (z. B. um einen Stumpen nicht zur anderen Maschine fahren zu müssen), und schlägt die Wechselgröße für den nächsten PM-Tambour vor. Einschränkungen („A nicht mit B“, „A allein“, „A läuft zuerst“, Rollenschneider je Tambour, max. Klebestellen) werden exakt berücksichtigt. |
| **Verschiedene Durchmesser** | Mehrere Soll-Ø aus einem Tambour (bis zu 6, je mit automatischem Min/Max wie beim Klebestellen-Bot, optional feste Anzahl). Probiert alle Anzahl-Kombinationen durch und zeigt die 3 Möglichkeiten mit dem geringsten Ausschuss samt genauen Durchmessern. Eine Möglichkeit lässt sich mit einem Tipp in den Hauptrechner übernehmen. |
| **Kombibreite-Rechner** | Rollenbreiten (cm) mit Anzahl je Zeile, max. Rollen pro Kombi (Messer) (diese Rollen kommen auf jeden Fall in die Kombi, mehr sind erlaubt, wenn es Ausschuss spart – z. B. Ausschussrollen nachfahren beim Sortenwechsel), schmalste und maximale Kombibreite: zeigt die 3 Kombis mit dem wenigsten Ausschuss (maximale Kombibreite − Kombi). Passt keine, zeigt er, wie viele cm die nächste darunter bzw. darüber liegt. |
| **Laufmeter-Rechner** | Aus bekannten Stangen (Anzahl, Ø, Laufmeter) die Laufmeter für andere Stangen und Durchmesser. Für eine Fehlerstelle (z. B. Loch) bei bekanntem Laufmeter schlägt er die Wechselgröße des Tambours vor, bei der der Fehler im Toleranzbereich einer Stange landet – möglichst in der Mitte –, sodass die Stange dort beendet wird statt zu kleben. |
| **Zugabe Hülsenbreite** | Breite × Promille / 1000. |
| **Parameter** | Hülsen-Ø, Eisen-Ø, Korrekturfaktor, max. Tambour-Ø, Einheit, Sprache. Untermenü **Design**: Schriftgröße (4 Stufen), 13 Farbdesigns (Slate Steel, Deep Ocean, Midnight, Aurora, Sunset, Daylight, Neon HUD, Glass, Steuerpult, Papier, Black & Gold, Brutal und Graphite – hell sind Daylight, Papier und Brutal), Anordnung und „Zum Startbildschirm hinzufügen“. |
| **Anordnung** | Jeden Bereich (Ausschuss und Klebestelle einzeln) am Griff ⠿ oben rechts verschieben (oder mit den Pfeiltasten). Griff antippen: Bereich halb breit (zwei nebeneinander), kompakt (ohne Hinweise) oder eingeklappt – so passt z. B. das Ergebnis der Schwarte ohne Scrollen auf den Bildschirm. Alles bleibt auf dem Gerät gespeichert; *Design → Standard-Reihenfolge wiederherstellen* setzt es zurück. |
| **Neuigkeiten** | Knopf in der Kopfzeile (✦) mit allen neuen Funktionen und Updates auf Deutsch und Englisch; ein roter Punkt zeigt ungelesene Neuigkeiten. |
| **Formatstellungen (t)** | Zweiter Tab im Kombibreite-Rechner: Auftrag in Tonnen je Rollenbreite mit Mindest-Randbändel je Seite auf mehrere Formatstellungen aufteilen (wie in der Papiermacher-Prüfung). Zeigt die 3 Lösungen mit dem wenigsten Randabfall, t und kg je Breite und den kompletten Rechenweg. |
| **Stangen-Timer** | Stange virtuell mitwickeln: Geschwindigkeit, Hoch-/Abrampe und Soll-Ø; Laufmeter automatisch aus dem Laufmeter-Rechner. Zeigt Prozent, Ø, Meter, Restzeit und Fertig-Uhrzeit, läuft auch bei geschlossener App weiter; verschiebbare Mini-Anzeige auf der Startseite. |
| **History** | Jedes errechnete Ergebnis (Schwarte, Klebestellen-Bot, Laufmeter, verschiedene Durchmesser, Kombibreite) wird automatisch gespeichert – nur lokal auf dem Gerät, die letzten 300. Filter je Rechner, antippen lädt die Eingaben wieder. |

## Begriffe

| Begriff | Bedeutung |
|---|---|
| **Tambour** | Große Mutterrolle von der Papiermaschine (PM), aufgewickelt auf ein Eisen (Tambourwelle). |
| **Eisen-Ø (K)** | Durchmesser der Tambourwelle, also der leere Tambour. |
| **Schwarte (s)** | Papierdicke auf dem Tambour, radial gemessen: `s = (Tambour-Ø − Eisen-Ø) / 2`. |
| **Stange** | Fertige Rolle nach dem Rollenschneider, gewickelt auf eine Hülse. |
| **Hülse (H)** | Innendurchmesser der Stange (Papphülse). |
| **RoDu (d)** | Rollendurchmesser einer Stange. |
| **Soll (D)** | Gewünschter Stangendurchmesser. |
| **Ausschuss** | Papier, das nicht verwertbar ist, z. B. die untersten Lagen am Eisen. |
| **Klebestelle** | Übergang, an dem zwei Tamboure aneinandergeklebt werden. |
| **Abriss-Tambour / Stumpen** | Teilweise abgewickelter Tambour mit Restschwarte. |
| **Klebegrenze** | Restschwarte, ab der sich das Ankleben lohnt. Darunter ist der Rest Ausschuss. |
| **Korrekturfaktor (F)** | Empirischer Faktor für den Unterschied zwischen Wickelhärte am Tambour und an der Stange. 1 = kein Unterschied. |

## Kurzfassung der Rechnung

Die Grundidee: **Papier bleibt erhalten.** Die Querschnittsfläche des Papiers auf dem Tambour ist gleich der Summe der Querschnittsflächen aller Stangen. Ein Kreisring mit Außen-Ø *a* und Innen-Ø *i* hat die Fläche π/4 · (a² − i²). Der Faktor π/4 kürzt sich überall heraus. Deshalb rechnet die App direkt mit „Durchmesser zum Quadrat“.

```
Papier        A = Σ  Anzahl · (RoDu² − Hülse²)
Netto-Schwarte  s₀ = (√(A + K²) − K) / 2 · F
Ring je Ausschuss/Klebestelle (von–bis, ab Eisen gemessen):
                ring = (K + 2·bis)² − (K + 2·von)²
Gesamt-Schwarte s  = (√((K + 2·s₀)² + Σ ring) − K) / 2
Tambour-Ø         = K + 2·s
```

**Beispiel:** Hülse 15, Eisen 50, Faktor 1, 10 Stangen à 125, Ausschuss 0–3.

- A = 10 · (125² − 15²) = 154 000
- s₀ = (√(154 000 + 2 500) − 50) / 2 = **172,8**
- Tambour-Ø ohne Ausschuss = 395,6
- Ring 0–3 = 56² − 50² = 636
- s = (√(395,6² + 636) − 50) / 2 = **173,2**, also Tambour-Ø 396,4

Die Rückrechnungen (Schwarte ändern, Optimal-Einstellung, Klebestellen-Bot) lösen dieselbe Gleichung in die andere Richtung. Wie das genau geht, wo Bisektion und Rundung ins Spiel kommen und wie der Klebestellen-Bot seine Pläne findet, steht in **[docs/RECHENWEGE.md](docs/RECHENWEGE.md)**.

## Selbst betreiben

Es gibt nichts zu bauen. Die Dateien lassen sich von jedem statischen Webserver ausliefern:

```bash
git clone https://github.com/MarioSelig96/tambour-calculator.git
cd tambour-calculator
python3 -m http.server 8000
# → http://localhost:8000
```

- Für den Offline-Betrieb (Service Worker) braucht es `https://` oder `localhost`.
- Die **Einheit** ist nur eine Anzeige. Rechnen kann man in jeder Einheit, solange alle Eingaben dieselbe benutzen. Die festen Toleranzen (z. B. „Soll −5 cm / +5 mm“) skaliert die App nach der eingetragenen Einheit `mm`, `cm` oder `m`. Ohne Einheit nimmt sie cm an.
- Nach einer Änderung an den Dateien den Cache-Namen in `sw.js` hochzählen (`fuzzycalc-vNN`), damit installierte Apps das Update holen.

## Android-App (APK)

### Herunterladen

Die fertige APK hängt an jedem [Release](https://github.com/MarioSelig96/tambour-calculator/releases/latest) (`FuzzyCalculatorPro.apk`). Aufs Handy kopieren, öffnen und, falls gefragt, „Unbekannte Apps installieren“ für den Dateimanager oder Browser erlauben. Nötig ist Android 7.0 oder neuer.

Die APK enthält dieselbe `index.html` wie die Web-Version und läuft komplett offline. Sie braucht keine Internet-Berechtigung.

### Selbst kompilieren

Die APK wird **ohne Gradle und ohne Android Studio** gebaut, nur mit den Kommandozeilen-Werkzeugen des Android-SDK. Das Skript ist [`android/build.sh`](android/build.sh).

**Voraussetzungen** (Linux oder macOS; unter Windows WSL benutzen):

| Was | Version |
|---|---|
| JDK | 17 oder neuer (`javac`, `jar`, `keytool` im `PATH`) |
| Android-SDK build-tools | 35.0.1 |
| Android-SDK platform | android-35 |

Die SDK-Teile mit den [Command-line tools](https://developer.android.com/studio#command-line-tools-only) installieren:

```bash
# Beispiel für Ubuntu/Debian
sudo apt install openjdk-17-jdk-headless unzip
mkdir -p ~/Android/Sdk/cmdline-tools && cd ~/Android/Sdk/cmdline-tools
# "Command line tools only" von developer.android.com herunterladen, dann:
unzip ~/Downloads/commandlinetools-linux-*.zip && mv cmdline-tools latest
yes | ~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager --licenses
~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager "build-tools;35.0.1" "platforms;android-35"
```

**Bauen:**

```bash
git clone https://github.com/MarioSelig96/tambour-calculator.git
cd tambour-calculator
export ANDROID_HOME=~/Android/Sdk          # nur nötig, wenn das SDK nicht unter ~/Android/Sdk liegt
VERSION_CODE=1 VERSION_NAME=1.0 android/build.sh
# → FuzzyCalculatorPro.apk im Repository-Ordner
```

Was das Skript macht: Es kopiert `index.html` und die Bilder in die APK-Assets, kompiliert die Ressourcen (`aapt2`), kompiliert die kleine WebView-Hülle (`android/src/…/MainActivity.java`, mit `javac` + `d8`), richtet die APK aus (`zipalign`) und signiert sie (`apksigner`).

**Signatur:** Beim ersten Lauf legt das Skript einen eigenen Keystore `android/tambourcalc.keystore` an (Passwort `selfbuild`, oder ein eigenes mit `KS_PASS=…`). Diese Datei aufheben: Jedes spätere Update muss mit demselben Schlüssel signiert sein. Weil sich dein Schlüssel von dem des offiziellen Releases unterscheidet, installiert Android deine Version nicht *über* die offizielle App (und umgekehrt). Vorher die andere Version deinstallieren – dabei gehen die gespeicherten Eingaben auf dem Handy verloren. `KS`, `KS_ALIAS` und `KS_PASS` können auch in `android/keystore.env` stehen; diese Datei und alle `*.keystore` ignoriert git.

## Projektaufbau

```
index.html        Komplette App: HTML, CSS und JavaScript in einer Datei
sw.js             Service Worker: Netz zuerst, sonst Cache (offline-fähig)
manifest.json     PWA-Manifest (Name, Icons, Farben)
*.png / *.jpg     Icons und Button-Grafiken
docs/RECHENWEGE.md    Ausführliche Herleitung aller Rechnungen (Deutsch)
docs/CALCULATIONS.md  Dasselbe auf Englisch
android/          Android-Hülle (WebView): Manifest, MainActivity.java, Icons, build.sh
```

Die wichtigsten Funktionen in `index.html`:

| Funktion | Aufgabe |
|---|---|
| `schwarte(A, K, F)` | Papierfläche → Netto-Schwarte |
| `paperFor(c, s)` | Umkehrung: Schwarte (inkl. Ausschuss/Klebestellen) → Papierfläche |
| `update()` | Hauptrechner |
| `scCalc()`, `distribute()`, `editRow()` | Schwarte ändern (proportional / Balance / festgesetzte Zeilen) |
| `optCalc()` | Optimal-Einstellung (letzte Stange auf Soll) |
| `abCalc()` | Klebestellen-Bot (k-best-DP über Teilmengen, Alternativen, PM-Wechselgrößen) |
| `dmCalc()` | Verschiedene Durchmesser (Suche über Anzahl-Kombinationen, geringster Ausschuss) |
| `kbCalc()` | Kombibreite-Rechner (Rollenbreiten zwischen schmalster und maximaler Kombibreite, geringster Ausschuss) |
| `kfCalc()` | Formatstellungen in Tonnen (Lehrbuch-Regel, geringster Randabfall) |
| `stProfile()` | Stangen-Timer (Trapez-/Dreiecksprofil mit Rampen) |
| `histRecord()`, `histRender()` | History (nur lokal, `localStorage`-Schlüssel `fuzzypro-history`) |
| `schwForPaper(c, P, L)` | Papierfläche → Schwarte auf einem Tambour mit Verlustring L |
| `L(de, en)`, `I18N` | Sprache: Texte mit Zahlen über `L()`, feste Texte über die Tabelle `I18N` |

## Datenschutz

Impressum und Datenschutzerklärung der Website: [reelcalc.app/impressum](https://reelcalc.app/impressum/) · [reelcalc.app/datenschutz](https://reelcalc.app/datenschutz/) (dort gibt es auch ein Kontaktformular).

Die App enthält kein Tracking, keine Analyse und keine Cookies. Gerechnet wird ausschließlich auf dem Gerät, Eingaben und History bleiben im Speicher des Browsers bzw. der App (localStorage). Die App sendet keine Daten an einen Server. Die frühere optionale Claude-Hilfe (KI) im Klebestellen-Bot wurde mit Version 3.43 entfernt; Einschränkungen werden seitdem von Hand eingetragen.

## Lizenz

[MIT](LICENSE): frei nutzbar, veränderbar und weitergebbar, auch kommerziell. Bedingung ist nur, dass der Lizenzhinweis erhalten bleibt. Ohne Gewähr: Die Ergebnisse sind Rechenhilfen und ersetzen nicht die Kontrolle an der Maschine.
