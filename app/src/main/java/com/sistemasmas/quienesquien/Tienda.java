package com.sistemasmas.quienesquien;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

/** Lo que se compra con monedas: colores de fichas y el tablero con tus fotos. */
public final class Tienda {

    public static final int PRECIO_FOTOS = 150;
    private static final String PREFS = "tienda";

    private Tienda() { }

    public static boolean colorComprado(Activity a, int i) {
        if (ColorTablero.PRECIO[i] == 0 || a.getSharedPreferences(PREFS, 0).getBoolean("color" + i, false)) return true;
        // Quien ya lo estaba usando antes de la tienda se lo queda
        if (ColorTablero.get(a) == i) {
            a.getSharedPreferences(PREFS, 0).edit().putBoolean("color" + i, true).apply();
            return true;
        }
        return false;
    }

    /** Las fotos propias: gratis para quien ya tenía fotos cargadas antes de la tienda. */
    public static boolean fotosDesbloqueadas(Activity a) {
        if (a.getSharedPreferences(PREFS, 0).getBoolean("fotos", false)) return true;
        if (TableroPropio.cantidadFotos() > 0) {
            a.getSharedPreferences(PREFS, 0).edit().putBoolean("fotos", true).apply();
            return true;
        }
        return false;
    }

    public interface AlComprar {
        void comprado();
    }

    /** Cartel de compra. Si alcanza, descuenta las monedas y avisa. */
    public static void ofrecer(final Activity a, Typeface fuente, String emoji, String titulo, String detalle,
                               final int precio, final String clave, final AlComprar cb) {
        final Dialog d = new Dialog(a, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setCanceledOnTouchOutside(true);
        d.setContentView(R.layout.dialog_comprar);
        d.getWindow().setLayout(a.getWindowManager().getDefaultDisplay().getWidth(),
                a.getWindowManager().getDefaultDisplay().getHeight());
        int saldo = Monedas.saldo(a);
        boolean alcanza = saldo >= precio;
        ((TextView) d.findViewById(R.id.tvCompraEmoji)).setText(emoji);
        TextView t = (TextView) d.findViewById(R.id.tvCompraTitulo);
        TextView det = (TextView) d.findViewById(R.id.tvCompraDetalle);
        TextView sal = (TextView) d.findViewById(R.id.tvCompraSaldo);
        Button comprar = (Button) d.findViewById(R.id.btnComprar);
        Button cancelar = (Button) d.findViewById(R.id.btnCancelarCompra);
        t.setText(titulo);
        det.setText(detalle);
        sal.setText(alcanza ? a.getString(R.string.tienda_saldo, saldo)
                : a.getString(R.string.tienda_faltan, precio - saldo, saldo));
        comprar.setText(a.getString(R.string.tienda_comprar, precio));
        comprar.setEnabled(alcanza);
        comprar.setAlpha(alcanza ? 1f : 0.4f);
        for (TextView v : new TextView[]{t, det, sal, comprar, cancelar}) if (fuente != null) v.setTypeface(fuente);
        comprar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Monedas.gastar(a, precio)) {
                    a.getSharedPreferences(PREFS, 0).edit().putBoolean(clave, true).apply();
                    d.dismiss();
                    if (cb != null) cb.comprado();
                }
            }
        });
        cancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        d.show();
    }
}
