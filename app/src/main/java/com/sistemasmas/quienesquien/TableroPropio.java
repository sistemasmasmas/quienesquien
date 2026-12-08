package com.sistemasmas.quienesquien;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.net.Uri;
import android.widget.ImageView;

import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.exifinterface.media.ExifInterface;

import com.sistemasmas.quienesquien.bo.Caracteristicas;
import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.service.MaquinaIA;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * "Mi tablero": cualquiera de los 24 lugares puede tener una foto propia con sus características.
 * Los lugares sin foto siguen con el personaje original.
 */
public final class TableroPropio {

    private static final String PREFS = "tablero_propio";
    private static final String ACTIVO = "activo";
    private static final int TAM_FOTO = 360;

    private static Context app;
    private static final Map<Integer, Bitmap> cache = new HashMap<>();

    private TableroPropio() { }

    /** Llamar al abrir cada pantalla de juego. */
    public static void iniciar(Context c) {
        app = c.getApplicationContext();
    }

    private static SharedPreferences prefs() {
        return app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static boolean forzarOriginal = false;

    /** En el modo online se usa siempre el tablero original (el rival no tiene tus fotos). */
    public static void setForzarOriginal(boolean f) {
        forzarOriginal = f;
    }

    public static boolean activo() {
        return !forzarOriginal && app != null && prefs().getBoolean(ACTIVO, false) && cantidadFotos() > 0;
    }

    public static boolean activoGuardado(Context c) {
        iniciar(c);
        return prefs().getBoolean(ACTIVO, false);
    }

    public static void setActivo(Context c, boolean a) {
        iniciar(c);
        prefs().edit().putBoolean(ACTIVO, a).apply();
    }

    private static File carpeta() {
        File f = new File(app.getFilesDir(), "tablero");
        if (!f.exists()) f.mkdirs();
        return f;
    }

    private static File archivoFoto(int id) {
        return new File(carpeta(), "foto_" + id + ".jpg");
    }

    public static boolean tieneFoto(int id) {
        return app != null && archivoFoto(id).exists();
    }

    public static int cantidadFotos() {
        int n = 0;
        for (int i = 1; i <= 24; i++) if (tieneFoto(i)) n++;
        return n;
    }

    /** Pone en el ImageView la foto propia (si corresponde) o el dibujo original del personaje. */
    public static void poner(ImageView iv, int id) {
        if (iv == null || id < 1 || id > 24) return;
        if (TableroAleatorio.poner(iv, id)) return;
        Context c = iv.getContext();
        if (app == null) iniciar(c);
        if (activo() && tieneFoto(id)) {
            Bitmap b = bitmap(id);
            if (b != null) {
                RoundedBitmapDrawable r = RoundedBitmapDrawableFactory.create(c.getResources(), b);
                r.setCornerRadius(b.getWidth() * 0.12f);
                iv.setImageDrawable(r);
                return;
            }
        }
        iv.setImageResource(c.getResources().getIdentifier("personaje" + id, "drawable", c.getPackageName()));
    }

    /** Igual que poner(), pero muestra la foto aunque el tablero no esté activado (para el editor). */
    public static void ponerEnEditor(ImageView iv, int id) {
        Context c = iv.getContext();
        iniciar(c);
        Bitmap b = tieneFoto(id) ? bitmap(id) : null;
        if (b != null) {
            RoundedBitmapDrawable r = RoundedBitmapDrawableFactory.create(c.getResources(), b);
            r.setCornerRadius(b.getWidth() * 0.12f);
            iv.setImageDrawable(r);
        } else {
            iv.setImageResource(c.getResources().getIdentifier("personaje" + id, "drawable", c.getPackageName()));
        }
    }

    private static Bitmap bitmap(int id) {
        Bitmap b = cache.get(id);
        if (b == null && tieneFoto(id)) {
            b = BitmapFactory.decodeFile(archivoFoto(id).getAbsolutePath());
            if (b != null) cache.put(id, b);
        }
        return b;
    }

    /** Lee la imagen elegida, la endereza, la recorta cuadrada y la guarda. */
    /** Abre la foto elegida (achicada a un tamaño cómodo y derecha según la cámara), para recortarla. */
    public static Bitmap abrirFoto(Context c, Uri uri) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = c.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();
            int lado = Math.max(o.outWidth, o.outHeight);
            int sample = 1;
            while (lado / (sample * 2) >= 1400) sample *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            in = c.getContentResolver().openInputStream(uri);
            Bitmap src = BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();
            if (src == null) return null;
            int rot = 0;
            in = c.getContentResolver().openInputStream(uri);
            if (in != null) {
                ExifInterface exif = new ExifInterface(in);
                int or = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                if (or == ExifInterface.ORIENTATION_ROTATE_90) rot = 90;
                else if (or == ExifInterface.ORIENTATION_ROTATE_180) rot = 180;
                else if (or == ExifInterface.ORIENTATION_ROTATE_270) rot = 270;
                in.close();
            }
            if (rot != 0) {
                Matrix m = new Matrix();
                m.postRotate(rot);
                src = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
            }
            return src;
        } catch (Exception e) {
            return null;
        }
    }

    public static int tamFoto() {
        return TAM_FOTO;
    }

    /** Guarda una foto ya recortada (cuadrada). */
    public static boolean guardarFoto(Context c, int id, Bitmap cuadrada) {
        iniciar(c);
        try {
            FileOutputStream out = new FileOutputStream(archivoFoto(id));
            cuadrada.compress(Bitmap.CompressFormat.JPEG, 88, out);
            out.close();
            cache.remove(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean guardarFoto(Context c, int id, Uri uri) {
        iniciar(c);
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = c.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();
            int lado = Math.min(o.outWidth, o.outHeight);
            int sample = 1;
            while (lado / (sample * 2) >= TAM_FOTO) sample *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            in = c.getContentResolver().openInputStream(uri);
            Bitmap src = BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();
            if (src == null) return false;

            int rot = 0;
            in = c.getContentResolver().openInputStream(uri);
            if (in != null) {
                ExifInterface exif = new ExifInterface(in);
                int or = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                if (or == ExifInterface.ORIENTATION_ROTATE_90) rot = 90;
                else if (or == ExifInterface.ORIENTATION_ROTATE_180) rot = 180;
                else if (or == ExifInterface.ORIENTATION_ROTATE_270) rot = 270;
                in.close();
            }

            int s = Math.min(src.getWidth(), src.getHeight());
            int x = (src.getWidth() - s) / 2, y = (src.getHeight() - s) / 2;
            Matrix m = new Matrix();
            float esc = (float) TAM_FOTO / s;
            m.postScale(esc, esc);
            if (rot != 0) m.postRotate(rot);
            Bitmap cuadrada = Bitmap.createBitmap(src, x, y, s, s, m, true);
            FileOutputStream out = new FileOutputStream(archivoFoto(id));
            cuadrada.compress(Bitmap.CompressFormat.JPEG, 88, out);
            out.close();
            cache.remove(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void quitarFoto(Context c, int id) {
        iniciar(c);
        archivoFoto(id).delete();
        cache.remove(id);
        prefs().edit().remove("c_" + id).remove("n_" + id).apply();
    }

    // ---- Nombre (opcional) ----

    /** Nombre que le pusiste a la foto, o null. */
    public static String nombre(int id) {
        if (app == null) return null;
        String n = prefs().getString("n_" + id, null);
        return n == null || n.trim().isEmpty() ? null : n.trim();
    }

    public static void guardarNombre(Context c, int id, String n) {
        iniciar(c);
        String limpio = n == null ? "" : n.trim();
        if (limpio.length() > 16) limpio = limpio.substring(0, 16);
        if (limpio.isEmpty()) prefs().edit().remove("n_" + id).apply();
        else prefs().edit().putString("n_" + id, limpio).apply();
    }

    public static void borrarTodo(Context c) {
        iniciar(c);
        for (int i = 1; i <= 24; i++) archivoFoto(i).delete();
        cache.clear();
        prefs().edit().clear().apply();
    }

    // ---- Características ----

    /** 27 respuestas (índice 0 = pregunta 1). Si no se guardaron, devuelve null. */
    public static boolean[] caracteristicasGuardadas(int id) {
        String s = prefs().getString("c_" + id, null);
        if (s == null || (s.length() != 27 && s.length() != 28)) return null;
        boolean[] r = new boolean[28];
        for (int i = 0; i < s.length(); i++) r[i] = s.charAt(i) == '1';
        return r;
    }

    public static void guardarCaracteristicas(Context c, int id, boolean[] r) {
        iniciar(c);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 28; i++) sb.append(i < r.length && r[i] ? '1' : '0');
        prefs().edit().putString("c_" + id, sb.toString()).apply();
    }

    /** Respuestas del personaje original (punto de partida al editar). */
    public static boolean[] desdePersonaje(Personaje p) {
        boolean[] r = new boolean[28];
        for (int i = 0; i < 28; i++) r[i] = MaquinaIA.cumple(p, i + 1);
        return r;
    }

    private static Caracteristicas aCaracteristicas(int id, boolean[] r) {
        return new Caracteristicas(id, r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8], r[9],
                r[10], r[11], r[12], r[13], r[14], r[15], r[16], r[17], r[18], r[19],
                r[20], r[21], r[22], r[23], r[24], r[25], r[26]);
        // r[27] (flequillo) se pone aparte: el constructor es de las 27 originales
    }

    /** Lo llama el DAO: reemplaza las características de los lugares con foto propia. */
    public static void aplicar(List<Personaje> lista) {
        if (TableroAleatorio.aplicar(lista)) return;
        if (lista == null || !activo()) return;
        for (Personaje p : lista) {
            if (!tieneFoto(p.getId())) continue;
            // Con foto, el nombre del dibujo original no corresponde: va el tuyo (o ninguno)
            p.setNombre(nombre(p.getId()));
            boolean[] r = caracteristicasGuardadas(p.getId());
            if (r != null) {
                p.setCaracteristicas(aCaracteristicas(p.getId(), r));
                p.getCaracteristicas().setTieneFlequillo(r.length > 27 && r[27]);
            }
        }
    }
}
