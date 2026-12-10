# CLAUDE.md

Hinweise für Claude zur Arbeit an diesem Projekt.

## Projekt

Wehentracker: eine einfache Webseite, die wie eine Stoppuhr Wehen und Pausen erfasst und den aktuellen Trend zeigt. Nur im Browser, kein Server, kein Login, keine Build-Tools.

## Regeln

- Sprache der Oberfläche: Deutsch (Standard) und Englisch, umschaltbar über den Knopf oben rechts. Alle Texte stehen im Wörterbuch `L` im Script (`de` und `en`); neue Texte immer in beiden Sprachen eintragen, nie direkt ins HTML oder JS schreiben. Projekttexte (README, Kommentare, CLAUDE.md) bleiben Deutsch.
- Es ist eine Webseite, keine Smartphone-App. Trotzdem gilt **mobile first**: zuerst für schmale Handys (ab 320 px) gestalten, dann für größere Bildschirme.
- Am Handy nichts nebeneinander quetschen. Lieber untereinander stapeln.
- Aufbau immer in einer Spalte, auch am Desktop (max. 680 px breit): oben der Tracker als eigener Abschnitt, darunter der Trend, dann das Protokoll.
- **Keine Warnungen oder Alarme.** Der Trend wird neutral beschrieben („Wehen werden länger“, „Abstände werden kürzer“, „bleiben etwa gleich“).
- Einfach halten: alles in einer Datei `index.html` (HTML, CSS, JS inline), keine Abhängigkeiten außer der Schrift Manrope von Google Fonts.

## Daten

- Gespeichert im `localStorage` unter `wehentracker.v1`: ein Array von `{s, e}` (Start und Ende in Millisekunden, `e` ist `null`, solange eine Wehe läuft).
- Schlüssel und Format beibehalten oder alte Daten beim Laden umwandeln, damit gespeicherte Protokolle nicht verloren gehen.
- Die gewählte Sprache liegt unter `wehentracker.lang` (`de` oder `en`). Ohne gespeicherte Wahl gilt die Browsersprache: Deutsch bei `de*`, sonst Englisch.

## Begriffe und Berechnung

- **Dauer:** Ende minus Beginn einer Wehe.
- **Pause:** Ende der vorigen Wehe bis Beginn der nächsten.
- **Abstand:** Beginn zu Beginn.
- **Trend:** Durchschnitt der letzten 3 Wehen gegen die 3 davor (bei wenigen Wehen entsprechend weniger). Unter ±10 % gilt als „etwa gleich“.
- **Überblick:** Werte der letzten 60 Minuten.

## Prüfen

Nach Layout-Änderungen die Seite mit Beispieldaten in 320 px, 375 px und Desktop-Breite ansehen und darauf achten, dass nichts horizontal überläuft.
