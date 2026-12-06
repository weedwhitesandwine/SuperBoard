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

/** The photos in MyStyle › Plugins › SuperBoard › Pictures, beside the Supernote plugins' own folders. */
final class Photos {
    private Photos() {}

    static File dir() {
        return new File(Environment.getExternalStorageDirectory(), "MyStyle/Plugins/SuperBoard/Pictures");
    }

    /** Where 1.0.0 and 1.0.1 kept them. */
    static File oldDir() {
        return new File(Environment.getExternalStorageDirectory(), "Document/SuperBoard/Pictures");
    }

    static void ensureDir() {
        try {
            File d = dir();
            if (!d.isDirectory()) d.mkdirs();
            File old = oldDir();
            if (old.isDirectory()) {
                moveInto(old, d);
                // only empty folders are taken away; anything that couldn't move stays where it was
                old.delete();
                old.getParentFile().delete();
            }
        } catch (Exception ignored) {
        }
    }

    /** Moves everything in from into to, keeping subfolders; never overwrites a file already there. */
    private static void moveInto(File from, File to) {
        File[] fs = from.listFiles();
        if (fs == null) return;
        for (File f : fs) {
            File t = new File(to, f.getName());
            if (f.isDirectory()) {
                if (!t.isDirectory()) t.mkdirs();
                moveInto(f, t);
                f.delete();
            } else if (!t.exists()) {
                f.renameTo(t);
            }
        }
    }

    /** The folder the user chose for photos, or SuperBoard's own. */
    static File source(Prefs p) {
        String d = p.photoDir();
        return d.isEmpty() ? dir() : new File(d);
    }

    /** The places a folder can be chosen from: the tablet's own storage, then any SD card. {path, name} */
    static List<String[]> roots() {
        List<String[]> out = new ArrayList<>();
        out.add(new String[]{Environment.getExternalStorageDirectory().getPath(), I18n.t("tablet")});
        File[] vs = new File("/storage").listFiles();   // removable cards appear here as /storage/XXXX-XXXX
        if (vs != null) {
            java.util.Arrays.sort(vs);
            int n = 0;
            for (File v : vs) {
                String nm = v.getName();
                if (nm.equals("emulated") || nm.equals("self") || !v.isDirectory() || !v.canRead()) continue;
                n++;
                out.add(new String[]{v.getPath(), I18n.t("sd_card") + (n > 1 ? " " + n : "")});
            }
        }
        return out;
    }

    /** A folder as people see it: "SD card › DCIM › Camera". */
    static String pretty(File f) {
        if (f.equals(dir())) return I18n.t("own_folder");
        String p = f.getPath();
        for (String[] r : roots()) {
            if (p.equals(r[0])) return r[1];
            if (p.startsWith(r[0] + "/")) return r[1] + " › " + p.substring(r[0].length() + 1).replace("/", " › ");
        }
        // a card that has been taken out: /storage/XXXX-XXXX/...
        String[] parts = p.split("/");
        if (parts.length >= 3 && parts[1].equals("storage") && !parts[2].equals("emulated") && !parts[2].equals("self")) {
            StringBuilder b = new StringBuilder(I18n.t("sd_card"));
            for (int i = 3; i < parts.length; i++) b.append(" › ").append(parts[i]);
            return b.toString();
        }
        return p;
    }

    /** Every picture in the folder and its subfolders (four levels down), by name. */
    static List<File> list(File root) {
        return list(root, () -> false);
    }

    /** As list(root), giving up early once stop says so (the answer is then incomplete and unused). */
    static List<File> list(File root, java.util.function.BooleanSupplier stop) {
        List<File> out = new ArrayList<>();
        walk(root, out, 0, stop);
        out.sort((a, b) -> a.getPath().compareToIgnoreCase(b.getPath()));
        return out;
    }

    private static void walk(File d, List<File> out, int depth, java.util.function.BooleanSupplier stop) {
        File[] fs = d.listFiles();
        if (fs == null || depth > 4 || stop.getAsBoolean()) return;
        for (File f : fs) {
            String name = f.getName();
            if (name.startsWith(".")) continue;
            if (f.isDirectory()) {
                // apps' own files and the card's recovered fragments are not anyone's photos
                if (!name.equals("Android") && !name.equals("LOST.DIR")) walk(f, out, depth + 1, stop);
            }
            else {
                String n = f.getName().toLowerCase(Locale.ROOT);
                if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".bmp") || n.endsWith(".gif"))
                    out.add(f);
            }
        }
    }

    /** Decodes a photo no bigger than needed for a w × h pixel box, turned the right way up. */
    static Bitmap decode(File f, int w, int h) {
        return decode(f, w, h, Bitmap.Config.ARGB_8888);
    }

    static Bitmap decode(File f, int w, int h, Bitmap.Config cfg) {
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
            o.inPreferredConfig = cfg;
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
