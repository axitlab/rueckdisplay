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
        String p = Notes.page(t, "Hallo \"Welt\"\n</script><b>", true);
        check("Daten stehen als JSON in der Seite: " + p, p.contains("\"t\":\"Hallo \\\"Welt\\\"\\n<\\/script><b>\"") && p.contains("\"qr\":true") && !p.contains("__DATA__"));
        check("Der Text kann das Skript nicht beenden", p.indexOf("</script>") == p.length() - 9);
        String asset = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/nota.html")), "UTF-8");
        check("Vorlage hat genau eine Stelle für die Daten", asset.split("\"__DATA__\"", -1).length == 2);
        if (bad > 0) System.exit(1);
    }
}
