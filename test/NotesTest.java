package de.rueckdisplay.app;

/** Nachtruhe über Mitternacht hinweg und die Seite für festen Text oder QR-Code. */
public class NotesTest {
    static int bad;
    static void check(String s, boolean ok) { if (!ok) bad++; System.out.println((ok ? "ok " : "FEHLER ") + s); }

    public static void main(String[] a) throws Exception {
        check("Nachtruhe 23 bis 7: um 23, 0 und 6 Uhr", Rules.night(23, 7, 23) && Rules.night(23, 7, 0) && Rules.night(23, 7, 6));
        check("nicht um 7, 12 und 22 Uhr", !Rules.night(23, 7, 7) && !Rules.night(23, 7, 12) && !Rules.night(23, 7, 22));
        check("Nachtruhe 1 bis 5 am selben Tag", Rules.night(1, 5, 1) && Rules.night(1, 5, 4) && !Rules.night(1, 5, 5) && !Rules.night(1, 5, 0));
        check("Gleiche Stunde: nie", !Rules.night(8, 8, 8) && !Rules.night(8, 8, 3));
        String t = "<script>var D = \"__DATA__\";</script>";
        String p = Notes.page(t, Notes.data(Notes.fields(Notes.QR, 7, "Hallo \"Welt\"\n</script><b>", "", "", "")));
        check("Daten stehen als JSON in der Seite: " + p, p.contains("\"m\":\"qr\",\"c\":\"rainbow\",\"t\":\"Hallo \\\"Welt\\\"\\n<\\/script><b>\"}") && !p.contains("__DATA__"));
        check("Der Text kann das Skript nicht beenden", p.indexOf("</script>") == p.length() - 9);
        check("Farbe als Wert", Notes.data(Notes.fields(Notes.RUN, 3, "x", "", "", "")).contains("\"c\":\"#ff4d6d\""));
        check("Datum auf drei Arten", "2027-11-22".equals(Notes.date("22/11/2027")) && "2027-11-22".equals(Notes.date(" 22.11.27 ")) && "2027-01-05".equals(Notes.date("5-1-2027")));
        check("Kein Datum", Notes.date("31/02/2027") == null && Notes.date("morgen") == null && Notes.date("22/13/2027") == null);
        check("Datum zurück zum Eintippen", "22/11/2027".equals(Notes.shown("2027-11-22")));
        check("Zahlen in Grenzen", Notes.number(" 30 ", 1, 3600) == 30 && Notes.number("0", 1, 99) == -1 && Notes.number("x", 1, 99) == -1);
        Lang.use("en");
        check("Timer: Angaben und Name", Notes.data(Notes.fields(Notes.TIMER, 6, "", "30", "15", "8")).contains("\"work\":\"30\",\"rest\":\"15\",\"rounds\":\"8\",\"go\":\"Tap to start\"")
                && Notes.title(Notes.fields(Notes.TIMER, 6, "", "30", "15", "8")).equals("30 s / 15 s × 8"));
        String asset = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/nota.html")), "UTF-8");
        check("Vorlage hat genau eine Stelle für die Daten", asset.split("\"__DATA__\"", -1).length == 2);
        long[] s = Rules.steps(Rules.NO_STEPS, 0, 0, 5000, 2026359);
        check("Schritte: erstes Mal beginnt bei null", s[0] == 5000 && s[1] == 0 && s[2] == 2026359);
        s = Rules.steps(5000, 0, 2026359, 5800, 2026359);
        check("800 Schritte später", s[0] == 5000 && s[1] == 800);
        s = Rules.steps(5000, 800, 2026359, 120, 2026359);
        check("Nach einem Neustart des Handys geht es bei 800 weiter", s[1] == 800 && Rules.steps(s[0], s[1], 2026359, 320, 2026359)[1] == 1000);
        s = Rules.steps(5000, 800, 2026359, 6000, 2026360);
        check("Neuer Tag beginnt bei null", s[0] == 6000 && s[1] == 0 && s[2] == 2026360);
        Lang.use("en");
        check("Himmel in Worten", Rules.sky(0).equals("Clear") && Rules.sky(2).equals("Partly cloudy") && Rules.sky(63).equals("Rain") && Rules.sky(81).equals("Showers") && Rules.sky(96).equals("Thunderstorm") && Rules.sky(73).equals("Snow"));
        if (bad > 0) System.exit(1);
    }
}
