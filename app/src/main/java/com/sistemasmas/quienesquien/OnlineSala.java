package com.sistemasmas.quienesquien;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Salas del modo online en Firebase Realtime Database.
 *
 * salas/{codigo}:
 *   estado: "esperando" | "jugando"
 *   creada: hora del servidor
 *   j2: true cuando se une el segundo jugador
 *   p1, p2: personaje secreto de cada jugador
 *   eventos/{id}: { de: 1|2, tipo: "pregunta"|"adivina"|"abandono", valor: número }
 */
public final class OnlineSala {

    public interface Resultado {
        void ok(String codigo);
        void error(String mensaje);
    }

    private static final Random rnd = new Random();
    private static final int ESPERA_MS = 12000;

    private OnlineSala() { }

    public static DatabaseReference salas() {
        return FirebaseDatabase.getInstance().getReference("salas");
    }

    public static DatabaseReference sala(String codigo) {
        return salas().child(codigo);
    }

    /** Llama a error() si Firebase no contesta a tiempo (sin internet). */
    private static Runnable vigilar(final boolean[] respondio, final Resultado cb, final String msg) {
        Runnable r = new Runnable() {
            @Override
            public void run() {
                if (!respondio[0]) {
                    respondio[0] = true;
                    cb.error(msg);
                }
            }
        };
        new Handler(Looper.getMainLooper()).postDelayed(r, ESPERA_MS);
        return r;
    }

    public static void crear(int fichas, long tablero, final String sinConexion, final Resultado cb) {
        crearIntento(fichas, tablero, false, sinConexion, cb, 0);
    }

