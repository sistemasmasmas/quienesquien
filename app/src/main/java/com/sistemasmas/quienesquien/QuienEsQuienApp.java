package com.sistemasmas.quienesquien;

import android.app.Application;
import android.content.Context;


/**
 * Created by Pablo on 24/5/2017.
 */

public class QuienEsQuienApp extends Application {

    private static Context mContext;
    @Override
    public void onCreate() {
        super.onCreate();
        mContext = this;

        //FACEBOOK
    }



    public static Context getContext(){
        return mContext;
    }


}


