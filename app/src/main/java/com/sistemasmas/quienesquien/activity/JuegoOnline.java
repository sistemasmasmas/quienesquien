package com.sistemasmas.quienesquien.activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.firebase.database.ValueEventListener;
import com.sistemasmas.quienesquien.ModoFichas;
import com.sistemasmas.quienesquien.OnlineSala;
import com.sistemasmas.quienesquien.R;

/**
 * Sala de espera del modo online: crear una sala (y pasar el código) o unirse con un código.
 */
public class JuegoOnline extends Activity {

    private TextView tvEstado, tvCodigo;
    private Button btnCrear, btnUnirme, btnCompartir;
    private EditText etCodigo;
    private String codigoCreado = null;
    private ValueEventListener esperandoRival;
    private boolean entrando = false;
    private int fichas = ModoFichas.MANUAL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.juego_online);
        Typeface type = Typeface.createFromAsset(getAssets(), "Fonts/DK Harimau Dua.otf");

        tvEstado = (TextView) findViewById(R.id.tvEstadoOnline);
        tvCodigo = (TextView) findViewById(R.id.tvCodigoOnline);
        btnCrear = (Button) findViewById(R.id.btnCrearSala);
        btnUnirme = (Button) findViewById(R.id.btnUnirme);
        btnCompartir = (Button) findViewById(R.id.btnCompartirCodigo);
        etCodigo = (EditText) findViewById(R.id.etCodigo);
        Button btnVolver = (Button) findViewById(R.id.btnVolverOnline);
        for (TextView t : new TextView[]{(TextView) findViewById(R.id.tvTituloOnline), tvEstado, tvCodigo,
                btnCrear, btnUnirme, btnCompartir, btnVolver, etCodigo}) {
            t.setTypeface(type);
        }

        ModoFichas.configurarBoton(this, (Button) findViewById(R.id.btnFichasOnline),
                (TextView) findViewById(R.id.tvFichasOnline), type, null);

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                volverAlMenu();
            }
        });

        btnCrear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ocupado(true);
                tvEstado.setText(getString(R.string.online_creando));
                fichas = ModoFichas.get(JuegoOnline.this);
                OnlineSala.crear(fichas, getString(R.string.online_sin_conexion), new OnlineSala.Resultado() {
                    @Override
                    public void ok(String codigo) {
                        salaCreada(codigo);
                    }

                    @Override
                    public void error(String mensaje) {
                        ocupado(false);
                        tvEstado.setText(mensaje);
                    }
                });
            }
        });

        btnUnirme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String codigo = etCodigo.getText().toString().trim();
                if (codigo.length() != 4) {
                    tvEstado.setText(getString(R.string.online_codigo_invalido));
                    return;
                }
                esconderTeclado();
                ocupado(true);
                tvEstado.setText(getString(R.string.online_uniendo));
                final int[] fichasSala = {ModoFichas.MANUAL};
                OnlineSala.unirse(codigo, getString(R.string.online_no_existe), getString(R.string.online_llena),
                        getString(R.string.online_sin_conexion), fichasSala, new OnlineSala.Resultado() {
                            @Override
                            public void ok(String c) {
                                fichas = fichasSala[0];
                                empezar(c, 2);
                            }

                            @Override
                            public void error(String mensaje) {
                                ocupado(false);
                                tvEstado.setText(mensaje);
                            }
                        });
            }
        });

        btnCompartir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (codigoCreado == null) return;
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, getString(R.string.online_mensaje_compartir, codigoCreado));
                startActivity(Intent.createChooser(i, getString(R.string.online_compartir)));
            }
        });
    }

    private void ocupado(boolean si) {
        btnCrear.setEnabled(!si);
        btnUnirme.setEnabled(!si);
        btnCrear.setAlpha(si ? 0.5f : 1f);
        btnUnirme.setAlpha(si ? 0.5f : 1f);
    }

    private void salaCreada(final String codigo) {
        codigoCreado = codigo;
        findViewById(R.id.llOpcionesOnline).setVisibility(View.GONE);
        findViewById(R.id.llFichasOnline).setVisibility(View.GONE);
        tvCodigo.setText(codigo);
        tvCodigo.setVisibility(View.VISIBLE);
        btnCompartir.setVisibility(View.VISIBLE);
        tvEstado.setText(getString(R.string.online_pasale_codigo) + "\n"
                + getString(R.string.online_modo_fichas, ModoFichas.nombre(this, fichas)));
        esperandoRival = OnlineSala.esperarNumero(codigo, "j2", new OnlineSala.Numero() {
            @Override
            public void llego(int valor) {
                empezar(codigo, 1);
            }
        });
    }

    private void empezar(String codigo, int yo) {
        if (entrando) return;
        entrando = true;
        if (esperandoRival != null && codigoCreado != null) {
            OnlineSala.sala(codigoCreado).child("j2").removeEventListener(esperandoRival);
        }
        Intent i = new Intent(this, Juego.class);
        i.putExtra("modo_de_juego", 2);
        i.putExtra(Juego.EXTRA_ONLINE, true);
        i.putExtra(Juego.EXTRA_SALA, codigo);
        i.putExtra(Juego.EXTRA_YO, yo);
        i.putExtra(Juego.EXTRA_FICHAS, fichas);
        startActivity(i);
        overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
        finish();
    }

    private void esconderTeclado() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etCodigo.getWindowToken(), 0);
    }

    private void volverAlMenu() {
        if (codigoCreado != null && !entrando) {
            if (esperandoRival != null) OnlineSala.sala(codigoCreado).child("j2").removeEventListener(esperandoRival);
            OnlineSala.borrar(codigoCreado);
        }
        Intent atras = new Intent(this, ModosDeJuego.class);
        atras.putExtra("modo_de_juego", 2);
        startActivity(atras);
        overridePendingTransition(R.anim.slide_out_back, R.anim.slide_in_back);
        finish();
    }

    @Override
    public void onBackPressed() {
        volverAlMenu();
    }
}
