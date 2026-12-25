package de.rueckdisplay.app;

import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.provider.CalendarContract;
import android.text.format.DateFormat;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import org.json.JSONObject;

/**
 * Kleine Zeilen bei der Uhr: Wetter, Schritte und Akku in einer, der nächste Termin in einer zweiten.
 * Jede Angabe ist einzeln einschaltbar. Nur das Wetter braucht das Internet (open-meteo.com, ohne Konto);
 * dorthin gehen die Koordinaten des eingestellten Orts, sonst nichts.
 */
final class Extras {
    static final String CALENDAR = "android.permission.READ_CALENDAR", STEPS = "android.permission.ACTIVITY_RECOGNITION";
    private static final long WEATHER_EVERY = 30 * 60000L, RETRY = 5 * 60000L;
    private static String event = "";
    private static long eventAt, weatherTried;
    private static boolean fetching, listening;

    static boolean on(Context c, String key) { return App.prefs(c).getBoolean(key, false); }
    private static boolean may(Context c, String permission) { return c.checkSelfPermission(permission) == 0; }

    /** Zeilen für die Uhr, oben die kurze mit Wetter, Schritten und Akku. */
    static List<String> lines(Context c) {
        List<String> l = new ArrayList<String>();
        try {
            StringBuilder b = new StringBuilder();
            if (on(c, "weather")) add(b, weather(c));
            if (on(c, "steps")) add(b, steps(c));
            if (App.battery(c)) add(b, ClockView.battery(c));
            if (b.length() > 0) l.add(b.toString());
            if (on(c, "calendar")) { String e = event(c); if (!e.isEmpty()) l.add(e); }
        } catch (Throwable t) { App.log("Zeilen bei der Uhr: " + t); }
        return l;
    }
    private static void add(StringBuilder b, String s) { if (s != null && !s.isEmpty()) b.append(b.length() > 0 ? " · " : "").append(s); }

    // Termin

    /** Der nächste Termin der kommenden 18 Stunden, der noch nicht begonnen hat: "10:30 Zahnarzt". */
    private static String event(Context c) {
        long now = System.currentTimeMillis();
        if (now - eventAt < 55000 && now >= eventAt) return event;
        eventAt = now;
        event = "";
        if (!may(c, CALENDAR)) return event;
        Uri.Builder u = CalendarContract.Instances.CONTENT_URI.buildUpon();
        ContentUris.appendId(u, now);
        ContentUris.appendId(u, now + 18 * 3600000L);
        Cursor q = c.getContentResolver().query(u.build(), new String[]{"begin", "title"}, "allDay = 0 AND begin > " + now, null, "begin ASC");
        if (q == null) return event;
        try {
            if (q.moveToFirst()) {
                String title = q.getString(1);
                event = DateFormat.getTimeFormat(c).format(new Date(q.getLong(0))) + (title == null || title.trim().isEmpty() ? "" : " " + title.trim());
            }
        } finally { q.close(); }
        return event;
    }

    // Schritte

    private static final SensorEventListener COUNTER = new SensorEventListener() {
        @Override public void onSensorChanged(SensorEvent e) { if (context != null) count(context, (long) e.values[0]); }
        @Override public void onAccuracyChanged(Sensor s, int a) {}
    };
    private static Context context;

    /** Hört auf den Schrittzähler des Handys, solange die App läuft. Er zählt seit dem letzten Neustart des Handys. */
    static void listen(Context c) {
        if (listening || !on(c, "steps") || !may(c, STEPS)) return;
        try {
            SensorManager m = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
            Sensor s = m.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            if (s == null) { App.log("Schritte: Dieses Handy hat keinen Schrittzähler"); return; }
            context = c.getApplicationContext();
            listening = m.registerListener(COUNTER, s, SensorManager.SENSOR_DELAY_NORMAL);
        } catch (Throwable t) { App.log("Schritte: " + t); }
    }
    private static void count(Context c, long total) {
        SharedPreferences p = App.prefs(c);
        long[] next = Rules.steps(p.getLong("stepbase", Rules.NO_STEPS), p.getLong("steplast", 0), p.getInt("stepday", 0), total, day());
        p.edit().putLong("stepbase", next[0]).putLong("steplast", next[1]).putInt("stepday", (int) next[2]).apply();
    }
    private static int day() { Calendar k = Calendar.getInstance(); return k.get(Calendar.YEAR) * 1000 + k.get(Calendar.DAY_OF_YEAR); }
    private static String steps(Context c) {
        listen(c);
        SharedPreferences p = App.prefs(c);
        if (!listening || p.getLong("stepbase", Rules.NO_STEPS) == Rules.NO_STEPS) return "";
        long n = p.getInt("stepday", 0) == day() ? p.getLong("steplast", 0) : 0;
        return NumberFormat.getIntegerInstance(Lang.locale()).format(n) + Lang.of(" Schritte", " steps");
    }

    // Wetter

    /** Zuletzt geholtes Wetter, höchstens drei Stunden alt. Holt im Hintergrund neues, wenn es Zeit ist. */
    private static String weather(final Context c) {
        final SharedPreferences p = App.prefs(c);
        long now = System.currentTimeMillis(), got = p.getLong("wxtime", 0);
        if (p.contains("wxlat") && !fetching && (now - got > WEATHER_EVERY || got > now) && (now - weatherTried > RETRY || weatherTried > now)) {
            fetching = true;
            weatherTried = now;
            final String lat = p.getString("wxlat", ""), lon = p.getString("wxlon", "");
            new Thread() { public void run() {
                try {
                    JSONObject o = new JSONObject(get("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon + "&current=temperature_2m,weather_code")).getJSONObject("current");
                    p.edit().putInt("wxtemp", (int) Math.round(o.getDouble("temperature_2m"))).putInt("wxcode", o.getInt("weather_code")).putLong("wxtime", System.currentTimeMillis()).apply();
                } catch (Throwable t) { App.log("Wetter: " + t); }
                fetching = false;
            }}.start();
        }
        if (now - got > 3 * 3600000L || got > now) return "";
        return p.getInt("wxtemp", 0) + "° " + Rules.sky(p.getInt("wxcode", 0));
    }

    interface Found { void place(String name); }
    /** Sucht den Ort und merkt sich seine Koordinaten. Antwortet auf dem Hauptfaden: der gefundene Name oder null. */
    static void place(final Context c, final String name, final Found f) {
        new Thread() { public void run() {
            String found = null;
            try {
                JSONObject o = new JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?count=1&language=" + Lang.code() + "&name=" + URLEncoder.encode(name, "UTF-8")));
                if (o.has("results")) {
                    JSONObject r = o.getJSONArray("results").getJSONObject(0);
                    found = r.getString("name");
                    App.prefs(c).edit().putString("wxlat", String.valueOf(r.getDouble("latitude"))).putString("wxlon", String.valueOf(r.getDouble("longitude")))
                            .putString("wxplace", found).remove("wxtime").apply();
                    weatherTried = 0;
                }
            } catch (Throwable t) { App.log("Ort suchen: " + t); }
            final String name = found;
            App.MAIN.post(new Runnable() { public void run() { f.place(name); }});
        }}.start();
    }

    private static String get(String address) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(address).openConnection();
        h.setConnectTimeout(10000);
        h.setReadTimeout(10000);
        try {
            if (h.getResponseCode() != 200) throw new Exception("HTTP " + h.getResponseCode());
            InputStream in = h.getInputStream();
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0 && b.size() < 200000;) b.write(buf, 0, n);
            return b.toString("UTF-8");
        } finally { h.disconnect(); }
    }

    private Extras() {}
}
