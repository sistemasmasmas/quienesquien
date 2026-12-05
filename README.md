# ¿Quién es Quién? — versión Android original (Java)

Proyecto Android Studio original de 2017 (Pablo / SistemasMas), actualizado para que compile con las herramientas actuales.

## Cómo conseguir el APK

Cada vez que se sube un cambio a esta rama (`android-java`), GitHub compila el juego solo:

1. Entrá a la pestaña **Releases** del repo (o directo a `releases/tag/ultima-version`).
2. Descargá `QuienEsQuien.apk` desde el celular e instalalo.

También queda como archivo adjunto en cada ejecución de la pestaña **Actions**.

## Qué se cambió respecto del original

- Proyecto pasado a Gradle 8 / Android Gradle Plugin 8 y AndroidX.
- Se quitó el login con Facebook y Google/Firebase (ya no funcionaba).
- Las librerías que ya no se pueden descargar (StyleableToast y Konfetti) se reemplazaron por versiones propias en `ui/`.
- La música de fondo ya no usa un Service (Android nuevo no lo permite al pasar a segundo plano).
- El español quedó como idioma por defecto; inglés e italiano siguen disponibles.

## Estructura

```
app/src/main/java/com/sistemasmas/quienesquien/
  activity/   Pantallas: ModosDeJuego (menú), Juego (vs. máquina), JuegoLibre, JuegoOnline
  bo/ dao/ dto/ enums/ service/   Personajes, preguntas y lógica de la máquina
  ui/         StyleableToast y ConfettiView (reemplazos propios)
app/src/main/res/   Pantallas (layout), imágenes (drawable), sonidos (raw), textos (values*)
```
