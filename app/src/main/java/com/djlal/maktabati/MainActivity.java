package com.djlal.maktabati;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// مكتبتي الإسلامية 1.15 — المستويان الرابع والخامس: الورقات وعنوان
// الحكم والرحبية والطحاوية وبلوغ المرام وزاد المستقنع وألفية ابن مالك،
// فصار المفعّل تسعة عشر كتابًا من اثنين وعشرين وبقي المستوى السادس.
// قائمة الكتاب الكبير (بلوغ المرام 1596 حديثًا) بسقف مئة صف مبني وزر
// «عرض المزيد» وبحث مؤخر وذاكرة نصوص مطبّعة حتى لا يتجمد الهاتف.
// و1.14 بطاقة تحديث عند فتح البرنامج كما في مصحف
// سفيان ومواقيت الصلاة: فحص update.json في مستودعه عند كل فتح، وإن
// وُجدت نسخة أحدث انبثقت بطاقة بأسلوب البرنامج بزر «حدّث الآن» ينزّل
// النسخة داخله بتقدّم 0-100% وزر إيقاف ثم شاشة تثبيت أندرويد، و«لاحقًا»
// يخفيها حتى الفتح التالي. دون إنترنت يفتح عاديًا بصمت. و1.13: بطاقة
// الصورة نمط واحد اعتمده سفيان من رسمة:
// خلفية فاتحة سادة من لون الكتاب، حواف صغيرة في الزوايا الأربع فقط،
// وخط أكبر لا ينزل عن 62 والطويل يُقسّم بطاقات مرقمة. حُذف نمطا الإطار
// المزخرف ولون الكتاب الغامق ومبدّلهما. وبطاقة نص القراءة حشوتها صغيرة
// حتى تقترب الكتابة من حدودها بطلب سفيان.
// زر «بطاقة صورة» في صفحة القراءة: النسخ النصي يحمل
// الحروف والتشكيل فقط لا الخط، وفيسبوك يعرض النص بخطه، فالبرنامج يرسم النص
// صورة PNG بخط Scheherazade New Medium نفسه ولون كتابه وتُشارك أو تُحفظ صورةً.
// هوية 1.7 اللونية لكل كتاب كما هي، والنصوص والتشكيل والصوت دون تغيير.
// اثنا عشر كتابًا مفعّلًا كاملًا مشكولًا بنفس أسلوب 1.2/1.3 (1.12: الأذكار
// والآداب ومتون المستوى الثالث الأربعة)،
// وصوت الأربعين (نسخة الحواشي) بقراءة عبد الحميد بن عبد الله القريو من موقع
// الشيخ د. عبد المحسن القاسم الرسمي: تشغيل مباشر من رابط المصدر وتنزيل داخلي
// للاستماع دون إنترنت، دون إعادة توزيع الملفات. إذن الإنترنت لهذا
// ولفحص التحديث وتنزيله، وإذن طلب التثبيت لشاشة تثبيت النسخة الجديدة.
public class MainActivity extends Activity {
    // الكتب: 0 الأربعون، 1 الأصول، 2 التوحيد، 3 القواعد، 4 النواقض، 5 التحفة،
    // 6 شروط الصلاة، 7 الأذكار والآداب، 8 البيقوني، 9 الإلبيري، 10 الآجرومية،
    // 11 الواسطية، 12 الورقات، 13 عنوان الحكم، 14 الرحبية، 15 الطحاوية،
    // 16 بلوغ المرام، 17 زاد المستقنع، 18 ألفية ابن مالك.
    // فهارس الكتب السابقة ثابتة حتى لا تتغير ألوانها وعلاماتها.
    private static final String[] BOOK_TITLES = {
            "الأربعون النووية", "الأصول الثلاثة وأدلتها", "كتاب التوحيد",
            "القواعد الأربع", "نواقض الإسلام", "تحفة الأطفال والغلمان",
            "شروط الصلاة وأركانها وواجباتها", "الأذكار والآداب",
            "منظومة البيقوني", "منظومة الإلبيري", "المقدمة الآجرومية",
            "العقيدة الواسطية", "الورقات", "عنوان الحكم",
            "المنظومة الرحبية", "العقيدة الطحاوية", "بلوغ المرام",
            "زاد المستقنع", "ألفية ابن مالك",
            "الجامع لما في الصحيحين", "أفراد البخاري ومسلم"};
    private static final String[] BOOK_AUTHORS = {
            "للإمام النووي رحمه الله",
            "للإمام محمد بن عبد الوهاب رحمه الله",
            "الذي هو حق الله على العبيد — للإمام محمد بن عبد الوهاب رحمه الله",
            "للإمام محمد بن عبد الوهاب رحمه الله",
            "للإمام محمد بن عبد الوهاب رحمه الله",
            "في تجويد القرآن — للشيخ سليمان الجمزوري رحمه الله",
            "للإمام محمد بن عبد الوهاب رحمه الله",
            "جمع وترتيب الشيخ د. عبد المحسن القاسم حفظه الله",
            "في مصطلح الحديث — لعمر بن محمد البيقوني رحمه الله",
            "تائية في الزهد والوعظ — لأبي إسحاق الإلبيري رحمه الله",
            "في النحو — لابن آجروم الصنهاجي رحمه الله",
            "لشيخ الإسلام ابن تيمية رحمه الله",
            "في أصول الفقه — لإمام الحرمين الجويني رحمه الله",
            "منظومة في الحكم والآداب — لأبي الفتح البستي رحمه الله",
            "في علم الفرائض — لمحمد بن علي الرحبي رحمه الله",
            "لأبي جعفر الطحاوي رحمه الله",
            "من أدلة الأحكام — للحافظ ابن حجر العسقلاني رحمه الله",
            "في اختصار المقنع — لشرف الدين الحجاوي رحمه الله",
            "الخلاصة في النحو — لابن مالك رحمه الله",
            "المتفق عليه — جمع وترتيب الشيخ د. عبد المحسن القاسم حفظه الله",
            "جمع وترتيب الشيخ د. عبد المحسن القاسم حفظه الله"};
    private static final String[] BOOK_UNITS = {
            "الحديث", "القسم", "الباب", "القسم", "القسم", "الباب", "القسم",
            "الباب", "القسم", "القسم", "الباب", "القسم",
            "القسم", "القسم", "الباب", "القسم", "الحديث", "الباب", "الباب",
            "الحديث", "الحديث"};
    // ذيل سطر وصف قائمة الكتاب بعد عدد أقسامه، لكل كتاب مؤلفه.
    private static final String[] BOOK_SUBTITLE_TAILS = {
            " حديثًا للإمام النووي رحمه الله، مع صوت لكل حديث",
            " أقسام للإمام محمد بن عبد الوهاب رحمه الله",
            " بابًا للإمام محمد بن عبد الوهاب رحمه الله",
            " أقسام للإمام محمد بن عبد الوهاب رحمه الله",
            " أقسام للإمام محمد بن عبد الوهاب رحمه الله",
            " أبواب للشيخ سليمان الجمزوري رحمه الله",
            " أقسام للإمام محمد بن عبد الوهاب رحمه الله",
            " بابًا من أذكار الكتاب والسنة وآدابهما",
            " أقسام في مصطلح الحديث للبيقوني رحمه الله",
            " أقسام في الزهد والوعظ للإلبيري رحمه الله",
            " بابًا في النحو لابن آجروم رحمه الله",
            " قسمًا في عقيدة أهل السنة لابن تيمية رحمه الله",
            " قسمًا في أصول الفقه لإمام الحرمين الجويني رحمه الله",
            " أقسام في الحكم والآداب لأبي الفتح البستي رحمه الله",
            " بابًا في علم الفرائض للرحبي رحمه الله",
            " قسمًا في عقيدة أهل السنة للطحاوي رحمه الله",
            " حديثًا في أدلة الأحكام للحافظ ابن حجر رحمه الله",
            " بابًا في الفقه الحنبلي للحجاوي رحمه الله",
            " بابًا في النحو والصرف لابن مالك رحمه الله",
            " حديثًا مما اتفق عليه البخاري ومسلم رحمهما الله",
            " حديثًا مما انفرد به البخاري أو مسلم رحمهما الله"};
    // lastIndex مفتاح الأربعين القديم يبقى كما هو حتى لا تضيع علامة سفيان.
    private static final String[] BOOK_LAST_KEYS = {
            "lastIndex", "last_usul", "last_tawhid", "last_qawaid",
            "last_nawaqid", "last_tuhfa", "last_shurut", "last_adhkar",
            "last_bayquni", "last_ilbiri", "last_ajrumiyya", "last_wasitiyya",
            "last_waraqat", "last_unwan", "last_rahbiyya", "last_tahawiyya",
            "last_bulugh", "last_zad", "last_alfiyya",
            "last_mutafaq", "last_afrad"};

    // هوية لونية ثابتة لكل كتاب بترتيب فهرسه أعلاه، لا تتغير بترتيب عرضه:
    // تدرج غامق كغلاف كتاب (من الغامق إلى الأفتح)، ونص عاجي فوقه بتباين محسوب.
    // الأربعون زمردي، الأصول كحلي، التوحيد عنّابي، القواعد عنبري،
    // النواقض بنفسجي هادئ، التحفة فيروزي، شروط الصلاة نحاسي.
    // ألوان كتب 1.12 الخمسة من اللوحة الجاهزة: الأذكار زيتوني، البيقوني
    // أردوازي، الإلبيري برقوقي، الآجرومية نيلي، الواسطية أخضر غابي.
    // ألوان كتب 1.15 السبعة: الورقات بترولي، عنوان الحكم وردي غامق،
    // الرحبية بنفسجي مزرق، الطحاوية برونزي، بلوغ المرام قرمزي،
    // زاد المستقنع أخضر مريمي، الألفية أخضر مزرق، لا يشبه أيٌّ منها جاره.
    private static final int[][] BOOK_COLORS = {
            {Color.rgb(8, 77, 55),   Color.rgb(11, 92, 69)},
            {Color.rgb(13, 47, 79),  Color.rgb(20, 74, 116)},
            {Color.rgb(84, 26, 40),  Color.rgb(116, 38, 55)},
            {Color.rgb(104, 64, 9),  Color.rgb(128, 82, 14)},
            {Color.rgb(59, 42, 99),  Color.rgb(82, 61, 133)},
            {Color.rgb(8, 74, 84),   Color.rgb(11, 94, 106)},
            {Color.rgb(110, 52, 26), Color.rgb(143, 72, 37)},
            {Color.rgb(66, 76, 24),  Color.rgb(88, 100, 34)},
            {Color.rgb(52, 64, 78),  Color.rgb(72, 88, 106)},
            {Color.rgb(92, 34, 74),  Color.rgb(122, 48, 98)},
            {Color.rgb(38, 52, 112), Color.rgb(54, 72, 148)},
            {Color.rgb(24, 84, 48),  Color.rgb(34, 110, 64)},
            {Color.rgb(0, 63, 92),   Color.rgb(0, 84, 120)},
            {Color.rgb(96, 28, 52),  Color.rgb(124, 40, 70)},
            {Color.rgb(46, 36, 110), Color.rgb(64, 52, 142)},
            {Color.rgb(84, 58, 20),  Color.rgb(110, 78, 28)},
            {Color.rgb(120, 16, 32), Color.rgb(150, 28, 46)},
            {Color.rgb(52, 74, 36),  Color.rgb(72, 98, 48)},
            {Color.rgb(0, 88, 76),   Color.rgb(0, 112, 96)},
            {Color.rgb(74, 44, 24),  Color.rgb(96, 60, 34)},
            {Color.rgb(38, 44, 52),  Color.rgb(56, 64, 74)}};
    // نصوص فوق بطاقات الكتب الملونة
    private static final int ON_BOOK = Color.rgb(247, 243, 227);
    private static final int ON_BOOK_DESC = Color.rgb(236, 231, 215);
    private static final int ON_BOOK_AUTHOR = Color.rgb(242, 214, 150);

    private SharedPreferences prefs;
    private Typeface amiri, amiriBold, cairoBold, scheh;
    private boolean night;
    private float fontSize;
    private int screen = 0; // 0 مكتبة، 1 قائمة، 2 قراءة، 3 مفضلة
    // سقف الصفوف المبنية في القائمة دفعة واحدة حتى لا يتجمد كتاب كبير
    // كبلوغ المرام، وزر «عرض المزيد» يرفعه. وذاكرة نصوص مطبّعة للبحث.
    private int listLimit = 100;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearch;
    private final Map<Integer, String[]> normalizedCache = new HashMap<Integer, String[]>();
    private int book = 0;
    private int current = 0;
    private String query = "";

    // ألوان: كحلي/زمردي/ذهبي/عاجي
    private int bg, card, ink, muted, emerald, navy, gold, goldSoft, border, soonBg, soonInk, fieldBg, trackBg;

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void palette() {
        if (night) {
            bg = Color.rgb(9, 23, 33); card = Color.rgb(18, 40, 53);
            ink = Color.rgb(244, 237, 219); muted = Color.rgb(176, 188, 178);
            emerald = Color.rgb(20, 128, 98); navy = Color.rgb(8, 30, 44);
            gold = Color.rgb(236, 202, 99); goldSoft = Color.rgb(150, 124, 58);
            border = Color.rgb(46, 74, 92);
            soonBg = Color.rgb(14, 34, 46); soonInk = Color.rgb(158, 169, 160);
            fieldBg = Color.rgb(18, 40, 53); trackBg = Color.rgb(34, 58, 74);
        } else {
            bg = Color.rgb(246, 241, 227); card = Color.rgb(255, 252, 244);
            ink = Color.rgb(28, 41, 37); muted = Color.rgb(100, 108, 99);
            emerald = Color.rgb(10, 92, 69); navy = Color.rgb(13, 42, 63);
            gold = Color.rgb(156, 120, 30); goldSoft = Color.rgb(205, 176, 102);
            border = Color.rgb(226, 215, 186);
            soonBg = Color.rgb(240, 234, 217); soonInk = Color.rgb(116, 110, 92);
            fieldBg = Color.rgb(255, 252, 244); trackBg = Color.rgb(230, 220, 196);
        }
    }

