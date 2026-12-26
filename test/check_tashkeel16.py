#!/usr/bin/env python3
"""اختبار 1.6: نزع التشكيل من الأصول والتوحيد المشكولين يعطي حروف 1.5 نفسها،
والبحث بلا تشكيل يجد النص المشكول، وتغطية التشكيل في الكتب الستة."""
import json, re, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DIACRITICS = re.compile(r"[\u064b-\u065f\u0670\u06d6-\u06ed\u0640]")

def strip(s):
    return DIACRITICS.sub("", s)

def parse_books():
    s = (ROOT / "app/src/main/java/com/djlal/maktabati/Books.java").read_text(encoding="utf-8")
    out = {}
    for name in ["USOOL", "TAWHID", "QAWAID", "NAWAQID", "TUHFA", "SHURUT"]:
        start = s.index("Section[] " + name)
        end = s.index("\n    };", start)
        lits = re.findall(r'"((?:\\.|[^"\\])*)"', s[start:end])
        vals = [x.replace("\\n", "\n").replace('\\"', '"').replace("\\\\", "\\") for x in lits]
        assert len(vals) % 3 == 0, (name, len(vals))
        out[name] = [{"title": vals[i], "desc": vals[i+1], "text": vals[i+2]}
                     for i in range(0, len(vals), 3)]
    return out

def normalize(s):
    s = strip(s)
    for a, b in [("إ", "ا"), ("أ", "ا"), ("آ", "ا"), ("ة", "ه"), ("ى", "ي"), ("ؤ", "و"), ("ئ", "ي")]:
        s = s.replace(a, b)
    return s

# تصحيحات أخطاء نسخ ظاهرة في متن 1.5 (موثقة في README): تُطبق على المرجع قبل المقارنة
CORRECTIONS = [
    ("قام جل آخر", "قام رجل آخر"), ("عكاشة 1»", "عكاشة»"),
    ("بريدة بن الخصيب", "بريدة بن الحصيب"), ("سهل بن عمرو", "سهيل بن عمرو"),
    ("فقال لهك يا عم", "فقال له: يا عم"), ("اه كلامه", "انتهى كلامه"),
    ("الثالثةعشرة", "الثالثة عشرة"), (": كر من", ": ذكر من"),
    ("ضغفه", "ضعفه"), ("الدينارر", "الدينار"), ("عبد الرازق", "عبد الرزاق"),
    ("رض ي الله", "رضي الله"), ("أعمال بني آدم بني«أخرجه", "أعمال بني آدم». أخرجه"),
    ("فيالها", "فيا لها"), ("وياله", "ويا له"), ("ستطول، بك", "ستطول بك"),
    ("ومعرفه بطلانها", "ومعرفة بطلانها"), ("ما العضة؟", "ما العضه؟"),
    ("ما شاء الله وحد ه»", "ما شاء الله وحده»"),
    ("لا يجيب المضطر إلى الله", "لا يجيب المضطر إلا الله"),
    ("فأعطاك الله (المال؟", "فأعطاك الله المال؟"),
]
def corrected(s):
    s = strip(s)
    for a, b in CORRECTIONS:
        s = s.replace(a, b)
    return s

books = parse_books()
base = json.loads((ROOT / "test/content-1.5-expected.json").read_text(encoding="utf-8"))
fails = 0
for key, name in [("usool", "USOOL"), ("tawhid", "TAWHID")]:
    old, new = base[key], books[name]
    assert len(old) == len(new), (name, len(old), len(new))
    for i, (o, n) in enumerate(zip(old, new)):
        for f in ["title", "text"]:
            if corrected(o[f]) != strip(n[f]):
                fails += 1
                print(f"DIFF {name}[{i}].{f}")
        if o["desc"] != n["desc"]:
            fails += 1
            print(f"DESC DIFF {name}[{i}]")
    print(name, len(new), "sections compared")

# تغطية التشكيل: نسبة الكلمات العربية الحاملة علامة تشكيل واحدة على الأقل
for name, arr in books.items():
    words = [w for x in arr for w in re.split(r"\s+", x["title"] + " " + x["text"]) if re.search(r"[\u0621-\u064a]", w)]
    vocal = [w for w in words if DIACRITICS.search(w)]
    bare = [w for w in words if not DIACRITICS.search(w)]
    print(name, "words", len(words), "vocalized", f"{100*len(vocal)/max(len(words),1):.1f}%",
          "bare sample", bare[:12])

# بحث بلا تشكيل
tests = [("TAWHID", "فضل التوحيد"), ("USOOL", "الحنيفية ملة إبراهيم"),
         ("QAWAID", "الشفاعة"), ("NAWAQID", "نواقض"), ("TUHFA", "النون الساكنة"),
         ("SHURUT", "شروط الصلاة")]
for name, q in tests:
    hit = any(normalize(q) in normalize(x["title"] + " " + x["text"]) for x in books[name])
    print("search", name, q, "found" if hit else "NOT FOUND")
    if not hit:
        fails += 1

print("FAILURES", fails)
sys.exit(1 if fails else 0)
