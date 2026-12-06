package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Cómo se bajan las fichas después de cada respuesta:
 *
 * AUTOMATICO: se bajan solas.
 * MANUAL:     "Asistido": las bajás vos, pero el juego solo te deja tocar las que corresponden.
 * CLASICO:    como en el juego de mesa: bajás (o levantás) la que quieras y nadie te corrige.
 */
public final class ModoFichas {

    public static final int AUTOMATICO = 0, MANUAL = 1, CLASICO = 2;
    private static final String PREF = "modo_fichas";

    private static final int[] TEXTOS = {R.string.fichas_automatico, R.string.fichas_manual, R.string.fichas_clasico};
    private static final int[] FONDOS = {R.drawable.button_states_verde, R.drawable.button_states_turquesa,
            R.drawable.button_states_rosa};

    private static final int[] AYUDAS = {R.string.fichas_automatico_ayuda, R.string.fichas_manual_ayuda,
            R.string.fichas_clasico_ayuda};
    private static final int[] COLORES = {R.color.verde, R.color.turquesa, R.color.rosa};

    private ModoFichas() { }

    /** Explicación corta de cómo funciona cada modo. */
    public static String ayuda(Context c, int m) {
        return c.getString(AYUDAS[m < 0 || m > 2 ? MANUAL : m]);
    }

    /** Cartel con la explicación del modo, del mismo color que su botón. */
    public static void explicar(Context c, int m, android.graphics.Typeface fuente, String extra) {
        if (m < 0 || m > 2) m = MANUAL;
        String t = c.getString(TEXTOS[m]) + ": " + ayuda(c, m) + (extra != null ? "\n" + extra : "");
        com.sistemasmas.quienesquien.ui.StyleableToast.Builder b =
                new com.sistemasmas.quienesquien.ui.StyleableToast.Builder(c)
                        .text(t)
                        .textColor(android.graphics.Color.WHITE)
                        .backgroundColor(androidx.core.content.ContextCompat.getColor(c, COLORES[m]))
                        .duration(android.widget.Toast.LENGTH_LONG);
        if (fuente != null) b.typeface(fuente);
        b.build().show();
    }

    public static int get(Context c) {
        SharedPreferences p = c.getSharedPreferences(Preferences.PREFS_NAME, 0);
        if (p.contains(PREF)) return p.getInt(PREF, MANUAL);
        // Compatibilidad con la opción vieja "giro automático"
        return p.getBoolean(Preferences.PREFS_GIRO, false) ? AUTOMATICO : MANUAL;
    }

    public static void set(Context c, int modo) {
        c.getSharedPreferences(Preferences.PREFS_NAME, 0).edit()
                .putInt(PREF, modo)
                .putBoolean(Preferences.PREFS_GIRO, modo == AUTOMATICO)
                .apply();
    }

    /** Fila "Bajar fichas" de Opciones: cada toque cambia Automático → Asistido → Clásico. */
    public static void configurarBoton(final Context c, final android.widget.Button boton,
                                       android.widget.TextView etiqueta, final android.graphics.Typeface fuente,
                                       final Runnable alTocar) {
        configurarBoton(c, boton, etiqueta, fuente, alTocar, true);
    }

    /** conCartel=false cuando la explicación ya se muestra en pantalla (sala online). */
    public static void configurarBoton(final Context c, final android.widget.Button boton,
                                       android.widget.TextView etiqueta, final android.graphics.Typeface fuente,
                                       final Runnable alTocar, final boolean conCartel) {
        if (boton == null) return;
        if (etiqueta != null) {
            etiqueta.setText(c.getString(R.string.fichas_titulo));
            if (fuente != null) etiqueta.setTypeface(fuente);
        }
        if (fuente != null) boton.setTypeface(fuente);
        pintar(c, boton, get(c));
        boton.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                int m = (get(c) + 1) % 3;
                set(c, m);
                pintar(c, boton, m);
                boton.setScaleX(0.8f);
                boton.setScaleY(0.8f);
                boton.animate().scaleX(1f).scaleY(1f).setDuration(250)
                        .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
                if (conCartel) explicar(c, m, fuente, null);
                if (alTocar != null) alTocar.run();
            }
        });
    }

    public static String nombre(Context c, int m) {
        return c.getString(TEXTOS[m < 0 || m > 2 ? MANUAL : m]);
    }

    /** En el online el modo lo elige quien crea la sala: se muestra pero no se puede cambiar. */
    public static void mostrarFijo(final Context c, android.widget.Button boton, android.widget.TextView etiqueta,
                                   final android.graphics.Typeface fuente, final int modo) {
        if (boton == null) return;
        if (etiqueta != null) {
            etiqueta.setText(c.getString(R.string.fichas_titulo));
            if (fuente != null) etiqueta.setTypeface(fuente);
        }
        if (fuente != null) boton.setTypeface(fuente);
        pintar(c, boton, modo);
        boton.setAlpha(0.75f);
        boton.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                explicar(c, modo, fuente, c.getString(R.string.online_fichas_fijas));
            }
        });
    }

    private static void pintar(Context c, android.widget.Button b, int m) {
        b.setText(c.getString(TEXTOS[m]));
        b.setBackgroundResource(FONDOS[m]);
    }
}
