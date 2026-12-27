package com.djlal.maktabati;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * تحميل تحديث البرنامج داخل البرنامج نفسه (1.14، نمط مواقيت الصلاة) بدل المتصفح.
 *
 * ينزّل ملف APK من رابط إصدار GitHub الآمن وحده إلى ملف جزئي
 * (.part) مع استئناف بطلبات Range عند الانقطاع: إن قبل الخادم
 * الاستئناف (206) أكمل من حيث توقف، وإن أعاد الملف كاملًا (200)
 * بدأ من الصفر نظيفًا. بعد الاكتمال يتحقق من الحجم المتوقع
 * وبصمة SHA-256 إن وُجدا في update.json، ومن أن الملف يبدأ
 * بتوقيع ZIP، ثم يُنقل إلى اسمه النهائي ليفتحه مثبّت أندرويد.
 *
 * منطق خالٍ من أندرويد ليُختبر آليًا بخادم محلي، والنقل قابل
 * للتبديل في الاختبارات وحدها؛ النقل الحقيقي لا يقبل إلا
 * https على مضيفات GitHub المعروفة في كل قفزة تحويل.
 */
public final class UpdateDownloader {
    private UpdateDownloader() {}

    /** حد أعلى لحجم ملف التحديث حماية من ملف شاذ. */
    static final long MAX_APK_BYTES = 200L * 1024 * 1024;
    private static final int MAX_REDIRECTS = 6;

    public enum Status {
        SUCCESS, CANCELLED, NETWORK_ERROR, HTTP_ERROR,
        SIZE_MISMATCH, HASH_MISMATCH, INVALID_FILE, INVALID_URL
    }

    public static final class Result {
        public final Status status;
        public final long downloaded;
        public final long total;

        Result(Status status, long downloaded, long total) {
            this.status = status;
            this.downloaded = downloaded;
            this.total = total;
        }

        public boolean ok() { return status == Status.SUCCESS; }
    }

    public interface Listener {
        void onProgress(long downloaded, long total);
    }

    /** علم إلغاء يقطع الاتصال الجاري فيتوقف القراءة فورًا. */
    public static final class CancelFlag {
        private volatile boolean cancelled;
        private volatile HttpURLConnection current;

        public void cancel() {
            cancelled = true;
            HttpURLConnection c = current;
            if (c != null) c.disconnect();
        }

        public boolean isCancelled() { return cancelled; }

        void attach(HttpURLConnection c) {
            current = c;
            if (cancelled) c.disconnect();
        }

        void detach(HttpURLConnection c) {
            if (current == c) current = null;
        }
    }

    /** وسيلة فتح الاتصالات؛ الحقيقية تتحقق من مضيفات GitHub. */
    public interface Transport {
        HttpURLConnection open(String url) throws IOException;
        boolean isAllowedUrl(String url);
    }

