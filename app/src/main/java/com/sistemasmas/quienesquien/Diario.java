package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.Random;

/**
 * Personaje del día: el mismo tablero y el mismo personaje para todos los jugadores ese día.
 * Se juega una vez por día y el resultado se comparte con emojis.
 */
public final class Diario {

    private static final String PREFS = "diario";
    /** 7 de diciembre de 2026 = desafío #1 */
    private static final int ANIO = 2026, MES = Calendar.DECEMBER, DIA = 7;

    private Diario() { }

    public static int numeroDeHoy() {
        Calendar hoy = Calendar.getInstance();
        Calendar inicio = Calendar.getInstance();
        inicio.set(ANIO, MES, DIA, 0, 0, 0);
        inicio.set(Calendar.MILLISECOND, 0);
        Calendar h = (Calendar) hoy.clone();
        h.set(Calendar.HOUR_OF_DAY, 12);
        inicio.set(Calendar.HOUR_OF_DAY, 12);
        long dias = Math.round((h.getTimeInMillis() - inicio.getTimeInMillis()) / 86400000.0);
        return (int) Math.max(1, dias + 1);
    }

    public static long semillaTablero(int n) {
        return 900000L + n * 7919L;
    }

    /** Personaje secreto del día (lugar 1..24 del tablero). */
    public static int personajeSecreto(int n) {
        return 1 + new Random(n * 104729L + 17).nextInt(24);
    }

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREFS, 0);
    }

    /** -1 si no lo jugó; si no, la cantidad de preguntas (ganado) o 100+preguntas (perdido). */
    public static int resultado(Context c, int n) {
        return p(c).getInt("r" + n, -1);
    }

    public static boolean jugado(Context c, int n) {
        return resultado(c, n) >= 0;
    }

    public static void guardar(Context c, int n, boolean gano, int preguntas, int modoFichas) {
        p(c).edit().putInt("r" + n, gano ? preguntas : 100 + preguntas).putInt("m" + n, modoFichas).apply();
    }

    /** Preguntas hechas en el desafío de hoy, para poder salir y seguir después. */
    public static void agregarPregunta(Context c, int n, int pregunta) {
        String actual = p(c).getString("p" + n, "");
        p(c).edit().putString("p" + n, actual.isEmpty() ? String.valueOf(pregunta) : actual + "," + pregunta).apply();
    }

    public static int[] preguntas(Context c, int n) {
        String s = p(c).getString("p" + n, "");
        if (s.isEmpty()) return new int[0];
        String[] partes = s.split(",");
        int[] r = new int[partes.length];
        for (int i = 0; i < partes.length; i++) {
            try {
                r[i] = Integer.parseInt(partes[i]);
            } catch (NumberFormatException e) {
                r[i] = 0;
            }
        }
        return r;
    }

    /** Texto para compartir, estilo Wordle. */
    public static String textoCompartir(Context c, int n) {
        int r = resultado(c, n);
        if (r < 0) return "";
        boolean gano = r < 100;
        int preguntas = gano ? r : r - 100;
        StringBuilder sb = new StringBuilder();
        sb.append(c.getString(R.string.diario_compartir_titulo, n));
        if (p(c).getInt("m" + n, 0) == ModoFichas.CLASICO) sb.append(" · 🃏 ").append(c.getString(R.string.fichas_clasico));
        sb.append("\n");
        for (int i = 0; i < preguntas; i++) sb.append("❓");
        sb.append(gano ? "🎯" : "❌").append("\n");
        sb.append(gano ? c.getString(R.string.diario_compartir_gane, preguntas)
                : c.getString(R.string.diario_compartir_perdi)).append("\n");
        sb.append(c.getString(R.string.diario_compartir_invitacion)).append("\n");
        sb.append(Enlaces.app());
        return sb.toString();
    }

    public static void compartir(Context c, int n) {
        android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(android.content.Intent.EXTRA_TEXT, textoCompartir(c, n));
        c.startActivity(android.content.Intent.createChooser(i, c.getString(R.string.online_compartir)));
    }
}
