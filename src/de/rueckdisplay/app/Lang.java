package de.rueckdisplay.app;

import java.util.Locale;

/**
 * Sprache der App: wie das Handy (Deutsch, Spanisch, sonst Englisch) oder oben rechts in der App fest gewählt.
 * Deutsch und Englisch stehen im Code nebeneinander: Lang.of("Stoppen", "Stop"). Spanisch steht in Es.java
 * und wird über den englischen Text gefunden. Das Protokoll bleibt deutsch.
 */
final class Lang {
    static final String[] CODES = {"de", "en", "es"};
    private static volatile String fixed = ""; // "de", "en", "es" oder "": wie das Handy

    static void use(String s) { fixed = s.equals("de") || s.equals("en") || s.equals("es") ? s : ""; }
    private static String phone() { String l = Locale.getDefault().getLanguage(); return l.equals("de") || l.equals("es") ? l : "en"; }
    static String code() { return fixed.isEmpty() ? phone() : fixed; }
    static boolean german() { return code().equals("de"); }
    /** Was nach einer Wahl gespeichert wird. Spricht das Handy schon so, geht die App weiter mit ihm mit. */
    static String choice(String code) { return code.equals(phone()) ? "" : code; }

    static String of(String de, String en) { String c = code(); return c.equals("de") ? de : c.equals("es") ? Es.of(en) : en; }
    /** Mehrere kurze Namen auf einmal, mit | getrennt. */
    static String[] list(String de, String en) { return of(de, en).split("\\|"); }

    /** Für Wochentag und Monat auf der Uhr. Ohne eigene Wahl genau wie das Handy, also auch auf Französisch. */
    static Locale locale() {
        Locale l = Locale.getDefault();
        return fixed.isEmpty() || l.getLanguage().equals(fixed) ? l : new Locale(fixed, l.getCountry());
    }

    private Lang() {}
}
