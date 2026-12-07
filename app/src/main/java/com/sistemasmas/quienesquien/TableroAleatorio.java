package com.sistemasmas.quienesquien;

import android.content.Context;
import android.widget.ImageView;

import com.sistemasmas.quienesquien.bo.Caracteristicas;
import com.sistemasmas.quienesquien.bo.Personaje;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Tablero aleatorio: en cada partida se sortean 24 personajes entre 100.
 * El sorteo depende solo de la semilla, así en el online los dos celulares arman el mismo tablero.
 */
public final class TableroAleatorio {

    public static final int CLASICO = 0, ALEATORIO = 1;
    private static final String PREF = "tablero_modo";
    public static final int TOTAL = 100;

    private static final int[] TEXTOS = {R.string.tablero_clasico, R.string.tablero_aleatorio};
    private static final int[] FONDOS = {R.drawable.button_states_violeta, R.drawable.button_states_naranja};

    /** Respuestas a las 28 preguntas de cada personaje (1 = sí), en el orden de pregunta1..pregunta27. */
    private static final String[] DATOS = {
            "1010100110100010010000100000",
            "1010101000010010010101001000",
            "0101101010001001001000110001",
            "1010100110000000010011000000",
            "1010101010010010010011000100",
            "1010100110100010001000100000",
            "0101101110010001001000110000",
            "1010100110100010010101001000",
            "1010100110100010010101000010",
            "0101010010100001001000110001",
            "1010101010000100110111000000",
            "1010100010001001010011000000",
            "0101100010100000001000100000",
            "0110100110010010001111000000",
            "0110010010100010001000100000",
            "1010101000100001010001001001",
            "1010101010100010010000101000",
            "0101101010000101001000110011",
            "1010100010010001110111000100",
            "0010101000100010010000100000",
            "0101100010010010001000110110",
            "1010011010100010010011001100",
            "0110100110000000001011000010",
            "0101101010001001001000110001",
            "0010101010100010010001000100",
            "1010100110100010010101000000",
            "0101100010010001001000110000",
            "1010100010100010010001000000",
            "0101100010100001001000110001",
            "1010100010100010001000100100",
            "0110100001000000101000100000",
            "0110100010100001101011000000",
            "0110010010100010001011000100",
            "0010100010000000101000100000",
            "0110101000010010001111000100",
            "1010100010100010010011000000",
            "0101101001100001001000110001",
            "0110101100000000001001000000",
            "0101100001100001001000110000",
            "1010100010100010010101000000",
            "0101100010000001001000110010",
            "1010100110000000010101001000",
            "0101100010010010001000110011",
            "1010100010100010010000101100",
            "0110100010001001101111000000",
            "0101100100100001001000110001",
            "1010100010010010010001001100",
            "0110101000000000101101000000",
            "1010100010001010010000101001",
            "1010100010100000110011001000",
            "0101100010100001001000100001",
            "1010100010010010010101000000",
            "1010101000100010010001001000",
            "0110100010100010001001000000",
            "1010101010000110010011000100",
            "0101100010100001001000100000",
            "1001101010010001010000100100",
            "1010100010100010010011000100",
            "1010100001100010001000100001",
            "0101100010010001001000110001",
            "0110101010000000101101000000",
            "0110101010010010001000100100",
            "0110101100100010001111000000",
            "0101101000000001001000100011",
            "1010100010000100110011000000",
            "0110101010100010001101000000",
            "1010100010100010001000100001",
            "1010100010001010010000100000",
            "0110100010000000101111000000",
            "1010100010000000110011000000",
            "1010101000001010010001001000",
            "0101100010100010001000110011",
            "0110101010100010001000100100",
            "0101100010010001001000110001",
            "0010100010100010010001001000",
            "1010100110100010001000100000",
            "0110100010100010001011000000",
            "1010100110100000010101001000",
            "1010100010100010010101001100",
            "1001101000010010010000101010",
            "1010100010100010010000100000",
            "1010100010100010001000100001",
            "1010100010000000110101001000",
            "1010100010100010010001001100",
            "1010101000001010001000100001",
            "1010100110100010010111001000",
            "1010100010000000110111000010",
            "1010100010100010010011000000",
            "0110100110100010001000100000",
            "0110100010100010001000100000",
            "1010100010100010001000100100",
            "1010100010010010001000100000",
            "1010100000100001010011001101",
            "0110100101100010001010100000",
            "1010100110000000010101000000",
            "1010100010000000110101001000",
            "0110100010100010001000100100",
            "0110100110100010001101000000",
            "1010100010100010001001000001",
            "1010101010100010010000101001"
    };

