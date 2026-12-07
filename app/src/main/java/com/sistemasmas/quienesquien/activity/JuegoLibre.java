package com.sistemasmas.quienesquien.activity;

import com.sistemasmas.quienesquien.TableroPropio;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.sistemasmas.quienesquien.AudioService;
import com.sistemasmas.quienesquien.EstadoSonido;
import com.sistemasmas.quienesquien.Preferences;
import com.sistemasmas.quienesquien.R;
import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.service.PersonajeContrincanteService;
import com.sistemasmas.quienesquien.service.PersonajeContrincanteServiceImpl;
import com.sistemasmas.quienesquien.service.PersonajeService;
import com.sistemasmas.quienesquien.service.PersonajeServiceImpl;

import java.util.ArrayList;
import java.util.List;


public class JuegoLibre extends Activity {

    //ANIMACION FLIP
    boolean isBackVisible[] = new boolean[25];
    boolean isBackVisibleContrincante[] = new boolean[25];
    AnimatorSet setLeftIn[] = new AnimatorSet[25];
    AnimatorSet setRightOut[] = new AnimatorSet[25];
    Animation animAnticipateOvershoot;

    //IMAGENES
    private ImageView[] imagenFrente, imagenFrenteContrincante;
    private ImageView[] imagenAtras, imagenAtrasContrincante;
    private LinearLayout linear1, linear2, linear3, linear4, linear1B, linear2B, linear3B, linear4B;

    //private Button btnJugador1, btnJugador2;
    private ImageButton btnOpciones, btnBack, btnDarVuelta;


    private Dialog dialogOpciones = null;
    private Dialog dialogJugador = null;
    private Dialog dialogSalir = null;

    private Typeface type, comfortaa;

    //MUSICA Y SONIDO
    private SoundPool soundPool;
    private int sonidoBtn, sonidoCaras;
    private int reproduciendo;
    private int sonidos;
    Intent i;
    SharedPreferences settings;
    SharedPreferences.Editor editor;

    int modoJuego;
    int resId;

    private PersonajeService personajeService;
    private PersonajeContrincanteService personajeContrincanteService;
    Personaje personaje1, personajeContrincante;

    //PARA LOS PERSONAJES RANDOM
    int nroPersonaje1, nroPersonajeContrincante;

    private RadioButton rbJugador1, rbJugador2;

    private boolean giroAutomatico;


