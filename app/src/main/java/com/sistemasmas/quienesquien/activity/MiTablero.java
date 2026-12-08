package com.sistemasmas.quienesquien.activity;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.sistemasmas.quienesquien.R;
import com.sistemasmas.quienesquien.TableroPropio;
import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.dao.PersonajeDaoImpl;

import java.util.List;

/**
 * "Mi tablero": reemplazar personajes por fotos propias y marcar sus características.
 */
public class MiTablero extends Activity {

    private static final int PEDIR_FOTO = 501;
    public static final String EXTRA_IMPORTAR = "importar";

    private Typeface type;
    private final ImageView[] fichas = new ImageView[25];
    private final TextView[] marcas = new TextView[25];
    private Button btnUsar;
    private List<Personaje> originales;

    // Edición en curso
    private Dialog dialogEditar;
    private int idEditando = 0;
    private boolean[] respuestas;
    private ImageView imgEditando;

    /** Grupos donde solo una opción puede estar marcada (números de pregunta). */
    private static final int[][] EXCLUSIVOS = {
            {1, 2}, {3, 4}, {5, 6}, {9, 10}, {11, 12, 13, 14}, {15, 16}, {18, 19}, {22, 23}};

    /** Orden en que se muestran las características (agrupadas). */
    private static final int[] ORDEN = {3, 4, 5, 6, 1, 2, 9, 10, 11, 12, 13, 14, 15, 16, 17, 26, 28,
            7, 8, 20, 21, 27, 24, 25, 18, 19, 22, 23};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.mi_tablero);
        com.sistemasmas.quienesquien.TableroAleatorio.preparar(-1);
        TableroPropio.iniciar(this);
        type = Typeface.createFromAsset(getAssets(), "Fonts/DK Harimau Dua.otf");

        // Características originales (sin fotos aplicadas)
        boolean estaba = TableroPropio.activoGuardado(this);
        TableroPropio.setActivo(this, false);
        originales = new PersonajeDaoImpl().cargarPersonajesTableroDos();
        TableroPropio.setActivo(this, estaba);

        ((TextView) findViewById(R.id.tvTituloTablero)).setTypeface(type);
        ((TextView) findViewById(R.id.tvAyudaTablero)).setTypeface(type);
        btnUsar = (Button) findViewById(R.id.btnUsarTablero);
        Button btnBorrar = (Button) findViewById(R.id.btnBorrarTablero);
        btnUsar.setTypeface(type);
        btnBorrar.setTypeface(type);

        findViewById(R.id.btnVolverTablero).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnUsar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean nuevo = !TableroPropio.activoGuardado(MiTablero.this);
                if (nuevo && TableroPropio.cantidadFotos() == 0) {
                    Toast.makeText(MiTablero.this, getString(R.string.tablero_sin_fotos), Toast.LENGTH_LONG).show();
                    return;
                }
                TableroPropio.setActivo(MiTablero.this, nuevo);
                pintarBotonUsar();
                refrescarFichas();
            }
        });

        btnBorrar.setOnClickListener(new View.OnClickListener() {
            private long ultimoToque = 0;

            @Override
            public void onClick(View v) {
                long ahora = System.currentTimeMillis();
                if (ahora - ultimoToque > 3000) {
                    ultimoToque = ahora;
                    Toast.makeText(MiTablero.this, getString(R.string.reiniciar_confirmar), Toast.LENGTH_SHORT).show();
                    return;
                }
                TableroPropio.borrarTodo(MiTablero.this);
                pintarBotonUsar();
                refrescarFichas();
            }
        });

        final Button btnCompartir = (Button) findViewById(R.id.btnCompartirTablero);
        btnCompartir.setTypeface(type);
        btnCompartir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compartirTablero(btnCompartir);
            }
        });

        armarGrilla();
        pintarBotonUsar();

        String importar = getIntent().getStringExtra(EXTRA_IMPORTAR);
        if (importar != null) ofrecerImportar(importar);
    }

    // ---------- Compartir / cargar un tablero por link ----------

    private void compartirTablero(final Button b) {
        if (TableroPropio.cantidadFotos() == 0) {
            Toast.makeText(this, getString(R.string.tablero_sin_fotos), Toast.LENGTH_LONG).show();
            return;
        }
        b.setEnabled(false);
        b.setAlpha(0.5f);
        Toast.makeText(this, getString(R.string.compartir_tablero_subiendo), Toast.LENGTH_SHORT).show();
        com.sistemasmas.quienesquien.TableroCompartido.subir(this, getString(R.string.online_sin_conexion),
                new com.sistemasmas.quienesquien.TableroCompartido.Listo() {
                    @Override
                    public void ok(String codigo) {
                        b.setEnabled(true);
                        b.setAlpha(1f);
                        Intent i = new Intent(Intent.ACTION_SEND);
                        i.setType("text/plain");
                        i.putExtra(Intent.EXTRA_TEXT, getString(R.string.compartir_tablero_mensaje,
                                com.sistemasmas.quienesquien.Enlaces.tablero(codigo)));
                        startActivity(Intent.createChooser(i, getString(R.string.compartir_tablero)));
                    }

                    @Override
                    public void error(String mensaje) {
                        b.setEnabled(true);
                        b.setAlpha(1f);
                        if (!mensaje.isEmpty()) Toast.makeText(MiTablero.this, mensaje, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void ofrecerImportar(final String codigo) {
        new android.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.importar_titulo))
                .setMessage(getString(R.string.importar_detalle))
                .setPositiveButton(getString(R.string.importar_si), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        importar(codigo);
                    }
                })
                .setNegativeButton(getString(R.string.no_texto_simple), null)
                .show();
    }

    private void importar(String codigo) {
        Toast.makeText(this, getString(R.string.importar_cargando), Toast.LENGTH_SHORT).show();
        com.sistemasmas.quienesquien.TableroCompartido.cargar(this, codigo, getString(R.string.importar_no_existe),
                getString(R.string.online_sin_conexion), new com.sistemasmas.quienesquien.TableroCompartido.Listo() {
                    @Override
                    public void ok(String c) {
                        if (isFinishing()) return;
                        pintarBotonUsar();
                        refrescarFichas();
                        Toast.makeText(MiTablero.this, getString(R.string.importar_listo), Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void error(String mensaje) {
                        if (!isFinishing()) Toast.makeText(MiTablero.this, mensaje, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private void armarGrilla() {
        LinearLayout grilla = (LinearLayout) findViewById(R.id.grillaTablero);
        for (int fila = 0; fila < 4; fila++) {
            LinearLayout f = new LinearLayout(this);
            f.setOrientation(LinearLayout.HORIZONTAL);
            grilla.addView(f, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int col = 0; col < 6; col++) {
                final int id = fila * 6 + col + 1;
                FrameLayout celda = new FrameLayout(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                f.addView(celda, lp);

                ImageView iv = new ImageView(this);
                iv.setBackgroundResource(R.drawable.button_states_ficha_verde);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setPadding(dp(2), dp(2), dp(2), dp(4));
                celda.addView(iv, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                fichas[id] = iv;

                TextView marca = new TextView(this);
                marca.setText("📷");
                marca.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
                mlp.setMargins(0, dp(2), dp(6), 0);
                celda.addView(marca, mlp);
                marcas[id] = marca;

                iv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        editar(id);
                    }
                });
            }
        }
        refrescarFichas();
        for (int i = 1; i <= 24; i++) com.sistemasmas.quienesquien.ColorTablero.aplicar(fichas[i]);
        armarColores();
        actualizarSaldo();
    }

    private void actualizarSaldo() {
        TextView tv = (TextView) findViewById(R.id.tvSaldoTablero);
        if (tv == null) return;
        tv.setTypeface(type);
        tv.setText("🪙 " + com.sistemasmas.quienesquien.Monedas.saldo(this));
    }

    // Muestras de color: tocás una y cambian las fichas de todo el juego
    private final java.util.List<View> muestras = new java.util.ArrayList<>();

    private void armarColores() {
        LinearLayout fila = (LinearLayout) findViewById(R.id.filaColores);
        ((TextView) findViewById(R.id.tvColorFichas)).setTypeface(type);
        for (int k = 0; k < com.sistemasmas.quienesquien.ColorTablero.ARRIBA.length; k++) {
            final int color = k;
            View m = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(30), dp(30));
            lp.setMargins(dp(4), 0, dp(4), 0);
            fila.addView(m, lp);
            m.setContentDescription(getString(com.sistemasmas.quienesquien.ColorTablero.NOMBRES[k]));
            m.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View v) {
                    if (!com.sistemasmas.quienesquien.Tienda.colorComprado(MiTablero.this, color)) {
                        String nombre = getString(com.sistemasmas.quienesquien.ColorTablero.NOMBRES[color]);
                        com.sistemasmas.quienesquien.Tienda.ofrecer(MiTablero.this, type, "🎨",
                                getString(R.string.tienda_color_titulo, nombre), getString(R.string.tienda_color_detalle),
                                com.sistemasmas.quienesquien.ColorTablero.PRECIO[color], "color" + color,
                                new com.sistemasmas.quienesquien.Tienda.AlComprar() {
                                    @Override
                                    public void comprado() {
                                        v.performClick();
                                        actualizarSaldo();
                                    }
                                });
                        return;
                    }
                    com.sistemasmas.quienesquien.ColorTablero.set(MiTablero.this, color);
                    pintarColores();
                    for (int i = 1; i <= 24; i++) com.sistemasmas.quienesquien.ColorTablero.aplicar(fichas[i]);
                    v.animate().scaleX(1.25f).scaleY(1.25f).setDuration(120).withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            pintarColores();
                        }
                    }).start();
                }
            });
            muestras.add(m);
        }
        pintarColores();
    }

    private void pintarColores() {
        int elegido = com.sistemasmas.quienesquien.ColorTablero.get(this);
        for (int k = 0; k < muestras.size(); k++) {
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
            g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            g.setColor(com.sistemasmas.quienesquien.ColorTablero.ARRIBA[k]);
            g.setStroke(dp(k == elegido ? 4 : 2), k == elegido ? 0xFF222222 : 0x33000000);
            View m = muestras.get(k);
            if (!com.sistemasmas.quienesquien.Tienda.colorComprado(this, k)) {
                // Bloqueado: más clarito y con candado
                android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[]{g, getResources().getDrawable(R.drawable.candado)});
                int pad = dp(7);
                ld.setLayerInset(1, pad, pad, pad, pad);
                m.setBackground(ld);
                m.setAlpha(0.75f);
                continue;
            }
            m.setAlpha(1f);
            m.setBackground(g);
            m.setScaleX(k == elegido ? 1.15f : 1f);
            m.setScaleY(k == elegido ? 1.15f : 1f);
        }
    }

    private void refrescarFichas() {
        for (int i = 1; i <= 24; i++) {
            TableroPropio.ponerEnEditor(fichas[i], i);
            marcas[i].setVisibility(TableroPropio.tieneFoto(i) ? View.VISIBLE : View.GONE);
        }
    }

    private void pintarBotonUsar() {
        boolean a = TableroPropio.activoGuardado(this);
        btnUsar.setText(getString(a ? R.string.tablero_usar_si : R.string.tablero_usar_no, TableroPropio.cantidadFotos()));
        btnUsar.setBackgroundResource(a ? R.drawable.button_states_verde : R.drawable.button_states_gris);
    }

    private Personaje original(int id) {
        for (Personaje p : originales) if (p.getId() == id) return p;
        return originales.get(0);
    }

    // ---------- Editor de un personaje ----------

    private void editar(final int id) {
        if (!com.sistemasmas.quienesquien.Tienda.fotosDesbloqueadas(this)) {
            com.sistemasmas.quienesquien.Tienda.ofrecer(this, type, "📷", getString(R.string.tienda_fotos_titulo),
                    getString(R.string.tienda_fotos_detalle), com.sistemasmas.quienesquien.Tienda.PRECIO_FOTOS, "fotos",
                    new com.sistemasmas.quienesquien.Tienda.AlComprar() {
                        @Override
                        public void comprado() {
                            actualizarSaldo();
                            editar(id);
                        }
                    });
            return;
        }
        idEditando = id;
        boolean[] guardadas = TableroPropio.caracteristicasGuardadas(id);
        respuestas = guardadas != null ? guardadas : TableroPropio.desdePersonaje(original(id));

        dialogEditar = new Dialog(this, R.style.PauseDialog2);
        dialogEditar.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogEditar.setCancelable(true);
        dialogEditar.setContentView(R.layout.dialog_editar_personaje);
        Display dm = getWindowManager().getDefaultDisplay();
        dialogEditar.getWindow().setLayout(dm.getWidth(), dm.getHeight());

        imgEditando = (ImageView) dialogEditar.findViewById(R.id.imgEditar);
        TableroPropio.ponerEnEditor(imgEditando, id);
        Button elegir = (Button) dialogEditar.findViewById(R.id.btnElegirFoto);
        Button quitar = (Button) dialogEditar.findViewById(R.id.btnQuitarFoto);
        Button guardar = (Button) dialogEditar.findViewById(R.id.btnGuardarPersonaje);
        TextView titulo = (TextView) dialogEditar.findViewById(R.id.tvTituloCaracteristicas);
        final android.widget.EditText etNombre = (android.widget.EditText) dialogEditar.findViewById(R.id.etNombreFoto);
        String nombreGuardado = TableroPropio.nombre(id);
        if (nombreGuardado != null) etNombre.setText(nombreGuardado);
        for (TextView t : new TextView[]{elegir, quitar, guardar, titulo, etNombre}) t.setTypeface(type);

        elegir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.setType("image/*");
                i.addCategory(Intent.CATEGORY_OPENABLE);
                try {
                    startActivityForResult(Intent.createChooser(i, getString(R.string.tablero_elegir_foto)), PEDIR_FOTO);
                } catch (Exception e) {
                    Toast.makeText(MiTablero.this, "No hay galería disponible", Toast.LENGTH_SHORT).show();
                }
            }
        });
        quitar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TableroPropio.quitarFoto(MiTablero.this, id);
                dialogEditar.dismiss();
                refrescarFichas();
                pintarBotonUsar();
            }
        });
        guardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TableroPropio.tieneFoto(id)) {
                    TableroPropio.guardarCaracteristicas(MiTablero.this, id, respuestas);
                    TableroPropio.guardarNombre(MiTablero.this, id, etNombre.getText().toString());
                    // Si es la primera foto, el tablero se activa solo
                    if (!TableroPropio.activoGuardado(MiTablero.this)) {
                        TableroPropio.setActivo(MiTablero.this, true);
                    }
                } else {
                    Toast.makeText(MiTablero.this, getString(R.string.tablero_falta_foto), Toast.LENGTH_SHORT).show();
                }
                dialogEditar.dismiss();
                refrescarFichas();
                pintarBotonUsar();
            }
        });

        armarCaracteristicas((GridLayout) dialogEditar.findViewById(R.id.gridCaracteristicas));
        dialogEditar.show();
    }

    private final Button[] chips = new Button[29];

    private void armarCaracteristicas(GridLayout grid) {
        grid.removeAllViews();
        for (final int q : ORDEN) {
            Button b = new Button(this);
            int res = getResources().getIdentifier("pregunta" + q, "string", getPackageName());
            String t = res != 0 ? getString(res) : ("#" + q);
            b.setText(t.replace("¿", "").replace("?", "").trim());
            b.setTypeface(type);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            b.setTextColor(0xFFFFFFFF);
            b.setAllCaps(false);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(6), dp(4), dp(6), dp(6));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));
            grid.addView(b, lp);
            chips[q] = b;
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alternar(q);
                }
            });
        }
        pintarChips();
    }

    private void alternar(int q) {
        boolean nuevo = !respuestas[q - 1];
        respuestas[q - 1] = nuevo;
        if (nuevo) {
            for (int[] g : EXCLUSIVOS) {
                boolean esta = false;
                for (int x : g) if (x == q) esta = true;
                if (esta) for (int x : g) if (x != q) respuestas[x - 1] = false;
            }
            // Calvo: sin pelo largo
            if (q == 17) respuestas[15] = false;
            if (q == 16) respuestas[16] = false;
        }
        pintarChips();
    }

    private void pintarChips() {
        for (int q : ORDEN) {
            if (chips[q] == null) continue;
            chips[q].setBackgroundResource(respuestas[q - 1] ? R.drawable.button_states_verde : R.drawable.button_states_gris);
            chips[q].setAlpha(respuestas[q - 1] ? 1f : 0.7f);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PEDIR_FOTO || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Bitmap foto = TableroPropio.abrirFoto(this, data.getData());
        if (foto == null) {
            Toast.makeText(this, getString(R.string.tablero_error_foto), Toast.LENGTH_LONG).show();
            return;
        }
        recortar(foto);
    }

    // Recortar la foto ahí mismo: mover con un dedo, agrandar con dos
    private void recortar(Bitmap foto) {
        final Dialog d = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        d.setContentView(R.layout.dialog_recortar);
        final com.sistemasmas.quienesquien.ui.RecorteView rv =
                (com.sistemasmas.quienesquien.ui.RecorteView) d.findViewById(R.id.recorte);
        rv.setFoto(foto);
        for (int id : new int[]{R.id.tvRecortarAyuda, R.id.btnRecortarListo, R.id.btnRecortarGirar, R.id.btnRecortarCancelar}) {
            ((TextView) d.findViewById(id)).setTypeface(type);
        }
        d.findViewById(R.id.btnRecortarGirar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rv.girar();
            }
        });
        d.findViewById(R.id.btnRecortarCancelar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        d.findViewById(R.id.btnRecortarListo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Bitmap r = rv.recorte(TableroPropio.tamFoto());
                d.dismiss();
                guardarRecorte(r);
            }
        });
        d.show();
    }

    private void guardarRecorte(Bitmap recorte) {
        if (recorte != null && TableroPropio.guardarFoto(this, idEditando, recorte)) {
            // Se guardan también las características marcadas hasta ahora
            TableroPropio.guardarCaracteristicas(this, idEditando, respuestas);
            if (imgEditando != null) TableroPropio.ponerEnEditor(imgEditando, idEditando);
            refrescarFichas();
            pintarBotonUsar();
        } else {
            Toast.makeText(this, getString(R.string.tablero_error_foto), Toast.LENGTH_LONG).show();
        }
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
