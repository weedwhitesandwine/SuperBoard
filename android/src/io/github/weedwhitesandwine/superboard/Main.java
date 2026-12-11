package io.github.weedwhitesandwine.superboard;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.View;
import android.view.WindowManager;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The board: shows one page at a time, keeps it fresh, swaps pages and photos on their timers. */
public class Main extends Activity implements BoardView.Host {
    private Prefs prefs;
    private Fetch fetch;
    private BoardView board;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final ExecutorService bg = Executors.newSingleThreadExecutor();
    private final ExecutorService pics = Executors.newSingleThreadExecutor();

    private boolean fetching, again, resumed, toSettings, asking;
    private long nextFetch, nextSwap, nextPhoto, menuUntil, lastMinute;
    private List<File> order = new ArrayList<>();
    private int idx;
    private int photoJob;
    private int startRotation = -1;   // how the screen was turned before SuperBoard opened

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            startRotation = getWindowManager().getDefaultDisplay().getRotation();
        } catch (Exception ignored) {
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        prefs = new Prefs(this);
        fetch = new Fetch(this, prefs);
        board = new BoardView(this, prefs, fetch, this);
        setContentView(board);
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            asking = true;
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        } else photoDir();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        asking = false;
        photoDir();
        if (board.page == BoardView.PICTURES) startPhotos();
    }

    /** Makes the photo folder, bringing photos over from the old one; a chosen photo follows its file. */
    private void photoDir() {
        Photos.ensureDir();
        String one = prefs.onePhoto(), old = Photos.oldDir().getPath();
        if (one.startsWith(old + "/")) prefs.onePhoto(Photos.dir().getPath() + one.substring(old.length()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        toSettings = false;
        setRequestedOrientation(prefs.orientation());
        immersive();
        I18n.lang = prefs.lang();
        board.reload();
        bg.execute(() -> {
            Bitmap lg = fetch.logo();
            h.post(() -> { board.setLogo(lg); board.invalidate(); });
        });
        long now = System.currentTimeMillis();
        String mode = prefs.mode();
        switch (mode) {
            case "today": board.page = BoardView.TODAY; break;
            case "briefing": board.page = BoardView.BRIEFING; break;
            case "pictures": board.page = BoardView.PICTURES; break;
            case "agenda": board.page = board.agenda.any() ? BoardView.AGENDA : BoardView.TODAY; break;
            default:
                int p = prefs.page();
                board.page = BoardView.TODAY;
                for (int q : board.pages()) if (q == p) board.page = p;
        }
        nextSwap = now + prefs.swapMin() * 60_000L;
        if (board.page == BoardView.PICTURES) startPhotos();
        boolean dirty = prefs.p.getBoolean("dirty", false);
        String ok = fetch.read("last-ok");
        long lastOk = ok == null ? 0 : Long.parseLong(ok.trim());
        boolean old = false;   // a part the board will show is older than the update interval (the mode may have changed)
        Set<String> parts = modeParts();
        parts.addAll(board.needs(board.page));
        for (String part : parts) old |= fetch.stale(part, prefs.updateMin());
        if (dirty || old || now - lastOk >= prefs.updateMin() * 60_000L) {
            prefs.p.edit().putBoolean("dirty", false).apply();
            fetchNow();
        } else {
            nextFetch = lastOk + prefs.updateMin() * 60_000L;
        }
        battery();
        tick.run();
    }

    @Override
    protected void onPause() {
        super.onPause();
        resumed = false;
        h.removeCallbacks(tick);
        prefs.page(board.page);
        // Stop asking for a rotation as soon as we're left. The Supernote's home screen is see-through
        // and asks for none, so the system would otherwise keep the tablet turned the way SuperBoard wanted.
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        // Leaving SuperBoard closes it. The home screen only lies on top of it, so a paused board would come
        // back by itself whenever the home is put away. Kept open only for its own settings, the first-run
        // permission question, a turn of the screen, or the screen going to sleep.
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        boolean screenOn = pm == null || pm.isInteractive();
        if (!toSettings && !asking && screenOn && !isChangingConfigurations() && !isFinishing()) finish();
    }


    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        board.invalidate();
    }

    @Override
    public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) immersive();
    }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    // ---------------------------------------------------------------- timers
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            h.removeCallbacks(this);
            if (!resumed) return;
            long now = System.currentTimeMillis();
            boolean redraw = false;
            long minute = now / 60_000L;
            if (minute != lastMinute) {
                lastMinute = minute;
                battery();
                if (board.page != BoardView.PICTURES || prefs.clockTag()) redraw = true;
            }
            if (!fetching && now >= nextFetch) fetchNow();
            else if (!fetching && nextFetch - now > 2 * 60_000L) catchUp();
            if (prefs.mode().equals("turns") && board.page != BoardView.PICTURES && now >= nextSwap) {
                board.page = nextTurn(board.page);
                nextSwap = now + prefs.swapMin() * 60_000L;
                redraw = true;
            }
            if (board.page == BoardView.PICTURES && prefs.photoSec() > 0 && nextPhoto > 0 && now >= nextPhoto) step(1);
            if (board.menu && now >= menuUntil) {
                board.menu = false;
                redraw = true;
            }
            if (redraw) board.invalidate();
            long next = (minute + 1) * 60_000L + 200;
            if (!fetching) next = Math.min(next, nextFetch);
            if (prefs.mode().equals("turns") && board.page != BoardView.PICTURES) next = Math.min(next, nextSwap);
            if (board.page == BoardView.PICTURES && prefs.photoSec() > 0 && nextPhoto > 0) next = Math.min(next, nextPhoto);
            if (board.menu) next = Math.min(next, menuUntil);
            h.postDelayed(this, Math.max(500, next - System.currentTimeMillis()));
        }
    };

    /** Taking turns: Today, then the Agenda if there is one, then the Briefing, round again. */
    private int nextTurn(int p) {
        int[] all = board.pages();
        int i = 0;
        while (i < all.length && all[i] != p) i++;
        for (int j = 1; j <= all.length; j++) {
            int q = all[(i + j) % all.length];
            if (q != BoardView.PICTURES) return q;
        }
        return BoardView.TODAY;
    }

    /** On battery and at this level or under, the board stops holding the tablet awake. */
    private static final int LOW_BATTERY = 20;

    private void battery() {
        try {
            Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i == null) return;
            board.battery = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / Math.max(1, i.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
            boolean plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
            boolean low = !plugged && board.battery >= 0 && board.battery <= LOW_BATTERY;
            if (low != board.lowBattery) {
                // Let go of the screen so the tablet's own sleep and power-off timers run again; plugged in, hold it again.
                board.lowBattery = low;
                if (low) getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                board.invalidate();
            }
        } catch (Exception ignored) {
        }
    }

    /** The pages the chosen mode brings up by itself. */
    private int[] modePages() {
        switch (prefs.mode()) {
            case "today": return new int[]{BoardView.TODAY};
            case "briefing": return new int[]{BoardView.BRIEFING};
            case "agenda": return new int[]{board.agenda.any() ? BoardView.AGENDA : BoardView.TODAY};
            case "pictures": return new int[]{BoardView.PICTURES};
            default:
                List<Integer> l = new ArrayList<>();
                for (int p : board.pages()) if (p != BoardView.PICTURES) l.add(p);
                int[] out = new int[l.size()];
                for (int j = 0; j < out.length; j++) out[j] = l.get(j);
                return out;
        }
    }

    private Set<String> modeParts() {
        Set<String> s = new HashSet<>();
        for (int p : modePages()) s.addAll(board.needs(p));
        return s;
    }

    /** An update fetches only what will be seen: the pages the mode brings up, and the page on screen. */
    private void fetchNow() {
        Set<String> parts = modeParts();
        parts.addAll(board.needs(board.page));
        fetch(parts, true);
    }

    /** Swiped by hand to a page the mode doesn't bring up: fetch whatever of it is older than the update interval. */
    private void catchUp() {
        Set<String> stale = new HashSet<>();
        Set<String> kept = modeParts();   // those come round with the regular update
        for (String part : board.needs(board.page))
            if (!kept.contains(part) && fetch.stale(part, prefs.updateMin())) stale.add(part);
        if (!stale.isEmpty()) fetch(stale, false);
    }

    private void fetch(Set<String> parts, boolean regular) {
        if (fetching) {   // settings changed during an update: fetch again as soon as this one ends
            if (regular) again = true;
            return;
        }
        fetching = true;
        bg.execute(() -> {
            boolean ok = fetch.all(parts);
            Bitmap lg = fetch.logo();
            h.post(() -> {
                fetching = false;
                board.setLogo(lg);
                board.fetchState(!ok);
                if (regular) {
                    // a failed try comes round again sooner, so a short drop-out doesn't leave the board stale for long
                    long wait = prefs.updateMin() * 60_000L;
                    nextFetch = System.currentTimeMillis() + (ok ? wait : Math.min(wait, 5 * 60_000L));
                }
                board.reload();
                if (again) {
                    again = false;
                    fetchNow();
                }
                tick.run();
            });
        });
    }

    // ---------------------------------------------------------------- photos
    private int scanJob;

    /** Looks through the photo folder off the screen's thread (an SD card can hold thousands), then starts the show. */
    private void startPhotos() {
        File src = Photos.source(prefs);
        int my = ++scanJob;
        pics.execute(() -> {
            List<File> all = Photos.list(src, () -> my != scanJob);
            h.post(() -> { if (my == scanJob && board.page == BoardView.PICTURES) usePhotos(src, all); });
        });
    }

    private void usePhotos(File src, List<File> all) {
        order = new ArrayList<>();
        if (prefs.photoSec() == 0) {
            File one = null;
            for (File f : all) if (f.getPath().equals(prefs.onePhoto())) one = f;
            if (one == null && !all.isEmpty()) one = all.get(0);
            if (one != null) order.add(one);
        } else {
            order = Photos.shuffled(all);
        }
        idx = 0;
        if (order.isEmpty()) {
            board.photo = null;
            board.photoNote = src.equals(Photos.dir()) ? I18n.t("no_photos") : I18n.f("no_photos_in", Photos.pretty(src));
            nextPhoto = 0;
            board.invalidate();
            return;
        }
        show();
    }

    private void step(int dir) {
        if (order.isEmpty()) return;
        idx += dir;
        if (idx >= order.size()) {
            File last = order.get(order.size() - 1);
            order = Photos.shuffled(order);
            if (order.size() > 1 && order.get(0).equals(last)) order.add(order.remove(0));
            idx = 0;
        }
        if (idx < 0) idx = order.size() - 1;
        show();
    }

    private void show() {
        File f = order.get(idx);
        int job = ++photoJob;
        nextPhoto = prefs.photoSec() > 0 ? System.currentTimeMillis() + prefs.photoSec() * 1000L : 0;
        // before the first layout the board has no size yet, so fall back on the screen's
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = board.getWidth() > 0 ? board.getWidth() : dm.widthPixels, hh = board.getHeight() > 0 ? board.getHeight() : dm.heightPixels;
        pics.execute(() -> {
            Bitmap bm = Photos.decode(f, w, hh);
            h.post(() -> {
                if (job != photoJob) {
                    if (bm != null) bm.recycle();
                    return;
                }
                Bitmap old = board.photo;
                board.photo = bm;
                board.photoNote = bm == null ? f.getName() : null;
                board.invalidate();
                if (old != null && old != bm) old.recycle();
            });
        });
    }

    // ---------------------------------------------------------------- touch
    @Override
    public void swipe(int dir) {
        board.menu = false;
        int[] all = board.pages();
        int i = 0;
        while (i < all.length && all[i] != board.page) i++;
        board.page = all[((i + dir) % all.length + all.length) % all.length];
        nextSwap = System.currentTimeMillis() + prefs.swapMin() * 60_000L;
        if (board.page == BoardView.PICTURES) startPhotos();
        else releasePhoto();
        board.invalidate();
        tick.run();
    }

    private void releasePhoto() {
        scanJob++;
        photoJob++;
        nextPhoto = 0;
        if (board.photo != null) {
            Bitmap b = board.photo;
            board.photo = null;
            b.recycle();
        }
    }

    @Override
    public void tap(float x, float y) {
        if (board.menu) {
            int hit = board.menuHit(x, y);
            if (hit == 0) {
                board.menu = false;
                toSettings = true;
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (hit == 1) {
                board.menu = false;
                fetchNow();
                if (board.page == BoardView.PICTURES) startPhotos();
            } else if (hit == 2) {
                // Put the screen back the way it was before SuperBoard turned it, then let go and close.
                // Letting go alone isn't enough: on a tablet lying flat the sensor can't tell which way is up,
                // so Android would leave the next screen turned the way SuperBoard wanted it.
                board.menu = false;
                int back = startRotation == 1 ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        : startRotation == 2 ? ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
                        : startRotation == 3 ? ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                        : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
                setRequestedOrientation(back);
                h.postDelayed(() -> {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                    finish();
                }, 900);
                return;
            } else if (!board.inMenuBar(y)) {
                board.menu = false;
            }
            board.invalidate();
            return;
        }
        if (board.page == BoardView.PICTURES && order.size() > 1) {
            if (x < board.W() / 3) { step(-1); return; }
            if (x > board.W() * 2 / 3) { step(1); return; }
        }
        String url = board.articleAt(x, y);
        if (url != null) {
            open(url);
            return;
        }
        board.menu = true;
        menuUntil = System.currentTimeMillis() + 20_000;
        board.invalidate();
        tick.run();
    }

    /** Opens an article in the browser; leaving the board for it closes SuperBoard (see onPause). */
    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    .addCategory(Intent.CATEGORY_BROWSABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {   // no browser on the tablet
            android.widget.Toast.makeText(this, I18n.t("no_browser"), android.widget.Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bg.shutdownNow();
        pics.shutdownNow();
    }
}
