package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;

import com.sistemasmas.quienesquien.service.MaquinaIA;

/**
 * Monedas del jugador: se ganan ganando contra la máquina y se gastan en salvavidas.
 */
public final class Monedas {

    private static final String PREFS = "monedas";
    private static final String SALDO = "saldo";
    private static final String TOTAL_GANADO = "total_ganado";

    public static final int INICIALES = 30;       // regalo de bienvenida para probar el salvavidas
    public static final int COSTO_SALVAVIDAS = 15;
    public static final int PREMIO_SERIE = 10;

    private Monedas() { }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int saldo(Context c) {
        return prefs(c).getInt(SALDO, INICIALES);
    }

    public static int totalGanado(Context c) {
        return prefs(c).getInt(TOTAL_GANADO, 0);
    }

    public static void sumar(Context c, int cantidad) {
        SharedPreferences p = prefs(c);
        p.edit().putInt(SALDO, saldo(c) + cantidad)
                .putInt(TOTAL_GANADO, p.getInt(TOTAL_GANADO, 0) + cantidad).apply();
    }

    /** Descuenta si alcanza; devuelve true si se pudo pagar. */
    public static boolean gastar(Context c, int cantidad) {
        int s = saldo(c);
        if (s < cantidad) return false;
        prefs(c).edit().putInt(SALDO, s - cantidad).apply();
        return true;
    }

    /** Monedas por ganar una partida según la dificultad. */
    public static int premioPartida(int dificultad) {
        switch (dificultad) {
            case MaquinaIA.FACIL: return 5;
            case MaquinaIA.DIFICIL: return 20;
            default: return 10;
        }
    }
}
