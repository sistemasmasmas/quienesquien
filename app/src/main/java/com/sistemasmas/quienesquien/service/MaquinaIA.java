package com.sistemasmas.quienesquien.service;

import android.content.Context;

import com.sistemasmas.quienesquien.Preferences;
import com.sistemasmas.quienesquien.bo.Caracteristicas;
import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Decide cómo juega la máquina según la dificultad elegida.
 *
 * FACIL:   pregunta cualquier cosa al azar (como el juego original) y casi nunca arriesga.
 * NORMAL:  pregunta al azar pero solo cosas que le sirven, y arriesga a veces.
 * DIFICIL: elige la pregunta que mejor divide a sus personajes y arriesga cuando le conviene.
 */
public final class MaquinaIA {

    public static final int FACIL = 0, NORMAL = 1, DIFICIL = 2;
    public static final String PREFS_DIFICULTAD = "dificultad";

    private static final Random rnd = new Random();

    private MaquinaIA() { }

    public static int getDificultad(Context c) {
        return c.getSharedPreferences(Preferences.PREFS_NAME, 0).getInt(PREFS_DIFICULTAD, NORMAL);
    }

    public static void setDificultad(Context c, int d) {
        c.getSharedPreferences(Preferences.PREFS_NAME, 0).edit().putInt(PREFS_DIFICULTAD, d).apply();
    }

    private static final int[] TEXTOS = {
            com.sistemasmas.quienesquien.R.string.dificultad_facil,
            com.sistemasmas.quienesquien.R.string.dificultad_normal,
            com.sistemasmas.quienesquien.R.string.dificultad_dificil};
    private static final int[] FONDOS = {
            com.sistemasmas.quienesquien.R.drawable.button_states_verde,
            com.sistemasmas.quienesquien.R.drawable.button_states_turquesa,
            com.sistemasmas.quienesquien.R.drawable.button_states_rosa};

