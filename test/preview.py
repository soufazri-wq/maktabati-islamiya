#!/usr/bin/env python3
"""معاينة شاشات مكتبتي الإسلامية 1.7 بحجم هاتف (720x1612، كثافة 2) وبالخط الفعلي:
هوية لونية لكل كتاب: بطاقات المكتبة السبعة متميزة نهارًا وليلًا، وقائمة وقراءة بلون كتابهما."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import re

W, H, D = 720, 1612, 2.0
FONTS = Path.home() / "workspace/maktabati-app/app/src/main/assets/fonts"
def F(name, sp): return ImageFont.truetype(str(FONTS / name), int(sp * D))
AM, AB, CB, SCH = "Amiri-Regular.ttf", "Amiri-Bold.ttf", "Cairo-Bold.ttf", "ScheherazadeNew-Medium.ttf"

src = (Path.home() / "workspace/maktabati-app/app/src/main/java/com/djlal/maktabati/Content.java").read_text(encoding="utf-8")
items = re.findall(r'h\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', src)
assert len(items) == 42, len(items)
bsrc = (Path.home() / "workspace/maktabati-app/app/src/main/java/com/djlal/maktabati/Books.java").read_text(encoding="utf-8") + (Path.home() / "workspace/maktabati-app/app/src/main/java/com/djlal/maktabati/Books2.java").read_text(encoding="utf-8")
def book_sections(name):
    start = bsrc.index("Section[] " + name)
    end = bsrc.index("\n    };", start)
    return [(t, d, x.replace("\\n", " ")) for t, d, x in
            re.findall(r's\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', bsrc[start:end])]
usool, tawhid = book_sections("USOOL"), book_sections("TAWHID")
qawaid, nawaqid = book_sections("QAWAID"), book_sections("NAWAQID")
tuhfa, shurut = book_sections("TUHFA"), book_sections("SHURUT")
adhkar, bayquni = book_sections("ADHKAR"), book_sections("BAYQUNI")
ilbiri, ajrumiyya = book_sections("ILBIRI"), book_sections("AJRUMIYYA")
wasitiyya = book_sections("WASITIYYA")
waraqat, unwan = book_sections("WARAQAT"), book_sections("UNWAN")
rahbiyya, tahawiyya = book_sections("RAHBIYYA"), book_sections("TAHAWIYYA")
bulugh, zad = book_sections("BULUGH"), book_sections("ZAD")
mutafaq, afrad = book_sections("MUTAFAQ"), book_sections("AFRAD")
alfiyya = book_sections("ALFIYYA")
assert len(usool) == 12 and len(tawhid) == 67, (len(usool), len(tawhid))

LIGHT = dict(bg=(246,241,227), card=(255,252,244), ink=(28,41,37), muted=(100,108,99),
             emerald=(10,92,69), navy=(13,42,63), gold=(156,120,30), goldsoft=(205,176,102),
             border=(226,215,186), soon=(240,234,217), soonink=(116,110,92), track=(230,220,196), shadow=(216,205,178))
NIGHT = dict(bg=(9,23,33), card=(18,40,53), ink=(244,237,219), muted=(176,188,178),
             emerald=(20,128,98), navy=(8,30,44), gold=(236,202,99), goldsoft=(150,124,58),
             border=(46,74,92), soon=(14,34,46), soonink=(158,169,160), track=(34,58,74), shadow=(4,12,18))

# هوية لونية لكل كتاب كما في MainActivity.BOOK_COLORS (غامق، أفتح)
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
ON_BOOK, ON_DESC, ON_AUTHOR = (247,243,227), (236,231,215), (242,214,150)
def mix(c, t, k): return tuple(round(c[i] + (t[i] - c[i]) * k) for i in range(3))
def bdeep(pal, b): return mix(BOOK_COLORS[b][0], (0,0,0), .32) if pal is NIGHT else BOOK_COLORS[b][0]
def blight(pal, b): return mix(BOOK_COLORS[b][1], (0,0,0), .32) if pal is NIGHT else BOOK_COLORS[b][1]
def baccent(pal, b): return mix(BOOK_COLORS[b][1], (255,255,255), .45) if pal is NIGHT else BOOK_COLORS[b][0]

def grad_card(d, x, y, w, h, c_right, c_left, outline, shadow):
    from PIL import Image as _Im
    grad = _Im.new("RGB", (int(w), int(h)))
    gd = ImageDraw.Draw(grad)
    for i in range(int(w)):
        gd.line([(i, 0), (i, h)], fill=mix(c_left, c_right, i / w))
    mask = _Im.new("L", (int(w), int(h)), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, w - 1, h - 1], radius=int(18 * D), fill=255)
    d.rounded_rectangle([x + 2, y + 5, x + w + 2, y + h + 5], radius=int(18 * D), fill=shadow)
    d._image.paste(grad, (int(x), int(y)), mask)
    d.rounded_rectangle([x, y, x + w, y + h], radius=int(18 * D), outline=outline, width=2)

def book_card(d, pal, x, y, w, b, title, author, desc, prog=None):
    spine = int(9 * D)
    inner_w = w - spine - int(29 * D)
    desc_lines = wrap(d, desc, F(AM, 16), inner_w)
    author_lines = wrap(d, author, F(AB, 16), inner_w)
    h = int(16 * D) + int(27 * D * 1.3) + int(2 * D) + int(len(author_lines) * 16 * D * 1.3) + int(6 * D) \
        + int(len(desc_lines) * 16 * D * 1.45) \
        + (int(10 * D) + int(16 * D * 1.3) + int(6 * D) + int(8 * D) if prog else 0) \
        + int(14 * D) + int(54 * D) + int(16 * D)
    grad_card(d, x, y, w, h, bdeep(pal, b), blight(pal, b),
              mix(blight(pal, b), ON_AUTHOR, .35), pal["shadow"])
    # كعب الكتاب على اليمين، مقصوص بحواف البطاقة المدوّرة
    from PIL import Image as _Im2
    _layer = _Im2.new("RGB", (int(w), int(h)), mix(blight(pal, b), ON_AUTHOR, .45))
    _mask = _Im2.new("L", (int(w), int(h)), 0)
    _md = ImageDraw.Draw(_mask)
    _md.rounded_rectangle([0, 0, w - 1, h - 1], radius=int(18 * D), fill=255)
    _md.rectangle([0, 0, w - spine, h], fill=0)
    d._image.paste(_layer, (int(x), int(y)), _mask)
    d.rounded_rectangle([x, y, x + w, y + h], radius=int(18 * D),
                        outline=mix(blight(pal, b), ON_AUTHOR, .35), width=2)
    tx = x + w - spine - int(13 * D)
    yy = y + int(16 * D)
    yy = rtext(d, tx, yy, title, F(AB, 27), ON_BOOK)
    yy = para(d, tx, yy + int(2 * D), author, F(AB, 16), ON_AUTHOR, inner_w, 1.3)
    yy = para(d, tx, yy + int(6 * D), desc, F(AM, 16), ON_DESC, inner_w)
    if prog:
        done, total, unit = prog
        yy = rtext(d, tx, yy + int(10 * D), f"تقدّمك في الكتاب: وصلت إلى {unit} {done} من {total}",
                   F(AB, 16), ON_BOOK)
        progress(d, pal, x + int(16 * D), yy + int(6 * D), inner_w, done, total,
                 fill=ON_AUTHOR, track=mix(blight(pal, b), (255,255,255), .28))
        yy += int(6 * D) + int(8 * D)
    button(d, x + int(16 * D), yy + int(14 * D), inner_w, "افتح الكتاب واقرأ",
           ON_BOOK, bdeep(pal, b), 20, h_dp=54)
    return h

def wrap(d, text, font, maxw):
    lines, cur = [], ""
    for w in text.split():
        t = (cur + " " + w).strip()
        if d.textlength(t, font=font, direction="rtl", language="ar") > maxw and cur:
            lines.append(cur); cur = w
        else: cur = t
    if cur: lines.append(cur)
    return lines

def rtext(d, x_right, y, text, font, fill, lh=1.3):
    d.text((x_right, y), text, font=font, fill=fill, anchor="ra", direction="rtl", language="ar")
    return y + font.size * lh

def para(d, x_right, y, text, font, fill, maxw, lh=1.45):
    for ln in wrap(d, text, font, maxw):
        y = rtext(d, x_right, y, ln, font, fill, lh)
    return y

def ctext(d, cx, y, text, font, fill, lh=1.3):
    d.text((cx, y), text, font=font, fill=fill, anchor="ma", direction="rtl", language="ar")
    return y + font.size * lh

def cpara(d, cx, y, text, font, fill, maxw, lh=1.45):
    for ln in wrap(d, text, font, maxw):
        y = ctext(d, cx, y, ln, font, fill, lh)
    return y

def card(d, x, y, w, h, fill, outline, shadow=(216,205,178)):
    d.rounded_rectangle([x + 2, y + 5, x + w + 2, y + h + 5], radius=int(18 * D), fill=shadow)
    d.rounded_rectangle([x, y, x + w, y + h], radius=int(18 * D), fill=fill, outline=outline, width=2)

def button(d, x, y, w, label, fill, color, sp=18, outline=None, h_dp=52):
    h = int(h_dp * D)
    d.rounded_rectangle([x, y, x + w, y + h], radius=int(14 * D), fill=fill, outline=outline, width=2)
    f = F(AB, sp)
    tw = d.textlength(label, font=f, direction="rtl", language="ar")
    assert tw < w - 14, f"button label overflow: {label} {tw} > {w}"
    d.text((x + w / 2, y + h / 2), label, font=f, fill=color, anchor="mm", direction="rtl", language="ar")
    return y + h

def header(d, pal, title, subtitle, night_label=None, book=None):
    """ترويسة مدمجة كما في 1.2."""
    x, w = int(16 * D), W - int(32 * D)
    top = int(16 * D)
    sub_lines = wrap(d, subtitle, F(AM, 16), w - int(32 * D) - (int(120 * D) if night_label else 0))
    h = int(14 * D) + int(24 * D * 1.3) + int(4 * D) + int(len(sub_lines) * 16 * D * 1.3) + int(14 * D)
    c_right, c_left = (bdeep(pal, book), blight(pal, book)) if book is not None else (pal["navy"], pal["emerald"])
    for i in range(w):
        k = i / w  # من اليمين الغامق إلى اليسار الأفتح
        d.line([(x + i, top), (x + i, top + h)], fill=mix(c_left, c_right, k))
    d.rounded_rectangle([x, top, x + w, top + h], radius=int(18 * D),
                        outline=mix(c_left, ON_AUTHOR, .35) if book is not None else pal["goldsoft"], width=2)
    y = top + int(14 * D)
    if night_label:
        bw = int(104 * D)
        button(d, x + int(16 * D), y, bw, night_label, (247, 243, 227), pal["navy"], 16, h_dp=44)
    rtext(d, x + w - int(16 * D), y, title, F(AB, 24), (247, 243, 227))
    yy = y + int(24 * D * 1.3) + int(4 * D)
    for ln in sub_lines:
        yy = rtext(d, x + w - int(16 * D), yy, ln, F(AM, 16), (236, 202, 99))
    return top + h

def progress(d, pal, x, y, w, done, total, book=None, fill=None, track=None):
    h = int(8 * D)
    d.rounded_rectangle([x, y, x + w, y + h], radius=int(4 * D), fill=track or pal["track"])
    fw = int(w * done / total)
    if fw > 0:
        d.rounded_rectangle([x + w - fw, y, x + w, y + h], radius=int(4 * D),
                            fill=fill or (baccent(pal, book) if book is not None else pal["emerald"]))
    return y + h

def divider(d, pal, x, y, w, book=None):
    line = mix(pal["border"], baccent(pal, book), .5) if book is not None else pal["goldsoft"]
    dia = baccent(pal, book) if book is not None else pal["gold"]
    cy = y + int(6 * D)
    d.line([(x, cy), (x + w // 2 - int(16 * D), cy)], fill=line, width=2)
    d.line([(x + w // 2 + int(16 * D), cy), (x + w, cy)], fill=line, width=2)
    cx = x + w / 2; r = int(5 * D)
    d.polygon([(cx, cy - r), (cx + r, cy), (cx, cy + r), (cx - r, cy)], fill=dia)
    return y + int(12 * D)

FEATURED = [
    (1, "الأصول الثلاثة وأدلتها", "للإمام محمد بن عبد الوهاب رحمه الله",
     "متن مختصر في الأصول التي يجب على كل مسلم معرفتها: معرفة ربه ودينه ونبيه محمد صلى الله عليه وسلم، في 12 قسمًا بأدلتها، وهو أول ما يبدأ به طالب العلم.", (4, 12, "القسم")),
    (0, "الأربعون النووية", "للإمام النووي رحمه الله",
     "أحاديث جامعة في قواعد الإسلام وآدابه، وهي 42 حديثًا بمتنها كاملًا وراويها ومصدرها، مع قراءة صوتية لكل حديث من مصدرها الرسمي.", (7, 42, "الحديث")),
    (2, "كتاب التوحيد", "الذي هو حق الله على العبيد — للإمام محمد بن عبد الوهاب رحمه الله",
     "كتاب في تحقيق التوحيد الذي هو حق الله على العبيد، وبيان ما يناقضه من الشرك ووسائله، في مدخل و66 بابًا بأدلتها ومسائلها.", None),
]
SERIES = [
    (7, "الأذكار والآداب", "جمع وترتيب الشيخ د. عبد المحسن القاسم حفظه الله",
     "أذكار وآداب من الكتاب والسنة لليوم والليلة: الصباح والمساء والنوم والاستيقاظ وغيرها، في 143 بابًا مشكولة كاملة، وهو المستوى التمهيدي يبدأ به طالب العلم.", None),
    (3, "القواعد الأربع", "للإمام محمد بن عبد الوهاب رحمه الله",
     "أربع قواعد من كتاب الله يعرف بها طالب العلم التوحيد والشرك والشفاعة، في مقدمة وأربع قواعد بأدلتها، مشكولة كاملة.", None),
    (4, "نواقض الإسلام", "للإمام محمد بن عبد الوهاب رحمه الله",
     "عشرة نواقض هي أعظم ما ينقض إسلام العبد ويخرجه من دينه، في مقدمة وعشرة نواقض وخاتمة بأدلتها، مشكولة كاملة.", None),
    (5, "تحفة الأطفال والغلمان", "في تجويد القرآن — للشيخ سليمان الجمزوري رحمه الله",
     "منظومة في تجويد القرآن: أحكام النون الساكنة والتنوين والميم الساكنة والمدود، في 9 أبواب بأبياتها مشكولة كاملة.", None),
    (6, "شروط الصلاة وأركانها وواجباتها", "للإمام محمد بن عبد الوهاب رحمه الله",
     "شروط الصلاة التسعة وأركانها الأربعة عشر وواجباتها الثمانية بأدلتها، في 8 أقسام مشكولة كاملة.", None),
    (8, "منظومة البيقوني", "في مصطلح الحديث — لعمر بن محمد البيقوني رحمه الله",
     "منظومة في مصطلح الحديث: الصحيح والحسن والضعيف وأنواع علوم الحديث في أربعة وثلاثين بيتًا مشكولة كاملة.", None),
    (9, "منظومة الإلبيري", "تائية في الزهد والوعظ — لأبي إسحاق الإلبيري رحمه الله",
     "تائية في الزهد والوعظ وتذكير النفس بفناء العمر وطلب العلم، بأبياتها مشكولة كاملة.", None),
    (10, "المقدمة الآجرومية", "في النحو — لابن آجروم الصنهاجي رحمه الله",
     "متن مختصر في علم النحو: الكلام والإعراب وعلاماته والمرفوعات والمنصوبات والمخفوضات، في 26 بابًا مشكولة كاملة.", None),
    (11, "العقيدة الواسطية", "لشيخ الإسلام ابن تيمية رحمه الله",
     "عقيدة أهل السنة والجماعة في الإيمان بالله وأسمائه وصفاته والملائكة والكتب والرسل واليوم الآخر والقدر، في 14 قسمًا مشكولة كاملة.", None),
    (12, "الورقات", "في أصول الفقه — لإمام الحرمين الجويني رحمه الله",
     "متن مختصر في أصول الفقه: أقسام الكلام والأمر والنهي والعام والخاص والإجماع والأخبار والقياس والاجتهاد، في 19 قسمًا مشكولة كاملة، وهو من المستوى الرابع.", None),
    (13, "عنوان الحكم", "منظومة في الحكم والآداب — لأبي الفتح البستي رحمه الله",
     "منظومة نونية في الحكم والآداب وتهذيب النفس وحسن الخلق، بأبياتها مشكولة كاملة، وهي من المستوى الرابع.", None),
    (14, "المنظومة الرحبية", "في علم الفرائض — لمحمد بن علي الرحبي رحمه الله",
     "منظومة في علم الفرائض: أسباب الميراث والوارثون والفروض والتعصيب والحجب وتصحيح المسائل، في 26 بابًا بأبياتها مشكولة كاملة، وهي من المستوى الرابع.", None),
    (15, "العقيدة الطحاوية", "لأبي جعفر الطحاوي رحمه الله",
     "عقيدة أهل السنة والجماعة على مذهب أبي حنيفة وصاحبيه في التوحيد والصفات والإيمان والقدر والصحابة، في 18 قسمًا مشكولة كاملة، وهي من المستوى الرابع.", None),
    (16, "بلوغ المرام", "من أدلة الأحكام — للحافظ ابن حجر العسقلاني رحمه الله",
     "أحاديث الأحكام مرتبة على أبواب الفقه مع بيان من أخرجها، وهي 1351 حديثًا بمقدمة المؤلف مشكولة كاملة، وهو من المستوى الخامس.", None),
    (17, "زاد المستقنع", "في اختصار المقنع — لشرف الدين الحجاوي رحمه الله",
     "متن في الفقه الحنبلي مختصر من المقنع: من كتاب الطهارة إلى كتاب الإقرار، في 287 بابًا وفصلًا مشكولة كاملة، وهو من المستوى الخامس.", None),
    (18, "ألفية ابن مالك", "الخلاصة في النحو — لابن مالك رحمه الله",
     "الخلاصة في النحو والصرف منظومة في ألف بيت وبيتين: من الكلام وما يتألف منه إلى الإدغام، في 82 بابًا بأبياتها مشكولة كاملة، وهي من المستوى الخامس.", None),
    (19, "الجامع لما في الصحيحين", "المتفق عليه — جمع وترتيب الشيخ د. عبد المحسن القاسم حفظه الله",
     "أحاديث الصحيحين التي اتفق الإمامان البخاري ومسلم على إخراجها، من غير تكرار، وهي 1693 حديثًا بأبوابها مشكولة كاملة، وهو من المستوى السادس.", None),
    (20, "أفراد البخاري ومسلم", "جمع وترتيب الشيخ د. عبد المحسن القاسم حفظه الله",
     "ما انفرد به صحيح البخاري عن مسلم ثم ما انفرد به صحيح مسلم عن البخاري، من غير تكرار، وهي 1728 حديثًا بأبوابها مشكولة كاملة، وهو من المستوى السادس.", None),
]

def home(pal, fname):
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, "مكتبتي الإسلامية", "متون طالب العلم دون إنترنت، وصوت الأربعين من مصدره الرسمي",
               "الليلي" if pal is LIGHT else "النهاري")
    x, w = int(16 * D), W - int(32 * D)
    # أكمل من حيث توقفت: بلون كتابه (الأربعون) لكن بشكلها المميز
    y += int(14 * D)
    h = int(196 * D); card(d, x, y, w, h, pal["card"], baccent(pal, 0), pal["shadow"])
    yy = y + int(14 * D)
    yy = rtext(d, x + w - int(16 * D), yy, "أكمل من حيث توقفت", F(AB, 21), baccent(pal, 0))
    yy = para(d, x + w - int(16 * D), yy + int(3 * D),
              "آخر موضع وصلت إليه في قراءتك، اضغط الزر لتعود إليه مباشرة.",
              F(AM, 16), pal["muted"], w - int(32 * D))
    yy = rtext(d, x + w - int(16 * D), yy + int(6 * D), "الأربعون النووية — الحديث 7 من 42", F(AB, 19), pal["ink"])
    yy = progress(d, pal, x + int(16 * D), yy + int(6 * D), w - int(32 * D), 7, 42, book=0)
    button(d, x + int(16 * D), yy + int(12 * D), w - int(32 * D), "أكمل القراءة", bdeep(pal, 0), (255, 255, 255), 19)
    y += h + int(14 * D)
    # المفضلة بلون الأربعين
    h = int(150 * D); card(d, x, y, w, h, pal["card"], mix(pal["border"], baccent(pal, 0), .45), pal["shadow"])
    yy = y + int(14 * D)
    yy = rtext(d, x + w - int(16 * D), yy, "أحاديثي المفضلة", F(AB, 21), baccent(pal, 0))
    yy = para(d, x + w - int(16 * D), yy + int(3 * D),
              "الأحاديث التي اخترتها مفضلة لتعود إليها بسرعة، وعددها الآن 3.",
              F(AM, 16), pal["muted"], w - int(32 * D))
    button(d, x + int(16 * D), yy + int(10 * D), w - int(32 * D), "افتح المفضلة", bdeep(pal, 0), (255, 255, 255), 18)
    y += h + int(20 * D)
    y = rtext(d, x + w, y, "الكتب المبرزة", F(AB, 22), pal["emerald"] if pal is LIGHT else pal["gold"])
    y = divider(d, pal, x, y + int(4 * D), w) + int(10 * D)
    for b, title, author, desc, prog in FEATURED:
        if y > H - int(60 * D): break
        y += book_card(d, pal, x, y, w, b, title, author, desc, prog) + int(12 * D)
    im.save(fname); print(fname, "bottom", y, "/", H)

def featured_home(pal, fname):
    """المكتبة بعد تمرير خفيف: الكتب المبرزة الثلاثة بألوانها كاملة."""
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, "مكتبتي الإسلامية", "متون طالب العلم دون إنترنت، وصوت الأربعين من مصدره الرسمي",
               "الليلي" if pal is LIGHT else "النهاري")
    x, w = int(16 * D), W - int(32 * D)
    y += int(20 * D)
    y = rtext(d, x + w, y, "الكتب المبرزة", F(AB, 22), pal["emerald"] if pal is LIGHT else pal["gold"])
    y = divider(d, pal, x, y + int(4 * D), w) + int(10 * D)
    for b, title, author, desc, prog in FEATURED:
        y += book_card(d, pal, x, y, w, b, title, author, desc, prog) + int(12 * D)
    im.save(fname); print(fname, "bottom", y, "/", H)

def snippet(t):
    for p in ["قال رسول الله صلى الله عليه وسلم: «", "قال رسول الله صلى الله عليه وسلم: "]:
        if t.startswith(p): t = t[len(p):]; break
    return " ".join(t.split()[:9]) + "…"

def list_screen(pal, fname):
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, "الأربعون النووية", "42 حديثًا للإمام النووي رحمه الله")
    x, w = int(16 * D), W - int(32 * D)
    y += int(14 * D)
    bw = (w - int(10 * D)) // 2
    button(d, x + w - bw, y, bw, "المكتبة", pal["card"], pal["ink"], 17, pal["border"])
    button(d, x, y, bw, "الليلي", pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(12 * D)
    d.rounded_rectangle([x, y, x + w, y + int(56 * D)], radius=int(14 * D),
                        fill=pal["card"], outline=pal["border"], width=2)
    d.text((x + w - int(16 * D), y + int(28 * D)), "ابحث بكلمة من الحديث أو باسم راويه…", font=F(AM, 18),
           fill=pal["muted"], anchor="rm", direction="rtl", language="ar")
    y += int(56 * D) + int(10 * D)
    for i in range(3):
        h = int(196 * D)
        card(d, x, y, w, h, pal["card"], pal["gold"] if i == 0 else pal["border"], pal["shadow"])
        cx, cy, r = x + w - int(14 * D) - int(24 * D), y + h // 2, int(24 * D)
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=pal["emerald"], outline=pal["goldsoft"], width=2)
        d.text((cx, cy), str(i + 1), font=F(CB, 20), fill=(255, 255, 255), anchor="mm")
        tx = cx - r - int(12 * D)
        yy = rtext(d, tx, y + int(10 * D), f"الحديث {i + 1}" + (" — في المفضلة" if i == 0 else ""), F(AB, 19), pal["gold"], 1.25)
        for ln in wrap(d, snippet(items[i][0]), F(SCH, 22), tx - x - int(14 * D))[:2]:
            yy = rtext(d, tx, yy + int(2 * D), ln, F(SCH, 22), pal["ink"], 1.85)
        para(d, tx, yy + int(2 * D), items[i][1], F(SCH, 17), pal["muted"], tx - x - int(14 * D), 1.85)
        y += h + int(10 * D)
    im.save(fname); print(fname)

def reader(pal, idx, fname):
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, f"الحديث {idx + 1}",
               f"من الأربعين النووية — {idx + 1} من 42")
    x, w = int(16 * D), W - int(32 * D)
    y = progress(d, pal, x, y + int(10 * D), w, idx + 1, 42) + int(12 * D)
    # صف أدوات متوافق الارتفاع، نص سطر واحد
    labels = ["القائمة", "تكبير", "تصغير", "الليلي" if pal is LIGHT else "النهاري"]
    bw = (w - int(24 * D)) // 4
    for i, lab in enumerate(labels):
        bx = x + w - (i + 1) * bw - i * int(8 * D)
        button(d, bx, y, bw, lab, pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(8 * D)
    labels2 = [("في المفضلة", pal["gold"], (255, 255, 255) if pal is LIGHT else pal["navy"]),
               ("نسخ الحديث", pal["card"], pal["ink"]),
               ("مشاركة", pal["card"], pal["ink"])]
    bw2 = (w - int(16 * D)) // 3
    for i, (lab, fill, col) in enumerate(labels2):
        bx = x + w - (i + 1) * bw2 - i * int(8 * D)
        button(d, bx, y, bw2, lab, fill, col, 17, pal["border"] if i else None)
    y += int(52 * D) + int(14 * D)
    text, source = items[idx]
    lines = wrap(d, text, F(SCH, 30), w - int(76 * D))
    src_lines = wrap(d, source, F(SCH, 21), w - int(76 * D))
    ph = int(18 * D) + int(len(lines) * 30 * D * 1.85) + int(16 * D) + int(12 * D) \
        + int(10 * D) + int(16 * D * 1.3) + int(4 * D) + int(len(src_lines) * 21 * D * 1.85) + int(18 * D)
    card(d, x + int(2 * D), y, w - int(4 * D), ph, pal["card"], pal["border"], pal["shadow"])
    yy = y + int(18 * D)
    for ln in lines:
        if yy > y + ph - int(120 * D): break
        yy = ctext(d, x + w / 2, yy, ln, F(SCH, 30), pal["ink"], 1.85)
    yy = divider(d, pal, x + int(20 * D), yy + int(16 * D), w - int(40 * D))
    yy = ctext(d, x + w / 2, yy + int(10 * D), "راوي الحديث ومصدره", F(AB, 16), pal["gold"])
    cpara(d, x + w / 2, yy + int(4 * D), source, F(SCH, 21), pal["gold"], w - int(76 * D), 1.85)
    by = H - int(16 * D) - int(56 * D)
    bw3 = (w - int(12 * D)) // 2
    button(d, x + w - bw3, by, bw3, "الحديث السابق", pal["emerald"], (255, 255, 255), 19, h_dp=56)
    button(d, x, by, bw3, "الحديث التالي", pal["emerald"], (255, 255, 255), 19, h_dp=56)
    im.save(fname); print(fname, "lines", len(lines), "card bottom", y + ph, "bar", by)

def tawhid_list(pal, fname):
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, "كتاب التوحيد", "مدخل و66 بابًا للإمام محمد بن عبد الوهاب رحمه الله")
    x, w = int(16 * D), W - int(32 * D)
    y += int(14 * D)
    bw = (w - int(10 * D)) // 2
    button(d, x + w - bw, y, bw, "المكتبة", pal["card"], pal["ink"], 17, pal["border"])
    button(d, x, y, bw, "الليلي", pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(12 * D)
    d.rounded_rectangle([x, y, x + w, y + int(56 * D)], radius=int(14 * D),
                        fill=pal["card"], outline=pal["border"], width=2)
    d.text((x + w - int(16 * D), y + int(28 * D)), "ابحث بكلمة من النص أو من عنوان الباب…", font=F(AM, 18),
           fill=pal["muted"], anchor="rm", direction="rtl", language="ar")
    y += int(56 * D) + int(10 * D)
    for i in range(3):
        title, desc, text = tawhid[i]
        snip = " ".join(text.split()[:9]) + "…"
        h = int(210 * D)
        card(d, x, y, w, h, pal["card"], pal["border"], pal["shadow"])
        cx, cy, r = x + w - int(14 * D) - int(24 * D), y + h // 2, int(24 * D)
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=pal["emerald"], outline=pal["goldsoft"], width=2)
        d.text((cx, cy), str(i + 1), font=F(CB, 20), fill=(255, 255, 255), anchor="mm")
        tx = cx - r - int(12 * D)
        yy = y + int(10 * D)
        for ln in wrap(d, title, F(AB, 19), tx - x - int(14 * D))[:2]:
            yy = rtext(d, tx, yy, ln, F(AB, 19), pal["gold"], 1.25)
        for ln in wrap(d, snip, F(SCH, 22), tx - x - int(14 * D))[:2]:
            yy = rtext(d, tx, yy + int(2 * D), ln, F(SCH, 22), pal["ink"], 1.85)
        rtext(d, tx, yy + int(2 * D), f"الباب {i + 1} من 67 — اضغط للقراءة", F(AM, 15), pal["muted"])
        y += h + int(10 * D)
    im.save(fname); print(fname)

def book_reader(pal, sec, book_title, unit, idx, total, fname, prev_label, next_label, book=2):
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    title, desc, text = sec
    sub = f"الباب {idx} من {total - 1} — {title}" if book_title == "كتاب التوحيد" and idx > 0 else f"{unit} {idx + 1} من {total} — {title}"
    y = header(d, pal, book_title, sub, book=book)
    x, w = int(16 * D), W - int(32 * D)
    y = progress(d, pal, x, y + int(10 * D), w, idx + 1, total, book=book) + int(12 * D)
    labels = ["القائمة", "تكبير", "تصغير", "الليلي" if pal is LIGHT else "النهاري"]
    bw = (w - int(24 * D)) // 4
    for i, lab in enumerate(labels):
        button(d, x + w - (i + 1) * bw - i * int(8 * D), y, bw, lab, pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(8 * D)
    bw2 = (w - int(8 * D)) // 2
    button(d, x + w - bw2, y, bw2, "نسخ النص", pal["card"], pal["ink"], 17, pal["border"])
    button(d, x, y, bw2, "مشاركة", pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(14 * D)
    ph = H - y - int(90 * D)
    card(d, x + int(2 * D), y, w - int(4 * D), ph, pal["card"], mix(pal["border"], baccent(pal, book), .55), pal["shadow"])
    yy = y + int(18 * D)
    yy = cpara(d, x + w / 2, yy, title, F(SCH, 26), baccent(pal, book), w - int(76 * D), 1.5)
    yy = cpara(d, x + w / 2, yy + int(4 * D), desc, F(AM, 15), pal["muted"], w - int(76 * D), 1.4)
    yy = divider(d, pal, x + int(20 * D), yy + int(12 * D), w - int(40 * D), book=book) + int(12 * D)
    for ln in wrap(d, text, F(SCH, 30), w - int(76 * D)):
        if yy > y + ph - int(70 * D): break
        yy = ctext(d, x + w / 2, yy, ln, F(SCH, 30), pal["ink"], 1.85)
    by = H - int(16 * D) - int(56 * D)
    bw3 = (w - int(12 * D)) // 2
    button(d, x + w - bw3, by, bw3, prev_label, bdeep(pal, book), (255, 255, 255), 19, h_dp=56)
    button(d, x, by, bw3, next_label, bdeep(pal, book), (255, 255, 255), 19, h_dp=56)
    im.save(fname); print(fname)

def audio_reader(pal, idx, fname):
    """1.5: بطاقة الحديث المشكول أولًا، وبطاقة الاستماع تحتها."""
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, f"الحديث {idx + 1}", f"من الأربعين النووية — {idx + 1} من 42")
    x, w = int(16 * D), W - int(32 * D)
    y = progress(d, pal, x, y + int(10 * D), w, idx + 1, 42) + int(12 * D)
    labels = ["القائمة", "تكبير", "تصغير", "الليلي"]
    bw = (w - int(24 * D)) // 4
    for i, lab in enumerate(labels):
        button(d, x + w - (i + 1) * bw - i * int(8 * D), y, bw, lab, pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(8 * D)
    labels2 = [("مفضلة", pal["card"], pal["ink"]), ("نسخ الحديث", pal["card"], pal["ink"]),
               ("مشاركة", pal["card"], pal["ink"])]
    bw2 = (w - int(16 * D)) // 3
    for i, (lab, fill, col) in enumerate(labels2):
        button(d, x + w - (i + 1) * bw2 - i * int(8 * D), y, bw2, lab, fill, col, 17, pal["border"])
    y += int(52 * D) + int(14 * D)
    # أولًا: بطاقة الحديث المشكول كاملة مع راويه ومصدره
    text, source = items[idx]
    lines = wrap(d, text, F(SCH, 30), w - int(40 * D))
    src_lines = wrap(d, source, F(SCH, 21), w - int(40 * D))
    ph = int(18 * D) + int(len(lines) * 30 * D * 1.85) + int(16 * D) + int(12 * D) \
        + int(10 * D) + int(16 * D * 1.3) + int(4 * D) + int(len(src_lines) * 21 * D * 1.85) + int(18 * D)
    card(d, x + int(2 * D), y, w - int(4 * D), ph, pal["card"], pal["border"], pal["shadow"])
    yy = y + int(18 * D)
    for ln in lines:
        yy = ctext(d, x + w / 2, yy, ln, F(SCH, 30), pal["ink"], 1.85)
    yy = divider(d, pal, x + int(20 * D), yy + int(16 * D), w - int(40 * D))
    yy = ctext(d, x + w / 2, yy + int(10 * D), "راوي الحديث ومصدره", F(AB, 16), pal["gold"])
    cpara(d, x + w / 2, yy + int(4 * D), source, F(SCH, 21), pal["gold"], w - int(40 * D), 1.85)
    y += ph + int(14 * D)
    # تحتها: بطاقة الاستماع
    ah = H - y - int(90 * D)
    card(d, x, y, w, ah, pal["card"], pal["gold"], pal["shadow"])
    yy = y + int(14 * D)
    yy = rtext(d, x + w - int(16 * D), yy, f"استمع إلى الحديث {idx + 1}", F(AB, 21), pal["emerald"])
    if ah < int(300 * D):  # بقية البطاقة بالتمرير كما في البرنامج
        by = H - int(16 * D) - int(56 * D)
        bw3 = (w - int(12 * D)) // 2
        button(d, x + w - bw3, by, bw3, "الحديث السابق", pal["emerald"], (255, 255, 255), 19, h_dp=56)
        button(d, x, by, bw3, "الحديث التالي", pal["emerald"], (255, 255, 255), 19, h_dp=56)
        im.save(fname); print(fname, "hadith card first, audio title below (scroll for rest)")
        return
    yy = para(d, x + w - int(16 * D), yy + int(3 * D),
              "القراءة الصوتية: عبد الحميد بن عبد الله القريو، من موقع الشيخ د. عبد المحسن القاسم — نسخة الحواشي: يقرأ المتن وحواشيه، لا المتن وحده.",
              F(AM, 15), pal["muted"], w - int(32 * D), 1.45)
    yy = para(d, x + w - int(16 * D), yy + int(3 * D),
              "المباشر والتنزيل بإنترنت من المصدر الرسمي وحده، وبعد التنزيل تستمع دون إنترنت.",
              F(AM, 15), pal["muted"], w - int(32 * D), 1.45)
    yy = button(d, x + int(16 * D), yy + int(12 * D), w - int(32 * D), "استمع الآن",
                pal["emerald"], (255, 255, 255), 20, h_dp=54)
    sy = yy + int(18 * D)
    d.line([(x + int(20 * D), sy), (x + w - int(20 * D), sy)], fill=pal["track"], width=6)
    d.ellipse([x + w - int(28 * D), sy - int(8 * D), x + w - int(12 * D), sy + int(8 * D)], fill=pal["emerald"])
    yy = ctext(d, x + w / 2, sy + int(12 * D), "0:00 / 0:00", F(CB, 15), pal["muted"])
    bw4 = (w - int(32 * D) - int(8 * D)) // 2
    yy += int(10 * D)
    if yy + int(52 * D) < y + ah:
        button(d, x + w - int(16 * D) - bw4, yy, bw4, "تنزيل هذا الحديث", pal["card"], pal["ink"], 17, pal["border"])
        button(d, x + int(16 * D), yy, bw4, "تنزيل الكتاب كاملًا", pal["card"], pal["ink"], 17, pal["border"])
    by = H - int(16 * D) - int(56 * D)
    bw3 = (w - int(12 * D)) // 2
    button(d, x + w - bw3, by, bw3, "الحديث السابق", pal["emerald"], (255, 255, 255), 19, h_dp=56)
    button(d, x, by, bw3, "الحديث التالي", pal["emerald"], (255, 255, 255), 19, h_dp=56)
    im.save(fname); print(fname, "hadith card first, audio below; hadith lines", len(lines))



def generic_list(pal, fname, title, subtitle, secs, unit, book=5):
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, title, subtitle, book=book)
    x, w = int(16 * D), W - int(32 * D)
    y += int(14 * D)
    bw = (w - int(10 * D)) // 2
    button(d, x + w - bw, y, bw, "المكتبة", pal["card"], pal["ink"], 17, pal["border"])
    button(d, x, y, bw, "الليلي", pal["card"], pal["ink"], 17, pal["border"])
    y += int(52 * D) + int(12 * D)
    d.rounded_rectangle([x, y, x + w, y + int(56 * D)], radius=int(14 * D),
                        fill=pal["card"], outline=mix(pal["border"], baccent(pal, book), .45), width=2)
    d.text((x + w - int(16 * D), y + int(28 * D)), f"ابحث بكلمة من النص أو من عنوان {unit}…",
           font=F(AM, 18), fill=pal["muted"], anchor="rm", direction="rtl", language="ar")
    y += int(56 * D) + int(10 * D)
    for i in range(min(4, len(secs))):
        t, desc, text = secs[i]
        snip = " ".join(text.split()[:9]) + "…"
        h = int(210 * D)
        card(d, x, y, w, h, pal["card"], mix(pal["border"], baccent(pal, book), .35), pal["shadow"])
        cx, cy, r = x + w - int(14 * D) - int(24 * D), y + h // 2, int(24 * D)
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=bdeep(pal, book), outline=pal["goldsoft"], width=2)
        d.text((cx, cy), str(i + 1), font=F(CB, 20), fill=(255, 255, 255), anchor="mm")
        tx = cx - r - int(12 * D)
        yy = y + int(10 * D)
        for ln in wrap(d, t, F(SCH, 21), tx - x - int(14 * D))[:2]:
            yy = rtext(d, tx, yy, ln, F(SCH, 21), baccent(pal, book), 1.45)
        for ln in wrap(d, snip, F(SCH, 22), tx - x - int(14 * D))[:2]:
            yy = rtext(d, tx, yy + int(2 * D), ln, F(SCH, 22), pal["ink"], 1.85)
        rtext(d, tx, yy + int(2 * D), f"{unit} {i + 1} من {len(secs)} — اضغط للقراءة", F(AM, 15), pal["muted"])
        y += h + int(10 * D)
    im.save(fname); print(fname)

def series_home(pal, fname):
    """المكتبة بعد التمرير: قسم متون طالب العلم بالكتب الأربعة وبطاقة البيان المتقطعة الحد."""
    im = Image.new("RGB", (W, H), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, "مكتبتي الإسلامية", "متون طالب العلم دون إنترنت، وصوت الأربعين من مصدره الرسمي",
               "الليلي" if pal is LIGHT else "النهاري")
    x, w = int(16 * D), W - int(32 * D)
    y += int(20 * D)
    y = rtext(d, x + w, y, "متون طالب العلم", F(AB, 22), pal["emerald"] if pal is LIGHT else pal["gold"])
    y = divider(d, pal, x, y + int(4 * D), w) + int(10 * D)
    for b, title, author, desc, prog in SERIES:
        y += book_card(d, pal, x, y, w, b, title, author, desc, prog) + int(12 * D)
    # بطاقة بيان السلسلة بحد متقطع
    txt1 = "سلسلة متون مختصرة مرتبة بمستويات متدرجة في العقيدة والحديث والفقه والنحو وغيرها، يحفظها طالب العلم مستوى بعد مستوى."
    txt2 = "المفعّل الآن اثنا عشر كتابًا من اثنين وعشرين: الأذكار والآداب، والأصول الثلاثة، والقواعد الأربع، ونواقض الإسلام، والأربعون النووية، وتحفة الأطفال، وشروط الصلاة، وكتاب التوحيد، ومنظومة البيقوني، ومنظومة الإلبيري، والمقدمة الآجرومية، والعقيدة الواسطية، وكلها مشكولة. وبقية متون السلسلة بمستوياتها جميعًا تأتي في المراحل التالية إن شاء الله."
    l1 = wrap(d, txt1, F(AM, 17), w - int(32 * D)); l2 = wrap(d, txt2, F(AB, 17), w - int(32 * D))
    h = int(32 * D) + int(len(l1) * 17 * D * 1.45) + int(6 * D) + int(len(l2) * 17 * D * 1.45)
    if y + h < H:
        card(d, x, y, w, h, pal["soon"], pal["soon"], pal["shadow"])
        # حد متقطع تقريبي
        col = mix(pal["border"], pal["gold"], .4)
        for i in range(0, int(w), int(20 * D)):
            d.line([(x + i, y), (x + min(i + int(12 * D), w), y)], fill=col, width=2)
            d.line([(x + i, y + h), (x + min(i + int(12 * D), w), y + h)], fill=col, width=2)
        yy = y + int(16 * D)
        yy = para(d, x + w - int(16 * D), yy, txt1, F(AM, 17), pal["soonink"], w - int(32 * D))
        para(d, x + w - int(16 * D), yy + int(6 * D), txt2, F(AB, 17), pal["soonink"], w - int(32 * D))
        y += h
    im.save(fname); print(fname, "bottom", y, "/", H)

def all_books(pal, fname):
    """المكتبة كاملة في صورة طويلة: الكتب التسعة عشر بألوانها معًا للمقارنة."""
    TH = 12600
    im = Image.new("RGB", (W, TH), pal["bg"]); d = ImageDraw.Draw(im, "RGBA")
    y = header(d, pal, "مكتبتي الإسلامية", "متون طالب العلم دون إنترنت، وصوت الأربعين من مصدره الرسمي",
               "الليلي" if pal is LIGHT else "النهاري")
    x, w = int(16 * D), W - int(32 * D)
    y += int(20 * D)
    y = rtext(d, x + w, y, "الكتب المبرزة", F(AB, 22), pal["emerald"] if pal is LIGHT else pal["gold"])
    y = divider(d, pal, x, y + int(4 * D), w) + int(10 * D)
    for b, title, author, desc, prog in FEATURED:
        y += book_card(d, pal, x, y, w, b, title, author, desc, prog) + int(12 * D)
    y += int(10 * D)
    y = rtext(d, x + w, y, "متون طالب العلم", F(AB, 22), pal["emerald"] if pal is LIGHT else pal["gold"])
    y = divider(d, pal, x, y + int(4 * D), w) + int(10 * D)
    for b, title, author, desc, prog in SERIES:
        y += book_card(d, pal, x, y, w, b, title, author, desc, prog) + int(12 * D)
    im.crop((0, 0, W, min(TH, int(y + int(16 * D))))).save(fname)
    print(fname, "bottom", y)


out = Path.home() / "workspace/your_files"
all_books(LIGHT, out / "Maktabati-Preview-AllBooks-1.16.png")
generic_list(LIGHT, out / "Maktabati-Preview-List-Mutafaq-1.16.png",
             "الجامع لما في الصحيحين", f"{len(mutafaq)} حديثًا مما اتفق عليه البخاري ومسلم رحمهما الله",
             mutafaq, "الحديث", book=19)
book_reader(LIGHT, mutafaq[0], "الجامع لما في الصحيحين", "الحديث", 0, len(mutafaq),
            out / "Maktabati-Preview-Reader-Mutafaq-1.16.png",
            "الحديث السابق", "الحديث التالي", book=19)
print("previews done")
