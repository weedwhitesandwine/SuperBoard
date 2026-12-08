package io.github.weedwhitesandwine.superboard;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.HashMap;
import java.util.Map;

/** Drawing helpers in layout units (Manta 1280 × 960, Nomad 936 × 702; one unit = two pixels on both). */
final class Ink {
    static final int INK = Color.BLACK, MID = 0xFF444444, SOFT = 0xFF8A8A8A, RULE = 0xFFBBBBBB, TILE = 0xFFECECEC, CHART = 0xFFE4E4E4, BAR = 0xFFC8C8C8;

    private static final Map<String, Typeface> FACES = new HashMap<>();
    private static AssetManager assets;

    static void init(AssetManager a) {
        assets = a;
    }

    static Typeface face(int weight, boolean serif) {
        String key = (serif ? "s" : "f") + weight;
        Typeface t = FACES.get(key);
        if (t == null) {
            try {
                t = new Typeface.Builder(assets, serif ? "fonts/Newsreader.ttf" : "fonts/Figtree.ttf")
                        .setFontVariationSettings(serif ? "'wght' " + weight + ", 'opsz' 36" : "'wght' " + weight)
                        .setFallback(serif ? "serif" : "sans-serif").build();
            } catch (Exception e) {
                t = null;
            }
            if (t == null) t = Typeface.create(serif ? Typeface.SERIF : Typeface.SANS_SERIF, weight >= 600 ? Typeface.BOLD : Typeface.NORMAL);
            FACES.put(key, t);
        }
        return t;
    }

    Canvas c;
    float s = 2f;  // pixels per unit
    final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint bmp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Paint grey = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF rf = new RectF();
    private final Rect src = new Rect();