    /**
     * Configura la fila "Dificultad" del diálogo de opciones: cada toque cambia
     * Fácil → Normal → Difícil y lo guarda.
     */
    public static void configurarBoton(final Context c, final android.widget.Button boton,
                                       android.widget.TextView etiqueta, android.graphics.Typeface fuente,
                                       final Runnable alTocar) {
        if (boton == null) return;
        if (fuente != null) {
            boton.setTypeface(fuente);
            if (etiqueta != null) etiqueta.setTypeface(fuente);
        }
        pintar(c, boton, getDificultad(c));
        boton.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                int d = (getDificultad(c) + 1) % 3;
                setDificultad(c, d);
                pintar(c, boton, d);
                boton.setScaleX(0.8f);
                boton.setScaleY(0.8f);
                boton.animate().scaleX(1f).scaleY(1f).setDuration(250)
                        .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
                if (alTocar != null) alTocar.run();
            }
        });
    }

    private static void pintar(Context c, android.widget.Button b, int d) {
        b.setText(c.getString(TEXTOS[d]));
        b.setBackgroundResource(FONDOS[d]);
    }

    /** Texto corto de la dificultad actual (por ejemplo para mostrar en el menú). */
    public static String nombre(Context c) {
        return c.getString(TEXTOS[getDificultad(c)]);
    }

    /** Respuesta a la pregunta con ese id para un personaje (misma tabla que usa Juego). */
    public static boolean cumple(Personaje p, int idPregunta) {
        Caracteristicas c = p.getCaracteristicas();
        switch (idPregunta) {
            case 1: return c.isEstaSonriendo();
            case 2: return c.isEstaSerio();
            case 3: return c.isEsHombre();
            case 4: return c.isEsMujer();
            case 5: return c.isTienePielClara();
            case 6: return c.isTienePielOscura();
            case 7: return c.isLlevaGafas();
            case 8: return c.isLlevaSombrero();
            case 9: return c.isTieneOjosAbiertos();
            case 10: return c.isTieneOjosCerrados();
            case 11: return c.isTienePeloNegro();
            case 12: return c.isTienePeloMarron();
            case 13: return c.isTienePeloAmarillo();
            case 14: return c.isTienePeloGris();
            case 15: return c.isTienePeloCorto();
            case 16: return c.isTienePeloLargo();
            case 17: return c.isEsCalvo();
            case 18: return c.isTieneBocaPequenia();
            case 19: return c.isTieneBocaGrande();
            case 20: return c.isLlevaBarba();
            case 21: return c.isLlevaBigote();
            case 22: return c.isTieneNarizAncha();
            case 23: return c.isTieneNarizLarga();
            case 24: return c.isTieneLabiosRojos();
            case 25: return c.isSeLeVenLosDientes();
            case 26: return c.isTieneRulos();
            case 27: return c.isTieneAritos();
            case 28: return c.isTieneFlequillo();
            default: return false;
        }
    }

    /** Cuántos de los personajes que le quedan a la máquina responderían "sí". */
    private static int cuantosSi(List<Personaje> validos, int idPregunta) {
        int n = 0;
        for (Personaje p : validos) if (cumple(p, idPregunta)) n++;
        return n;
    }

    /** ¿Le queda alguna pregunta que la ayude a descartar a alguien? */
    public static boolean hayPreguntaUtil(List<Preguntas> preguntas, List<Personaje> validos) {
        if (preguntas == null || validos == null || validos.size() < 2) return false;
        for (Preguntas q : preguntas) {
            int si = cuantosSi(validos, q.getId());
            if (si > 0 && si < validos.size()) return true;
        }
        return false;
    }

    /** Elige la próxima pregunta de la máquina. */
    public static Preguntas elegirPregunta(int dificultad, List<Preguntas> preguntas, List<Personaje> validos) {
        if (preguntas == null || preguntas.isEmpty()) return null;
        if (dificultad == FACIL || validos == null || validos.size() < 2) {
            return preguntas.get(rnd.nextInt(preguntas.size()));
        }

        List<Preguntas> utiles = new ArrayList<>();
        List<Preguntas> mejores = new ArrayList<>();
        int mejorDiferencia = Integer.MAX_VALUE;
        int total = validos.size();

        for (Preguntas q : preguntas) {
            int si = cuantosSi(validos, q.getId());
            if (si == 0 || si == total) continue; // no le sirve: no descarta a nadie
            utiles.add(q);
            int diferencia = Math.abs(total - 2 * si); // 0 = divide justo a la mitad
            if (diferencia < mejorDiferencia) {
                mejorDiferencia = diferencia;
                mejores.clear();
                mejores.add(q);
            } else if (diferencia == mejorDiferencia) {
                mejores.add(q);
            }
        }

        if (utiles.isEmpty()) return preguntas.get(rnd.nextInt(preguntas.size()));
        if (dificultad == DIFICIL) return mejores.get(rnd.nextInt(mejores.size()));
        return utiles.get(rnd.nextInt(utiles.size()));
    }

    /**
     * ¿La máquina arriesga y adivina en este turno?
     *
     * @param quedanMaquina personajes que le quedan sin tachar a la máquina
     * @param quedanJugador personajes que te quedan sin tachar a vos
     */
    public static boolean debeAdivinar(int dificultad, int quedanMaquina, int quedanJugador) {
        if (quedanMaquina <= 1) return true;
        double prob;
        switch (dificultad) {
            case FACIL:
                prob = quedanMaquina == 2 ? 0.25 : 0.0;
                if (quedanJugador <= 1 && quedanMaquina <= 3) prob = Math.max(prob, 0.3);
                break;
            case DIFICIL:
                // Si estás por ganar, arriesga; si no, prefiere preguntar una vez más.
                if (quedanJugador <= 1) prob = 1.0;
                else if (quedanJugador == 2) prob = quedanMaquina <= 3 ? 1.0 : 0.5;
                else prob = 0.0;
                break;
            default: // NORMAL (si se equivoca pierde: arriesga con 2, o si estás por ganar)
                if (quedanMaquina == 2) prob = quedanJugador <= 2 ? 0.9 : 0.5;
                else if (quedanJugador <= 1) prob = quedanMaquina <= 4 ? 0.8 : 0.4;
                else if (quedanJugador == 2) prob = quedanMaquina <= 3 ? 0.5 : 0.1;
                else prob = 0.0;
                break;
        }
        return rnd.nextDouble() < prob;
    }
}