    private int mixColor(int c, int t, float k) {
        return Color.rgb(
                Math.round(Color.red(c) + (Color.red(t) - Color.red(c)) * k),
                Math.round(Color.green(c) + (Color.green(t) - Color.green(c)) * k),
                Math.round(Color.blue(c) + (Color.blue(t) - Color.blue(c)) * k));
    }

    /** لون الكتاب الغامق، وفي الليلي أعمق منه حتى لا يبهر. */
    private int bookDeep(int b) {
        int c = BOOK_COLORS[b % BOOK_COLORS.length][0];
        return night ? mixColor(c, Color.BLACK, 0.32f) : c;
    }

    /** الطرف الأفتح من تدرج لون الكتاب. */
    private int bookLight(int b) {
        int c = BOOK_COLORS[b % BOOK_COLORS.length][1];
        return night ? mixColor(c, Color.BLACK, 0.32f) : c;
    }

    /** لون الكتاب كنص أو حدّ فوق بطاقة فاتحة نهارًا وداكنة ليلًا، بتباين مقروء. */
    private int bookAccent(int b) {
        int c = BOOK_COLORS[b % BOOK_COLORS.length][1];
        return night ? mixColor(c, Color.WHITE, 0.45f)
                : BOOK_COLORS[b % BOOK_COLORS.length][0];
    }

