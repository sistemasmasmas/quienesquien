package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

/**
 * Música de fondo del juego.
 *
 * Antes era un Service de Android; en las versiones nuevas de Android no se puede
 * iniciar un Service cuando la app pasa a segundo plano (por ejemplo en onPause),
 * así que ahora es un reproductor compartido que se controla con send().
 */
public final class AudioService {

    public static final int DECREASE = 1, INCREASE = 2, START = 3, PAUSE = 4, STOP = 5;

    private static MediaPlayer loop;
    private static boolean shouldPause = false;
    private static final Handler handler = new Handler(Looper.getMainLooper());

    private AudioService() { }

    /** Mantiene la forma original: un Intent con el extra "action". */
    public static void send(Context context, Intent intent) {
        int action = intent != null ? intent.getIntExtra("action", 0) : 0;
        send(context, action);
    }

    public static void send(Context context, int action) {
        Context app = context.getApplicationContext();
        try {
            switch (action) {
                case INCREASE:
                    if (loop != null) loop.setVolume(1.0f, 1.0f);
                    break;
                case DECREASE:
                    if (loop != null) loop.setVolume(0.2f, 0.2f);
                    break;
                case START:
                    start(app);
                    break;
                case PAUSE:
                    pause();
                    break;
                case STOP:
                    shouldPause = true;
                    if (loop != null && loop.isPlaying()) loop.pause();
                    break;
                default:
                    break;
            }
        } catch (Exception ignored) {
            // La música nunca debe cerrar el juego.
        }
    }

    private static void start(Context app) {
        if (loop == null) {
            loop = MediaPlayer.create(app, R.raw.bit_quest);
            if (loop == null) return;
            loop.setVolume(0.10f, 0.10f);
            loop.setLooping(true);
        }
        shouldPause = false;
        if (!loop.isPlaying()) loop.start();
    }

    private static void pause() {
        shouldPause = true;
        // Pequeña espera: si la siguiente pantalla vuelve a pedir START enseguida,
        // la música sigue sin cortarse.
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (shouldPause && loop != null && loop.isPlaying()) {
                    loop.pause();
                }
            }
        }, 300);
    }
}
