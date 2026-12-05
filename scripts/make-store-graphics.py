#!/usr/bin/env python3
"""Generuje grafiki sklepu Google Play (ikona 512x512, feature graphic 1024x500) z kształtu Kropi.

Uruchom z katalogu repo:  python scripts/make-store-graphics.py
Wymaga: Pillow. Wyniki: fastlane/metadata/android/<język>/images/{icon,featureGraphic}.png
Kropla odwzorowuje docs/kropi.svg (ten sam path, gradient i twarz).
"""
import math
import os
import sys

from PIL import Image, ImageDraw, ImageFont

SS = 4  # supersampling: rysujemy 4x większe i zmniejszamy (gładkie krawędzie)
BG_ICON = (7, 26, 39)          # #071A27 — tło adaptacyjnej ikony launchera
BG_DARK = (2, 15, 25)          # #020F19
AQUA = (0, 223, 232)           # #00DFE8
BLUE = (0, 123, 178)           # #007BB2
WHITE = (238, 247, 250)        # #EEF7FA
MUTED = (159, 184, 196)

FONTS = r"C:\Windows\Fonts"
LANGS = {
    "pl-PL": ("Woda z planem.", "Konkretny plan picia, widget i 100% offline"),
    "en-US": ("Water, with a plan.", "A concrete drinking plan, widgets, 100% offline"),
}


def bezier(p0, p1, p2, p3, n=48):
    pts = []
    for i in range(n + 1):
        t = i / n
        u = 1 - t
        pts.append((
            u**3 * p0[0] + 3 * u**2 * t * p1[0] + 3 * u * t**2 * p2[0] + t**3 * p3[0],
            u**3 * p0[1] + 3 * u**2 * t * p1[1] + 3 * u * t**2 * p2[1] + t**3 * p3[1],
        ))
    return pts


def drop_outline():
    """Obrys kropli w jednostkach SVG (viewBox -52 -57 104 114)."""
    pts = bezier((0, -48), (22, -18), (40, -2), (40, 16))
    # łuk r=40 ze środkiem (0,16): od (40,16) przez dół (0,56) do (-40,16)
    for i in range(1, 97):
        a = math.pi * i / 96  # 0..pi, po okręgu przez dół
        pts.append((40 * math.cos(a), 16 + 40 * math.sin(a)))
    pts += bezier((-40, 16), (-40, -2), (-22, -18), (0, -48))[1:]
    return pts


def draw_drop(img, cx, cy, scale, launcher=False):
    """Rysuje kroplę; (cx,cy) = środek obrysu w pikselach obrazu.

    launcher=False: gradient i pełna buźka (maskotka z aplikacji);
    launcher=True: płaska kropla i dwoje oczu, jak w ic_launcher_foreground.xml.
    """
    w, h = img.size
    outline = drop_outline()
    # środek obrysu w jednostkach SVG: y od -48 do 56 => 4
    to_px = lambda x, y: (cx + x * scale, cy + (y - 4) * scale)
    poly = [to_px(x, y) for x, y in outline]

    # gradient pionowy -48..56
    top, bottom = to_px(0, -48)[1], to_px(0, 56)[1]
    grad = Image.new("RGB", (w, h))
    gd = ImageDraw.Draw(grad)
    for yy in range(h):
        t = min(max((yy - top) / (bottom - top), 0), 1)
        gd.line([(0, yy), (w, yy)], fill=tuple(round(AQUA[i] + (BLUE[i] - AQUA[i]) * t) for i in range(3)))
    mask = Image.new("L", (w, h), 0)
    ImageDraw.Draw(mask).polygon(poly, fill=255)
    if launcher:
        img.paste(Image.new("RGB", (w, h), AQUA), (0, 0), mask)
    else:
        img.paste(grad, (0, 0), mask)

    d = ImageDraw.Draw(img, "RGBA")
    ell = lambda x, y, rx, ry, fill: d.ellipse(
        [*(to_px(x - rx, y - ry)), *(to_px(x + rx, y + ry))], fill=fill)
    if launcher:
        # oczy z ic_launcher_foreground.xml (przeliczone na jednostki SVG kropli)
        ell(-22, 4.3, 8, 10, BG_ICON + (230,))
        ell(22, 4.3, 8, 10, BG_ICON + (230,))
        return
    ell(-14, -6, 8, 10, BG_DARK + (230,))
    ell(14, -6, 8, 10, BG_DARK + (230,))
    ell(-12, -4, 4, 4, WHITE + (255,))
    ell(16, -4, 4, 4, WHITE + (255,))
    ell(-24, 14, 7, 4, BG_DARK + (64,))
    ell(26, 14, 7, 4, BG_DARK + (64,))
    # uśmiech: M -9 5 q 9 12 18 0, przesunięty o (0,14) => od (-9,19) przez kontrolny (0,31) do (9,19)
    smile = [to_px(*p) for p in bezier((-9, 19), (-3, 27), (3, 27), (9, 19), 32)]
    wpx = max(1, round(4 * scale))
    d.line(smile, fill=BG_DARK + (230,), width=wpx, joint="curve")
    for p in (smile[0], smile[-1]):
        d.ellipse([p[0] - wpx / 2, p[1] - wpx / 2, p[0] + wpx / 2, p[1] + wpx / 2], fill=BG_DARK + (230,))


