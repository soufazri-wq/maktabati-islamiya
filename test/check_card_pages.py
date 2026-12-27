#!/usr/bin/env python3
"""اختبار تقسيم بطاقة الصورة (1.13): كل أحاديث الأربعين وأقسام الكتب
الواحد والعشرين في النمط الواحد الفاتح — لا بطاقة بخط دون الحد الأدنى 62،
ولا نص يضيع عند التقسيم (تتحقق منه دوال card_sample بتأكيداتها)."""
import card_sample as cs

assert cs.MIN_SIZE == 62
total = 0
for b in range(21):
    n = 42 if b == 0 else len(cs.BOOKS[b])
    max_p = 0
    for idx in range(n):
        pages, size, _ = cs.pages_of(b, idx)
        assert size >= cs.MIN_SIZE, (b, idx, size)
        assert pages
        max_p = max(max_p, len(pages))
        total += 1
    print(f"{cs.BOOK_TITLES[b]}: أقسام={n} أقصى بطاقات={max_p}")

for idx, label in [(1, "الحديث 2 أطول حديث"), (3, "الحديث 4"),
                   (6, "الحديث 7 قصير كالرسمة")]:
    p, s, h = cs.pages_of(0, idx)
    print(f"{label}: بطاقات={len(p)} خط={s} ارتفاع={h}")
print(f"نجح: {total} قسمًا، لا خط دون {cs.MIN_SIZE} ولا نص مفقود")
