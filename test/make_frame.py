#!/usr/bin/env python3
"""رسم إطار بطاقة أصلي لنا (1.11): عاجي بزخرفة كحلية وذهبية في الزوايا
ووسط الأضلاع، بروح الإطار الذي أرسله سفيان دون نسخ صورته، حتى يُنشر
البرنامج عامًا دون صورة لا نعرف حقها. يولّد assets/card_frame.jpg
بمقاس البطاقة نفسه 1080x1596."""
import math
from pathlib import Path
from PIL import Image, ImageDraw

W, H = 1080, 1596
IVORY = (251, 246, 233)
IVORY2 = (246, 238, 218)
NAVY = (18, 48, 92)
NAVY_D = (12, 34, 68)
GOLD = (176, 132, 52)
GOLD_L = (205, 166, 92)
GOLD_D = (138, 102, 28)

OUT = Path.home() / "workspace/maktabati-app/app/src/main/assets/card_frame.jpg"


def petal(img, cx, cy, length, width, angle_deg, fill, outline=None):
    """ورقة مدببة الطرفين مرسومة على طبقة ثم تُدار وتُلصق."""
    pad = int(length + width + 8)
    layer = Image.new("RGBA", (pad * 2, pad * 2), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    pts = []
    for t in [i / 40 for i in range(41)]:
        x = -length / 2 + length * t
        y = -width / 2 * math.sin(math.pi * t) ** 0.8
        pts.append((pad + x, pad + y))
    for t in [i / 40 for i in range(40, -1, -1)]:
        x = -length / 2 + length * t
        y = width / 2 * math.sin(math.pi * t) ** 0.8
        pts.append((pad + x, pad + y))
    d.polygon(pts, fill=fill + (255,), outline=(outline + (255,)) if outline else None, width=3)
    # عرق الورقة
    d.line([(pad - length / 2 + 6, pad), (pad + length / 2 - 6, pad)],
           fill=(255, 255, 255, 90), width=3)
    layer = layer.rotate(-angle_deg, resample=Image.BICUBIC, center=(pad, pad))
    img.paste(layer, (int(cx - pad), int(cy - pad)), layer)


def spiral(d, cx, cy, r0, turns, a0, color, width, shrink=0.55):
    pts = []
    steps = 90
    for i in range(steps + 1):
        t = i / steps
        r = r0 * (1 - shrink * t)
        a = a0 + turns * 2 * math.pi * t
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    d.line(pts, fill=color, width=width, joint="curve")
    ex, ey = pts[-1]
    d.ellipse([ex - width * 0.9, ey - width * 0.9, ex + width * 0.9, ey + width * 0.9], fill=color)


def diamond(d, cx, cy, rx, ry, fill, outline=None, width=3):
    d.polygon([(cx, cy - ry), (cx + rx, cy), (cx, cy + ry), (cx - rx, cy)],
              fill=fill, outline=outline, width=width)


def flower(img, cx, cy, r, petal_color, center_color):
    d = ImageDraw.Draw(img)
    for k in range(8):
        a = math.radians(k * 45)
        petal(img, cx + r * 0.62 * math.cos(a), cy + r * 0.62 * math.sin(a),
              r * 1.05, r * 0.52, math.degrees(a), petal_color)
    d = ImageDraw.Draw(img)
    d.ellipse([cx - r * 0.34, cy - r * 0.34, cx + r * 0.34, cy + r * 0.34],
              fill=center_color, outline=GOLD_D, width=3)
    d.ellipse([cx - r * 0.12, cy - r * 0.12, cx + r * 0.12, cy + r * 0.12], fill=NAVY_D)


def corner(img, sx, sy):
    """زخرفة زاوية: sx/sy = 1 أو -1 لاتجاه الداخل من الزاوية."""
    d = ImageDraw.Draw(img)
    ox = 54 if sx > 0 else W - 54
    oy = 54 if sy > 0 else H - 54

    def P(dx, dy):
        return (ox + sx * dx, oy + sy * dy)

    # لوحة مربعة كحلية في الزاوية نفسها بزهرة ذهبية
    x0, y0 = P(-6, -6)
    x1, y1 = P(96, 96)
    d.rectangle([min(x0, x1), min(y0, y1), max(x0, x1), max(y0, y1)],
                fill=NAVY, outline=GOLD, width=5)
    cx, cy = P(45, 45)
    flower(img, cx, cy, 34, GOLD_L, GOLD)
    d = ImageDraw.Draw(img)

    # أقواس متداخلة تنساب من اللوحة على الضلعين
    for r, col, wd in [(215, GOLD, 7), (188, NAVY, 5), (160, GOLD_L, 4)]:
        bx0, by0 = P(20 - r, 20 - r)
        bx1, by1 = P(20 + r, 20 + r)
        start = 0 if (sx > 0 and sy > 0) else 90 if (sx < 0 and sy > 0) else 180 if (sx < 0) else 270
        d.arc([min(bx0, bx1), min(by0, by1), max(bx0, bx1), max(by0, by1)],
              start=start, end=start + 90, fill=col, width=wd)

    # حلزونان ذهبي وكحلي داخل القوس
    cx, cy = P(150, 150)
    spiral(d, cx, cy, 62, 1.35, math.radians(200 if sx * sy > 0 else -20), GOLD, 8)
    cx, cy = P(215, 92)
    spiral(d, cx, cy, 40, 1.2, math.radians(160), NAVY, 6)
    cx, cy = P(92, 215)
    spiral(d, cx, cy, 40, 1.2, math.radians(70), NAVY, 6)

    # أوراق متناوبة على القطر وعلى الضلعين
    leaves = [
        (128, 128, 118, 44, 45, NAVY),
        (185, 185, 96, 38, 45, GOLD),
        (255, 70, 104, 40, 12, GOLD),
        (70, 255, 104, 40, 78, GOLD),
        (300, 96, 78, 32, 28, NAVY),
        (96, 300, 78, 32, 62, NAVY),
        (150, 235, 84, 34, 100, GOLD_L),
        (235, 150, 84, 34, -10, GOLD_L),
    ]
    for dx, dy, ln, wd, ang, col in leaves:
        cx, cy = P(dx, dy)
        a = ang if sx > 0 else 180 - ang
        if sy < 0:
            a = -a
        petal(img, cx, cy, ln, wd, a, col, outline=GOLD_D if col != GOLD else NAVY_D)
    d = ImageDraw.Draw(img)
    # نقاط ذهبية متناثرة على مسار القوس
    for dx, dy, r in [(262, 140, 7), (140, 262, 7), (320, 60, 6), (60, 320, 6),
                      (205, 120, 5), (120, 205, 5)]:
        cx, cy = P(dx, dy)
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=GOLD, outline=GOLD_D, width=2)


