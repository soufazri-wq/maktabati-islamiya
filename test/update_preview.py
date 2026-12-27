#!/usr/bin/env python3
"""معاينة بطاقة التحديث في 1.14 بحجم هاتف (720x1612، كثافة 2)
وبالخط الفعلي وبمقاييس showUpdateCard نفسها، بملاحظات طويلة
عمدًا للتحقق أن زري «حدّث الآن» و«لاحقًا» يبقيان ظاهرين أسفلها."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

W, H, D = 720, 1612, 2.0
FONTS = Path.home() / "workspace/maktabati-app/app/src/main/assets/fonts"
OUT = Path.home() / "workspace/your_files/Maktabati-Preview-UpdateCard-1.14.png"
def F(name, sp): return ImageFont.truetype(str(FONTS / name), int(sp * D))
AM, AB = "Amiri-Regular.ttf", "Amiri-Bold.ttf"
BG, CARD, INK, MUTED = (246,241,227), (255,252,244), (28,41,37), (100,108,99)
EMERALD, NAVY, GOLD, SOON = (10,92,69), (13,42,63), (156,120,30), (240,234,217)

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

def draw_lines(d, lines, font, x_right, y, fill, pitch):
    for ln in lines:
        d.text((x_right, y), ln, font=font, fill=fill, anchor="ra",
               direction="rtl", language="ar")
        y += pitch
    return y

img = Image.new("RGB", (W, H), BG)
d = ImageDraw.Draw(img, "RGBA")
# لمحة من المكتبة خلف البطاقة: ترويسة كحلي/زمردي وبطاقة كتاب
for i in range(656):
    k = i / 656
    c = tuple(round(NAVY[j] + (EMERALD[j] - NAVY[j]) * (1 - k)) for j in range(3))
    d.line([(32 + i, 110), (32 + i, 300)], fill=c)
d.rounded_rectangle([32, 110, W - 32, 300], radius=int(18 * D), outline=(205,176,102), width=2)
d.text((W - 64, 140), "مكتبتي الإسلامية", font=F(AB, 24), fill=(247,243,227),
       anchor="ra", direction="rtl", language="ar")
d.text((W - 64, 215), "متون طالب العلم دون إنترنت", font=F(AM, 16),
       fill=(236,202,99), anchor="ra", direction="rtl", language="ar")
d.rounded_rectangle([32, 340, W - 32, 560], radius=int(18 * D), fill=(13,47,79))
d.text((W - 64, 375), "الأصول الثلاثة وأدلتها", font=F(AB, 27),
       fill=(247,243,227), anchor="ra", direction="rtl", language="ar")
# تعتيم خلف البطاقة المنبثقة
d.rectangle([0, 0, W, H], fill=(10, 20, 25, 110))

# بطاقة التحديث: عرض 88% وحشوة 20dp كما في البرنامج
cw = int(W * 0.88); x0 = (W - cw) // 2; x1 = x0 + cw
pad = int(20 * D); inner = cw - 2 * pad
notes = ("بطاقة تحديث عند فتح البرنامج: إن صدرت نسخة جديدة ظهرت لك "
         "هذه البطاقة فتحدّث بضغطة واحدة دون بحث عن الرابط، مع "
         "تنزيل داخل البرنامج بتقدّم من 0 إلى 100% وزر إيقاف، "
         "وتبقى علامات إكمالك ومفضلتك وصوتك المنزّل وإعداداتك "
         "كما هي. هذه ملاحظات طويلة عمدًا في المعاينة للتحقق أن "
         "الزرين يبقيان ظاهرين أسفل البطاقة ولا تغطيهما الكتابة.")
how = ("نسختك الحالية 1.13. اضغط «حدّث الآن» فتُنزَّل النسخة داخل "
       "البرنامج نفسه بتقدّم من 0 إلى 100%، ثم تفتح شاشة تثبيت "
       "أندرويد لتؤكد بنفسك، وتبقى علامات إكمالك ومفضلتك وصوتك "
       "المنزّل وإعداداتك كما هي.")
notes_lines = wrap(d, notes, F(AM, 18), inner)
how_lines = wrap(d, how, F(AM, 15), inner)
notes_h = min(int(180 * D), int(H * 0.30))  # سقف منطقة التمرير
title_h, pill_h, btn_h = int(52 * D), int(40 * D), int(54 * D)
card_h = pad + title_h + int(10 * D) + pill_h + int(12 * D) + notes_h \
    + int(10 * D) + len(how_lines) * int(15 * D * 1.55) \
    + int(16 * D) + btn_h + pad
y0 = (H - card_h) // 2; y1 = y0 + card_h
d.rounded_rectangle([x0, y0, x1, y1], radius=int(22 * D), fill=CARD,
                    outline=GOLD, width=2)
y = y0 + pad
d.text((W // 2, y), "توجد نسخة جديدة", font=F(AB, 25), fill=EMERALD,
       anchor="ma", direction="rtl", language="ar")
y += title_h + int(10 * D)
pill = "النسخة 1.14"
pw = d.textlength(pill, font=F(AB, 18), direction="rtl", language="ar") + int(40 * D)
d.rounded_rectangle([(W - pw) / 2, y, (W + pw) / 2, y + pill_h],
                    radius=int(20 * D), fill=EMERALD)
d.text((W // 2, y + int(4 * D)), pill, font=F(AB, 18), fill=(247,243,227),
       anchor="ma", direction="rtl", language="ar")
y += pill_h + int(12 * D)
# منطقة الملاحظات القابلة للتمرير مقصوصة عند سقفها
clip = Image.new("RGBA", (inner, notes_h), (0, 0, 0, 0))
cd = ImageDraw.Draw(clip)
draw_lines(cd, notes_lines, F(AM, 18), inner, 0, INK, int(18 * D * 1.55))
img.paste(Image.alpha_composite(
    Image.new("RGBA", (inner, notes_h), CARD + (255,)), clip),
    (x0 + pad, y))
d = ImageDraw.Draw(img, "RGBA")
y += notes_h + int(10 * D)
y = draw_lines(d, how_lines, F(AM, 15), x1 - pad, y, MUTED, int(15 * D * 1.55))
y += int(16 * D)
gap = int(10 * D)
later_w = (inner - gap) / 2.3; now_w = inner - gap - later_w
d.rounded_rectangle([x1 - pad - now_w, y, x1 - pad, y + btn_h],
                    radius=int(14 * D), fill=EMERALD)
d.text((x1 - pad - now_w / 2, y + int(8 * D)), "حدّث الآن", font=F(AB, 19),
       fill=(255, 255, 255), anchor="ma", direction="rtl", language="ar")
d.rounded_rectangle([x0 + pad, y, x0 + pad + later_w, y + btn_h],
                    radius=int(14 * D), fill=SOON)
d.text((x0 + pad + later_w / 2, y + int(8 * D)), "لاحقًا", font=F(AB, 19),
       fill=INK, anchor="ma", direction="rtl", language="ar")
img.save(OUT)
print(OUT, img.size, "card_h", card_h, "notes_lines", len(notes_lines))
