package com.sistemasmas.quienesquien;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Cartelitos de la primera partida: oscurece la pantalla, resalta un botón o una zona
 * y explica qué hacer. Cada cartel aparece una sola vez (se recuerda por su clave).
 */
public final class Guia {

    private static final String PREFS = "consejos";
    private static boolean mostrando = false;

    private Guia() { }

    /** Borra los carteles vistos: la guía vuelve a aparecer desde el principio. */
    public static void reiniciar(Context c) {
        c.getSharedPreferences(PREFS, 0).edit().clear().apply();
    }

    /** Da un cartel por visto sin mostrarlo (cuando otro cartel ya explicó lo mismo). */
    public static void marcar(Context c, String clave) {
        c.getSharedPreferences(PREFS, 0).edit().putBoolean(clave, true).apply();
    }

    public static boolean visto(Context c, String clave) {
        return c.getSharedPreferences(PREFS, 0).getBoolean(clave, false);
    }

    /**
     * Muestra el cartel si todavía no se vio. Si hay otro cartel abierto, espera a que se cierre.
     *
     * @param objetivos vistas a resaltar (se resalta el rectángulo que las contiene a todas);
     *                  sin objetivos, el cartel aparece en el centro.
     */
    public static void mostrar(final Activity a, final String clave, final String texto,
                               final Typeface fuente, final View... objetivos) {
        mostrar(a, clave, texto, null, fuente, null, null, null, 0, objetivos);
    }

    public interface AlElegir {
        void elegido(int opcion);
    }

    /** Cartel con varias opciones en vez de "Entendido" (se elige una y se cierra). */
    public static void elegir(final Activity a, final String clave, final String titulo, final String nota,
                              final Typeface fuente, final String[] opciones, final int[] fondos,
                              final AlElegir cb, final View... objetivos) {
        mostrar(a, clave, titulo, nota, fuente, opciones, fondos, cb, 0, objetivos);
    }