    private static void crearIntento(final int fichas, final long tablero, final boolean publica, final String sinConexion, final Resultado cb, final int intento) {
        final String codigo = String.valueOf(1000 + rnd.nextInt(9000));
        final boolean[] respondio = {false};
        vigilar(respondio, cb, sinConexion);
        sala(codigo).runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData d) {
                if (d.getValue() != null) {
                    // Si la sala vieja quedó abandonada hace más de 2 horas, se reutiliza
                    Object creada = d.child("creada").getValue();
                    if (!(creada instanceof Long) || System.currentTimeMillis() - (Long) creada < 2 * 3600 * 1000L) {
                        return Transaction.abort();
                    }
                }
                Map<String, Object> m = new HashMap<>();
                m.put("estado", "esperando");
                m.put("creada", ServerValue.TIMESTAMP);
                m.put("fichas", fichas);
                m.put("tablero", tablero);
                if (publica) m.put("publica", true);
                d.setValue(m);
                return Transaction.success(d);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot s) {
                if (respondio[0]) return;
                respondio[0] = true;
                if (committed) cb.ok(codigo);
                else if (error == null && intento < 6) crearIntento(fichas, tablero, publica, sinConexion, cb, intento + 1);
                else cb.error(sinConexion);
            }
        });
    }

    /** fichasOut[0] recibe el modo de fichas y tableroOut[0] la semilla del tablero (-1 = clásico). */
    public static void unirse(final String codigo, final String noExiste, final String llena,
                              final String sinConexion, final int[] fichasOut, final long[] tableroOut,
                              final Resultado cb) {
        final boolean[] respondio = {false};
        final String[] motivo = {noExiste};
        vigilar(respondio, cb, sinConexion);
        sala(codigo).runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData d) {
                if (d.getValue() == null) {
                    motivo[0] = noExiste;
                    return Transaction.abort();
                }
                Object estado = d.child("estado").getValue();
                if (!"esperando".equals(estado) || d.child("j2").getValue() != null) {
                    motivo[0] = llena;
                    return Transaction.abort();
                }
                Object f = d.child("fichas").getValue();
                if (f instanceof Long) fichasOut[0] = ((Long) f).intValue();
                Object t = d.child("tablero").getValue();
                tableroOut[0] = t instanceof Long ? (Long) t : -1;
                d.child("j2").setValue(true);
                d.child("estado").setValue("jugando");
                return Transaction.success(d);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot s) {
                if (respondio[0]) return;
                respondio[0] = true;
                if (committed) cb.ok(codigo);
                else cb.error(error != null ? sinConexion : motivo[0]);
            }
        });
    }

    public static void ponerPersonaje(String codigo, int yo, int personaje) {
        sala(codigo).child("p" + yo).setValue(personaje);
    }

    public static void enviar(String codigo, int yo, String tipo, int valor) {
        Map<String, Object> e = new HashMap<>();
        e.put("de", yo);
        e.put("tipo", tipo);
        e.put("valor", valor);
        e.put("hora", ServerValue.TIMESTAMP);
        sala(codigo).child("eventos").push().setValue(e);
    }

    /** Espera a que exista un valor numérico en salas/{codigo}/{campo}. */
    public static ValueEventListener esperarNumero(String codigo, String campo, final Numero cb) {
        ValueEventListener l = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                Object v = s.getValue();
                if (v instanceof Long) cb.llego(((Long) v).intValue());
                else if (v instanceof Boolean && (Boolean) v) cb.llego(1);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        };
        sala(codigo).child(campo).addValueEventListener(l);
        return l;
    }

    public interface Numero {
        void llego(int valor);
    }

    public static void borrar(String codigo) {
        sala(codigo).removeValue();
    }

    // ===== JUGAR CON ALGUIEN DEL MUNDO =====
    public interface Emparejado {
        /** yo = 1 si creaste la sala (hay que esperar al rival), 2 si te uniste a una. */
        void listo(String codigo, int yo, int fichas, long tablero);
        void error(String mensaje);
    }

    /** Busca una sala pública esperando rival; si no hay, crea una y queda esperando. */
    public static void buscarPublica(final int fichas, final long tablero, final String sinConexion,
                                     final Emparejado cb) {
        final boolean[] respondio = {false};
        final Runnable vigia = new Runnable() {
            @Override
            public void run() {
                if (!respondio[0]) {
                    respondio[0] = true;
                    cb.error(sinConexion);
                }
            }
        };
        new Handler(Looper.getMainLooper()).postDelayed(vigia, ESPERA_MS);
        salas().orderByChild("publica").equalTo(true).limitToLast(20)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot s) {
                        if (respondio[0]) return;
                        respondio[0] = true;
                        java.util.List<String> libres = new java.util.ArrayList<>();
                        long ahora = System.currentTimeMillis();
                        for (DataSnapshot c : s.getChildren()) {
                            Object est = c.child("estado").getValue();
                            Object creada = c.child("creada").getValue();
                            boolean reciente = creada instanceof Long && ahora - (Long) creada < 10 * 60 * 1000L;
                            if ("esperando".equals(est) && c.child("j2").getValue() == null && reciente) {
                                libres.add(c.getKey());
                            }
                        }
                        probarUnirse(libres, 0, fichas, tablero, sinConexion, cb);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (respondio[0]) return;
                        respondio[0] = true;
                        cb.error(sinConexion);
                    }
                });
    }

    private static void probarUnirse(final java.util.List<String> libres, final int i, final int fichas,
                                     final long tablero, final String sinConexion, final Emparejado cb) {
        if (i >= libres.size()) {
            // Nadie esperando: creo una sala pública y espero
            crearIntento(fichas, tablero, true, sinConexion, new Resultado() {
                @Override
                public void ok(String codigo) {
                    cb.listo(codigo, 1, fichas, tablero);
                }

                @Override
                public void error(String mensaje) {
                    cb.error(mensaje);
                }
            }, 0);
            return;
        }
        final int[] f = {fichas};
        final long[] t = {tablero};
        unirse(libres.get(i), "", "", sinConexion, f, t, new Resultado() {
            @Override
            public void ok(String codigo) {
                cb.listo(codigo, 2, f[0], t[0]);
            }

            @Override
            public void error(String mensaje) {
                // Alguien la ganó de mano: pruebo con la siguiente
                probarUnirse(libres, i + 1, fichas, tablero, sinConexion, cb);
            }
        });
    }
}
