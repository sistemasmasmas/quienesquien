package com.sistemasmas.quienesquien.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lluvia de confeti al ganar. Reemplaza a la librería Konfetti (ya no se puede descargar).
 */
public class ConfettiView extends View {

    private static class Piece {
        float x, y, vx, vy, rot, vrot, w, h;
        int color;
        long born, life;
    }

    private final List<Piece> pieces = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private int[] colors = {0xFFFFEB3B, 0xFF4CAF50, 0xFFE91E63};
    private long emitUntil = 0;
    private long lastFrame = 0;

    public ConfettiView(Context c) { super(c); }
    public ConfettiView(Context c, AttributeSet a) { super(c, a); }
    public ConfettiView(Context c, AttributeSet a, int s) { super(c, a, s); }

    /** Tira confeti durante unos segundos con los colores indicados. */
    public void burst(int... colors) {
        if (colors != null && colors.length > 0) this.colors = colors;
        emitUntil = SystemClock.uptimeMillis() + 2500;
        lastFrame = 0;
        postInvalidateOnAnimation();
    }

    private void spawn(long now, int count) {
        float density = getResources().getDisplayMetrics().density;
        int width = Math.max(getWidth(), 1);
        for (int i = 0; i < count; i++) {
            Piece p = new Piece();
            p.x = rnd.nextFloat() * width;
            p.y = -20 * density;
            p.vx = (rnd.nextFloat() - 0.5f) * 120 * density;
            p.vy = (80 + rnd.nextFloat() * 160) * density;
            p.rot = rnd.nextFloat() * 360;
            p.vrot = (rnd.nextFloat() - 0.5f) * 720;
            p.w = (6 + rnd.nextFloat() * 6) * density;
            p.h = p.w * (0.4f + rnd.nextFloat() * 0.6f);
            p.color = colors[rnd.nextInt(colors.length)];
            p.born = now;
            p.life = 2000 + rnd.nextInt(1500);
            pieces.add(p);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long now = SystemClock.uptimeMillis();
        float dt = lastFrame == 0 ? 0.016f : Math.min((now - lastFrame) / 1000f, 0.05f);
        lastFrame = now;

        if (now < emitUntil) spawn(now, 4);

        float gravity = 120 * getResources().getDisplayMetrics().density;
        for (int i = pieces.size() - 1; i >= 0; i--) {
            Piece p = pieces.get(i);
            long age = now - p.born;
            if (age > p.life || p.y > getHeight() + 40) {
                pieces.remove(i);
                continue;
            }
            p.vy += gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rot += p.vrot * dt;

            float fade = age > p.life - 500 ? (p.life - age) / 500f : 1f;
            paint.setColor(p.color);
            paint.setAlpha((int) (255 * Math.max(0f, fade)));
            canvas.save();
            canvas.rotate(p.rot, p.x, p.y);
            canvas.drawRect(p.x - p.w / 2, p.y - p.h / 2, p.x + p.w / 2, p.y + p.h / 2, paint);
            canvas.restore();
        }

        if (!pieces.isEmpty() || now < emitUntil) {
            postInvalidateOnAnimation();
        }
    }
}