    private static void mostrar(final Activity a, final String clave, final String texto, final String nota,
                                final Typeface fuente, final String[] opciones, final int[] fondos,
                                final AlElegir cb, final int intento, final View... objetivos) {
        if (a == null || a.isFinishing()) return;
        final SharedPreferences sp = a.getSharedPreferences(PREFS, 0);
        if (sp.getBoolean(clave, false)) return;
        if (mostrando) {
            if (intento < 40) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mostrar(a, clave, texto, nota, fuente, opciones, fondos, cb, intento + 1, objetivos);
                    }
                }, 700);
            }
            return;
        }
        sp.edit().putBoolean(clave, true).apply();
        mostrando = true;

        final Dialog d = new Dialog(a, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                w.getAttributes().layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
        d.setCancelable(opciones == null);

        final Velo velo = new Velo(a);
        final FrameLayout raiz = new FrameLayout(a);
        raiz.addView(velo, new FrameLayout.LayoutParams(-1, -1));

        // Globito: texto + botón
        final LinearLayout globo = new LinearLayout(a);
        globo.setOrientation(LinearLayout.VERTICAL);
        globo.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = dp(a, 16);
        globo.setPadding(p + dp(a, 4), p, p + dp(a, 4), dp(a, 12));
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(Color.WHITE);
        fondo.setCornerRadius(dp(a, 22));
        fondo.setStroke(dp(a, 3), 0xFFE91E63);
        globo.setBackground(fondo);
        if (android.os.Build.VERSION.SDK_INT >= 21) globo.setElevation(dp(a, 8));

        TextView tv = new TextView(a);
        tv.setText(texto);
        tv.setTextColor(0xFF333333);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        tv.setGravity(Gravity.CENTER);
        tv.setLineSpacing(0, 1.1f);
        if (fuente != null) tv.setTypeface(fuente);
        globo.addView(tv, new LinearLayout.LayoutParams(-2, -2));

        final java.util.List<Button> botones = new java.util.ArrayList<>();
        int cuantos = opciones != null ? opciones.length : 1;
        for (int k = 0; k < cuantos; k++) {
            Button b = new Button(a);
            b.setText(opciones != null ? opciones[k] : a.getString(R.string.guia_entendido));
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            b.setAllCaps(false);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(a, 22), dp(a, 6), dp(a, 22), dp(a, 8));
            if (fuente != null) b.setTypeface(fuente);
            b.setBackgroundResource(fondos != null && k < fondos.length ? fondos[k] : R.drawable.button_states_verde);
            LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(opciones != null ? -1 : -2, -2);
            lpB.topMargin = dp(a, k == 0 ? 10 : 6);
            globo.addView(b, lpB);
            botones.add(b);
        }
        if (nota != null) {
            TextView tn = new TextView(a);
            tn.setText(nota);
            tn.setTextColor(0xFF888888);
            tn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tn.setGravity(Gravity.CENTER);
            if (fuente != null) tn.setTypeface(fuente);
            LinearLayout.LayoutParams lpN = new LinearLayout.LayoutParams(-2, -2);
            lpN.topMargin = dp(a, 8);
            globo.addView(tn, lpN);
        }

        int ancho = Math.min(dp(a, 420), a.getResources().getDisplayMetrics().widthPixels - dp(a, 40));
        raiz.addView(globo, new FrameLayout.LayoutParams(ancho, -2));
        globo.setVisibility(View.INVISIBLE);
        final boolean[] achicado = {false};

        final View objetivoTocable = objetivos != null && objetivos.length == 1 ? objetivos[0] : null;

        final Runnable cerrar = new Runnable() {
            @Override
            public void run() {
                if (d.isShowing()) {
                    try {
                        d.dismiss();
                    } catch (Exception ignorada) { }
                }
            }
        };
        final boolean[] avisado = {false};
        for (int k = 0; k < botones.size(); k++) {
            final int opcion = k;
            botones.get(k).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    avisado[0] = true;
                    cerrar.run();
                    if (cb != null) cb.elegido(opcion);
                }
            });
        }
        // Tocar en cualquier lado cierra; tocar el botón resaltado además lo "aprieta"
        velo.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() != MotionEvent.ACTION_UP) return true;
                if (opciones != null) return true;   // hay que elegir una opción
                boolean adentro = velo.hueco != null && velo.hueco.contains(e.getX(), e.getY());
                cerrar.run();
                if (adentro && objetivoTocable != null && objetivoTocable.isEnabled()
                        && objetivoTocable.isShown() && objetivoTocable.hasOnClickListeners()) {
                    objetivoTocable.performClick();
                }
                return true;
            }
        });
        d.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface di) {
                mostrando = false;
                // Cartel de "Entendido" cerrado tocando afuera o con Atrás: igual se avisa
                if (!avisado[0] && cb != null && opciones == null) {
                    avisado[0] = true;
                    cb.elegido(0);
                }
            }
        });

        d.setContentView(raiz);
        try {
            d.show();
        } catch (Exception e) {
            mostrando = false;
            return;
        }

        raiz.post(new Runnable() {
            @Override
            public void run() {
                int[] base = new int[2];
                raiz.getLocationOnScreen(base);
                RectF r = null;
                if (objetivos != null) {
                    for (View o : objetivos) {
                        if (o == null || !o.isShown()) continue;
                        int[] l = new int[2];
                        o.getLocationOnScreen(l);
                        RectF ro = new RectF(l[0] - base[0], l[1] - base[1],
                                l[0] - base[0] + o.getWidth(), l[1] - base[1] + o.getHeight());
                        if (r == null) r = ro;
                        else r.union(ro);
                    }
                }
                int W = raiz.getWidth(), H = raiz.getHeight();
                int m = dp(a, 12);
                float gx, gy;
                int gw = globo.getWidth(), gh = globo.getHeight();
                if (r != null) {
                    r.inset(-dp(a, 8), -dp(a, 8));
                    velo.hueco = r;
                    gx = r.centerX() - gw / 2f;
                    if (r.centerY() > H / 2f) gy = r.top - gh - m - dp(a, 6);   // arriba del resaltado
                    else gy = r.bottom + m + dp(a, 6);                            // abajo
                    if (gy < m || gy + gh > H - m) {
                        // No entra ni arriba ni abajo (zona grande): al costado, achicando el globo
                        float izq = r.left - 2 * m, der = W - r.right - 2 * m;
                        float lado = Math.max(izq, der);
                        if (lado >= dp(a, 200) && gw > lado && !achicado[0]) {
                            achicado[0] = true;
                            ViewGroup.LayoutParams lp = globo.getLayoutParams();
                            lp.width = (int) lado;
                            globo.setLayoutParams(lp);
                            raiz.post(this);   // volver a ubicar con el ancho nuevo
                            return;
                        }
                        gy = Math.max(m, Math.min(H - gh - m, r.centerY() - gh / 2f));
                        if (r.width() < W * 0.6f) {
                            gx = der >= izq ? r.right + m : r.left - gw - m;
                        }
                    }
                } else {
                    gx = (W - gw) / 2f;
                    gy = (H - gh) / 2f;
                }
                gx = Math.max(m, Math.min(W - gw - m, gx));
                gy = Math.max(m, Math.min(H - gh - m, gy));
                globo.setX(gx);
                globo.setY(gy);
                velo.invalidate();
                velo.setAlpha(0f);
                velo.animate().alpha(1f).setDuration(250).start();
                globo.setVisibility(View.VISIBLE);
                globo.setScaleX(0.6f);
                globo.setScaleY(0.6f);
                globo.setAlpha(0f);
                globo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(320)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start();
                velo.latir();
            }
        });
    }

    private static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** Fondo oscuro con un hueco redondeado (y un borde que late) sobre lo que hay que mirar. */
    private static class Velo extends View {
        RectF hueco;
        private final Paint oscuro = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borde = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path camino = new Path();
        private float latido = 0f;

        Velo(Context c) {
            super(c);
            oscuro.setColor(0xB3000000);
            borde.setStyle(Paint.Style.STROKE);
            borde.setColor(0xFFFFD400);
            borde.setStrokeWidth(dp(c, 4));
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void latir() {
            android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(900);
            va.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            va.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator an) {
                    latido = (float) an.getAnimatedValue();
                    invalidate();
                }
            });
            va.start();
            addOnAttachStateChangeListener(new OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) { }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    va.cancel();
                }
            });
        }

        @Override
        protected void onDraw(Canvas c) {
            camino.reset();
            camino.setFillType(Path.FillType.EVEN_ODD);
            camino.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
            if (hueco != null) {
                float rad = Math.min(hueco.height() / 2f, dp(getContext(), 26));
                camino.addRoundRect(hueco, rad, rad, Path.Direction.CW);
                c.drawPath(camino, oscuro);
                float e = dp(getContext(), 2) + latido * dp(getContext(), 5);
                RectF rb = new RectF(hueco);
                rb.inset(-e, -e);
                borde.setAlpha((int) (255 * (1f - latido * 0.6f)));
                c.drawRoundRect(rb, rad + e, rad + e, borde);
            } else {
                c.drawPath(camino, oscuro);
            }
        }
    }
}
