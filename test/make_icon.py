#!/usr/bin/env python3
"""أيقونة مكتبتي الإسلامية: كتاب مفتوح عاجي على كحلي/زمردي بلمسة ذهبية."""
from PIL import Image, ImageDraw
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
S = 1024

def draw_icon(round_mask=False):
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # خلفية متدرجة كحلي -> زمردي
    top, bot = (14, 42, 63), (11, 91, 69)
    for y in range(S):
        k = y / S
        d.line([(0, y), (S, y)], fill=tuple(int(top[i] + (bot[i] - top[i]) * k) for i in range(3)) + (255,))
    # إطار ذهبي
    d.rounded_rectangle([46, 46, S - 46, S - 46], radius=150, outline=(232, 197, 90, 255), width=16)
    cx, cy = S // 2, 512
    # غلاف الكتاب (زمردي غامق بحافة ذهبية) خلف الصفحات
    cover = [(cx - 330, cy - 250), (cx, cy - 170), (cx + 330, cy - 250),
             (cx + 330, cy + 260), (cx, cy + 340), (cx - 330, cy + 260)]
    d.polygon(cover, fill=(8, 62, 47, 255), outline=(232, 197, 90, 255), width=14)
    # صفحتان عاجيتان
    left = [(cx - 290, cy - 215), (cx - 12, cy - 140), (cx - 12, cy + 300), (cx - 290, cy + 225)]
    right = [(cx + 290, cy - 215), (cx + 12, cy - 140), (cx + 12, cy + 300), (cx + 290, cy + 225)]
    d.polygon(left, fill=(250, 246, 232, 255))
    d.polygon(right, fill=(244, 238, 218, 255))
    # خط الوسط
    d.line([(cx, cy - 140), (cx, cy + 300)], fill=(166, 130, 36, 255), width=10)
    # أسطر كتابة ذهبية/حبرية على الصفحتين
    for i in range(5):
        y0 = cy - 120 + i * 78
        d.line([(cx - 245, y0), (cx - 55, y0 + 42)], fill=(120, 110, 80, 255), width=17)
        d.line([(cx + 55, y0 + 42), (cx + 245, y0)], fill=(120, 110, 80, 255), width=17)
    # علامة قراءة ذهبية نازلة من أعلى الصفحة اليمنى
    d.polygon([(cx + 185, cy - 232), (cx + 245, cy - 218), (cx + 245, cy - 40),
               (cx + 215, cy - 85), (cx + 185, cy - 40)], fill=(232, 197, 90, 255))
    if round_mask:
        mask = Image.new("L", (S, S), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, S, S], fill=255)
        out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
        out.paste(im, (0, 0), mask)
        return out
    # قصّ زوايا مستديرة
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, S, S], radius=180, fill=255)
    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    out.paste(im, (0, 0), mask)
    return out

sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for name, size in sizes.items():
    folder = ROOT / "app/src/main/res" / f"mipmap-{name}"
    folder.mkdir(parents=True, exist_ok=True)
    draw_icon(False).resize((size, size), Image.LANCZOS).save(folder / "ic_launcher.png")
    draw_icon(True).resize((size, size), Image.LANCZOS).save(folder / "ic_launcher_round.png")
preview = draw_icon(False).resize((512, 512), Image.LANCZOS)
preview.save(Path.home() / "workspace/your_files/Maktabati-Icon-Preview.png")
print("icon done")