    private static final String[] NOMBRES = {"Tomás", "Rubén", "Ana", "Hugo", "Mario", "Félix", "Bea", "Nico", "Lucho", "Carla", "Bruno", "Pablo", "Delfi", "Dante", "Ezequiel", "Gonzalo", "Iván", "Elena", "Joaquín", "Leo", "Flor", "Marcos", "Omar", "Gabi", "Raúl", "Sergio", "Inés", "Tito", "Julia", "Vicente", "Walter", "Andrés", "Beto", "Carlos", "Diego", "Emilio", "Lola", "Facundo", "Mora", "Gastón", "Nati", "Héctor", "Olga", "Ignacio", "Julián", "Paula", "Kevin", "Lautaro", "Manuel", "Néstor", "Rosa", "Oscar", "Pedro", "Quique", "Ramiro", "Sofi", "Tere", "Santi", "Teo", "Vale", "Ulises", "Víctor", "Alfredo", "Zoe", "Benito", "Cacho", "Darío", "Elías", "Fermín", "Germán", "Horacio", "Abril", "Isidro", "Camila", "Jorge", "Lisandro", "Matías", "Norberto", "Osvaldo", "Dora", "Pancho", "Roberto", "Simón", "Tadeo", "Valentín", "Ariel", "Bautista", "Ciro", "Domingo", "Esteban", "Fito", "Gustavo", "Hernán", "Jacinto", "Luciano", "Martín", "Nahuel", "Orlando", "Pipo", "Rodo"};

    /** mapa[lugar 1..24] = personaje 1..100; null si se juega con el tablero clásico. */
    private static int[] mapa = null;
    private static long semilla = -1;

    private TableroAleatorio() { }

    public static int getModo(Context c) {
        return c.getSharedPreferences(Preferences.PREFS_NAME, 0).getInt(PREF, ALEATORIO);
    }

    public static void setModo(Context c, int m) {
        c.getSharedPreferences(Preferences.PREFS_NAME, 0).edit().putInt(PREF, m).apply();
    }

    /** Tableros fijos del modo Libre (iguales en todos los celulares). -1 = clásico. */
    public static final long[] FIJOS = {-1, 1987, 2024, 3141};

    /** Los 24 personajes (1..100) de un tablero, para mostrar una vista previa. */
    public static int[] personajesDe(long s) {
        return s < 0 ? null : sortear(s);
    }

    public static boolean activo() {
        return mapa != null;
    }

    public static long getSemilla() {
        return semilla;
    }

    /** Semilla nueva si el jugador eligió tablero aleatorio, o -1 para el clásico. */
    public static long nuevaSemilla(Context c) {
        return getModo(c) == ALEATORIO ? (new Random().nextLong() & 0x7fffffffffffL) : -1;
    }

    /** Llamar al empezar cada partida, antes de cargar los personajes. semilla < 0 = clásico. */
    public static void preparar(long s) {
        semilla = s;
        mapa = s < 0 ? null : sortear(s);
    }

    private static boolean cumple(int pj, int pregunta) {
        return DATOS[pj - 1].charAt(pregunta - 1) == '1';
    }

