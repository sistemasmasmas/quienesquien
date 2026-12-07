package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;

import com.sistemasmas.quienesquien.service.MaquinaIA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Racha diaria (días seguidos jugando) y tres misiones por día con premio en monedas.
 * Las misiones del día son las mismas para todos (dependen del número de día).
 */
public final class Misiones {

    public static final int MAQUINA = 0, ONLINE = 1, DIARIO = 2;

    // id: emoji, texto, cuántas veces, premio
    private static final String[] EMOJI = {"🏆", "🏅", "😈", "💪", "🕵️", "⭐", "🌍", "🃏", "🎮"};
    private static final int[] TEXTO = {R.string.mision_ganar1, R.string.mision_ganar3, R.string.mision_dificil,
            R.string.mision_sin_salvavidas, R.string.mision_pocas, R.string.mision_diario, R.string.mision_online,
            R.string.mision_clasico, R.string.mision_jugar3};
    private static final int[] META = {1, 3, 1, 1, 1, 1, 1, 1, 3};
    private static final int[] PREMIO = {10, 20, 20, 10, 15, 10, 15, 15, 10};

    private Misiones() { }

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("misiones", 0);
    }

    /** Las 3 misiones de hoy (ids). */
    public static int[] deHoy() {
        int n = Diario.numeroDeHoy();
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < META.length; i++) ids.add(i);
        Collections.shuffle(ids, new Random(n * 7907L + 3));
        return new int[]{ids.get(0), ids.get(1), ids.get(2)};
    }

    public static String emoji(int id) { return EMOJI[id]; }
    public static int texto(int id) { return TEXTO[id]; }
    public static int meta(int id) { return META[id]; }
    public static int premio(int id) { return PREMIO[id]; }

    public static int progreso(Context c, int id) {
        return p(c).getInt("d" + Diario.numeroDeHoy() + "_" + id, 0);
    }

    public static int racha(Context c) {
        int ultimo = p(c).getInt("ultimoDia", -10);
        int hoy = Diario.numeroDeHoy();
        return ultimo >= hoy - 1 ? p(c).getInt("racha", 0) : 0;
    }

    public static int mejorRacha(Context c) {
        return p(c).getInt("mejorRacha", 0);
    }

    public static boolean jugoHoy(Context c) {
        return p(c).getInt("ultimoDia", -10) == Diario.numeroDeHoy();
    }

    /** Premio de la racha del día n (5, 10, 15 ... hasta 35). */
    public static int premioRacha(int dias) {
        return 5 * Math.min(Math.max(dias, 1), 7);
    }

    /**
     * Anota una partida terminada. Devuelve un texto con lo que se ganó (racha y misiones),
     * o vacío si no hubo nada nuevo.
     */
    /** Monedas que dio la última partida registrada (racha + misiones). */
    public static int ultimoPremio = 0;

    public static String registrarPartida(Context c, int tipo, boolean gano, int dificultad,
                                          boolean usoSalvavidas, int preguntas, boolean clasico) {
        StringBuilder aviso = new StringBuilder();
        ultimoPremio = 0;
        SharedPreferences.Editor e = p(c).edit();
        int hoy = Diario.numeroDeHoy();

        // Racha: primera partida del día
        if (!jugoHoy(c)) {
            int r = racha(c) + 1;
            int premio = premioRacha(r);
            e.putInt("racha", r).putInt("ultimoDia", hoy).putInt("mejorRacha", Math.max(r, mejorRacha(c)));
            Monedas.sumar(c, premio);
            ultimoPremio += premio;
            aviso.append(c.getString(R.string.racha_aviso, r, premio));
        }

        // Misiones
        for (int id : deHoy()) {
            boolean suma = false;
            switch (id) {
                case 0: case 1: suma = tipo == MAQUINA && gano; break;
                case 2: suma = tipo == MAQUINA && gano && dificultad == MaquinaIA.DIFICIL; break;
                case 3: suma = tipo == MAQUINA && gano && !usoSalvavidas; break;
                case 4: suma = gano && preguntas > 0 && preguntas <= 5; break;
                case 5: suma = tipo == DIARIO; break;
                case 6: suma = tipo == ONLINE; break;
                case 7: suma = gano && clasico; break;
                case 8: suma = true; break;
            }
            if (!suma) continue;
            String k = "d" + hoy + "_" + id;
            int antes = p(c).getInt(k, 0);
            if (antes >= META[id]) continue;
            e.putInt(k, antes + 1);
            if (antes + 1 >= META[id]) {
                Monedas.sumar(c, PREMIO[id]);
                ultimoPremio += PREMIO[id];
                if (aviso.length() > 0) aviso.append("\n");
                aviso.append(c.getString(R.string.mision_cumplida, EMOJI[id], PREMIO[id]));
            }
        }
        e.apply();
        return aviso.toString();
    }
}
