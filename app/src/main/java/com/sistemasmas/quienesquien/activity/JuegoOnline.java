package com.sistemasmas.quienesquien.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

import com.sistemasmas.quienesquien.R;

/**
 * Pantalla del modo online.
 *
 * El login viejo con Facebook/Google (2017) ya no funciona y se quitó.
 * El modo online entre 2 celulares se va a armar de nuevo acá.
 */
public class JuegoOnline extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.juego_online);
    }

    public void logout(View view) {
        finish();
    }
}
