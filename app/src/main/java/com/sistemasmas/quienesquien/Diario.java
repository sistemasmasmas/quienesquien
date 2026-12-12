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

    // ---- Estadísticas (al estilo Wordle) ----

    /** Grupos del gráfico: en cuántas preguntas lo adivinaste. */
    public static final String[] GRUPOS = {"≤3", "4", "5", "6", "7", "8", "9", "10+"};

    public static int grupo(int preguntas) {
        if (preguntas <= 3) return 0;
        if (preguntas >= 10) return 7;
        return preguntas - 3;
    }

    public static class Estad {
        public int jugados, ganados, racha, mejorRacha;
        public int[] reparto = new int[GRUPOS.length];
    }

    public static Estad estadisticas(Context c) {
        Estad e = new Estad();
        int hoy = numeroDeHoy();
        int seguidos = 0;
        for (int n = 1; n <= hoy; n++) {
            int r = resultado(c, n);
            if (r < 0) {
                if (n < hoy) seguidos = 0;   // hoy todavía se puede jugar
                continue;
            }
            e.jugados++;
            if (r < 100) {
                e.ganados++;
                e.reparto[grupo(r)]++;
                seguidos++;
            } else {
                seguidos = 0;
            }
            e.mejorRacha = Math.max(e.mejorRacha, seguidos);
        }
        e.racha = seguidos;
        return e;
    }

    /** Arma las barras del gráfico dentro de "caja"; resalta la de hoy. */
    public static void dibujarReparto(Context c, android.widget.LinearLayout caja, android.graphics.Typeface fuente) {
        caja.removeAllViews();
        Estad e = estadisticas(c);
        int hoy = resultado(c, numeroDeHoy());
        int grupoHoy = hoy >= 0 && hoy < 100 ? grupo(hoy) : -1;
        int max = 1;
        for (int v : e.reparto) max = Math.max(max, v);
        float d = c.getResources().getDisplayMetrics().density;
        int anchoMax = (int) (190 * d);
        for (int g = 0; g < GRUPOS.length; g++) {
            android.widget.LinearLayout fila = new android.widget.LinearLayout(c);
            fila.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            fila.setGravity(android.view.Gravity.CENTER_VERTICAL);
            android.widget.TextView et = new android.widget.TextView(c);
            et.setText(GRUPOS[g]);
            et.setTextColor(0xFF555555);
            et.setTextSize(13);
            et.setWidth((int) (34 * d));
            if (fuente != null) et.setTypeface(fuente);
            fila.addView(et);
            android.widget.TextView barra = new android.widget.TextView(c);
            barra.setText(String.valueOf(e.reparto[g]));
            barra.setTextColor(0xFFFFFFFF);
            barra.setTextSize(12);
            barra.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
            barra.setPadding(0, 0, (int) (6 * d), 0);
            if (fuente != null) barra.setTypeface(fuente);
            android.graphics.drawable.GradientDrawable fondo = new android.graphics.drawable.GradientDrawable();
            fondo.setColor(g == grupoHoy ? 0xFF2ECC71 : 0xFFA569BD);
            fondo.setCornerRadius(5 * d);
            barra.setBackground(fondo);
            int ancho = (int) (22 * d) + (anchoMax - (int) (22 * d)) * e.reparto[g] / max;
            android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(ancho, (int) (17 * d));
            lp.topMargin = (int) (2 * d);
            lp.bottomMargin = (int) (2 * d);
            fila.addView(barra, lp);
            caja.addView(fila);
        }
    }
}
