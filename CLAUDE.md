# CLAUDE.md

Hinweise für Claude zur Arbeit an diesem Projekt.

## Projekt

Wehentracker: eine einfache Webseite, die wie eine Stoppuhr Wehen und Pausen erfasst und den aktuellen Trend zeigt. Nur im Browser, kein Server, kein Login, keine Build-Tools.

## Regeln

- Sprache: Deutsch ist Standard, Englisch ist als Übersetzung umschaltbar (Umschalter „DE | EN“ mit ISO-Kürzeln oben rechts, Wahl in `localStorage` unter `wehentracker.lang`).
- Alle Texte stehen im Wörterbuch `T` (`de` und `en`) im Script; statische Elemente tragen `data-t="schlüssel"`. Neue Texte immer in beiden Sprachen anlegen, nie fest ins HTML oder JS schreiben.
- Es ist eine Webseite, keine Smartphone-App. Trotzdem gilt **mobile first**: zuerst für schmale Handys (ab 320 px) gestalten, dann für größere Bildschirme.
- Am Handy nichts nebeneinander quetschen. Lieber untereinander stapeln.
- Aufbau immer in einer Spalte, auch am Desktop (max. 680 px breit): oben der Tracker als eigener Abschnitt, darunter der Trend, dann das Protokoll.
- **Keine Warnungen oder Alarme.** Der Trend wird neutral beschrieben („Wehen werden länger“, „Abstände werden kürzer“, „bleiben etwa gleich“).
- Einfach halten: alles in einer Datei `index.html` (HTML, CSS, JS inline), keine Abhängigkeiten.
- **Nichts Externes laden:** keine Google Fonts, keine CDNs, kein Tracking, nichts, was Cookies setzt oder braucht. Schrift ist die Systemschrift (`system-ui`). Gespeichert wird nur im `localStorage`.

## Daten

- Gespeichert im `localStorage` unter `wehentracker.v1`: ein Array von `{s, e}` (Start und Ende in Millisekunden, `e` ist `null`, solange eine Wehe läuft).
- Schlüssel und Format beibehalten oder alte Daten beim Laden umwandeln, damit gespeicherte Protokolle nicht verloren gehen.

## Begriffe und Berechnung

- **Dauer:** Ende minus Beginn einer Wehe.
- **Pause:** Ende der vorigen Wehe bis Beginn der nächsten.
- **Abstand:** Beginn zu Beginn.
- **Trend:** Durchschnitt der letzten 3 Wehen gegen die 3 davor (bei wenigen Wehen entsprechend weniger). Unter ±10 % gilt als „etwa gleich“.
- **Überblick:** Werte der letzten 60 Minuten.

## Deployment

- GitHub Pages über `.github/workflows/pages.yml`: jeder Push auf `main` veröffentlicht die Seite. Veröffentlicht werden nur die Seitendateien: `index.html`, `icon.svg`, `apple-touch-icon.png`, `og.png`, `robots.txt`, `sitemap.xml` (README, CLAUDE.md und `.github` nicht).
- Kommen weitere Dateien für die Seite dazu (z. B. Icons), müssen sie im Workflow in `_site/` kopiert werden.

## Suchmaschinen (SEO)

- `<head>` enthält Titel, Beschreibung, Canonical-URL, Open-Graph-Tags und JSON-LD (WebApplication + FAQPage). Bei inhaltlichen Änderungen Beschreibung, FAQ-Abschnitt „Über den Wehentracker“ und JSON-LD synchron halten.
- Infotext und FAQ stehen auf Deutsch im HTML (für Suchmaschinen) und in beiden Sprachen im Wörterbuch.
- `lastmod` in `sitemap.xml` bei größeren Änderungen aktualisieren.
- Keine medizinischen Ratschläge oder Warnungen, auch nicht in der FAQ.

## Prüfen

Nach Layout-Änderungen die Seite mit Beispieldaten in 320 px, 375 px und Desktop-Breite ansehen und darauf achten, dass nichts horizontal überläuft.
