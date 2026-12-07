package com.sistemasmas.quienesquien;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

/**
 * Pantalla completa de verdad en todas las pantallas del juego: oculta la barra de navegación
 * (vuelve a aparecer deslizando desde el borde) y usa también la zona de la cámara.
 * Sin esto, en algunos celulares el juego quedaba corrido y cortado a la derecha.
 */
public class PantallaCompleta implements Application.ActivityLifecycleCallbacks {

    public static void aplicar(Activity a) {
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = a.getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            a.getWindow().setAttributes(lp);
        }
        final View decor = a.getWindow().getDecorView();
        final int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        decor.setSystemUiVisibility(flags);
        decor.setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {
            @Override
            public void onSystemUiVisibilityChange(int visibility) {
                if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                    decor.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            decor.setSystemUiVisibility(flags);
                        }
                    }, 1500);
                }
            }
        });
    }

    @Override public void onActivityCreated(Activity a, Bundle b) { aplicar(a); }
    @Override public void onActivityStarted(Activity a) { }
    @Override public void onActivityResumed(Activity a) { aplicar(a); }
    @Override public void onActivityPaused(Activity a) { }
    @Override public void onActivityStopped(Activity a) { }
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
    @Override public void onActivityDestroyed(Activity a) { }
}
