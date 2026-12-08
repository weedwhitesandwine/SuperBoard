package io.github.weedwhitesandwine.superboard;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads an iCalendar (.ics) feed, the format behind Google's "secret address", iCloud's public calendars,
 * Outlook's published calendars and Proton's share links, and lists the events that fall in a window,
 * repeating events included. Plain Java so it can be tested off the tablet.
 */
final class Ics {
    private Ics() {}

    /** One event as it happens: a timed event has start/end instants; an all-day one has dates (end exclusive). */
    static final class Event {
        String title = "", where = "";
        boolean allDay;
        long start, end;          // epoch ms (timed events)
        LocalDate day, dayEnd;    // all-day events; dayEnd is the day after the last
    }

    /** A VEVENT as written in the file. */
    private static final class Raw {
        String uid = "", title = "", where = "", rrule, status = "";
        Map<String, String> startP, endP, recP;
        String startV, endV, durV, recV;
        List<String[]> exdates = new ArrayList<>();   // {tzid or null, value}
        List<String[]> rdates = new ArrayList<>();
    }

    // ---------------------------------------------------------------- reading the file
    static List<Event> parse(String text, LocalDate from, LocalDate to, ZoneId fallback) {
        List<String> lines = unfold(text);
        List<Raw> raws = new ArrayList<>();
        Map<String, ZoneId> zones = new HashMap<>();
        ZoneId cal = null;
        Raw cur = null;
        int nest = 0;   // blocks inside the event (alarms): their SUMMARY, DURATION… aren't the event's
        String tzid = null, inTz = null;
        ZoneOffset std = null, any = null;
        for (String line : lines) {
            int colon = colon(line);
            if (colon < 0) continue;
            String head = line.substring(0, colon), value = line.substring(colon + 1);
            String[] parts = head.split(";");
            String name = parts[0].toUpperCase();
            Map<String, String> params = params(parts);
            if (name.equals("BEGIN")) {
                String v = value.trim().toUpperCase();
                if (cur != null) nest++;
                else if (v.equals("VEVENT")) { cur = new Raw(); nest = 0; }
                else if (v.equals("VTIMEZONE")) { tzid = null; std = null; any = null; }
                else if (v.equals("STANDARD") || v.equals("DAYLIGHT")) inTz = v;
                continue;
            }
            if (name.equals("END")) {
                String v = value.trim().toUpperCase();
                if (cur != null && nest > 0) nest--;
                else if (v.equals("VEVENT") && cur != null) { raws.add(cur); cur = null; }
                else if (v.equals("STANDARD") || v.equals("DAYLIGHT")) inTz = null;
                else if (v.equals("VTIMEZONE") && tzid != null) {
                    ZoneId z = zoneFor(tzid, null);
                    if (z == null && (std != null || any != null)) z = std != null ? std : any;
                    if (z != null) zones.put(tzid, z);
                }
                continue;
            }
            if (cur == null) {
                if (name.equals("X-WR-TIMEZONE")) cal = zoneFor(value.trim(), null);
                else if (name.equals("TZID") && inTz == null) tzid = value.trim();
                else if (name.equals("TZOFFSETTO") && inTz != null) {
                    try {
                        ZoneOffset o = ZoneOffset.of(offset(value.trim()));
                        if (inTz.equals("STANDARD")) std = o;
                        any = o;
                    } catch (Exception ignored) {
                    }
                }
                continue;
            }
            if (nest > 0) continue;
            switch (name) {
                case "UID": cur.uid = value.trim(); break;
                case "SUMMARY": cur.title = unescape(value); break;
                case "LOCATION": cur.where = unescape(value); break;
                case "STATUS": cur.status = value.trim().toUpperCase(); break;
                case "RRULE": cur.rrule = value.trim(); break;
                case "DTSTART": cur.startP = params; cur.startV = value.trim(); break;
                case "DTEND": cur.endP = params; cur.endV = value.trim(); break;
                case "DURATION": cur.durV = value.trim(); break;
                case "RECURRENCE-ID": cur.recP = params; cur.recV = value.trim(); break;
                case "EXDATE": for (String v : value.split(",")) cur.exdates.add(new String[]{params.get("TZID"), v.trim()}); break;
                case "RDATE": if (!"PERIOD".equalsIgnoreCase(params.get("VALUE"))) for (String v : value.split(",")) cur.rdates.add(new String[]{params.get("TZID"), v.trim()}); break;
                default:
            }
        }
        if (cal == null) cal = fallback;
        return expand(raws, zones, cal, from, to);
    }