    Ink() {
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0);
        grey.setColorFilter(new ColorMatrixColorFilter(cm));
    }

    void begin(Canvas canvas, float scale) {
        c = canvas;
        s = scale;
    }

    float px(float u) {
        return u * s;
    }

    void font(float size, int weight, int color, boolean serif) {
        tp.setTypeface(face(weight, serif));
        tp.setTextSize(size * s);
        tp.setColor(color);
        tp.setLetterSpacing(0);
        tp.setTextAlign(Paint.Align.LEFT);
    }

    /** Text with its baseline at y. align: -1 left, 0 centre, 1 right. Returns the width in units. */
    float text(String str, float x, float y, float size, int weight, int color, int align) {
        return text(str, x, y, size, weight, color, align, false, 0);
    }

    float text(String str, float x, float y, float size, int weight, int color, int align, boolean serif, float tracking) {
        if (str == null) return 0;
        font(size, weight, color, serif);
        tp.setLetterSpacing(tracking);
        tp.setTextAlign(align < 0 ? Paint.Align.LEFT : align == 0 ? Paint.Align.CENTER : Paint.Align.RIGHT);
        c.drawText(str, x * s, y * s, tp);
        float w = tp.measureText(str) / s;
        tp.setLetterSpacing(0);
        return w;
    }

    float width(String str, float size, int weight) {
        font(size, weight, INK, false);
        return tp.measureText(str) / s;
    }

    /** Shortens str with an ellipsis to fit w units. */
    String fit(String str, float size, int weight, float w) {
        font(size, weight, INK, false);
        return TextUtils.ellipsize(str, tp, w * s, TextUtils.TruncateAt.END).toString();
    }

    /** Wrapped text block; returns the height used, in units. */
    float para(CharSequence str, float x, float y, float w, float size, int weight, int color, int maxLines, float lineMult, boolean serif) {
        StaticLayout l = layout(str, w, size, weight, color, maxLines, lineMult, serif);
        c.save();
        c.translate(x * s, y * s);
        l.draw(c);
        c.restore();
        return l.getHeight() / s;
    }

    float paraHeight(CharSequence str, float w, float size, int weight, int maxLines, float lineMult, boolean serif) {
        return layout(str, w, size, weight, INK, maxLines, lineMult, serif).getHeight() / s;
    }

    private StaticLayout layout(CharSequence str, float w, float size, int weight, int color, int maxLines, float lineMult, boolean serif) {
        TextPaint p = new TextPaint(tp);
        p.setTypeface(face(weight, serif));
        p.setTextSize(size * s);
        p.setColor(color);
        p.setTextAlign(Paint.Align.LEFT);
        return StaticLayout.Builder.obtain(str, 0, str.length(), p, Math.max(1, (int) (w * s)))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0, lineMult)
                .setIncludePad(false).setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END).build();
    }

    void rect(float x, float y, float w, float h, float r, int color) {
        fill.setColor(color);
        fill.setStyle(Paint.Style.FILL);
        rf.set(x * s, y * s, (x + w) * s, (y + h) * s);
        c.drawRoundRect(rf, r * s, r * s, fill);
    }

    void frame(float x, float y, float w, float h, float r, float stroke, int color) {
        line.setColor(color);
        line.setStrokeWidth(stroke * s);
        float o = stroke / 2;
        rf.set((x + o) * s, (y + o) * s, (x + w - o) * s, (y + h - o) * s);
        c.drawRoundRect(rf, r * s, r * s, line);
    }

    void hline(float x1, float x2, float y, float stroke, int color) {
        fill.setColor(color);
        fill.setStyle(Paint.Style.FILL);
        c.drawRect(x1 * s, y * s, x2 * s, (y + stroke) * s, fill);
    }

    void vline(float x, float y1, float y2, float stroke, int color) {
        fill.setColor(color);
        fill.setStyle(Paint.Style.FILL);
        c.drawRect(x * s, y1 * s, (x + stroke) * s, y2 * s, fill);
    }

    void circle(float x, float y, float r, int color) {
        fill.setColor(color);
        fill.setStyle(Paint.Style.FILL);
        c.drawCircle(x * s, y * s, r * s, fill);
    }

    void icon(Bitmap b, float x, float y, float size) {
        if (b == null) return;
        src.set(0, 0, b.getWidth(), b.getHeight());
        rf.set(x * s, y * s, (x + size) * s, (y + size) * s);
        c.drawBitmap(b, src, rf, bmp);
    }

    /** A picture fitted inside the box, in greys. */
    void picture(Bitmap b, float x, float y, float w, float h) {
        if (b == null) return;
        float k = Math.min(w / b.getWidth(), h / b.getHeight());
        float dw = b.getWidth() * k, dh = b.getHeight() * k;
        src.set(0, 0, b.getWidth(), b.getHeight());
        rf.set((x + (w - dw) / 2) * s, (y + (h - dh) / 2) * s, (x + (w + dw) / 2) * s, (y + (h + dh) / 2) * s);
        c.drawBitmap(b, src, rf, grey);
    }

    Path path() {
        return new Path();
    }

    void fillPath(Path p, int color) {
        fill.setColor(color);
        fill.setStyle(Paint.Style.FILL);
        c.drawPath(p, fill);
    }

    void strokePath(Path p, float stroke, int color) {
        line.setColor(color);
        line.setStrokeWidth(stroke * s);
        c.drawPath(p, line);
    }

    /** Diagonal stripes inside a rounded box (one calendar's mark). */
    void stripes(float x, float y, float w, float h, float r, int bg, int ink, float gap, float lw) {
        rect(x, y, w, h, r, bg);
        c.save();
        Path p = new Path();
        rf.set(x * s, y * s, (x + w) * s, (y + h) * s);
        p.addRoundRect(rf, r * s, r * s, Path.Direction.CW);
        c.clipPath(p);
        line.setColor(ink);
        line.setStrokeWidth(lw * s);
        for (float d = -h; d < w + h; d += gap) c.drawLine((x + d) * s, (y + h) * s, (x + d + h) * s, y * s, line);
        c.restore();
    }

    /** A calendar's mark: 0 solid, 1 outline, 2 stripes. */
    void mark(int m, float x, float y, float size) {
        float r = size * 0.22f;
        if (m == 0) rect(x, y, size, size, r, Ink.INK);
        else if (m == 1) frame(x, y, size, size, r, Math.max(1.5f, size * 0.19f), Ink.INK);
        else {
            stripes(x, y, size, size, r, 0xFFFFFFFF, Ink.INK, size * 0.42f, size * 0.17f);
            frame(x, y, size, size, r, Math.max(1.2f, size * 0.11f), Ink.INK);
        }
    }

    /** A hollow circle. */
    void ring(float x, float y, float r, float stroke, int color) {
        line.setColor(color);
        line.setStrokeWidth(stroke * s);
        c.drawCircle(x * s, y * s, r * s, line);
    }
}