    /** Elige el más parejo de varios sorteos: mezcla de hombres y mujeres y preguntas que sirvan. */
    private static int[] sortear(long s) {
        Random r = new Random(s);
        List<Integer> todos = new ArrayList<>();
        for (int i = 1; i <= TOTAL; i++) todos.add(i);
        int[] mejor = null;
        int mejorPuntos = Integer.MAX_VALUE;
        for (int intento = 0; intento < 300 && mejorPuntos > 0; intento++) {
            Collections.shuffle(todos, r);
            int puntos = 0;
            int mujeres = 0;
            for (int k = 0; k < 24; k++) if (cumple(todos.get(k), 4)) mujeres++;
            if (mujeres < 7) puntos += (7 - mujeres) * 3;
            if (mujeres > 11) puntos += (mujeres - 11) * 3;
            // Dos personajes con las mismas respuestas no se podrían distinguir nunca: se evita
            java.util.HashSet<String> vistos = new java.util.HashSet<>();
            for (int k = 0; k < 24; k++) if (!vistos.add(DATOS[todos.get(k) - 1])) puntos += 100;
            for (int p = 1; p <= 28; p++) {
                int c = 0;
                for (int k = 0; k < 24; k++) if (cumple(todos.get(k), p)) c++;
                if (c == 0 || c == 24) puntos += 1;
            }
            if (puntos < mejorPuntos) {
                mejorPuntos = puntos;
                mejor = new int[25];
                for (int k = 0; k < 24; k++) mejor[k + 1] = todos.get(k);
            }
        }
        return mejor;
    }

    /** Pone la cara del personaje sorteado en ese lugar. Devuelve false si no hay tablero aleatorio. */
    public static boolean poner(ImageView iv, int lugar) {
        if (mapa == null || lugar < 1 || lugar > 24) return false;
        Context c = iv.getContext();
        int res = c.getResources().getIdentifier(String.format(java.util.Locale.US, "pj_%03d", mapa[lugar]),
                "drawable", c.getPackageName());
        if (res == 0) return false;
        iv.setImageResource(res);
        return true;
    }

    /** Lo llama el DAO: cambia nombre y características de los 24 lugares. */
    public static boolean aplicar(List<Personaje> lista) {
        if (mapa == null || lista == null) return false;
        for (Personaje p : lista) {
            int id = p.getId();
            if (id < 1 || id > 24) continue;
            int pj = mapa[id];
            boolean[] v = new boolean[27];
            for (int i = 0; i < 27; i++) v[i] = cumple(pj, i + 1);
            p.setCaracteristicas(new Caracteristicas(id, v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8],
                    v[9], v[10], v[11], v[12], v[13], v[14], v[15], v[16], v[17], v[18], v[19], v[20], v[21],
                    v[22], v[23], v[24], v[25], v[26]));
            p.getCaracteristicas().setTieneFlequillo(cumple(pj, 28));
            p.setNombre(NOMBRES[pj - 1]);
        }
        return true;
    }

    /** Fila "Tablero" de Opciones: Clásico / Aleatorio. */
    public static void configurarBoton(final Context c, final android.widget.Button boton,
                                       android.widget.TextView etiqueta, android.graphics.Typeface fuente,
                                       final Runnable alTocar) {
        if (boton == null) return;
        if (etiqueta != null) {
            etiqueta.setText(c.getString(R.string.tablero_titulo));
            if (fuente != null) etiqueta.setTypeface(fuente);
        }
        if (fuente != null) boton.setTypeface(fuente);
        pintar(c, boton, getModo(c));
        boton.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                int m = 1 - getModo(c);
                setModo(c, m);
                pintar(c, boton, m);
                boton.setScaleX(0.8f);
                boton.setScaleY(0.8f);
                boton.animate().scaleX(1f).scaleY(1f).setDuration(250)
                        .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
                if (alTocar != null) alTocar.run();
            }
        });
    }

    public static String nombre(Context c, int m) {
        return c.getString(TEXTOS[m == ALEATORIO ? 1 : 0]);
    }

    private static void pintar(Context c, android.widget.Button b, int m) {
        b.setText(nombre(c, m));
        b.setBackgroundResource(FONDOS[m == ALEATORIO ? 1 : 0]);
    }
}
