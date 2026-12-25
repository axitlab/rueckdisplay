package de.rueckdisplay.app;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Eigene Hauptscreens, die in der App entstehen: fester Text, Laufschrift wie auf einer LED-Tafel, QR-Code,
 * Tage bis zu einem Datum und Intervall-Timer. Jeder ist eine HTML-Seite aus assets/nota.html mit den Daten darin.
 * Felder: Form, Nummer der Farbe, Text, dann je nach Form Datum (JJJJ-MM-TT) oder Sekunden Belastung, Sekunden Pause, Runden.
 */
final class Notes {
    static final int MAX = 300; // mehr passt als QR-Code nicht mehr lesbar auf das Display
    static final int TEXT = 0, QR = 1, RUN = 2, COUNT = 3, TIMER = 4;
    private static final String[] MODES = {"text", "qr", "run", "count", "timer"};
    static final int[] INKS = {0xFFFFFFFF, 0xFFFFD23F, 0xFFFF8C42, 0xFFFF4D6D, 0xFFC77DFF, 0xFF4CC9F0, 0xFF52E3A4, 0}; // 0: bunt
    private static final char SEP = '\u0001';

    /** Legt die Seite an und trägt sie bei den eigenen Hauptscreens ein. Die Uhr ist dort zunächst aus. */
    static Scene make(Context c, String[] f) throws Exception {
        String id = "own" + System.currentTimeMillis();
        File out = new File(c.getFilesDir(), id + ".html");
        write(c, out, id, f);
        Scene s = Scene.add(c, id, "web", title(f), out.getName());
        s.makePicture(c);
        Look.single(c, s, true);
        Look.put(c, s, "clock", false);
        return s;
    }

    /** Andere Angaben für einen Hauptscreen, der hier entstanden ist. Die Datei bleibt dieselbe. */
    static void change(Context c, Scene s, String[] f) throws Exception {
        write(c, s.media(c), s.id, f);
        Scene.rename(c, s.id, title(f));
    }

    /** Die Felder, wie sie zuletzt gespeichert wurden, oder null: Dieser Hauptscreen stammt nicht von hier. */
    static String[] stored(Context c, String id) {
        String s = App.prefs(c).getString("note." + id, null);
        if (s == null) return null;
        String[] f = s.split(String.valueOf(SEP), -1);
        return f.length == 6 && mode(f) >= 0 ? f : null;
    }
    static String[] fields(int mode, int ink, String text, String a, String b, String n) { return new String[]{String.valueOf(mode), String.valueOf(ink), text, a, b, n}; }
    static int mode(String[] f) { try { int m = Integer.parseInt(f[0]); return m >= 0 && m < MODES.length ? m : -1; } catch (Exception e) { return -1; } }
    static int ink(String[] f) { try { int i = Integer.parseInt(f[1]); return i >= 0 && i < INKS.length ? i : 0; } catch (Exception e) { return 0; } }

    private static void write(Context c, File out, String id, String[] f) throws Exception {
        FileOutputStream o = new FileOutputStream(out);
        try { o.write(page(template(c), data(f)).getBytes("UTF-8")); } finally { o.close(); }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < f.length; i++) b.append(i > 0 ? String.valueOf(SEP) : "").append(f[i].replace(SEP, ' '));
        App.prefs(c).edit().putString("note." + id, b.toString()).apply();
    }

    static String title(String[] f) {
        int m = mode(f);
        if (m == TIMER) return f[3] + " s / " + f[4] + " s × " + f[5];
        String line = f[2].replace('\n', ' ').trim();
        if (m == COUNT && line.isEmpty()) line = Lang.of("Countdown", "Countdown");
        return (m == QR ? "QR: " : "") + (line.length() > 28 ? line.substring(0, 27) + "…" : line);
    }

    /** Was die Seite wissen muss, als JSON. Die Wörter darauf stehen in der Sprache, die beim Anlegen galt. */
    static String data(String[] f) {
        int m = mode(f), ink = INKS[ink(f)];
        StringBuilder b = new StringBuilder("{");
        put(b, "m", MODES[m]);
        put(b, "c", ink == 0 ? "rainbow" : String.format("#%06x", ink & 0xFFFFFF));
        put(b, "t", f[2]);
        if (m == COUNT) {
            put(b, "date", f[3]);
            put(b, "one", Lang.of("Tag", "day"));
            put(b, "many", Lang.of("Tage", "days"));
            put(b, "done", Lang.of("Heute!", "Today!"));
        } else if (m == TIMER) {
            put(b, "work", f[3]); put(b, "rest", f[4]); put(b, "rounds", f[5]);
            put(b, "go", Lang.of("Tippen zum Starten", "Tap to start"));
            put(b, "pause", Lang.of("Pause", "Paused"));
            put(b, "lwork", Lang.of("Belastung", "Work"));
            put(b, "lrest", Lang.of("Erholung", "Rest"));
            put(b, "end", Lang.of("Fertig", "Finished"));
        }
        return b.append('}').toString();
    }
    private static void put(StringBuilder b, String key, String text) {
        b.append(b.length() > 1 ? "," : "").append('"').append(key).append("\":\"");
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '"' || ch == '\\') b.append('\\').append(ch);
            else if (ch == '\n') b.append("\\n");
            else if (ch == '/' && i > 0 && text.charAt(i - 1) == '<') b.append("\\/");
            else if (ch < 0x20 || ch == 0x2028 || ch == 0x2029) b.append(String.format("\\u%04x", (int) ch));
            else b.append(ch);
        }
        b.append('"');
    }

    static String page(String template, String data) throws Exception {
        int at = template.indexOf("\"__DATA__\"");
        if (at < 0) throw new Exception("nota.html");
        return template.substring(0, at) + data + template.substring(at + 10);
    }

    /** Aus 22.11.2027, 22/11/2027 oder 22-11-27 wird 2027-11-22. Null, wenn es kein Datum ist. */
    static String date(String s) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\s*(\\d{1,2})[./\\- ](\\d{1,2})[./\\- ](\\d{2}|\\d{4})\\s*").matcher(s);
        if (!m.matches()) return null;
        int d = Integer.parseInt(m.group(1)), mo = Integer.parseInt(m.group(2)), y = Integer.parseInt(m.group(3));
        if (y < 100) y += 2000;
        java.util.GregorianCalendar g = new java.util.GregorianCalendar(y, mo - 1, d);
        g.setLenient(false);
        try { g.getTimeInMillis(); } catch (Exception e) { return null; }
        return String.format("%04d-%02d-%02d", y, mo, d);
    }
    /** Zurück in die Form zum Eintippen: 22/11/2027. */
    static String shown(String iso) { String[] p = iso.split("-"); return p.length == 3 ? p[2] + "/" + p[1] + "/" + p[0] : iso; }

    /** Ganze Zahl zwischen den Grenzen, sonst -1. */
    static int number(String s, int min, int max) {
        try { int n = Integer.parseInt(s.trim()); return n >= min && n <= max ? n : -1; } catch (Exception e) { return -1; }
    }

    private static String template(Context c) throws Exception {
        InputStream in = c.getAssets().open("nota.html");
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0;) b.write(buf, 0, n);
            return b.toString("UTF-8");
        } finally { in.close(); }
    }

    private Notes() {}
}