    private static final Transport GITHUB_TRANSPORT = new Transport() {
        @Override public HttpURLConnection open(String url) throws IOException {
            HttpURLConnection conn =
                    (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setUseCaches(false);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", "Maktabati-Android");
            return conn;
        }

        @Override public boolean isAllowedUrl(String url) {
            return isAllowedGithubUrl(url);
        }
    };

    /**
     * روابط التحويل المقبولة أثناء تحميل الإصدار: GitHub يحوّل رابط
     * latest إلى مضيف أصول الإصدارات، فيُقبل وحده مع github.com،
     * وكلها https حصرًا فلا ينحرف التحميل لمضيف غريب.
     */
    public static boolean isAllowedGithubUrl(String url) {
        if (url == null) return false;
        try {
            URI u = new URI(url.trim());
            if (!"https".equalsIgnoreCase(u.getScheme())
                    || u.getUserInfo() != null || u.getHost() == null)
                return false;
            String host = u.getHost().toLowerCase(Locale.US);
            return host.equals("github.com")
                    || host.equals("objects.githubusercontent.com")
                    || host.equals("release-assets.githubusercontent.com")
                    || host.equals("github-releases.githubusercontent.com");
        } catch (Throwable t) {
            return false;
        }
    }

    /** النسبة المئوية 0..100، أو ‎-1 إن كان المجموع مجهولًا. */
    public static int percent(long downloaded, long total) {
        if (total <= 0) return -1;
        if (downloaded <= 0) return 0;
        if (downloaded >= total) return 100;
        return (int) (downloaded * 100 / total);
    }

    /** حجم بالميغابايت برقمين عشريين، مثل 0.68. */
    public static String formatMb(long bytes) {
        return String.format(Locale.US, "%.2f", bytes / 1048576.0);
    }

    /** سطر الحجم في مربع التحميل: المحمَّل من المجموع بالميغابايت. */
    public static String formatProgress(long downloaded, long total) {
        if (total > 0)
            return formatMb(downloaded) + " / " + formatMb(total) + " ميغابايت";
        return formatMb(downloaded) + " ميغابايت";
    }

    /** بصمة SHA-256 لملف بصيغة سداسية صغيرة الحروف. */
    public static String sha256Hex(File file) throws IOException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (Throwable t) {
            throw new IOException("SHA-256 unavailable", t);
        }
        try (InputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        StringBuilder sb = new StringBuilder(64);
        for (byte b : md.digest())
            sb.append(String.format(Locale.US, "%02x", b & 0xFF));
        return sb.toString();
    }

    /** هل النص بصمة SHA-256 صالحة الشكل (64 حرفًا سداسيًا)؟ */
    public static boolean isValidSha256(String s) {
        if (s == null || s.length() != 64) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean hex = (c >= '0' && c <= '9')
                    || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!hex) return false;
        }
        return true;
    }

    /**
     * التحقق من ملف مكتمل: الحجم المتوقع إن عُرف، والبصمة إن
     * وُجدت، وتوقيع ZIP في أوله (APK ملف ZIP). لا يحذف شيئًا.
     */
    public static Status verify(File file, long expectedSize, String sha256) {
        return verify(file, expectedSize, sha256, true);
    }

    /** التحقق من ملف مكتمل: الحجم والبصمة وتوقيع ZIP. */
    static Status verify(File file, long expectedSize, String sha256,
                         boolean requireZip) {
        try {
            if (file == null || !file.isFile() || file.length() == 0)
                return Status.INVALID_FILE;
            if (expectedSize > 0 && file.length() != expectedSize)
                return Status.SIZE_MISMATCH;
            if (requireZip) {
                try (InputStream in = new FileInputStream(file)) {
                    int a = in.read(), b = in.read();
                    if (a != 'P' || b != 'K') return Status.INVALID_FILE;
                }
            }
            if (isValidSha256(sha256)
                    && !sha256Hex(file).equalsIgnoreCase(sha256.trim()))
                return Status.HASH_MISMATCH;
            return Status.SUCCESS;
        } catch (IOException e) {
            return Status.NETWORK_ERROR;
        }
    }

    /** بداية النطاق في ترويسة Content-Range، أو ‎-1. */
    public static long contentRangeStart(String header) {
        long[] r = parseContentRange(header);
        return r == null ? -1 : r[0];
    }

    /** المجموع الكلي في ترويسة Content-Range، أو ‎-1 إن كان *. */
    public static long contentRangeTotal(String header) {
        long[] r = parseContentRange(header);
        return r == null ? -1 : r[1];
    }

    private static long[] parseContentRange(String header) {
        // الصيغة: bytes START-END/TOTAL أو bytes */TOTAL
        if (header == null) return null;
        try {
            String h = header.trim().toLowerCase(Locale.US);
            if (!h.startsWith("bytes ")) return null;
            h = h.substring(6).trim();
            int slash = h.indexOf('/');
            if (slash < 0) return null;
            String range = h.substring(0, slash).trim();
            String total = h.substring(slash + 1).trim();
            long start = -1;
            if (!range.equals("*")) {
                int dash = range.indexOf('-');
                if (dash <= 0) return null;
                start = Long.parseLong(range.substring(0, dash).trim());
            }
            long tot = total.equals("*") ? -1 : Long.parseLong(total);
            return new long[]{start, tot};
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * تحميل التحديث إلى partFile مع الاستئناف، ثم التحقق ونقله
     * إلى destFile. عند الإلغاء أو انقطاع الشبكة يبقى الجزئي
     * كما هو ليستأنف المحاولة التالية من حيث توقفت، وعند فساد
     * الحجم أو البصمة يُحذف الجزئي فتبدأ إعادة المحاولة نظيفة.
     * يُستدعى من خيط خلفي فقط.
     */
    public static Result download(String apkUrl, File partFile, File destFile,
                                  long expectedSize, String sha256,
                                  Listener listener, CancelFlag cancel) {
        if (!UpdateChecker.isSafeApkUrl(apkUrl))
            return new Result(Status.INVALID_URL, 0, expectedSize);
        return download(GITHUB_TRANSPORT, apkUrl, partFile, destFile,
                expectedSize, sha256, listener, cancel, true);
    }

    static Result download(Transport transport, String apkUrl, File partFile,
                           File destFile, long expectedSize, String sha256,
                           Listener listener, CancelFlag cancel) {
        return download(transport, apkUrl, partFile, destFile,
                expectedSize, sha256, listener, cancel, true);
    }

    static Result download(Transport transport, String apkUrl, File partFile,
                           File destFile, long expectedSize, String sha256,
                           Listener listener, CancelFlag cancel,
                           boolean requireZip) {
        if (cancel == null) cancel = new CancelFlag();
        long total = expectedSize > 0 ? expectedSize : -1;
        try {
            File parent = partFile.getParentFile();
            if (parent != null) parent.mkdirs();

            // ملف نهائي سليم من محاولة سابقة: لا تحميل من جديد
            if (destFile.isFile()
                    && verify(destFile, expectedSize, sha256, requireZip)
                            == Status.SUCCESS) {
                if (listener != null)
                    listener.onProgress(destFile.length(), destFile.length());
                return new Result(Status.SUCCESS, destFile.length(),
                        destFile.length());
            }

            // جزئي أكبر من المتوقع لا يُوثق به
            if (expectedSize > 0 && partFile.length() > expectedSize)
                partFile.delete();

            boolean retriedFresh = false;
            while (true) {
                long have = partFile.isFile() ? partFile.length() : 0;
                if (expectedSize > 0 && have == expectedSize) break;
                if (cancel.isCancelled())
                    return new Result(Status.CANCELLED, have, total);
                if (listener != null) listener.onProgress(have, total);

                HttpURLConnection conn = null;
                try {
                    conn = openFollowingRedirects(transport, apkUrl, have,
                            cancel);
                    if (conn == null)
                        return new Result(Status.INVALID_URL, have, total);
                    int code = conn.getResponseCode();
                    if (cancel.isCancelled())
                        return new Result(Status.CANCELLED, have, total);

                    if (code == 416) {
                        long rangeTotal = contentRangeTotal(
                                conn.getHeaderField("Content-Range"));
                        if (have > 0 && rangeTotal == have
                                && (expectedSize <= 0
                                        || expectedSize == have)) {
                            total = have;
                            break; // الجزئي مكتمل أصلًا
                        }
                        if (retriedFresh)
                            return new Result(Status.HTTP_ERROR, have, total);
                        retriedFresh = true;
                        partFile.delete();
                        continue;
                    }
                    if (code != HttpURLConnection.HTTP_OK
                            && code != HttpURLConnection.HTTP_PARTIAL) {
                        return new Result(Status.HTTP_ERROR, have, total);
                    }

                    boolean append = false;
                    if (code == HttpURLConnection.HTTP_PARTIAL) {
                        long start = contentRangeStart(
                                conn.getHeaderField("Content-Range"));
                        if (start != have) {
                            if (retriedFresh)
                                return new Result(Status.HTTP_ERROR, have, total);
                            retriedFresh = true;
                            partFile.delete();
                            continue;
                        }
                        append = have > 0;
                        long rangeTotal = contentRangeTotal(
                                conn.getHeaderField("Content-Range"));
                        if (rangeTotal > 0) total = rangeTotal;
                    }
                    if (total <= 0) {
                        long len = conn.getContentLengthLong();
                        if (len > 0) total = (append ? have : 0) + len;
                    }
                    if (expectedSize > 0) total = expectedSize;
                    if (total > MAX_APK_BYTES)
                        return new Result(Status.INVALID_FILE, have, total);

                    long downloaded = append ? have : 0;
                    try (InputStream in = conn.getInputStream();
                         FileOutputStream out =
                                 new FileOutputStream(partFile, append)) {
                        byte[] buf = new byte[65536];
                        long lastReport = downloaded;
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            if (cancel.isCancelled())
                                return new Result(Status.CANCELLED,
                                        downloaded, total);
                            out.write(buf, 0, n);
                            downloaded += n;
                            if (downloaded > MAX_APK_BYTES
                                    || (expectedSize > 0
                                            && downloaded > expectedSize)) {
                                out.close();
                                partFile.delete();
                                return new Result(Status.SIZE_MISMATCH,
                                        downloaded, total);
                            }
                            if (listener != null
                                    && downloaded - lastReport >= 32768) {
                                lastReport = downloaded;
                                listener.onProgress(downloaded, total);
                            }
                        }
                        out.flush();
                    }
                    if (cancel.isCancelled())
                        return new Result(Status.CANCELLED, downloaded, total);
                    if (listener != null) listener.onProgress(downloaded, total);
                    if (total > 0 && downloaded < total)
                        return new Result(Status.NETWORK_ERROR,
                                downloaded, total);
                    break;
                } catch (IOException e) {
                    long haveNow = partFile.isFile() ? partFile.length() : 0;
                    if (cancel.isCancelled())
                        return new Result(Status.CANCELLED, haveNow, total);
                    return new Result(Status.NETWORK_ERROR, haveNow, total);
                } finally {
                    if (conn != null) {
                        cancel.detach(conn);
                        conn.disconnect();
                    }
                }
            }

            if (cancel.isCancelled())
                return new Result(Status.CANCELLED,
                        partFile.isFile() ? partFile.length() : 0, total);
            Status verified = verify(partFile, expectedSize, sha256, requireZip);
            long size = partFile.isFile() ? partFile.length() : 0;
            if (verified != Status.SUCCESS) {
                // ملف فاسد الحجم أو البصمة لا يُستأنف منه؛ إعادة نظيفة
                if (verified == Status.SIZE_MISMATCH
                        || verified == Status.HASH_MISMATCH
                        || verified == Status.INVALID_FILE)
                    partFile.delete();
                return new Result(verified, size, total);
            }
            if (destFile.exists()) destFile.delete();
            if (!partFile.renameTo(destFile)) {
                // نقل بالنسخ إن رفض نظام الملفات إعادة التسمية
                try (InputStream in = new FileInputStream(partFile);
                     FileOutputStream out = new FileOutputStream(destFile)) {
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                partFile.delete();
            }
            if (listener != null) listener.onProgress(size, size);
            return new Result(Status.SUCCESS, size, size);
        } catch (IOException e) {
            long haveNow = partFile.isFile() ? partFile.length() : 0;
            if (cancel.isCancelled())
                return new Result(Status.CANCELLED, haveNow, total);
            return new Result(Status.NETWORK_ERROR, haveNow, total);
        }
    }

    /**
     * فتح الرابط مع تتبّع التحويلات يدويًا حتى تبقى ترويسة Range
     * في كل قفزة ويُتحقق من مضيف كل قفزة. يعيد اتصال الرد النهائي
     * مفتوحًا، أو null إن انحرف تحويل لرابط غير مقبول.
     */
    private static HttpURLConnection openFollowingRedirects(
            Transport transport, String url, long resumeFrom,
            CancelFlag cancel) throws IOException {
        String current = url;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (!transport.isAllowedUrl(current)) return null;
            HttpURLConnection conn = transport.open(current);
            cancel.attach(conn);
            if (resumeFrom > 0)
                conn.setRequestProperty("Range", "bytes=" + resumeFrom + "-");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303
                    || code == 307 || code == 308) {
                String location = conn.getHeaderField("Location");
                cancel.detach(conn);
                conn.disconnect();
                if (location == null || location.trim().isEmpty())
                    return null;
                current = new URL(new URL(current), location.trim())
                        .toExternalForm();
                continue;
            }
            return conn;
        }
        return null;
    }
}
