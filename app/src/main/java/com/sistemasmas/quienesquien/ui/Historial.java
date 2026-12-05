package com.sistemasmas.quienesquien.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sistemasmas.quienesquien.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Historial de la partida: todas las preguntas (tuyas y de la máquina) con su respuesta,
 * y los intentos de adivinar.
 */
public class Historial {

    private static class Item {
        final boolean esJugador;
        final int idPregunta;      // 0 si es un intento de adivinar
        final int idPersonaje;     // solo para intentos de adivinar
        final boolean si;

        Item(boolean esJugador, int idPregunta, int idPersonaje, boolean si) {
            this.esJugador = esJugador;
            this.idPregunta = idPregunta;
            this.idPersonaje = idPersonaje;
            this.si = si;
        }
    }

    private final List<Item> items = new ArrayList<>();

    public void agregarPregunta(boolean esJugador, int idPregunta, boolean si) {
        items.add(new Item(esJugador, idPregunta, 0, si));
    }

    public void agregarIntento(boolean esJugador, int idPersonaje, boolean acerto) {
        items.add(new Item(esJugador, 0, idPersonaje, acerto));
    }

    /** Uso del salvavidas: se muestra en tu columna. */
    public void agregarSalvavidas(int bajados) {
        items.add(new Item(true, -bajados, 0, true));
    }

    public int cantidad() {
        return items.size();
    }

    private static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    public void mostrar(Context c, int ancho, int alto, Typeface fuente, final Runnable alCerrar) {
        final Dialog d = new Dialog(c, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setContentView(R.layout.dialog_historial);
        d.getWindow().setLayout(ancho, alto);

        TextView titulo = (TextView) d.findViewById(R.id.tvTituloHistorial);
        TextView vacio = (TextView) d.findViewById(R.id.tvHistorialVacio);
        LinearLayout colJugador = (LinearLayout) d.findViewById(R.id.llHistorialJugador);
        LinearLayout colMaquina = (LinearLayout) d.findViewById(R.id.llHistorialMaquina);
        TextView tJug = (TextView) d.findViewById(R.id.tvColJugador);
        TextView tMaq = (TextView) d.findViewById(R.id.tvColMaquina);
        Button cerrar = (Button) d.findViewById(R.id.btnCerrarHistorial);
        for (TextView t : new TextView[]{titulo, vacio, tJug, tMaq, cerrar}) {
            if (fuente != null) t.setTypeface(fuente);
        }

        vacio.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        int nJ = 0, nM = 0;
        for (Item it : items) {
            View fila = crearFila(c, it, fuente, it.esJugador ? ++nJ : ++nM);
            (it.esJugador ? colJugador : colMaquina).addView(fila);
        }

        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        d.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface dialog) {
                if (alCerrar != null) alCerrar.run();
            }
        });
        d.show();
    }

    private View crearFila(Context c, Item it, Typeface fuente, int numero) {
        LinearLayout fila = new LinearLayout(c);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(dp(c, 8), dp(c, 4), dp(c, 8), dp(c, 4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(c, 3), 0, dp(c, 3));
        fila.setLayoutParams(lp);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x33FFFFFF);
        bg.setCornerRadius(dp(c, 12));
        fila.setBackground(bg);

        TextView num = new TextView(c);
        num.setText(numero + ".");
        num.setTextColor(0xFFFFFFFF);
        num.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        num.setPadding(0, 0, dp(c, 6), 0);
        if (fuente != null) num.setTypeface(fuente);
        fila.addView(num);

        TextView texto = new TextView(c);
        texto.setTextColor(0xFFFFFFFF);
        texto.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        if (fuente != null) texto.setTypeface(fuente);

        if (it.idPregunta < 0) {
            ImageView sv = new ImageView(c);
            sv.setImageResource(R.drawable.salvavida);
            fila.addView(sv, new LinearLayout.LayoutParams(dp(c, 26), dp(c, 26)));
            texto.setText(c.getString(R.string.historial_salvavidas, -it.idPregunta));
            texto.setPadding(dp(c, 6), 0, 0, 0);
            fila.addView(texto, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            return fila;
        }
        if (it.idPregunta > 0) {
            int res = c.getResources().getIdentifier("pregunta" + it.idPregunta, "string", c.getPackageName());
            texto.setText(res != 0 ? c.getString(res) : ("#" + it.idPregunta));
        } else {
            ImageView cara = new ImageView(c);
            int img = c.getResources().getIdentifier("personaje" + it.idPersonaje, "drawable", c.getPackageName());
            if (img != 0) cara.setImageResource(img);
            fila.addView(cara, new LinearLayout.LayoutParams(dp(c, 30), dp(c, 30)));
            texto.setText(c.getString(R.string.historial_intento));
            texto.setPadding(dp(c, 6), 0, 0, 0);
        }
        fila.addView(texto, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView resp = new TextView(c);
        resp.setText(c.getString(it.si ? R.string.si : R.string.no));
        resp.setTextColor(0xFFFFFFFF);
        resp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        resp.setGravity(Gravity.CENTER);
        resp.setPadding(dp(c, 10), dp(c, 2), dp(c, 10), dp(c, 2));
        if (fuente != null) resp.setTypeface(fuente, Typeface.BOLD);
        GradientDrawable chip = new GradientDrawable();
        chip.setColor(it.si ? 0xFF2ECC71 : 0xFFE74C3C);
        chip.setCornerRadius(dp(c, 20));
        resp.setBackground(chip);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.leftMargin = dp(c, 6);
        fila.addView(resp, rlp);
        return fila;
    }
}
