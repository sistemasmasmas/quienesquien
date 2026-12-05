package com.sistemasmas.quienesquien;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sistemasmas.quienesquien.service.MaquinaIA;

import java.util.ArrayList;
import java.util.List;

/**
 * Logros (medallas) del modo contra la máquina. Cada uno da monedas al desbloquearse.
 */
public final class Logros {

    public static final class Logro {
        public final String id, emoji;
        public final int titulo, descripcion, premio;

        Logro(String id, String emoji, int titulo, int descripcion, int premio) {
            this.id = id;
            this.emoji = emoji;
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.premio = premio;
        }
    }

    public static final Logro[] TODOS = {
            new Logro("primera", "🥇", R.string.logro_primera, R.string.logro_primera_d, 10),
            new Logro("salvavidas", "🛟", R.string.logro_salvavidas, R.string.logro_salvavidas_d, 5),
            new Logro("detective", "🔍", R.string.logro_detective, R.string.logro_detective_d, 20),
            new Logro("relampago", "⚡", R.string.logro_relampago, R.string.logro_relampago_d, 20),
            new Logro("racha3", "🔥", R.string.logro_racha3, R.string.logro_racha3_d, 15),
            new Logro("racha5", "🚀", R.string.logro_racha5, R.string.logro_racha5_d, 30),
            new Logro("dificil", "🧠", R.string.logro_dificil, R.string.logro_dificil_d, 25),
            new Logro("sinayuda", "💪", R.string.logro_sinayuda, R.string.logro_sinayuda_d, 30),
            new Logro("aguila", "🦅", R.string.logro_aguila, R.string.logro_aguila_d, 10),
            new Logro("clasico", "🎲", R.string.logro_clasico, R.string.logro_clasico_d, 15),
            new Logro("serie", "🏆", R.string.logro_serie, R.string.logro_serie_d, 20),
            new Logro("leyenda", "👑", R.string.logro_leyenda, R.string.logro_leyenda_d, 30),
            new Logro("veterano", "🎖️", R.string.logro_veterano, R.string.logro_veterano_d, 20),
    };

    private static final String PREFS = "logros";

    private Logros() { }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean tiene(Context c, String id) {
        return prefs(c).getBoolean(id, false);
    }

    public static int cantidadDesbloqueados(Context c) {
        int n = 0;
        for (Logro l : TODOS) if (tiene(c, l.id)) n++;
        return n;
    }

    private static Logro buscar(String id) {
        for (Logro l : TODOS) if (l.id.equals(id)) return l;
        return null;
    }

    /** Desbloquea (si no lo tenía) y paga el premio. Devuelve el logro si es nuevo, o null. */
    public static Logro desbloquear(Context c, String id) {
        Logro l = buscar(id);
        if (l == null || tiene(c, id)) return null;
        prefs(c).edit().putBoolean(id, true).apply();
        Monedas.sumar(c, l.premio);
        return l;
    }

    /** Datos de una partida ganada contra la máquina. */
    public static final class Victoria {
        public int dificultad, preguntas, segundos, racha, ganadasTotal, erroresRespuesta, largoSerie;
        public boolean clasico, usoSalvavidas, ganoSerie;
    }

    /** Revisa qué logros se ganaron con esta victoria. */
    public static List<Logro> evaluar(Context c, Victoria v) {
        List<Logro> nuevos = new ArrayList<>();
        agregar(nuevos, c, "primera", true);
        agregar(nuevos, c, "detective", v.preguntas > 0 && v.preguntas <= 3);
        agregar(nuevos, c, "relampago", v.segundos > 0 && v.segundos < 60);
        agregar(nuevos, c, "racha3", v.racha >= 3);
        agregar(nuevos, c, "racha5", v.racha >= 5);
        agregar(nuevos, c, "dificil", v.dificultad == MaquinaIA.DIFICIL);
        agregar(nuevos, c, "sinayuda", v.dificultad == MaquinaIA.DIFICIL && !v.usoSalvavidas);
        agregar(nuevos, c, "aguila", v.erroresRespuesta == 0 && v.preguntas >= 3);
        agregar(nuevos, c, "clasico", v.clasico);
        agregar(nuevos, c, "serie", v.ganoSerie);
        agregar(nuevos, c, "leyenda", v.ganoSerie && v.largoSerie >= 5);
        agregar(nuevos, c, "veterano", v.ganadasTotal >= 10);
        return nuevos;
    }

    private static void agregar(List<Logro> lista, Context c, String id, boolean condicion) {
        if (!condicion) return;
        Logro l = desbloquear(c, id);
        if (l != null) lista.add(l);
    }

    private static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    /** Pantalla con todas las medallas (las que faltan, en gris). */
    public static void mostrar(Context c, int ancho, int alto, Typeface fuente) {
        final Dialog d = new Dialog(c, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setContentView(R.layout.dialog_logros);
        d.getWindow().setLayout(ancho, alto);

        TextView titulo = (TextView) d.findViewById(R.id.tvTituloLogros);
        Button cerrar = (Button) d.findViewById(R.id.btnCerrarLogros);
        GridLayout grilla = (GridLayout) d.findViewById(R.id.gridLogros);
        if (fuente != null) {
            titulo.setTypeface(fuente);
            cerrar.setTypeface(fuente);
        }
        titulo.setText(c.getString(R.string.logros_titulo, cantidadDesbloqueados(c), TODOS.length));

        int anchoCelda = (int) ((ancho - dp(c, 120)) / 3f);
        for (Logro l : TODOS) {
            boolean ok = tiene(c, l.id);
            LinearLayout celda = new LinearLayout(c);
            celda.setOrientation(LinearLayout.HORIZONTAL);
            celda.setGravity(Gravity.CENTER_VERTICAL);
            celda.setPadding(dp(c, 8), dp(c, 6), dp(c, 8), dp(c, 6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(ok ? 0x33FFFFFF : 0x22000000);
            bg.setCornerRadius(dp(c, 14));
            celda.setBackground(bg);
            celda.setAlpha(ok ? 1f : 0.55f);

            TextView emoji = new TextView(c);
            emoji.setText(ok ? l.emoji : "🔒");
            emoji.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
            emoji.setPadding(0, 0, dp(c, 8), 0);
            celda.addView(emoji);

            TextView txt = new TextView(c);
            txt.setTextColor(0xFFFFFFFF);
            txt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            if (fuente != null) txt.setTypeface(fuente);
            String t = c.getString(l.titulo);
            String desc = c.getString(l.descripcion) + "  (+" + l.premio + ")";
            android.text.SpannableString sp = new android.text.SpannableString(t + "\n" + desc);
            sp.setSpan(new android.text.style.RelativeSizeSpan(1.25f), 0, t.length(), 0);
            sp.setSpan(new android.text.style.ForegroundColorSpan(0xFFFFEB3B), 0, t.length(), 0);
            txt.setText(sp);
            celda.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = anchoCelda;
            lp.setMargins(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4));
            grilla.addView(celda, lp);
        }

        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        d.show();
    }
}
