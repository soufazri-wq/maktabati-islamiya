#!/usr/bin/env python3
"""اختبار كتب 1.15 السبعة (الورقات، عنوان الحكم، الرحبية، الطحاوية،
بلوغ المرام، زاد المستقنع، ألفية ابن مالك): نزع التشكيل من نصوص Books.java يعطي حروف المصدر المشكول نفسه
المحفوظة في content-1.15-expected.json حرفيًا — صفر فروق — وتغطية التشكيل
100% من الكلمات، وبحث بلا تشكيل يجد النص المشكول بمنطق normalize البرنامج."""
import json, re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DIAC = re.compile(r"[\u064b-\u0655\u0670\u0640]")
def strip_diac(s): return DIAC.sub("", s)
def normalize(s):
    s = strip_diac(s)
    return (s.replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
             .replace("ى", "ي").replace("ة", "ه").replace("ؤ", "و")
             .replace("ئ", "ي"))

bsrc = (ROOT / "app/src/main/java/com/djlal/maktabati/Books.java").read_text(encoding="utf-8")
def sections(name):
    a = bsrc.index("Section[] " + name); b = bsrc.index("\n    };", a)
    return [(t, d, x.replace("\\n", "\n")) for t, d, x in
            re.findall(r's\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)',
                       bsrc[a:b])]

expected = json.loads((ROOT / "test/content-1.15-expected.json").read_text(encoding="utf-8"))
total = 0
for slug, name in [("waraqat", "WARAQAT"), ("unwan", "UNWAN"),
                   ("rahbiyya", "RAHBIYYA"), ("tahawiyya", "TAHAWIYYA"),
                   ("bulugh", "BULUGH"), ("zad", "ZAD"),
                   ("alfiyya", "ALFIYYA")]:
    secs = sections(name)
    exp = expected[slug]
    assert len(secs) == len(exp), (slug, len(secs), len(exp))
    words = vocal = 0
    for i, ((t, d, x), e) in enumerate(zip(secs, exp)):
        assert strip_diac(t) == e["title"], (slug, i, "title")
        assert strip_diac(x) == e["text"], (slug, i, "text")
        for w in re.split(r"\s+", x):
            if re.search(r"[\u0621-\u064a]", w):
                words += 1
                vocal += 1 if DIAC.search(w) else 0
    assert vocal == words, (slug, vocal, words)
    total += len(secs)
    print(f"{slug}: أقسام={len(secs)} نزع التشكيل صفر فروق، تغطية {vocal}/{words} = 100%")

# بحث بلا تشكيل يجد النص المشكول
samples = [("WARAQAT", "اصول الفقه"), ("UNWAN", "زيادة المرء"),
           ("RAHBIYYA", "اسباب الميراث"), ("TAHAWIYYA", "اعتقاد اهل السنة"),
           ("BULUGH", "الطهور ماؤه"), ("ZAD", "كتاب الطهارة"),
           ("ALFIYYA", "قال محمد هو ابن مالك")]
for name, q in samples:
    assert any(normalize(q) in normalize(t + " " + x) for t, d, x in sections(name)), (name, q)
print(f"نجح: {total} قسمًا جديدًا، صفر فروق بعد نزع التشكيل، والبحث بلا تشكيل يعمل")
