#!/usr/bin/env python3
"""اختبار تقسيم بطاقة الصورة (1.12): كل أحاديث الأربعين وأقسام الكتب
الاثني عشر في النمطين — لا بطاقة بخط دون الحد الأدنى 56، ولا نص يضيع عند
التقسيم (تتحقق منه دوال card_sample نفسها بتأكيداتها)."""
import card_sample as cs

assert cs.MIN_SIZE == 56
total = 0
for b in range(12):
    n = 42 if b == 0 else len(cs.BOOKS[b])
    max_f = max_c = 0
    for idx in range(n):
        pages_f, size_f, _ = cs.frame_pages_of(b, idx)
        pages_c, size_c, _ = cs.pages_of(b, idx)
        assert size_f >= cs.MIN_SIZE, (b, idx, "frame", size_f)
        assert size_c >= cs.MIN_SIZE, (b, idx, "color", size_c)
        assert pages_f and pages_c
        max_f = max(max_f, len(pages_f))
        max_c = max(max_c, len(pages_c))
        total += 1
    print(f"{cs.BOOK_TITLES[b]}: أقسام={n} أقصى بطاقات إطار={max_f} لون={max_c}")

for idx, label in [(1, "الحديث 2 أطول حديث"), (3, "الحديث 4 كان مضغوطًا"),
                   (12, "الحديث 13 قصير")]:
    pf, sf, _ = cs.frame_pages_of(0, idx)
    pc, sc, _ = cs.pages_of(0, idx)
    print(f"{label}: إطار بطاقات={len(pf)} خط={sf} | لون بطاقات={len(pc)} خط={sc}")
print(f"نجح: {total} قسمًا في النمطين، لا خط دون {cs.MIN_SIZE} ولا نص مفقود")
