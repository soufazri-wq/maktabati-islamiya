#!/usr/bin/env python3
"""معاينة نافذة «بطاقة صورة» في 1.10 بحجم هاتف (720x1612، كثافة 2)
وبالخط الفعلي: الشرح ومبدّل النمط (إطار مزخرف/لون الكتاب) وثلاثة أزرار
ظاهرة (مشاركة/حفظ/إلغاء) نهارًا وليلًا، بمقاييس showCardChoice نفسها."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

W, H, D = 720, 1612, 2.0
FONTS = Path.home() / "workspace/maktabati-app/app/src/main/assets/fonts"
def F(name, sp): return ImageFont.truetype(str(FONTS / name), int(sp * D))
AM, AB = "Amiri-Regular.ttf", "Amiri-Bold.ttf"

LIGHT = dict(bg=(246,241,227), card=(255,252,244), ink=(28,41,37), muted=(100,108,99),
             goldsoft=(205,176,102), soon=(240,234,217), soonink=(116,110,92))
NIGHT = dict(bg=(9,23,33), card=(18,40,53), ink=(244,237,219), muted=(176,188,178),
             goldsoft=(150,124,58), soon=(14,34,46), soonink=(158,169,160))
BOOK = ((8,77,55), (11,92,69))  # الأربعون زمردي
ON_BOOK = (247,243,227)
def mix(c, t, k): return tuple(round(c[i] + (t[i] - c[i]) * k) for i in range(3))

def wrap(d, s, font, maxw):
    words, lines, cur = s.split(), [], ""
    for w in words:
        t = (cur + " " + w).strip()
        if d.textlength(t, font=font, direction="rtl", language="ar") <= maxw or not cur:
            cur = t
        else:
            lines.append(cur); cur = w
    if cur: lines.append(cur)
    return lines

def center_text(d, cx, y, s, font, fill):
    d.text((cx, y), s, font=font, fill=fill, anchor="ma",
           direction="rtl", language="ar")

def render(pal, night, out):
    deep = mix(BOOK[0], (0,0,0), .32) if night else BOOK[0]
    light = mix(BOOK[1], (0,0,0), .32) if night else BOOK[1]
    accent = mix(BOOK[1], (255,255,255), .45) if night else BOOK[0]
    img = Image.new("RGB", (W, H), pal["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    # لمحة من صفحة القراءة خلف النافذة: ترويسة الحديث 3 بلون الكتاب
    d.rounded_rectangle([32, 110, W-32, 320], radius=int(18*D), fill=deep)
    d.text((W-64, 140), "الحديث 3", font=F(AB, 26), fill=ON_BOOK,
           anchor="ra", direction="rtl", language="ar")
    d.text((W-64, 230), "من الأربعين النووية — 3 من 42", font=F(AM, 18),
           fill=(242,214,150), anchor="ra", direction="rtl", language="ar")
    for i, lbl in enumerate(["القائمة", "تكبير", "تصغير", "الليلي"]):
        x = W - 32 - (i+1)*164 + 8
        d.rounded_rectangle([x, 360, x+156, 464], radius=int(14*D),
                            fill=pal["card"], outline=pal["goldsoft"], width=2)
        center_text(d, x+78, 388, lbl, F(AB, 18), pal["ink"])
    # تعتيم كما في النافذة الحقيقية
    d.rectangle([0, 0, W, H], fill=(0, 0, 0, 110))

    # النافذة: عرضها كما يفرضه أندرويد تقريبًا، حشوة 20dp
    dw = W - int(56*D)
    pad = int(20*D)
    inner = dw - 2*pad
    explain = ("النسخ النصي ينقل الحروف والتشكيل فقط، وفيسبوك يعرضه بخطه هو. "
               "هذه البطاقة صورة مرسومة بخط البرنامج نفسه، فانشرها صورةً "
               "ويظهر النص بخطه وتشكيله كما هنا. اختر نمطها:")
    lines = wrap(d, explain, F(AM, 17), inner)
    line_h = int(17*D*1.35) + 14
    title_h = int(22*D) + 18
    dh = pad + title_h + int(10*D) + int(9*D) + int(12*D) \
        + line_h*len(lines) + int(12*D) + int(52*D) + int(14*D) \
        + 3*int(56*D) + 2*int(10*D) + pad
    x0, y0 = (W-dw)//2, (H-dh)//2
    d.rounded_rectangle([x0, y0, x0+dw, y0+dh], radius=int(18*D),
                        fill=pal["card"], outline=accent, width=2)
    y = y0 + pad
    center_text(d, W//2, y, "بطاقة صورة بخط البرنامج", F(AB, 22), pal["ink"])
    y += title_h + int(10*D)
    # فاصل ذهبي بمعيّن بلون الكتاب
    cy = y + int(9*D)//2
    d.line([x0+pad, cy, W//2-int(15*D), cy], fill=pal["goldsoft"], width=2)
    d.line([W//2+int(15*D), cy, x0+dw-pad, cy], fill=pal["goldsoft"], width=2)
    r = int(5*D)
    d.polygon([(W//2, cy-r), (W//2+r, cy), (W//2, cy+r), (W//2-r, cy)], fill=accent)
    y += int(9*D) + int(12*D)
    for ln in lines:
        d.text((x0+dw-pad, y), ln, font=F(AM, 17), fill=pal["muted"],
               anchor="ra", direction="rtl", language="ar")
        y += line_h
    y += int(12*D)
    # مبدّل النمط: الإطار مزخرف مختار (الافتراضي) بتدرج لون الكتاب، ولون الكتاب بحدّ
    sh = int(52*D); sw = (inner - int(8*D)) // 2
    grad2 = Image.new("RGB", (sw, sh)); gd2 = ImageDraw.Draw(grad2)
    for i in range(sw):
        gd2.line([(i, 0), (i, sh)], fill=mix(light, deep, i/sw))
    mask2 = Image.new("L", (sw, sh), 0)
    ImageDraw.Draw(mask2).rounded_rectangle([0, 0, sw-1, sh-1], radius=int(14*D), fill=255)
    img.paste(grad2, (x0+dw-pad-sw, y), mask2)  # الأول يمينًا في RTL
    d = ImageDraw.Draw(img, "RGBA")
    center_text(d, x0+dw-pad-sw//2, y + sh//2 - int(12*D), "إطار مزخرف", F(AB, 18), ON_BOOK)
    d.rounded_rectangle([x0+pad, y, x0+pad+sw, y+sh], radius=int(14*D),
                        fill=pal["card"], outline=pal["goldsoft"], width=2)
    center_text(d, x0+pad+sw//2, y + sh//2 - int(12*D), "لون الكتاب", F(AB, 18), pal["ink"])
    y += sh + int(14*D)
    bh = int(56*D)
    # زر المشاركة بتدرج لون الكتاب
    grad = Image.new("RGB", (inner, bh))
    gd = ImageDraw.Draw(grad)
    for i in range(inner):
        gd.line([(i, 0), (i, bh)], fill=mix(light, deep, i/inner))
    mask = Image.new("L", (inner, bh), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, inner-1, bh-1],
                                           radius=int(14*D), fill=255)
    img.paste(grad, (x0+pad, y), mask)
    d = ImageDraw.Draw(img, "RGBA")
    center_text(d, W//2, y + bh//2 - int(13*D), "مشاركة البطاقة", F(AB, 19), ON_BOOK)
    y += bh + int(10*D)
    d.rounded_rectangle([x0+pad, y, x0+dw-pad, y+bh], radius=int(14*D),
                        fill=pal["card"], outline=accent, width=3)
    center_text(d, W//2, y + bh//2 - int(13*D), "حفظ في المعرض", F(AB, 19), accent)
    y += bh + int(10*D)
    d.rounded_rectangle([x0+pad, y, x0+dw-pad, y+bh], radius=int(14*D),
                        fill=pal["soon"])
    center_text(d, W//2, y + bh//2 - int(13*D), "إلغاء", F(AB, 19), pal["soonink"])
    img.save(out)
    print(out, img.size, "explain lines", len(lines))

out_dir = Path.home() / "workspace/your_files"
render(LIGHT, False, out_dir / "Maktabati-Preview-CardDialog-1.10.png")
render(NIGHT, True, out_dir / "Maktabati-Preview-CardDialog-Night-1.10.png")
