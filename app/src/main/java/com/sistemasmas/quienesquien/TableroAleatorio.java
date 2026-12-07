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

    /** Respuestas a las 27 preguntas de cada personaje (1 = sí), en el orden de pregunta1..pregunta27. */
    private static final String[] DATOS = {
            "101010011010001001000010000",
            "101010100001001001010100100",
            "010110101000100100100011000",
            "101010011000000001001100000",
            "101010101001001001001100010",
            "101010011010001000100010000",
            "010110111001000100100011000",
            "101010011010001001010100100",
            "101010011010001001010100001",
            "010101001010000100100011000",
            "101010101000010011011100000",
            "101010001000100101001100000",
            "010110001010000000100010000",
            "011010011001001000111100000",
            "011001001010001000100010000",
            "101010100010000101000100100",
            "101010101010001001000010100",
            "010110101000010100100011001",
            "101010001001000111011100010",
            "001010100010001001000010000",
            "010110001001001000100011011",
            "101001101010001001001100110",
            "011010011000000000101100001",
            "010110101000100100100011000",
            "001010101010001001000100010",
            "101010011010001001010100000",
            "010110001001000100100011000",
            "101010001010001001000100000",
            "010110001010000100100011000",
            "101010001010001000100010010",
            "011010000100000010100010000",
            "011010001010000110101100000",
            "011001001010001000101100010",
            "001010001000000010100010000",
            "011010100001001000111100010",
            "101010001010001001001100000",
            "010110100110000100100011000",
            "011010110000000000100100000",
            "010110000110000100100011000",
            "101010001010001001000100000",
            "010110001000000100100011001",
            "101010011000000001010100100",
            "010110001001001000100011001",
            "101010001010001001000010110",
            "011010001000100110111100000",
            "010110010010000100100011000",
            "101010001001001001000100110",
            "011010100000000010110100000",
            "101010001000101001000010100",
            "101010001010000011001100100",
            "010110001010000100100010000",
            "101010001001001001010100000",
            "101010100010001001000100100",
            "011010001010001000100100000",
            "101010101000011001001100010",
            "010110001010000100100010000",
            "100110101001000101000010010",
            "101010001010001001001100010",
            "101010000110001000100010000",
            "010110001001000100100011000",
            "011010101000000010110100000",
            "011010101001001000100010010",
            "011010110010001000111100000",
            "010110100000000100100010001",
            "101010001000010011001100000",
            "011010101010001000110100000",
            "101010001010001000100010000",
            "101010001000101001000010000",
            "011010001000000010111100000",
            "101010001000000011001100000",
            "101010100000101001000100100",
            "010110001010001000100011001",
            "011010101010001000100010010",
            "010110001001000100100011000",
            "001010001010001001000100100",
            "101010011010001000100010000",
            "011010001010001000101100000",
            "101010011010000001010100100",
            "101010001010001001010100110",
            "100110100001001001000010101",
            "101010001010001001000010000",
            "101010001010001000100010000",
            "101010001000000011010100100",
            "101010001010001001000100110",
            "101010100000101000100010000",
            "101010011010001001011100100",
            "101010001000000011011100001",
            "101010001010001001001100000",
            "011010011010001000100010000",
            "011010001010001000100010000",
            "101010001010001000100010000",
            "101010001001001000100010000",
            "101010000010000101001100110",
            "011010010110001000101010000",
            "101010011000000001010100000",
            "101010001000000011010100100",
            "011010001010001000100010010",
            "011010011010001000110100000",
            "101010001010001000100100000",
            "101010101010001001000010100"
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
            for (int p = 1; p <= 27; p++) {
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
