package com.sistemasmas.quienesquien;

import android.app.Application;
import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

/**
 * Created by Pablo on 24/5/2017.
 */
public class QuienEsQuienApp extends Application {

    private static Context mContext;

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = this;
        registerActivityLifecycleCallbacks(new PantallaCompleta());
        Cierres.instalar(this);

        // Firebase (proyecto "Quien es Quien", quien-es-quien-eb703) para el modo online.
        // Se configura acá directamente, sin el plugin de google-services.
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseOptions opciones = new FirebaseOptions.Builder()
                        .setApplicationId("1:832295584790:android:2b55497799419bf0")
                        .setApiKey("AIzaSyBADAElt-4suay5a_14TeWPhyegcgZYeMg")
                        .setDatabaseUrl("https://quien-es-quien-eb703.firebaseio.com")
                        .setProjectId("quien-es-quien-eb703")
                        .build();
                FirebaseApp.initializeApp(this, opciones);
            }
        } catch (Exception ignored) {
            // Sin Firebase igual se puede jugar todo lo demás.
        }
    }

    public static Context getContext() {
        return mContext;
    }
}