def make_icon(path):
    size = 512 * SS
    img = Image.new("RGB", (size, size), BG_ICON)
    # skala i położenie jak w adaptacyjnej ikonie launchera (kropla 60/108 wysokości płótna)
    draw_drop(img, size / 2, size / 2, 2.735 * SS, launcher=True)
    img = img.resize((512, 512), Image.LANCZOS).convert("RGBA")  # Play: 32-bitowy PNG, bez zaokrągleń
    img.save(path, "PNG", optimize=True)


def make_feature(path, tagline, sub):
    w, h = 1024 * SS, 500 * SS
    img = Image.new("RGB", (w, h), BG_DARK)
    # delikatny gradient po przekątnej
    px = img.load()
    for yy in range(0, h, 2):
        for xx in range(0, w, 2):
            t = (xx / w * 0.6 + yy / h * 0.4)
            c = tuple(round(BG_DARK[i] + (BG_ICON[i] - BG_DARK[i]) * t * 1.6) for i in range(3))
            for dx in (0, 1):
                for dy in (0, 1):
                    if xx + dx < w and yy + dy < h:
                        px[xx + dx, yy + dy] = c
    draw_drop(img, 235 * SS, 250 * SS, 3.3 * SS)
    d = ImageDraw.Draw(img)
    f_title = ImageFont.truetype(os.path.join(FONTS, "segoeuib.ttf"), 128 * SS)
    f_tag = ImageFont.truetype(os.path.join(FONTS, "segoeuib.ttf"), 50 * SS)
    f_sub = ImageFont.truetype(os.path.join(FONTS, "segoeui.ttf"), 29 * SS)
    x = 440 * SS
    d.text((x, 100 * SS), "Kropi", font=f_title, fill=WHITE)
    d.text((x, 262 * SS), tagline, font=f_tag, fill=AQUA)
    d.text((x, 340 * SS), sub, font=f_sub, fill=MUTED)
    img = img.resize((1024, 500), Image.LANCZOS)  # Play: 1024x500, PNG/JPEG bez kanału alfa
    img.save(path, "PNG", optimize=True)


def main():
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "fastlane", "metadata", "android")
    for lang, (tagline, sub) in LANGS.items():
        out = os.path.join(root, lang, "images")
        os.makedirs(out, exist_ok=True)
        make_icon(os.path.join(out, "icon.png"))
        make_feature(os.path.join(out, "featureGraphic.png"), tagline, sub)
        print("OK", lang)


if __name__ == "__main__":
    sys.exit(main())
