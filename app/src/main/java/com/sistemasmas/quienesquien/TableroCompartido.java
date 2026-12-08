package com.sistemasmas.quienesquien;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Compartir "Mi tablero" con fotos: se sube achicado a Firebase con un codigo de 6 letras
 * y el amigo lo carga desde el link.
 *
 * tableros/{codigo}: { creado, fotos: {"1": jpg en base64, ...}, c: {"1": "0101...", ...} }
 */
public final class TableroCompartido {

    public interface Listo {
        void ok(String codigo);
        void error(String mensaje);
    }

    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LADO = 240;
    private static final int ESPERA_MS = 25000;

    private TableroCompartido() { }

    private static DatabaseReference tablero(String codigo) {
        return FirebaseDatabase.getInstance().getReference("tableros").child(codigo);
    }

    private static Runnable vigilar(final boolean[] respondio, final Listo cb, final String msg) {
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

    public static void subir(Context c, final String sinConexion, final Listo cb) {
        TableroPropio.iniciar(c);
        Map<String, Object> fotos = new HashMap<>();
        Map<String, Object> carac = new HashMap<>();
        Map<String, Object> nombres = new HashMap<>();
        File carpeta = new File(c.getFilesDir(), "tablero");
        for (int id = 1; id <= 24; id++) {
            File f = new File(carpeta, "foto_" + id + ".jpg");
            if (!f.exists()) continue;
            Bitmap b = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (b == null) continue;
            if (b.getWidth() > LADO) b = Bitmap.createScaledBitmap(b, LADO, LADO, true);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            b.compress(Bitmap.CompressFormat.JPEG, 80, out);
            fotos.put(String.valueOf(id), Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
            String nom = TableroPropio.nombre(id);
            if (nom != null) nombres.put(String.valueOf(id), nom);
            boolean[] r = TableroPropio.caracteristicasGuardadas(id);
            if (r != null) {
                StringBuilder sb = new StringBuilder();
                for (boolean x : r) sb.append(x ? '1' : '0');
                carac.put(String.valueOf(id), sb.toString());
            }
        }
        if (fotos.isEmpty()) {
            cb.error("");
            return;
        }
        Random rnd = new Random();
        StringBuilder cod = new StringBuilder();
        for (int i = 0; i < 6; i++) cod.append(LETRAS.charAt(rnd.nextInt(LETRAS.length())));
        final String codigo = cod.toString();

        Map<String, Object> datos = new HashMap<>();
        datos.put("creado", ServerValue.TIMESTAMP);
        datos.put("fotos", fotos);
        datos.put("c", carac);
        if (!nombres.isEmpty()) datos.put("n", nombres);

        final boolean[] respondio = {false};
        vigilar(respondio, cb, sinConexion);
        tablero(codigo).setValue(datos, new DatabaseReference.CompletionListener() {
            @Override
            public void onComplete(DatabaseError error, @NonNull DatabaseReference ref) {
                if (respondio[0]) return;
                respondio[0] = true;
                if (error == null) cb.ok(codigo);
                else cb.error(sinConexion);
            }
        });
    }

    /** Baja el tablero y lo guarda como "Mi tablero" (reemplaza las fotos que habia) y lo activa. */
    public static void cargar(final Context c, final String codigo, final String noExiste,
                              final String sinConexion, final Listo cb) {
        final Context app = c.getApplicationContext();
        final boolean[] respondio = {false};
        vigilar(respondio, cb, sinConexion);
        tablero(codigo).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                if (respondio[0]) return;
                respondio[0] = true;
                DataSnapshot fotos = s.child("fotos");
                if (!fotos.exists()) {
                    cb.error(noExiste);
                    return;
                }
                TableroPropio.borrarTodo(app);
                int n = 0;
                for (DataSnapshot f : fotos.getChildren()) {
                    try {
                        int id = Integer.parseInt(f.getKey());
                        if (id < 1 || id > 24) continue;
                        byte[] bytes = Base64.decode(String.valueOf(f.getValue()), Base64.DEFAULT);
                        Bitmap b = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                        if (b == null) continue;
                        if (b.getWidth() != TableroPropio.tamFoto()) {
                            b = Bitmap.createScaledBitmap(b, TableroPropio.tamFoto(), TableroPropio.tamFoto(), true);
                        }
                        if (!TableroPropio.guardarFoto(app, id, b)) continue;
                        Object car = s.child("c").child(f.getKey()).getValue();
                        if (car instanceof String) {
                            String t = (String) car;
                            boolean[] r = new boolean[28];
                            for (int i = 0; i < t.length() && i < 28; i++) r[i] = t.charAt(i) == '1';
                            TableroPropio.guardarCaracteristicas(app, id, r);
                        }
                        Object nom = s.child("n").child(f.getKey()).getValue();
                        if (nom instanceof String) TableroPropio.guardarNombre(app, id, (String) nom);
                        n++;
                    } catch (Exception ignored) {
                    }
                }
                if (n == 0) {
                    cb.error(noExiste);
                    return;
                }
                TableroPropio.setActivo(app, true);
                cb.ok(codigo);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (respondio[0]) return;
                respondio[0] = true;
                cb.error(sinConexion);
            }
        });
    }
}
