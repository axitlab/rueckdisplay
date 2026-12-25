package de.rueckdisplay.app;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Die App auf dem großen Display: oben das Handy von hinten, darunter Hauptscreens, Uhr und Einstellungen. */
public class MainActivity extends Page {
    private static final int PICK = 7, FOLDER = 8;
    static final String VERSION = "1.12";
    private static final List<String> LOOKS = Arrays.asList("fill", "cut", "player", "rot", "file"); // was das Handy oben anders aussehen lässt
    static Runnable onScene; // hinten wurde ein anderer Hauptscreen gewählt
    private ScrollView all;
    private Phone phone;
    private Choice speech;
    private LinearLayout setup, gallery;
    private TextView name, state, start, stop, busy, rotate, cycle, place, nightFrom, nightTo, inbox, inboxInfo, log;
    private FrameLayout clock;
    private final Map<String, Card> cards = new LinkedHashMap<String, Card>(); // Kennung zu Kachel
    private String shown = "";  // welche Hauptscreens die Galerie zeigt
    private Scene now;          // welchen das Handy oben zeigt
    private Sheet permits;      // die Liste zum Einrichten ist offen
    private boolean asked;      // gerade in den Einstellungen für den Zugriff auf Mitteilungen
    private boolean front, due; // due: Auffrischen steht schon an
    private final Runnable refresh = new Runnable() { public void run() { due = false; refresh(); }};
    /** Viele Meldungen kurz nacheinander ergeben ein einziges Auffrischen. Derselbe Thread zeichnet auch das Rückdisplay. */
    private final Runnable soon = new Runnable() { public void run() { if (due) return; due = true; App.MAIN.postDelayed(refresh, 120); }};

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!CrashActivity.report.isEmpty()) { startActivity(new Intent(this, CrashActivity.class)); finish(); return; }
        Scene.migrate(this);
        hero();
        head(t("Hauptscreen wählen", "Choose a scene"));
        busy = text("");
        gallery = add(new LinearLayout(this), 14);
        gallery.setOrientation(LinearLayout.VERTICAL);
        text(t("Drücke lange auf einen Hauptscreen, um seine Uhr anzupassen oder ihn zu entfernen.", "Long press a scene to customize its clock or to remove it."));

        head(t("Uhr und Datum", "Clock and date"));
        clock = add(new FrameLayout(this), 14);
        if (Inbox.built(this)) music();
        info();
        settings();
        gestures();
        help();
        all = new ScrollView(this);
        all.addView(root);
        all.setOnScrollChangeListener(new View.OnScrollChangeListener() { public void onScrollChange(View v, int x, int y, int ox, int oy) { animate(); }});
        fill(all);
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        if (b == null) {
            Display r = App.rear(this);
            App.log("App-Version " + VERSION);
            App.log(r == null ? "Kein Rückdisplay gefunden" : "Rückdisplay: " + App.describe(r));
        }
    }

    // Aufbau der Seite

    /** Oben: das Handy von hinten mit dem gewählten Hauptscreen, die Sprache, darunter Name und Knöpfe. */
    private void hero() {
        FrameLayout f = new FrameLayout(this);
        phone = new Phone(this, false);
        phone.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { preview(); }});
        f.addView(phone, new FrameLayout.LayoutParams(-1, -2));
        speech = new Choice(this, new String[]{"DE", "EN", "ES"}, new String[]{"Deutsch", "English", "Español"}, new Choice.Pick() { public void at(int i) { if (!Lang.code().equals(Lang.CODES[i])) speak(Lang.CODES[i]); }});
        speech.set(java.util.Arrays.asList(Lang.CODES).indexOf(Lang.code()));
        f.addView(speech, new FrameLayout.LayoutParams(dp(138), -2, Gravity.TOP | Gravity.RIGHT));
        root.addView(f, new LinearLayout.LayoutParams(-1, -2));

        name = add(Ui.label(this, "", 34, Ui.TEXT, Fonts.title(this)), -26);
        name.setGravity(Gravity.CENTER);
        state = add(Ui.label(this, "", 15, Ui.GRAY, Fonts.plain(this)), 4);
        state.setGravity(Gravity.CENTER);
        LinearLayout two = add(new LinearLayout(this), 22);
        stop = Ui.pill(this, t("Stoppen", "Stop"), false, new Runnable() { public void run() {
            startService(new Intent(MainActivity.this, KeeperService.class).setAction(KeeperService.STOP));
            App.MAIN.postDelayed(refresh, 500);
        }});
        start = Ui.pill(this, "", true, new Runnable() { public void run() { show(); }});
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.rightMargin = dp(10);
        two.addView(stop, p);
        two.addView(start, new LinearLayout.LayoutParams(0, -2, 1));

        setup = tile();
        setup.setPadding(dp(20), dp(20), dp(20), dp(20));
        setup.addView(Ui.label(this, t("Noch ein Schritt", "One more step"), 20, Ui.TEXT, Fonts.title(this)));
        TextView why = Ui.label(this, t("Erlaube drei Dinge, dann ist dein Hauptscreen auch nach dem Ausschalten von selbst wieder da.",
                "Allow three things and your scene comes back by itself, even after the display turns off."), 15, Ui.GRAY, Fonts.plain(this));
        why.setPadding(0, dp(6), 0, dp(16));
        setup.addView(why);
        setup.addView(Ui.pill(this, t("Dauerhaft einrichten", "Set up permanently"), true, new Runnable() { public void run() { onSetup(); }}), new LinearLayout.LayoutParams(-1, -2));
    }
    @Override void inset(int top) {
        phone.space(top + dp(44));
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) speech.getLayoutParams();
        p.setMargins(0, top + dp(6), dp(SIDE), 0);
        speech.setLayoutParams(p);
    }

    private void music() {
        head(t("Musik und Hinweise", "Music and notices"));
        inboxInfo = text("");
        inbox = add(Ui.pill(this, t("Zugriff erlauben", "Allow access"), true, new Runnable() { public void run() { onInbox(); }}), 14);
        LinearLayout l = tile();
        check(l, t("Musik zeigen und steuern", "Show and control music"), null, "music", true);
        check(l, t("Anrufe, Timer und Navigation", "Calls, timers and navigation"), null, "live", true);
        check(l, t("Neue Nachrichten kurz zeigen", "Briefly show new messages"), t("Nur App und Absender", "App and sender only"), "messages", true);
        check(l, t("Auch den Text der Nachrichten", "Also show the message text"), t("Hinten kann jeder mitlesen", "Anyone can read along on the back"), "messagetext", false);
    }

    /** Kleine Zeilen bei der Uhr. Termin und Schritte fragen beim Einschalten nach der Erlaubnis. */
    private void info() {
        head(t("Angaben bei der Uhr", "Info by the clock"));
        LinearLayout l = tile();
        check(l, t("Akkustand", "Battery level"), t("Auch während des Ladens", "Also while charging"), "battery", false);
        asking(l, t("Nächster Termin", "Next calendar event"), t("Aus deinem Kalender. Hinten kann jeder mitlesen", "From your calendar. Anyone can read along on the back"), "calendar", Extras.CALENDAR);
        asking(l, t("Schritte heute", "Steps today"), t("Zählt, solange die App läuft", "Counts while the app is running"), "steps", Extras.STEPS);
        check(l, t("Wetter", "Weather"), t("Braucht Internet und holt es von open-meteo.com", "Needs internet and comes from open-meteo.com"), Extras.on(this, "weather"), new Flip() { public void to(boolean on) {
            App.prefs(MainActivity.this).edit().putBoolean("weather", on).apply();
            if (on && !App.prefs(MainActivity.this).contains("wxlat")) askPlace();
            changed("weather");
        }});
        place = row(l, t("Ort für das Wetter", "Place for the weather"), null, new Runnable() { public void run() { askPlace(); }});
    }
    private void asking(LinearLayout l, String name, String note, final String key, final String permission) {
        check(l, name, note, Extras.on(this, key), new Flip() { public void to(boolean on) {
            App.prefs(MainActivity.this).edit().putBoolean(key, on).apply();
            if (on && checkSelfPermission(permission) != 0) requestPermissions(new String[]{permission}, 2);
            Extras.listen(MainActivity.this);
            changed(key);
        }});
    }
    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        if (code != 2) return;
        Extras.listen(this);
        changed("info");
    }
    private void askPlace() {
        final android.widget.EditText in = field(t("Stadt, zum Beispiel Las Palmas", "City, such as Las Palmas"), android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS, App.prefs(this).getString("wxplace", null), 1);
        ask(new Sheet(this, t("Ort für das Wetter", "Place for the weather"), t("Die App fragt open-meteo.com nach diesem Ort und danach etwa alle 30 Minuten nach seinem Wetter.", "The app asks open-meteo.com for this place and then for its weather about every 30 minutes."))
                .add(in, 16)
                .button(t("Speichern", "Save"), true, new Runnable() { public void run() {
                    String name = in.getText().toString().trim();
                    if (name.isEmpty()) return;
                    Extras.place(MainActivity.this, name, new Extras.Found() { public void place(String found) {
                        if (isFinishing() || isDestroyed()) return;
                        if (found == null) say(t("Das ging nicht", "That didn't work"), t("Den Ort habe ich nicht gefunden. Prüfe die Schreibweise und die Internetverbindung.", "I couldn't find that place. Check the spelling and the internet connection."));
                        else changed("weather");
                    }});
                }})
                .button(t("Abbrechen", "Cancel"), false, null));
    }

    private void settings() {
        head(t("Einstellungen", "Settings"));
        LinearLayout l = tile();
        check(l, t("Rückdisplay anlassen", "Keep the rear display on"), t("Braucht mehr Akku", "Uses more battery"), "lit", false);
        check(l, t("Von selbst starten", "Start by itself"), t("Nach einem Neustart des Handys", "After the phone restarts"), "auto", true);
        check(l, t("Bildschirm füllen", "Fill the screen"), t("Sonst mit Rand", "Otherwise with borders"), "fill", true);
        check(l, t("Kamerabereich aussparen", "Keep the camera area clear"), null, "cut", false);
        check(l, t("Anderer Videoplayer", "Other video player"), t("Falls Videos schwarz bleiben", "If videos stay black"), "player", false);
        cycle = row(l, t("Hauptscreens durchwechseln", "Cycle through scenes"), t("Alle der Reihe nach", "All of them, one after another"), new Runnable() { public void run() {
            int[] steps = {0, 1, 5, 15, 30, 60};
            int at = 0;
            for (int i = 0; i < steps.length; i++) if (steps[i] == App.cycle(MainActivity.this)) at = i;
            App.prefs(MainActivity.this).edit().putInt("cycle", steps[(at + 1) % steps.length]).putLong("cycled", System.currentTimeMillis()).apply();
            changed("cycle");
        }});
        check(l, t("Nachtruhe", "Night mode"), t("In dieser Zeit bleibt das Rückdisplay schwarz", "The rear display stays black during these hours"), "night", false);
        nightFrom = row(l, t("Nachtruhe von", "Night mode from"), null, new Runnable() { public void run() { hour("nightfrom", App.nightFrom(MainActivity.this)); }});
        nightTo = row(l, t("Nachtruhe bis", "Night mode until"), null, new Runnable() { public void run() { hour("nightto", App.nightTo(MainActivity.this)); }});
        check(l, t("Nur aus meinem Ordner wechseln", "Cycle through my folder only"), t("So wird der Ordner zur Fotoschau", "Turns the folder into a photo slideshow"), "cyclefolder", false);
        rotate = row(l, t("Drehen", "Rotate"), null, new Runnable() { public void run() {
            App.prefs(MainActivity.this).edit().putInt("rot", (App.rotation(MainActivity.this) + 90) % 360).apply();
            changed("rot");
        }});
        row(l, t("Vorschau auf diesem Display", "Preview on this display"), null, new Runnable() { public void run() { preview(); }});
    }

    /** Antippen stellt eine Stunde weiter. */
    private void hour(String key, int now) {
        App.prefs(this).edit().putInt(key, (now + 1) % 24).apply();
        changed(key);
    }

    private void gestures() {
        head(t("Gesten hinten", "Rear gestures"));
        LinearLayout l = tile();
        gesture(l, t("Lange drücken", "Long press"), t("Hauptscreen wählen", "Choose a scene"));
        gesture(l, t("Tippen", "Tap"), t("Animation reagiert", "Animation reacts"));
        gesture(l, t("Doppelt tippen", "Double tap"), t("Display aus oder an", "Display off or on"));
        gesture(l, t("Seitlich wischen", "Swipe sideways"), t("Kamera", "Camera"));
        gesture(l, t("Nach oben wischen", "Swipe up"), t("Xiaomi-Anzeige", "Xiaomi's screen"));
        if (Inbox.built(this)) gesture(l, t("Musikkarte antippen", "Tap the music card"), t("Große Steuerung", "Large controls"));
        text(t("Dein Hauptscreen kommt zurück, sobald das Rückdisplay dunkel wird. Ist es dunkel, tippe zuerst doppelt darauf.",
                "Your scene comes back as soon as the rear display goes dark. If it is dark, double tap it first."));
    }
    private void gesture(LinearLayout l, String what, String effect) { row(l, what, null, Ui.label(this, effect, 15, Ui.GRAY, Fonts.plain(this)), null); }

    private void help() {
        head(t("Protokoll", "Log"));
        LinearLayout l = tile();
        row(l, t("Protokoll kopieren", "Copy log"), t("Für Fehlermeldungen, es bleibt auf dem Handy", "For bug reports, it stays on the phone"), new Runnable() { public void run() { copyLog(); }});
        row(l, t("Protokoll leeren", "Clear log"), null, new Runnable() { public void run() {
            App.clearLog();
            refresh();
            Toast.makeText(MainActivity.this, t("Protokoll geleert", "Log cleared"), Toast.LENGTH_SHORT).show();
        }});
        row(l, t("Protokoll ansehen", "View log"), null, new Runnable() { public void run() { log.setVisibility(log.getVisibility() == View.GONE ? View.VISIBLE : View.GONE); refresh(); }});
        log = text("");
        log.setTextSize(11);
        log.setTypeface(Typeface.MONOSPACE);
        log.setVisibility(View.GONE);
        TextView foot = add(Ui.label(this, "Rückdisplay " + VERSION + "\n" + t("Beta, inoffizielles Hobbyprojekt", "Beta, unofficial hobby project"), 13, Ui.GRAY, Fonts.plain(this)), 36);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, 0, 0, dp(32));
    }

    private void preview() { startActivity(new Intent(this, PreviewActivity.class)); }

    /** Sprache wechseln: Diese Seite entsteht neu, die Uhr hinten und die Mitteilung ziehen mit. */
    private void speak(String code) {
        String s = Lang.choice(code);
        App.prefs(this).edit().putString("lang", s).apply();
        Lang.use(s);
        App.log("Sprache: " + (code.equals("de") ? "Deutsch" : code.equals("es") ? "Spanisch" : "Englisch"));
        RearActivity.restyle();
        KeeperService.relabel();
        recreate();
    }

    // Kommen und Gehen

    /** Die Animation oben läuft nur, solange sie zu sehen ist. */
    private void animate() { phone.play(front && all.getScrollY() <= phone.getHeight() * 3 / 4); }
    @Override protected void onStart() { super.onStart(); front = true; animate(); }
    @Override protected void onStop() { super.onStop(); front = false; phone.rest(); Thumbs.trim(); }
    @Override protected void onDestroy() { super.onDestroy(); if (phone != null) phone.close(); }
    @Override protected void onResume() {
        super.onResume();
        App.logListener = soon;
        onScene = new Runnable() { public void run() { fillGallery(); }};
        Folder.onProgress = new Runnable() { public void run() { showBusy(Folder.progress); }};
        showBusy(Folder.progress);
        fillGallery();
        phone.restyle(); // vielleicht gerade auf der Seite für die Uhr geändert
        refresh();
        if (asked && Inbox.allowed(this)) { asked = false; changed("inbox"); }
        if (permits != null) marks();
        readFolder(true);
    }
    @Override protected void onPause() {
        super.onPause();
        App.logListener = null; onScene = null; Folder.onProgress = null;
        App.MAIN.removeCallbacks(refresh);
        due = false;
    }

    /** Alles, was sich ändern kann, auf den neuesten Stand bringen. */
    private void refresh() {
        boolean rear = App.rear(this) != null, runs = KeeperService.running();
        state.setText(!rear ? t("Kein Rückdisplay gefunden", "No rear display found") : runs ? t("Läuft auf dem Rückdisplay", "Running on the rear display") : t("Noch nicht auf dem Rückdisplay", "Not on the rear display yet"));
        start.setText(runs ? t("Neu starten", "Restart") : t("Auf Rückdisplay zeigen", "Show on rear display"));
        Ui.tone(start, !runs);
        start.setEnabled(rear);
        start.setAlpha(rear ? 1 : .4f);
        stop.setVisibility(runs ? View.VISIBLE : View.GONE);
        setup.setVisibility(Permits.all(this) ? View.GONE : View.VISIBLE);
        rotate.setText(App.rotation(this) + "°  ›");
        place.setText(App.prefs(this).getString("wxplace", "–") + "  ›");
        nightFrom.setText(App.nightFrom(this) + ":00  ›");
        nightTo.setText(App.nightTo(this) + ":00  ›");
        cycle.setText((App.cycle(this) == 0 ? t("Aus", "Off") : App.cycle(this) + " min") + "  ›");
        if (inbox != null) {
            boolean listens = Inbox.allowed(this);
            inboxInfo.setText(listens ? t("Läuft Musik, erscheint hinten eine Karte mit Cover und Tasten. Antippen vergrößert sie.",
                            "While music is playing, a card with cover and controls appears on the back. Tap it to enlarge it.")
                    : t("Zeigt über der Animation, was gerade läuft (Spotify und andere), dazu Anrufe, Timer, Navigation und neue Nachrichten. Dafür braucht die App den Zugriff auf Mitteilungen.",
                            "Shows what is playing (Spotify and others) on top of the animation, plus calls, timers, navigation and new messages. For that the app needs access to notifications."));
            inbox.setVisibility(listens ? View.GONE : View.VISIBLE);
        }
        if (log.getVisibility() == View.VISIBLE) log.setText(App.logText());
    }

    /** Ein anderer Hauptscreen oder eine Einstellung, die ihn verändert. */
    @Override void changed(String key) {
        if (key.equals("auto")) return;
        refresh();
        if (LOOKS.contains(key)) phone.show(now, true);
        if (KeeperService.running() && !KeeperService.refreshed()) show();
    }
    private void show() { startService(new Intent(this, KeeperService.class)); App.MAIN.postDelayed(refresh, 400); }

    // Hauptscreens

    /** Zuerst Eigenes, dann alle Hauptscreens in zwei Spalten. Neu entsteht nur, was sich geändert hat. */
    private void fillGallery() {
        List<Scene> all = Scene.all(this);
        StringBuilder ids = new StringBuilder(Folder.name(this)).append(Folder.chosen(this));
        for (Scene s : all) ids.append('\n').append(s.id);
        if (!shown.equals(ids.toString())) {
            shown = ids.toString();
            cards.clear();
            gallery.removeAllViews();
            boolean dir = Folder.chosen(this);
            Card file = card(new Icon(this, Icon.PLUS), t("Eigene Datei", "Your own file"), new Runnable() { public void run() { pick(); }});
            Card folder = card(new Icon(this, Icon.FOLDER), dir ? Folder.name(this) : t("Eigener Ordner", "Your own folder"), new Runnable() { public void run() { askFolder(); }});
            file.note(t("Video, Bild oder HTML", "Video, image or HTML"));
            folder.note(dir ? scenes() : t("Alles darin auf einmal", "Everything in it at once"));
            Card note = card(new Icon(this, Icon.PLUS), t("Text oder QR-Code", "Text or QR code"), new Runnable() { public void run() { askNote(null); }});
            note.note(t("Fest oder als Laufschrift", "Fixed or scrolling"));
            Card timers = card(new Icon(this, Icon.PLUS), t("Countdown und Timer", "Countdown and timer"), new Runnable() { public void run() { askTimers(); }});
            timers.note(t("Tage bis zu einem Datum, Intervalle", "Days until a date, intervals"));
            place(0, file);
            place(1, folder);
            place(2, note);
            place(3, timers);
            for (int i = 0; i < all.size(); i++) {
                final Scene s = all.get(i);
                ImageView picture = new ImageView(this);
                Thumbs.into(picture, s);
                Card c = card(picture, s.title(), new Runnable() { public void run() { choose(s); }});
                c.setOnLongClickListener(new View.OnLongClickListener() { public boolean onLongClick(View v) { askScene(s); return true; }});
                cards.put(s.id, c);
                place(i + 4, c);
            }
        }
        String before = now == null ? "" : now.id;
        now = Scene.current(this);
        for (Map.Entry<String, Card> e : cards.entrySet()) e.getValue().select(e.getKey().equals(now.id));
        if (!now.id.equals(before)) {
            phone.show(now, true);
            phone.setContentDescription("Rückdisplay, " + now.title() + t(". Antippen für die Vorschau", ". Tap for the preview"));
        }
        name.setText(now.title());
        fillClock();
    }
    private Card card(View inside, String title, final Runnable r) {
        Card c = new Card(this, inside, title, dp(20), dp(14), inside instanceof ImageView);
        c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { r.run(); }});
        Ui.press(c);
        return c;
    }
    private void place(int i, Card c) {
        int gap = dp(12), w = (getResources().getDisplayMetrics().widthPixels - 2 * dp(SIDE) - gap) / 2;
        LinearLayout row = i % 2 == 0 ? new LinearLayout(this) : (LinearLayout) gallery.getChildAt(i / 2);
        if (i % 2 == 0) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) p.topMargin = gap;
            gallery.addView(row, p);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, w * 596 / 976);
        if (i % 2 == 1) p.leftMargin = gap;
        row.addView(c, p);
    }

    private void choose(Scene s) {
        Scene.select(this, s);
        fillGallery();
        changed("scene");
    }

    /** Kachel mit einer Probe der Uhr, wie sie auf dem gewählten Hauptscreen aussieht. */
    private void fillClock() {
        Look l = Look.of(this, now);
        clock.removeAllViews();
        Card c = card(new Sample(this, l.style, l.ink, 1), t("Schrift, Farbe und Größe", "Font, color and size"), new Runnable() { public void run() { openClock(now); }});
        c.note(!l.show ? t("Ausgeblendet", "Hidden") : l.style.name() + ", " + (Look.single(this, now) ? t("nur für ", "only for ") + now.title() : t("für alle Hauptscreens", "for all scenes")));
        clock.addView(c, new FrameLayout.LayoutParams(-1, dp(132)));
    }
    private void openClock(Scene s) { startActivity(new Intent(this, ClockActivity.class).putExtra("scene", s.id)); }

    /** Lange auf einen Hauptscreen gedrückt. */
    private void askScene(final Scene s) {
        Sheet q = new Sheet(this, s.title(), s.folder ? t("Diese Szene kommt aus deinem Ordner. Lösche oder verschiebe die Datei dort, dann verschwindet sie auch hier.",
                "This scene comes from your folder. Delete or move the file there and it disappears here too.") : null);
        q.row(t("Auswählen", "Select"), Ui.TEXT, false, new Runnable() { public void run() { choose(s); }});
        q.row(t("Uhr dafür anpassen", "Customize its clock"), Ui.TEXT, false, new Runnable() { public void run() { openClock(s); }});
        if (Notes.stored(this, s.id) != null) q.row(t("Ändern", "Edit"), Ui.TEXT, false, new Runnable() { public void run() { change(s); }});
        if (s.own() && !s.folder) q.row(t("Entfernen", "Remove"), Ui.RED, false, new Runnable() { public void run() { askRemove(s); }});
        ask(q.button(t("Abbrechen", "Cancel"), false, null));
    }
    private void askRemove(final Scene s) {
        ask(new Sheet(this, s.title(), t("Aus der Auswahl entfernen? Deine Originaldatei bleibt erhalten.", "Remove it from the selection? Your original file is kept."))
                .button(t("Entfernen", "Remove"), true, new Runnable() { public void run() {
                    boolean active = Scene.current(MainActivity.this).id.equals(s.id);
                    Scene.remove(MainActivity.this, s);
                    fillGallery();
                    if (active) changed("scene");
                }}).button(t("Abbrechen", "Cancel"), false, null));
    }

    private void showBusy(String s) { busy.setText(s); busy.setVisibility(s.isEmpty() ? View.GONE : View.VISIBLE); }

    // Text, Laufschrift, QR-Code, Countdown und Timer als eigene Hauptscreens
    private android.widget.EditText field(String hint, int type, String text, int lines) {
        android.widget.EditText in = new android.widget.EditText(this);
        in.setTextSize(16);
        in.setTextColor(Ui.TEXT);
        in.setHintTextColor(Ui.GRAY);
        in.setHint(hint);
        in.setTypeface(Fonts.plain(this));
        in.setInputType(type);
        if (lines > 1) { in.setMinLines(2); in.setMaxLines(lines); in.setGravity(Gravity.TOP); } else in.setSingleLine(true);
        in.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(Notes.MAX)});
        in.setBackground(Ui.plate(Ui.LINE, dp(14)));
        in.setPadding(dp(14), dp(12), dp(14), dp(12));
        if (text != null) in.setText(text);
        return in;
    }
    /** Reihe mit Farben zum Antippen, der Regenbogenring steht für bunt. ink[0] ist die gewählte. */
    private LinearLayout inks(final int[] ink) {
        final LinearLayout l = new LinearLayout(this);
        String[] names = Lang.list("Weiß|Gelb|Orange|Rot|Violett|Blau|Grün|Bunt", "White|Yellow|Orange|Red|Purple|Blue|Green|Multicolor");
        for (int i = 0; i < Notes.INKS.length; i++) {
            final int k = i;
            Dot d = new Dot(this, Notes.INKS[i], names[i], new View.OnClickListener() { public void onClick(View v) {
                ink[0] = k;
                for (int j = 0; j < l.getChildCount(); j++) ((Dot) l.getChildAt(j)).select(j == k);
            }});
            d.select(i == ink[0]);
            l.addView(d, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return l;
    }
    private void askNote(final Scene old) {
        final String[] was = old == null ? null : Notes.stored(this, old.id);
        final int[] ink = {was == null ? 0 : Notes.ink(was)};
        final android.widget.EditText in = field(t("Text, Link oder WLAN-Daten", "Text, link or Wi-Fi details"), android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, was == null ? null : was[2], 5);
        ask(new Sheet(this, t("Text oder QR-Code", "Text or QR code"), t("Erscheint als eigener Hauptscreen, groß und ohne Uhr. Die Uhr kannst du dort wieder einschalten.",
                "Appears as a scene of its own, large and without the clock. You can turn the clock back on there."))
                .add(in, 16).add(inks(ink), 8)
                .button(t("Als Laufschrift zeigen", "Show as scrolling text"), true, new Runnable() { public void run() { makeNote(old, Notes.fields(Notes.RUN, ink[0], in.getText().toString().trim(), "", "", "")); }})
                .button(t("Als Text zeigen", "Show as text"), false, new Runnable() { public void run() { makeNote(old, Notes.fields(Notes.TEXT, ink[0], in.getText().toString().trim(), "", "", "")); }})
                .button(t("Als QR-Code zeigen", "Show as QR code"), false, new Runnable() { public void run() { makeNote(old, Notes.fields(Notes.QR, ink[0], in.getText().toString().trim(), "", "", "")); }})
                .button(t("Abbrechen", "Cancel"), false, null));
    }
    private void askTimers() {
        Sheet q = new Sheet(this, t("Countdown und Timer", "Countdown and timer"), null);
        q.row(t("Tage bis zu einem Datum", "Days until a date"), Ui.TEXT, false, new Runnable() { public void run() { askCount(null); }});
        q.row(t("Intervall-Timer", "Interval timer"), Ui.TEXT, false, new Runnable() { public void run() { askTimer(null); }});
        ask(q.button(t("Abbrechen", "Cancel"), false, null));
    }
    private void askCount(final Scene old) {
        final String[] was = old == null ? null : Notes.stored(this, old.id);
        final int[] ink = {was == null ? 1 : Notes.ink(was)};
        final android.widget.EditText what = field(t("Wofür, zum Beispiel Urlaub", "What for, such as holiday"), android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, was == null ? null : was[2], 1);
        final android.widget.EditText day = field(t("Datum, zum Beispiel 22/11/2027", "Date, such as 22/11/2027"), android.text.InputType.TYPE_CLASS_DATETIME | android.text.InputType.TYPE_DATETIME_VARIATION_DATE, was == null ? null : Notes.shown(was[3]), 1);
        ask(new Sheet(this, t("Tage bis zu einem Datum", "Days until a date"), t("Zeigt groß, wie viele Tage noch fehlen.", "Shows in large digits how many days are left."))
                .add(what, 16).add(day, 8).add(inks(ink), 8)
                .button(t("Speichern", "Save"), true, new Runnable() { public void run() {
                    String iso = Notes.date(day.getText().toString());
                    if (iso == null) { say(t("Das ging nicht", "That didn't work"), t("Bitte gib das Datum als Tag/Monat/Jahr ein, zum Beispiel 22/11/2027.", "Please enter the date as day/month/year, such as 22/11/2027.")); return; }
                    makeNote(old, Notes.fields(Notes.COUNT, ink[0], what.getText().toString().trim(), iso, "", ""));
                }})
                .button(t("Abbrechen", "Cancel"), false, null));
    }
    private void askTimer(final Scene old) {
        final String[] was = old == null ? null : Notes.stored(this, old.id);
        final int[] ink = {was == null ? 6 : Notes.ink(was)};
        int number = android.text.InputType.TYPE_CLASS_NUMBER;
        final android.widget.EditText work = field(t("Belastung in Sekunden", "Work in seconds"), number, was == null ? "30" : was[3], 1);
        final android.widget.EditText rest = field(t("Erholung in Sekunden", "Rest in seconds"), number, was == null ? "15" : was[4], 1);
        final android.widget.EditText rounds = field(t("Runden", "Rounds"), number, was == null ? "8" : was[5], 1);
        ask(new Sheet(this, t("Intervall-Timer", "Interval timer"), t("Belastung, Erholung und Runden. Hinten startet und pausiert ein Tippen.", "Work, rest and rounds. On the back, a tap starts and pauses it."))
                .add(Ui.label(this, t("Belastung in Sekunden", "Work in seconds"), 13, Ui.GRAY, Fonts.plain(this)), 16).add(work, 4)
                .add(Ui.label(this, t("Erholung in Sekunden", "Rest in seconds"), 13, Ui.GRAY, Fonts.plain(this)), 10).add(rest, 4)
                .add(Ui.label(this, t("Runden", "Rounds"), 13, Ui.GRAY, Fonts.plain(this)), 10).add(rounds, 4)
                .add(inks(ink), 8)
                .button(t("Speichern", "Save"), true, new Runnable() { public void run() {
                    int w = Notes.number(work.getText().toString(), 1, 3600), r = Notes.number(rest.getText().toString(), 0, 3600), n = Notes.number(rounds.getText().toString(), 1, 99);
                    if (w < 0 || r < 0 || n < 0) { say(t("Das ging nicht", "That didn't work"), t("Bitte gib ganze Zahlen ein: Sekunden bis 3600, Runden bis 99.", "Please enter whole numbers: seconds up to 3600, rounds up to 99.")); return; }
                    makeNote(old, Notes.fields(Notes.TIMER, ink[0], "", String.valueOf(w), String.valueOf(r), String.valueOf(n)));
                }})
                .button(t("Abbrechen", "Cancel"), false, null));
    }
    private void change(Scene s) {
        String[] f = Notes.stored(this, s.id);
        if (f == null) return;
        if (Notes.mode(f) == Notes.COUNT) askCount(s); else if (Notes.mode(f) == Notes.TIMER) askTimer(s); else askNote(s);
    }
    private void makeNote(Scene old, String[] f) {
        if (Notes.mode(f) <= Notes.RUN && f[2].isEmpty()) return;
        try {
            Scene s = old;
            if (old == null) s = Notes.make(this, f); else Notes.change(this, old, f);
            shown = ""; // auch der Name auf der Karte ist neu
            Scene.select(this, s);
            if (onScene != null) onScene.run();
            changed("scene");
        } catch (Exception e) {
            App.log("Eigener Hauptscreen: " + e);
            say(t("Das ging nicht", "That didn't work"), String.valueOf(e.getMessage()));
        }
    }

    // Eigener Ordner

    private String scenes() { int n = Folder.scenes(this).size(); return n + (n == 1 ? t(" Szene", " scene") : t(" Szenen", " scenes")); }

    private void askFolder() {
        if (!Folder.chosen(this)) {
            ask(new Sheet(this, t("Eigener Ordner", "Your own folder"), t("Zeige auf einen Ordner mit Videos, Bildern, GIFs oder HTML-Szenen. Alles darin erscheint in der Auswahl.\n\nDen Ordner „Download“ selbst erlaubt Android nicht, einen Ordner darin schon.",
                    "Point the app to a folder with videos, images, GIFs or HTML scenes. Everything in it appears in the selection.\n\nAndroid does not allow the “Download” folder itself, but a folder inside it works."))
                    .button(t("Ordner wählen", "Choose a folder"), true, new Runnable() { public void run() { pickFolder(); }}).button(t("Abbrechen", "Cancel"), false, null));
            return;
        }
        int left = Folder.left(this);
        Sheet q = new Sheet(this, Folder.name(this), scenes() + (left > 0 ? ". " + left + t(" ältere Dateien sind zu viel und fehlen in der Auswahl", " older files exceed the limit and are missing from the selection") : "")
                + t(". Neue Dateien erscheinen, sobald du die App öffnest oder hinten lange drückst.", ". New files appear when you open the app or long press on the back."));
        q.row(t("Neu einlesen", "Refresh"), Ui.TEXT, false, new Runnable() { public void run() { readFolder(false); }});
        q.row(t("Anderen Ordner wählen", "Choose another folder"), Ui.TEXT, false, new Runnable() { public void run() { pickFolder(); }});
        q.row(t("Ordner entfernen", "Remove folder"), Ui.RED, false, new Runnable() { public void run() { forgetFolder(); }});
        ask(q.button(t("Abbrechen", "Cancel"), false, null));
    }

    private void pickFolder() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                .putExtra("android.provider.extra.INITIAL_URI", Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADocuments"));
        try { startActivityForResult(i, FOLDER); }
        catch (ActivityNotFoundException e) { say(t("Das ging nicht", "That didn't work"), t("Auf diesem Handy lässt sich keine Ordnerauswahl öffnen.", "This phone can't open a folder picker.")); }
    }

    private void readFolder(final boolean quiet) {
        Folder.sync(this, quiet, new Folder.Done() { public void done(boolean changed, String problem) {
            if (changed) { shown = ""; if (onScene != null) onScene.run(); if (Scene.current(MainActivity.this).folder) changed("file"); }
            if (problem != null && !quiet) say(t("Ordner lässt sich nicht lesen", "The folder can't be read"), problem);
            else if (!quiet) Toast.makeText(MainActivity.this, scenes() + t(" im Ordner", " in the folder"), Toast.LENGTH_SHORT).show();
        }});
    }

    private void forgetFolder() {
        ask(new Sheet(this, t("Ordner entfernen?", "Remove the folder?"), t("Die Szenen verschwinden aus der Auswahl. Deine Dateien im Ordner bleiben unverändert.",
                "Its scenes disappear from the selection. Your files in the folder stay as they are."))
                .button(t("Entfernen", "Remove"), true, new Runnable() { public void run() {
                    boolean active = Scene.current(MainActivity.this).folder;
                    Folder.forget(MainActivity.this);
                    fillGallery();
                    if (active) changed("scene");
                }}).button(t("Abbrechen", "Cancel"), false, null));
    }

    // Dauerhaft einrichten

    private void onSetup() {
        Sheet q = new Sheet(this, t("Bitte alle drei erlauben", "Please allow all three"), t("Antippen öffnet die passende Seite in den Einstellungen. Geh danach einfach zurück.", "Tapping opens the right page in the settings. Then simply go back."));
        for (int i = 0; i < Permits.COUNT; i++) {
            final int k = i;
            q.row(permit(i), Ui.TEXT, true, new Runnable() { public void run() { Permits.open(MainActivity.this, k); }});
        }
        permits = ask(q.button(t("Schließen", "Close"), false, new Runnable() { public void run() { permits = null; }}));
    }
    private String permit(int i) { return (Permits.has(this, i) ? "✓   " : "○   ") + Permits.name(i); }
    /** Zurück aus den Einstellungen: Haken setzen oder fertig. */
    private void marks() {
        for (int i = 0; i < Permits.COUNT; i++) permits.rename(i, permit(i));
        if (!Permits.all(this)) return;
        permits.close();
        permits = null;
        Toast.makeText(this, t("Eingerichtet", "All set"), Toast.LENGTH_SHORT).show();
    }

    // Musik und Hinweise

    private void onInbox() {
        ask(new Sheet(this, t("Zugriff auf Mitteilungen", "Access to notifications"),
                t("Android gibt Titel und Tasten anderer Musik-Apps nur mit dieser Erlaubnis heraus. Die App kann damit alle Mitteilungen auf dem Handy lesen.\n\n"
                        + "Sie zeigt davon nur, was du hier einschaltest, speichert nichts und kann nichts verschicken, denn sie hat keinen Internetzugriff.\n\n"
                        + "Hinten kann jeder mitlesen. Von Nachrichten erscheinen deshalb nur App und Absender, außer du schaltest den Text ein.",
                        "Android only shares titles and controls of other music apps with this permission. It lets the app read all notifications on this phone.\n\n"
                        + "The app only shows what you turn on here, stores nothing and can't send anything, because it has no internet access.\n\n"
                        + "Anyone can read along on the back. Messages therefore only show app and sender, unless you turn their text on."))
                .button(t("Erlauben", "Allow"), true, new Runnable() { public void run() { openInbox(); }}).button(t("Abbrechen", "Cancel"), false, null));
    }
    private void openInbox() {
        ask(new Sheet(this, t("In den Einstellungen erlauben", "Allow it in the settings"),
                t("Schalte auf der nächsten Seite „Rückdisplay“ ein.\n\nMeldet Android „Eingeschränkte Einstellung“: Öffne Einstellungen, Apps, Rückdisplay, tippe oben rechts auf die drei Punkte und dann auf „Eingeschränkte Einstellungen zulassen“. Danach klappt es.",
                        "Turn on “Rückdisplay” on the next page.\n\nIf Android says “Restricted setting”: open Settings, Apps, Rückdisplay, tap the three dots at the top right and then “Allow restricted settings”. After that it works."))
                .button(t("Weiter", "Continue"), true, new Runnable() { public void run() {
                    asked = true;
                    String me = new ComponentName(MainActivity.this, Inbox.class).flattenToString();
                    try { startActivity(new Intent("android.settings.NOTIFICATION_LISTENER_DETAIL_SETTINGS").putExtra("android.provider.extra.NOTIFICATION_LISTENER_COMPONENT_NAME", me)); }
                    catch (Exception e) {
                        try { startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); }
                        catch (Exception e2) { App.log("Einstellungsseite: " + e2); say(t("Das ging nicht", "That didn't work"), t("Bitte suche in den Einstellungen nach „Benachrichtigungszugriff“.", "Please search the settings for “notification access”.")); }
                    }
                }}).button(t("Abbrechen", "Cancel"), false, null));
    }

    private void copyLog() {
        String s = Build.MODEL + ", Android " + Build.VERSION.RELEASE + ", " + Build.VERSION.INCREMENTAL + ", App " + VERSION
                + "\nErlaubt: " + Permits.state(this) + (Inbox.built(this) ? ", Mitteilungen " + Inbox.allowed(this) : ", ohne Musikkarte") + "\n" + App.logText();
        ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(t("Protokoll", "Log"), s));
        Toast.makeText(this, t("Kopiert", "Copied"), Toast.LENGTH_SHORT).show();
    }

    // Eigene Dateien

    private void pick() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"video/*", "image/*", "text/html"}).putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try { startActivityForResult(i, PICK); }
        catch (ActivityNotFoundException e) { Toast.makeText(this, t("Keine Dateiauswahl gefunden", "No file picker found"), Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int q, int r, Intent d) {
        if (r != RESULT_OK || d == null) return;
        if (q == FOLDER && d.getData() != null) {
            try { Folder.choose(this, d.getData()); }
            catch (Exception e) { App.log("Ordner: " + e); say(t("Das ging nicht", "That didn't work"), t("Dieser Ordner lässt sich nicht freigeben. Bitte nimm einen anderen.", "This folder can't be shared. Please pick another one.")); return; }
            fillGallery();
            readFolder(false);
            return;
        }
        if (q != PICK) return;
        final List<Uri> uris = new ArrayList<Uri>();
        ClipData c = d.getClipData();
        if (c != null) for (int i = 0; i < c.getItemCount(); i++) uris.add(c.getItemAt(i).getUri());
        else if (d.getData() != null) uris.add(d.getData());
        if (uris.isEmpty()) return;
        showBusy(t("Wird übernommen ...", "Adding ..."));
        new Thread() { public void run() {
            Scene last = null;
            final StringBuilder bad = new StringBuilder();
            for (Uri u : uris) {
                try {
                    last = FileImport.run(MainActivity.this, u, new FileImport.Progress() { public void at(final String s) { runOnUiThread(new Runnable() { public void run() { showBusy(s); }}); }});
                }
                catch (Exception e) {
                    String why = e.getMessage() != null ? e.getMessage() : e.toString();
                    App.log("Datei übernehmen: " + why);
                    bad.append(bad.length() > 0 ? "\n" : "").append(why);
                }
            }
            final Scene s = last;
            runOnUiThread(new Runnable() { public void run() {
                showBusy("");
                if (bad.length() > 0) say(t("Das ging nicht", "That didn't work"), bad.toString());
                if (s == null) { refresh(); return; }
                Scene.select(MainActivity.this, s);
                if (onScene != null) onScene.run(); // die Seite, die jetzt offen ist: Nach dem Drehen ist es eine neue
                changed("scene");
            }});
        }}.start();
    }
}
