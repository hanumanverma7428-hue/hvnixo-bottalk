#!/usr/bin/env python3
"""Generate the official HVNIXO BotTalk app logo (premium light theme).

    python3 make_app_logo.py

Outputs brand/logo.png (1024x1024) and brand/logo_512.png.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

BASE = Path(__file__).resolve().parent
OUT = BASE / "brand"
OUT.mkdir(exist_ok=True)

SANS = Path("/data/user/0/ai.antigem/files/usr/share/fonts/TTF/DejaVuSans-Bold.ttf")
DEV = Path("/system/fonts/NotoSansDevanagari-VF.ttf")
BLUE = (37, 99, 235)
VIOLET = (124, 58, 237)
INK = (15, 23, 42)
MUTED = (100, 116, 139)


def F(path, size):
    return ImageFont.truetype(str(path), size)


def runs(text):
    out, cur, dev = [], "", None
    for ch in text:
        flag = "\u0900" <= ch <= "\u097f"
        if cur and flag != dev:
            out.append((cur, dev)); cur = ""
        dev = flag
        cur += ch
    if cur:
        out.append((cur, dev))
    return out


def draw_mixed(d, x, y, text, size, color, font_latin=SANS, font_dev=DEV):
    for t, dv in runs(text):
        fo = F(font_dev if dv else font_latin, size)
        d.text((x, y), t, font=fo, fill=color)
        x += d.textlength(t, font=fo)
    return x


def make(size=1024):
    s = size
    img = Image.new("RGB", (s, s), (248, 250, 255))
    d = ImageDraw.Draw(img)
    scale = s / 1024

    def R(v):
        return int(v * scale)

    # soft gradient square
    for y in range(R(90), R(790)):
        t = (y - R(90)) / R(700)
        c = (int(BLUE[0] + (VIOLET[0] - BLUE[0]) * t),
             int(BLUE[1] + (VIOLET[1] - BLUE[1]) * t),
             int(BLUE[2] + (VIOLET[2] - BLUE[2]) * t))
        d.line((R(90), y, R(934), y), fill=c)
    # rounded mask by drawing white corners back
    d.rounded_rectangle((R(90), R(90), R(934), R(790)), radius=R(150), outline=(255, 255, 255), width=R(6))

    # chat bubble tail
    d.polygon([(R(300), R(700)), (R(300), R(800)), (R(430), R(700))], fill=VIOLET)

    # N mark
    n = F(SANS, R(400))
    box = d.textbbox((0, 0), "N", font=n)
    d.text(((s - (box[2] - box[0])) / 2 - box[0], R(180)), "N", font=n, fill=(255, 255, 255))

    d.text((R(120), R(840)), "HVNIXO", font=F(SANS, R(96)), fill=INK)
    d.text((R(124), R(946)), "B O T T A L K", font=F(SANS, R(38)), fill=MUTED)
    draw_mixed(d, R(620), R(956), "AI, एक चैट में", R(30), MUTED)
    return img


if __name__ == "__main__":
    big = make(1024)
    big.save(OUT / "logo.png", "PNG")
    big.resize((512, 512), Image.LANCZOS).save(OUT / "logo_512.png", "PNG")
    print("Wrote", OUT / "logo.png", "and", OUT / "logo_512.png")
