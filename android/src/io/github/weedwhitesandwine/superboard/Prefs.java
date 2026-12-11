package io.github.weedwhitesandwine.superboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateFormat;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** SuperBoard's settings, kept in the app's own private storage. */
final class Prefs {
    final SharedPreferences p;
    private final Context ctx;

    Prefs(Context c) {
        ctx = c.getApplicationContext();
        p = ctx.getSharedPreferences("superboard", Context.MODE_PRIVATE);
        if (!p.contains("lang")) firstRun();
        I18n.lang = lang();
    }

    private void firstRun() {
        String lang = I18n.fromSystem();
        p.edit().putString("lang", lang)
                .putBoolean("h24", DateFormat.is24HourFormat(ctx))
                .putString("sources", Catalog.defaultSources(lang))
                .putString("markets", "spx,ixic,dji,ftse,dax,n225,hsi,us10,gold,wti")
                .apply();
    }

    String lang() { return p.getString("lang", "en"); }
    void lang(String v) { p.edit().putString("lang", v).apply(); I18n.lang = v; }

    // weather city
    boolean hasCity() { return p.contains("cityLat"); }
    String cityName() { return p.getString("cityName", ""); }
    String cityCountry() { return p.getString("cityCountry", ""); }
    String cityTz() { return p.getString("cityTz", "UTC"); }
    double lat() { return Double.longBitsToDouble(p.getLong("cityLat", 0)); }
    double lon() { return Double.longBitsToDouble(p.getLong("cityLon", 0)); }
    void city(String name, String country, double lat, double lon, String tz, boolean fahrenheitIfUs) {
        SharedPreferences.Editor e = p.edit().putString("cityName", name).putString("cityCountry", country)
                .putLong("cityLat", Double.doubleToLongBits(lat)).putLong("cityLon", Double.doubleToLongBits(lon))
                .putString("cityTz", tz == null ? "UTC" : tz);
        if (fahrenheitIfUs && !p.contains("fahrenheit")) e.putBoolean("fahrenheit", "US".equals(country));
        e.apply();
    }

    // time zone: "device", "city", or a zone id
    String tzMode() { return p.getString("tz", "device"); }
    void tzMode(String v) { p.edit().putString("tz", v).apply(); }
    ZoneId zone() {
        String m = tzMode();
        try {
            if (m.equals("device")) return ZoneId.systemDefault();
            if (m.equals("city")) return ZoneId.of(cityTz());
            return ZoneId.of(m);
        } catch (Exception e) {
            return ZoneId.systemDefault();
        }
    }

    boolean fahrenheit() { return p.getBoolean("fahrenheit", false); }
    void fahrenheit(boolean v) { p.edit().putBoolean("fahrenheit", v).apply(); }
    boolean h24() { return p.getBoolean("h24", true); }
    void h24(boolean v) { p.edit().putBoolean("h24", v).apply(); }

    // team (ESPN): league path, team id, name, logo url
    String league() { return p.getString("league", ""); }
    String teamId() { return p.getString("teamId", ""); }
    String teamName() { return p.getString("teamName", ""); }
    String teamShort() { return p.getString("teamShort", ""); }
    String teamLogo() { return p.getString("teamLogo", ""); }
    void team(String league, String id, String name, String shortName, String logo) {
        p.edit().putString("league", league).putString("teamId", id).putString("teamName", name)
                .putString("teamShort", shortName).putString("teamLogo", logo).apply();
    }

    /** What the black card shows: "team" (the team's next match) or "quote" (quote of the day). */
    String card() { return p.getString("card", teamId().isEmpty() ? "quote" : "team"); }
    void card(String v) { p.edit().putString("card", v).apply(); }

    List<String> list(String key) {
        String s = p.getString(key, "");
        List<String> out = new ArrayList<>();
        if (!s.isEmpty()) out.addAll(Arrays.asList(s.split(",")));
        return out;
    }
    void list(String key, List<String> v) { p.edit().putString(key, String.join(",", v)).apply(); }

    // what's on screen: today, briefing, turns, pictures
    String mode() { return p.getString("mode", "turns"); }
    void mode(String v) { p.edit().putString("mode", v).apply(); }
    int swapMin() { return p.getInt("swapMin", 5); }
    void swapMin(int v) { p.edit().putInt("swapMin", v).apply(); }
    int updateMin() { return p.getInt("updateMin", 15); }
    void updateMin(int v) { p.edit().putInt("updateMin", v).apply(); }
    /** Seconds each photo stays; 0 = one photo only. */
    int photoSec() { return p.getInt("photoSec", 300); }
    void photoSec(int v) { p.edit().putInt("photoSec", v).apply(); }
    String onePhoto() { return p.getString("onePhoto", ""); }
    /** The folder photos come from; empty = SuperBoard's own folder. */
    String photoDir() { return p.getString("photoDir", ""); }
    void photoDir(String v) { p.edit().putString("photoDir", v).apply(); }
    void onePhoto(String v) { p.edit().putString("onePhoto", v).apply(); }
    /** "landscape" or "portrait". */
    String orient() { return p.getString("orient", "landscape"); }
    void orient(String v) { p.edit().putString("orient", v).apply(); }
    int orientation() {
        return orient().equals("portrait") ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
    }
    /** Tapping a headline on the Briefing opens its article in the browser (which closes SuperBoard). */
    boolean links() { return p.getBoolean("links", false); }
    void links(boolean v) { p.edit().putBoolean("links", v).apply(); }
    boolean clockTag() { return p.getBoolean("clockTag", true); }
    void clockTag(boolean v) { p.edit().putBoolean("clockTag", v).apply(); }
    int page() { return p.getInt("page", 0); }
    void page(int v) { p.edit().putInt("page", v).apply(); }
}
