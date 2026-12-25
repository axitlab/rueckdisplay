package de.rueckdisplay.app;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Fester Text oder QR-Code als eigener Hauptscreen: eine HTML-Seite aus assets/nota.html mit den Daten darin. */
final class Notes {
    static final int MAX = 300; // mehr passt als QR-Code nicht mehr lesbar auf das Display

    /** Legt die Seite an und trägt sie bei den eigenen Hauptscreens ein. Die Uhr ist dort zunächst aus. */
    static Scene make(Context c, String text, boolean qr) throws Exception {
        String id = "own" + System.currentTimeMillis();
        File out = new File(c.getFilesDir(), id + ".html");
        FileOutputStream o = new FileOutputStream(out);
        try { o.write(page(template(c), text, qr).getBytes("UTF-8")); } finally { o.close(); }
        String line = text.replace('\n', ' ').trim();
        Scene s = Scene.add(c, id, "web", (qr ? "QR: " : "") + (line.length() > 28 ? line.substring(0, 27) + "…" : line), out.getName());
        s.makePicture(c);
        Look.single(c, s, true);
        Look.put(c, s, "clock", false);
        return s;
    }

    static String page(String template, String text, boolean qr) throws Exception {
        StringBuilder b = new StringBuilder("{\"t\":\"");
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '"' || ch == '\\') b.append('\\').append(ch);
            else if (ch == '\n') b.append("\\n");
            else if (ch == '/' && i > 0 && text.charAt(i - 1) == '<') b.append("\\/");
            else if (ch < 0x20 || ch == 0x2028 || ch == 0x2029) b.append(String.format("\\u%04x", (int) ch));
            else b.append(ch);
        }
        String data = b.append("\",\"qr\":").append(qr).append('}').toString();
        int at = template.indexOf("\"__DATA__\"");
        if (at < 0) throw new Exception("nota.html");
        return template.substring(0, at) + data + template.substring(at + 10);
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
