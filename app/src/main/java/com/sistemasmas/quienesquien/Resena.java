package com.sistemasmas.quienesquien;

import android.app.Activity;
import android.content.SharedPreferences;

import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

/**
 * Pide la reseña de Play (con el cartel oficial, sin salir del juego) al volver al menu
 * despues de una victoria. A partir de la 3ra victoria y como mucho una vez cada 30 dias;
 * ademas Google decide si lo muestra o no.
 */
public final class Resena {

    private static final String PREFS = "resena";
    private static final long DIAS_30 = 30L * 24 * 3600 * 1000;

    private Resena() { }

    private static SharedPreferences p(android.content.Context c) {
        return c.getSharedPreferences(PREFS, 0);
    }

    /** Llamar cuando el jugador gana una partida. */
    public static void victoria(android.content.Context c) {
        int v = p(c).getInt("victorias", 0) + 1;
        p(c).edit().putInt("victorias", v).putBoolean("pendiente", true).apply();
    }

    /** Llamar al volver al menu. */
    public static void pedirSiCorresponde(final Activity a) {
        SharedPreferences s = p(a);
        if (!s.getBoolean("pendiente", false)) return;
        s.edit().putBoolean("pendiente", false).apply();
        if (s.getInt("victorias", 0) < 3) return;
        long ahora = System.currentTimeMillis();
        if (ahora - s.getLong("ultima", 0) < DIAS_30) return;
        s.edit().putLong("ultima", ahora).apply();
        try {
            final ReviewManager rm = ReviewManagerFactory.create(a);
            rm.requestReviewFlow().addOnCompleteListener(t -> {
                if (t.isSuccessful() && !a.isFinishing()) {
                    ReviewInfo info = t.getResult();
                    rm.launchReviewFlow(a, info);
                }
            });
        } catch (Exception ignored) {
            // Instalado por fuera de Play: no pasa nada
        }
    }
}
