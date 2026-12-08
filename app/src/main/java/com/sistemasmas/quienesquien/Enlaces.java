package com.sistemasmas.quienesquien;

/**
 * Links que se comparten. Todos pasan por una pagina chica (GitHub Pages) que abre la app
 * si esta instalada, o la ficha de Play si no.
 */
public final class Enlaces {

    public static final String PAQUETE = "com.sistemasmas.caraacara";
    public static final String PLAY = "https://play.google.com/store/apps/details?id=" + PAQUETE;
    private static final String WEB = "https://sistemasmasmas.github.io/quienesquien/";
    public static final String PRIVACIDAD = WEB + "privacidad.html";

    private Enlaces() { }

    /** Link para bajar / abrir el juego. */
    public static String app() {
        return WEB;
    }

    /** Link de desafio: une al amigo a la sala. */
    public static String sala(String codigo) {
        return WEB + "?s=" + codigo;
    }

    /** Link para cargar un tablero de fotos compartido. */
    public static String tablero(String codigo) {
        return WEB + "?t=" + codigo;
    }
}
