package de.rueckdisplay.app;

/** Reine Regeln ohne Android: Wischgesten erkennen. */
final class Rules {
    static final int NONE = 0, SIDE = 1, OTHER = 2;

    /**
     * Welche Wischgeste war das? Ein Finger, höchstens eine Sekunde, deutlich in eine Richtung.
     * Seitlich ist die Kamera, hoch oder runter zeigt Xiaomis Anzeige.
     */
    static int swipe(float x0, float y0, float x1, float y1, long ms, int w, int h) {
        if (w <= 0 || h <= 0 || ms > 1000) return NONE;
        float dx = x1 - x0, dy = y1 - y0, ax = Math.abs(dx), ay = Math.abs(dy);
        if (ax >= w * .28f && ax >= 1.7f * ay) return SIDE;
        if (ay >= h * .22f && ay >= 1.5f * ax) return OTHER;
        return NONE;
    }

    private Rules() {}

    /** Nachtruhe von einer vollen Stunde bis zu einer anderen, auch über Mitternacht. Gleiche Stunden: nie. */
    static boolean night(int from, int to, int hour) { return from < to ? hour >= from && hour < to : from > to && (hour >= from || hour < to); }

    /**
     * Schritte von heute aus dem Zähler des Handys, der seit dem Neustart läuft.
     * base: Zählerstand, bei dem der Tag begann. last: Schritte, die zuletzt für den Tag galten. Ergebnis: base, last, day.
     */
    static final long NO_STEPS = Long.MIN_VALUE; // noch nie gezählt. Nach einem Neustart des Handys kann base unter null liegen
    static long[] steps(long base, long last, int day, long total, int today) {
        if (base == NO_STEPS || day != today) return new long[]{total, 0, today}; // neuer Tag oder erstes Mal: ab jetzt zählen
        if (total < base + last) return new long[]{total - last, last, today}; // Handy neu gestartet: Der Zähler begann wieder bei null
        return new long[]{base, total - base, today};
    }

    /** Himmel in einem Wort aus dem Wettercode der WMO. */
    static String sky(int code) {
        if (code == 0) return Lang.of("Klar", "Clear");
        if (code <= 2) return Lang.of("Wolkig", "Partly cloudy");
        if (code == 3) return Lang.of("Bedeckt", "Overcast");
        if (code == 45 || code == 48) return Lang.of("Nebel", "Fog");
        if (code >= 51 && code <= 57) return Lang.of("Niesel", "Drizzle");
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return Lang.of("Schnee", "Snow");
        if (code >= 95) return Lang.of("Gewitter", "Thunderstorm");
        if (code >= 80 && code <= 82) return Lang.of("Schauer", "Showers");
        if (code >= 61 && code <= 67) return Lang.of("Regen", "Rain");
        return "";
    }
}
