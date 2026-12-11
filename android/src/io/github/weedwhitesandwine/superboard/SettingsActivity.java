package io.github.weedwhitesandwine.superboard;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Settings, drawn for e-ink: black on white, big targets, no animation. */
public class SettingsActivity extends Activity {
    private Prefs prefs;
    private Fetch fetch;
    private float s = 2f;
    private boolean nomad;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final ExecutorService bg = Executors.newSingleThreadExecutor();
    private boolean onMain = true;
    private int job;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = new Prefs(this);
        fetch = new Fetch(this, prefs);
        Ink.init(getAssets());
        int w = Math.max(getResources().getDisplayMetrics().widthPixels, getResources().getDisplayMetrics().heightPixels);
        nomad = w < 2200;
        s = w / (nomad ? 936f : 1280f);
        main();
    }

    @Override
    protected void onPause() {
        super.onPause();
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        // Leaving for anywhere but the board closes SuperBoard altogether, settings and board both.
        android.os.PowerManager pm = (android.os.PowerManager) getSystemService(POWER_SERVICE);
        boolean screenOn = pm == null || pm.isInteractive();
        if (screenOn && !isChangingConfigurations() && !isFinishing()) finishAffinity();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setRequestedOrientation(prefs.orientation());
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        curKind = "";
        main();
    }

    boolean portrait() {
        return getResources().getDisplayMetrics().heightPixels > getResources().getDisplayMetrics().widthPixels;
    }

    /** Screen width in layout units. */
    float widthUnits() {
        return getResources().getDisplayMetrics().widthPixels / s;
    }

    @Override
    public void onBackPressed() {
        if (onMain) super.onBackPressed();
        else main();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopServer();
        bg.shutdownNow();
    }

    private void changed() {
        prefs.p.edit().putBoolean("dirty", true).apply();
    }

    // ---------------------------------------------------------------- building blocks
    int u(float v) {
        return Math.round(v * s);
    }

    TextView text(CharSequence str, float size, int weight, int color) {
        TextView t = new TextView(this);
        t.setText(str);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * s);
        t.setTypeface(Ink.face(weight, false));
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        return t;
    }

    View h2(String title) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        View rule = new View(this);
        rule.setBackgroundColor(Color.BLACK);
        l.addView(rule, new LinearLayout.LayoutParams(-1, Math.max(2, u(1.5f))));
        TextView t = text(title.toUpperCase(I18n.locale()), 14, 700, Color.BLACK);
        t.setLetterSpacing(0.14f);
        t.setPadding(0, u(12), 0, u(10));
        l.addView(t);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = u(16);
        l.setLayoutParams(lp);
        return l;
    }

    TextView note(String str) {
        TextView t = text(str, 13, 500, Ink.MID);
        t.setPadding(0, u(6), 0, u(2));
        t.setLineSpacing(0, 1.2f);
        return t;
    }

    TextView pill(String label, boolean on, Runnable click) {
        TextView t = text(label, nomad ? 15 : 16, on ? 700 : 500, on ? Color.WHITE : Color.BLACK);
        t.setPadding(u(14), u(7), u(14), u(7));
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(u(40));
        if (on) d.setColor(Color.BLACK);
        else {
            d.setColor(Color.WHITE);
            d.setStroke(Math.max(2, u(1.5f)), Color.BLACK);
        }
        t.setBackground(d);
        t.setOnClickListener(v -> click.run());
        return t;
    }

    Flow flow(View... kids) {
        Flow f = new Flow(this, u(8), u(8));
        for (View k : kids) f.addView(k);
        return f;
    }

    View markRow(String label, boolean on, boolean round, float size, Runnable click) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(u(size * 2.1f));
        Mark m = new Mark(this, on, round, Math.max(2, u(1.8f)));
        int ms = u(size + 3);
        r.addView(m, new LinearLayout.LayoutParams(ms, ms));
        TextView t = text(label, size, on ? 600 : 500, Color.BLACK);
        t.setPadding(u(10), 0, 0, 0);
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        r.setOnClickListener(v -> click.run());
        return r;
    }

    View box(String label, Runnable click) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(u(12), u(9), u(12), u(9));
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(u(8));
        d.setColor(Color.WHITE);
        d.setStroke(Math.max(2, u(2)), Color.BLACK);
        r.setBackground(d);
        TextView t = text(label, 17, 600, Color.BLACK);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(text("›", 22, 600, Color.BLACK));
        r.setOnClickListener(v -> click.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = u(8);
        r.setLayoutParams(lp);
        return r;
    }

    LinearLayout column() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        return c;
    }

    /** A page with a title bar: title, optional subtitle, and a button on the right. */
    LinearLayout page(String title, String button, Runnable click) {
        LinearLayout root = column();
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(u(nomad ? 22 : 34), u(nomad ? 16 : 24), u(nomad ? 22 : 34), 0);
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.addView(text(title, nomad ? 28 : 34, 800, Color.BLACK), new LinearLayout.LayoutParams(0, -2, 1));
        TextView btn = pill(button, true, click);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_PX, u(18));
        btn.setPadding(u(22), u(9), u(22), u(9));
        bar.addView(btn);
        root.addView(bar);
        View rule = new View(this);
        rule.setBackgroundColor(Color.BLACK);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, u(3));
        lp.topMargin = u(nomad ? 10 : 14);
        root.addView(rule, lp);
        return root;
    }

    ScrollView scroll(View content) {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(true);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        content.setPadding(0, content.getPaddingTop(), 0, u(40));
        sv.addView(content);
        return sv;
    }

    private ScrollView curScroll;
    private String curKind = "";

    /** Puts a page on screen; redrawing the same page keeps its scroll position. */
    void show(LinearLayout root, ScrollView body, String kind) {
        onMain = kind.equals("main");
        int keep = kind.equals(curKind) && curScroll != null ? curScroll.getScrollY() : 0;
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        curScroll = body;
        curKind = kind;
        if (keep > 0) body.post(() -> body.scrollTo(0, keep));
    }

    static String minutes(int m) {
        if (m < 60) return I18n.f("min", m);
        if (m == 60) return I18n.t("hour");
        return I18n.f("hours", m / 60);
    }

    static String seconds(int sec) {
        if (sec < 60) return I18n.f("sec", sec);
        return minutes(sec / 60);
    }

    // ---------------------------------------------------------------- the main page
    private void main() {
        job++;
        stopServer();
        LinearLayout root = page(I18n.t("settings"), I18n.t("done"), this::finish);
        LinearLayout cols = new LinearLayout(this);
        cols.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout c1 = column(), c2 = column(), c3 = column();
        float gap = nomad ? 22 : 34;
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, -2, 1);
        lp2.leftMargin = u(gap);
        lp3.leftMargin = u(gap);
        boolean port = portrait();
        cols.addView(c1, lp1);
        if (port) c1.addView(c2);  // moved below column 1 at the end
        else cols.addView(c2, lp2);
        cols.addView(c3, lp3);

        // column 1: language, city, time zone, units
        c1.addView(h2(I18n.t("language")));
        Flow langs = flow();
        for (String[] l : Catalog.LANGS)
            langs.addView(pill(l[1], prefs.lang().equals(l[0]), () -> { prefs.lang(l[0]); changed(); main(); }));
        c1.addView(langs);

        c1.addView(h2(I18n.t("orient")));
        c1.addView(flow(
                pill(I18n.t("landscape"), !prefs.orient().equals("portrait"), () -> { prefs.orient("landscape"); setRequestedOrientation(prefs.orientation()); main(); }),
                pill(I18n.t("portrait"), prefs.orient().equals("portrait"), () -> { prefs.orient("portrait"); setRequestedOrientation(prefs.orientation()); main(); })));

        c1.addView(h2(I18n.t("city")));
        String cityNow = prefs.hasCity() ? prefs.cityName() + (prefs.cityCountry().isEmpty() ? "" : ", " + countryName(prefs.cityCountry())) : I18n.t("city_none");
        TextView cn = text(cityNow, 18, 700, prefs.hasCity() ? Color.BLACK : Ink.MID);
        cn.setPadding(0, 0, 0, u(8));
        c1.addView(cn);
        LinearLayout sr = new LinearLayout(this);
        sr.setGravity(Gravity.CENTER_VERTICAL);
        EditText q = new EditText(this);
        q.setHint(I18n.t("city_hint"));
        q.setSingleLine(true);
        q.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        q.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        q.setTextSize(TypedValue.COMPLEX_UNIT_PX, u(17));
        q.setTypeface(Ink.face(500, false));
        q.setTextColor(Color.BLACK);
        q.setHintTextColor(Ink.SOFT);
        q.setPadding(u(10), u(7), u(10), u(7));
        GradientDrawable qb = new GradientDrawable();
        qb.setCornerRadius(u(8));
        qb.setColor(Color.WHITE);
        qb.setStroke(Math.max(2, u(2)), Color.BLACK);
        q.setBackground(qb);
        sr.addView(q, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout results = column();
        Runnable search = () -> citySearch(q, results);
        TextView go = pill(I18n.t("search"), true, search);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-2, -2);
        glp.leftMargin = u(8);
        sr.addView(go, glp);
        q.setOnEditorActionListener((v, id, ev) -> {
            if (id == EditorInfo.IME_ACTION_SEARCH || (ev != null && ev.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                search.run();
                return true;
            }
            return false;
        });
        c1.addView(sr);
        c1.addView(results);

        c1.addView(h2(I18n.t("timezone")));
        String tz = prefs.tzMode();
        c1.addView(markRow(I18n.t("tz_device") + " (" + ZoneId.systemDefault().getId() + ")", tz.equals("device"), true, 16, () -> { prefs.tzMode("device"); main(); }));
        if (prefs.hasCity())
            c1.addView(markRow(I18n.f("tz_city", prefs.cityTz()), tz.equals("city"), true, 16, () -> { prefs.tzMode("city"); main(); }));
        boolean own = !tz.equals("device") && !tz.equals("city");
        c1.addView(markRow(own ? tz.replace('_', ' ') + "  ›" : I18n.t("tz_choose"), own, true, 16, this::zones));

        c1.addView(h2(I18n.t("units")));
        c1.addView(flow(
                pill("°C", !prefs.fahrenheit(), () -> { prefs.fahrenheit(false); changed(); main(); }),
                pill("°F", prefs.fahrenheit(), () -> { prefs.fahrenheit(true); changed(); main(); }),
                pill(I18n.t("h24"), prefs.h24(), () -> { prefs.h24(true); main(); }),
                pill(I18n.t("h12"), !prefs.h24(), () -> { prefs.h24(false); main(); })));

        calendarsSection(c1);

        // column 2: team, markets, what's on screen, update, photos
        c2.addView(h2(I18n.t("card_title")));
        String card = prefs.card();
        boolean quoteOn = card.equals("quote");
        Flow cf = flow(
                pill(I18n.t("team"), card.equals("team"), () -> { prefs.card("team"); changed(); main(); }),
                pill(I18n.t("quote"), quoteOn, () -> { prefs.card("quote"); changed(); main(); }),
                pill(I18n.t("up_next"), card.equals("upnext"), () -> { prefs.card("upnext"); changed(); main(); }));
        cf.setPadding(0, 0, 0, u(10));
        c2.addView(cf);
        if (quoteOn) {
            c2.addView(note(I18n.t("quote_note")));
        } else if (card.equals("upnext")) {
            c2.addView(note(Calendars.any(prefs) ? I18n.t("upnext_note") : I18n.t("upnext_needs")));
        } else {
            String[] lg = Catalog.league(prefs.league());
            c2.addView(box(lg == null || prefs.teamId().isEmpty() ? I18n.t("no_team") : lg[1], this::leagues));
            if (lg != null && !prefs.teamId().isEmpty()) c2.addView(box(prefs.teamName(), () -> teams(lg[0], lg[1])));
        }

        c2.addView(h2(I18n.t("markets")));
        List<String> mk = prefs.list("markets");
        c2.addView(box(I18n.f("markets_n", mk.size()), this::markets));
        StringBuilder names = new StringBuilder();
        for (String id : mk) {
            String[] m = Catalog.market(id);
            if (m == null) continue;
            if (names.length() > 0) names.append(", ");
            names.append(I18n.market(m[3]));
        }
        if (names.length() > 0) {
            TextView nt = note(names.toString());
            nt.setMaxLines(3);
            nt.setEllipsize(TextUtils.TruncateAt.END);
            c2.addView(nt);
        }

        c2.addView(h2(I18n.t("show")));
        String mode = prefs.mode();
        c2.addView(markRow(I18n.t("only_today"), mode.equals("today"), true, 16, () -> { prefs.mode("today"); main(); }));
        c2.addView(markRow(I18n.t("only_briefing"), mode.equals("briefing"), true, 16, () -> { prefs.mode("briefing"); main(); }));
        boolean hasCals = Calendars.any(prefs);
        if (hasCals) c2.addView(markRow(I18n.t("only_agenda"), mode.equals("agenda"), true, 16, () -> { prefs.mode("agenda"); main(); }));
        c2.addView(markRow(I18n.t(hasCals ? "turns3" : "turns"), mode.equals("turns"), true, 16, () -> { prefs.mode("turns"); main(); }));
        if (mode.equals("turns")) {
            LinearLayout sw = column();
            sw.setPadding(u(30), 0, 0, u(6));
            TextView l = text(I18n.t("swap_every"), 13, 600, Ink.MID);
            l.setPadding(0, 0, 0, u(6));
            sw.addView(l);
            Flow f = flow();
            for (int m : new int[]{1, 5, 15, 60}) f.addView(pill(minutes(m), prefs.swapMin() == m, () -> { prefs.swapMin(m); main(); }));
            sw.addView(f);
            c2.addView(sw);
        }
        c2.addView(markRow(I18n.t("only_pictures"), mode.equals("pictures"), true, 16, () -> { prefs.mode("pictures"); main(); }));
        c2.addView(note(I18n.t("can_swipe")));

        c2.addView(h2(I18n.t("update_every")));
        Flow up = flow();
        for (int m : new int[]{1, 5, 15, 30, 60, 360}) up.addView(pill(minutes(m), prefs.updateMin() == m, () -> { prefs.updateMin(m); main(); }));
        c2.addView(up);

        c2.addView(h2(I18n.t("photo_for")));
        Flow ph = flow();
        for (int sec : new int[]{30, 60, 300, 900, 3600}) ph.addView(pill(seconds(sec), prefs.photoSec() == sec, () -> { prefs.photoSec(sec); main(); }));
        ph.addView(pill(I18n.t("one_photo"), prefs.photoSec() == 0, () -> { prefs.photoSec(0); main(); }));
        c2.addView(ph);
        if (prefs.photoSec() == 0) {
            View pb = box(prefs.onePhoto().isEmpty() ? I18n.t("pick_photo") : new File(prefs.onePhoto()).getName(), this::photos);
            ((LinearLayout.LayoutParams) pb.getLayoutParams()).topMargin = u(10);
            c2.addView(pb);
        }
        c2.addView(markRow(I18n.t("clock_tag"), prefs.clockTag(), false, 16, () -> { prefs.clockTag(!prefs.clockTag()); main(); }));
        c2.addView(note(I18n.t("photos_from")));
        c2.addView(box(Photos.pretty(Photos.source(prefs)), () -> { browse = null; folders(); }));

        // column 3: headline sources
        c3.addView(h2(I18n.t("news")));
        c3.addView(markRow(I18n.t("links"), prefs.links(), false, 16, () -> {
            prefs.links(!prefs.links());
            if (prefs.links()) changed();   // headlines kept from before 1.2.5 have no addresses
            main();
        }));
        c3.addView(note(I18n.t("links_note")));
        List<String> on = prefs.list("sources");
        String group = null;
        for (String[] src : orderedSources()) {
            if (!src[0].equals(group)) {
                group = src[0];
                TextView g = text(I18n.t(group), 13, 700, Ink.MID);
                g.setPadding(0, u(10), 0, u(2));
                c3.addView(g);
            }
            boolean ticked = on.contains(src[1]);
            c3.addView(markRow(src[2], ticked, false, 15, () -> {
                List<String> l = prefs.list("sources");
                if (l.contains(src[1])) l.remove(src[1]);
                else l.add(src[1]);
                prefs.list("sources", l);
                changed();
                main();
            }));
        }
        c3.addView(note(I18n.t("news_note")));

        if (port) {
            c1.removeView(c2);
            c1.addView(c2);
        }
        show(root, scroll(cols), "main");
    }

    // ---------------------------------------------------------------- calendars
    private void calendarsSection(LinearLayout col) {
        col.addView(h2(I18n.t("calendars")));
        List<Calendars.Cal> cals = Calendars.list(prefs);
        Map<String, Object[]> st = Calendars.status(fetch);
        for (Calendars.Cal c : cals) {
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(0, u(4), 0, u(8));
            CalMark m = new CalMark(this, c.mark);
            m.setOnClickListener(v -> {
                Calendars.change(prefs, l -> { for (Calendars.Cal x : l) if (x.id.equals(c.id)) x.mark = (x.mark + 1) % 3; });
                main();
            });
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(u(34), u(34));
            mlp.rightMargin = u(10);
            r.addView(m, mlp);
            LinearLayout t = column();
            TextView nm = text(c.name, 17, 700, Color.BLACK);
            nm.setSingleLine(true);
            nm.setEllipsize(TextUtils.TruncateAt.END);
            t.addView(nm);
            TextView sub = note(calStatus(st.get(c.id)));
            sub.setPadding(0, u(3), 0, 0);
            t.addView(sub);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1);
            tlp.rightMargin = u(12);
            r.addView(t, tlp);
            boolean asking = c.id.equals(removing);
            TextView rm = pill(I18n.t(asking ? "remove_q" : "remove"), asking, () -> {
                if (!c.id.equals(removing)) {
                    removing = c.id;
                    main();
                    return;
                }
                removing = null;
                Calendars.change(prefs, l -> l.removeIf(x -> x.id.equals(c.id)));
                if (!Calendars.any(prefs) && prefs.mode().equals("agenda")) prefs.mode("today");
                changed();
                main();
            });
            r.addView(rm);
            col.addView(r);
        }
        if (cals.isEmpty()) col.addView(note(I18n.t("cal_none")));
        else col.addView(note(I18n.t("cal_mark_note")));
        View add = box(I18n.t("add_cal"), this::addCalendar);
        ((LinearLayout.LayoutParams) add.getLayoutParams()).topMargin = u(10);
        col.addView(add);
    }

    private String removing;

    private String calStatus(Object[] s) {
        if (s == null) return I18n.t("cal_waiting");
        int n = (Integer) s[0];
        long ok = (Long) s[1];
        String err = (String) s[2];
        String arg = (String) s[3];
        // the time on the board's own clock (the app's time zone, not necessarily the tablet's)
        String when = ok == 0 ? "" : java.time.Instant.ofEpochMilli(ok).atZone(prefs.zone())
                .format(java.time.format.DateTimeFormatter.ofPattern(prefs.h24() ? "HH:mm" : "h:mm a", I18n.locale()));
        if (!err.isEmpty()) return ok == 0 ? (arg == null ? I18n.t(err) : I18n.f(err, arg)) : I18n.f("cal_stale", when);
        return I18n.f("cal_status", I18n.events(n), when);
    }

    private AddServer server;
    private TextView serverNote;
    private final Runnable closeServer = () -> {
        stopServer();
        if (serverNote != null) serverNote.setText(I18n.t("closed"));
    };

    private void stopServer() {
        h.removeCallbacks(closeServer);
        if (server != null) server.stop();
        server = null;
    }

    private void addCalendar() {
        job++;
        stopServer();
        LinearLayout root = page(I18n.t("add_cal"), I18n.t("back"), this::main);
        boolean port = portrait();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(port ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        row.setPadding(0, u(18), 0, 0);
        LinearLayout left = column(), right = column();
        left.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable fr = new GradientDrawable();
        fr.setCornerRadius(u(18));
        fr.setColor(Color.WHITE);
        fr.setStroke(Math.max(2, u(2)), Color.BLACK);
        left.setBackground(fr);
        left.setPadding(u(24), u(22), u(24), u(22));
        server = new AddServer(prefs, (name, count) -> h.post(() -> {
            if (serverNote != null) serverNote.setText(I18n.f("added", name, I18n.events(count)));
            changed();
        }));
        TextView lead = text(I18n.t("scan_qr"), 18, 600, Color.BLACK);
        lead.setGravity(Gravity.CENTER);
        lead.setLineSpacing(0, 1.2f);
        left.addView(lead);
        if (server.start()) {
            QrView qv = new QrView(this, Qr.of(server.address()));
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(u(nomad ? 250 : 320), u(nomad ? 250 : 320));
            qlp.topMargin = u(14);
            qlp.bottomMargin = u(10);
            left.addView(qv, qlp);
            TextView or = note(I18n.t("or_open"));
            or.setGravity(Gravity.CENTER);
            left.addView(or);
            TextView addr = text(server.address().replace("http://", ""), nomad ? 19 : 24, 800, Color.BLACK);
            addr.setGravity(Gravity.CENTER);
            addr.setPadding(0, u(6), 0, u(12));
            left.addView(addr);
            serverNote = text(I18n.t("waiting"), 16, 600, Ink.MID);
            serverNote.setGravity(Gravity.CENTER);
            left.addView(serverNote);
            h.postDelayed(closeServer, 10 * 60_000L);
        } else {
            server = null;
            serverNote = text(I18n.t("no_wifi"), 18, 700, Color.BLACK);
            serverNote.setPadding(0, u(20), 0, u(20));
            left.addView(serverNote);
        }

        right.addView(h2(I18n.t("where_title")));
        for (String key : new String[]{"where_google", "where_icloud", "where_outlook", "where_proton"}) {
            TextView t = text(I18n.t(key), 15, 500, Color.BLACK);
            t.setLineSpacing(0, 1.25f);
            t.setPadding(0, u(4), 0, u(8));
            right.addView(t);
        }
        right.addView(note(I18n.t("cal_private_note")));
        right.addView(h2(I18n.t("type_instead")));
        EditText q = new EditText(this);
        q.setHint("https://…/basic.ics");
        q.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        q.setTextSize(TypedValue.COMPLEX_UNIT_PX, u(16));
        q.setTypeface(Ink.face(500, false));
        q.setTextColor(Color.BLACK);
        q.setHintTextColor(Ink.SOFT);
        q.setPadding(u(10), u(7), u(10), u(7));
        GradientDrawable qb = new GradientDrawable();
        qb.setCornerRadius(u(8));
        qb.setColor(Color.WHITE);
        qb.setStroke(Math.max(2, u(2)), Color.BLACK);
        q.setBackground(qb);
        right.addView(q, new LinearLayout.LayoutParams(-1, -2));
        TextView typed = note("");
        Flow go = flow(pill(I18n.t("add"), true, () -> {
            String url = q.getText().toString();
            hideKeyboard(q);
            typed.setText(I18n.t("checking"));
            int my = job;
            bg.execute(() -> {
                String msg;
                try {
                    String u = Calendars.normalise(url);
                    String text = Calendars.download(u);
                    int n = Calendars.countAhead(text, prefs.zone());
                    String name = Calendars.feedName(text);
                    if (name.isEmpty()) name = I18n.t("calendar");
                    if (name.length() > 40) name = name.substring(0, 40);
                    Calendars.add(prefs, name, u, Calendars.freeMark(prefs));
                    msg = I18n.f("added", name, I18n.events(n));
                    h.post(this::changed);
                } catch (Calendars.Problem p) {
                    msg = p.words();
                }
                String m = msg;
                h.post(() -> { if (my == job) typed.setText(m); });
            });
        }));
        go.setPadding(0, u(10), 0, 0);
        right.addView(go);
        right.addView(typed);

        LinearLayout.LayoutParams llp = port ? new LinearLayout.LayoutParams(-1, -2) : new LinearLayout.LayoutParams(0, -2, 1);
        LinearLayout.LayoutParams rlp = port ? new LinearLayout.LayoutParams(-1, -2) : new LinearLayout.LayoutParams(0, -2, 1);
        if (port) rlp.topMargin = u(10);
        else rlp.leftMargin = u(nomad ? 22 : 34);
        row.addView(left, llp);
        row.addView(right, rlp);
        show(root, scroll(row), "addcal");
    }

    /** Sources with the groups for the chosen language first. */
    private List<String[]> orderedSources() {
        String lang = prefs.lang();
        List<String> first = new ArrayList<>();
        switch (lang) {
            case "es": first.add("g_es"); break;
            case "fr": first.add("g_fr"); break;
            case "de": first.add("g_de"); break;
            case "it": first.add("g_it"); break;
            case "ja": first.add("g_ja"); break;
            case "zh": case "zht": first.add("g_zh"); break;
        }
        List<String[]> out = new ArrayList<>();
        for (String g : first) for (String[] src : Catalog.SOURCES) if (src[0].equals(g)) out.add(src);
        for (String[] src : Catalog.SOURCES) if (!first.contains(src[0])) out.add(src);
        return out;
    }

    static String countryName(String cc) {
        try {
            String n = new Locale("", cc).getDisplayCountry(I18n.locale());
            return n.isEmpty() ? cc : n;
        } catch (Exception e) {
            return cc;
        }
    }

    private void hideKeyboard(View v) {
        InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private void citySearch(EditText q, LinearLayout results) {
        String name = q.getText().toString().trim();
        if (name.isEmpty()) return;
        hideKeyboard(q);
        results.removeAllViews();
        results.addView(note(I18n.t("loading")));
        int my = job;
        String lang = prefs.lang();
        bg.execute(() -> {
            JSONArray r;
            try {
                r = Fetch.geocode(name, lang);
            } catch (Exception e) {
                r = null;
            }
            JSONArray res = r;
            h.post(() -> {
                if (my != job) return;
                results.removeAllViews();
                if (res == null || res.length() == 0) {
                    results.addView(note(res == null ? I18n.t("no_connection") : I18n.t("no_results")));
                    return;
                }
                for (int i = 0; i < res.length(); i++) {
                    JSONObject c = res.optJSONObject(i);
                    if (c == null) continue;
                    String nm = c.optString("name"), a1 = c.optString("admin1"), co = c.optString("country");
                    StringBuilder label = new StringBuilder(nm);
                    if (!a1.isEmpty() && !a1.equals(nm)) label.append(", ").append(a1);
                    if (!co.isEmpty()) label.append(", ").append(co);
                    results.addView(markRow(label.toString(), false, true, 15, () -> {
                        prefs.city(nm, c.optString("country_code").toUpperCase(Locale.ROOT), c.optDouble("latitude"), c.optDouble("longitude"), c.optString("timezone", "UTC"), true);
                        changed();
                        main();
                    }));
                }
            });
        });
    }

    // ---------------------------------------------------------------- sub-pages
    // ---------------------------------------------------------------- where photos come from
    private File browse;   // the folder being looked at; null = the list of storage places

    private void folders() {
        int my = ++job;
        LinearLayout root = page(I18n.t("photos_from"), I18n.t("back"), this::main);
        LinearLayout body = column();
        body.setPadding(0, u(14), 0, 0);
        File cur = Photos.source(prefs);
        body.addView(note(I18n.f("now_from", Photos.pretty(cur))));
        if (!cur.equals(Photos.dir())) {
            View own = box(I18n.t("own_folder"), () -> useFolder(Photos.dir()));
            ((LinearLayout.LayoutParams) own.getLayoutParams()).topMargin = u(10);
            body.addView(own);
        }
        if (browse == null) {
            body.addView(h2(I18n.t("choose_folder")));
            for (String[] r : Photos.roots()) body.addView(box(r[1], () -> { browse = new File(r[0]); folders(); }));
        } else {
            View head = h2("");
            TextView ht = (TextView) ((LinearLayout) head).getChildAt(1);
            ht.setText(Photos.pretty(browse));   // folder names keep their own capitals
            ht.setLetterSpacing(0);
            ht.setTextSize(TypedValue.COMPLEX_UNIT_PX, u(18));
            body.addView(head);
            TextView count = note(I18n.t("counting"));
            body.addView(count);
            Flow acts = flow(pill(I18n.t("use_folder"), true, () -> useFolder(browse)), pill(I18n.t("up"), false, () -> {
                boolean isRoot = false;
                for (String[] r : Photos.roots()) if (r[0].equals(browse.getPath())) isRoot = true;
                browse = isRoot ? null : browse.getParentFile();
                folders();
            }));
            acts.setPadding(0, u(10), 0, u(14));
            body.addView(acts);
            File[] subs = browse.listFiles(File::isDirectory);
            if (subs != null) {
                java.util.Arrays.sort(subs, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
                for (File d : subs) {
                    if (d.getName().startsWith(".") || d.getName().equals("Android")) continue;
                    body.addView(box(d.getName(), () -> { browse = d; folders(); }));
                }
            }
            File here = browse;
            bg.execute(() -> {
                int n = Photos.list(here, () -> my != job).size();
                h.post(() -> { if (my == job) count.setText(I18n.f("n_pics", n)); });
            });
        }
        show(root, scroll(body), "folders:" + (browse == null ? "" : browse.getPath()));
    }

    private void useFolder(File f) {
        prefs.photoDir(f.equals(Photos.dir()) ? "" : f.getPath());
        prefs.onePhoto("");
        browse = null;
        main();
    }

    private LinearLayout grid(int cols, List<View> items) {
        LinearLayout g = column();
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % cols == 0) {
                row = new LinearLayout(this);
                g.addView(row);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            if (i % cols > 0) lp.leftMargin = u(18);
            row.addView(items.get(i), lp);
        }
        if (row != null) for (int i = items.size() % cols; i > 0 && i < cols; i++) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        return g;
    }

    private void zones() {
        job++;
        LinearLayout root = page(I18n.t("timezone"), I18n.t("back"), this::main);
        EditText q = new EditText(this);
        q.setHint(I18n.t("tz_filter"));
        q.setSingleLine(true);
        q.setTextSize(TypedValue.COMPLEX_UNIT_PX, u(17));
        q.setTypeface(Ink.face(500, false));
        q.setTextColor(Color.BLACK);
        q.setHintTextColor(Ink.SOFT);
        GradientDrawable qb = new GradientDrawable();
        qb.setCornerRadius(u(8));
        qb.setStroke(Math.max(2, u(2)), Color.BLACK);
        q.setBackground(qb);
        q.setPadding(u(10), u(7), u(10), u(7));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(-1, -2);
        qlp.topMargin = u(14);
        qlp.bottomMargin = u(8);
        root.addView(q, qlp);
        List<String> all = new ArrayList<>();
        for (String id : ZoneId.getAvailableZoneIds())
            if (id.contains("/") && !id.startsWith("Etc/") && !id.startsWith("SystemV/") && !id.startsWith("US/") && Character.isUpperCase(id.charAt(0)))
                all.add(id);
        Collections.sort(all);
        LinearLayout list = column();
        Runnable fill = () -> {
            list.removeAllViews();
            String f = q.getText().toString().trim().toLowerCase(Locale.ROOT).replace(' ', '_');
            List<View> rows = new ArrayList<>();
            for (String id : all) {
                if (!f.isEmpty() && !id.toLowerCase(Locale.ROOT).contains(f)) continue;
                rows.add(markRow(id.replace('_', ' '), id.equals(prefs.tzMode()), true, 15, () -> { prefs.tzMode(id); main(); }));
                if (rows.size() >= 240) break;
            }
            list.addView(grid(portrait() ? (nomad ? 2 : 3) : (nomad ? 3 : 4), rows));
        };
        fill.run();
        q.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence a, int b, int c, int d) {}
            public void onTextChanged(CharSequence a, int b, int c, int d) {}
            public void afterTextChanged(Editable e) { fill.run(); }
        });
        show(root, scroll(list), "zones");
    }

    private void leagues() {
        job++;
        LinearLayout root = page(I18n.t("choose_league"), I18n.t("back"), this::main);
        List<View> rows = new ArrayList<>();
        boolean none = prefs.teamId().isEmpty();
        rows.add(markRow(I18n.t("no_team"), none, true, 17, () -> {
            prefs.team("", "", "", "", "");
            fetch.file("team.json").delete();
            main();
        }));
        for (String[] l : Catalog.LEAGUES)
            rows.add(markRow(l[1], !none && prefs.league().equals(l[0]), true, 17, () -> teams(l[0], l[1])));
        LinearLayout body = grid(nomad || portrait() ? 2 : 3, rows);
        body.setPadding(0, u(14), 0, 0);
        show(root, scroll(body), "leagues");
    }

    private void teams(String league, String leagueName) {
        int my = ++job;
        LinearLayout root = page(leagueName, I18n.t("back"), this::leagues);
        LinearLayout body = column();
        body.setPadding(0, u(14), 0, 0);
        body.addView(note(I18n.t("loading")));
        show(root, scroll(body), "teams");
        bg.execute(() -> {
            JSONArray t;
            try {
                t = Fetch.teams(league);
            } catch (Exception e) {
                t = null;
            }
            JSONArray teams = t;
            h.post(() -> {
                if (my != job) return;
                body.removeAllViews();
                if (teams == null || teams.length() == 0) {
                    body.addView(note(teams == null ? I18n.t("no_connection") : I18n.t("no_results")));
                    return;
                }
                List<JSONObject> l = new ArrayList<>();
                for (int i = 0; i < teams.length(); i++) l.add(teams.optJSONObject(i));
                l.sort((a, b) -> a.optString("name").compareToIgnoreCase(b.optString("name")));
                List<View> rows = new ArrayList<>();
                for (JSONObject o : l) {
                    boolean cur = prefs.league().equals(league) && prefs.teamId().equals(o.optString("id"));
                    rows.add(markRow(o.optString("name"), cur, true, 16, () -> {
                        prefs.team(league, o.optString("id"), o.optString("name"), o.optString("short"), o.optString("logo"));
                        fetch.file("team.json").delete();
                        changed();
                        main();
                    }));
                }
                body.addView(grid(portrait() ? (nomad ? 2 : 3) : (nomad ? 3 : 4), rows));
            });
        });
    }

    private void markets() {
        job++;
        List<String> on = prefs.list("markets");
        LinearLayout root = page(I18n.t("markets") + "  ·  " + I18n.f("markets_n", on.size()), I18n.t("done"), this::main);
        TextView n = note(I18n.t("markets_note"));
        n.setPadding(0, u(10), 0, u(4));
        root.addView(n);
        Map<String, List<String[]>> groups = new LinkedHashMap<>();
        for (String[] m : Catalog.MARKETS) groups.computeIfAbsent(m[0], k -> new ArrayList<>()).add(m);
        int ncols = portrait() ? (nomad ? 2 : 3) : (nomad ? 3 : 4);
        LinearLayout cols = new LinearLayout(this);
        LinearLayout[] col = new LinearLayout[ncols];
        int[] load = new int[ncols];
        for (int i = 0; i < ncols; i++) {
            col[i] = column();
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) lp.leftMargin = u(24);
            cols.addView(col[i], lp);
        }
        for (Map.Entry<String, List<String[]>> e : groups.entrySet()) {
            int best = 0;
            for (int i = 1; i < ncols; i++) if (load[i] < load[best]) best = i;
            load[best] += e.getValue().size() + 2;
            col[best].addView(h2(I18n.t(e.getKey())));
            for (String[] m : e.getValue()) {
                col[best].addView(markRow(I18n.market(m[3]), on.contains(m[1]), false, 15, () -> {
                    List<String> l = prefs.list("markets");
                    if (l.contains(m[1])) l.remove(m[1]);
                    else l.add(m[1]);
                    prefs.list("markets", l);
                    changed();
                    markets();
                }));
            }
        }
        show(root, scroll(cols), "markets");
    }

    private void photos() {
        int my = ++job;
        LinearLayout root = page(I18n.t("pick_photo"), I18n.t("back"), this::main);
        LinearLayout body = column();
        body.setPadding(0, u(14), 0, 0);
        TextView wait = note(I18n.t("counting"));
        body.addView(wait);
        show(root, scroll(body), "photos");
        File src = Photos.source(prefs);
        bg.execute(() -> {   // an SD card can hold thousands: look through it off the screen's thread
            List<File> found = Photos.list(src, () -> my != job);
            h.post(() -> { if (my == job) photoGrid(body, wait, src, found, my); });
        });
    }

    private void photoGrid(LinearLayout body, TextView wait, File src, List<File> all, int my) {
        if (all.isEmpty()) {
            wait.setText(src.equals(Photos.dir()) ? I18n.t("no_photos") : I18n.f("no_photos_in", Photos.pretty(src)));
            return;
        }
        if (all.size() > 120) {
            wait.setText(I18n.f("first_n", 120, all.size()));
            all = all.subList(0, 120);
        } else body.removeView(wait);
        int ncols = portrait() ? (nomad ? 2 : 3) : (nomad ? 3 : 4);
        List<View> cells = new ArrayList<>();
        List<ImageView> imgs = new ArrayList<>();
        float cw = (widthUnits() - (nomad ? 44 : 68) - 18 * (ncols - 1)) / (float) ncols;
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0);
        for (File f : all) {
            LinearLayout cell = column();
            cell.setPadding(u(6), u(6), u(6), u(6));
            if (f.getPath().equals(prefs.onePhoto())) {
                GradientDrawable d = new GradientDrawable();
                d.setStroke(u(3), Color.BLACK);
                d.setCornerRadius(u(8));
                cell.setBackground(d);
            }
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setColorFilter(new ColorMatrixColorFilter(cm));
            iv.setBackgroundColor(Ink.TILE);
            cell.addView(iv, new LinearLayout.LayoutParams(-1, u((cw - 12) * 0.75f)));
            TextView t = text(f.getName(), 13, 500, Color.BLACK);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            t.setPadding(0, u(6), 0, u(10));
            cell.addView(t);
            cell.setOnClickListener(v -> { prefs.onePhoto(f.getPath()); main(); });
            cells.add(cell);
            imgs.add(iv);
        }
        body.addView(grid(ncols, cells));
        List<File> list = all;
        int tw = u(cw), th = u(cw * 0.75f);
        bg.execute(() -> {
            for (int i = 0; i < list.size(); i++) {
                if (my != job) return;
                // half-size pixels and a fit inside the cell keep 120 thumbnails well within memory
                Bitmap b = Photos.decode(list.get(i), tw, th, Bitmap.Config.RGB_565);
                if (b == null) continue;
                Bitmap small;
                try {
                    float k = Math.min(1f, Math.min(tw / (float) b.getWidth(), th / (float) b.getHeight()));
                    small = Bitmap.createScaledBitmap(b, Math.max(1, Math.round(b.getWidth() * k)), Math.max(1, Math.round(b.getHeight() * k)), true);
                } catch (OutOfMemoryError e) {
                    b.recycle();
                    return;
                }
                if (small != b) b.recycle();
                ImageView iv = imgs.get(i);
                h.post(() -> { if (my == job) iv.setImageBitmap(small); });
            }
        });
    }

    // ---------------------------------------------------------------- small views
    /** A tick box or a radio dot. */
    /** A calendar's mark, drawn as on the board. */
    static final class CalMark extends View {
        private final int mark;
        private final Ink ink = new Ink();

        CalMark(Context c, int mark) {
            super(c);
            this.mark = mark;
        }

        @Override
        protected void onDraw(Canvas c) {
            ink.begin(c, 1);
            float sz = Math.min(getWidth(), getHeight()) * 0.62f;
            ink.mark(mark, (getWidth() - sz) / 2, (getHeight() - sz) / 2, sz);
        }
    }

    /** The QR code that takes a phone to the tablet's add-a-calendar page. */
    static final class QrView extends View {
        private final Qr q;
        private final Paint p = new Paint();

        QrView(Context c, Qr q) {
            super(c);
            this.q = q;
            p.setColor(Color.BLACK);
        }

        @Override
        protected void onDraw(Canvas c) {
            int n = q.size + 8;
            float cell = (float) Math.floor(Math.min(getWidth(), getHeight()) / (float) n);
            float off = (Math.min(getWidth(), getHeight()) - cell * n) / 2 + cell * 4;
            c.drawColor(Color.WHITE);
            for (int y = 0; y < q.size; y++)
                for (int x = 0; x < q.size; x++)
                    if (q.dark[y][x]) c.drawRect(off + x * cell, off + y * cell, off + (x + 1) * cell, off + (y + 1) * cell, p);
        }
    }

    static final class Mark extends View {
        private final boolean on, round;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float stroke;

        Mark(Context c, boolean on, boolean round, float stroke) {
            super(c);
            this.on = on;
            this.round = round;
            this.stroke = stroke;
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), hgt = getHeight(), o = stroke / 2;
            p.setColor(Color.BLACK);
            p.setStrokeWidth(stroke);
            if (round) {
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(w / 2, hgt / 2, w / 2 - o, p);
                if (on) {
                    p.setStyle(Paint.Style.FILL);
                    c.drawCircle(w / 2, hgt / 2, w * 0.27f, p);
                }
            } else {
                p.setStyle(on ? Paint.Style.FILL : Paint.Style.STROKE);
                c.drawRoundRect(o, o, w - o, hgt - o, w * 0.16f, w * 0.16f, p);
                if (on) {
                    p.setStyle(Paint.Style.STROKE);
                    p.setColor(Color.WHITE);
                    p.setStrokeWidth(stroke * 1.2f);
                    p.setStrokeCap(Paint.Cap.ROUND);
                    p.setStrokeJoin(Paint.Join.ROUND);
                    Path t = new Path();
                    t.moveTo(w * 0.24f, hgt * 0.52f);
                    t.lineTo(w * 0.43f, hgt * 0.70f);
                    t.lineTo(w * 0.77f, hgt * 0.32f);
                    c.drawPath(t, p);
                }
            }
        }
    }

    /** Lays children out left to right, wrapping onto new rows. */
    static final class Flow extends ViewGroup {
        private final int hg, vg;

        Flow(Context c, int hg, int vg) {
            super(c);
            this.hg = hg;
            this.vg = vg;
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            int max = MeasureSpec.getSize(ws) - getPaddingLeft() - getPaddingRight();
            int x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                v.measure(MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                if (x > 0 && x + v.getMeasuredWidth() > max) {
                    x = 0;
                    y += rowH + vg;
                    rowH = 0;
                }
                x += v.getMeasuredWidth() + hg;
                rowH = Math.max(rowH, v.getMeasuredHeight());
            }
            setMeasuredDimension(max + getPaddingLeft() + getPaddingRight(), y + rowH + getPaddingTop() + getPaddingBottom());
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int max = r - l - getPaddingLeft() - getPaddingRight(), x = 0, y = 0, rowH = 0, pl = getPaddingLeft(), pt = getPaddingTop();
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (x > 0 && x + v.getMeasuredWidth() > max) {
                    x = 0;
                    y += rowH + vg;
                    rowH = 0;
                }
                v.layout(pl + x, pt + y, pl + x + v.getMeasuredWidth(), pt + y + v.getMeasuredHeight());
                x += v.getMeasuredWidth() + hg;
                rowH = Math.max(rowH, v.getMeasuredHeight());
            }
        }
    }
}
