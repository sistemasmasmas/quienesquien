package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Experiencia, nivel y título del jugador. Cada partida suma XP; los niveles piden cada vez más.
 * Nivel L arranca en 50·L·(L-1) XP (2 → 100, 3 → 300, 5 → 1000, 10 → 4500...).
 */
public final class Nivel {

    private static final String PREFS = "nivel";

    /** Desde qué nivel se gana cada título. */
    private static final int[] DESDE = {1, 3, 5, 8, 12, 16, 21, 27, 35};
    private static final int[] TITULOS = {R.string.titulo_1, R.string.titulo_2, R.string.titulo_3,
            R.string.titulo_4, R.string.titulo_5, R.string.titulo_6, R.string.titulo_7, R.string.titulo_8,
            R.string.titulo_9};
    private static final String[] EMOJIS = {"🔍", "🧐", "🕵️", "🐕", "👮", "⭐", "🏅", "🎩", "👑"};

    private Nivel() { }

    private static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, 0);
    }

    public static int xp(Context c) {
        return p(c).getInt("xp", 0);
    }

    public static int nivelDe(int xp) {
        int l = 1;
        while (inicio(l + 1) <= xp) l++;
        return l;
    }

    /** XP total con la que empieza el nivel l. */
    public static int inicio(int l) {
        return 50 * l * (l - 1);
    }

    public static int nivel(Context c) {
        return nivelDe(xp(c));
    }

    private static int indiceTitulo(int nivel) {
        int i = 0;
        for (int k = 0; k < DESDE.length; k++) if (nivel >= DESDE[k]) i = k;
        return i;
    }

    public static String titulo(Context c, int nivel) {
        return EMOJIS[indiceTitulo(nivel)] + " " + c.getString(TITULOS[indiceTitulo(nivel)]);
    }

    /** "🕵️ Investigador · Nivel 5" */
    public static String etiqueta(Context c) {
        int n = nivel(c);
        return c.getString(R.string.nivel_etiqueta, titulo(c, n), n);
    }

    /** Fracción del nivel actual ya recorrida (0 a 1). */
    public static float progreso(Context c) {
        int x = xp(c), n = nivelDe(x);
        return (x - inicio(n)) / (float) (inicio(n + 1) - inicio(n));
    }

    /** XP de una partida terminada. */
    public static int xpPartida(boolean gano, boolean online, boolean diario, int dificultad, int preguntas) {
        if (diario) return gano ? 30 + Math.max(0, 10 - preguntas) * 3 : 10;
        if (online) return gano ? 50 : 15;
        if (!gano) return 10;
        return 40 + (dificultad == 1 ? 10 : dificultad >= 2 ? 25 : 0);
    }

    public static class Subida {
        public int xpGanada, nivelAntes, nivelDespues;
        public boolean cambioTitulo;

        public boolean subio() {
            return nivelDespues > nivelAntes;
        }
    }

    public static Subida sumar(Context c, int cuanto) {
        Subida s = new Subida();
        int antes = xp(c);
        s.xpGanada = cuanto;
        s.nivelAntes = nivelDe(antes);
        p(c).edit().putInt("xp", antes + cuanto).apply();
        s.nivelDespues = nivelDe(antes + cuanto);
        s.cambioTitulo = indiceTitulo(s.nivelDespues) != indiceTitulo(s.nivelAntes);
        return s;
    }
}
