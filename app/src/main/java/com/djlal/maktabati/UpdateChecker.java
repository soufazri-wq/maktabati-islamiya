package com.djlal.maktabati;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * فحص تحديثات البرنامج من GitHub (1.14، نمط مواقيت الصلاة).
 *
 * يقرأ ملف update.json العام من مستودع سفيان عند كل فتح للبرنامج دون
 * قيد يومي، فإن وجد versionCode أكبر من الحالي انبثقت بطاقة «توجد
 * نسخة جديدة» بزر «حدّث الآن» ينزّل النسخة داخل البرنامج نفسه
 * (انظر UpdateDownloader) وزر «لاحقًا» يخفيها حتى الفتح التالي؛
 * لا تثبيت صامت أبدًا، فالتثبيت بنافذة أندرويد وبضغط المستخدم.
 * الإنترنت في البرنامج لهذا ولصوت الأربعين من مصدره الرسمي فقط؛
 * الكتب والبحث والقراءة تعمل كلها دون إنترنت كما كانت.
 *
 * منطق التحليل والمقارنة والتحقق من الرابط خالٍ من أندرويد ليُختبر آليًا.
 */
public final class UpdateChecker {
    /** ملف التحديثات العام في مستودع سفيان على GitHub. */
    public static final String UPDATE_URL =
            "https://raw.githubusercontent.com/soufazri-wq/maktabati-islamiya/main/update.json";
    /** رابط تحميل أحدث إصدار الثابت (يُكتب في update.json عند النشر). */
    public static final String LATEST_APK_URL =
            "https://github.com/soufazri-wq/maktabati-islamiya/releases/latest/download/Maktabati-Islamiya.apk";

    private static final int MAX_JSON_BYTES = 64 * 1024;

    private UpdateChecker() {}

    /** بيانات أحدث نسخة كما في update.json. */
    public static final class Info {
        public final int versionCode;
        public final String versionName;
        public final String apkUrl;
        public final String notes;
        /** حجم ملف APK بالبايت من update.json، أو 0 إن لم يُذكر. */
        public final long apkSize;
        /** بصمة SHA-256 لملف APK، أو فارغة إن لم تُذكر. */
        public final String apkSha256;

        Info(int versionCode, String versionName, String apkUrl, String notes) {
            this(versionCode, versionName, apkUrl, notes, 0, "");
        }

        Info(int versionCode, String versionName, String apkUrl, String notes,
             long apkSize, String apkSha256) {
            this.versionCode = versionCode;
            this.versionName = versionName;
            this.apkUrl = apkUrl;
            this.notes = notes;
            this.apkSize = apkSize;
            this.apkSha256 = apkSha256 == null ? "" : apkSha256;
        }
    }

    /**
     * تحليل update.json بصيغة:
     * {"versionCode":31,"versionName":"1.30","apkUrl":"https://…",
     *  "notes":"…","apkSize":712345,"apkSha256":"…64 حرفًا سداسيًا…"}
     * الحقلان الأخيران للتحقق من الملف المحمَّل
     * داخل البرنامج؛ النسخ القديمة تتجاهلهما كأي حقل زائد فتبقى
     * متوافقة. يعيد null عند أي خلل (ناقص، نوع خاطئ، رابط غير
     * آمن، حجم أو بصمة فاسدا الشكل) فلا يُعرض تحديث مشبوه.
     */
    public static Info parse(String json) {
        if (json == null) return null;
        try {
            Parser p = new Parser(json);
            Integer code = null;
            String name = null, apk = null, notes = "";
            long apkSize = 0;
            String apkSha256 = "";
            p.expect('{');
            p.skipWs();
            if (!p.consume('}')) {
                while (true) {
                    String key = p.string();
                    p.expect(':');
                    p.skipWs();
                    if ("versionCode".equals(key)) {
                        code = p.integer();
                    } else if ("versionName".equals(key)) {
                        name = p.string();
                    } else if ("apkUrl".equals(key)) {
                        apk = p.string();
                    } else if ("notes".equals(key)) {
                        notes = p.string();
                    } else if ("apkSize".equals(key)) {
                        apkSize = p.longInteger();
                    } else if ("apkSha256".equals(key)) {
                        apkSha256 = p.string();
                    } else {
                        p.skipValue();
                    }
                    p.skipWs();
                    if (p.consume('}')) break;
                    p.expect(',');
                }
            }
            p.skipWs();
            if (!p.atEnd()) return null;
            if (code == null || code <= 0) return null;
            if (name == null || name.trim().isEmpty()) return null;
            if (!isSafeApkUrl(apk)) return null;
            if (apkSize < 0) return null;
            String sha = apkSha256 == null ? "" : apkSha256.trim();
            if (!sha.isEmpty() && !UpdateDownloader.isValidSha256(sha))
                return null;
            return new Info(code, name.trim(), apk.trim(),
                    notes == null ? "" : notes.trim(), apkSize,
                    sha.toLowerCase(java.util.Locale.US));
        } catch (Throwable t) {
            return null;
        }
    }

