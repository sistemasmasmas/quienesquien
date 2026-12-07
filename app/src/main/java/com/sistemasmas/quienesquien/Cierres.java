package com.sistemasmas.quienesquien;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Si el juego se cierra solo, guarda qué pasó y la próxima vez que se abre ofrece mandarlo,
 * así se puede arreglar.
 */
public final class Cierres {

    private static final String ARCHIVO = "ultimo_cierre.txt";

    private Cierres() { }

    public static void instalar(final Context app) {
        final Thread.UncaughtExceptionHandler anterior = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    String version = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).versionName;
                    String texto = "Versión " + version + " · Android " + android.os.Build.VERSION.RELEASE
                            + " · " + android.os.Build.MODEL + "\n" + sw;
                    FileOutputStream out = new FileOutputStream(new File(app.getFilesDir(), ARCHIVO));
                    out.write(texto.getBytes("UTF-8"));
                    out.close();
                } catch (Throwable ignorada) { }
                if (anterior != null) anterior.uncaughtException(t, e);
            }
        });
    }

    /** Llamar al abrir el menú: si hubo un cierre, ofrece compartir el detalle. */
    public static void ofrecerReporte(final Activity a) {
        final File f = new File(a.getFilesDir(), ARCHIVO);
        if (!f.exists()) return;
        String texto;
        try {
            FileInputStream in = new FileInputStream(f);
            byte[] b = new byte[(int) Math.min(f.length(), 20000)];
            int n = in.read(b);
            in.close();
            texto = new String(b, 0, Math.max(n, 0), "UTF-8");
        } catch (Exception e) {
            texto = "";
        }
        f.delete();
        final String detalle = texto;
        new AlertDialog.Builder(a)
                .setTitle(a.getString(R.string.cierre_titulo))
                .setMessage(a.getString(R.string.cierre_mensaje))
                .setPositiveButton(a.getString(R.string.cierre_enviar), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Intent i = new Intent(Intent.ACTION_SEND);
                        i.setType("text/plain");
                        i.putExtra(Intent.EXTRA_TEXT, "Quién es Quién se cerró:\n" + detalle);
                        a.startActivity(Intent.createChooser(i, a.getString(R.string.cierre_enviar)));
                    }
                })
                .setNegativeButton(a.getString(R.string.historial_cerrar), null)
                .show();
    }
}
