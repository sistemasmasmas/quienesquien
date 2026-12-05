package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.Intent;

/**
 * Partidas "al mejor de N" contra la máquina.
 *
 * El largo elegido (1, 3 o 5) se guarda en las preferencias; el marcador de la serie
 * en curso viaja de una partida a la siguiente dentro del Intent.
 */
public final class Serie {

    public static final String PREF = "serie";
    public static final String EXTRA_TOTAL = "serie_total";
    public static final String EXTRA_JUGADOR = "serie_jugador";
    public static final String EXTRA_MAQUINA = "serie_maquina";

    private static final int[] OPCIONES = {1, 3, 5};

    public final int total, jugador, maquina;

    public Serie(int total, int jugador, int maquina) {
        this.total = total;
        this.jugador = jugador;
        this.maquina = maquina;
    }

    /** Victorias necesarias para ganar la serie (2 de 3, 3 de 5). */
    public int necesarias() {
        return total / 2 + 1;
    }

    public boolean esSerie() {
        return total > 1;
    }

    public boolean terminada() {
        return jugador >= necesarias() || maquina >= necesarias();
    }

    public int numeroPartida() {
        return jugador + maquina + 1;
    }

    public Serie conResultado(boolean ganoJugador) {
        return new Serie(total, jugador + (ganoJugador ? 1 : 0), maquina + (ganoJugador ? 0 : 1));
    }

    public void guardarEn(Intent i) {
        i.putExtra(EXTRA_TOTAL, total);
        i.putExtra(EXTRA_JUGADOR, jugador);
        i.putExtra(EXTRA_MAQUINA, maquina);
    }

    /** Lee la serie del Intent; si no viene, arranca una nueva con el largo elegido. */
    public static Serie desde(Context c, Intent i) {
        if (i != null && i.hasExtra(EXTRA_TOTAL)) {
            return new Serie(i.getIntExtra(EXTRA_TOTAL, 1),
                    i.getIntExtra(EXTRA_JUGADOR, 0), i.getIntExtra(EXTRA_MAQUINA, 0));
        }
        return nueva(c);
    }

    public static Serie nueva(Context c) {
        return new Serie(getLargo(c), 0, 0);
    }

    public static int getLargo(Context c) {
        return c.getSharedPreferences(Preferences.PREFS_NAME, 0).getInt(PREF, 1);
    }

    public static void setLargo(Context c, int n) {
        c.getSharedPreferences(Preferences.PREFS_NAME, 0).edit().putInt(PREF, n).apply();
    }

    public static String nombre(Context c, int largo) {
        if (largo <= 1) return c.getString(R.string.serie_unica);
        return c.getString(R.string.serie_mejor_de, largo);
    }

    /** Fila "Partidas" en Opciones: cada toque cambia Única → Al mejor de 3 → Al mejor de 5. */
    public static void configurarBoton(final Context c, final android.widget.Button boton,
                                       android.widget.TextView etiqueta, android.graphics.Typeface fuente,
                                       final Runnable alTocar) {
        if (boton == null) return;
        if (fuente != null) {
            boton.setTypeface(fuente);
            if (etiqueta != null) etiqueta.setTypeface(fuente);
        }
        boton.setText(nombre(c, getLargo(c)));
        boton.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                int actual = getLargo(c), siguiente = OPCIONES[0];
                for (int k = 0; k < OPCIONES.length; k++) {
                    if (OPCIONES[k] == actual) siguiente = OPCIONES[(k + 1) % OPCIONES.length];
                }
                setLargo(c, siguiente);
                boton.setText(nombre(c, siguiente));
                boton.setScaleX(0.8f);
                boton.setScaleY(0.8f);
                boton.animate().scaleX(1f).scaleY(1f).setDuration(250)
                        .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
                if (alTocar != null) alTocar.run();
            }
        });
    }
}
