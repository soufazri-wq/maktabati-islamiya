package com.djlal.maktabati;

/**
 * اختبار آلي لمنطق بطاقة التحديث (1.14): مقارنة النسخ وتحليل
 * update.json ورفض الفاسد وغير الآمن وغياب الاتصال.
 * يُبنى ويُشغَّل مع UpdateChecker وUpdateDownloader وحدهما:
 *   javac -encoding UTF-8 -d /tmp/ut \
 *     app/src/main/java/com/djlal/maktabati/UpdateChecker.java \
 *     app/src/main/java/com/djlal/maktabati/UpdateDownloader.java \
 *     test/UpdateLogicTest.java
 *   java -cp /tmp/ut com.djlal.maktabati.UpdateLogicTest
 */
public final class UpdateLogicTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    private static String json(int code, String name) {
        return "{\"versionCode\":" + code + ",\"versionName\":\"" + name
                + "\",\"apkUrl\":\"" + UpdateChecker.LATEST_APK_URL
                + "\",\"apkSize\":943632,"
                + "\"apkSha256\":\"" + "a".repeat(64)
                + "\",\"notes\":\"ملاحظات قصيرة\"}";
    }

    public static void main(String[] args) {
        int current = 15; // 1.14

        UpdateChecker.Info newer = UpdateChecker.parse(json(16, "1.15"));
        check("أحدث يُحلَّل", newer != null && newer.versionCode == 16
                && "1.15".equals(newer.versionName)
                && newer.apkSize == 943632
                && newer.apkSha256.length() == 64);
        check("أحدث من الحالية", UpdateChecker.isNewer(newer, current));

        UpdateChecker.Info equal = UpdateChecker.parse(json(15, "1.14"));
        check("مساوٍ ليس أحدث", equal != null
                && !UpdateChecker.isNewer(equal, current));

        UpdateChecker.Info older = UpdateChecker.parse(json(14, "1.13"));
        check("أقدم ليس أحدث", older != null
                && !UpdateChecker.isNewer(older, current));

        check("null ليس أحدث", !UpdateChecker.isNewer(null, current));

        // ملفات فاسدة أو ناقصة تُرفض كلها
        check("فارغ مرفوض", UpdateChecker.parse("") == null);
        check("null مرفوض", UpdateChecker.parse(null) == null);
        check("نص عشوائي مرفوض", UpdateChecker.parse("hello") == null);
        check("مقطوع مرفوض",
                UpdateChecker.parse("{\"versionCode\":16,") == null);
        check("بلا versionCode مرفوض", UpdateChecker.parse(
                "{\"versionName\":\"1.15\",\"apkUrl\":\""
                        + UpdateChecker.LATEST_APK_URL + "\"}") == null);
        check("versionCode كسري مرفوض", UpdateChecker.parse(
                "{\"versionCode\":16.5,\"versionName\":\"1.15\","
                        + "\"apkUrl\":\"" + UpdateChecker.LATEST_APK_URL
                        + "\"}") == null);
        check("versionCode صفر مرفوض",
                UpdateChecker.parse(json(0, "0")) == null);
        check("بصمة فاسدة مرفوضة", UpdateChecker.parse(
                "{\"versionCode\":16,\"versionName\":\"1.15\",\"apkUrl\":\""
                        + UpdateChecker.LATEST_APK_URL
                        + "\",\"apkSha256\":\"xyz\"}") == null);

        // روابط غير آمنة تُرفض: http ومستودع آخر ومضيف آخر
        check("http مرفوض", UpdateChecker.parse(
                "{\"versionCode\":16,\"versionName\":\"1.15\",\"apkUrl\":"
                        + "\"http://github.com/soufazri-wq/maktabati-islamiya"
                        + "/releases/latest/download/Maktabati-Islamiya.apk\"}")
                == null);
        check("مستودع آخر مرفوض", UpdateChecker.parse(
                "{\"versionCode\":16,\"versionName\":\"1.15\",\"apkUrl\":"
                        + "\"https://github.com/soufazri-wq/prayer-times"
                        + "/releases/latest/download/Prayer-Times.apk\"}")
                == null);
        check("مضيف آخر مرفوض", !UpdateChecker.isSafeApkUrl(
                "https://example.com/soufazri-wq/maktabati-islamiya/x.apk"));
        check("الرابط الدائم مقبول",
                UpdateChecker.isSafeApkUrl(UpdateChecker.LATEST_APK_URL));

        // غياب الاتصال: جلب من منفذ مغلق محلي يعيد null بصمت
        check("لا اتصال يعيد null",
                UpdateChecker.fetch("http://127.0.0.1:9/update.json") == null);

        // نسبة التقدم 0-100
        check("نسبة صفر", UpdateDownloader.percent(0, 1000) == 0);
        check("نسبة نصف", UpdateDownloader.percent(500, 1000) == 50);
        check("نسبة كاملة", UpdateDownloader.percent(1000, 1000) == 100);
        check("نسبة مجموع مجهول", UpdateDownloader.percent(5, -1) == -1);

        System.out.println("passed=" + passed + " failed=" + failed);
        if (failed > 0) System.exit(1);
    }
}
