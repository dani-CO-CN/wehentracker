# Wehentracker

**Live:** [dani-co-cn.github.io/wehentracker](https://dani-co-cn.github.io/wehentracker/)

Ein einfacher Wehentracker als Webseite, der wie eine Stoppuhr funktioniert. Alles läuft nur im Browser, ohne Server und ohne Anmeldung.

## Benutzung

`index.html` im Browser öffnen. Tippe auf den großen Knopf, wenn eine Wehe beginnt, und noch einmal, wenn sie vorbei ist. Die Pause läuft dann von selbst mit.

- **Trend:** vergleicht die letzten 3 Wehen mit den 3 davor (Dauer und Abstand). Ab ±10 % gilt etwas als Veränderung.
- **Überblick:** Wehen pro Stunde, Ø Dauer und Ø Abstand der letzten 60 Minuten, dazu eine Zeitleiste und Verlaufskurven.
- **Protokoll:** Beginn, Dauer, Pause (Ende bis nächster Beginn) und Abstand (Beginn bis Beginn). Einträge lassen sich löschen, Schritte rückgängig machen und die Liste kopieren.

Die Seite gibt es auf Deutsch (`/`) und auf Englisch (`/en/`), umschaltbar über „DE | EN“ oben rechts.

Die Daten liegen im `localStorage` des Browsers unter dem Schlüssel `wehentracker.v1`.

## Android-App

In `android/` liegt die App für Android ab Version 8, auf Deutsch und Englisch. Sie zeigt dieselbe Seite, funktioniert ohne Internet und bringt zusätzlich ein Widget für Start- und Sperrbildschirm und eine stille Benachrichtigung mit laufender Zeit mit. Widgets auf dem Sperrbildschirm bieten nur manche Geräte an (z. B. Pixel ab Android 16 QPR2).

Bauen: `cd android && ./gradlew assembleDebug`. Veröffentlichung: [docs/fdroid.md](docs/fdroid.md).

## Technik

Mobile first, eine Datei, keine externen Abhängigkeiten: keine Google Fonts, keine CDNs, keine Cookies. Es wird nur die Systemschrift verwendet.

## Veröffentlichen

Die Seite wird über GitHub Pages veröffentlicht (`.github/workflows/pages.yml`), automatisch bei jedem Push auf `main`. Der Workflow baut die Seite mit `python3 build.py` nach `_site/`. Einmalig unter **Settings → Pages → Source** „GitHub Actions“ auswählen.

## Lizenz

[GPL-3.0-or-later](LICENSE)
