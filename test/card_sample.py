#!/usr/bin/env python3
"""عينات بطاقة الصورة بنفس منطق الرسم في MainActivity (1.13):
نمط واحد اعتمده سفيان من رسمة: خلفية فاتحة سادة من لون الكتاب مخففًا
نحو العاجي (خلط 0.90)، حواف صغيرة في الزوايا الأربع فقط، خط أكبر لا
ينزل عن 62 والقصير حتى 76 والطويل بطاقات مرقمة. 1080 عرضًا وارتفاع
1350–1920 بحسب الطول، و1600 للصفحات. خط Scheherazade New Medium."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import re

ROOT = Path.home() / "workspace/maktabati-app"
FONTS = ROOT / "app/src/main/assets/fonts"
OUT = Path.home() / "workspace/your_files"
W, TEXT_W = 1080, 900
H_MIN, H_MAX, H_PAGE = 1350, 1920, 1600
MIN_SIZE = 62  # حد خط البطاقة الأدنى (1.13: خط أكبر بطلب سفيان)
MAX_SIZE = 76
BOOK_TITLES = ["الأربعون النووية", "الأصول الثلاثة وأدلتها", "كتاب التوحيد",
               "القواعد الأربع", "نواقض الإسلام", "تحفة الأطفال والغلمان",
               "شروط الصلاة وأركانها وواجباتها", "الأذكار والآداب",
               "منظومة البيقوني", "منظومة الإلبيري", "المقدمة الآجرومية",
               "العقيدة الواسطية", "الورقات", "عنوان الحكم",
               "المنظومة الرحبية", "العقيدة الطحاوية", "بلوغ المرام",
               "زاد المستقنع", "ألفية ابن مالك",
               "الجامع لما في الصحيحين", "أفراد البخاري ومسلم"]
BOOK_COLORS = [((8,77,55),(11,92,69)), ((13,47,79),(20,74,116)), ((84,26,40),(116,38,55)),
               ((104,64,9),(128,82,14)), ((59,42,99),(82,61,133)), ((8,74,84),(11,94,106)),
               ((110,52,26),(143,72,37)), ((66,76,24),(88,100,34)),
               ((52,64,78),(72,88,106)), ((92,34,74),(122,48,98)),
               ((38,52,112),(54,72,148)), ((24,84,48),(34,110,64)),
               ((0,63,92),(0,84,120)), ((96,28,52),(124,40,70)),
               ((46,36,110),(64,52,142)), ((84,58,20),(110,78,28)),
               ((120,16,32),(150,28,46)), ((52,74,36),(72,98,48)),
               ((0,88,76),(0,112,96)),
               ((74,44,24),(96,60,34)), ((38,44,52),(56,64,74))]
ON_BOOK, ON_AUTHOR = (247,243,227), (242,214,150)
INK, GOLD, IVORY = (26,34,30), (176,141,60), (250,248,240)
def mix(c,t,k): return tuple(round(c[i]+(t[i]-c[i])*k) for i in range(3))
_font_cache = {}
def F(name, size):
    key = (name, int(size))
    if key not in _font_cache:
        _font_cache[key] = ImageFont.truetype(str(FONTS/name), int(size))
    return _font_cache[key]
_draw = ImageDraw.Draw(Image.new("RGB", (4, 4)))
SCH, AB, AM = "ScheherazadeNew-Medium.ttf", "Amiri-Bold.ttf", "Amiri-Regular.ttf"

src = (ROOT/"app/src/main/java/com/djlal/maktabati/Content.java").read_text(encoding="utf-8")
items = [(t.replace("\\n","\n"), s) for t,s in
         re.findall(r'h\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', src)]
bsrc = (ROOT/"app/src/main/java/com/djlal/maktabati/Books.java").read_text(encoding="utf-8") + (ROOT/"app/src/main/java/com/djlal/maktabati/Books2.java").read_text(encoding="utf-8")
def sections(name):
    a = bsrc.index("Section[] "+name); b = bsrc.index("\n    };", a)
    return [(t, x.replace("\\n","\n")) for t,d,x in
            re.findall(r's\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', bsrc[a:b])]
BOOKS = [None, sections("USOOL"), sections("TAWHID"), sections("QAWAID"),
         sections("NAWAQID"), sections("TUHFA"), sections("SHURUT"),
         sections("ADHKAR"), sections("BAYQUNI"), sections("ILBIRI"),
         sections("AJRUMIYYA"), sections("WASITIYYA"), sections("WARAQAT"),
         sections("UNWAN"), sections("RAHBIYYA"), sections("TAHAWIYYA"),
         sections("BULUGH"), sections("ZAD"), sections("ALFIYYA"),
         sections("MUTAFAQ"), sections("AFRAD")]

def pitch(name, size):
    # ارتفاع سطر StaticLayout في البرنامج: مقاييس الخط × 0.82
    return sum(F(name, size).getmetrics()) * 0.82

def wrap(text, name, size, width=TEXT_W):
    d = _draw
    font = F(name, size)
    lines = []
    for para in text.split("\n"):
        if not para.strip():
            lines.append("")
            continue
        cur = ""
        for w in para.split():
            cand = w if not cur else cur+" "+w
            if d.textlength(cand, font=font, direction="rtl", language="ar") <= width or not cur:
                cur = cand
            else:
                lines.append(cur); cur = w
        if cur: lines.append(cur)
    return lines

def layout_h(text, name, size, width=TEXT_W):
    return len(wrap(text, name, size, width)) * pitch(name, size)

def title_of(b, idx):
    return f"الحديث {idx+1}" if b == 0 else BOOKS[b][idx][0]
def text_of(b, idx):
    return items[idx][0] if b == 0 else BOOKS[b][idx][1]

def fixed_h(b, idx):
    header = layout_h(BOOK_TITLES[b], AB, 54) + layout_h(title_of(b,idx), SCH, 46) + 96
    source = layout_h(items[idx][1], SCH, 40) + 64 if b == 0 else 0
    return 64 + header + source + 118

def pages_of(b, idx):
    text = text_of(b, idx).strip()
    fixed = fixed_h(b, idx)
    size = MAX_SIZE
    while size >= MIN_SIZE:
        body = layout_h(text, SCH, size)
        if fixed + body + 100 <= H_MAX:
            return [text], size, int(max(H_MIN, fixed+body+100))
        size -= 2
    size, avail = MIN_SIZE, H_PAGE - fixed - 100
    tokens = []
    for i, para in enumerate(text.split("\n\n")):
        if i: tokens.append("\n\n")
        tokens += para.split()
    def join_toks(fr, to):
        out = ""
        for tok in tokens[fr:to]:
            if tok == "\n\n":
                out += "\n\n"
            else:
                if out and not out.endswith("\n"): out += " "
                out += tok
        return out.strip()
    pages, fr = [], 0
    while fr < len(tokens):
        if tokens[fr] == "\n\n":
            fr += 1; continue
        lo, hi, best = fr+1, len(tokens), fr+1
        while lo <= hi:
            mid = (lo+hi)//2
            if layout_h(join_toks(fr, mid), SCH, size) <= avail:
                best = mid; lo = mid+1
            else:
                hi = mid-1
        pages.append(join_toks(fr, best)); fr = best
    # تحقق: لا حرف يضيع في التقسيم
    squish = lambda s: re.sub(r"\s+", " ", s).strip()
    assert squish(" ".join(pages)) == squish(text), "تقسيم فقد نصًا"
    return pages, size, H_PAGE

def draw_lines(d, cx, y, text, name, size, color, width=TEXT_W):
    font = F(name, size)
    for line in wrap(text, name, size, width):
        if line:
            d.text((cx, y), line, font=font, fill=color, anchor="ma",
                   direction="rtl", language="ar")
        y += pitch(name, size)
    return y

def divider(d, cx, y, color=ON_AUTHOR):
    d.line([(cx-150,y),(cx-26,y)], fill=color, width=3)
    d.line([(cx+26,y),(cx+150,y)], fill=color, width=3)
    d.polygon([(cx,y-13),(cx+13,y),(cx,y+13),(cx-13,y)], fill=color)

def draw_card(b, idx, text, size, card_h, page, npages):
    deep, light = BOOK_COLORS[b]
    img = Image.new("RGB", (W, card_h), mix(deep, IVORY, .90))
    d = ImageDraw.Draw(img)
    m, L, g = 44, 120, 14
    for sx, sy in [(1,1),(-1,1),(1,-1),(-1,-1)]:
        x0 = m if sx > 0 else W - m
        y0 = m if sy > 0 else card_h - m
        d.line([x0,y0,x0+sx*L,y0], fill=deep, width=5)
        d.line([x0,y0,x0,y0+sy*L], fill=deep, width=5)
        x1, y1 = x0+sx*g, y0+sy*g
        d.line([x1,y1,x1+sx*(L-g),y1], fill=GOLD, width=2)
        d.line([x1,y1,x1,y1+sy*(L-g)], fill=GOLD, width=2)
        d.ellipse([x0-7,y0-7,x0+7,y0+7], fill=GOLD)
    cx = W//2; y = 64
    y = draw_lines(d, cx, y, BOOK_TITLES[b], AB, 54, deep) + 6
    y = draw_lines(d, cx, y, title_of(b,idx), SCH, 46, mix(deep,(0,0,0),.1)) + 26
    divider(d, cx, y, GOLD); y += 34
    avail = card_h - fixed_h(b, idx) - 100
    body_h = layout_h(text, SCH, size)
    draw_lines(d, cx, y+max(0,(avail-body_h)/2), text, SCH, size, INK)
    y += avail
    if b == 0:
        divider(d, cx, y+8, GOLD)
        draw_lines(d, cx, y+42, items[idx][1], SCH, 40, deep)
    footer = "مكتبتي الإسلامية" + (f"  —  بطاقة {page} من {npages}" if npages > 1 else "")
    draw_lines(d, cx, card_h-118, footer, AB, 40, mix(deep,(255,255,255),.25))
    return img

def sample(b, idx, name):
    pages, size, h = pages_of(b, idx)
    print(f"{BOOK_TITLES[b]} / {title_of(b,idx)[:40]}: بطاقات={len(pages)} خط={size} ارتفاع={h}")
    for i, p in enumerate(pages, 1):
        img = draw_card(b, idx, p, size, h, i, len(pages))
        suffix = f"-{i}" if len(pages) > 1 else ""
        img.save(OUT / f"{name}{suffix}.png")
    return len(pages), size, h


if __name__ == "__main__":
    sample(0, 6, "Maktabati-Card-1.13-Hadith-7")       # الحديث 7 قصير كالرسمة
    sample(0, 1, "Maktabati-Card-1.13-Hadith-Long")    # الحديث 2 أطول حديث
    sample(11, 0, "Maktabati-Card-1.13-Wasitiyya")     # أول الواسطية بلونها الفاتح
    sample(10, 0, "Maktabati-Card-1.13-Ajrumiyya")     # أول الآجرومية
