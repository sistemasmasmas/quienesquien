package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Guarda en el celular las estadísticas del modo "contra la máquina".
 */
public final class Estadisticas {

    private static final String PREFS = "estadisticas";
    private static final String JUGADAS = "jugadas";
    private static final String GANADAS = "ganadas";
    private static final String RACHA = "racha";
    private static final String MEJOR_RACHA = "mejor_racha";
    private static final String MENOS_PREGUNTAS = "menos_preguntas";
    private static final String MEJOR_TIEMPO = "mejor_tiempo";
    private static final String SERIES_JUGADAS = "series_jugadas";
    private static final String SERIES_GANADAS = "series_ganadas";

    public final int jugadas, ganadas, racha, mejorRacha, menosPreguntas, mejorTiempoSeg, seriesJugadas, seriesGanadas;

    /** Qué récords se rompieron en la última partida. */
    public boolean nuevoRecordRacha, nuevoRecordPreguntas, nuevoRecordTiempo;

    private Estadisticas(SharedPreferences p) {
        jugadas = p.getInt(JUGADAS, 0);
        ganadas = p.getInt(GANADAS, 0);
        racha = p.getInt(RACHA, 0);
        mejorRacha = p.getInt(MEJOR_RACHA, 0);
        menosPreguntas = p.getInt(MENOS_PREGUNTAS, 0);
        mejorTiempoSeg = p.getInt(MEJOR_TIEMPO, 0);
        seriesJugadas = p.getInt(SERIES_JUGADAS, 0);
        seriesGanadas = p.getInt(SERIES_GANADAS, 0);
    }

    public int getPerdidas() {
        return jugadas - ganadas;
    }

    public int getPorcentajeVictorias() {
        return jugadas == 0 ? 0 : Math.round(ganadas * 100f / jugadas);
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static Estadisticas leer(Context c) {
        return new Estadisticas(prefs(c));
    }

    /**
     * Registra una partida terminada y devuelve las estadísticas actualizadas.
     *
     * @param preguntas cantidad de preguntas que hizo el jugador
     * @param segundos  duración de la partida
     */
    public static Estadisticas registrar(Context c, boolean gano, int preguntas, int segundos) {
        SharedPreferences p = prefs(c);
        Estadisticas antes = new Estadisticas(p);
        SharedPreferences.Editor e = p.edit();

        e.putInt(JUGADAS, antes.jugadas + 1);
        boolean recRacha = false, recPreg = false, recTiempo = false;

        if (gano) {
            int racha = antes.racha + 1;
            e.putInt(GANADAS, antes.ganadas + 1);
            e.putInt(RACHA, racha);
            if (racha > antes.mejorRacha) {
                e.putInt(MEJOR_RACHA, racha);
                recRacha = antes.mejorRacha > 0;
            }
            if (preguntas > 0 && (antes.menosPreguntas == 0 || preguntas < antes.menosPreguntas)) {
                e.putInt(MENOS_PREGUNTAS, preguntas);
                recPreg = antes.menosPreguntas > 0;
            }
            if (segundos > 0 && (antes.mejorTiempoSeg == 0 || segundos < antes.mejorTiempoSeg)) {
                e.putInt(MEJOR_TIEMPO, segundos);
                recTiempo = antes.mejorTiempoSeg > 0;
            }
        } else {
            e.putInt(RACHA, 0);
        }
        e.apply();

        Estadisticas despues = new Estadisticas(p);
        despues.nuevoRecordRacha = recRacha;
        despues.nuevoRecordPreguntas = recPreg;
        despues.nuevoRecordTiempo = recTiempo;
        return despues;
    }

    public static void registrarSerie(Context c, boolean gano) {
        SharedPreferences p = prefs(c);
        p.edit().putInt(SERIES_JUGADAS, p.getInt(SERIES_JUGADAS, 0) + 1)
                .putInt(SERIES_GANADAS, p.getInt(SERIES_GANADAS, 0) + (gano ? 1 : 0)).apply();
    }

    public static void reiniciar(Context c) {
        prefs(c).edit().clear().apply();
    }

    public static String formatoTiempo(int segundos) {
        if (segundos <= 0) return "-";
        return String.format(java.util.Locale.US, "%d:%02d", segundos / 60, segundos % 60);
    }
}
