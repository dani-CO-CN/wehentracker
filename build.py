#!/usr/bin/env python3
"""Baut die Seite für GitHub Pages nach _site/ (nur Python-Standardbibliothek).

- _site/index.html     : Deutsch (index.html unverändert)
- _site/en/index.html  : Englisch (Head, statische Texte und Links umgeschrieben)
- dazu Icons, Vorschaubild, robots.txt und sitemap.xml

Die englischen Texte kommen aus dem Wörterbuch T.en in index.html.
Aufruf: python3 build.py
"""
import json
import pathlib
import re
import shutil

ROOT = pathlib.Path(__file__).resolve().parent
OUT = ROOT / "_site"
URL = "https://dani-co-cn.github.io/wehentracker/"
ASSETS = ["icon.svg", "apple-touch-icon.png", "og.png", "robots.txt", "sitemap.xml"]

EN_TITLE = "Contraction timer – free online, no app needed"
EN_DESC = ("Free contraction timer in your browser: time contractions with one tap, "
           "see duration, rest and interval, and follow the current trend. "
           "No app, no sign-up, no cookies.")


def sub1(s, old, new):
    """Ersetzt old genau einmal; bricht ab, wenn es nicht genau einmal vorkommt."""
    n = s.count(old)
    if n != 1:
        raise SystemExit(f"build.py: erwartet genau 1x, gefunden {n}x: {old[:70]!r}")
    return s.replace(old, new)


def en_dict(src):
    block = re.search(r"\ben:\{(.*?)\}\};", src, re.S)
    if not block:
        raise SystemExit("build.py: Wörterbuch T.en nicht gefunden")
    return {k: v.replace("\\'", "'") for k, v in
            re.findall(r"(\w+):'((?:[^'\\]|\\.)*)'", block.group(1))}


def en_jsonld(t):
    faq = [{"@type": "Question", "name": t[f"q{i}"],
            "acceptedAnswer": {"@type": "Answer", "text": t[f"a{i}"]}} for i in range(1, 6)]
    return [
        {"@context": "https://schema.org", "@type": "WebApplication",
         "name": "Contraction timer", "alternateName": ["Wehentracker", "Contraction counter"],
         "url": URL + "en/", "description": EN_DESC, "applicationCategory": "HealthApplication",
         "operatingSystem": "Any (browser)", "inLanguage": "en", "isAccessibleForFree": True,
         "offers": {"@type": "Offer", "price": "0", "priceCurrency": "EUR"}},
        {"@context": "https://schema.org", "@type": "FAQPage", "mainEntity": faq},
    ]


def build_en(de):
    t = en_dict(de)
    s = de
    s = sub1(s, '<html lang="de">', '<html lang="en">')
    s = re.sub(r"<title>.*?</title>", f"<title>{EN_TITLE}</title>", s, count=1)
    s = re.sub(r'<meta name="description" content="[^"]*">',
               f'<meta name="description" content="{EN_DESC}">', s, count=1)
    s = sub1(s, f'<link rel="canonical" href="{URL}">', f'<link rel="canonical" href="{URL}en/">')
    s = sub1(s, f'<meta property="og:url" content="{URL}">', f'<meta property="og:url" content="{URL}en/">')
    s = re.sub(r'<meta property="og:title" content="[^"]*">',
               '<meta property="og:title" content="Contraction timer – online and free">', s, count=1)
    s = re.sub(r'<meta property="og:description" content="[^"]*">',
               f'<meta property="og:description" content="{EN_DESC}">', s, count=1)
    s = sub1(s, '<meta property="og:locale" content="de_DE"><meta property="og:locale:alternate" content="en_GB">',
             '<meta property="og:locale" content="en_GB"><meta property="og:locale:alternate" content="de_DE">')
    s = re.sub(r'<script type="application/ld\+json">.*?</script>',
               lambda m: '<script type="application/ld+json">' + json.dumps(en_jsonld(t), ensure_ascii=False) + '</script>',
               s, count=1, flags=re.S)
    # Relative Pfade: /en/ liegt eine Ebene tiefer
    s = sub1(s, 'href="icon.svg"', 'href="../icon.svg"')
    s = sub1(s, 'href="apple-touch-icon.png"', 'href="../apple-touch-icon.png"')
    s = sub1(s, '<a href="./" data-l="de"', '<a href="../" data-l="de"')
    s = sub1(s, '<a href="en/" data-l="en"', '<a href="./" data-l="en"')
    # Statische Texte (für Suchmaschinen schon ohne JavaScript englisch)
    def text(m):
        k = m.group(2)
        return m.group(1) + (t.get(k, m.group(3))) + m.group(4)
    s = re.sub(r'(<[^>]*\bdata-t="(\w+)"[^>]*>)([^<]*)(<)', text, s)
    return s


def main():
    de = (ROOT / "index.html").read_text(encoding="utf-8")
    if OUT.exists():
        shutil.rmtree(OUT)
    (OUT / "en").mkdir(parents=True)
    (OUT / "index.html").write_text(de, encoding="utf-8")
    (OUT / "en" / "index.html").write_text(build_en(de), encoding="utf-8")
    for a in ASSETS:
        shutil.copy2(ROOT / a, OUT / a)
    # Google-Search-Console-Bestätigung (google<id>.html) unverändert mitnehmen
    for g in ROOT.glob("google*.html"):
        shutil.copy2(g, OUT / g.name)
    print("Gebaut:", ", ".join(str(p.relative_to(OUT)) for p in sorted(OUT.rglob("*")) if p.is_file()))


if __name__ == "__main__":
    main()