    //FIREBASE LOGIN GOOGLE

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.juego_libre);
        // En Libre cada uno juega en su celular: el tablero es uno de los fijos, igual para todos
        com.sistemasmas.quienesquien.TableroAleatorio.preparar(getIntent().getLongExtra("tablero_fijo", -1));

        //FIREBASE LOGIN GOOGLE

        /*GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        googleApiClient = new GoogleApiClient.Builder(this)
                .enableAutoManage(this, this)
                .addApi(Auth.GOOGLE_SIGN_IN_API, gso)
                .build();

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null) {
                    setUserData(user);
                } else {
                    goLogInScreen();
                }
            }
        };*/

        //BOTONES
        rbJugador1 = (RadioButton) findViewById(R.id.rbJugador1);
        rbJugador2 = (RadioButton) findViewById(R.id.rbJugador2);
        btnOpciones = (ImageButton) findViewById(R.id.btnOpciones);
        btnBack = (ImageButton)findViewById(R.id.btnBack);
        btnDarVuelta = (ImageButton)findViewById(R.id.btnDarVuelta);

        rbJugador1.setVisibility(View.INVISIBLE);
        rbJugador2.setVisibility(View.INVISIBLE);
        btnOpciones.setVisibility(View.INVISIBLE);
        btnBack.setVisibility(View.INVISIBLE);
        btnDarVuelta.setVisibility(View.INVISIBLE);

        //LINEAR JUGADOR 1
        linear1 = (LinearLayout) findViewById(R.id.linear1);
        linear2 = (LinearLayout) findViewById(R.id.linear2);
        linear3 = (LinearLayout) findViewById(R.id.linear3);
        linear4 = (LinearLayout) findViewById(R.id.linear4);
        //LINEAR JUGADOR 2
        linear1B = (LinearLayout) findViewById(R.id.linear1B);
        linear2B = (LinearLayout) findViewById(R.id.linear2B);
        linear3B = (LinearLayout) findViewById(R.id.linear3B);
        linear4B = (LinearLayout) findViewById(R.id.linear4B);

        //OCULTO TABLERO DEL JUGADOR 2
        linear1B.setVisibility(View.GONE);
        linear2B.setVisibility(View.GONE);
        linear3B.setVisibility(View.GONE);
        linear4B.setVisibility(View.GONE);


        //FUENTE
        type = Typeface.createFromAsset(getAssets(), "Fonts/DK Harimau Dua.otf");
        //comfortaa = Typeface.createFromAsset(getAssets(), "Fonts/DK Harimau Dua.otf");
        rbJugador1.setTypeface(type);
        rbJugador2.setTypeface(type);

        //CARGO ESTADO DE LA MUSICA Y DEL SONIDO
        final SharedPreferences settings = getSharedPreferences(Preferences.PREFS_NAME, 0);
        reproduciendo = settings.getInt(Preferences.PREFS_MUSICA, EstadoSonido.MUSICA_ON);
        sonidos = settings.getInt(Preferences.PREFS_SOUND, EstadoSonido.SOUND_ON);
        this.setVolumeControlStream(AudioManager.STREAM_MUSIC);
        soundPool = new SoundPool(5, AudioManager.STREAM_MUSIC, 0);
        sonidoBtn = soundPool.load(getBaseContext(), R.raw.multiple_click, 0);
        sonidoCaras = soundPool.load(getBaseContext(), R.raw.double_pop, 0);
        //CARGO EL ESTADO PARA VER SI SE DAN VUELTA AUTOMATICAMENTE O MANUALMENTE
        giroAutomatico = settings.getBoolean(Preferences.PREFS_GIRO, false);

        //ANIMACION BOTONES
        animAnticipateOvershoot = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anticipate_overshoot);

        mostrarBotones();

        //ANIMACION FLIP
        for (int i = 1; i < 25; i++) {
            setRightOut[i] = (AnimatorSet) AnimatorInflater.loadAnimator(getApplicationContext(),
                    R.animator.flip_right_out);
            setLeftIn[i] = (AnimatorSet) AnimatorInflater.loadAnimator(getApplicationContext(),
                    R.animator.flight_left_in);
        }

        //IMAGENES
        imagenFrente = new ImageView[25];
        imagenAtras = new ImageView[25];
        imagenFrenteContrincante = new ImageView[25];
        imagenAtrasContrincante = new ImageView[25];


        //IDENTIFICO TODAS LAS IMAGENES
        Resources res = getResources(); //if you are in an activity
        for (int i = 1; i < 25; i++) {
            //IMAGENES FRONTALES
            String idNameFrente = "personaje_" + i + "_frente";
            TableroPropio.iniciar(this);
            imagenFrente[i] = (ImageView) findViewById(res.getIdentifier(idNameFrente, "id", getPackageName()));
            TableroPropio.poner(imagenFrente[i], i);
            com.sistemasmas.quienesquien.ColorTablero.aplicar(imagenFrente[i]);
            //IMAGENES TRASERAS
            String idNameAtras = "personaje_" + i + "_atras";
            imagenAtras[i] = (ImageView) findViewById(res.getIdentifier(idNameAtras, "id", getPackageName()));
            com.sistemasmas.quienesquien.ColorTablero.aplicar(imagenAtras[i]);

            //IMAGENES FRONTALES CONTRINCANTE
            String idNameFrenteB = "personaje_" + i + "_frenteB";
            imagenFrenteContrincante[i] = (ImageView) findViewById(res.getIdentifier(idNameFrenteB, "id", getPackageName()));
            TableroPropio.poner(imagenFrenteContrincante[i], i);
            com.sistemasmas.quienesquien.ColorTablero.aplicar(imagenFrenteContrincante[i]);
            //IMAGENES TRASERAS
            String idNameAtrasB = "personaje_" + i + "_atrasB";
            imagenAtrasContrincante[i] = (ImageView) findViewById(res.getIdentifier(idNameAtrasB, "id", getPackageName()));
            com.sistemasmas.quienesquien.ColorTablero.aplicar(imagenAtrasContrincante[i]);

        }

        rbJugador1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //CARGO PREFERENCIAS PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                int s = settings.getInt(Preferences.PREFS_SOUND, EstadoSonido.SOUND_ON);
                if (s == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                //MUESTRO TABLERO DEL JUGADOR 1
                linear1.setVisibility(View.VISIBLE);
                linear2.setVisibility(View.VISIBLE);
                linear3.setVisibility(View.VISIBLE);
                linear4.setVisibility(View.VISIBLE);
                //OCULTO TABLERO DEL JUGADOR 2
                linear1B.setVisibility(View.GONE);
                linear2B.setVisibility(View.GONE);
                linear3B.setVisibility(View.GONE);
                linear4B.setVisibility(View.GONE);


            }
        });

        rbJugador2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                //OCULTO TABLERO DEL JUGADOR 1
                linear1.setVisibility(View.GONE);
                linear2.setVisibility(View.GONE);
                linear3.setVisibility(View.GONE);
                linear4.setVisibility(View.GONE);
                //MUESTRO TABLERO DEL JUGADOR 2
                linear1B.setVisibility(View.VISIBLE);
                linear2B.setVisibility(View.VISIBLE);
                linear3B.setVisibility(View.VISIBLE);
                linear4B.setVisibility(View.VISIBLE);


            }
        });

        btnOpciones.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                opciones();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                dialogSalir();
            }
        });

        btnDarVuelta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for(int p=1;p<25;p++) {
                if(rbJugador1.isChecked()) {
                    if (isBackVisible[p]) {
                        setRightOut[p].setTarget(imagenAtras[p]);
                        setLeftIn[p].setTarget(imagenFrente[p]);
                        setRightOut[p].start();
                        setLeftIn[p].start();
                        isBackVisible[p] = false;
                    }
                }else if(rbJugador2.isChecked()){
                    if (isBackVisibleContrincante[p]) {
                        setRightOut[p].setTarget(imagenAtrasContrincante[p]);
                        setLeftIn[p].setTarget(imagenFrenteContrincante[p]);
                        setRightOut[p].start();
                        setLeftIn[p].start();
                        isBackVisibleContrincante[p] = false;
                    }
                }
                }
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });



        //CREO UN PERSONAJESERVICE PARA CADA JUGADOR
        TableroPropio.iniciar(this);
        personajeService = new PersonajeServiceImpl();
        personajeContrincanteService = new PersonajeContrincanteServiceImpl();


        //OTENGO CUAL ES EL MODO DE JUEGO QUE SELECCIONE EN LA PANTALLA INICIAL
        Intent mIntent = getIntent();
        modoJuego = mIntent.getIntExtra("modo_de_juego", 3);

    }


    //FIREBASE LOGIN GOOGLE
    /*private void setUserData(FirebaseUser user) {
        nameTextView.setText(user.getDisplayName());
        emailTextView.setText(user.getEmail());
        idTextView.setText(user.getUid());
        Glide.with(this).load(user.getPhotoUrl()).into(photoImageView);
    }

    @Override
    protected void onStart() {
        super.onStart();

        firebaseAuth.addAuthStateListener(firebaseAuthListener);
    }

    private void goLogInScreen() {
        Intent intent = new Intent(this, ModosDeJuego.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    public void logOut(View view) {
        firebaseAuth.signOut();

        Auth.GoogleSignInApi.signOut(googleApiClient).setResultCallback(new ResultCallback<Status>() {
            @Override
            public void onResult(@NonNull Status status) {
                if (status.isSuccess()) {
                    goLogInScreen();
                } else {
                    Toast.makeText(getApplicationContext(), "no cerro sesion", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void revoke(View view) {
        firebaseAuth.signOut();

        Auth.GoogleSignInApi.revokeAccess(googleApiClient).setResultCallback(new ResultCallback<Status>() {
            @Override
            public void onResult(@NonNull Status status) {
                if (status.isSuccess()) {
                    goLogInScreen();
                } else {
                    Toast.makeText(getApplicationContext(), "not revoke", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }



    @Override
    protected void onStop() {
        super.onStop();

        if (firebaseAuthListener != null) {
            firebaseAuth.removeAuthStateListener(firebaseAuthListener);
        }
    }*/



    //DIALOG DE MI JUGADOR
    public void miJugador() {
        dialogJugador = new Dialog(JuegoLibre.this, R.style.PauseDialog);
        dialogJugador.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogJugador.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogJugador.setCancelable(false);
        dialogJugador.setContentView(R.layout.dialog_jugador);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogJugador.getWindow().setLayout(width, height);

        TextView titulo = (TextView) dialogJugador.findViewById(R.id.tvTitulo);
        final ImageView personaje = (ImageView) dialogJugador.findViewById(R.id.personaje);
        Button btnAceptar = (Button) dialogJugador.findViewById(R.id.btnAceptar);
        Button btnCambiar = (Button) dialogJugador.findViewById(R.id.btnCambiar);
        titulo.setTypeface(type);
        btnCambiar.setTypeface(type);
        btnAceptar.setTypeface(type);

        //MUESTRO MI PERSONAJE ALEATORIO
        personaje1 = personajeService.personajeRandom();
        nroPersonaje1 = personaje1.getId();
        //Toast.makeText(this, ""+nroPersonaje, Toast.LENGTH_SHORT).show();
        resId = this.getResources().getIdentifier("personaje" + nroPersonaje1, "drawable", this.getPackageName());
        TableroPropio.poner(personaje, nroPersonaje1);
        final TextView tvNombre = (TextView) dialogJugador.findViewById(R.id.tvNombrePersonaje);
        tvNombre.setTypeface(type);
        tvNombre.setText(personaje1.getNombre());

        //CREO EL PERSONAJE ALEATORIO DEL CONTRINCANTE
        personajeContrincante = personajeContrincanteService.personajeRandom();
        nroPersonajeContrincante = personajeContrincante.getId();

        //PARA CAMBIAR MI PERSONAJE SI NO ME GUSTA
        btnCambiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                personaje1 = personajeService.personajeRandom();
                int nroPersonaje = personaje1.getId();
                int resId = getApplicationContext().getResources().getIdentifier("personaje" + nroPersonaje, "drawable", getApplicationContext().getPackageName());
                TableroPropio.poner(personaje, nroPersonaje);

            }
        });

        //FLECHAS PARA RECORRER LOS PERSONAJES
        View.OnClickListener flechas = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int dir = view.getId() == R.id.btnAnterior ? -1 : 1;
                int id = personaje1.getId() + dir;
                if (id < 1) id = 24;
                if (id > 24) id = 1;
                personaje1 = personajeService.buscarPersonaje(id);
                nroPersonaje1 = id;
                resId = getResources().getIdentifier("personaje" + id, "drawable", getPackageName());
                TableroPropio.poner(personaje, id);
                tvNombre.setText(personaje1.getNombre());
            }
        };
        dialogJugador.findViewById(R.id.btnAnterior).setOnClickListener(flechas);
        dialogJugador.findViewById(R.id.btnSiguiente).setOnClickListener(flechas);

        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogJugador.dismiss();
            }
        });

        dialogJugador.show();

    }


    //AL HACER CLIC EN UNA CARA DEL JUGADOR 1 LA DE VUELTA
    int p;
    List<Integer> carasClickeadas1 = new ArrayList<Integer>();

    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.personaje_1_atras:
            case R.id.personaje_1_frente:
                p = 1;
                break;
            case R.id.personaje_2_atras:
            case R.id.personaje_2_frente:
                p = 2;
                break;
            case R.id.personaje_3_atras:
            case R.id.personaje_3_frente:
                p = 3;
                break;
            case R.id.personaje_4_atras:
            case R.id.personaje_4_frente:
                p = 4;
                break;
            case R.id.personaje_5_atras:
            case R.id.personaje_5_frente:
                p = 5;
                break;
            case R.id.personaje_6_atras:
            case R.id.personaje_6_frente:
                p = 6;
                break;
            case R.id.personaje_7_atras:
            case R.id.personaje_7_frente:
                p = 7;
                break;
            case R.id.personaje_8_atras:
            case R.id.personaje_8_frente:
                p = 8;
                break;
            case R.id.personaje_9_atras:
            case R.id.personaje_9_frente:
                p = 9;
                break;
            case R.id.personaje_10_atras:
            case R.id.personaje_10_frente:
                p = 10;
                break;
            case R.id.personaje_11_atras:
            case R.id.personaje_11_frente:
                p = 11;
                break;
            case R.id.personaje_12_atras:
            case R.id.personaje_12_frente:
                p = 12;
                break;
            case R.id.personaje_13_atras:
            case R.id.personaje_13_frente:
                p = 13;
                break;
            case R.id.personaje_14_atras:
            case R.id.personaje_14_frente:
                p = 14;
                break;
            case R.id.personaje_15_atras:
            case R.id.personaje_15_frente:
                p = 15;
                break;
            case R.id.personaje_16_atras:
            case R.id.personaje_16_frente:
                p = 16;
                break;
            case R.id.personaje_17_atras:
            case R.id.personaje_17_frente:
                p = 17;
                break;
            case R.id.personaje_18_atras:
            case R.id.personaje_18_frente:
                p = 18;
                break;
            case R.id.personaje_19_atras:
            case R.id.personaje_19_frente:
                p = 19;
                break;
            case R.id.personaje_20_atras:
            case R.id.personaje_20_frente:
                p = 20;
                break;
            case R.id.personaje_21_atras:
            case R.id.personaje_21_frente:
                p = 21;
                break;
            case R.id.personaje_22_atras:
            case R.id.personaje_22_frente:
                p = 22;
                break;
            case R.id.personaje_23_atras:
            case R.id.personaje_23_frente:
                p = 23;
                break;
            case R.id.personaje_24_atras:
            case R.id.personaje_24_frente:
                p = 24;
                break;

        }

            if (!isBackVisible[p]) {
                setRightOut[p].setTarget(imagenFrente[p]);
                setLeftIn[p].setTarget(imagenAtras[p]);
                setRightOut[p].start();
                setLeftIn[p].start();
                for (int i = 0; i < 25; i++) {
                    if (p == i) {
                        isBackVisible[p] = true;
                    }
                }
            } else {
                setRightOut[p].setTarget(imagenAtras[p]);
                setLeftIn[p].setTarget(imagenFrente[p]);
                setRightOut[p].start();
                setLeftIn[p].start();
                for (int i = 0; i < 25; i++) {
                    if (p == i) {
                        isBackVisible[p] = false;
                    }
                }
            }
            //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
            if (sonidos == EstadoSonido.SOUND_OFF) {
            } else {
                soundPool.play(sonidoCaras, 1, 1, 1, 0, 1);
            }
        }


    //AL HACER CLIC EN UNA CARA DEL JUGADOR 2 LA DE VUELTA
    int q;
    List<Integer> carasClickeadas2 = new ArrayList<Integer>();

    public void onClickB(View v) {
        switch (v.getId()) {
            case R.id.personaje_1_atrasB:
            case R.id.personaje_1_frenteB:
                q = 1;
                break;
            case R.id.personaje_2_atrasB:
            case R.id.personaje_2_frenteB:
                q = 2;
                break;
            case R.id.personaje_3_atrasB:
            case R.id.personaje_3_frenteB:
                q = 3;
                break;
            case R.id.personaje_4_atrasB:
            case R.id.personaje_4_frenteB:
                q = 4;
                break;
            case R.id.personaje_5_atrasB:
            case R.id.personaje_5_frenteB:
                q = 5;
                break;
            case R.id.personaje_6_atrasB:
            case R.id.personaje_6_frenteB:
                q = 6;
                break;
            case R.id.personaje_7_atrasB:
            case R.id.personaje_7_frenteB:
                q = 7;
                break;
            case R.id.personaje_8_atrasB:
            case R.id.personaje_8_frenteB:
                q = 8;
                break;
            case R.id.personaje_9_atrasB:
            case R.id.personaje_9_frenteB:
                q = 9;
                break;
            case R.id.personaje_10_atrasB:
            case R.id.personaje_10_frenteB:
                q = 10;
                break;
            case R.id.personaje_11_atrasB:
            case R.id.personaje_11_frenteB:
                q = 11;
                break;
            case R.id.personaje_12_atrasB:
            case R.id.personaje_12_frenteB:
                q = 12;
                break;
            case R.id.personaje_13_atrasB:
            case R.id.personaje_13_frenteB:
                q = 13;
                break;
            case R.id.personaje_14_atrasB:
            case R.id.personaje_14_frenteB:
                q = 14;
                break;
            case R.id.personaje_15_atrasB:
            case R.id.personaje_15_frenteB:
                q = 15;
                break;
            case R.id.personaje_16_atrasB:
            case R.id.personaje_16_frenteB:
                q = 16;
                break;
            case R.id.personaje_17_atrasB:
            case R.id.personaje_17_frenteB:
                q = 17;
                break;
            case R.id.personaje_18_atrasB:
            case R.id.personaje_18_frenteB:
                q = 18;
                break;
            case R.id.personaje_19_atrasB:
            case R.id.personaje_19_frenteB:
                q = 19;
                break;
            case R.id.personaje_20_atrasB:
            case R.id.personaje_20_frenteB:
                q = 20;
                break;
            case R.id.personaje_21_atrasB:
            case R.id.personaje_21_frenteB:
                q = 21;
                break;
            case R.id.personaje_22_atrasB:
            case R.id.personaje_22_frenteB:
                q = 22;
                break;
            case R.id.personaje_23_atrasB:
            case R.id.personaje_23_frenteB:
                q = 23;
                break;
            case R.id.personaje_24_atrasB:
            case R.id.personaje_24_frenteB:
                q = 24;
                break;
        }

        if (!isBackVisibleContrincante[q]) {
            setRightOut[q].setTarget(imagenFrenteContrincante[q]);
            setLeftIn[q].setTarget(imagenAtrasContrincante[q]);
            setRightOut[q].start();
            setLeftIn[q].start();
            for (int i = 0; i < 25; i++) {
                if (q == i) {
                    isBackVisibleContrincante[q] = true;
                }
            }
        } else {
            setRightOut[q].setTarget(imagenAtrasContrincante[q]);
            setLeftIn[q].setTarget(imagenFrenteContrincante[q]);
            setRightOut[q].start();
            setLeftIn[q].start();
            for (int i = 0; i < 25; i++) {
                if (q == i) {
                    isBackVisibleContrincante[q] = false;
                }
            }
        }
        //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
        if (sonidos == EstadoSonido.SOUND_OFF) {
        } else {
            soundPool.play(sonidoCaras, 1, 1, 1, 0, 1);
        }
    }



    public void opciones() {
        // con este tema personalizado evitamos los bordes por defecto
        dialogOpciones = new Dialog(JuegoLibre.this, R.style.PauseDialog);
        //deshabilitamos el tÃ­tulo por defecto
        dialogOpciones.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogOpciones.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        //obligamos al usuario a pulsar los botones para cerrarlo
        dialogOpciones.setCancelable(false);
        //establecemos el contenido de nuestro dialog
        dialogOpciones.setContentView(R.layout.dialog_opciones);
        dialogOpciones.getWindow().setLayout(getWindowManager().getDefaultDisplay().getWidth(),
                getWindowManager().getDefaultDisplay().getHeight());
        ((TextView) dialogOpciones.findViewById(R.id.tvTituloOpciones)).setTypeface(type);
        dialogOpciones.findViewById(R.id.relativeTablero).setVisibility(View.GONE);

        TextView tvSonido = (TextView) dialogOpciones.findViewById(R.id.tvSonido);
        final Button btnSonido = (Button) dialogOpciones.findViewById(R.id.btnSonido);
        TextView tvMusica = (TextView) dialogOpciones.findViewById(R.id.tvMusica);
        final Button btnMusica = (Button) dialogOpciones.findViewById(R.id.btnMusica);
        Button cerrarX = (Button) dialogOpciones.findViewById(R.id.cerrarX);
        TextView tvGiroAutomatico = (TextView) dialogOpciones.findViewById(R.id.tvGiroAutomatico);
        final Button btnGiroAutomatico = (Button) dialogOpciones.findViewById(R.id.btnGiroAutomatico);
        View relativeGiroAutomatico = dialogOpciones.findViewById(R.id.relativeGiroAutomatico);

        tvSonido.setTypeface(type);
        btnSonido.setTypeface(type);
        tvMusica.setTypeface(type);
        btnMusica.setTypeface(type);
        cerrarX.setTypeface(type);
        tvGiroAutomatico.setTypeface(type);
        btnGiroAutomatico.setTypeface(type);
        relativeGiroAutomatico.setVisibility(View.GONE);
        dialogOpciones.findViewById(R.id.relativeDificultad).setVisibility(View.GONE);
        dialogOpciones.findViewById(R.id.relativeSerie).setVisibility(View.GONE);




        //SETEO
        if (sonidos == 0) {
            btnSonido.setBackgroundResource(R.drawable.button_states_verde);
            btnSonido.setText(getString(R.string.on));
        } else {
            btnSonido.setBackgroundResource(R.drawable.button_states_rosa);
            btnSonido.setText(getString(R.string.off));
        }

        if (reproduciendo == 0) {
            btnMusica.setBackgroundResource(R.drawable.button_states_verde);
            btnMusica.setText(getString(R.string.on));
        } else {
            btnMusica.setBackgroundResource(R.drawable.button_states_rosa);
            btnMusica.setText(getString(R.string.off));
        }

        if (giroAutomatico == true) {
            btnGiroAutomatico.setBackgroundResource(R.drawable.button_states_verde);
            btnGiroAutomatico.setText(getString(R.string.on));
        } else {
            btnGiroAutomatico.setBackgroundResource(R.drawable.button_states_rosa);
            btnGiroAutomatico.setText(getString(R.string.off));
        }

        //PARA FRENAR LA MUSICA Y GUARDAR ESTADO
        settings = this.getApplicationContext().getSharedPreferences(Preferences.PREFS_NAME, 0);
        editor = settings.edit();
        i = new Intent(this, AudioService.class);
        btnMusica.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                if (reproduciendo == 1) {
                    i.putExtra("action", AudioService.START);
                    AudioService.send(getApplicationContext(), i);
                    reproduciendo = 0;
                    btnMusica.setBackgroundResource(R.drawable.button_states_verde);
                    btnMusica.setText(getString(R.string.on));
                } else {
                    i.putExtra("action", AudioService.STOP);
                    AudioService.send(getApplicationContext(), i);
                    reproduciendo = 1;
                    btnMusica.setBackgroundResource(R.drawable.button_states_rosa);
                    btnMusica.setText(getString(R.string.off));
                }
                editor.putInt(Preferences.PREFS_MUSICA, reproduciendo);
                editor.commit();

                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }


        });

        //PARA SILENCIAR SONIDOS
        btnSonido.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sonidos == 0) {
                    editor.putInt(Preferences.PREFS_SOUND, 1);
                    editor.commit();
                    sonidos = 1;
                    btnSonido.setBackgroundResource(R.drawable.button_states_rosa);
                    btnSonido.setText(getString(R.string.off));
                } else {
                    editor.putInt(Preferences.PREFS_SOUND, 0);
                    editor.commit();
                    sonidos = 0;
                    btnSonido.setBackgroundResource(R.drawable.button_states_verde);
                    btnSonido.setText(getString(R.string.on));
                }

                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

            }
        });

        btnGiroAutomatico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (giroAutomatico == false) {
                    btnGiroAutomatico.setBackgroundResource(R.drawable.button_states_verde);
                    btnGiroAutomatico.setText(getString(R.string.on));
                    giroAutomatico=true;
                } else {
                    btnGiroAutomatico.setBackgroundResource(R.drawable.button_states_rosa);
                    btnGiroAutomatico.setText(getString(R.string.off));
                    giroAutomatico=false;
                }
                editor.putBoolean(Preferences.PREFS_GIRO, giroAutomatico);
                editor.commit();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });

        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogOpciones.dismiss();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });
        // Sacar las opciones ocultas para que no queden huecos en la grilla
        android.view.ViewGroup grillaOp = (android.view.ViewGroup) dialogOpciones.findViewById(R.id.gridOpciones);
        for (int k = grillaOp.getChildCount() - 1; k >= 0; k--) {
            if (grillaOp.getChildAt(k).getVisibility() == View.GONE) grillaOp.removeViewAt(k);
        }
        dialogOpciones.show();
    }

    public void dialogSalir() {
        dialogSalir = new Dialog(JuegoLibre.this, R.style.PauseDialog);
        dialogSalir.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogSalir.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogSalir.setCancelable(false);
        dialogSalir.setContentView(R.layout.dialog_abandonar);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogSalir.getWindow().setLayout(width, height);

        TextView tvSalir = (TextView) dialogSalir.findViewById(R.id.tvSalir);
        Button btnSi = (Button) dialogSalir.findViewById(R.id.btnSi);
        Button btnNo = (Button) dialogSalir.findViewById(R.id.btnNo);


        tvSalir.setTypeface(type);
        btnSi.setTypeface(type);
        btnNo.setTypeface(type);


        btnSi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent atras = new Intent(JuegoLibre.this, ModosDeJuego.class);
                atras.putExtra("modo_de_juego", modoJuego);
                startActivity(atras);
                overridePendingTransition(R.anim.slide_out_back, R.anim.slide_in_back);
                JuegoLibre.this.finish();

                dialogSalir.dismiss();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

            }
        });

        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogSalir.dismiss();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

            }
        });

        dialogSalir.show();


    }



    //MODO PANTALLA COMPLETA
    //PARA QUE SE VEA PANTALLA COMPLETA
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
            if (hasFocus) {
                getWindow().getDecorView().
                        setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION // hide nav bar
                                | View.SYSTEM_UI_FLAG_FULLSCREEN // hide status bar
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
        }
    }

    public void mostrarBotones(){
        rbJugador1.setVisibility(View.VISIBLE);
        rbJugador2.setVisibility(View.VISIBLE);
        btnOpciones.setVisibility(View.VISIBLE);
        btnBack.setVisibility(View.VISIBLE);
        btnDarVuelta.setVisibility(View.VISIBLE);

        rbJugador1.startAnimation(animAnticipateOvershoot);
        rbJugador2.startAnimation(animAnticipateOvershoot);
        btnOpciones.startAnimation(animAnticipateOvershoot);
        btnBack.startAnimation(animAnticipateOvershoot);
        btnDarVuelta.startAnimation(animAnticipateOvershoot);
    }

    public void ocultarBotones(){
        rbJugador1.setVisibility(View.INVISIBLE);
        rbJugador2.setVisibility(View.INVISIBLE);
        btnOpciones.setVisibility(View.INVISIBLE);
        btnBack.setVisibility(View.INVISIBLE);
        btnDarVuelta.setVisibility(View.INVISIBLE);
    }


    @Override
    protected void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        //MUSICA
        if (reproduciendo == 0) {
            Intent i = new Intent(this, AudioService.class);
            i.putExtra("action", AudioService.START);
            AudioService.send(getApplicationContext(), i);
        }

    }

    @Override
    protected void onPause() {
        // TODO Auto-generated method stub
        super.onPause();
        //MUSICA
        if (reproduciendo == 0) {
            Intent i = new Intent(this, AudioService.class);
            i.putExtra("action", AudioService.PAUSE);
            AudioService.send(getApplicationContext(), i);
        }

    }

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
        dialogSalir();

    }
}

