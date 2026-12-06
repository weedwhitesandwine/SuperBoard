package io.github.weedwhitesandwine.superboard;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.os.Environment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The photos in Document › SuperBoard › Pictures. */
final class Photos {
    private Photos() {}

    static File dir() {
        return new File(Environment.getExternalStorageDirectory(), "Document/SuperBoard/Pictures");
    }

    static void ensureDir() {
        try {
            File d = dir();
            if (!d.isDirectory()) d.mkdirs();
        } catch (Exception ignored) {
        }
    }

    /** Every picture in the folder and its subfolders, by name. */
    static List<File> list() {
        List<File> out = new ArrayList<>();
        walk(dir(), out, 0);
        out.sort((a, b) -> a.getPath().compareToIgnoreCase(b.getPath()));
        return out;
    }

    private static void walk(File d, List<File> out, int depth) {
        File[] fs = d.listFiles();
        if (fs == null || depth > 4) return;
        for (File f : fs) {
            if (f.getName().startsWith(".")) continue;
            if (f.isDirectory()) walk(f, out, depth + 1);
            else {
                String n = f.getName().toLowerCase(Locale.ROOT);
                if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".bmp") || n.endsWith(".gif"))
                    out.add(f);
            }
        }
    }

    /** Decodes a photo no bigger than needed for a w × h pixel box, turned the right way up. */
    static Bitmap decode(File f, int w, int h) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getPath(), o);
            if (o.outWidth <= 0) return null;
            int rot = 0;
            try {
                int or = new ExifInterface(f.getPath()).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                rot = or == ExifInterface.ORIENTATION_ROTATE_90 ? 90 : or == ExifInterface.ORIENTATION_ROTATE_180 ? 180 : or == ExifInterface.ORIENTATION_ROTATE_270 ? 270 : 0;
            } catch (Exception ignored) {
            }
            int sw = rot % 180 == 0 ? o.outWidth : o.outHeight, sh = rot % 180 == 0 ? o.outHeight : o.outWidth;
            int sample = 1;
            while (sw / (sample * 2) >= w && sh / (sample * 2) >= h) sample *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            Bitmap b = BitmapFactory.decodeFile(f.getPath(), o);
            if (b == null || rot == 0) return b;
            Matrix m = new Matrix();
            m.postRotate(rot);
            Bitmap r = Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true);
            if (r != b) b.recycle();
            return r;
        } catch (OutOfMemoryError | Exception e) {
            return null;
        }
    }

    static List<File> shuffled(List<File> in) {
        List<File> l = new ArrayList<>(in);
        java.util.Collections.shuffle(l);
        return l;
    }
}
