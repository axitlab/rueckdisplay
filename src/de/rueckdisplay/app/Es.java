package de.rueckdisplay.app;

import java.util.HashMap;

/**
 * Spanische Fassung (Castellano). Schlüssel ist der englische Text aus Lang.of(deutsch, englisch),
 * damit die Aufrufe im übrigen Code unverändert bleiben. Fehlt ein Eintrag, erscheint der englische Text.
 */
final class Es {
    private static final HashMap<String, String> M = new HashMap<>();

    static String of(String en) { String s = M.get(en); return s == null ? en : s; }

    private static void p(String en, String es) { M.put(en, es); }

    static {
        p("Clock and date",
          "Reloj y fecha");
        p("Back, clock and date",
          "Atrás, reloj y fecha");
        p("For all",
          "Para todas");
        p("Only “",
          "Solo «");
        p("”",
          "»");
        p("Everything here applies to this scene only.",
          "Todo lo de aquí se aplica solo a esta escena.");
        p("Everything here applies to every scene without its own look.",
          "Todo lo de aquí se aplica a cada escena que no tenga su propio aspecto.");
        p("This scene hides the clock.",
          "Esta escena oculta el reloj.");
        p("Font",
          "Fuente");
        p("Long press one of your fonts to remove it.",
          "Mantén pulsada una de tus fuentes para quitarla.");
        p("Color",
          "Color");
        p("Match the background",
          "A juego con el fondo");
        p("Gently follows the picture behind it",
          "Sigue suavemente la imagen que hay detrás");
        p("Size",
          "Tamaño");
        p("Date",
          "Fecha");
        p("Position",
          "Posición");
        p("Show",
          "Mostrar");
        p("Time and date",
          "Hora y fecha");
        p("Also while dimmed",
          "También con la pantalla atenuada");
        p("Always applies to all scenes",
          "Se aplica siempre a todas las escenas");
        p("Your own font",
          "Fuente propia");
        p("Remove this font? Scenes that use it go back to the light one.",
          "¿Quitar esta fuente? Las escenas que la usan vuelven a la fina.");
        p("Remove",
          "Quitar");
        p("Cancel",
          "Cancelar");
        p("That didn't work",
          "No ha funcionado");
        p("No file picker found.",
          "No se ha encontrado ningún selector de archivos.");
        p("Which font?",
          "¿Qué fuente?");
        p("Reading the font ...",
          "Leyendo la fuente ...");
        p("Own color ",
          "Color propio ");
        p("Pick any color",
          "Elegir cualquier color");
        p(" · charging",
          " · cargando");
        p("keeps crashing",
          "se bloquea una y otra vez");
        p("no picture",
          "sin imagen");
        p("The phone can't play this video here.",
          "El móvil no puede reproducir este vídeo aquí.");
        p("The phone can't show this scene here.",
          "El móvil no puede mostrar esta escena aquí.");
        p("\nReason: ",
          "\nMotivo: ");
        p("The app crashed",
          "La app se ha bloqueado");
        p("Please copy the report and include it when you report the problem. Otherwise it stays on the phone.",
          "Copia el informe y adjúntalo cuando avises del error. Si no, se queda en el móvil.");
        p("Copy report",
          "Copiar informe");
        p("Report",
          "Informe");
        p("Copied",
          "Copiado");
        p("Continue",
          "Continuar");
        p("Call: ",
          "Llamada: ");
        p("Timer until ",
          "Temporizador hasta ");
        p(" steps",
          " pasos");
        p("File",
          "Archivo");
        p(": Not enough free storage.",
          ": No hay suficiente espacio libre.");
        p(": The file can't be opened.",
          ": El archivo no se puede abrir.");
        p(": The file is empty.",
          ": El archivo está vacío.");
        p(": I don't know this format (",
          ": No conozco este formato (");
        p(": Saving didn't work.",
          ": No se ha podido guardar.");
        p("Folder",
          "Carpeta");
        p("I no longer have access to the folder. Please choose it again.",
          "Ya no tengo acceso a la carpeta. Vuelve a elegirla.");
        p("The folder can't be read. Please choose it again.",
          "La carpeta no se puede leer. Vuelve a elegirla.");
        p("Reading the folder ...",
          "Leyendo la carpeta ...");
        p("New message",
          "Mensaje nuevo");
        p("Rear display active",
          "Pantalla trasera activa");
        p("Rückdisplay is active",
          "Rückdisplay está activo");
        p("Long press on the back: choose a scene",
          "Mantén pulsado detrás: elegir escena");
        p("Xiaomi's screen",
          "Pantalla de Xiaomi");
        p("Stop",
          "Detener");
        p("Light",
          "Fina");
        p("Bold",
          "Gruesa");
        p("Soft",
          "Suave");
        p("Narrow",
          "Estrecha");
        p("Elegant",
          "Elegante");
        p("Handwriting",
          "Manuscrita");
        p("Future",
          "Futuro");
        p("Dots",
          "Puntos");
        p("Pixel",
          "Píxel");
        p("Digital",
          "Digital");
        p("Neon",
          "Neón");
        p("Outline",
          "Contorno");
        p("White|Cream|Gold|Orange|Coral|Pink|Lilac|Ice blue|Mint|Lime",
          "Blanco|Crema|Oro|Naranja|Coral|Rosa|Lila|Azul hielo|Menta|Lima");
        p("Small|Medium|Large",
          "Pequeño|Mediano|Grande");
        p("Normal|Long|Short|None",
          "Normal|Larga|Corta|Sin fecha");
        p("Per scene|Top|Bottom",
          "Según la escena|Arriba|Abajo");
        p("Choose a scene",
          "Elegir escena");
        p("Long press a scene to customize its clock or to remove it.",
          "Mantén pulsada una escena para ajustar su reloj o quitarla.");
        p("One more step",
          "Un paso más");
        p("Allow three things and your scene comes back by itself, even after the display turns off.",
          "Permite tres cosas y tu escena volverá sola, incluso después de apagarse la pantalla.");
        p("Set up permanently",
          "Configurar de forma permanente");
        p("Music and notices",
          "Música y avisos");
        p("Allow access",
          "Permitir acceso");
        p("Show and control music",
          "Mostrar y controlar la música");
        p("Calls, timers and navigation",
          "Llamadas, temporizadores y navegación");
        p("Briefly show new messages",
          "Mostrar un momento los mensajes nuevos");
        p("App and sender only",
          "Solo app y remitente");
        p("Also show the message text",
          "También el texto de los mensajes");
        p("Anyone can read along on the back",
          "Detrás puede leerlo cualquiera");
        p("Info by the clock",
          "Datos junto al reloj");
        p("Battery level",
          "Nivel de batería");
        p("Also while charging",
          "También mientras carga");
        p("Next calendar event",
          "Próxima cita del calendario");
        p("From your calendar. Anyone can read along on the back",
          "De tu calendario. Detrás puede leerlo cualquiera");
        p("Steps today",
          "Pasos de hoy");
        p("Counts while the app is running",
          "Cuenta mientras la app está en marcha");
        p("Weather",
          "El tiempo");
        p("Needs internet and comes from open-meteo.com",
          "Necesita internet y viene de open-meteo.com");
        p("Place for the weather",
          "Lugar para el tiempo");
        p("City, such as Las Palmas",
          "Ciudad, por ejemplo Las Palmas");
        p("The app asks open-meteo.com for this place and then for its weather about every 30 minutes.",
          "La app pregunta a open-meteo.com por este lugar y después, cada 30 minutos más o menos, por su tiempo.");
        p("Save",
          "Guardar");
        p("I couldn't find that place. Check the spelling and the internet connection.",
          "No he encontrado ese lugar. Revisa cómo está escrito y la conexión a internet.");
        p("Settings",
          "Ajustes");
        p("Keep the rear display on",
          "Mantener encendida la pantalla trasera");
        p("Uses more battery",
          "Gasta más batería");
        p("Start by itself",
          "Iniciar automáticamente");
        p("After the phone restarts",
          "Tras reiniciar el móvil");
        p("Fill the screen",
          "Llenar la pantalla");
        p("Otherwise with borders",
          "Si no, con bordes");
        p("Keep the camera area clear",
          "Dejar libre la zona de la cámara");
        p("Other video player",
          "Otro reproductor de vídeo");
        p("If videos stay black",
          "Si los vídeos se quedan en negro");
        p("Cycle through scenes",
          "Rotar las escenas");
        p("All of them, one after another",
          "Todas, una tras otra");
        p("Night mode",
          "Modo noche");
        p("The rear display stays black during these hours",
          "La pantalla trasera se queda en negro en ese horario");
        p("Night mode from",
          "Modo noche desde");
        p("Night mode until",
          "Modo noche hasta");
        p("Cycle through my folder only",
          "Rotar solo mi carpeta");
        p("Turns the folder into a photo slideshow",
          "Convierte la carpeta en un pase de fotos");
        p("Rotate",
          "Girar");
        p("Preview on this display",
          "Vista previa en esta pantalla");
        p("Rear gestures",
          "Gestos en la parte trasera");
        p("Long press",
          "Mantener pulsado");
        p("Tap",
          "Tocar");
        p("Animation reacts",
          "La animación reacciona");
        p("Double tap",
          "Tocar dos veces");
        p("Display off or on",
          "Apagar o encender la pantalla");
        p("Swipe sideways",
          "Deslizar hacia un lado");
        p("Camera",
          "Cámara");
        p("Swipe up",
          "Deslizar hacia arriba");
        p("Tap the music card",
          "Tocar la tarjeta de música");
        p("Large controls",
          "Controles grandes");
        p("Your scene comes back as soon as the rear display goes dark. If it is dark, double tap it first.",
          "Tu escena vuelve en cuanto la pantalla trasera se apaga. Si está apagada, tócala antes dos veces.");
        p("Log",
          "Registro");
        p("Copy log",
          "Copiar registro");
        p("For bug reports, it stays on the phone",
          "Para avisar de errores; se queda en el móvil");
        p("Clear log",
          "Vaciar registro");
        p("Log cleared",
          "Registro vaciado");
        p("View log",
          "Ver registro");
        p("Beta, unofficial hobby project",
          "Beta, proyecto de aficionado no oficial");
        p("No rear display found",
          "No se ha encontrado pantalla trasera");
        p("Running on the rear display",
          "Activo en la pantalla trasera");
        p("Not on the rear display yet",
          "Aún no está en la pantalla trasera");
        p("Restart",
          "Reiniciar");
        p("Show on rear display",
          "Mostrar en la pantalla trasera");
        p("Off",
          "Desactivado");
        p("While music is playing, a card with cover and controls appears on the back. Tap it to enlarge it.",
          "Cuando suena música, detrás aparece una tarjeta con la carátula y los controles. Tócala para ampliarla.");
        p("Shows what is playing (Spotify and others) on top of the animation, plus calls, timers, navigation and new messages. For that the app needs access to notifications.",
          "Muestra sobre la animación lo que está sonando (Spotify y otras), además de llamadas, temporizadores, navegación y mensajes nuevos. Para eso la app necesita acceso a las notificaciones.");
        p("Your own file",
          "Archivo propio");
        p("Your own folder",
          "Carpeta propia");
        p("Video, image or HTML",
          "Vídeo, imagen o HTML");
        p("Everything in it at once",
          "Todo su contenido de una vez");
        p("Text or QR code",
          "Texto o código QR");
        p("Fixed or scrolling",
          "Fijo o en movimiento");
        p("Countdown and timer",
          "Cuenta atrás y temporizador");
        p("Days until a date, intervals",
          "Días hasta una fecha, intervalos");
        p(". Tap for the preview",
          ". Toca para ver la vista previa");
        p("Font, color and size",
          "Fuente, color y tamaño");
        p("Hidden",
          "Oculto");
        p("only for ",
          "solo para ");
        p("for all scenes",
          "para todas las escenas");
        p("This scene comes from your folder. Delete or move the file there and it disappears here too.",
          "Esta escena viene de tu carpeta. Borra o mueve el archivo allí y desaparecerá también de aquí.");
        p("Select",
          "Seleccionar");
        p("Customize its clock",
          "Ajustar su reloj");
        p("Edit",
          "Editar");
        p("Remove it from the selection? Your original file is kept.",
          "¿Quitarla de la selección? Tu archivo original se conserva.");
        p("White|Yellow|Orange|Red|Purple|Blue|Green|Multicolor",
          "Blanco|Amarillo|Naranja|Rojo|Morado|Azul|Verde|Multicolor");
        p("Text, link or Wi-Fi details",
          "Texto, enlace o datos del wifi");
        p("Appears as a scene of its own, large and without the clock. You can turn the clock back on there.",
          "Aparece como una escena propia, en grande y sin reloj. Puedes volver a activar el reloj en ella.");
        p("Show as scrolling text",
          "Mostrar como texto en movimiento");
        p("Show as text",
          "Mostrar como texto");
        p("Show as QR code",
          "Mostrar como código QR");
        p("Days until a date",
          "Días hasta una fecha");
        p("Interval timer",
          "Temporizador de intervalos");
        p("What for, such as holiday",
          "Para qué, por ejemplo vacaciones");
        p("Date, such as 22/11/2027",
          "Fecha, por ejemplo 22/11/2027");
        p("Shows in large digits how many days are left.",
          "Muestra en grande cuántos días faltan.");
        p("Please enter the date as day/month/year, such as 22/11/2027.",
          "Escribe la fecha como día/mes/año, por ejemplo 22/11/2027.");
        p("Work in seconds",
          "Trabajo en segundos");
        p("Rest in seconds",
          "Descanso en segundos");
        p("Rounds",
          "Rondas");
        p("Work, rest and rounds. On the back, a tap starts and pauses it.",
          "Trabajo, descanso y rondas. Detrás, un toque lo inicia y lo pausa.");
        p("Please enter whole numbers: seconds up to 3600, rounds up to 99.",
          "Escribe números enteros: segundos hasta 3600, rondas hasta 99.");
        p(" scene",
          " escena");
        p(" scenes",
          " escenas");
        p("Point the app to a folder with videos, images, GIFs or HTML scenes. Everything in it appears in the selection.\n\nAndroid does not allow the “Download” folder itself, but a folder inside it works.",
          "Indica a la app una carpeta con vídeos, imágenes, GIF o escenas HTML. Todo su contenido aparece en la selección.\n\nAndroid no permite la carpeta «Download» en sí, pero una carpeta dentro de ella sí funciona.");
        p("Choose a folder",
          "Elegir carpeta");
        p(" older files exceed the limit and are missing from the selection",
          " archivos más antiguos superan el límite y no aparecen en la selección");
        p(". New files appear when you open the app or long press on the back.",
          ". Los archivos nuevos aparecen al abrir la app o al mantener pulsado detrás.");
        p("Refresh",
          "Volver a leer");
        p("Choose another folder",
          "Elegir otra carpeta");
        p("Remove folder",
          "Quitar carpeta");
        p("This phone can't open a folder picker.",
          "En este móvil no se puede abrir un selector de carpetas.");
        p("The folder can't be read",
          "La carpeta no se puede leer");
        p(" in the folder",
          " en la carpeta");
        p("Remove the folder?",
          "¿Quitar la carpeta?");
        p("Its scenes disappear from the selection. Your files in the folder stay as they are.",
          "Sus escenas desaparecen de la selección. Tus archivos de la carpeta no cambian.");
        p("Please allow all three",
          "Permite las tres");
        p("Tapping opens the right page in the settings. Then simply go back.",
          "Al tocar se abre la página correspondiente de los ajustes. Después solo tienes que volver atrás.");
        p("Close",
          "Cerrar");
        p("All set",
          "Configurado");
        p("Access to notifications",
          "Acceso a las notificaciones");
        p("Android only shares titles and controls of other music apps with this permission. It lets the app read all notifications on this phone.\n\nThe app only shows what you turn on here, stores nothing and can't send anything, because it has no internet access.\n\nAnyone can read along on the back. Messages therefore only show app and sender, unless you turn their text on.",
          "Android solo comparte los títulos y los controles de otras apps de música con este permiso. Con él, la app puede leer todas las notificaciones del móvil.\n\nLa app solo muestra lo que actives aquí, no guarda nada y no puede enviar nada, porque no tiene acceso a internet.\n\nDetrás puede leerlo cualquiera. Por eso de los mensajes solo aparecen la app y el remitente, salvo que actives el texto.");
        p("Allow",
          "Permitir");
        p("Allow it in the settings",
          "Permítelo en los ajustes");
        p("Turn on “Rückdisplay” on the next page.\n\nIf Android says “Restricted setting”: open Settings, Apps, Rückdisplay, tap the three dots at the top right and then “Allow restricted settings”. After that it works.",
          "Activa «Rückdisplay» en la página siguiente.\n\nSi Android indica «Ajuste restringido»: abre Ajustes, Aplicaciones, Rückdisplay, toca los tres puntos de arriba a la derecha y luego «Permitir ajustes restringidos». Después ya funciona.");
        p("Please search the settings for “notification access”.",
          "Busca «acceso a notificaciones» en los ajustes.");
        p("No file picker found",
          "No se ha encontrado ningún selector de archivos");
        p("This folder can't be shared. Please pick another one.",
          "Esta carpeta no se puede compartir. Elige otra.");
        p("Adding ...",
          "Añadiendo ...");
        p("Color value",
          "Valor del color");
        p("From the picture",
          "De la imagen");
        p("Color from the picture ",
          "Color de la imagen ");
        p("Countdown",
          "Cuenta atrás");
        p("day",
          "día");
        p("days",
          "días");
        p("Today!",
          "¡Hoy!");
        p("Tap to start",
          "Toca para empezar");
        p("Paused",
          "Pausa");
        p("Work",
          "Trabajo");
        p("Rest",
          "Descanso");
        p("Finished",
          "Fin");
        p("Music: ",
          "Música: ");
        p(": This is not a font with digits. TTF, OTF and ZIP work.",
          ": No es una fuente con cifras. Valen TTF, OTF o ZIP.");
        p(": The ZIP file is damaged.",
          ": El archivo ZIP está dañado.");
        p(": There is no suitable font in it.",
          ": No contiene ninguna fuente adecuada.");
        p("The file can't be opened.",
          "El archivo no se puede abrir.");
        p(": The file is too large.",
          ": El archivo es demasiado grande.");
        p("Display over other apps",
          "Mostrar sobre otras aplicaciones");
        p("Open new windows while running in the background",
          "Abrir nuevas ventanas mientras se ejecuta en segundo plano");
        p("I can't read this image format",
          "No puedo leer este formato de imagen");
        p("Tap the display to see how the animation reacts.",
          "Toca la pantalla para ver cómo reacciona la animación.");
        p("Done",
          "Listo");
        p("Long press: choose a scene",
          "Mantén pulsado: elegir escena");
        p("Clear",
          "Despejado");
        p("Partly cloudy",
          "Nubes y claros");
        p("Overcast",
          "Nublado");
        p("Fog",
          "Niebla");
        p("Drizzle",
          "Llovizna");
        p("Snow",
          "Nieve");
        p("Thunderstorm",
          "Tormenta");
        p("Showers",
          "Chubascos");
        p("Rain",
          "Lluvia");
        p("Fox",
          "Zorro");
        p("Jellyfish",
          "Medusas");
        p("Star flight",
          "Vuelo estelar");
        p("Shooting stars",
          "Estrellas fugaces");
        p("Galaxy",
          "Galaxia");
        p("Silk ribbon",
          "Cinta de seda");
        p("Northern lights",
          "Aurora boreal");
        p("Winter night",
          "Noche de invierno");
        p("Fireworks",
          "Fuegos artificiales");
        p("Sky whale",
          "Ballena celeste");
        p("Neon drive",
          "Viaje de neón");
        p("Enchanted forest",
          "Bosque encantado");
        p("Own file",
          "Archivo propio");
        p("on",
          "activado");
        p("off",
          "desactivado");
        p(", selected",
          ", seleccionado");
    }

    private Es() {}
}
