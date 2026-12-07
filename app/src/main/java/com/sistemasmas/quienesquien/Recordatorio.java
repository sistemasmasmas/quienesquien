package com.sistemasmas.quienesquien;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.sistemasmas.quienesquien.activity.ModosDeJuego;

import java.util.Calendar;

/**
 * Aviso diario del Personaje del dia (a las 19 hs, solo si todavia no lo jugaste).
 */
public final class Recordatorio {

    private static final String PREFS = "recordatorio";
    private static final String CANAL = "personaje_del_dia";
    private static final int HORA = 19;
    private static final int PEDIDO_PERMISO = 4711;

    private Recordatorio() { }

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREFS, 0);
    }

    public static boolean activado(Context c) {
        return p(c).getBoolean("activado", true);
    }

    public static void setActivado(Activity a, boolean si) {
        p(a).edit().putBoolean("activado", si).apply();
        programar(a);
        if (si) pedirPermiso(a, true);
    }

    /** Hay permiso para mostrar notificaciones (en Android 13+ hay que pedirlo). */
    public static boolean permitido(Context c) {
        if (Build.VERSION.SDK_INT >= 33
                && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(c).areNotificationsEnabled();
    }

    /**
     * Pide el permiso de Android 13+. Sin "forzar", lo pide una sola vez y despues de que
     * jugaste el primer Personaje del dia (asi se entiende para que es).
     */
    public static boolean pedirPermiso(Activity a, boolean forzar) {
        if (Build.VERSION.SDK_INT < 33 || !activado(a)) return false;
        if (a.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return false;
        if (!forzar && (p(a).getBoolean("pedido", false) || !Diario.jugado(a, Diario.numeroDeHoy()))) return false;
        p(a).edit().putBoolean("pedido", true).apply();
        a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, PEDIDO_PERMISO);
        return true;
    }

    private static PendingIntent alarma(Context c) {
        Intent i = new Intent(c, Receptor.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, 0, i, flags);
    }

    /** Programa (o cancela) el aviso de todos los dias. Se puede llamar las veces que sea. */
    public static void programar(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = alarma(c);
        am.cancel(pi);
        if (!activado(c)) return;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, HORA);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);
        am.setInexactRepeating(AlarmManager.RTC, cal.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
    }

    static void avisar(Context c) {
        if (!activado(c) || !permitido(c)) return;
        int n = Diario.numeroDeHoy();
        if (Diario.jugado(c, n)) return;

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel canal = new NotificationChannel(CANAL,
                    c.getString(R.string.notif_canal), NotificationManager.IMPORTANCE_DEFAULT);
            nm.createNotificationChannel(canal);
        }
        Intent abrir = new Intent(c, ModosDeJuego.class);
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(c, 1, abrir, flags);

        int racha = Misiones.racha(c);
        String texto = racha > 0 ? c.getString(R.string.notif_racha, racha) : c.getString(R.string.notif_texto);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CANAL)
                .setSmallIcon(R.drawable.ic_notif)
                .setColor(0xFFE91E63)
                .setContentTitle(c.getString(R.string.notif_titulo, n))
                .setContentText(texto)
                .setContentIntent(pi)
                .setAutoCancel(true);
        nm.notify(1, b.build());
    }

    /** Recibe la alarma diaria y el reinicio del telefono. */
    public static class Receptor extends BroadcastReceiver {
        @Override
        public void onReceive(Context c, Intent i) {
            String accion = i != null ? i.getAction() : null;
            if (Intent.ACTION_BOOT_COMPLETED.equals(accion) || "android.intent.action.MY_PACKAGE_REPLACED".equals(accion)) {
                programar(c);
            } else {
                avisar(c);
            }
        }
    }
}