    /** هل النسخة المنشورة أحدث من المثبّتة؟ */
    public static boolean isNewer(Info info, int currentVersionCode) {
        return info != null && info.versionCode > currentVersionCode;
    }

    /**
     * رابط التحميل المقبول وحده: https على github.com وفي مستودع البرنامج
     * نفسه، فلا يفتح البرنامج رابطًا غريبًا لو تغيّر ملف التحديثات.
     */
    public static boolean isSafeApkUrl(String url) {
        if (url == null) return false;
        try {
            URI u = new URI(url.trim());
            return "https".equalsIgnoreCase(u.getScheme())
                    && "github.com".equalsIgnoreCase(u.getHost())
                    && u.getUserInfo() == null
                    && u.getPath() != null
                    && u.getPath().startsWith("/soufazri-wq/maktabati-islamiya/")
                    && u.getPath().endsWith(".apk");
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * جلب update.json وتحليله. يعيد null عند غياب الإنترنت أو أي فشل؛
     * يُستدعى من خيط خلفي فقط.
     */
    public static Info fetch() {
        return fetch(UPDATE_URL);
    }

    /** جلب من رابط بعينه؛ للاختبارات الآلية (غياب الاتصال يعيد null). */
    static Info fetch(String url) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setUseCaches(false);
            conn.setRequestProperty("User-Agent", "Maktabati-Android");
            conn.setRequestProperty("Cache-Control", "no-cache");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > MAX_JSON_BYTES) return null;
                }
                return parse(new String(out.toByteArray(), StandardCharsets.UTF_8));
            }
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** محلّل JSON صغير لكائن مسطّح (نصوص وأعداد)، يكفي صيغة update.json. */
    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) { this.s = s; }

        boolean atEnd() { return i >= s.length(); }

        void skipWs() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++;
                else break;
            }
        }

        boolean consume(char c) {
            skipWs();
            if (i < s.length() && s.charAt(i) == c) { i++; return true; }
            return false;
        }

        void expect(char c) {
            if (!consume(c)) throw new IllegalArgumentException("expected " + c);
        }

        String string() {
            skipWs();
            if (i >= s.length() || s.charAt(i) != '"')
                throw new IllegalArgumentException("expected string");
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= s.length()) break;
                    char e = s.charAt(i++);
                    switch (e) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (i + 4 > s.length())
                                throw new IllegalArgumentException("bad \\u");
                            sb.append((char) Integer.parseInt(
                                    s.substring(i, i + 4), 16));
                            i += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("bad escape");
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("unterminated string");
        }

        long longInteger() {
            skipWs();
            int start = i;
            if (i < s.length() && s.charAt(i) == '-') i++;
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            if (i == start || (i == start + 1 && s.charAt(start) == '-'))
                throw new IllegalArgumentException("expected integer");
            if (i < s.length() && ".eE".indexOf(s.charAt(i)) >= 0)
                throw new IllegalArgumentException("not an integer");
            return Long.parseLong(s.substring(start, i));
        }

        int integer() {
            skipWs();
            int start = i;
            if (i < s.length() && s.charAt(i) == '-') i++;
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            if (i == start || (i == start + 1 && s.charAt(start) == '-'))
                throw new IllegalArgumentException("expected integer");
            // لا كسور ولا أسّ في versionCode
            if (i < s.length() && ".eE".indexOf(s.charAt(i)) >= 0)
                throw new IllegalArgumentException("versionCode not integer");
            return Integer.parseInt(s.substring(start, i));
        }

        void skipValue() {
            skipWs();
            if (i >= s.length()) throw new IllegalArgumentException("no value");
            char c = s.charAt(i);
            if (c == '"') { string(); return; }
            if (c == '{' || c == '[') {
                char open = c, close = c == '{' ? '}' : ']';
                int depth = 0;
                while (i < s.length()) {
                    char ch = s.charAt(i);
                    if (ch == '"') { string(); continue; }
                    i++;
                    if (ch == open) depth++;
                    else if (ch == close && --depth == 0) return;
                }
                throw new IllegalArgumentException("unterminated value");
            }
            while (i < s.length() && ",}] \t\n\r".indexOf(s.charAt(i)) < 0) i++;
        }
    }
}