def mid_ornament(img, cx, cy, vertical):
    """زخرفة وسط ضلع: معين كحلي بزهرة وورقتين ونقاط."""
    d = ImageDraw.Draw(img)
    if vertical:
        petal(img, cx, cy - 82, 96, 38, -90, GOLD, outline=NAVY_D)
        petal(img, cx, cy + 82, 96, 38, 90, GOLD, outline=NAVY_D)
        petal(img, cx - 26, cy - 48, 62, 28, -125, NAVY)
        petal(img, cx + 26, cy - 48, 62, 28, -55, NAVY)
        petal(img, cx - 26, cy + 48, 62, 28, 125, NAVY)
        petal(img, cx + 26, cy + 48, 62, 28, 55, NAVY)
    else:
        petal(img, cx - 88, cy, 104, 40, 180, GOLD, outline=NAVY_D)
        petal(img, cx + 88, cy, 104, 40, 0, GOLD, outline=NAVY_D)
        petal(img, cx - 48, cy - 24, 62, 28, 215, NAVY)
        petal(img, cx - 48, cy + 24, 62, 28, 145, NAVY)
        petal(img, cx + 48, cy - 24, 62, 28, -35, NAVY)
        petal(img, cx + 48, cy + 24, 62, 28, 35, NAVY)
    d = ImageDraw.Draw(img)
    diamond(d, cx, cy, 40, 40, NAVY, outline=GOLD, width=5)
    flower(img, cx, cy, 24, GOLD_L, GOLD)
    d = ImageDraw.Draw(img)
    for off in (-168, 168):
        px, py = (cx, cy + off) if vertical else (cx + off, cy)
        d.ellipse([px - 7, py - 7, px + 7, py + 7], fill=GOLD, outline=GOLD_D, width=2)
        px2, py2 = (cx, cy + off * 1.22) if vertical else (cx + off * 1.22, cy)
        diamond(d, px2, py2, 9, 9, NAVY, outline=GOLD, width=2)


def main():
    img = Image.new("RGB", (W, H), IVORY)
    d = ImageDraw.Draw(img)
    # تدرج عاجي خفيف من الأطراف إلى الوسط
    for i in range(46):
        t = i / 46
        col = tuple(round(IVORY2[k] + (IVORY[k] - IVORY2[k]) * t) for k in range(3))
        d.rectangle([i * 3, i * 3, W - i * 3, H - i * 3], outline=col, width=3)
    # خطا الإطار: ذهبي خارجي وكحلي داخلي
    d.rectangle([40, 40, W - 40, H - 40], outline=GOLD, width=5)
    d.rectangle([58, 58, W - 58, H - 58], outline=NAVY, width=4)
    d.rectangle([70, 70, W - 70, H - 70], outline=GOLD_L, width=2)

    for sx in (1, -1):
        for sy in (1, -1):
            corner(img, sx, sy)
    mid_ornament(img, W // 2, 66, vertical=False)
    mid_ornament(img, W // 2, H - 66, vertical=False)
    mid_ornament(img, 66, H // 2, vertical=True)
    mid_ornament(img, W - 66, H // 2, vertical=True)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, quality=87)
    print("frame", OUT, img.size, OUT.stat().st_size)


if __name__ == "__main__":
    main()
