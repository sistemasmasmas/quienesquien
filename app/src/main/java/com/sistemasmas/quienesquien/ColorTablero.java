package com.sistemasmas.quienesquien;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;

/**
 * Color de las fichas del tablero. Por ahora todos gratis; PRECIO queda listo por si
 * más adelante algunos se compran con monedas.
 */
public final class ColorTablero {

    private static final String PREF = "color_tablero";

    public static final int[] ARRIBA = {0xFF2ECC71, 0xFF3D7FE0, 0xFFE74C3C, 0xFFA569BD,
            0xFFFF9000, 0xFFFF5270, 0xFF11CBD7, 0xFF5D6D7E};
    public static final int[] SOMBRA = {0xFF27AE60, 0xFF2C62B5, 0xFFB83A2E, 0xFF8250A0,
            0xFFD97900, 0xFFD93F5B, 0xFF0EA3AD, 0xFF46535F};
    public static final int[] NOMBRES = {R.string.color_verde, R.string.color_azul, R.string.color_rojo,
            R.string.color_violeta, R.string.color_naranja, R.string.color_rosa, R.string.color_turquesa,
            R.string.color_gris};
    public static final int[] PRECIO = {0, 0, 0, 40, 40, 40, 60, 60};

    private ColorTablero() { }

    public static int get(Context c) {
        int i = c.getSharedPreferences(Preferences.PREFS_NAME, 0).getInt(PREF, 0);
        return i < 0 || i >= ARRIBA.length ? 0 : i;
    }

    public static void set(Context c, int i) {
        c.getSharedPreferences(Preferences.PREFS_NAME, 0).edit().putInt(PREF, i).apply();
    }

    private static GradientDrawable forma(int color, float radio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radio);
        return g;
    }

    /** Fondo de ficha (cara de arriba y borde de abajo más oscuro), con estado presionado. */
    public static Drawable ficha(Context c, int i) {
        float d = c.getResources().getDisplayMetrics().density;
        float radio = 15 * d;
        LayerDrawable normal = new LayerDrawable(new Drawable[]{forma(SOMBRA[i], radio), forma(ARRIBA[i], radio)});
        normal.setLayerInset(1, 0, 0, 0, (int) (6 * d));
        LayerDrawable apretada = new LayerDrawable(new Drawable[]{forma(ARRIBA[i], radio)});
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, apretada);
        s.addState(new int[]{}, normal);
        return s;
    }

    /** Pinta la ficha con el color elegido, sin cambiar su relleno interno. */
    public static void aplicar(View v) {
        if (v == null) return;
        int i = get(v.getContext());
        int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
        if (i == 0) v.setBackgroundResource(R.drawable.button_states_ficha_verde); // el verde de siempre
        else v.setBackground(ficha(v.getContext(), i));
        v.setPadding(l, t, r, b);
    }
}
