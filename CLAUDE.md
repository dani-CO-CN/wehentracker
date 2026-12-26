# CLAUDE.md

Hinweise für Claude zur Arbeit an diesem Projekt.

## Projekt

Wehentracker: eine einfache Webseite, die wie eine Stoppuhr Wehen und Pausen erfasst und den aktuellen Trend zeigt. Kein Server, kein Login. Es gibt sie als Webseite und als Android-App (`android/`), die dieselbe `index.html` anzeigt.

## Regeln

- Sprache: Deutsch unter `/`, Englisch unter `/en/`. Die Sprache ergibt sich aus `<html lang>`. Der Umschalter „DE | EN“ (ISO-Kürzel) besteht aus echten Links zwischen beiden URLs; nur außerhalb von github.io (z. B. Vorschau) schaltet er im Dokument um.
- Alle Texte stehen im Wörterbuch `T` (`de` und `en`) im Script; statische Elemente tragen `data-t="schlüssel"`. Neue Texte immer in beiden Sprachen anlegen, nie fest ins HTML oder JS schreiben.
- Issues, Pull Requests und Commit-Nachrichten auf **Englisch** schreiben.
- Es gilt **mobile first**: zuerst für schmale Handys (ab 320 px) gestalten, dann für größere Bildschirme.
- Am Handy nichts nebeneinander quetschen. Lieber untereinander stapeln.
- Aufbau immer in einer Spalte, auch am Desktop (max. 680 px breit): oben der Tracker als eigener Abschnitt, darunter der Trend, dann das Protokoll.
- **Keine Warnungen oder Alarme.** Der Trend wird neutral beschrieben („Wehen werden länger“, „Abstände werden kürzer“, „bleiben etwa gleich“).
- Einfach halten: alles in einer Datei `index.html` (HTML, CSS, JS inline), keine Abhängigkeiten.
- **Nichts Externes laden:** keine Google Fonts, keine CDNs, kein Tracking, nichts, was Cookies setzt oder braucht. Schrift ist die Systemschrift (`system-ui`). Gespeichert wird nur im `localStorage` (in der App: im App-Speicher).

## Daten

- Gespeichert im `localStorage` unter `wehentracker.v1`: ein Array von `{s, e}` (Start und Ende in Millisekunden, `e` ist `null`, solange eine Wehe läuft).
- Zeiten immer als absolute Zeitstempel speichern und Anzeigen als „jetzt minus Beginn“ berechnen, nie per Intervall hochzählen. So stimmt die Zeit auch, wenn das Handy die Seite in den Hintergrund schickt, sperrt oder neu lädt. Jede Aktion sofort speichern; bei `visibilitychange`, `pageshow`, `focus` und `storage` den Stand neu laden und zeichnen.
- Schlüssel und Format beibehalten oder alte Daten beim Laden umwandeln, damit gespeicherte Protokolle nicht verloren gehen.

## Android-App

- `android/` ist eine kleine Java-Hülle ohne Bibliotheken: WebView mit der mitgelieferten `index.html`, dazu Speicher (`LogStore`), stille Benachrichtigung (`TimerNotification`) und Widget für Start- und Sperrbildschirm (`WidgetProvider`). `index.html` wird beim Bauen kopiert, nie eine zweite Fassung pflegen.
- Die Seite erkennt die App an `window.AndroidApp` (`APP`). Neue Funktionen der Brücke `Bridge` in `MainActivity` immer so aufrufen, dass die Webseite ohne sie weiterläuft.
- Texte, die in der App anders lauten („Browser“, „ohne App“), stehen in `TAPP`; Texte für Benachrichtigung und Widget in `res/values` (Englisch) und `res/values-de` (Deutsch).
- **Keine Internet-Berechtigung** und keine unfreien Bibliotheken, sonst nimmt F-Droid die App nicht oder die Zusage zum Datenschutz stimmt nicht mehr.
- `applicationId` (`io.github.dani_co_cn.wehentracker`) nie ändern. Neue Versionen: siehe `docs/fdroid.md`.
- Bauen: `cd android && ./gradlew lint assembleDebug` (braucht das Android-SDK).

## Begriffe und Berechnung

- **Dauer:** Ende minus Beginn einer Wehe.
- **Pause:** Ende der vorigen Wehe bis Beginn der nächsten.
- **Abstand:** Beginn zu Beginn.
- **Trend:** Durchschnitt der letzten 3 Wehen gegen die 3 davor (bei wenigen Wehen entsprechend weniger). Unter ±10 % gilt als „etwa gleich“.
- **Überblick:** Werte der letzten 60 Minuten.

## Deployment

- GitHub Pages über `.github/workflows/pages.yml`: jeder Push auf `main` veröffentlicht die Seite.
- Der Workflow ruft `python3 build.py` auf (nur Standardbibliothek). Es baut `_site/` mit `index.html` (Deutsch) und `en/index.html` (Englisch: Head, Canonical, JSON-LD und statische `data-t`-Texte aus `T.en`) und kopiert `icon.svg`, `apple-touch-icon.png`, `og.png`, `robots.txt`, `sitemap.xml`.
- Neue Seitendateien in `ASSETS` in `build.py` eintragen. Die Google-Search-Console-Datei `google*.html` wird automatisch mitkopiert; nicht löschen, sonst verliert die Search Console die Bestätigung. `index.html` ist die einzige Quelle; `en/` nie von Hand pflegen.
- Lokal testen: `python3 build.py` und `_site/` ansehen (`_site/` steht in `.gitignore`).

## Suchmaschinen (SEO)

- `<head>` enthält Titel, Beschreibung, Canonical-URL, hreflang (de, en, x-default), Open-Graph-Tags und JSON-LD (WebApplication + FAQPage). Die englischen Gegenstücke stehen in `build.py` (`EN_TITLE`, `EN_DESC`, `en_jsonld`). Bei inhaltlichen Änderungen Beschreibung, FAQ-Abschnitt „Über den Wehentracker“ und JSON-LD synchron halten.
- Infotext und FAQ stehen auf Deutsch im HTML (für Suchmaschinen) und in beiden Sprachen im Wörterbuch.
- `lastmod` in `sitemap.xml` bei größeren Änderungen aktualisieren.
- Keine medizinischen Ratschläge oder Warnungen, auch nicht in der FAQ.

## Prüfen

Nach Layout-Änderungen die Seite mit Beispieldaten in 320 px, 375 px und Desktop-Breite ansehen und darauf achten, dass nichts horizontal überläuft.
