package io.github.weedwhitesandwine.superboard;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The calendars you've added (each a private iCal address) and their events, kept on disk like the rest. */
final class Calendars {
    private Calendars() {}

    static final int DAYS_AHEAD = 42;

    static final class Cal {
        String id, name, url;
        int mark;   // 0 solid, 1 outline, 2 stripes
    }

    /** One event as the board draws it. */
    static final class Ev {
        String cal, title, where;
        int mark;
        boolean allDay;
        long start, end;
        LocalDate day, dayEnd;   // all-day: first day, and the day after the last

        /** True if it touches the given day (in zone z). */
        boolean on(LocalDate d, ZoneId z) {
            if (allDay) return !d.isBefore(day) && d.isBefore(dayEnd);
            long a = d.atStartOfDay(z).toInstant().toEpochMilli(), b = d.plusDays(1).atStartOfDay(z).toInstant().toEpochMilli();
            return start < b && (end > a || start >= a);
        }

        LocalDate startDay(ZoneId z) {
            return allDay ? day : Instant.ofEpochMilli(start).atZone(z).toLocalDate();
        }

        boolean multiDay() {
            return allDay && dayEnd.isAfter(day.plusDays(1));
        }
    }

    // ---------------------------------------------------------------- the list, in the app's settings
    static synchronized List<Cal> list(Prefs p) {
        List<Cal> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.p.getString("cals", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Cal c = new Cal();
                c.id = o.getString("id");
                c.name = o.optString("name");
                c.url = o.getString("url");
                c.mark = o.optInt("mark") % 3;
                out.add(c);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    static synchronized void save(Prefs p, List<Cal> l) {
        JSONArray a = new JSONArray();
        try {
            for (Cal c : l) a.put(new JSONObject().put("id", c.id).put("name", c.name).put("url", c.url).put("mark", c.mark));
        } catch (Exception ignored) {
        }
        p.p.edit().putString("cals", a.toString()).apply();
    }

    static boolean any(Prefs p) {
        return !list(p).isEmpty();
    }

    /** The first mark no calendar uses yet. */
    static int freeMark(Prefs p) {
        boolean[] used = new boolean[3];
        for (Cal c : list(p)) used[c.mark] = true;
        for (int i = 0; i < 3; i++) if (!used[i]) return i;
        return list(p).size() % 3;
    }

    /** Changes the list in one step, so a phone adding a calendar and a tap in Settings can't undo each other. */
    static synchronized void change(Prefs p, java.util.function.Consumer<List<Cal>> fn) {
        List<Cal> l = list(p);
        fn.accept(l);
        save(p, l);
    }

    /** Adds a calendar; refuses one whose address is already in the list (a phone page sent twice). */
    static synchronized Cal add(Prefs p, String name, String url, int mark) throws Problem {
        List<Cal> l = list(p);
        for (Cal x : l) if (x.url.equalsIgnoreCase(url)) throw new Problem("err_dup", x.name);
        Cal c = new Cal();
        c.id = UUID.randomUUID().toString().substring(0, 8);
        c.name = name;
        c.url = url;
        c.mark = mark;
        l.add(c);
        save(p, l);
        return c;
    }

    // ---------------------------------------------------------------- checking an address
    /** webcal:// becomes https://; anything that isn't a web address is refused. */
    static String normalise(String url) throws Problem {
        String u = url == null ? "" : url.trim();
        if (u.regionMatches(true, 0, "webcals://", 0, 10)) u = "https://" + u.substring(10);
        else if (u.regionMatches(true, 0, "webcal://", 0, 9)) u = "https://" + u.substring(9);
        if (!u.regionMatches(true, 0, "https://", 0, 8) && !u.regionMatches(true, 0, "http://", 0, 7) || u.contains(" ") || u.length() < 12)
            throw new Problem("err_bad_url", null);
        return u;
    }

    /** What went wrong, as one of the app's sentences. */
    static final class Problem extends Exception {
        final String key, arg;
        Problem(String key, String arg) { super(key); this.key = key; this.arg = arg; }
        String words() { return arg == null ? I18n.t(key) : I18n.f(key, arg); }
    }

    /** Downloads the feed; throws a Problem with a plain reason if it isn't a readable calendar. */
    static String download(String url) throws Problem {
        String text;
        try {
            text = Fetch.get(url);
        } catch (Exception e) {
            String m = String.valueOf(e.getMessage());
            if (m.startsWith("HTTP ")) {
                String code = m.substring(5, Math.min(8, m.length()));
                if (url.contains("calendar.google.com") && url.contains("/public/")) throw new Problem("err_public", null);
                throw new Problem("err_http", code);
            }
            throw new Problem("no_connection", null);
        }
        if (!text.contains("BEGIN:VCALENDAR")) throw new Problem("err_not_ics", null);
        return text;
    }

    /** The calendar's own name from the feed (X-WR-CALNAME), if it has one. */
    static String feedName(String text) {
        for (String l : Ics.unfold(text.length() > 20000 ? text.substring(0, 20000) : text)) {
            if (l.startsWith("X-WR-CALNAME")) {
                int i = l.indexOf(':');
                if (i > 0) return Ics.unescape(l.substring(i + 1));
            }
            if (l.startsWith("BEGIN:VEVENT")) break;
        }
        return "";
    }

    static int countAhead(String text, ZoneId z) {
        LocalDate today = LocalDate.now(z);
        return Ics.parse(text, today, today.plusDays(DAYS_AHEAD), z).size();
    }

    // ---------------------------------------------------------------- fetching and reading
    /** Fetches every calendar; false if there are none. A calendar that fails keeps its last good events. */
    static boolean fetch(Fetch f, Prefs p) throws Exception {
        List<Cal> cals = list(p);
        if (cals.isEmpty()) {
            if (f.file("calendar.json").exists()) f.file("calendar.json").delete();
            return false;
        }
        ZoneId z = p.zone();
        LocalDate from = LocalDate.now(z).minusDays(1), to = from.plusDays(DAYS_AHEAD + 1);
        JSONObject old = f.readObj("calendar.json");
        JSONArray oldEv = old == null ? new JSONArray() : old.optJSONArray("ev");
        JSONObject oldSt = old == null ? new JSONObject() : old.optJSONObject("st");
        JSONArray ev = new JSONArray();
        JSONObject st = new JSONObject();
        int ok = 0;
        for (Cal c : cals) {
            JSONObject s = new JSONObject();
            try {
                List<Ics.Event> list = Ics.parse(download(c.url), from, to, z);
                for (Ics.Event e : list) {
                    JSONObject o = new JSONObject().put("c", c.id).put("t", e.title).put("w", e.where).put("a", e.allDay);
                    if (e.allDay) o.put("d", e.day.toString()).put("de", e.dayEnd.toString());
                    else o.put("s", e.start).put("e", e.end);
                    ev.put(o);
                }
                s.put("ok", System.currentTimeMillis()).put("n", list.size());
                ok++;
            } catch (Exception e) {
                Log.w("SuperBoard", "calendar " + c.name + ": " + e);
                JSONObject prev = oldSt == null ? null : oldSt.optJSONObject(c.id);
                if (prev != null) s.put("ok", prev.optLong("ok")).put("n", prev.optInt("n"));
                s.put("err", e instanceof Problem ? ((Problem) e).key : "no_connection");
                if (e instanceof Problem && ((Problem) e).arg != null) s.put("arg", ((Problem) e).arg);
                if (oldEv != null) for (int i = 0; i < oldEv.length(); i++) if (c.id.equals(oldEv.getJSONObject(i).optString("c"))) ev.put(oldEv.get(i));
            }
            st.put(c.id, s);
        }
        f.write("calendar.json", new JSONObject().put("_t", System.currentTimeMillis()).put("ev", ev).put("st", st).toString());
        if (ok == 0) throw new Exception("no calendar answered");
        return true;
    }

    /** Events on disk, with each calendar's current mark; events of removed calendars are left out. */
    static List<Ev> read(Fetch f, Prefs p) {
        List<Ev> out = new ArrayList<>();
        Map<String, Integer> marks = new HashMap<>();
        for (Cal c : list(p)) marks.put(c.id, c.mark);
        if (marks.isEmpty()) return out;
        JSONObject j = f.readObj("calendar.json");
        JSONArray a = j == null ? null : j.optJSONArray("ev");
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null || !marks.containsKey(o.optString("c"))) continue;
            Ev e = new Ev();
            e.cal = o.optString("c");
            e.mark = marks.get(e.cal);
            e.title = o.optString("t");
            e.where = o.optString("w");
            e.allDay = o.optBoolean("a");
            try {
                if (e.allDay) {
                    e.day = LocalDate.parse(o.getString("d"));
                    e.dayEnd = LocalDate.parse(o.getString("de"));
                } else {
                    e.start = o.getLong("s");
                    e.end = Math.max(e.start, o.getLong("e"));
                }
            } catch (Exception ex) {
                continue;
            }
            out.add(e);
        }
        return out;
    }

    /** Per calendar: {count, last good fetch in ms, problem key or "", the problem's detail or null}. */
    static Map<String, Object[]> status(Fetch f) {
        Map<String, Object[]> out = new HashMap<>();
        JSONObject j = f.readObj("calendar.json");
        JSONObject st = j == null ? null : j.optJSONObject("st");
        if (st == null) return out;
        for (java.util.Iterator<String> it = st.keys(); it.hasNext(); ) {
            String id = it.next();
            JSONObject s = st.optJSONObject(id);
            if (s != null) out.put(id, new Object[]{s.optInt("n"), s.optLong("ok"), s.optString("err"), s.has("arg") ? s.optString("arg") : null});
        }
        return out;
    }
}
