package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.Intent;

/** Música de fondo para las pantallas que no son de juego (Mi tablero, Online...). */
public final class Musica {

    private Musica() { }

    private static boolean prendida(Context c) {
        return c.getApplicationContext().getSharedPreferences(Preferences.PREFS_NAME, 0)
                .getInt(Preferences.PREFS_MUSICA, EstadoSonido.MUSICA_ON) == EstadoSonido.MUSICA_ON;
    }

    private static void enviar(Context c, int accion) {
        if (!prendida(c)) return;
        Intent i = new Intent(c, AudioService.class);
        i.putExtra("action", accion);
        AudioService.send(c.getApplicationContext(), i);
    }

    public static void seguir(Context c) {
        enviar(c, AudioService.START);
    }

    public static void pausar(Context c) {
        enviar(c, AudioService.PAUSE);
    }
}
