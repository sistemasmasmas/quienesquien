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
import com.sistemasmas.quienesquien.TableroAleatorio;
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
    private int fichas = ModoFichas.AUTOMATICO; // en el online siempre automático
    private long tablero = -1;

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
                btnCrear, btnUnirme, btnCompartir, btnVolver, etCodigo,
                (TextView) findViewById(R.id.tvTituloCrear), (TextView) findViewById(R.id.tvTituloUnirme),
                (TextView) findViewById(R.id.tvAyudaFichas), (TextView) findViewById(R.id.tvAyudaCodigo)}) {
            t.setTypeface(type);
        }

        final TextView tvAyudaFichas = (TextView) findViewById(R.id.tvAyudaFichas);
        tvAyudaFichas.setText(getString(R.string.online_ayuda_automatico));
        findViewById(R.id.llFichasOnline).setVisibility(View.GONE);
        ModoFichas.configurarBoton(this, (Button) findViewById(R.id.btnFichasOnline),
                (TextView) findViewById(R.id.tvFichasOnline), type, new Runnable() {
                    @Override
                    public void run() { }
                }, false);

        // Al escribir el código se borra el mensaje de error anterior
        etCodigo.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) { }
            public void onTextChanged(CharSequence c, int a, int b, int d) { }
            public void afterTextChanged(android.text.Editable e) {
                info(getString(R.string.online_explicacion_corta));
            }
        });

        TableroAleatorio.configurarBoton(this, (Button) findViewById(R.id.btnTableroOnline),
                (TextView) findViewById(R.id.tvTableroOnline), type, null);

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
                info(getString(R.string.online_creando));
                tablero = TableroAleatorio.nuevaSemilla(JuegoOnline.this);
                OnlineSala.crear(fichas, tablero, getString(R.string.online_sin_conexion), new OnlineSala.Resultado() {
                    @Override
                    public void ok(String codigo) {
                        salaCreada(codigo);
                    }

                    @Override
                    public void error(String mensaje) {
                        ocupado(false);
                        JuegoOnline.this.error(mensaje);
                    }
                });
            }
        });

        btnUnirme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String codigo = etCodigo.getText().toString().trim();
                if (codigo.length() != 4) {
                    error(getString(R.string.online_codigo_invalido));
                    return;
                }
                esconderTeclado();
                ocupado(true);
                info(getString(R.string.online_uniendo));
                final int[] fichasSala = {ModoFichas.MANUAL};
                final long[] tableroSala = {-1};
                OnlineSala.unirse(codigo, getString(R.string.online_no_existe), getString(R.string.online_llena),
                        getString(R.string.online_sin_conexion), fichasSala, tableroSala, new OnlineSala.Resultado() {
                            @Override
                            public void ok(String c) {
                                fichas = ModoFichas.AUTOMATICO;
                                tablero = tableroSala[0];
                                empezar(c, 2);
                            }

                            @Override
                            public void error(String mensaje) {
                                ocupado(false);
                                JuegoOnline.this.error(mensaje);
                            }
                        });
            }
        });

        if (getIntent().getBooleanExtra(EXTRA_MUNDO, false)) {
            buscarEnElMundo();
        }
        // Revancha: ya se creó la sala, queda esperando que el rival acepte
        String revancha = getIntent().getStringExtra(EXTRA_ESPERAR);
        if (revancha != null) {
            tablero = getIntent().getLongExtra(EXTRA_TABLERO_REVANCHA, -1);
            salaCreada(revancha);
            tvEstado.setText(getString(R.string.revancha_esperando));
        }
        // Llegó desde un link de desafío: se une directo a la sala
        String delLink = getIntent().getStringExtra(EXTRA_CODIGO);
        if (delLink != null && delLink.length() == 4) {
            etCodigo.setText(delLink);
            btnUnirme.post(new Runnable() {
                @Override
                public void run() {
                    btnUnirme.performClick();
                }
            });
        }

        btnCompartir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (codigoCreado == null) return;
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, getString(R.string.online_mensaje_compartir, codigoCreado, com.sistemasmas.quienesquien.Enlaces.sala(codigoCreado)));
                startActivity(Intent.createChooser(i, getString(R.string.online_compartir)));
            }
        });
    }

    private String ayudaFichas() {
        String a = ModoFichas.ayuda(this, ModoFichas.AUTOMATICO); // el online es siempre automático
        return Character.toUpperCase(a.charAt(0)) + a.substring(1) + "\n" + getString(R.string.online_ayuda_fichas);
    }

    private void info(String t) {
        tvEstado.setTextColor(0xFF444444);
        tvEstado.setText(t);
    }

    private void error(String t) {
        tvEstado.setTextColor(0xFFD32F2F);
        tvEstado.setText(t);
        tvEstado.setTranslationX(0);
        tvEstado.animate().translationX(12).setDuration(60).withEndAction(new Runnable() {
            public void run() { tvEstado.animate().translationX(0).setDuration(60).start(); }
        }).start();
    }

    public static final String EXTRA_MUNDO = "mundo";
    public static final String EXTRA_CODIGO = "codigo";
    public static final String EXTRA_ESPERAR = "esperar", EXTRA_TABLERO_REVANCHA = "tablero_revancha";
    private final android.os.Handler reloj = new android.os.Handler();

    // Emparejar con cualquier persona que esté buscando partida
    private void buscarEnElMundo() {
        findViewById(R.id.llOpcionesOnline).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.tvTituloOnline)).setText(getString(R.string.mundo_titulo));
        info(getString(R.string.mundo_buscando));
        tablero = TableroAleatorio.nuevaSemilla(this);
        OnlineSala.buscarPublica(fichas, tablero, getString(R.string.online_sin_conexion), new OnlineSala.Emparejado() {
            @Override
            public void listo(final String codigo, int yo, int f, long t) {
                tablero = t;
                if (yo == 2) {
                    empezar(codigo, 2);
                    return;
                }
                codigoCreado = codigo;
                info(getString(R.string.mundo_esperando));
                // Aviso que sigo esperando y, por si otro buscó al mismo tiempo, cada 3 s me fijo si hay
                // otra sala pública esperando desde antes que la mía
                frenarLatido = OnlineSala.latir(codigo);
                reloj.postDelayed(buscarOtra, 2500);
                reloj.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!entrando && !isFinishing()) info(getString(R.string.mundo_nadie));
                    }
                }, 30000);
                esperandoRival = OnlineSala.esperarNumero(codigo, "j2", new OnlineSala.Numero() {
                    @Override
                    public void llego(int valor) {
                        empezar(codigo, 1);
                    }
                });
            }

            @Override
            public void error(String mensaje) {
                JuegoOnline.this.error(mensaje);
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
                + getString(R.string.tablero_titulo) + ": " + TableroAleatorio.nombre(this, tablero < 0 ? 0 : 1));
        esperandoRival = OnlineSala.esperarNumero(codigo, "j2", new OnlineSala.Numero() {
            @Override
            public void llego(int valor) {
                empezar(codigo, 1);
            }
        });
    }

    private Runnable frenarLatido = null;
    private final Runnable buscarOtra = new Runnable() {
        @Override
        public void run() {
            if (entrando || isFinishing() || codigoCreado == null) return;
            final String mia = codigoCreado;
            OnlineSala.buscarOtraPublica(mia, new OnlineSala.OtraSala() {
                @Override
                public void encontrada(String codigo, int f, long t) {
                    if (entrando || isFinishing()) return;
                    // Me paso a la sala del otro y borro la mía
                    if (esperandoRival != null) OnlineSala.sala(mia).child("j2").removeEventListener(esperandoRival);
                    esperandoRival = null;
                    pararLatido();
                    OnlineSala.borrar(mia);
                    codigoCreado = null;
                    tablero = t;
                    empezar(codigo, 2);
                }
            });
            reloj.postDelayed(this, 3000);
        }
    };

    private void pararLatido() {
        if (frenarLatido != null) {
            frenarLatido.run();
            frenarLatido = null;
        }
    }

    private void empezar(String codigo, int yo) {
        if (entrando) return;
        entrando = true;
        pararLatido();
        reloj.removeCallbacks(buscarOtra);
        if (esperandoRival != null && codigoCreado != null) {
            OnlineSala.sala(codigoCreado).child("j2").removeEventListener(esperandoRival);
        }
        Intent i = new Intent(this, Juego.class);
        i.putExtra("modo_de_juego", 2);
        i.putExtra(Juego.EXTRA_ONLINE, true);
        i.putExtra(Juego.EXTRA_SALA, codigo);
        i.putExtra(Juego.EXTRA_YO, yo);
        i.putExtra(Juego.EXTRA_FICHAS, fichas);
        i.putExtra(Juego.EXTRA_TABLERO, tablero);
        startActivity(i);
        overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
        finish();
    }

    private void esconderTeclado() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etCodigo.getWindowToken(), 0);
    }

    private void volverAlMenu() {
        pararLatido();
        reloj.removeCallbacks(buscarOtra);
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

    @Override
    protected void onDestroy() {
        pararLatido();
        reloj.removeCallbacks(buscarOtra);
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.sistemasmas.quienesquien.Musica.seguir(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.sistemasmas.quienesquien.Musica.pausar(this);
    }
}