    /** Joins folded lines (a line starting with a space or tab continues the one before). */
    static List<String> unfold(String text) {
        List<String> out = new ArrayList<>();
        StringBuilder b = null;
        for (String l : text.split("\r?\n|\r")) {
            if (!l.isEmpty() && (l.charAt(0) == ' ' || l.charAt(0) == '\t') && b != null) b.append(l, 1, l.length());
            else {
                if (b != null) out.add(b.toString());
                b = new StringBuilder(l);
            }
        }
        if (b != null) out.add(b.toString());
        return out;
    }

    /** Where the name and parameters end: the first colon outside quotes. */
    private static int colon(String l) {
        boolean q = false;
        for (int i = 0; i < l.length(); i++) {
            char c = l.charAt(i);
            if (c == '"') q = !q;
            else if (c == ':' && !q) return i;
        }
        return -1;
    }

    private static Map<String, String> params(String[] parts) {
        Map<String, String> m = new HashMap<>();
        for (int i = 1; i < parts.length; i++) {
            int eq = parts[i].indexOf('=');
            if (eq > 0) m.put(parts[i].substring(0, eq).toUpperCase(), parts[i].substring(eq + 1).replace("\"", ""));
        }
        return m;
    }

    static String unescape(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                b.append(n == 'n' || n == 'N' ? ' ' : n);
            } else b.append(c);
        }
        return b.toString().replaceAll("\\s+", " ").trim();
    }

    private static String offset(String v) {   // +0900 -> +09:00
        return v.length() == 5 ? v.substring(0, 3) + ":" + v.substring(3) : v;
    }

    // ---------------------------------------------------------------- time zones
    private static final Pattern UTC_OFF = Pattern.compile("(?:UTC|GMT)\\s*([+-])(\\d{1,2}):?(\\d{2})?");
    private static final Map<String, String> WINDOWS = new HashMap<>();
    static {
        String[] w = {
            "Dateline Standard Time", "Etc/GMT+12", "Hawaiian Standard Time", "Pacific/Honolulu", "Alaskan Standard Time", "America/Anchorage",
            "Pacific Standard Time", "America/Los_Angeles", "US Mountain Standard Time", "America/Phoenix", "Mountain Standard Time", "America/Denver",
            "Central Standard Time", "America/Chicago", "Central America Standard Time", "America/Guatemala", "Central Standard Time (Mexico)", "America/Mexico_City",
            "Eastern Standard Time", "America/New_York", "SA Pacific Standard Time", "America/Bogota", "Atlantic Standard Time", "America/Halifax",
            "Newfoundland Standard Time", "America/St_Johns", "E. South America Standard Time", "America/Sao_Paulo", "Argentina Standard Time", "America/Buenos_Aires",
            "Pacific SA Standard Time", "America/Santiago", "Venezuela Standard Time", "America/Caracas", "UTC", "UTC", "Coordinated Universal Time", "UTC",
            "GMT Standard Time", "Europe/London", "Greenwich Standard Time", "Atlantic/Reykjavik", "W. Europe Standard Time", "Europe/Berlin",
            "Romance Standard Time", "Europe/Paris", "Central Europe Standard Time", "Europe/Budapest", "Central European Standard Time", "Europe/Warsaw",
            "GTB Standard Time", "Europe/Bucharest", "FLE Standard Time", "Europe/Kiev", "E. Europe Standard Time", "Europe/Chisinau",
            "Egypt Standard Time", "Africa/Cairo", "South Africa Standard Time", "Africa/Johannesburg", "Israel Standard Time", "Asia/Jerusalem",
            "Turkey Standard Time", "Europe/Istanbul", "Russian Standard Time", "Europe/Moscow", "Arabian Standard Time", "Asia/Dubai",
            "Arab Standard Time", "Asia/Riyadh", "Iran Standard Time", "Asia/Tehran", "Pakistan Standard Time", "Asia/Karachi",
            "India Standard Time", "Asia/Kolkata", "Nepal Standard Time", "Asia/Kathmandu", "Bangladesh Standard Time", "Asia/Dhaka",
            "SE Asia Standard Time", "Asia/Bangkok", "China Standard Time", "Asia/Shanghai", "Singapore Standard Time", "Asia/Singapore",
            "Taipei Standard Time", "Asia/Taipei", "W. Australia Standard Time", "Australia/Perth", "Tokyo Standard Time", "Asia/Tokyo",
            "Korea Standard Time", "Asia/Seoul", "Cen. Australia Standard Time", "Australia/Adelaide", "AUS Central Standard Time", "Australia/Darwin",
            "E. Australia Standard Time", "Australia/Brisbane", "AUS Eastern Standard Time", "Australia/Sydney", "Tasmania Standard Time", "Australia/Hobart",
            "New Zealand Standard Time", "Pacific/Auckland", "Fiji Standard Time", "Pacific/Fiji", "Morocco Standard Time", "Africa/Casablanca",
            "W. Central Africa Standard Time", "Africa/Lagos", "E. Africa Standard Time", "Africa/Nairobi", "Hong Kong Standard Time", "Asia/Hong_Kong"};
        for (int i = 0; i < w.length; i += 2) WINDOWS.put(w[i].toLowerCase(), w[i + 1]);
    }

    /** A zone from a TZID: an IANA name, a Windows name (Outlook), or "(UTC+09:00) …". */
    static ZoneId zoneFor(String id, Map<String, ZoneId> known) {
        if (id == null || id.isEmpty()) return null;
        if (known != null && known.containsKey(id)) return known.get(id);
        String s = id.startsWith("/") ? id.substring(1) : id;
        try {
            return ZoneId.of(s);
        } catch (Exception ignored) {
        }
        String w = WINDOWS.get(s.toLowerCase());
        if (w != null) return ZoneId.of(w);
        for (String part : s.split("/")) {   // e.g. /mozilla.org/20050126_1/Europe/London
            int i = s.indexOf(part);
            try {
                return ZoneId.of(s.substring(i));
            } catch (Exception ignored) {
            }
        }
        Matcher m = UTC_OFF.matcher(s);
        if (m.find()) {
            int hh = Integer.parseInt(m.group(2)), mm = m.group(3) == null ? 0 : Integer.parseInt(m.group(3));
            int sign = m.group(1).equals("-") ? -1 : 1;
            return ZoneOffset.ofHoursMinutes(sign * hh, sign * mm);
        }
        return null;
    }

    // ---------------------------------------------------------------- one moment in the file
    /** A DTSTART-style value: a date (all day) or a date-time in a zone. */
    private static final class When {
        LocalDate date;          // all day
        ZonedDateTime at;        // timed
        boolean isDate() { return date != null; }
        Instant instant() { return at.toInstant(); }
        String key() { return date != null ? date.toString() : String.valueOf(at.toInstant().toEpochMilli()); }
    }

    private static When when(String v, String tzid, Map<String, ZoneId> zones, ZoneId cal) {
        if (v == null) return null;
        v = v.trim();
        try {
            When w = new When();
            if (v.length() == 8) {
                w.date = LocalDate.of(Integer.parseInt(v.substring(0, 4)), Integer.parseInt(v.substring(4, 6)), Integer.parseInt(v.substring(6, 8)));
                return w;
            }
            LocalDateTime t = LocalDateTime.of(Integer.parseInt(v.substring(0, 4)), Integer.parseInt(v.substring(4, 6)), Integer.parseInt(v.substring(6, 8)),
                    Integer.parseInt(v.substring(9, 11)), Integer.parseInt(v.substring(11, 13)), v.length() >= 15 ? Integer.parseInt(v.substring(13, 15)) : 0);
            ZoneId z;
            if (v.endsWith("Z")) z = ZoneOffset.UTC;
            else {
                z = zoneFor(tzid, zones);
                if (z == null) z = cal;
            }
            w.at = t.atZone(z);
            return w;
        } catch (Exception e) {
            return null;
        }
    }

    /** ISO 8601 duration such as P1D, PT1H30M, P1W, -PT15M. */
    static Duration duration(String v) {
        if (v == null) return null;
        Matcher m = Pattern.compile("([+-])?P(?:(\\d+)W)?(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?)?").matcher(v.trim());
        if (!m.matches()) return null;
        long s = 0;
        if (m.group(2) != null) s += Long.parseLong(m.group(2)) * 7 * 86400;
        if (m.group(3) != null) s += Long.parseLong(m.group(3)) * 86400;
        if (m.group(4) != null) s += Long.parseLong(m.group(4)) * 3600;
        if (m.group(5) != null) s += Long.parseLong(m.group(5)) * 60;
        if (m.group(6) != null) s += Long.parseLong(m.group(6));
        return Duration.ofSeconds("-".equals(m.group(1)) ? -s : s);
    }

    // ---------------------------------------------------------------- events in the window
    private static List<Event> expand(List<Raw> raws, Map<String, ZoneId> zones, ZoneId cal, LocalDate from, LocalDate to) {
        // moved or changed single occurrences of repeating events, by UID and original start
        Map<String, Set<String>> moved = new HashMap<>();
        for (Raw r : raws) {
            if (r.recV == null) continue;
            When w = when(r.recV, r.recP == null ? null : r.recP.get("TZID"), zones, cal);
            if (w != null) moved.computeIfAbsent(r.uid, x -> new HashSet<>()).add(w.key());
        }
        Instant winA = from.atStartOfDay(cal).toInstant().minus(2, ChronoUnit.DAYS), winB = to.plusDays(1).atStartOfDay(cal).toInstant().plus(2, ChronoUnit.DAYS);
        List<Event> out = new ArrayList<>();
        for (Raw r : raws) {
            if (r.status.equals("CANCELLED")) continue;
            When s = when(r.startV, r.startP == null ? null : r.startP.get("TZID"), zones, cal);
            if (s == null) continue;
            When e = when(r.endV, r.endP == null ? null : r.endP.get("TZID"), zones, cal);
            Duration dur = duration(r.durV);
            // how long each occurrence lasts
            long lenDays = 0;
            Duration len = Duration.ZERO;
            if (s.isDate()) {
                lenDays = e != null && e.isDate() ? ChronoUnit.DAYS.between(s.date, e.date) : dur != null ? Math.max(1, dur.toDays()) : 1;
                if (lenDays < 1) lenDays = 1;
            } else {
                len = e != null && !e.isDate() ? Duration.between(s.at, e.at) : dur != null ? dur : Duration.ZERO;
                if (len.isNegative()) len = Duration.ZERO;
            }
            Set<String> skip = new HashSet<>();
            Set<LocalDate> skipDays = new HashSet<>();   // a timed series cancelled by date only
            for (String[] x : r.exdates) {
                When w = when(x[1], x[0], zones, cal);
                if (w == null) continue;
                if (!s.isDate() && w.isDate()) skipDays.add(w.date);
                else skip.add(w.isDate() || s.isDate() ? (w.isDate() ? w.date.toString() : w.at.toLocalDate().toString()) : w.key());
            }
            if (r.recV == null && moved.containsKey(r.uid)) skip.addAll(moved.get(r.uid));

            List<When> starts = new ArrayList<>();
            if (r.rrule != null && r.recV == null) starts.addAll(recur(s, r.rrule, from.minusDays(Math.max(1, s.isDate() ? lenDays : len.toDays()) + 1), to, zones, cal));
            else starts.add(s);
            for (String[] x : r.rdates) {
                When w = when(x[1], x[0], zones, cal);
                if (w == null) continue;
                if (!s.isDate() && w.isDate()) { When t = new When(); t.at = w.date.atTime(s.at.toLocalTime()).atZone(s.at.getZone()); w = t; }
                starts.add(w);
            }
            Set<String> seen = new HashSet<>();
            for (When w : starts) {
                if (!seen.add(w.key()) || skip.contains(w.key())) continue;
                if (!skipDays.isEmpty() && !w.isDate() && skipDays.contains(w.at.withZoneSameInstant(s.at.getZone()).toLocalDate())) continue;
                Event ev = new Event();
                ev.title = r.title.isEmpty() ? "(no title)" : r.title;
                ev.where = r.where;
                if (s.isDate()) {
                    ev.allDay = true;
                    ev.day = w.date;
                    ev.dayEnd = w.date.plusDays(lenDays);
                    if (ev.dayEnd.isAfter(from) && !ev.day.isAfter(to)) out.add(ev);
                } else {
                    ev.start = w.instant().toEpochMilli();
                    ev.end = w.at.plus(len).toInstant().toEpochMilli();
                    if (ev.end >= winA.toEpochMilli() && ev.start < winB.toEpochMilli()) out.add(ev);
                }
            }
        }
        Collections.sort(out, (a, b) -> Long.compare(sortKey(a, cal), sortKey(b, cal)));
        return out;
    }

    private static long sortKey(Event e, ZoneId z) {
        return e.allDay ? e.day.atStartOfDay(z).toInstant().toEpochMilli() - 1 : e.start;
    }

    // ---------------------------------------------------------------- repeat rules (RFC 5545 RRULE)
    private static final String[] DAYS = {"MO", "TU", "WE", "TH", "FR", "SA", "SU"};

    /** Starts of a repeating event from its first start up to `to` (only those from `from` on are kept). */
    private static List<When> recur(When first, String rule, LocalDate from, LocalDate to, Map<String, ZoneId> zones, ZoneId cal) {
        Map<String, String> r = new HashMap<>();
        for (String p : rule.split(";")) {
            int eq = p.indexOf('=');
            if (eq > 0) r.put(p.substring(0, eq).toUpperCase(), p.substring(eq + 1).toUpperCase());
        }
        String freq = r.getOrDefault("FREQ", "");
        int interval = Math.max(1, num(r.get("INTERVAL"), 1));
        int count = num(r.get("COUNT"), -1);
        When until = r.containsKey("UNTIL") ? when(r.get("UNTIL"), null, zones, first.isDate() ? cal : first.at.getZone()) : null;
        List<Integer> byMonth = ints(r.get("BYMONTH")), byMonthDay = ints(r.get("BYMONTHDAY")), bySetPos = ints(r.get("BYSETPOS"));
        List<int[]> byDay = new ArrayList<>();   // {nth or 0, weekday 1-7}
        if (r.containsKey("BYDAY")) for (String d : r.get("BYDAY").split(",")) {
            String dd = d.trim();
            if (dd.length() < 2) continue;
            int wd = indexOf(dd.substring(dd.length() - 2)) + 1;
            if (wd == 0) continue;
            String n = dd.substring(0, dd.length() - 2);
            byDay.add(new int[]{n.isEmpty() || n.equals("+") ? 0 : Integer.parseInt(n.replace("+", "")), wd});
        }
        DayOfWeek wkst = DayOfWeek.of(Math.max(1, indexOf(r.getOrDefault("WKST", "MO")) + 1));

        LocalDate d0 = first.isDate() ? first.date : first.at.toLocalDate();
        LocalTime t0 = first.isDate() ? null : first.at.toLocalTime();
        ZoneId z0 = first.isDate() ? null : first.at.getZone();
        List<When> out = new ArrayList<>();
        int made = 0;
        LocalDate period = d0;
        for (int guard = 0; guard < 100000; guard++) {
            TreeSet<LocalDate> cands = new TreeSet<>();
            switch (freq) {
                case "DAILY":
                    if (dayOk(period, byMonth, byMonthDay, byDay)) cands.add(period);
                    break;
                case "WEEKLY": {
                    LocalDate ws = period.with(TemporalAdjusters.previousOrSame(wkst));
                    for (int i = 0; i < 7; i++) {
                        LocalDate d = ws.plusDays(i);
                        boolean dayHit = byDay.isEmpty() ? d.getDayOfWeek() == d0.getDayOfWeek() : hasWeekday(byDay, d.getDayOfWeek().getValue());
                        if (dayHit && (byMonth.isEmpty() || byMonth.contains(d.getMonthValue()))) cands.add(d);
                    }
                    break;
                }
                case "MONTHLY":
                    if (byMonth.isEmpty() || byMonth.contains(period.getMonthValue())) monthDays(period.withDayOfMonth(1), d0, byMonthDay, byDay, cands);
                    break;
                case "YEARLY": {
                    List<Integer> months = new ArrayList<>(byMonth);
                    if (months.isEmpty() && byDay.isEmpty() && byMonthDay.isEmpty()) months.add(d0.getMonthValue());
                    if (months.isEmpty() && !byMonthDay.isEmpty()) months.add(d0.getMonthValue());
                    if (months.isEmpty()) {   // BYDAY over the whole year, e.g. the 20th Monday
                        for (int[] bd : byDay) yearWeekday(period.getYear(), bd, cands);
                    } else {
                        for (int m : months) {
                            LocalDate ms = LocalDate.of(period.getYear(), m, 1);
                            if (byMonthDay.isEmpty() && byDay.isEmpty()) {
                                if (d0.getDayOfMonth() <= ms.lengthOfMonth()) cands.add(ms.withDayOfMonth(d0.getDayOfMonth()));
                            } else monthDays(ms, d0, byMonthDay, byDay, cands);
                        }
                    }
                    break;
                }
                default:
                    out.add(first);
                    return out;
            }
            List<LocalDate> list = new ArrayList<>(cands);
            if (!bySetPos.isEmpty() && !list.isEmpty()) {
                List<LocalDate> pick = new ArrayList<>();
                for (int p : bySetPos) {
                    int i = p > 0 ? p - 1 : list.size() + p;
                    if (i >= 0 && i < list.size()) pick.add(list.get(i));
                }
                Collections.sort(pick);
                list = pick;
            }
            for (LocalDate d : list) {
                if (d.isBefore(d0)) continue;
                When w = new When();
                if (t0 == null) w.date = d;
                else w.at = ZonedDateTime.of(d, t0, z0);
                if (until != null && after(w, until)) return out;
                made++;
                if (count > 0 && made > count) return out;
                if (!d.isBefore(from)) out.add(w);
                if (d.isAfter(to)) return out;
            }
            switch (freq) {
                case "DAILY": period = period.plusDays(interval); break;
                case "WEEKLY": period = period.plusWeeks(interval); break;
                case "MONTHLY": period = period.withDayOfMonth(1).plusMonths(interval); break;
                default: period = period.withDayOfYear(1).plusYears(interval);
            }
            LocalDate ps = freq.equals("WEEKLY") ? period.with(TemporalAdjusters.previousOrSame(wkst))
                    : freq.equals("MONTHLY") ? period.withDayOfMonth(1) : freq.equals("YEARLY") ? period.withDayOfYear(1) : period;
            if (ps.isAfter(to)) return out;
            // a daily or weekly rule with no end and no count: jump close to the window instead of walking years
            if (count < 0 && until == null && period.isBefore(from.minusDays(400))) {
                long step = freq.equals("DAILY") ? interval : freq.equals("WEEKLY") ? 7L * interval : 0;
                if (step > 0) {
                    long gap = ChronoUnit.DAYS.between(period, from.minusDays(14));
                    period = period.plusDays(gap / step * step);
                }
            }
        }
        return out;
    }

    private static boolean after(When w, When until) {
        if (until.isDate()) return (w.isDate() ? w.date : w.at.toLocalDate()).isAfter(until.date);
        return w.isDate() ? w.date.isAfter(until.at.toLocalDate()) : w.instant().isAfter(until.instant());
    }

    private static boolean dayOk(LocalDate d, List<Integer> byMonth, List<Integer> byMonthDay, List<int[]> byDay) {
        if (!byMonth.isEmpty() && !byMonth.contains(d.getMonthValue())) return false;
        if (!byMonthDay.isEmpty() && !monthDayHit(d, byMonthDay)) return false;
        return byDay.isEmpty() || hasWeekday(byDay, d.getDayOfWeek().getValue());
    }

    private static boolean monthDayHit(LocalDate d, List<Integer> byMonthDay) {
        int len = d.lengthOfMonth();
        for (int md : byMonthDay) if (md == d.getDayOfMonth() || md < 0 && len + md + 1 == d.getDayOfMonth()) return true;
        return false;
    }

    private static boolean hasWeekday(List<int[]> byDay, int wd) {
        for (int[] b : byDay) if (b[1] == wd) return true;
        return false;
    }

    /** The days of one month that a monthly-style rule picks. */
    private static void monthDays(LocalDate ms, LocalDate d0, List<Integer> byMonthDay, List<int[]> byDay, Set<LocalDate> out) {
        int len = ms.lengthOfMonth();
        Set<LocalDate> fromDays = new HashSet<>();
        if (!byDay.isEmpty()) {
            for (int[] b : byDay) {
                DayOfWeek wd = DayOfWeek.of(b[1]);
                if (b[0] == 0) {
                    for (LocalDate d = ms.with(TemporalAdjusters.firstInMonth(wd)); d.getMonth() == ms.getMonth(); d = d.plusWeeks(1)) fromDays.add(d);
                } else if (b[0] > 0) {
                    LocalDate d = ms.with(TemporalAdjusters.firstInMonth(wd)).plusWeeks(b[0] - 1);
                    if (d.getMonth() == ms.getMonth()) fromDays.add(d);
                } else {
                    LocalDate d = ms.with(TemporalAdjusters.lastInMonth(wd)).minusWeeks(-b[0] - 1);
                    if (d.getMonth() == ms.getMonth()) fromDays.add(d);
                }
            }
        }
        if (!byMonthDay.isEmpty()) {
            for (int md : byMonthDay) {
                int day = md > 0 ? md : len + md + 1;
                if (day < 1 || day > len) continue;
                LocalDate d = ms.withDayOfMonth(day);
                if (byDay.isEmpty() || fromDays.contains(d)) out.add(d);
            }
        } else if (!byDay.isEmpty()) out.addAll(fromDays);
        else if (d0.getDayOfMonth() <= len) out.add(ms.withDayOfMonth(d0.getDayOfMonth()));
    }

    private static void yearWeekday(int year, int[] b, Set<LocalDate> out) {
        DayOfWeek wd = DayOfWeek.of(b[1]);
        LocalDate first = LocalDate.of(year, 1, 1).with(TemporalAdjusters.firstInMonth(wd));
        if (b[0] == 0) {
            for (LocalDate d = first; d.getYear() == year; d = d.plusWeeks(1)) out.add(d);
        } else if (b[0] > 0) {
            LocalDate d = first.plusWeeks(b[0] - 1);
            if (d.getYear() == year) out.add(d);
        } else {
            LocalDate d = LocalDate.of(year, 12, 31).with(TemporalAdjusters.previousOrSame(wd)).minusWeeks(-b[0] - 1);
            if (d.getYear() == year) out.add(d);
        }
    }

    private static int indexOf(String d) {
        for (int i = 0; i < DAYS.length; i++) if (DAYS[i].equals(d)) return i;
        return -1;
    }

    private static int num(String s, int def) {
        try {
            return s == null ? def : Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static List<Integer> ints(String s) {
        List<Integer> out = new ArrayList<>();
        if (s == null) return out;
        for (String p : s.split(",")) {
            try {
                out.add(Integer.parseInt(p.trim().replace("+", "")));
            } catch (Exception ignored) {
            }
        }
        return out;
    }
}
