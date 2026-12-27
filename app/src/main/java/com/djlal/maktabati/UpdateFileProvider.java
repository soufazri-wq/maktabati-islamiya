package com.djlal.maktabati;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * مزوّد ملف التحديث المحمَّل (1.14) بآلية FileProvider نفسها:
 * يسلّم ملف APK المحمَّل داخل مساحة البرنامج الخاصة إلى مثبّت
 * أندرويد برابط content:// مع منح قراءة مؤقت، بدل رابط file://
 * الذي يرفضه أندرويد الحديث. المشروع بلا مكتبة AndroidX، فهذا
 * المزوّد الصغير يقوم بالمهمة وحدها: لا يخدم إلا ملفات .apk
 * داخل مجلد updates في مساحة البرنامج، ولا يُفتح إلا بمنح صريح
 * من البرنامج نفسه (exported=false وgrantUriPermissions).
 */
public class UpdateFileProvider extends ContentProvider {
    public static final String AUTHORITY =
            "com.djlal.maktabati.updateprovider";
    public static final String APK_MIME =
            "application/vnd.android.package-archive";

    /** مجلد ملفات التحديث داخل مساحة البرنامج الخاصة. */
    public static File updatesDir(android.content.Context ctx) {
        return new File(ctx.getFilesDir(), "updates");
    }

    /** رابط المحتوى لملف تحديث محمَّل داخل مجلد updates. */
    public static Uri uriFor(File file) {
        return new Uri.Builder()
                .scheme("content")
                .authority(AUTHORITY)
                .appendPath(file.getName())
                .build();
    }

    /** الملف المقصود برابط محتوى، أو null إن خرج عن مجلد updates. */
    private File resolve(Uri uri) {
        if (getContext() == null) return null;
        String name = uri.getLastPathSegment();
        if (name == null || !name.endsWith(".apk")
                || name.contains("/") || name.contains("\\")
                || name.contains(".."))
            return null;
        try {
            File dir = updatesDir(getContext()).getCanonicalFile();
            File file = new File(dir, name).getCanonicalFile();
            if (!dir.equals(file.getParentFile())) return null;
            return file;
        } catch (Throwable t) {
            return null;
        }
    }

    @Override public boolean onCreate() {
        return true;
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode)
            throws FileNotFoundException {
        File file = resolve(uri);
        if (file == null || !file.isFile())
            throw new FileNotFoundException(String.valueOf(uri));
        return ParcelFileDescriptor.open(file,
                ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public String getType(Uri uri) {
        return resolve(uri) != null ? APK_MIME : null;
    }

    @Override public Cursor query(Uri uri, String[] projection,
                                  String selection, String[] selectionArgs,
                                  String sortOrder) {
        File file = resolve(uri);
        MatrixCursor cursor = new MatrixCursor(new String[]{
                OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        if (file != null && file.isFile())
            cursor.addRow(new Object[]{file.getName(), file.length()});
        return cursor;
    }

    @Override public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override public int update(Uri uri, ContentValues values,
                                String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }

    @Override public int delete(Uri uri, String selection,
                                String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }
}