    /** خلفية بطاقة الكتاب: تدرج لونه من اليمين الغامق إلى اليسار الأفتح. */
    private GradientDrawable bookGradient(int b) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT,
                new int[]{bookDeep(b), bookLight(b)});
        g.setCornerRadius(dp(18));
        g.setStroke(dp(1), mixColor(bookLight(b), ON_BOOK_AUTHOR, 0.35f));
        return g;
    }

    private GradientDrawable round(int fill, int stroke, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill); g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    private TextView text(String s, float sp, int color, Typeface tf, int gravity) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        t.setTypeface(tf); t.setGravity(gravity);
        t.setLineSpacing(0, 1.3f);
        t.setIncludeFontPadding(false);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        return t;
    }

    private Button button(String s, int fill, int color, float sp) {
        Button b = new Button(this);
        b.setText(s); b.setTextSize(sp); b.setTextColor(color);
        b.setTypeface(amiriBold); b.setAllCaps(false);
        b.setSingleLine(true);
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(fill, 0, 14));
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setMinHeight(dp(52));
        b.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return b;
    }

    private LinearLayout column(int pad) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = dp(top);
        return p;
    }

    private LinearLayout.LayoutParams weightLp(int marginStart, int heightDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(heightDp), 1f);
        p.setMarginStart(dp(marginStart));
        return p;
    }

    private String arNum(int n) { return String.valueOf(n); }

    /** بطاقة بظل خفيف وحواف موحدة. */
    private LinearLayout cardBox(int fill, int stroke) {
        LinearLayout c = column(16);
        c.setBackground(round(fill, stroke, 18));
        c.setElevation(dp(3));
        return c;
    }

    private View goldDivider() { return dividerColored(goldSoft, gold); }

    /** فاصل رقيق بمعيّن صغير في وسطه بلون الكتاب، زخرفة خفيفة لا تزحم. */
    private View dividerColored(int line, int diamondColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View l1 = new View(this); l1.setBackgroundColor(line);
        View l2 = new View(this); l2.setBackgroundColor(line);
        View diamond = new View(this);
        diamond.setBackgroundColor(diamondColor);
        diamond.setRotation(45f);
        row.addView(l1, new LinearLayout.LayoutParams(0, dp(1), 1f));
        LinearLayout.LayoutParams dp2 = new LinearLayout.LayoutParams(dp(7), dp(7));
        dp2.setMarginStart(dp(8)); dp2.setMarginEnd(dp(8));
        row.addView(diamond, dp2);
        row.addView(l2, new LinearLayout.LayoutParams(0, dp(1), 1f));
        return row;
    }

    private View progressBar(int done, int total) {
        return progressBar(done, total, -1, trackBg, null);
    }

    /** شريط تقدّم بلون الكتاب إن أُعطي رقمه، أو بلونين صريحين فوق بطاقة ملونة. */
    private View progressBar(int done, int total, int bookIdx, int trackColor, int[] fillColors) {
        LinearLayout track = new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        track.setBackground(round(trackColor, 0, 4));
        int d = Math.max(0, Math.min(done, total));
        if (d > 0) {
            View fill = new View(this);
            int[] cols = fillColors != null ? fillColors
                    : bookIdx >= 0 ? new int[]{bookAccent(bookIdx), bookLight(bookIdx)}
                    : new int[]{gold, emerald};
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT, cols);
            g.setCornerRadius(dp(4));
            fill.setBackground(g);
            track.addView(fill, new LinearLayout.LayoutParams(0, dp(8), d));
        }
        if (d < total) {
            View rest = new View(this);
            track.addView(rest, new LinearLayout.LayoutParams(0, dp(8), total - d));
        }
        return track;
    }

    // ---------- بيانات الكتب ----------
    private Books.Section[] sectionsOf(int b) {
        switch (b) {
            case 1: return Books.USOOL;
            case 2: return Books.TAWHID;
            case 3: return Books.QAWAID;
            case 4: return Books.NAWAQID;
            case 5: return Books.TUHFA;
            case 6: return Books.SHURUT;
            case 7: return Books.ADHKAR;
            case 8: return Books.BAYQUNI;
            case 9: return Books.ILBIRI;
            case 10: return Books.AJRUMIYYA;
            case 11: return Books.WASITIYYA;
            case 12: return Books.WARAQAT;
            case 13: return Books.UNWAN;
            case 14: return Books.RAHBIYYA;
            case 15: return Books.TAHAWIYYA;
            case 16: return Books.BULUGH;
            case 17: return Books.ZAD;
            case 18: return Books.ALFIYYA;
            case 19: return Books2.MUTAFAQ;
            default: return Books2.AFRAD;
        }
    }

    private int bookCount(int b) {
        if (b == 0) return Content.ITEMS.length;
        return sectionsOf(b).length;
    }

    private String sectionTitle(int b, int idx) {
        if (b == 0) return "الحديث " + arNum(idx + 1);
        return sectionsOf(b)[idx].title;
    }

    private String sectionText(int b, int idx) {
        if (b == 0) return Content.ITEMS[idx].text;
        return sectionsOf(b)[idx].text;
    }

    private String sectionDesc(int b, int idx) {
        if (b == 0) return Content.ITEMS[idx].source;
        return sectionsOf(b)[idx].desc;
    }

    private int lastOf(int b) {
        int v = prefs.getInt(BOOK_LAST_KEYS[b], -1);
        return (v >= 0 && v < bookCount(b)) ? v : -1;
    }

    // ---------- المفضلة (للأربعين كما كانت) ----------
    private Set<Integer> favs() {
        Set<Integer> s = new HashSet<Integer>();
        String raw = prefs.getString("favs", "");
        if (raw != null && raw.length() > 0) {
            for (String p : raw.split(",")) {
                try { s.add(Integer.parseInt(p.trim())); } catch (NumberFormatException ignored) { }
            }
        }
        return s;
    }

    private boolean isFav(int idx) { return favs().contains(idx); }

    private void toggleFav(int idx) {
        Set<Integer> s = favs();
        if (s.contains(idx)) s.remove(idx); else s.add(idx);
        StringBuilder b = new StringBuilder();
        for (Integer i : s) { if (b.length() > 0) b.append(','); b.append(i); }
        prefs.edit().putString("favs", b.toString()).apply();
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences("maktabati", MODE_PRIVATE);
        night = prefs.getBoolean("night", false);
        if (prefs.contains("fontSizeScheh")) {
            fontSize = prefs.getFloat("fontSizeScheh", 30f);
        } else {
            fontSize = Math.round(prefs.getFloat("fontSize", 25f) * 1.2f);
            prefs.edit().putFloat("fontSizeScheh", fontSize).apply();
        }
        amiri = Typeface.createFromAsset(getAssets(), "fonts/Amiri-Regular.ttf");
        amiriBold = Typeface.createFromAsset(getAssets(), "fonts/Amiri-Bold.ttf");
        cairoBold = Typeface.createFromAsset(getAssets(), "fonts/Cairo-Bold.ttf");
        // وزن Medium الرسمي: أعرض قليلًا من العادي كما طلب سفيان، دون ثقل Bold.
        scheh = Typeface.createFromAsset(getAssets(), "fonts/ScheherazadeNew-Medium.ttf");
        installCrashReporter();
        showHome();
        maybeCheckUpdates();
    }

    private void installCrashReporter() {
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread t, Throwable e) {
                try {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    String s = sw.toString();
                    if (s.length() > 1200) s = s.substring(0, 1200);
                    prefs.edit().putString("crash", s).commit();
                } catch (Throwable ignored) { }
                if (prev != null) prev.uncaughtException(t, e);
            }
        });
    }

    private void frame(LinearLayout root) {
        palette();
        root.setBackgroundColor(bg);
        Window w = getWindow();
        w.setStatusBarColor(navy);
        w.setNavigationBarColor(bg);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(bg);
        sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sv.setFillViewport(true);
        sv.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    private LinearLayout header(String title, String subtitle, boolean withNight) {
        return header(title, subtitle, withNight, -1);
    }

    /** ترويسة مدمجة أنيقة: بلون الكتاب إن أُعطي رقمه، وإلا كحلي/زمردي المكتبة. */
    private LinearLayout header(String title, String subtitle, boolean withNight, int bookIdx) {
        LinearLayout h = column(16);
        h.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT,
                bookIdx >= 0 ? new int[]{bookDeep(bookIdx), bookLight(bookIdx)}
                        : new int[]{navy, emerald});
        g.setCornerRadius(dp(18));
        g.setStroke(dp(1), bookIdx >= 0
                ? mixColor(bookLight(bookIdx), ON_BOOK_AUTHOR, 0.35f) : goldSoft);
        h.setBackground(g);
        h.setElevation(dp(3));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = text(title, 24, Color.rgb(247, 243, 227), amiriBold, Gravity.RIGHT);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (withNight) {
            Button nb = button(night ? "النهاري" : "الليلي",
                    Color.rgb(247, 243, 227), navy, 16);
            nb.setMinHeight(dp(44));
            nb.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { toggleNight(); }
            });
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(44));
            np.setMarginStart(dp(10));
            row.addView(nb, np);
        }
        h.addView(row);
        if (subtitle != null) {
            TextView s = text(subtitle, 16, Color.rgb(236, 202, 99), amiri, Gravity.RIGHT);
            h.addView(s, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 4));
        }
        return h;
    }

    private void toggleNight() {
        stopAudio();
        night = !night;
        prefs.edit().putBoolean("night", night).apply();
        if (screen == 0) showHome();
        else if (screen == 1) showList(book, false);
        else if (screen == 3) showList(0, true);
        else showReader(book, current);
    }

    private TextView sectionTitleView(String s) {
        return text(s, 22, night ? gold : emerald, amiriBold, Gravity.RIGHT);
    }

    // ---------- الشاشة الرئيسية: المكتبة ----------
    private void showHome() {
        stopAudio();
        screen = 0; palette();
        LinearLayout root = column(16);
        root.addView(header("مكتبتي الإسلامية",
                "متون طالب العلم دون إنترنت، وصوت الأربعين من مصدره الرسمي", true));

        String crash = prefs.getString("crash", null);
        if (crash != null) {
            LinearLayout c = cardBox(card, gold);
            c.addView(text("حدث عطل في المرة السابقة، هذا تقريره لأرسله لجود:", 16, ink, amiriBold, Gravity.RIGHT));
            TextView ct = text(crash, 13, muted, amiri, Gravity.RIGHT);
            ct.setTextDirection(View.TEXT_DIRECTION_LTR);
            c.addView(ct, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 6));
            Button ok = button("حسنًا", emerald, Color.WHITE, 16);
            ok.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    prefs.edit().remove("crash").apply(); showHome();
                }
            });
            c.addView(ok, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(52), 10));
            root.addView(c, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 14));
        }

        // أكمل من حيث توقفت: آخر كتاب قرأه، ولكل كتاب علامته الخاصة.
        int contBook = prefs.getInt("lastBook", 0);
        if (contBook < 0 || contBook >= BOOK_TITLES.length || lastOf(contBook) < 0) {
            contBook = -1;
            for (int b = 0; b < BOOK_TITLES.length; b++) if (lastOf(b) >= 0) { contBook = b; break; }
        }
        if (contBook >= 0) {
            final int cb = contBook;
            final int li = lastOf(cb);
            LinearLayout c = cardBox(card, bookAccent(cb));
            c.addView(text("أكمل من حيث توقفت", 21, bookAccent(cb), amiriBold, Gravity.RIGHT));
            c.addView(text("آخر موضع وصلت إليه في قراءتك، اضغط الزر لتعود إليه مباشرة.",
                    16, muted, amiri, Gravity.RIGHT),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 3));
            c.addView(text(BOOK_TITLES[cb] + " — " + BOOK_UNITS[cb] + " " + arNum(li + 1)
                            + " من " + arNum(bookCount(cb)),
                    19, ink, amiriBold, Gravity.RIGHT),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 8));
            c.addView(progressBar(li + 1, bookCount(cb), cb, trackBg, null),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 8));
            Button go = button("أكمل القراءة", bookDeep(cb), Color.WHITE, 19);
            go.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showReader(cb, li); }
            });
            c.addView(go, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(52), 12));
            root.addView(c, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 14));
        }

        // المفضلة
        int favCount = favs().size();
        LinearLayout fc = cardBox(card, mixColor(border, bookAccent(0), 0.45f));
        fc.addView(text("أحاديثي المفضلة", 21, bookAccent(0), amiriBold, Gravity.RIGHT));
        fc.addView(text(favCount > 0
                        ? "الأحاديث التي اخترتها مفضلة لتعود إليها بسرعة، وعددها الآن " + arNum(favCount) + "."
                        : "الأحاديث التي تختارها مفضلة أثناء قراءة الأربعين تجتمع هنا لتعود إليها بسرعة.",
                16, muted, amiri, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 3));
        if (favCount > 0) {
            Button fb = button("افتح المفضلة", bookDeep(0), Color.WHITE, 18);
            fb.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showList(0, true); }
            });
            fc.addView(fb, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(52), 12));
        }
        root.addView(fc, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 14));

        root.addView(sectionTitleView("الكتب المبرزة"), lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 20));
        root.addView(goldDivider(), lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 6));
        root.addView(bookCard(1,
                        "متن مختصر في الأصول التي يجب على كل مسلم معرفتها: معرفة ربه ودينه ونبيه محمد صلى الله عليه وسلم، في "
                                + arNum(bookCount(1)) + " قسمًا بأدلتها، وهو أول ما يبدأ به طالب العلم."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(0,
                        "أحاديث جامعة في قواعد الإسلام وآدابه، وهي " + arNum(bookCount(0))
                                + " حديثًا بمتنها كاملًا وراويها ومصدرها، مع قراءة صوتية لكل حديث من مصدرها الرسمي."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(2,
                        "كتاب في تحقيق التوحيد الذي هو حق الله على العبيد، وبيان ما يناقضه من الشرك ووسائله، في مدخل و"
                                + arNum(bookCount(2) - 1) + " بابًا بأدلتها ومسائلها."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));

        root.addView(sectionTitleView("متون طالب العلم"), lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 22));
        root.addView(goldDivider(), lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 6));
        root.addView(bookCard(7,
                        "أذكار وآداب من الكتاب والسنة لليوم والليلة: الصباح والمساء والنوم والاستيقاظ وغيرها، في "
                                + arNum(bookCount(7)) + " بابًا مشكولة كاملة، وهو المستوى التمهيدي يبدأ به طالب العلم."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(3,
                        "أربع قواعد من كتاب الله يعرف بها طالب العلم التوحيد والشرك والشفاعة، في مقدمة وأربع قواعد بأدلتها، مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(4,
                        "عشرة نواقض هي أعظم ما ينقض إسلام العبد ويخرجه من دينه، في مقدمة وعشرة نواقض وخاتمة بأدلتها، مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(5,
                        "منظومة في تجويد القرآن: أحكام النون الساكنة والتنوين والميم الساكنة والمدود، في "
                                + arNum(bookCount(5)) + " أبواب بأبياتها مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(6,
                        "شروط الصلاة التسعة وأركانها الأربعة عشر وواجباتها الثمانية بأدلتها، في "
                                + arNum(bookCount(6)) + " أقسام مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(8,
                        "منظومة في مصطلح الحديث: الصحيح والحسن والضعيف وأنواع علوم الحديث في أربعة وثلاثين بيتًا مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(9,
                        "تائية في الزهد والوعظ وتذكير النفس بفناء العمر وطلب العلم، بأبياتها مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(10,
                        "متن مختصر في علم النحو: الكلام والإعراب وعلاماته والمرفوعات والمنصوبات والمخفوضات، في "
                                + arNum(bookCount(10)) + " بابًا مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(11,
                        "عقيدة أهل السنة والجماعة في الإيمان بالله وأسمائه وصفاته والملائكة والكتب والرسل واليوم الآخر والقدر، في "
                                + arNum(bookCount(11)) + " قسمًا مشكولة كاملة."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(12,
                        "متن مختصر في أصول الفقه: أقسام الكلام والأمر والنهي والعام والخاص والإجماع والأخبار والقياس والاجتهاد، في "
                                + arNum(bookCount(12)) + " قسمًا مشكولة كاملة، وهو من المستوى الرابع."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(13,
                        "منظومة نونية في الحكم والآداب وتهذيب النفس وحسن الخلق، بأبياتها مشكولة كاملة، وهي من المستوى الرابع."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(14,
                        "منظومة في علم الفرائض: أسباب الميراث والوارثون والفروض والتعصيب والحجب وتصحيح المسائل، في "
                                + arNum(bookCount(14)) + " بابًا بأبياتها مشكولة كاملة، وهي من المستوى الرابع."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(15,
                        "عقيدة أهل السنة والجماعة على مذهب أبي حنيفة وصاحبيه في التوحيد والصفات والإيمان والقدر والصحابة، في "
                                + arNum(bookCount(15)) + " قسمًا مشكولة كاملة، وهي من المستوى الرابع."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(16,
                        "أحاديث الأحكام مرتبة على أبواب الفقه مع بيان من أخرجها، وهي "
                                + arNum(bookCount(16) - 1) + " حديثًا بمقدمة المؤلف مشكولة كاملة، وهو من المستوى الخامس."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(17,
                        "متن في الفقه الحنبلي مختصر من المقنع: من كتاب الطهارة إلى كتاب الإقرار، في "
                                + arNum(bookCount(17)) + " بابًا وفصلًا مشكولة كاملة، وهو من المستوى الخامس."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(18,
                        "الخلاصة في النحو والصرف منظومة في ألف بيت وبيتين: من الكلام وما يتألف منه إلى الإدغام، في "
                                + arNum(bookCount(18)) + " بابًا بأبياتها مشكولة كاملة، وهي من المستوى الخامس."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(19,
                        "أحاديث الصحيحين التي اتفق الإمامان البخاري ومسلم على إخراجها، من غير تكرار، وهي "
                                + arNum(bookCount(19)) + " حديثًا بأبوابها مشكولة كاملة، وهو من المستوى السادس."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        root.addView(bookCard(20,
                        "ما انفرد به صحيح البخاري عن مسلم ثم ما انفرد به صحيح مسلم عن البخاري، من غير تكرار، وهي "
                                + arNum(bookCount(20)) + " حديثًا بأبوابها مشكولة كاملة، وهو من المستوى السادس."),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        LinearLayout m = cardBox(soonBg, border);
        GradientDrawable dash = round(soonBg, 0, 18);
        dash.setStroke(dp(1), mixColor(border, gold, 0.4f), dp(6), dp(4));
        m.setBackground(dash);
        m.addView(text("سلسلة متون مختصرة مرتبة بمستويات متدرجة في العقيدة والحديث والفقه والنحو وغيرها، يحفظها طالب العلم مستوى بعد مستوى.",
                17, soonInk, amiri, Gravity.RIGHT));
        m.addView(text("المفعّل الآن واحد وعشرون كتابًا من اثنين وعشرين: التمهيدي والمستويات الأول والثاني والثالث والرابع والخامس كاملة، ومن السادس الجامع لما في الصحيحين وأفراد البخاري ومسلم، وكلها مشكولة. وبقي «الزوائد على الصحيحين» وحده، ولم يصدر بعد من الشيخ القاسم، فيُضاف عند صدوره إن شاء الله.",
                17, soonInk, amiriBold, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 6));
        root.addView(m, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));

        // نسختك الحالية وفحص يدوي للتحديثات أسفل المكتبة
        LinearLayout verRow = new LinearLayout(this);
        verRow.setOrientation(LinearLayout.HORIZONTAL);
        verRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        verRow.setGravity(Gravity.CENTER_VERTICAL);
        verRow.addView(text("نسختك الحالية " + currentVersionName(), 16,
                        muted, amiriBold, Gravity.RIGHT),
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final Button checkBtn = button("فحص التحديثات",
                mixColor(card, emerald, 0.20f), ink, 16);
        checkBtn.setMinHeight(dp(44));
        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                checkUpdatesManually(checkBtn);
            }
        });
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(44));
        cbLp.setMarginStart(dp(10));
        verRow.addView(checkBtn, cbLp);
        root.addView(verRow, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 16));

        frame(root);
    }

    /** بطاقة كتاب بخلفية لونه الثابت وكعب أفتح على يمينها كغلاف كتاب،
     *  ليميزها سفيان من النظرة الأولى. النص عاجي بتباين محسوب في الوضعين. */
    private LinearLayout bookCard(final int b, String desc) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.HORIZONTAL);
        outer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        outer.setBackground(bookGradient(b));
        outer.setElevation(dp(3));
        // كعب الكتاب: شريط بلون أقوى على جهة البداية (اليمين)، حوافه من جهته مدوّرة
        View spine = new View(this);
        GradientDrawable spineBg = new GradientDrawable();
        spineBg.setColor(mixColor(bookLight(b), ON_BOOK_AUTHOR, 0.45f));
        float r = dp(18);
        spineBg.setCornerRadii(new float[]{0, 0, r, r, r, r, 0, 0});
        spine.setBackground(spineBg);
        outer.addView(spine, new LinearLayout.LayoutParams(dp(9),
                LinearLayout.LayoutParams.MATCH_PARENT));
        LinearLayout c = column(16);
        c.setPadding(dp(16), dp(16), dp(13), dp(16));
        c.addView(text(BOOK_TITLES[b], 27, ON_BOOK, amiriBold, Gravity.RIGHT));
        c.addView(text(BOOK_AUTHORS[b], 16, ON_BOOK_AUTHOR, amiriBold, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 2));
        c.addView(text(desc, 16, ON_BOOK_DESC, amiri, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 6));
        int last = lastOf(b);
        if (last >= 0) {
            c.addView(text("تقدّمك في الكتاب: وصلت إلى " + BOOK_UNITS[b] + " " + arNum(last + 1)
                            + " من " + arNum(bookCount(b)),
                    16, ON_BOOK, amiriBold, Gravity.RIGHT),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 10));
            c.addView(progressBar(last + 1, bookCount(b), -1,
                            mixColor(bookLight(b), Color.WHITE, 0.28f),
                            new int[]{ON_BOOK_AUTHOR, ON_BOOK}),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 6));
        }
        Button open = button("افتح الكتاب واقرأ", ON_BOOK, bookDeep(b), 20);
        open.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { query = ""; showList(b, false); }
        });
        c.addView(open, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(54), 14));
        outer.addView(c, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return outer;
    }

    // ---------- قائمة الكتاب والبحث والمفضلة ----------
    private void showList(final int b, final boolean favOnly) {
        stopAudio();
        listLimit = 100;
        book = b;
        screen = favOnly ? 3 : 1; palette();
        LinearLayout root = column(16);
        String subtitle;
        if (favOnly) subtitle = "الأحاديث التي اخترتها مفضلة، اضغط حديثًا لقراءته";
        else if (b == 2) subtitle = "مدخل و" + arNum(bookCount(2) - 1)
                + BOOK_SUBTITLE_TAILS[2];
        else if (b == 16) subtitle = "مقدمة و" + arNum(bookCount(16) - 1)
                + BOOK_SUBTITLE_TAILS[16];
        else subtitle = arNum(bookCount(b)) + BOOK_SUBTITLE_TAILS[b];
        root.addView(header(favOnly ? "أحاديثي المفضلة" : BOOK_TITLES[b], subtitle, false, b));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button back = toolButton("المكتبة");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showHome(); }
        });
        Button nb = toolButton(night ? "النهاري" : "الليلي");
        nb.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleNight(); }
        });
        bar.addView(back, weightLp(0, 52));
        bar.addView(nb, weightLp(10, 52));
        root.addView(bar, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 14));

        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        if (!favOnly) {
            final EditText search = new EditText(this);
            search.setHint(b == 0 ? "ابحث بكلمة من الحديث أو باسم راويه…"
                    : "ابحث بكلمة من النص أو من عنوان " + BOOK_UNITS[b] + "…");
            search.setText(query);
            search.setTextSize(18);
            search.setTypeface(amiri);
            search.setTextColor(ink);
            search.setHintTextColor(muted);
            search.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            search.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            search.setTextDirection(View.TEXT_DIRECTION_RTL);
            search.setInputType(InputType.TYPE_CLASS_TEXT);
            search.setSingleLine(true);
            search.setIncludeFontPadding(false);
            search.setBackground(round(fieldBg, mixColor(border, bookAccent(b), 0.45f), 14));
            search.setPadding(dp(16), dp(10), dp(16), dp(10));
            search.setMinHeight(dp(56));
            root.addView(search, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int bb, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int bb, int c) {
                    query = s.toString();
                    // تأخير البحث حتى يتوقف عن الكتابة، فلا يعاد بناء
                    // القائمة مع كل حرف في كتاب فيه ألف وستمئة حديث.
                    if (pendingSearch != null) searchHandler.removeCallbacks(pendingSearch);
                    pendingSearch = new Runnable() {
                        @Override public void run() {
                            listLimit = 100;
                            fillList(list, b, false);
                        }
                    };
                    searchHandler.postDelayed(pendingSearch, 300);
                }
                @Override public void afterTextChanged(Editable s) { }
            });
            if (query.length() > 0) search.setSelection(query.length());
        }

        root.addView(list, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 4));
        fillList(list, b, favOnly);
        frame(root);
    }

    /** نصوص الكتاب مطبّعة للبحث مرة واحدة ثم من الذاكرة. */
    private String[] normalizedOf(int b) {
        String[] cached = normalizedCache.get(b);
        if (cached != null) return cached;
        int n = bookCount(b);
        String[] arr = new String[n];
        for (int i = 0; i < n; i++) {
            arr[i] = normalize(sectionTitle(b, i) + " " + sectionText(b, i)
                    + " " + sectionDesc(b, i));
        }
        normalizedCache.put(b, arr);
        return arr;
    }

    private void fillList(final LinearLayout list, final int b, final boolean favOnly) {
        list.removeAllViews();
        String q = normalize(query.trim());
        Set<Integer> favSet = favs();
        String[] norm = (!favOnly && q.length() > 0) ? normalizedOf(b) : null;
        int shown = 0;
        int matched = 0;
        for (int i = 0; i < bookCount(b); i++) {
            if (favOnly && !favSet.contains(i)) continue;
            if (norm != null && !norm[i].contains(q)) continue;
            matched++;
            if (shown >= listLimit) continue;
            String title = sectionTitle(b, i);
            String body = sectionText(b, i);
            shown++;
            final int idx = i;
            LinearLayout rowCard = new LinearLayout(this);
            rowCard.setOrientation(LinearLayout.HORIZONTAL);
            rowCard.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            rowCard.setGravity(Gravity.CENTER_VERTICAL);
            rowCard.setBackground(round(card, (b == 0 && favSet.contains(i)) ? gold
                    : mixColor(border, bookAccent(b), 0.35f), 16));
            rowCard.setElevation(dp(2));
            rowCard.setPadding(dp(14), dp(12), dp(14), dp(12));
            rowCard.setClickable(true);
            rowCard.setFocusable(true);

            TextView num = text(arNum(i + 1), 20, Color.WHITE, cairoBold, Gravity.CENTER);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL); circle.setColor(bookDeep(b));
            circle.setStroke(dp(1), goldSoft);
            num.setBackground(circle);
            num.setGravity(Gravity.CENTER);
            rowCard.addView(num, new LinearLayout.LayoutParams(dp(48), dp(48)));

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            String head = (b == 0)
                    ? "الحديث " + arNum(i + 1) + (favSet.contains(i) ? " — في المفضلة" : "")
                    : title;
            TextView headView = text(head, b == 0 ? 19 : 21, bookAccent(b), b == 0 ? amiriBold : scheh, Gravity.RIGHT);
            if (b != 0) headView.setMaxLines(2);
            texts.addView(headView);
            TextView snip = text(snippet(b, body), 22, ink, scheh, Gravity.RIGHT);
            snip.setLineSpacing(0, 1.05f);
            snip.setIncludeFontPadding(true);
            snip.setMaxLines(2);
            snip.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(snip, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 2));
            String sub;
            if (b == 0) sub = sectionDesc(b, i);
            else if (b == 2 && i == 0) sub = "مدخل الكتاب — اضغط للقراءة";
            else if (b == 16 && i == 0) sub = "مقدمة المؤلف — اضغط للقراءة";
            else if (b == 16) sub = "الحديث " + arNum(i) + " من " + arNum(bookCount(b) - 1) + " — اضغط للقراءة";
            else if (b == 2) sub = "الباب " + arNum(i) + " من " + arNum(bookCount(b) - 1) + " — اضغط للقراءة";
            else sub = BOOK_UNITS[b] + " " + arNum(i + 1) + " من " + arNum(bookCount(b)) + " — اضغط للقراءة";
            TextView rowSrc = text(sub, b == 0 ? 17 : 15, muted, b == 0 ? scheh : amiri, Gravity.RIGHT);
            rowSrc.setLineSpacing(0, 1.05f);
            rowSrc.setIncludeFontPadding(true);
            texts.addView(rowSrc, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 2));
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tp.setMarginStart(dp(12));
            rowCard.addView(texts, tp);

            rowCard.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showReader(b, idx); }
            });
            list.addView(rowCard, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 10));
        }
        if (matched > shown) {
            TextView moreNote = text("يظهر الآن " + arNum(shown) + " من " + arNum(matched)
                            + (q.length() > 0 ? " مما يطابق بحثك" : "")
                            + "، اضغط الزر لعرض المزيد أو ابحث بكلمة.",
                    16, muted, amiri, Gravity.CENTER);
            list.addView(moreNote, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 16));
            Button more = button("عرض المزيد", bookDeep(b), Color.WHITE, 19);
            more.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    listLimit += 200;
                    fillList(list, b, favOnly);
                }
            });
            list.addView(more, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(54), 10));
        }
        if (shown == 0) {
            TextView none = text(favOnly
                            ? "لا حديث في مفضلتك بعد، افتح حديثًا واضغط زر «مفضلة» فيضيفه هنا."
                            : "لا شيء يطابق بحثك، جرّب كلمة أخرى.",
                    18, muted, amiri, Gravity.CENTER);
            list.addView(none, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 24));
        }
    }

    private String snippet(int b, String t) {
        String s = t.replace('\n', ' ');
        if (b == 0) {
            String[] prefixes = {
                "قال رسول الله صلى الله عليه وسلم: «",
                "قال رسول الله صلى الله عليه وسلم: ",
                "عن أبي هريرة رضي الله عنه قال: قال رسول الله صلى الله عليه وسلم: «"
            };
            for (String p : prefixes) if (s.startsWith(p)) { s = s.substring(p.length()); break; }
        }
        String[] words = s.split("\\s+");
        StringBuilder sb = new StringBuilder();
        int n = Math.min(words.length, 9);
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(' '); sb.append(words[i]); }
        if (words.length > n) sb.append("…");
        return sb.toString();
    }

    private String normalize(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'ً' && c <= 'ٟ') continue; // التشكيل
            if (c == 'ٰ' || c == 'ـ') continue;
            if (c == 'إ' || c == 'أ' || c == 'آ') c = 'ا';
            else if (c == 'ة') c = 'ه';
            else if (c == 'ى') c = 'ي';
            else if (c == 'ؤ') c = 'و';
            else if (c == 'ئ') c = 'ي';
            b.append(c);
        }
        return b.toString();
    }

    // ---------- صفحة القراءة ----------
    private void showReader(final int b, final int idx) {
        stopAudio();
        screen = 2; book = b; current = idx; palette();
        prefs.edit().putInt(BOOK_LAST_KEYS[b], idx).putInt("lastBook", b).apply();
        final int total = bookCount(b);

        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        outer.setBackgroundColor(bg);

        LinearLayout top = column(16);
        top.setPadding(dp(16), dp(16), dp(16), dp(0));
        String headTitle = (b == 0) ? "الحديث " + arNum(idx + 1) : BOOK_TITLES[b];
        String headSub;
        if (b == 0) headSub = "من الأربعين النووية — " + arNum(idx + 1) + " من " + arNum(total);
        else if (b == 2 && idx == 0) headSub = "مدخل الكتاب — " + sectionTitle(b, idx);
        else if (b == 16 && idx == 0) headSub = "مقدمة المؤلف — " + sectionTitle(b, idx);
        else if (b == 16) headSub = "الحديث " + arNum(idx) + " من " + arNum(total - 1) + " — " + sectionTitle(b, idx);
        else if (b == 2) headSub = "الباب " + arNum(idx) + " من " + arNum(total - 1) + " — " + sectionTitle(b, idx);
        else headSub = BOOK_UNITS[b] + " " + arNum(idx + 1) + " من " + arNum(total) + " — " + sectionTitle(b, idx);
        top.addView(header(headTitle, headSub, false, b));
        top.addView(progressBar(idx + 1, total, b, trackBg, null),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 10));

        // صف أدوات أول: كلها بارتفاع واحد ونص سطر واحد
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        Button listBtn = toolButton("القائمة");
        listBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showList(b, false); }
        });
        Button bigger = toolButton("تكبير");
        bigger.setContentDescription("تكبير خط النص");
        bigger.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { changeFont(2f); }
        });
        Button smaller = toolButton("تصغير");
        smaller.setContentDescription("تصغير خط النص");
        smaller.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { changeFont(-2f); }
        });
        Button nb = toolButton(night ? "النهاري" : "الليلي");
        nb.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleNight(); }
        });
        tools.addView(listBtn, weightLp(0, 52));
        tools.addView(bigger, weightLp(8, 52));
        tools.addView(smaller, weightLp(8, 52));
        tools.addView(nb, weightLp(8, 52));
        top.addView(tools, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 12));

        // صف أدوات ثانٍ: مفضلة (للأربعين) ونسخ ومشاركة وبطاقة صورة، بارتفاع واحد
        LinearLayout tools2 = new LinearLayout(this);
        tools2.setOrientation(LinearLayout.HORIZONTAL);
        tools2.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        tools2.setGravity(Gravity.CENTER_VERTICAL);
        if (b == 0) {
            final boolean fav = isFav(idx);
            Button favBtn = toolButton(fav ? "في المفضلة" : "مفضلة");
            if (fav) {
                favBtn.setBackground(round(gold, gold, 14));
                favBtn.setTextColor(night ? navy : Color.WHITE);
            }
            favBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    toggleFav(idx);
                    Toast.makeText(MainActivity.this,
                            isFav(idx) ? "أُضيف الحديث إلى مفضلتك" : "أُزيل الحديث من مفضلتك",
                            Toast.LENGTH_SHORT).show();
                    showReader(b, idx);
                }
            });
            tools2.addView(favBtn, weightLp(0, 52));
        }
        Button copyBtn = toolButton("نسخ");
        copyBtn.setContentDescription(b == 0 ? "نسخ الحديث" : "نسخ النص");
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText(BOOK_TITLES[b], shareText(b, idx)));
                    Toast.makeText(MainActivity.this, "نُسخ النص، الصقه حيث تشاء",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
        Button shareBtn = toolButton("مشاركة");
        shareBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT,
                        BOOK_TITLES[b] + " — " + sectionTitle(b, idx));
                send.putExtra(Intent.EXTRA_TEXT, shareText(b, idx));
                startActivity(Intent.createChooser(send, "مشاركة النص"));
            }
        });
        Button cardBtn = toolButton("بطاقة صورة");
        cardBtn.setContentDescription("إنشاء بطاقة صورة بخط البرنامج للمشاركة في فيسبوك");
        cardBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showCardChoice(b, idx); }
        });
        tools2.addView(copyBtn, weightLp(b == 0 ? 8 : 0, 52));
        tools2.addView(shareBtn, weightLp(8, 52));
        tools2.addView(cardBtn, weightLp(8, 52));
        top.addView(tools2, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 8));
        outer.addView(top);

        ScrollView sv = new ScrollView(this);
        sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sv.setFillViewport(true);
        LinearLayout body = column(10);
        body.setPadding(dp(10), dp(10), dp(10), dp(12));

        // بطاقة الحديث أولًا، وبطاقة الاستماع تحتها (بطلب سفيان في 1.5)
        LinearLayout page = cardBox(card, mixColor(border, bookAccent(b), 0.55f));
        // حشوة صغيرة حتى تقترب الكتابة من حدود البطاقة (طلب سفيان 1.13)
        page.setPadding(dp(10), dp(12), dp(10), dp(12));
        if (b != 0) {
            TextView titleView = text(sectionTitle(b, idx), 26, bookAccent(b), scheh, Gravity.CENTER_HORIZONTAL);
            titleView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            page.addView(titleView, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 0));
            TextView descView = text(sectionDesc(b, idx), 15, muted, amiri, Gravity.CENTER_HORIZONTAL);
            descView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            page.addView(descView, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 4));
            page.addView(dividerColored(mixColor(border, bookAccent(b), 0.5f), bookAccent(b)),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 12));
        }
        TextView bodyText = text(sectionText(b, idx), fontSize, ink, scheh, Gravity.CENTER_HORIZONTAL);
        bodyText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        bodyText.setLineSpacing(0, 1.18f); // سطر أوسع لتشكيل النصوص كلها
        bodyText.setIncludeFontPadding(true);
        page.addView(bodyText, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, b == 0 ? 0 : 12));
        if (b == 0) {
            page.addView(dividerColored(mixColor(border, bookAccent(b), 0.5f), bookAccent(b)),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 16));
            page.addView(text("راوي الحديث ومصدره", 16, bookAccent(b), amiriBold, Gravity.CENTER_HORIZONTAL),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 10));
            TextView src = text(Content.ITEMS[idx].source, Math.max(19f, fontSize - 9f), bookAccent(b), scheh,
                    Gravity.CENTER_HORIZONTAL);
            src.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            src.setLineSpacing(0, 1.18f);
            src.setIncludeFontPadding(true);
            page.addView(src, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 4));
        }
        body.addView(page, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0));
        if (b == 0) {
            body.addView(audioCard(idx),
                    lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 14));
        }
        sv.addView(body, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        outer.addView(sv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bottom.setPadding(dp(16), dp(10), dp(16), dp(16));
        bottom.setBackgroundColor(bg);
        Button prev = button(BOOK_UNITS[b] + " السابق", idx > 0 ? bookDeep(b) : soonBg,
                idx > 0 ? Color.WHITE : soonInk, 19);
        prev.setEnabled(idx > 0);
        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (idx > 0) showReader(b, idx - 1); }
        });
        Button next = button(BOOK_UNITS[b] + " التالي", idx < total - 1 ? bookDeep(b) : soonBg,
                idx < total - 1 ? Color.WHITE : soonInk, 19);
        next.setEnabled(idx < total - 1);
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (idx < total - 1) showReader(b, idx + 1);
            }
        });
        bottom.addView(prev, weightLp(0, 56));
        bottom.addView(next, weightLp(12, 56));
        outer.addView(bottom);

        Window w = getWindow();
        w.setStatusBarColor(navy);
        w.setNavigationBarColor(bg);
        setContentView(outer);
    }

    private String shareText(int b, int idx) {
        if (b == 0) {
            return "الحديث " + arNum(idx + 1) + " من الأربعين النووية\n\n"
                    + Content.ITEMS[idx].text + "\n\n" + Content.ITEMS[idx].source;
        }
        return BOOK_TITLES[b] + " — " + sectionTitle(b, idx) + "\n\n" + sectionText(b, idx);
    }


    // ---------- بطاقة صورة بخط البرنامج ----------
    // النسخ النصي يحمل الحروف والتشكيل فقط لا الخط، وفيسبوك يعرض النص بخطه
    // هو، فالحل أن يرسم البرنامج النص صورةً بخط Scheherazade New Medium نفسه
    // ولون كتابه، وتُنشر الصورة في فيسبوك فيظهر الخط كما في البرنامج تمامًا.
    private static final int CARD_W = 1080, CARD_H = 1350, CARD_H_MAX = 1920, CARD_H_PAGE = 1600;
    private static final int CARD_TEXT_W = 900; // هامش 90 من كل جهة
    // نمط واحد اعتمده سفيان من رسمة 1.13: خلفية فاتحة سادة من لون الكتاب،
    // حواف صغيرة في الزوايا الأربع فقط، وخط أكبر: لا ينزل عن 62 أبدًا،
    // والقصير حتى 76، والطويل يُقسّم بطاقات مرقمة أكثر بدل تصغير الخط
    private static final float CARD_MIN_SIZE = 62f;
    private static final float CARD_MAX_SIZE = 76f;
    private static final int CARD_INK = Color.rgb(26, 34, 30);   // حبر داكن على الفاتح
    private static final int CARD_GOLD = Color.rgb(176, 141, 60);
    private static final int CARD_IVORY = Color.rgb(250, 248, 240);
    private int pendingSaveBook = -1, pendingSaveIdx = -1;

    /**
     * نافذة اختيار البطاقة بأسلوب البرنامج: الشرح وثلاثة أزرار ظاهرة كلها
     * دون تمرير. لا تُجمع رسالة وقائمة خيارات في AlertDialog واحد، فأندرويد
     * يعرض الرسالة ويحجب القائمة (عطل 1.8 الذي ظهر في لقطة سفيان).
     */
    private void showCardChoice(final int b, final int idx) {
        LinearLayout box = column(20);
        box.setBackground(round(card, bookAccent(b), 18));

        TextView title = text("بطاقة صورة بخط البرنامج", 22, ink, amiriBold,
                Gravity.CENTER);
        box.addView(title, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0));
        box.addView(dividerColored(goldSoft, bookAccent(b)),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(9), 10));

        TextView explain = text("النسخ النصي ينقل الحروف والتشكيل فقط، "
                + "وفيسبوك يعرضه بخطه هو. هذه البطاقة صورة مرسومة بخط "
                + "البرنامج نفسه، فانشرها صورةً ويظهر النص بخطه وتشكيله "
                + "كما هنا.", 17, muted, amiri, Gravity.START);
        explain.setLineSpacing(0, 1.35f);
        box.addView(explain, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 12));

        final AlertDialog dlg = new AlertDialog.Builder(this).setView(box).create();

        Button share = button("مشاركة البطاقة", bookDeep(b), ON_BOOK, 19);
        share.setBackground(bookGradient(b));
        share.setContentDescription("مشاركة بطاقة الصورة إلى فيسبوك وغيره");
        share.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                makeCards(b, idx, false);
            }
        });
        box.addView(share, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(56), 14));

        Button save = button("حفظ في المعرض", card, bookAccent(b), 19);
        save.setBackground(round(card, bookAccent(b), 14));
        save.setContentDescription("حفظ بطاقة الصورة في معرض الهاتف");
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                saveCards(b, idx);
            }
        });
        box.addView(save, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(56), 10));

        Button cancel = button("إلغاء", soonBg, soonInk, 19);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        box.addView(cancel, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(56), 10));

        dlg.show();
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        }
    }

    private void saveCards(int b, int idx) {
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT < 29
                && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            // أندرويد 9 فأقدم وحده يحتاج إذنًا لحفظ صورة في المعرض
            pendingSaveBook = b; pendingSaveIdx = idx;
            requestPermissions(new String[]{
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 41);
            Toast.makeText(this, "يحتاج هاتفك إذنًا لحفظ الصورة في المعرض",
                    Toast.LENGTH_LONG).show();
            return;
        }
        makeCards(b, idx, true);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == 41 && pendingSaveBook >= 0) {
            int b = pendingSaveBook, idx = pendingSaveIdx;
            pendingSaveBook = -1;
            if (results.length > 0
                    && results[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                makeCards(b, idx, true);
            } else {
                Toast.makeText(this, "لم يُحفظ شيء، يمكنك مشاركة البطاقة بدل الحفظ",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void makeCards(final int b, final int idx, final boolean save) {
        Toast.makeText(this, "جارٍ رسم البطاقة…", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    List<Bitmap> cards = renderCards(b, idx);
                    if (save) {
                        for (int i = 0; i < cards.size(); i++) {
                            saveCardToGallery(cards.get(i), b, idx, i + 1, cards.size());
                        }
                        final int n = cards.size();
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                Toast.makeText(MainActivity.this, n == 1
                                                ? "حُفظت البطاقة في معرض هاتفك"
                                                : "حُفظت " + n + " بطاقات مرقمة في معرض هاتفك",
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        File dir = new File(getCacheDir(), "cards");
                        if (!dir.exists()) dir.mkdirs();
                        File[] old = dir.listFiles();
                        if (old != null) for (File f : old) f.delete();
                        final ArrayList<Uri> uris = new ArrayList<Uri>();
                        long stamp = System.currentTimeMillis();
                        for (int i = 0; i < cards.size(); i++) {
                            String name = "maktabati-" + stamp + "-" + (i + 1) + ".png";
                            FileOutputStream out = new FileOutputStream(new File(dir, name));
                            cards.get(i).compress(Bitmap.CompressFormat.PNG, 100, out);
                            out.close();
                            uris.add(Uri.parse("content://com.djlal.maktabati.cards/" + name));
                        }
                        runOnUiThread(new Runnable() {
                            @Override public void run() { shareCards(b, idx, uris); }
                        });
                    }
                    for (Bitmap bm : cards) bm.recycle();
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(MainActivity.this,
                                    "تعذّر إنشاء البطاقة، جرّب مرة أخرى",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void shareCards(int b, int idx, ArrayList<Uri> uris) {
        Intent send;
        if (uris.size() == 1) {
            send = new Intent(Intent.ACTION_SEND);
            send.putExtra(Intent.EXTRA_STREAM, uris.get(0));
        } else {
            send = new Intent(Intent.ACTION_SEND_MULTIPLE);
            send.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        }
        send.setType("image/png");
        send.putExtra(Intent.EXTRA_SUBJECT,
                BOOK_TITLES[b] + " — " + sectionTitle(b, idx));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        ClipData clip = ClipData.newUri(getContentResolver(), "بطاقة صورة", uris.get(0));
        for (int i = 1; i < uris.size(); i++) {
            clip.addItem(new ClipData.Item(uris.get(i)));
        }
        send.setClipData(clip);
        try {
            startActivity(Intent.createChooser(send, "مشاركة بطاقة الصورة"));
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "لا يوجد برنامج للمشاركة على هاتفك، "
                    + "احفظ البطاقة في المعرض بدلًا من ذلك", Toast.LENGTH_LONG).show();
        }
    }

    private void saveCardToGallery(Bitmap bm, int b, int idx, int page, int pages)
            throws IOException {
        String name = "maktabati-" + BOOK_TITLES[b].hashCode() + "-" + (idx + 1)
                + "-" + System.currentTimeMillis() + "-" + page + "of" + pages + ".png";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            v.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/مكتبتي الإسلامية");
            v.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            if (uri == null) throw new IOException("mediastore");
            OutputStream out = getContentResolver().openOutputStream(uri);
            if (out == null) throw new IOException("mediastore stream");
            bm.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            v.clear();
            v.put(MediaStore.Images.Media.IS_PENDING, 0);
            getContentResolver().update(uri, v, null, null);
        } else {
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES), "مكتبتي الإسلامية");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, name);
            FileOutputStream out = new FileOutputStream(f);
            bm.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            android.media.MediaScannerConnection.scanFile(this,
                    new String[]{f.getAbsolutePath()}, new String[]{"image/png"}, null);
        }
    }

    private StaticLayout cardLayout(String text, Typeface tf, float size, int color) {
        return cardLayout(text, tf, size, color, CARD_TEXT_W);
    }

    private StaticLayout cardLayout(String text, Typeface tf, float size, int color, int width) {
        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(tf); p.setTextSize(size); p.setColor(color);
        return new StaticLayout(text, p, width,
                Layout.Alignment.ALIGN_CENTER, 0.82f, 0f, true); // مقاييس Scheherazade واسعة، وهذا يقرّب السطور دون مسّ التشكيل
    }

    /** الارتفاع الثابت حول النص: هامش وترويسة ومصدر وتذييل. */
    private int cardFixedHeight(int b, int idx) {
        int header = cardLayout(BOOK_TITLES[b], amiriBold, 54, CARD_INK).getHeight()
                + cardLayout(sectionTitle(b, idx), scheh, 46, CARD_INK).getHeight()
                + 96; // هوامش وفاصل
        int source = (b == 0)
                ? cardLayout(Content.ITEMS[idx].source, scheh, 40, CARD_INK).getHeight() + 64
                : 0;
        return 64 + header + source + 118;
    }

    /**
     * تقسيم النص على بطاقات دون قصّ حرف، بحد خط أدنى 62 (1.13: خط أكبر
     * بطلب سفيان): أكبر خط حتى 76 إن كفى بطاقة واحدة بارتفاع يناسب طوله
     * (1350 إلى 1920)، وإلا بطاقات مرقمة بخط 62 وارتفاع 1600. التقسيم
     * بالكلمات مع حفظ فواصل الفقرات.
     */
    private List<String> cardPages(int b, int idx, float[] sizeOut, int[] heightOut) {
        String text = sectionText(b, idx).trim();
        int fixed = cardFixedHeight(b, idx);
        for (float size = CARD_MAX_SIZE; size >= CARD_MIN_SIZE; size -= 2f) {
            int body = cardLayout(text, scheh, size, CARD_INK).getHeight();
            if (fixed + body + 100 <= CARD_H_MAX) {
                sizeOut[0] = size;
                heightOut[0] = Math.max(CARD_H, fixed + body + 100);
                List<String> one = new ArrayList<String>();
                one.add(text);
                return one;
            }
        }
        heightOut[0] = CARD_H_PAGE;
        int avail = CARD_H_PAGE - fixed - 100;
        float size = CARD_MIN_SIZE;
        sizeOut[0] = size;
        List<String> tokens = new ArrayList<String>();
        String[] paras = text.split("\n\n");
        for (int i = 0; i < paras.length; i++) {
            if (i > 0) tokens.add("\n\n");
            for (String w : paras[i].split("\\s+")) {
                if (w.length() > 0) tokens.add(w);
            }
        }
        List<String> pages = new ArrayList<String>();
        int from = 0;
        while (from < tokens.size()) {
            if (tokens.get(from).equals("\n\n")) { from++; continue; }
            int lo = from + 1, hi = tokens.size(), best = from + 1;
            while (lo <= hi) {
                int mid = (lo + hi) / 2;
                String cand = joinTokens(tokens, from, mid);
                if (cardLayout(cand, scheh, size, CARD_INK).getHeight() <= avail) {
                    best = mid; lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            }
            pages.add(joinTokens(tokens, from, best));
            from = best;
        }
        return pages;
    }

    private String joinTokens(List<String> tokens, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < to; i++) {
            String t = tokens.get(i);
            if (t.equals("\n\n")) {
                sb.append("\n\n");
            } else {
                if (sb.length() > 0 && !sb.toString().endsWith("\n")) sb.append(' ');
                sb.append(t);
            }
        }
        return sb.toString().trim();
    }

    private List<Bitmap> renderCards(int b, int idx) {
        float[] size = new float[1];
        int[] height = new int[1];
        List<String> pages = cardPages(b, idx, size, height);
        List<Bitmap> out = new ArrayList<Bitmap>();
        for (int i = 0; i < pages.size(); i++) {
            out.add(drawCard(b, idx, pages.get(i), size[0], height[0], i + 1, pages.size()));
        }
        return out;
    }

    /**
     * البطاقة الوحيدة المعتمدة (رسمة سفيان 1.13): خلفية فاتحة سادة من لون
     * الكتاب مخففًا نحو العاجي، لا زخرفة تختلط بالكتابة، حواف صغيرة في
     * الزوايا الأربع فقط بلون الكتاب وخط ذهبي رفيع ونقطة ذهبية عند رأسها،
     * والنص متمركز بحبر داكن بخط البرنامج والتشكيل كاملًا.
     */
    private Bitmap drawCard(int b, int idx, String text, float size, int cardH, int page, int pages) {
        Bitmap bm = Bitmap.createBitmap(CARD_W, cardH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        int deep = BOOK_COLORS[b % BOOK_COLORS.length][0];
        Paint bg = new Paint();
        bg.setColor(mixColor(deep, CARD_IVORY, 0.90f));
        c.drawRect(0, 0, CARD_W, cardH, bg);
        drawCardCorners(c, cardH, deep);

        int x = (CARD_W - CARD_TEXT_W) / 2;
        int y = 64;
        StaticLayout bookTitle = cardLayout(BOOK_TITLES[b], amiriBold, 54, deep);
        c.save(); c.translate(x, y); bookTitle.draw(c); c.restore();
        y += bookTitle.getHeight() + 6;
        StaticLayout secTitle = cardLayout(sectionTitle(b, idx), scheh, 46,
                mixColor(deep, Color.BLACK, 0.1f));
        c.save(); c.translate(x, y); secTitle.draw(c); c.restore();
        y += secTitle.getHeight() + 26;
        drawCardDivider(c, x, y, CARD_TEXT_W, CARD_GOLD);
        y += 34;

        int avail = cardH - cardFixedHeight(b, idx) - 100;
        StaticLayout body = cardLayout(text, scheh, size, CARD_INK);
        int bodyY = y + Math.max(0, (avail - body.getHeight()) / 2);
        c.save(); c.translate(x, bodyY); body.draw(c); c.restore();
        y += avail;

        if (b == 0) {
            drawCardDivider(c, x, y + 8, CARD_TEXT_W, CARD_GOLD);
            StaticLayout src = cardLayout(Content.ITEMS[idx].source, scheh, 40, deep);
            c.save(); c.translate(x, y + 42); src.draw(c); c.restore();
        }

        String footer = "مكتبتي الإسلامية"
                + (pages > 1 ? "  —  بطاقة " + page + " من " + pages : "");
        StaticLayout foot = cardLayout(footer, amiriBold, 40,
                mixColor(deep, Color.WHITE, 0.25f));
        c.save(); c.translate(x, cardH - 118); foot.draw(c); c.restore();
        return bm;
    }

    /** حواف صغيرة في الزوايا الأربع فقط: زاوية قصيرة بلون الكتاب وخط ذهبي رفيع بجانبها. */
    private void drawCardCorners(Canvas c, int cardH, int deep) {
        int m = 44, len = 120, gap = 14;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.SQUARE);
        int[][] signs = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
        for (int[] sg : signs) {
            int x0 = sg[0] > 0 ? m : CARD_W - m;
            int y0 = sg[1] > 0 ? m : cardH - m;
            p.setColor(deep); p.setStrokeWidth(5f);
            c.drawLine(x0, y0, x0 + sg[0] * len, y0, p);
            c.drawLine(x0, y0, x0, y0 + sg[1] * len, p);
            p.setColor(CARD_GOLD); p.setStrokeWidth(2f);
            int x1 = x0 + sg[0] * gap, y1 = y0 + sg[1] * gap;
            c.drawLine(x1, y1, x1 + sg[0] * (len - gap), y1, p);
            c.drawLine(x1, y1, x1, y1 + sg[1] * (len - gap), p);
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(CARD_GOLD);
            c.drawCircle(x0, y0, 7f, dot);
        }
    }

    private void drawCardDivider(Canvas c, int x, int y) {
        drawCardDivider(c, x, y, CARD_TEXT_W, CARD_GOLD);
    }

    private void drawCardDivider(Canvas c, int x, int y, int width, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStrokeWidth(2.5f);
        int cx = x + width / 2;
        c.drawLine(cx - 150, y, cx - 26, y, p);
        c.drawLine(cx + 26, y, cx + 150, y, p);
        c.save();
        c.translate(cx, y);
        c.rotate(45f);
        c.drawRect(-9, -9, 9, 9, p);
        c.restore();
    }

    private Button toolButton(String s) {
        Button b = button(s, card, ink, 17);
        b.setBackground(round(card, border, 14));
        b.setPadding(dp(4), 0, dp(4), 0);
        b.setMinHeight(dp(52));
        return b;
    }

    private void changeFont(float delta) {
        fontSize = Math.max(23f, Math.min(45f, fontSize + delta));
        prefs.edit().putFloat("fontSizeScheh", fontSize).apply();
        showReader(book, current);
    }

    // ---------- صوت الأربعين النووية من مصدره الرسمي ----------
    // قراءة عبد الحميد بن عبد الله القريو، نسخة الحواشي، من موقع الشيخ
    // د. عبد المحسن بن محمد القاسم. الملفات 001-042 تقابل الأحاديث 1-42،
    // وبعدها باب الإشارات وزيادة ابن رجب حتى الخمسين لا تدخل هنا.
    private static final String AUDIO_BASE =
            "https://files.a-alqasim.com/audio/Mutoon/AbdulHamidAbdullahGhraio/"
                    + "020402AlArbaunHawaashee/020402AlArbaunHawaashee_AbdulHamidAbdullahGhraio_";
    private static final String AUDIO_SOURCE_PAGE =
            "https://a-alqasim.com/sounds-explain/020402alarbaunhawaashee_abdulhamidabdullahghraio/";
    private static final String AUDIO_UA =
            "Dalvik/2.1.0 (Linux; U; Android 14; Infinix Smart 8)";
    // أحجام الملفات بالبايت كما ردّ بها المصدر الرسمي في 26 ديسمبر 2026،
    // لإظهار الحجم قبل التنزيل دون طلب شبكة إضافي. المجموع 40,772,340 بايت.
    private static final long[] AUDIO_SIZES = {
            1051526, 1517054, 867734, 1166438, 815150, 1023806, 801878, 892262,
            841862, 1083278, 848246, 768278, 795494, 803222, 834806, 760550,
            835982, 862862, 1223390, 798182, 799022, 941486, 959966, 1560062,
            1135022, 924854, 1029182, 1041782, 1402478, 882014, 889070, 908054,
            845558, 818174, 998438, 1125278, 1383830, 1019774, 802550, 869078,
            824726, 1019942};

    private MediaPlayer player;
    private int playingIdx = -1;
    private boolean playerReady = false;
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private Button audioPlayBtn, audioDownloadBtn, audioDownloadAllBtn, audioDeleteBtn, audioDeleteAllBtn, audioCancelBtn;
    private SeekBar audioSeek;
    private TextView audioTime, audioStatus;
    private volatile boolean downloading = false;
    private volatile boolean downloadCancelled = false;

    private String audioUrl(int idx) {
        return AUDIO_BASE + String.format("%03d", idx + 1) + ".mp3";
    }

    private File audioFile(int idx) {
        File dir = new File(getFilesDir(), "audio");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "arbaeen_" + String.format("%03d", idx + 1) + ".mp3");
    }

    private boolean audioDownloaded(int idx) {
        File f = audioFile(idx);
        return f.exists() && f.length() > 10000;
    }

    private int downloadedCount() {
        int n = 0;
        for (int i = 0; i < AUDIO_SIZES.length; i++) if (audioDownloaded(i)) n++;
        return n;
    }

    private long remainingBytes() {
        long sum = 0;
        for (int i = 0; i < AUDIO_SIZES.length; i++)
            if (!audioDownloaded(i)) sum += AUDIO_SIZES[i];
        return sum;
    }

    private String fmtSize(long bytes) {
        if (bytes >= 1024 * 1024) {
            double mb = bytes / (1024.0 * 1024.0);
            return String.format("%.1f", mb).replace('.', '٫') + " ميغابايت";
        }
        return arNum((int) Math.round(bytes / 1024.0)) + " كيلوبايت";
    }

    private String fmtTime(int ms) {
        int s = Math.max(0, ms / 1000);
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    private LinearLayout audioCard(final int idx) {
        LinearLayout c = cardBox(card, mixColor(border, bookAccent(0), 0.55f));
        c.addView(text("استمع إلى الحديث " + arNum(idx + 1), 21, bookAccent(0), amiriBold, Gravity.RIGHT));
        c.addView(text("القراءة الصوتية: عبد الحميد بن عبد الله القريو، من موقع الشيخ د. عبد المحسن القاسم — "
                        + "نسخة الحواشي: يقرأ المتن وحواشيه، لا المتن وحده.",
                15, muted, amiri, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 3));
        boolean have = audioDownloaded(idx);
        c.addView(text(have
                        ? "صوت هذا الحديث منزّل عندك، تستمع إليه دون إنترنت."
                        : "المباشر والتنزيل بإنترنت من المصدر الرسمي وحده، وبعد التنزيل تستمع دون إنترنت.",
                15, muted, amiri, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 3));

        audioPlayBtn = button("استمع الآن", bookDeep(0), Color.WHITE, 20);
        audioPlayBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { togglePlay(idx); }
        });
        c.addView(audioPlayBtn, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(54), 12));

        audioSeek = new SeekBar(this);
        audioSeek.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        audioSeek.setMax(1000);
        audioSeek.setProgress(0);
        audioSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && player != null && playerReady && playingIdx == idx) {
                    try {
                        int dur = player.getDuration();
                        if (dur > 0) player.seekTo(dur * progress / 1000);
                    } catch (Exception ignored) { }
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });
        c.addView(audioSeek, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 8));
        audioTime = text("0:00 / 0:00", 15, muted, cairoBold, Gravity.CENTER_HORIZONTAL);
        audioTime.setTextDirection(View.TEXT_DIRECTION_LTR);
        c.addView(audioTime, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 2));
        audioStatus = text(downloading ? "جارٍ تنزيل الصوت…" : "", 15, gold, amiriBold, Gravity.CENTER_HORIZONTAL);
        audioStatus.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        c.addView(audioStatus, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 2));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        audioDownloadBtn = toolButton(have ? "الصوت منزّل" : "تنزيل هذا الحديث");
        audioDownloadBtn.setEnabled(!have && !downloading);
        audioDownloadBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                List<Integer> one = new ArrayList<Integer>();
                one.add(idx);
                startDownload(one, idx);
            }
        });
        audioDownloadAllBtn = toolButton("تنزيل الكتاب كاملًا");
        int haveCount = downloadedCount();
        audioDownloadAllBtn.setEnabled(haveCount < AUDIO_SIZES.length && !downloading);
        audioDownloadAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                List<Integer> all = new ArrayList<Integer>();
                for (int i = 0; i < AUDIO_SIZES.length; i++)
                    if (!audioDownloaded(i)) all.add(i);
                startDownload(all, idx);
            }
        });
        row1.addView(audioDownloadBtn, weightLp(0, 52));
        row1.addView(audioDownloadAllBtn, weightLp(8, 52));
        c.addView(row1, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 10));
        c.addView(text("حجم صوت هذا الحديث " + fmtSize(AUDIO_SIZES[idx])
                        + "، وحجم صوت الكتاب كاملًا نحو " + fmtSize(40772340L)
                        + (haveCount > 0
                                ? "، والمنزّل عندك الآن " + arNum(haveCount) + " من " + arNum(AUDIO_SIZES.length)
                                        + "، والمتبقي للتنزيل نحو " + fmtSize(remainingBytes()) + "."
                                : "."),
                15, muted, amiri, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 6));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Button sourceBtn = toolButton("صفحة المصدر");
        sourceBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(AUDIO_SOURCE_PAGE)));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذّر فتح صفحة المصدر", Toast.LENGTH_SHORT).show();
                }
            }
        });
        audioDeleteBtn = toolButton("حذف صوت الحديث");
        audioDeleteBtn.setEnabled(have && !downloading);
        audioDeleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { deleteOne(idx); }
        });
        audioDeleteAllBtn = toolButton("حذف كل المنزّل");
        audioDeleteAllBtn.setEnabled(haveCount > 0 && !downloading);
        audioDeleteAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { deleteAll(idx); }
        });
        row2.addView(sourceBtn, weightLp(0, 52));
        row2.addView(audioDeleteBtn, weightLp(8, 52));
        c.addView(row2, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 8));
        LinearLayout row3 = new LinearLayout(this);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        row3.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        audioCancelBtn = toolButton("إيقاف التنزيل");
        audioCancelBtn.setEnabled(downloading);
        audioCancelBtn.setVisibility(downloading ? View.VISIBLE : View.GONE);
        audioCancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { downloadCancelled = true; }
        });
        row3.addView(audioDeleteAllBtn, weightLp(0, 52));
        row3.addView(audioCancelBtn, weightLp(8, 52));
        c.addView(row3, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 8));
        return c;
    }

    private void setAudioStatus(final String s) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (audioStatus != null) audioStatus.setText(s);
            }
        });
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (player == null) return;
            try {
                if (playerReady && audioSeek != null && audioTime != null) {
                    int dur = player.getDuration();
                    int pos = player.getCurrentPosition();
                    if (dur > 0) audioSeek.setProgress(pos * 1000 / dur);
                    audioTime.setText(fmtTime(pos) + " / " + fmtTime(dur));
                }
            } catch (Exception ignored) { }
            ticker.postDelayed(this, 500);
        }
    };

    private void togglePlay(final int idx) {
        try {
            if (player != null && playingIdx == idx && playerReady) {
                if (player.isPlaying()) {
                    player.pause();
                    if (audioPlayBtn != null) audioPlayBtn.setText("استئناف الاستماع");
                } else {
                    player.start();
                    if (audioPlayBtn != null) audioPlayBtn.setText("إيقاف مؤقت");
                }
                return;
            }
            stopAudio();
            playingIdx = idx;
            playerReady = false;
            player = new MediaPlayer();
            if (audioDownloaded(idx)) {
                player.setDataSource(audioFile(idx).getAbsolutePath());
                setAudioStatus("تشغيل الصوت المنزّل دون إنترنت…");
            } else {
                Map<String, String> headers = new HashMap<String, String>();
                headers.put("User-Agent", AUDIO_UA);
                player.setDataSource(this, Uri.parse(audioUrl(idx)), headers);
                setAudioStatus("جارٍ جلب الصوت من المصدر الرسمي…");
            }
            if (audioPlayBtn != null) audioPlayBtn.setText("جارٍ التحضير…");
            player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override public void onPrepared(MediaPlayer mp) {
                    playerReady = true;
                    mp.start();
                    if (audioPlayBtn != null) audioPlayBtn.setText("إيقاف مؤقت");
                    setAudioStatus("");
                    ticker.removeCallbacks(tick);
                    ticker.post(tick);
                }
            });
            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override public void onCompletion(MediaPlayer mp) {
                    stopAudio();
                    if (audioPlayBtn != null) audioPlayBtn.setText("استمع من جديد");
                    if (audioSeek != null) audioSeek.setProgress(1000);
                    setAudioStatus("انتهى صوت الحديث، تقبّل الله منك.");
                }
            });
            player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override public boolean onError(MediaPlayer mp, int what, int extra) {
                    stopAudio();
                    if (audioPlayBtn != null) audioPlayBtn.setText("استمع الآن");
                    setAudioStatus("تعذّر تشغيل الصوت، تحقق من الإنترنت ثم حاول من جديد، أو نزّل الصوت أولًا.");
                    return true;
                }
            });
            player.prepareAsync();
        } catch (Exception e) {
            stopAudio();
            if (audioPlayBtn != null) audioPlayBtn.setText("استمع الآن");
            setAudioStatus("تعذّر تشغيل الصوت، تحقق من الإنترنت ثم حاول من جديد.");
        }
    }

    private void stopAudio() {
        ticker.removeCallbacks(tick);
        if (player != null) {
            try { player.stop(); } catch (Exception ignored) { }
            try { player.release(); } catch (Exception ignored) { }
            player = null;
        }
        playingIdx = -1;
        playerReady = false;
    }

    private void startDownload(final List<Integer> items, final int returnIdx) {
        if (downloading || items.isEmpty()) return;
        downloading = true;
        downloadCancelled = false;
        if (audioDownloadBtn != null) audioDownloadBtn.setEnabled(false);
        if (audioDownloadAllBtn != null) audioDownloadAllBtn.setEnabled(false);
        if (audioDeleteBtn != null) audioDeleteBtn.setEnabled(false);
        if (audioDeleteAllBtn != null) audioDeleteAllBtn.setEnabled(false);
        if (audioCancelBtn != null) { audioCancelBtn.setEnabled(true); audioCancelBtn.setVisibility(View.VISIBLE); }
        new Thread(new Runnable() {
            @Override public void run() {
                long totalBytes = 0;
                for (int i : items) totalBytes += AUDIO_SIZES[i];
                long doneBytes = 0;
                int doneCount = 0;
                String error = null;
                for (int n = 0; n < items.size(); n++) {
                    if (downloadCancelled) break;
                    final int idx = items.get(n);
                    if (audioDownloaded(idx)) { doneCount++; doneBytes += AUDIO_SIZES[idx]; continue; }
                    File part = new File(audioFile(idx).getAbsolutePath() + ".part");
                    HttpURLConnection conn = null;
                    try {
                        conn = (HttpURLConnection) new URL(audioUrl(idx)).openConnection();
                        conn.setRequestProperty("User-Agent", AUDIO_UA);
                        conn.setConnectTimeout(20000);
                        conn.setReadTimeout(30000);
                        conn.connect();
                        int code = conn.getResponseCode();
                        if (code != 200) throw new Exception("HTTP " + code);
                        InputStream in = conn.getInputStream();
                        FileOutputStream out = new FileOutputStream(part);
                        byte[] buf = new byte[32768];
                        int read;
                        long fileDone = 0;
                        long lastReport = 0;
                        while ((read = in.read(buf)) > 0) {
                            if (downloadCancelled) break;
                            out.write(buf, 0, read);
                            fileDone += read;
                            long now = System.currentTimeMillis();
                            if (now - lastReport > 600) {
                                lastReport = now;
                                int pct = totalBytes > 0
                                        ? (int) ((doneBytes + fileDone) * 100 / totalBytes) : 0;
                                setAudioStatus("جارٍ تنزيل صوت الحديث " + arNum(idx + 1)
                                        + " (" + arNum(doneCount + 1) + " من " + arNum(items.size())
                                        + ") — " + arNum(pct) + "٪");
                            }
                        }
                        out.close();
                        in.close();
                        if (downloadCancelled) {
                            part.delete();
                            break;
                        }
                        if (part.length() < 10000) throw new Exception("ملف ناقص");
                        File dest = audioFile(idx);
                        if (dest.exists()) dest.delete();
                        if (!part.renameTo(dest)) throw new Exception("تعذّر حفظ الملف");
                        doneCount++;
                        doneBytes += AUDIO_SIZES[idx];
                    } catch (Exception e) {
                        part.delete();
                        error = "تعذّر تنزيل صوت الحديث " + arNum(idx + 1)
                                + "، تحقق من الإنترنت ومساحة الهاتف ثم حاول من جديد.";
                        break;
                    } finally {
                        if (conn != null) conn.disconnect();
                    }
                }
                final String err = error;
                final int dc = doneCount;
                final boolean cancelled = downloadCancelled;
                downloading = false;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (err != null) {
                            Toast.makeText(MainActivity.this, err, Toast.LENGTH_LONG).show();
                        } else if (cancelled) {
                            Toast.makeText(MainActivity.this,
                                    "أُوقف التنزيل، والمنزّل حتى الآن محفوظ عندك.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "تم تنزيل الصوت، تستمع إليه الآن دون إنترنت.", Toast.LENGTH_LONG).show();
                        }
                        if (screen == 2 && book == 0 && current == returnIdx) {
                            showReader(0, returnIdx);
                            if (err != null) setAudioStatus(err);
                        }
                    }
                });
            }
        }).start();
    }

    private void deleteOne(final int idx) {
        if (downloading) return;
        stopAudio();
        boolean removed = audioFile(idx).delete();
        Toast.makeText(this, removed
                        ? "حُذف صوت الحديث " + arNum(idx + 1) + " من هاتفك."
                        : "صوت هذا الحديث غير منزّل عندك.",
                Toast.LENGTH_SHORT).show();
        showReader(0, idx);
    }

    private void deleteAll(final int idx) {
        if (downloading) return;
        stopAudio();
        int removed = 0;
        for (int i = 0; i < AUDIO_SIZES.length; i++) {
            File f = audioFile(i);
            if (f.exists() && f.delete()) removed++;
        }
        Toast.makeText(this, removed > 0
                        ? "حُذف كل الصوت المنزّل من هاتفك."
                        : "لا صوت منزّل عندك لحذفه.",
                Toast.LENGTH_SHORT).show();
        showReader(0, idx);
    }

    // ---------- بطاقة التحديث عند الفتح (1.14، نمط مواقيت الصلاة) ----------

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean updateCheckedThisOpen = false;
    private AlertDialog updateDialog, dlDialog;
    private TextView dlTitle, dlPercent, dlSize, dlMsg;
    private ProgressBar dlBar;
    private Button dlPrimary, dlSecondary;
    private UpdateChecker.Info dlInfo;
    private UpdateDownloader.CancelFlag dlCancel;
    private boolean dlDownloading = false;
    private File pendingInstallFile;

    private int currentVersionCode() {
        try {
            android.content.pm.PackageInfo pi =
                    getPackageManager().getPackageInfo(getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28
                    ? (int) pi.getLongVersionCode() : pi.versionCode;
        } catch (Throwable t) {
            return 0;
        }
    }

    private String currentVersionName() {
        try {
            String n = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            return n == null ? "" : n;
        } catch (Throwable t) {
            return "";
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    /**
     * فحص عند كل فتح للبرنامج دون قيد يومي: إن وُجدت نسخة أحدث
     * انبثقت بطاقة التحديث، و«لاحقًا» يخفيها حتى الفتح التالي.
     * غياب الإنترنت أو فشل الفحص صامت لا يعيق الفتح ولا القراءة،
     * والفحص مرة واحدة في الفتحة الواحدة فلا إزعاج متكرر.
     */
    private void maybeCheckUpdates() {
        if (updateCheckedThisOpen) return;
        updateCheckedThisOpen = true;
        new Thread(new Runnable() {
            @Override public void run() {
                final UpdateChecker.Info info = UpdateChecker.fetch();
                if (UpdateChecker.isNewer(info, currentVersionCode())) {
                    uiHandler.post(new Runnable() {
                        @Override public void run() { showUpdateCard(info); }
                    });
                }
            }
        }).start();
    }

    /** فحص يدوي من أسفل المكتبة يخبر بالنتيجة دائمًا. */
    private void checkUpdatesManually(final Button btn) {
        btn.setEnabled(false);
        btn.setText("جارٍ الفحص…");
        new Thread(new Runnable() {
            @Override public void run() {
                final UpdateChecker.Info info = UpdateChecker.fetch();
                uiHandler.post(new Runnable() {
                    @Override public void run() {
                        btn.setEnabled(true);
                        btn.setText("فحص التحديثات");
                        if (isFinishing() || isDestroyed()) return;
                        if (info == null) {
                            toast("تعذّر فحص التحديثات؛ تحقق من الإنترنت وحاول مرة أخرى");
                        } else if (UpdateChecker.isNewer(info, currentVersionCode())) {
                            showUpdateCard(info);
                        } else {
                            toast("أنت على أحدث نسخة (" + currentVersionName() + ")");
                        }
                    }
                });
            }
        }).start();
    }

    /**
     * بطاقة التحديث بأسلوب البرنامج: عنوان وشارة نسخة وملاحظات
     * قصيرة في منطقة تمرير بسقف، وزرا «حدّث الآن» و«لاحقًا»
     * ثابتان أسفلها خارج التمرير فلا تغطيهما الكتابة مهما طالت.
     */
    private void showUpdateCard(final UpdateChecker.Info info) {
        if (isFinishing() || isDestroyed()) return;
        if (updateDialog != null && updateDialog.isShowing()) return;
        if (dlDialog != null && dlDialog.isShowing()) return;
        palette();
        LinearLayout c = column(20);
        c.setBackground(round(card, gold, 22));
        c.setElevation(dp(6));
        c.addView(text("توجد نسخة جديدة", 25, night ? gold : emerald,
                amiriBold, Gravity.CENTER_HORIZONTAL));
        TextView pill = text("النسخة " + info.versionName, 18,
                Color.rgb(247, 243, 227), amiriBold, Gravity.CENTER_HORIZONTAL);
        pill.setBackground(round(emerald, 0, 20));
        pill.setPadding(dp(20), dp(5), dp(20), dp(7));
        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        pillRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        pillRow.setGravity(Gravity.CENTER_HORIZONTAL);
        pillRow.addView(pill, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        c.addView(pillRow, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 10));
        String notes = info.notes == null || info.notes.isEmpty()
                ? "تحسينات وإصلاحات في هذه النسخة." : info.notes;
        ScrollView notesScroll = new ScrollView(this);
        notesScroll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        notesScroll.addView(text(notes, 18, ink, amiri, Gravity.RIGHT),
                new ScrollView.LayoutParams(
                        ScrollView.LayoutParams.MATCH_PARENT,
                        ScrollView.LayoutParams.WRAP_CONTENT));
        // سقف ارتفاع الملاحظات حتى يبقى الزرّان ظاهرين دائمًا
        int notesMax = Math.min(dp(180),
                (int) (getResources().getDisplayMetrics().heightPixels * 0.30f));
        c.addView(notesScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, notesMax));
        ((LinearLayout.LayoutParams) notesScroll.getLayoutParams()).topMargin = dp(12);
        c.addView(text("نسختك الحالية " + currentVersionName()
                        + ". اضغط «حدّث الآن» فتُنزَّل النسخة داخل البرنامج "
                        + "نفسه بتقدّم من 0 إلى 100%، ثم تفتح شاشة تثبيت "
                        + "أندرويد لتؤكد بنفسك، وتبقى علامات إكمالك "
                        + "ومفضلتك وصوتك المنزّل وإعداداتك كما هي.",
                15, muted, amiri, Gravity.RIGHT),
                lp(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 10));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Button now = button("حدّث الآن", emerald, Color.WHITE, 19);
        now.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!UpdateChecker.isSafeApkUrl(info.apkUrl)) {
                    toast("رابط التحديث غير صالح");
                    return;
                }
                if (updateDialog != null) updateDialog.dismiss();
                startUpdateDownload(info);
            }
        });
        Button later = button("لاحقًا", soonBg, ink, 19);
        later.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (updateDialog != null) updateDialog.dismiss();
            }
        });
        row.addView(now, new LinearLayout.LayoutParams(0, dp(54), 1.3f));
        row.addView(later, weightLp(10, 54));
        c.addView(row, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 16));
        updateDialog = new AlertDialog.Builder(this).setView(c).create();
        updateDialog.show();
        if (updateDialog.getWindow() != null) {
            updateDialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            updateDialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88f),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /** بدء تنزيل النسخة الجديدة داخل البرنامج بمربع تقدّم وزر إيقاف. */
    private void startUpdateDownload(UpdateChecker.Info info) {
        if (isFinishing() || isDestroyed()) return;
        if (dlDialog != null && dlDialog.isShowing()) return;
        dlInfo = info;
        pendingInstallFile = null;
        showDownloadDialog(info);
        runUpdateDownload(info);
    }

    private void runUpdateDownload(final UpdateChecker.Info info) {
        File dir = UpdateFileProvider.updatesDir(this);
        final File dest = new File(dir, "update-" + info.versionCode + ".apk");
        File part = new File(dir, "update-" + info.versionCode + ".apk.part");
        cleanOldUpdateFiles(dir, info.versionCode);
        dlCancel = new UpdateDownloader.CancelFlag();
        final UpdateDownloader.CancelFlag cancel = dlCancel;
        dlDownloading = true;
        setDownloadStateDownloading(info);
        new Thread(new Runnable() {
            @Override public void run() {
                final UpdateDownloader.Result result = UpdateDownloader.download(
                        info.apkUrl,
                        new File(UpdateFileProvider.updatesDir(MainActivity.this),
                                "update-" + info.versionCode + ".apk.part"),
                        dest, info.apkSize, info.apkSha256,
                        new UpdateDownloader.Listener() {
                            @Override public void onProgress(final long d, final long t) {
                                uiHandler.post(new Runnable() {
                                    @Override public void run() {
                                        updateDownloadProgress(d, t);
                                    }
                                });
                            }
                        }, cancel);
                uiHandler.post(new Runnable() {
                    @Override public void run() {
                        dlDownloading = false;
                        if (isFinishing() || isDestroyed()) return;
                        if (dlDialog == null || !dlDialog.isShowing()) return;
                        if (result.ok()) {
                            updateDownloadProgress(result.downloaded, result.total);
                            onUpdateDownloaded(dest);
                        } else if (result.status
                                == UpdateDownloader.Status.CANCELLED) {
                            dlDialog.dismiss();
                            toast("أُوقف تنزيل النسخة الجديدة؛ ما نُزّل محفوظ "
                                    + "وسيُستأنف من حيث توقف إن حاولت مرة أخرى");
                        } else {
                            setDownloadStateError(result.status);
                        }
                    }
                });
            }
        }).start();
    }

    /** حذف ملفات تحديثات أقدم حتى لا تتراكم في مساحة البرنامج. */
    private void cleanOldUpdateFiles(File dir, int keepVersionCode) {
        try {
            File[] files = dir.listFiles();
            if (files == null) return;
            String keep = "update-" + keepVersionCode + ".apk";
            for (File f : files) {
                String n = f.getName();
                if (n.startsWith("update-") && !n.equals(keep)
                        && !n.equals(keep + ".part"))
                    f.delete();
            }
        } catch (Throwable ignored) { }
    }

    /** مربع التنزيل الصغير بأسلوب البرنامج: نسبة وشريط وحجم وزر إيقاف. */
    private void showDownloadDialog(UpdateChecker.Info info) {
        palette();
        LinearLayout c = column(20);
        c.setBackground(round(card, gold, 22));
        c.setElevation(dp(6));
        dlTitle = text("جارٍ تنزيل النسخة الجديدة " + info.versionName, 22,
                night ? gold : emerald, amiriBold, Gravity.CENTER_HORIZONTAL);
        c.addView(dlTitle);
        dlPercent = text("0%", 36, night ? gold : emerald, amiriBold,
                Gravity.CENTER_HORIZONTAL);
        c.addView(dlPercent, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 8));
        dlBar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        dlBar.setMax(1000);
        dlBar.setProgress(0);
        GradientDrawable track = new GradientDrawable();
        track.setColor(trackBg);
        track.setCornerRadius(dp(8));
        GradientDrawable fill = new GradientDrawable(
                GradientDrawable.Orientation.RIGHT_LEFT,
                new int[]{emerald, gold});
        fill.setCornerRadius(dp(8));
        android.graphics.drawable.LayerDrawable layers =
                new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[]{track,
                                new android.graphics.drawable.ClipDrawable(fill,
                                        Gravity.RIGHT,
                                        android.graphics.drawable.ClipDrawable.HORIZONTAL)});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        dlBar.setProgressDrawable(layers);
        c.addView(dlBar, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(14), 8));
        dlSize = text(UpdateDownloader.formatProgress(0, info.apkSize), 16,
                ink, amiri, Gravity.CENTER_HORIZONTAL);
        c.addView(dlSize, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 8));
        dlMsg = text("يبقى البرنامج مفتوحًا كما هو؛ عند الاكتمال تفتح "
                        + "شاشة التثبيت وتبقى علاماتك ومفضلتك وإعداداتك.",
                15, muted, amiri, Gravity.CENTER_HORIZONTAL);
        c.addView(dlMsg, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 6));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        dlPrimary = button("", emerald, Color.WHITE, 18);
        dlSecondary = button("إيقاف", soonBg, ink, 18);
        row.addView(dlPrimary, new LinearLayout.LayoutParams(0, dp(54), 1.3f));
        row.addView(dlSecondary, weightLp(10, 54));
        c.addView(row, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 16));
        dlDialog = new AlertDialog.Builder(this).setView(c).create();
        // أثناء التنزيل لا يُغلق المربع باللمس خارجه ولا بزر الرجوع؛
        // الإيقاف بزرّه الواضح وحده
        dlDialog.setCancelable(false);
        dlDialog.setCanceledOnTouchOutside(false);
        dlDialog.show();
        if (dlDialog.getWindow() != null) {
            dlDialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dlDialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.88f),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void setDownloadStateDownloading(UpdateChecker.Info info) {
        if (dlDialog == null) return;
        dlDialog.setCancelable(false);
        dlDialog.setCanceledOnTouchOutside(false);
        dlTitle.setText("جارٍ تنزيل النسخة الجديدة " + info.versionName);
        dlMsg.setText("يبقى البرنامج مفتوحًا كما هو؛ عند الاكتمال تفتح "
                + "شاشة التثبيت وتبقى علاماتك ومفضلتك وإعداداتك.");
        dlPrimary.setVisibility(View.GONE);
        dlSecondary.setText("إيقاف");
        dlSecondary.setVisibility(View.VISIBLE);
        dlSecondary.setEnabled(true);
        dlSecondary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (dlCancel != null) dlCancel.cancel();
                dlSecondary.setEnabled(false);
                dlSecondary.setText("جارٍ الإيقاف…");
            }
        });
    }

    private void updateDownloadProgress(long downloaded, long total) {
        if (dlBar == null || dlDialog == null || !dlDialog.isShowing()) return;
        int pct = UpdateDownloader.percent(downloaded, total);
        if (pct < 0) {
            dlBar.setIndeterminate(true);
            dlPercent.setText("…");
        } else {
            dlBar.setIndeterminate(false);
            dlBar.setProgress(pct * 10);
            dlPercent.setText(pct + "%");
        }
        dlSize.setText(UpdateDownloader.formatProgress(downloaded, total));
    }

    /** فشل التنزيل: رسالة عربية واضحة وزر إعادة يستأنف من الجزئي. */
    private void setDownloadStateError(UpdateDownloader.Status status) {
        dlDialog.setCancelable(true);
        dlDialog.setCanceledOnTouchOutside(true);
        dlTitle.setText("تعذّر تنزيل النسخة الجديدة");
        String msg;
        switch (status) {
            case HASH_MISMATCH:
            case SIZE_MISMATCH:
            case INVALID_FILE:
                msg = "وصل الملف ناقصًا أو تالفًا فحُذف حمايةً لك، ولم "
                        + "يتغير شيء في برنامجك. اضغط «إعادة المحاولة» "
                        + "لتنزيله من جديد.";
                break;
            case HTTP_ERROR:
                msg = "ردّ خادم GitHub بخطأ أثناء التنزيل، ولم يتغير شيء "
                        + "في برنامجك. تحقق من الإنترنت واضغط «إعادة المحاولة».";
                break;
            case INVALID_URL:
                msg = "رابط التحديث غير صالح فلم يُنزَّل شيء.";
                break;
            default:
                msg = "انقطع الاتصال أثناء التنزيل، ولم يتغير شيء في "
                        + "برنامجك. ما نُزّل محفوظ، واضغط «إعادة المحاولة» "
                        + "فيُستأنف من حيث توقف.";
                break;
        }
        dlMsg.setText(msg);
        dlPrimary.setText("إعادة المحاولة");
        dlPrimary.setVisibility(View.VISIBLE);
        dlPrimary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (dlInfo != null) runUpdateDownload(dlInfo);
            }
        });
        dlSecondary.setText("إغلاق");
        dlSecondary.setEnabled(true);
        dlSecondary.setVisibility(View.VISIBLE);
        dlSecondary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlDialog.dismiss(); }
        });
    }

    /** اكتمل التنزيل والتحقق: شاشة التثبيت مباشرة أو سماح التثبيت أولًا. */
    private void onUpdateDownloaded(final File apkFile) {
        dlTitle.setText("اكتمل تنزيل النسخة الجديدة");
        dlPercent.setText("100%");
        dlBar.setIndeterminate(false);
        dlBar.setProgress(1000);
        if (canInstallPackages()) {
            dlMsg.setText("جارٍ فتح شاشة التثبيت… اضغط «تثبيت» أو "
                    + "«تحديث» فيها، وتبقى علاماتك ومفضلتك وإعداداتك كما هي.");
            dlPrimary.setVisibility(View.GONE);
            dlSecondary.setVisibility(View.GONE);
            launchInstaller(apkFile);
            return;
        }
        // أندرويد 8 فأحدث: سماح «تثبيت برامج غير معروفة» لهذا
        // البرنامج وحده، يُمنح مرة واحدة من الإعدادات
        pendingInstallFile = apkFile;
        dlDialog.setCancelable(true);
        dlDialog.setCanceledOnTouchOutside(true);
        dlMsg.setText("اكتمل التنزيل والتحقق من الملف. حتى يسمح أندرويد "
                + "بالتثبيت من داخل البرنامج: اضغط «فتح الإعدادات» ثم "
                + "فعّل «السماح من هذا المصدر» لمكتبتي الإسلامية وارجع، "
                + "وستفتح شاشة التثبيت مباشرة. هذا السماح لبرنامجك وحده "
                + "ويُطلب مرة واحدة.");
        dlPrimary.setText("فتح الإعدادات");
        dlPrimary.setVisibility(View.VISIBLE);
        dlPrimary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openInstallSettings(); }
        });
        dlSecondary.setText("لاحقًا");
        dlSecondary.setEnabled(true);
        dlSecondary.setVisibility(View.VISIBLE);
        dlSecondary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                pendingInstallFile = null;
                dlDialog.dismiss();
                toast("النسخة الجديدة منزّلة ومحفوظة؛ اضغط «حدّث الآن» "
                        + "مرة أخرى متى شئت لإكمال التثبيت");
            }
        });
    }

    /** هل يسمح أندرويد لهذا البرنامج بطلب تثبيت ملف منزَّل؟ */
    private boolean canInstallPackages() {
        return Build.VERSION.SDK_INT < 26
                || getPackageManager().canRequestPackageInstalls();
    }

    private void openInstallSettings() {
        try {
            startActivity(new Intent(
                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
        } catch (Throwable t) {
            try {
                startActivity(new Intent(
                        android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES));
            } catch (Throwable t2) {
                toast("تعذّر فتح إعدادات السماح بالتثبيت؛ افتح إعدادات "
                        + "الهاتف ثم التطبيقات ثم مكتبتي الإسلامية وفعّل "
                        + "«السماح من هذا المصدر»");
            }
        }
    }

    /** فتح شاشة تثبيت أندرويد للملف المنزَّل والمتحقق منه. */
    private void launchInstaller(final File apkFile) {
        try {
            Intent in = new Intent(Intent.ACTION_VIEW);
            in.setDataAndType(UpdateFileProvider.uriFor(apkFile),
                    UpdateFileProvider.APK_MIME);
            in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(in);
            if (dlDialog != null) dlDialog.dismiss();
        } catch (Throwable t) {
            if (dlDialog == null || !dlDialog.isShowing()) {
                toast("تعذّر فتح شاشة التثبيت؛ النسخة منزّلة ومحفوظة، "
                        + "حاول مرة أخرى من بطاقة التحديث");
                return;
            }
            dlDialog.setCancelable(true);
            dlDialog.setCanceledOnTouchOutside(true);
            dlTitle.setText("تعذّر فتح شاشة التثبيت");
            dlMsg.setText("النسخة الجديدة منزّلة ومتحقق منها ومحفوظة، "
                    + "لكن شاشة التثبيت لم تُفتح. اضغط «تثبيت الآن» "
                    + "للمحاولة مرة أخرى.");
            dlPrimary.setText("تثبيت الآن");
            dlPrimary.setVisibility(View.VISIBLE);
            dlPrimary.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (canInstallPackages()) launchInstaller(apkFile);
                    else onUpdateDownloaded(apkFile);
                }
            });
            dlSecondary.setText("لاحقًا");
            dlSecondary.setEnabled(true);
            dlSecondary.setVisibility(View.VISIBLE);
            dlSecondary.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dlDialog.dismiss(); }
            });
        }
    }

    @Override protected void onResume() {
        super.onResume();
        // الرجوع من إعدادات سماح التثبيت: إن مُنح السماح فُتحت
        // شاشة التثبيت مباشرة للملف المنزَّل المحفوظ
        if (pendingInstallFile != null && canInstallPackages()) {
            File f = pendingInstallFile;
            pendingInstallFile = null;
            launchInstaller(f);
        }
    }

    @Override protected void onPause() {
        super.onPause();
        try {
            if (player != null && playerReady && player.isPlaying()) {
                player.pause();
                if (audioPlayBtn != null) audioPlayBtn.setText("استئناف الاستماع");
            }
        } catch (Exception ignored) { }
    }

    @Override protected void onDestroy() {
        downloadCancelled = true;
        stopAudio();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (screen == 2) showList(book, false);
        else if (screen == 1 || screen == 3) showHome();
        else super.onBackPressed();
    }
}
