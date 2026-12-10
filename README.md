# Wehentracker

Ein einfacher Wehentracker als Webseite, der wie eine Stoppuhr funktioniert. Alles läuft nur im Browser, ohne Server und ohne Anmeldung.

## Benutzung

`index.html` im Browser öffnen. Tippe auf den großen Knopf, wenn eine Wehe beginnt, und noch einmal, wenn sie vorbei ist. Die Pause läuft dann von selbst mit.

- **Trend:** vergleicht die letzten 3 Wehen mit den 3 davor (Dauer und Abstand). Ab ±10 % gilt etwas als Veränderung.
- **Überblick:** Wehen pro Stunde, Ø Dauer und Ø Abstand der letzten 60 Minuten, dazu eine Zeitleiste und Verlaufskurven.
- **Protokoll:** Beginn, Dauer, Pause (Ende bis nächster Beginn) und Abstand (Beginn bis Beginn). Einträge lassen sich löschen, Schritte rückgängig machen und die Liste kopieren.

**Sprache:** Deutsch oder Englisch, umschaltbar über den Knopf oben rechts. Beim ersten Öffnen richtet sich die Sprache nach dem Browser.

Die Daten liegen im `localStorage` des Browsers unter dem Schlüssel `wehentracker.v1`.

Mobile first, eine Datei, keine Abhängigkeiten außer der Schrift Manrope von Google Fonts.
