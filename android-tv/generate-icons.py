#!/usr/bin/env python3
"""Buat ulang ikon launcher + banner TV KaraokeKreasi (butuh Pillow).

Ikon PNG tidak ikut ter-push ke repo (push lewat API teks), jadi
script ini menggambarnya lagi: gradien biru + mikrofon putih,
selaras tema gelap hitam+biru aplikasi web-nya.

    pip install pillow
    python3 generate-icons.py
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

RES = Path(__file__).parent / "app" / "src" / "main" / "res"
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
TOP = (56, 189, 248)      # biru muda #38bdf8
BOTTOM = (29, 78, 216)    # biru tua #1d4ed8
INK = (239, 246, 255)     # putih kebiruan


def gradient(w, h, top=TOP, bottom=BOTTOM):
    img = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / max(h - 1, 1)
        d.line([(0, y), (w, y)],
               fill=tuple(round(top[i] + (bottom[i] - top[i]) * t) for i in range(3)))
    return img


def draw_mic(d, cx, cy, s, color=INK):
    """Mikrofon sederhana: kapsul + lengkung + tiang + alas. s = tinggi total."""
    w = s * 0.34
    d.rounded_rectangle([cx - w / 2, cy - s / 2, cx + w / 2, cy + s * 0.08],
                        radius=w / 2, fill=color)
    lw = max(2, round(s * 0.07))
    r = s * 0.34
    d.arc([cx - r, cy - s * 0.28, cx + r, cy + s * 0.30], start=15, end=165,
          fill=color, width=lw)
    d.line([cx, cy + s * 0.30, cx, cy + s * 0.42], fill=color, width=lw)
    d.line([cx - s * 0.22, cy + s * 0.48, cx + s * 0.22, cy + s * 0.48],
           fill=color, width=lw)


def icon(size, round_=False):
    ss = 4  # supersampling biar mulus
    img = gradient(size * ss, size * ss).convert("RGBA")
    d = ImageDraw.Draw(img)
    draw_mic(d, size * ss / 2, size * ss / 2, size * ss * 0.62)
    mask = Image.new("L", (size * ss, size * ss), 0)
    md = ImageDraw.Draw(mask)
    if round_:
        md.ellipse([0, 0, size * ss, size * ss], fill=255)
    else:
        md.rounded_rectangle([0, 0, size * ss, size * ss],
                             radius=size * ss * 0.22, fill=255)
    img.putalpha(mask)
    return img.resize((size, size), Image.LANCZOS)


def banner():
    w, h, ss = 320, 180, 3
    img = gradient(w * ss, h * ss, top=(10, 23, 48), bottom=(5, 7, 13)).convert("RGBA")
    # lingkaran aksen biru samar di kanan
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    ImageDraw.Draw(overlay).ellipse(
        [w * ss * 0.66, -h * ss * 0.60, w * ss * 1.28, h * ss * 0.72],
        fill=(37, 99, 235, 70))
    img = Image.alpha_composite(img, overlay)
    d = ImageDraw.Draw(img)
    draw_mic(d, w * ss * 0.20, h * ss * 0.50, h * ss * 0.58)
    font = None
    for path in ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
                 "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf"):
        if Path(path).exists():
            size = round(30 * ss)
            font = ImageFont.truetype(path, size)
            while d.textlength("KaraokeKreasi", font=font) > w * ss * 0.63 and size > 10:
                size -= ss
                font = ImageFont.truetype(path, size)
            small = ImageFont.truetype(path.replace("-Bold", ""), round(11 * ss))
            break
    if font:
        d.text((w * ss * 0.34, h * ss * 0.34), "KaraokeKreasi", font=font, fill=INK)
        d.text((w * ss * 0.345, h * ss * 0.60), "NYANYI BARENG · TANPA LOGIN",
               font=small, fill=(147, 197, 253))
    return img.resize((w, h), Image.LANCZOS)


def main():
    for density, size in SIZES.items():
        folder = RES / f"mipmap-{density}"
        folder.mkdir(parents=True, exist_ok=True)
        icon(size).save(folder / "ic_launcher.png")
        icon(size, round_=True).save(folder / "ic_launcher_round.png")
    drawable = RES / "drawable"
    drawable.mkdir(parents=True, exist_ok=True)
    banner().save(drawable / "tv_banner.png")
    print("ikon + banner selesai:", RES)


if __name__ == "__main__":
    main()
