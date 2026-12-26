#!/usr/bin/env python3
"""عينات بطاقة الصورة بنفس منطق الرسم في MainActivity:
نمط لون الكتاب (1.8): 1080 عرضًا وارتفاع 1350–1920 بحسب الطول.
نمط الإطار المزخرف: إطار مرسوم لنا (test/make_frame.py) بروح إطار سفيان
assets/card_frame.jpg خلفيةً 1080x1596، نص كحلي على العاجي في منطقة
آمنة لا تلامس الزخرفة. حد خط البطاقة الأدنى 56 في النمطين (إصلاح 1.11):
لا يُضغط النص الطويل في صورة واحدة بخط صغير بل يُقسّم بطاقات مرقمة أكثر.
خط Scheherazade New Medium."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import re

ROOT = Path.home() / "workspace/maktabati-app"
FONTS = ROOT / "app/src/main/assets/fonts"
OUT = Path.home() / "workspace/your_files"
W, TEXT_W = 1080, 900
H_MIN, H_MAX, H_PAGE = 1350, 1920, 1600
MIN_SIZE = 56  # حد خط البطاقة الأدنى في النمطين (1.11)
BOOK_TITLES = ["الأربعون النووية", "الأصول الثلاثة وأدلتها", "كتاب التوحيد",
               "القواعد الأربع", "نواقض الإسلام", "تحفة الأطفال والغلمان",
               "شروط الصلاة وأركانها وواجباتها", "الأذكار والآداب",
               "منظومة البيقوني", "منظومة الإلبيري", "المقدمة الآجرومية",
               "العقيدة الواسطية"]
BOOK_COLORS = [((8,77,55),(11,92,69)), ((13,47,79),(20,74,116)), ((84,26,40),(116,38,55)),
               ((104,64,9),(128,82,14)), ((59,42,99),(82,61,133)), ((8,74,84),(11,94,106)),
               ((110,52,26),(143,72,37)), ((66,76,24),(88,100,34)),
               ((52,64,78),(72,88,106)), ((92,34,74),(122,48,98)),
               ((38,52,112),(54,72,148)), ((24,84,48),(34,110,64))]
ON_BOOK, ON_AUTHOR = (247,243,227), (242,214,150)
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
bsrc = (ROOT/"app/src/main/java/com/djlal/maktabati/Books.java").read_text(encoding="utf-8")
def sections(name):
    a = bsrc.index("Section[] "+name); b = bsrc.index("\n    };", a)
    return [(t, x.replace("\\n","\n")) for t,d,x in
            re.findall(r's\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', bsrc[a:b])]
BOOKS = [None, sections("USOOL"), sections("TAWHID"), sections("QAWAID"),
         sections("NAWAQID"), sections("TUHFA"), sections("SHURUT"),
         sections("ADHKAR"), sections("BAYQUNI"), sections("ILBIRI"),
         sections("AJRUMIYYA"), sections("WASITIYYA")]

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
    header = layout_h(BOOK_TITLES[b], AB, 56) + layout_h(title_of(b,idx), SCH, 54) + 96
    source = layout_h(items[idx][1], SCH, 40) + 64 if b == 0 else 0
    return 64 + header + source + 118

def pages_of(b, idx):
    text = text_of(b, idx).strip()
    fixed = fixed_h(b, idx)
    size = 66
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
    img = Image.new("RGB", (W, card_h))
    d = ImageDraw.Draw(img)
    for i in range(W):
        d.line([(i,0),(i,card_h)], fill=mix(light, deep, i/W))
    d.rectangle([W-26,0,W,card_h], fill=mix(light, ON_AUTHOR, .45))
    d.rectangle([34,34,W-60,card_h-34], outline=ON_AUTHOR, width=3)
    d.rectangle([50,50,W-76,card_h-50], outline=mix(ON_AUTHOR, light, .45), width=2)
    x = (W-26-TEXT_W)//2; cx = x+TEXT_W//2; y = 64
    y = draw_lines(d, cx, y, BOOK_TITLES[b], AB, 56, ON_BOOK) + 6
    y = draw_lines(d, cx, y, title_of(b,idx), SCH, 54, ON_AUTHOR) + 26
    divider(d, cx, y); y += 34
    avail = card_h - fixed_h(b, idx) - 100
    body_h = layout_h(text, SCH, size)
    draw_lines(d, cx, y+max(0,(avail-body_h)/2), text, SCH, size, ON_BOOK)
    y += avail
    if b == 0:
        divider(d, cx, y+8)
        draw_lines(d, cx, y+42, items[idx][1], SCH, 40, ON_AUTHOR)
    footer = "مكتبتي الإسلامية" + (f"  —  بطاقة {page} من {npages}" if npages > 1 else "")
    draw_lines(d, cx, card_h-118, footer, AM, 34, mix(ON_BOOK, light, .35))
    return img

def sample(b, idx, name):
    pages, size, h = pages_of(b, idx)
    print(f"{BOOK_TITLES[b]} / {title_of(b,idx)[:40]}: بطاقات={len(pages)} خط={size} ارتفاع={h}")
    for i, p in enumerate(pages, 1):
        img = draw_card(b, idx, p, size, h, i, len(pages))
        suffix = f"-{i}" if len(pages) > 1 else ""
        img.save(OUT / f"{name}{suffix}.png")
    return len(pages), size, h


# ---------- نمط الإطار المزخرف المرسوم لنا ----------
FRAME_H, FRAME_TEXT_W = 1596, 850
FRAME_INK, FRAME_GOLD, FRAME_MUTED = (16,42,74), (138,102,28), (122,96,52)
FRAME_IMG = ROOT / "app/src/main/assets/card_frame.jpg"

def frame_avail(b, idx):
    body_top = 118 + layout_h(BOOK_TITLES[b], SCH, 54, FRAME_TEXT_W) + 4 \
        + layout_h(title_of(b, idx), SCH, 46, FRAME_TEXT_W) + 18 + 28
    source = layout_h(items[idx][1], SCH, 34, 540) + 56 if b == 0 else 0
    return (FRAME_H - 222 - source) - body_top

def frame_pages_of(b, idx):
    text = text_of(b, idx).strip()
    avail = frame_avail(b, idx)
    size = 62
    while size >= MIN_SIZE:
        if layout_h(text, SCH, size, FRAME_TEXT_W) <= avail:
            return [text], size, FRAME_H
        size -= 2
    size = MIN_SIZE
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
            if layout_h(join_toks(fr, mid), SCH, size, FRAME_TEXT_W) <= avail:
                best = mid; lo = mid+1
            else:
                hi = mid-1
        pages.append(join_toks(fr, best)); fr = best
    squish = lambda s: re.sub(r"\s+", " ", s).strip()
    assert squish(" ".join(pages)) == squish(text), "تقسيم الإطار فقد نصًا"
    return pages, size, FRAME_H

def draw_frame_card(b, idx, text, size, page, npages):
    img = Image.open(FRAME_IMG).convert("RGB").resize((W, FRAME_H), Image.LANCZOS)
    d = ImageDraw.Draw(img)
    cx = W // 2; y = 140
    y = draw_lines(d, cx, y, BOOK_TITLES[b], SCH, 58, FRAME_INK, FRAME_TEXT_W) + 4
    y = draw_lines(d, cx, y, title_of(b, idx), SCH, 50, FRAME_GOLD, FRAME_TEXT_W) + 24
    divider(d, cx, y, FRAME_GOLD); y += 36
    avail = frame_avail(b, idx)
    body_h = layout_h(text, SCH, size, FRAME_TEXT_W)
    draw_lines(d, cx, y+max(0,(avail-body_h)/2), text, SCH, size, FRAME_INK, FRAME_TEXT_W)
    y += avail
    if b == 0:
        divider(d, cx, y+8, FRAME_GOLD)
        draw_lines(d, cx, y+40, items[idx][1], SCH, 34, FRAME_GOLD, 540)
    footer = "مكتبتي الإسلامية" + (f"  —  بطاقة {page} من {npages}" if npages > 1 else "")
    draw_lines(d, cx, FRAME_H-215, footer, SCH, 30, FRAME_MUTED, 540)
    return img

def frame_sample(b, idx, name):
    pages, size, h = frame_pages_of(b, idx)
    print(f"إطار {BOOK_TITLES[b]} / {title_of(b,idx)[:40]}: بطاقات={len(pages)} خط={size} ارتفاع={h}")
    for i, pg in enumerate(pages, 1):
        img = draw_frame_card(b, idx, pg, size, i, len(pages))
        suffix = f"-{i}" if len(pages) > 1 else ""
        img.save(OUT / f"{name}{suffix}.png")
    return len(pages), size, h

if __name__ == "__main__":
    sample(0, 12, "Maktabati-Card-Hadith-Short")     # الحديث 13 قصير
    sample(0, 1, "Maktabati-Card-Hadith-Long")       # الحديث 2 أطول حديث
    sample(2, 66, "Maktabati-Card-Tawhid-Long")      # أطول باب في التوحيد
    sample(5, 1, "Maktabati-Card-Tuhfa")             # باب النون الساكنة
    sample(0, 0, "Maktabati-Card-Hadith-1")          # الحديث الأول
    frame_sample(0, 12, "Maktabati-Card-Frame-Hadith-Short")  # الحديث 13 بالإطار
    frame_sample(0, 1, "Maktabati-Card-Frame-Hadith-Long")    # الحديث 2 بالإطار
    frame_sample(0, 3, "Maktabati-Card-Frame-Hadith-4")       # الحديث 4: كان مضغوطًا بخط 42 في 1.10
    frame_sample(5, 1, "Maktabati-Card-Frame-Tuhfa")          # باب تحفة بالإطار
