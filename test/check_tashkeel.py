#!/usr/bin/env python3
"""اختبار: نزع التشكيل من النص المشكول يعيد النص السابق حرفيًا (بعد نزع تشكيله الجزئي)،
والبحث بلا تشكيل يجد النص المشكول بنفس منطق normalize في البرنامج."""
import re, sys, json
from pathlib import Path
ROOT = Path(__file__).resolve().parent.parent
OLD = ROOT / "test/content-1.4-expected.json"
NEW = ROOT / "app/src/main/java/com/djlal/maktabati/Content.java"
DIAC = re.compile(r"[ً-ٰٟـ]")
def items(p):
    src = p.read_text(encoding="utf-8")
    return re.findall(r'h\("((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\)', src)
def strip(s): return DIAC.sub("", s)
def normalize(s):  # نفس منطق MainActivity.normalize
    out = []
    for c in s:
        if "ً" <= c <= "ٟ" or c in "ٰـ": continue
        c = {"إ":"ا","أ":"ا","آ":"ا","ة":"ه","ى":"ي","ؤ":"و","ئ":"ي"}.get(c, c)
        out.append(c)
    return "".join(out)
old = [tuple(x) for x in json.loads(OLD.read_text(encoding="utf-8"))]
new = items(NEW)
assert len(old) == len(new) == 42, (len(old), len(new))
bad = 0
for i, ((ot, os_), (nt, ns)) in enumerate(zip(old, new), 1):
    for label, a, b in (("المتن", ot, nt), ("المصدر", os_, ns)):
        if strip(a) != strip(b):
            bad += 1
            print(f"فرق في الحديث {i} ({label}):")
            print("  قديم:", strip(a))
            print("  جديد:", strip(b))
    # كل كلمة في المتن المشكول فيها حركة واحدة على الأقل عدا ألفاظ قصيرة؟
    words = [w for w in re.split(r"\s+", nt) if re.search(r"[ء-ي]", w)]
    bare = [w for w in words if not DIAC.search(w)]
    if bare: print(f"تنبيه الحديث {i}: كلمات بلا أي تشكيل: {bare}")
# بحث بلا تشكيل
for q, idx in [("انما الاعمال بالنيات", 0), ("لا تغضب", 15), ("الطهور شطر الايمان", 22),
               ("حرمت الظلم على نفسي", 23), ("عنان السماء", 41)]:
    assert normalize(q) in normalize(new[idx][0]), (q, idx)
print("بحث بلا تشكيل: ناجح (5 أمثلة)")
if bad: sys.exit(f"فشل: {bad} فرقًا في الحروف")
print("نزع التشكيل: 42/42 متنًا ومصدرًا مطابقة للنص السابق حرفيًا، صفر فروق")
