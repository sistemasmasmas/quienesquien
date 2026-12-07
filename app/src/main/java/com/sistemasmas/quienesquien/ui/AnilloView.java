package com.sistemasmas.quienesquien.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Anillo de ganadas (verde) y perdidas (rosa), con animación al aparecer. */
public class AnilloView extends View {

    private final Paint fondo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ganadas = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint perdidas = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float fraccionGanadas = 0f, hayPartidas = 0f, avance = 0f;

    public AnilloView(Context c, AttributeSet a) {
        super(c, a);
        float grosor = 14 * getResources().getDisplayMetrics().density;
        for (Paint p : new Paint[]{fondo, ganadas, perdidas}) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(grosor);
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        fondo.setColor(0xFFF0E6D8);
        ganadas.setColor(0xFF2ECC71);
        perdidas.setColor(0xFFFF5270);
    }

    public void setValores(int g, int p) {
        int total = g + p;
        hayPartidas = total > 0 ? 1f : 0f;
        fraccionGanadas = total > 0 ? g / (float) total : 0f;
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(900);
        va.setStartDelay(150);
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator v) {
                avance = (float) v.getAnimatedValue();
                invalidate();
            }
        });
        va.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        float m = fondo.getStrokeWidth() / 2 + 2;
        r.set(m, m, getWidth() - m, getHeight() - m);
        c.drawArc(r, 0, 360, false, fondo);
        if (hayPartidas == 0f) return;
        float total = 360f * avance;
        float g = total * fraccionGanadas;
        if (total - g > 0.5f) c.drawArc(r, -90 + g, total - g, false, perdidas);
        if (g > 0.5f) c.drawArc(r, -90, g, false, ganadas);
    }
}
