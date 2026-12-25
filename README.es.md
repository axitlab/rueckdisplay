# Rückdisplay

*[Deutsche Fassung](README.md) · [English version](README.en.md)*

Tus propias animaciones, vídeos, imágenes y escenas HTML en la pantalla trasera del Xiaomi 18 Pro Max. **Sin root y sin depuración USB.** Solo usa internet si activas el tiempo. «Rückdisplay» significa pantalla trasera en alemán.

![Tres móviles vistos por detrás, cada uno con una escena distinta](bilder/kopf_en.jpg)

> **Beta, úsala bajo tu responsabilidad.** Proyecto de aficionado no oficial, sin relación con Xiaomi. El código, las animaciones y las imágenes se hicieron con IA (Claude). Solo se ha probado en un Xiaomi 18 Pro Max (versión UE); otros dispositivos no están probados.

Esta es una copia del proyecto original [Dustnator/Rueckdisplay](https://github.com/Dustnator/Rueckdisplay) a la que se le ha añadido el castellano.

## Funciones
- **12 escenas animadas** que reaccionan cuando las tocas
- **Tu propio contenido:** vídeos, imágenes, GIF y escenas HTML, de uno en uno o una carpeta entera
- **Un reloj a tu gusto:** 12 estilos, tus propias fuentes, cualquier color, además de tamaño, fecha y posición
- **Distinto para cada escena:** un aspecto para todas o uno propio para cada una
- Elige directamente detrás manteniendo pulsado
- Se inicia sola tras reiniciar el móvil
- Castellano, inglés y alemán; se cambia arriba a la derecha en la app
- **Añadido en esta copia:** letrero LED con texto en movimiento, texto fijo y código QR con color a elegir; cuenta atrás hasta una fecha; temporizador de intervalos; rotación automática de escenas y pase de fotos de tu carpeta; modo noche por horario; batería, próxima cita, pasos y el tiempo junto al reloj
- Solo si [la compilas tú](#tarjeta-de-música-y-avisos): una tarjeta de música con carátula y controles, además de llamadas, temporizadores y mensajes

![La app: página de inicio, selección de escenas, fuentes y elección libre de color](bilder/app_en.jpg)

## Instalación
1. Compila el APK (ver [Compilarla tú](#compilarla-tú)), instálalo y ábrelo. Los APK de **Releases** del proyecto original solo traen alemán e inglés.
2. Toca **Configurar de forma permanente** y permite las tres cosas. Si no, el reloj de Xiaomi puede volver cuando se apague la pantalla.
3. Elige una escena y toca **Mostrar en la pantalla trasera**.

Si la animación desaparece al cabo de un rato, elige **Sin restricciones** para la batería en la información de la app.

Un APK compilado por ti lleva otra firma, así que no se puede instalar encima del original: desinstala antes el original.

## Gestos en la parte trasera
| Gesto | Efecto |
|---|---|
| mantener pulsado | elegir escena |
| tocar | la animación reacciona |
| tocar dos veces | apagar o encender la pantalla |
| deslizar hacia un lado | cámara |
| deslizar hacia arriba | pantalla propia de Xiaomi |

## Reloj y fecha
En la app, en **Reloj y fecha**, o mantén pulsada una escena y elige **Ajustar su reloj**. La vista previa y la pantalla trasera cambian al momento mientras la animación sigue en marcha.

![Seis escenas, cada una con su fuente y su color](bilder/uhr_en.jpg)

- **Para todas o para una:** elige arriba si un cambio se aplica a todas las escenas o solo a la que se muestra.
- **Fuente propia:** toca **Fuente propia** y elige un archivo TTF u OTF. También valen archivos ZIP, por ejemplo los de [Google Fonts](https://fonts.google.com). La app ajusta sola el tamaño y la fecha. Mantén pulsada una de tus fuentes para quitarla.
- **Color propio:** el anillo arcoíris abre un campo de color. Debajo hay colores sacados de la imagen y una casilla para el valor exacto, como `#FFD492`.
- **A juego con el fondo:** tiñe suavemente el texto con el color que hay detrás del reloj y lo oscurece sobre imágenes claras. Para eso la app mira cada pocos segundos una imagen diminuta de su propia ventana y no guarda nada.

## Tus propias escenas
Pon un único archivo HTML en la carpeta que hayas elegido, por ejemplo [`szenen/Lavalampe.html`](szenen/Lavalampe.html). La pantalla tiene 976 × 596 píxeles, y las cámaras tapan unos 300 por la izquierda. Opcional en el `<head>`:

```html
<title>Mi título</title>
<meta name="uhr" content="oben">  <!-- reloj: oben = arriba, unten = abajo, aus = sin reloj -->
```

## Qué puede hacer la app
- Sin acceso a las notificaciones.
- Internet solo se usa para el tiempo, si lo activas: la app pide a open-meteo.com las coordenadas de la ciudad que escribas y después su tiempo. No envía nada más.
- El calendario y los pasos piden su permiso al activarlos; la app solo los lee para mostrarlos junto al reloj.
- Durante la configuración permites tres cosas: mostrarse sobre otras aplicaciones, abrir ventanas en segundo plano e inicio automático. La app las usa para devolver su ventana a la pantalla trasera (`KeeperService.java`). Puedes desactivar las tres en los ajustes.
- Copia tus archivos y fuentes a su propio almacenamiento. Tus originales no cambian.
- El registro y los informes de errores se quedan en tu móvil hasta que los copies tú. El registro está escrito en alemán. Échale un vistazo antes de compartirlo.

## Límites conocidos
- No aparece en la lista propia de Xiaomi; para eso haría falta root.
- Mientras usas la pantalla principal, el reloj de Xiaomi puede aparecer un instante al mirar la parte trasera. Tras reiniciar el móvil, la escena vuelve como muy tarde al segundo desbloqueo.
- Una actualización de HyperOS puede estropear la app en cualquier momento.

## Compilarla tú
Debian/Ubuntu:

```bash
sudo apt install default-jdk aapt dalvik-exchange zipalign apksigner libandroid-23-java zip
./build.sh && ./test.sh
```

Si no hay un `key.jks`, el script crea su propia clave. Las escenas incluidas salen de `scenes/*.js` mediante `python3 scenes/build.py`, y las fuentes, de originales con licencia libre mediante `fonts/build.py`. Los comentarios del código están en alemán. Los textos en castellano están en `src/de/rueckdisplay/app/Es.java`.

### Tarjeta de música y avisos
`./build.sh musik` añade una tarjeta sobre la animación: carátula, título y controles de Spotify y otras apps de música, además de llamadas, temporizadores, navegación y mensajes nuevos; cada cosa se puede desactivar.

Las versiones publicadas la dejan fuera a propósito: Android solo comparte los títulos y los controles de otras apps con **acceso a las notificaciones**, y Google Play Protect suele bloquear esos APK. Con ese permiso la app podría leer todas las notificaciones. Solo muestra lo que esté activado en los ajustes, no guarda nada y solo mira mientras hay algo en marcha detrás o en la vista previa (`Inbox.java`). De los mensajes solo aparecen la app y el remitente, salvo que actives el texto.

## Licencia
[MIT](LICENSE). Fuentes de la app y del reloj: [SIL OFL 1.1](assets/schriften/LIZENZ.txt).
