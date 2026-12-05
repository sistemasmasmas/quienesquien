package com.sistemasmas.quienesquien;

import android.app.Application;


//GUARDA LAS PREFERENCIAS
public class Preferences extends Application {
	
	public static final String PREFS_NAME 		= 	"MyPrefsFile";
	public static final String PREFS_SOUND 		= 	"sound";
	public static final String PREFS_MUSICA	= 	"musica";
	public static final String PREFS_GIRO	= 	"giro";
	public static final String PREFS_EMPIEZA	= 	"empieza";

	
	public Preferences(){
		super();
	}
	
}