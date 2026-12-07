package com.sistemasmas.quienesquien.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

/**
 * Recorte cuadrado de una foto: el marco queda fijo y la foto se mueve con un dedo
 * y se agranda/achica con dos (como en WhatsApp).
 */
public class RecorteView extends View {

    private Bitmap foto;
    private final Matrix m = new Matrix();
    private final RectF marco = new RectF();
    private final Paint pFoto = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint pSombra = new Paint();
    private final Paint pBorde = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ScaleGestureDetector pinza;
    private float ultX, ultY;
    private boolean listo = false;

    public RecorteView(Context c, AttributeSet a) {
        super(c, a);
        pSombra.setColor(0xAA000000);
        pBorde.setStyle(Paint.Style.STROKE);
        pBorde.setColor(0xFFFFFFFF);
        pBorde.setStrokeWidth(3 * getResources().getDisplayMetrics().density);
        pinza = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector d) {
                m.postScale(d.getScaleFactor(), d.getScaleFactor(), d.getFocusX(), d.getFocusY());
                ajustar();
                invalidate();
                return true;
            }
        });
    }

    public void setFoto(Bitmap b) {
        foto = b;
        listo = false;
        requestLayout();
        invalidate();
    }

    public void girar() {
        if (foto == null) return;
        Matrix r = new Matrix();
        r.postRotate(90);
        foto = Bitmap.createBitmap(foto, 0, 0, foto.getWidth(), foto.getHeight(), r, true);
        listo = false;
        invalidate();
    }

    private void inicial() {
        float lado = Math.min(getWidth(), getHeight()) * 0.82f;
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        marco.set(cx - lado / 2, cy - lado / 2, cx + lado / 2, cy + lado / 2);
        float esc = lado / Math.min(foto.getWidth(), foto.getHeight());
        m.reset();
        m.postScale(esc, esc);
        m.postTranslate(cx - foto.getWidth() * esc / 2, cy - foto.getHeight() * esc / 2);
        listo = true;
    }

    /** La foto siempre tapa el marco entero. */
    private void ajustar() {
        RectF r = new RectF(0, 0, foto.getWidth(), foto.getHeight());
        m.mapRect(r);
        float min = Math.min(r.width(), r.height());
        if (min < marco.width()) {
            float f = marco.width() / min;
            m.postScale(f, f, marco.centerX(), marco.centerY());
            r.set(0, 0, foto.getWidth(), foto.getHeight());
            m.mapRect(r);
        }
        float dx = 0, dy = 0;
        if (r.left > marco.left) dx = marco.left - r.left;
        if (r.right < marco.right) dx = marco.right - r.right;
        if (r.top > marco.top) dy = marco.top - r.top;
        if (r.bottom < marco.bottom) dy = marco.bottom - r.bottom;
        m.postTranslate(dx, dy);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        listo = false;
    }

    @Override
    protected void onDraw(Canvas c) {
        if (foto == null) return;
        if (!listo) inicial();
        c.drawBitmap(foto, m, pFoto);
        Path afuera = new Path();
        afuera.setFillType(Path.FillType.EVEN_ODD);
        afuera.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        afuera.addRect(marco, Path.Direction.CW);
        c.drawPath(afuera, pSombra);
        c.drawRect(marco, pBorde);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (foto == null) return false;
        pinza.onTouchEvent(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                ultX = e.getX();
                ultY = e.getY();
                break;
            case MotionEvent.ACTION_MOVE:
                if (!pinza.isInProgress() && e.getPointerCount() == 1) {
                    m.postTranslate(e.getX() - ultX, e.getY() - ultY);
                    ajustar();
                    invalidate();
                }
                ultX = e.getX();
                ultY = e.getY();
                break;
            case MotionEvent.ACTION_POINTER_UP:
                int i = e.getActionIndex() == 0 ? 1 : 0;
                ultX = e.getX(i);
                ultY = e.getY(i);
                break;
        }
        return true;
    }

    /** El pedazo de foto que quedó dentro del marco, cuadrado de lado "tam". */
    public Bitmap recorte(int tam) {
        if (foto == null) return null;
        Matrix inv = new Matrix();
        m.invert(inv);
        RectF r = new RectF(marco);
        inv.mapRect(r);
        int x = Math.max(0, Math.round(r.left)), y = Math.max(0, Math.round(r.top));
        int lado = Math.min(Math.round(r.width()), Math.min(foto.getWidth() - x, foto.getHeight() - y));
        if (lado <= 0) return null;
        Bitmap b = Bitmap.createBitmap(foto, x, y, lado, lado);
        return Bitmap.createScaledBitmap(b, tam, tam, true);
    }
}
