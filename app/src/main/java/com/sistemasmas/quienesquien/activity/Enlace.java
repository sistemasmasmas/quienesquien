package com.sistemasmas.quienesquien.activity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

/**
 * Recibe los links compartidos (caraacara://abrir?s=1234 o ?t=ABC123) y lleva a la pantalla que corresponde.
 */
public class Enlace extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Uri u = getIntent() != null ? getIntent().getData() : null;
        String sala = u != null ? limpiar(u.getQueryParameter("s")) : null;
        String tablero = u != null ? limpiar(u.getQueryParameter("t")) : null;

        Intent i;
        if (sala != null && sala.matches("\\d{4}")) {
            i = new Intent(this, JuegoOnline.class);
            i.putExtra(JuegoOnline.EXTRA_CODIGO, sala);
        } else if (tablero != null && tablero.matches("[A-Z0-9]{6}")) {
            i = new Intent(this, MiTablero.class);
            i.putExtra(MiTablero.EXTRA_IMPORTAR, tablero);
        } else {
            i = new Intent(this, ModosDeJuego.class);
        }
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }

    private static String limpiar(String s) {
        return s == null ? null : s.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
