package com.sistemasmas.quienesquien.activity;

import com.sistemasmas.quienesquien.service.MaquinaIA;

import com.sistemasmas.quienesquien.Estadisticas;

import com.sistemasmas.quienesquien.ui.StyleableToast;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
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
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.sistemasmas.quienesquien.AudioService;
import com.sistemasmas.quienesquien.EstadoSonido;
import com.sistemasmas.quienesquien.Preferences;
import com.sistemasmas.quienesquien.R;


import static android.widget.Toast.LENGTH_LONG;

/**
 * Created by Pablo on 13/1/2017.
 */

public class ModosDeJuego extends Activity {

    private RadioGroup rgToggle;
    private RadioButton rbToogleA, rbToogleB, rbToogleC;
    private TextView tvModoJuego;
    private Button btnJugar;
    private ImageButton btnOpciones, btnMonedas, btnAyuda, btnInfo;

    //MUSICA Y SONIDO
    private SoundPool soundPool;
    private int sonidoBtn;
    private int reproduciendo;
    private int sonidos;
    Intent i;
    SharedPreferences settings;
    SharedPreferences.Editor editor;
    private int modo=1;

    //FACEBOOK

    //FIREBASE LOGIN CON FACEBOOK
    /*private FirebaseAuth firebaseAuthF;
    private FirebaseAuth.AuthStateListener firebaseAuthListenerF;
    private ProgressBar progressBarF;*/

    //FIREBASE LOGIN CON GOOGLE
    /*private GoogleApiClient googleApiClient;
    private SignInButton signInButton;
    public static final int SIGN_IN_CODE = 777;
    private ProgressBar progressBar;*/


    Animation animAnticipateOvershoot, animAnticipateDesdeAbajo;
    Typeface type;
    public static final String EXTRA_VER_DIARIO = "ver_diario";

    private void pintarNivel() {
        TextView tv = (TextView) findViewById(R.id.tvNivelMenu);
        View barra = findViewById(R.id.barraNivelMenu);
        if (tv == null || barra == null) return;
        tv.setText(com.sistemasmas.quienesquien.Nivel.etiqueta(this));
        if (type != null) tv.setTypeface(type);
        android.view.ViewGroup.LayoutParams lp = barra.getLayoutParams();
        lp.width = (int) (140 * getResources().getDisplayMetrics().density
                * Math.max(0.03f, com.sistemasmas.quienesquien.Nivel.progreso(this)));
        barra.setLayoutParams(lp);
    }
    private Dialog dialogOpciones = null;
    private Dialog dialogComoJugar = null;
    private Dialog dialogInformacion = null;
    private boolean giroAutomatico;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.modos_juego);


        rgToggle=(RadioGroup)findViewById(R.id.rgToggle);
        rbToogleA=(RadioButton)findViewById(R.id.rbToogleA);
        rbToogleB=(RadioButton)findViewById(R.id.rbToogleB);
        rbToogleC=(RadioButton)findViewById(R.id.rbToogleC);
        tvModoJuego=(TextView)findViewById(R.id.tvModoJuego);
        btnJugar=(Button) findViewById(R.id.btnJugar);
        btnOpciones = (ImageButton) findViewById(R.id.btnOpciones);
        btnMonedas = (ImageButton) findViewById(R.id.btnMonedas);
        btnAyuda = (ImageButton) findViewById(R.id.btnAyuda);
        btnInfo = (ImageButton) findViewById(R.id.btnInfo);

        final Typeface type2 = Typeface.createFromAsset(getAssets(),"Fonts/Sketch 3D.otf");
        type = Typeface.createFromAsset(getAssets(), "Fonts/DK Harimau Dua.otf");
        rbToogleA.setTypeface(type);
        rbToogleB.setTypeface(type);
        rbToogleC.setTypeface(type);
        tvModoJuego.setTypeface(type);
        btnJugar.setTypeface(type);

        //CARGO ESTADO DE LA MUSICA Y DEL SONIDO
        final SharedPreferences settings = getSharedPreferences(Preferences.PREFS_NAME, 0);
        reproduciendo = settings.getInt(Preferences.PREFS_MUSICA, EstadoSonido.MUSICA_ON);
        sonidos= settings.getInt(Preferences.PREFS_SOUND, EstadoSonido.SOUND_ON);
        this.setVolumeControlStream(AudioManager.STREAM_MUSIC);

        soundPool = new SoundPool( 5, AudioManager.STREAM_MUSIC , 0);
        sonidoBtn = soundPool.load(getBaseContext(), R.raw.multiple_click, 0);

        //CARGO EL ESTADO PARA VER SI SE DAN VUELTA AUTOMATICAMENTE O MANUALMENTE
        giroAutomatico = settings.getBoolean(Preferences.PREFS_GIRO, false);

        //AL REGRESAR DEL JUEGO, DEJO APRETADO EL RADIOBOTON QUE ESTABA
        Intent mIntent = getIntent();
        modo = mIntent.getIntExtra("modo_de_juego", 1);
        if(modo==1){
            rbToogleA.setChecked(true);
        }else if(modo==2){
            rbToogleB.setChecked(true);
        }else if(modo==3){
            rbToogleC.setChecked(true);
        }

        //FACEBOOK
        //INICIO DE SESION
        /*callbackManager = CallbackManager.Factory.create();
        loginButton = (LoginButton) findViewById(R.id.loginButton);

        loginButton.registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {

                handleFacebookAccesToken(loginResult.getAccessToken());
            }
            @Override
            public void onCancel() {
                Toast.makeText(ModosDeJuego.this, "CANCELADO", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onError(FacebookException error) {
                Toast.makeText(ModosDeJuego.this, "OCURRIO ERROR", Toast.LENGTH_SHORT).show();
            }
        });*/

        //FIREBASE LOGIN CON FACEBOOK

        //para administrar la autenticacion
        /*firebaseAuthF = FirebaseAuth.getInstance();
        firebaseAuthListenerF = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuthF) {
                //se ejecuta cuando detecta algun cambio en la autenticación
                //verifico si hay algun usuario valido
                FirebaseUser user= firebaseAuthF.getCurrentUser();
                if(user!=null){
                    //inicio de sesion correcto
                    irAModoOnline();
                }
            }
        };*/

        //FIREBASE LOGIN CON GOOGLE
        /*GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleApiClient = new GoogleApiClient.Builder(this)
                .enableAutoManage(this, this)
                .addApi(Auth.GOOGLE_SIGN_IN_API, gso)
                .build();

        signInButton = (SignInButton) findViewById(R.id.signInButton);

        signInButton.setSize(SignInButton.SIZE_WIDE);

        signInButton.setColorScheme(SignInButton.COLOR_DARK);

        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = Auth.GoogleSignInApi.getSignInIntent(googleApiClient);
                startActivityForResult(intent, SIGN_IN_CODE);
            }
        });


        firebaseAuth = FirebaseAuth.getInstance();
        firebaseAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null) {
                    goMainScreen();
                }
            }
        };

        progressBar = (ProgressBar) findViewById(R.id.progressBar);*/


        //ANIMACION BOTONES
        animAnticipateDesdeAbajo = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anticipate_desdeabajo);
        animAnticipateOvershoot= AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anticipate_overshoot);
        //btnJugar.startAnimation(animAnticipateOvershoot);

        btnOpciones.startAnimation(animAnticipateDesdeAbajo);
        btnMonedas.startAnimation(animAnticipateDesdeAbajo);
        btnInfo.startAnimation(animAnticipateDesdeAbajo);
        btnAyuda.startAnimation(animAnticipateDesdeAbajo);

        armarPantallaNueva();

        btnJugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(modo==1) {
                    Intent intent = new Intent(ModosDeJuego.this, com.sistemasmas.quienesquien.activity.Juego.class);
                    intent.putExtra("modo_de_juego", modo);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                    ModosDeJuego.this.finish();

                }
                else if(modo==2){
                    dialogDondeJugar();
                }
                else if(modo==3){
                    Intent intent = new Intent(ModosDeJuego.this, com.sistemasmas.quienesquien.activity.JuegoLibre.class);
                    intent.putExtra("modo_de_juego", modo);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                    ModosDeJuego.this.finish();
                }
                //PARA SABER SI SE REPRODUCE EL SONIDO DEL BOTON
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

            }
        });

        if(rbToogleA.isChecked()){
            tvModoJuego.setText(textoModoMaquina());
                actualizarTarjetas();
            tvModoJuego.setTextColor(getResources().getColor(R.color.rosa));
            modo=1;
            /*btnJugar.setVisibility(View.VISIBLE);
            loginButton.setVisibility(View.GONE);*/
        }
        else if(rbToogleB.isChecked()){
            tvModoJuego.setText(getString(R.string.juega_amigo));
            tvModoJuego.setTextColor(getResources().getColor(R.color.amarillo));
            modo=2;
            /*btnJugar.setVisibility(View.VISIBLE);
            loginButton.setVisibility(View.GONE);*/
        }
        else if(rbToogleC.isChecked()){
            tvModoJuego.setText(getString(R.string.juega_libre));
            tvModoJuego.setTextColor(getResources().getColor(R.color.turquesa));
            modo=3;
            /*btnJugar.setVisibility(View.INVISIBLE);
            loginButton.setVisibility(View.VISIBLE);*/
        }

        rbToogleA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tvModoJuego.setText(textoModoMaquina());
                actualizarTarjetas();
                tvModoJuego.setTextColor(getResources().getColor(R.color.rosa));

                /*StyleableToast st = new StyleableToast
                        .Builder(ModosDeJuego.this)
                        .text("Hello world!")
                        .textColor(Color.WHITE)
                        .backgroundColor(ContextCompat.getColor(ModosDeJuego.this, R.color.rosa))
                        .typeface(type)
                        .duration(LENGTH_LONG)
                        .build();
                st.show();*/


                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if(sonidos== EstadoSonido.SOUND_OFF){
                }else{
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                modo=1;
                /*btnJugar.setVisibility(View.VISIBLE);
                loginButton.setVisibility(View.GONE);*/
            }
        });

        rbToogleB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tvModoJuego.setText(getString(R.string.juega_amigo));
                tvModoJuego.setTextColor(getResources().getColor(R.color.amarillo));
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if(sonidos== EstadoSonido.SOUND_OFF){
                }else{
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                modo=2;
                /*btnJugar.setVisibility(View.VISIBLE);
                loginButton.setVisibility(View.GONE);*/
            }
        });

        rbToogleC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tvModoJuego.setText(getString(R.string.juega_libre));
                tvModoJuego.setTextColor(getResources().getColor(R.color.turquesa));
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if(sonidos== EstadoSonido.SOUND_OFF){
                }else{
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                modo=3;
                /*btnJugar.setVisibility(View.INVISIBLE);
                loginButton.setVisibility(View.VISIBLE);*/
            }
        });

        btnMonedas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                estadisticas();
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

        btnAyuda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                comoJugar();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });

        findViewById(R.id.btnMiTablero).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                startActivity(new android.content.Intent(ModosDeJuego.this, MiTablero.class));
            }
        });
        findViewById(R.id.btnMiTablero).startAnimation(animAnticipateDesdeAbajo);

        btnInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                informacion();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });


    }

    //FIREBASE LOGIN CON FACEBOOK
    //inicio de sesion
    /*private void handleFacebookAccesToken(AccessToken accessToken) {
        //ya iniciado en facebook, el loginbutton lo oculto y muestro el progressbar de firebase
        progressBar.setVisibility(View.VISIBLE);
        loginButton.setVisibility(View.GONE);
        AuthCredential credential = FacebookAuthProvider.getCredential(accessToken.getToken());
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                //se ejecuta cuando termina todo el proceso de autenticación
                if (!task.isSuccessful()) {
                    Toast.makeText(ModosDeJuego.this, "ERROR LOGIN FIREBASE", Toast.LENGTH_SHORT).show();
                }
                //al terminar oculto el progressbar y muestro el loginbutton
                progressBar.setVisibility(View.GONE);
                loginButton.setVisibility(View.VISIBLE);

            }        });
    }*/

    //FACEBOOK
    /*@Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        callbackManager.onActivityResult(requestCode, resultCode, data);
    }*/
    //FACEBOOK
    /*public void irAModoOnline(){
        //AL INICIAR SESION VOY A LA PANTALLA ONLINE
        Intent intent = new Intent(this, JuegoOnline.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }




    private void handleSignInResult(GoogleSignInResult result) {
        if (result.isSuccess()) {
            firebaseAuthWithGoogle(result.getSignInAccount());
        } else {
            Toast.makeText(this, "No pudo iniciar sesión", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SIGN_IN_CODE) {
            GoogleSignInResult result = Auth.GoogleSignInApi.getSignInResultFromIntent(data);
            handleSignInResult(result);
        }
    }


    private void firebaseAuthWithGoogle(GoogleSignInAccount signInAccount) {

        progressBar.setVisibility(View.VISIBLE);
        signInButton.setVisibility(View.GONE);

        AuthCredential credential = GoogleAuthProvider.getCredential(signInAccount.getIdToken(), null);
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {

                progressBar.setVisibility(View.GONE);
                signInButton.setVisibility(View.VISIBLE);

                if (!task.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "no pudo autenticarse", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void goMainScreen() {
        Intent intent = new Intent(this, JuegoLibre.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        //FIREBASE LOGIN CON FACEBOOK
        //empiezo a escuchar con el oyente
        firebaseAuthF.addAuthStateListener(firebaseAuthListenerF);
        firebaseAuth.addAuthStateListener(firebaseAuthListener);

    }

    @Override
    protected void onStop() {
        super.onStop();
        //FIREBASE LOGIN CON GOOGLE
        //dejo de escuchar con el oyente
        firebaseAuth.removeAuthStateListener(firebaseAuthListener);
        if (firebaseAuthListener != null) {
            firebaseAuth.removeAuthStateListener(firebaseAuthListener);
        }
    }*/


    public void opciones() {
        // con este tema personalizado evitamos los bordes por defecto
        dialogOpciones = new Dialog(ModosDeJuego.this, R.style.PauseDialog);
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

        TextView tvSonido = (TextView) dialogOpciones.findViewById(R.id.tvSonido);
        final Button btnSonido = (Button) dialogOpciones.findViewById(R.id.btnSonido);
        TextView tvMusica = (TextView) dialogOpciones.findViewById(R.id.tvMusica);
        final Button btnMusica = (Button) dialogOpciones.findViewById(R.id.btnMusica);
        Button cerrarX = (Button) dialogOpciones.findViewById(R.id.cerrarX);
        TextView tvGiroAutomatico = (TextView) dialogOpciones.findViewById(R.id.tvGiroAutomatico);
        final Button btnGiroAutomatico = (Button) dialogOpciones.findViewById(R.id.btnGiroAutomatico);

        tvSonido.setTypeface(type);
        btnSonido.setTypeface(type);
        tvMusica.setTypeface(type);
        btnMusica.setTypeface(type);
        cerrarX.setTypeface(type);
        tvGiroAutomatico.setTypeface(type);
        btnGiroAutomatico.setTypeface(type);
        com.sistemasmas.quienesquien.TableroAleatorio.configurarBoton(this,
                (Button) dialogOpciones.findViewById(R.id.btnTablero),
                (TextView) dialogOpciones.findViewById(R.id.tvTablero), type, new Runnable() {
                    @Override
                    public void run() {
                        if (sonidos != EstadoSonido.SOUND_OFF) {
                            soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                        }
                    }
                });
        // Dificultad y "al mejor de" son solo contra la máquina
        if (modo != 1) {
            dialogOpciones.findViewById(R.id.relativeDificultad).setVisibility(View.GONE);
            dialogOpciones.findViewById(R.id.relativeSerie).setVisibility(View.GONE);
        }
        com.sistemasmas.quienesquien.Serie.configurarBoton(this, (Button) dialogOpciones.findViewById(R.id.btnSerie),
                (TextView) dialogOpciones.findViewById(R.id.tvSerie), type, new Runnable() {
                    @Override
                    public void run() {
                        if (sonidos != EstadoSonido.SOUND_OFF) {
                            soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                        }
                        if (modo == 1) {
                            tvModoJuego.setText(textoModoMaquina());
                actualizarTarjetas();
                        }
                    }
                });
        MaquinaIA.configurarBoton(this, (Button) dialogOpciones.findViewById(R.id.btnDificultad),
                (TextView) dialogOpciones.findViewById(R.id.tvDificultad), type, new Runnable() {
                    @Override
                    public void run() {
                        if (sonidos != EstadoSonido.SOUND_OFF) {
                            soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                        }
                        if (modo == 1) {
                            tvModoJuego.setText(textoModoMaquina());
                actualizarTarjetas();
                        }
                    }
                });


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
        com.sistemasmas.quienesquien.ModoFichas.configurarBoton(this, btnGiroAutomatico, tvGiroAutomatico, type,
                new Runnable() {
                    @Override
                    public void run() {
                        if (sonidos != EstadoSonido.SOUND_OFF) {
                            soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                        }
                    }
                });
        // Aviso diario del Personaje del día
        final TextView tvNotif = (TextView) dialogOpciones.findViewById(R.id.tvNotif);
        final Button btnNotif = (Button) dialogOpciones.findViewById(R.id.btnNotif);
        tvNotif.setTypeface(type);
        btnNotif.setTypeface(type);
        final Runnable pintarNotif = new Runnable() {
            @Override
            public void run() {
                boolean si = com.sistemasmas.quienesquien.Recordatorio.activado(ModosDeJuego.this);
                btnNotif.setBackgroundResource(si ? R.drawable.button_states_verde : R.drawable.button_states_rosa);
                btnNotif.setText(getString(si ? R.string.on : R.string.off));
            }
        };
        pintarNotif.run();
        btnNotif.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.sistemasmas.quienesquien.Recordatorio.setActivado(ModosDeJuego.this,
                        !com.sistemasmas.quienesquien.Recordatorio.activado(ModosDeJuego.this));
                pintarNotif.run();
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });
        // Ver la guía de nuevo
        final TextView tvGuia = (TextView) dialogOpciones.findViewById(R.id.tvGuia);
        final Button btnGuia = (Button) dialogOpciones.findViewById(R.id.btnGuia);
        tvGuia.setTypeface(type);
        btnGuia.setTypeface(type);
        btnGuia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.sistemasmas.quienesquien.Guia.reiniciar(ModosDeJuego.this);
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                dialogOpciones.dismiss();
                guiaMenu(400);
            }
        });
        // Calificar en Play Store (siempre disponible, además del pedido automático)
        final TextView tvCalificar = (TextView) dialogOpciones.findViewById(R.id.tvCalificar);
        final Button btnCalificar = (Button) dialogOpciones.findViewById(R.id.btnCalificar);
        tvCalificar.setTypeface(type);
        btnCalificar.setTypeface(type);
        btnCalificar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                String paquete = com.sistemasmas.quienesquien.Enlaces.PAQUETE;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=" + paquete)));
                } catch (Exception e) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(
                                "https://play.google.com/store/apps/details?id=" + paquete)));
                    } catch (Exception ignored) { }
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


    // "Juega contra la máquina!" + la dificultad elegida, más chica abajo
    private CharSequence textoModoMaquina() {
        String titulo = getString(R.string.juega_android);
        String sub = getString(R.string.dificultad) + ": " + MaquinaIA.nombre(this);
        int largo = com.sistemasmas.quienesquien.Serie.getLargo(this);
        if (largo > 1) {
            sub += "  ·  " + com.sistemasmas.quienesquien.Serie.nombre(this, largo);
        }
        android.text.SpannableString sp = new android.text.SpannableString(titulo + "\n" + sub);
        sp.setSpan(new android.text.style.RelativeSizeSpan(0.45f), titulo.length() + 1, sp.length(), 0);
        return sp;
    }

    //PANTALLA DE ESTADISTICAS (BOTON DEL TROFEO)
    private boolean confirmarReinicio = false;

    public void estadisticas() {
        final Dialog dialog = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.dialog_estadisticas);
        Display dm = getWindowManager().getDefaultDisplay();
        dialog.getWindow().setLayout(dm.getWidth(), dm.getHeight());

        // Toda la letra con la tipografía del juego
        aplicarFuente(dialog.findViewById(R.id.cajaEstadisticas));
        final Button btnReiniciar = (Button) dialog.findViewById(R.id.btnReiniciarEstadisticas);
        Button btnCerrar = (Button) dialog.findViewById(R.id.btnCerrarEstadisticas);
        llenarEstadisticas(dialog);

        confirmarReinicio = false;
        btnReiniciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                if (!confirmarReinicio) {
                    confirmarReinicio = true;
                    btnReiniciar.setText(getString(R.string.reiniciar_confirmar));
                    btnReiniciar.setTextColor(0xFFE53935);
                } else {
                    confirmarReinicio = false;
                    Estadisticas.reiniciar(ModosDeJuego.this);
                    btnReiniciar.setText(getString(R.string.reiniciar));
                    btnReiniciar.setTextColor(0xFF999999);
                    llenarEstadisticas(dialog);
                    new StyleableToast.Builder(ModosDeJuego.this)
                            .text(getString(R.string.reiniciado))
                            .textColor(Color.WHITE)
                            .typeface(type)
                            .backgroundColor(ContextCompat.getColor(ModosDeJuego.this, R.color.rosa))
                            .build().show();
                }
            }
        });

        Button btnLogros = (Button) dialog.findViewById(R.id.btnLogros);
        btnLogros.setText(getString(R.string.logros) + "  " + com.sistemasmas.quienesquien.Logros.cantidadDesbloqueados(this)
                + "/" + com.sistemasmas.quienesquien.Logros.TODOS.length);
        btnLogros.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                Display d2 = getWindowManager().getDefaultDisplay();
                com.sistemasmas.quienesquien.Logros.mostrar(ModosDeJuego.this, d2.getWidth(), d2.getHeight(), type);
            }
        });

        btnCerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                dialog.dismiss();
            }
        });

        dialog.show();
        // Los datos aparecen uno atrás de otro
        android.view.ViewGroup grid = (android.view.ViewGroup) ((View) dialog.findViewById(R.id.datoPartidasNum))
                .getParent().getParent().getParent();
        for (int k = 0; k < grid.getChildCount(); k++) {
            View v = grid.getChildAt(k);
            v.setScaleX(0f);
            v.setScaleY(0f);
            v.animate().scaleX(1f).scaleY(1f).setStartDelay(70L * k).setDuration(280)
                    .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
        }
    }

    private void aplicarFuente(View v) {
        if (v instanceof TextView) {
            ((TextView) v).setTypeface(type);
        } else if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) aplicarFuente(g.getChildAt(i));
        }
    }

    private void dato(Dialog d, int idNum, int idTxt, String num, int texto) {
        ((TextView) d.findViewById(idNum)).setText(num);
        ((TextView) d.findViewById(idTxt)).setText(getString(texto));
    }

    private void llenarEstadisticas(Dialog d) {
        Estadisticas e = Estadisticas.leer(this);
        ((TextView) d.findViewById(R.id.tvPorcentaje)).setText(e.getPorcentajeVictorias() + "%");
        ((TextView) d.findViewById(R.id.tvGanadasPerdidas)).setText(
                getString(R.string.est_ganadas_perdidas, e.ganadas, e.getPerdidas()));
        ((com.sistemasmas.quienesquien.ui.AnilloView) d.findViewById(R.id.anilloVictorias))
                .setValores(e.ganadas, e.getPerdidas());
        dato(d, R.id.datoPartidasNum, R.id.datoPartidasTxt, String.valueOf(e.jugadas), R.string.est_jugadas);
        dato(d, R.id.datoRachaNum, R.id.datoRachaTxt, String.valueOf(e.racha), R.string.est_racha);
        dato(d, R.id.datoMejorRachaNum, R.id.datoMejorRachaTxt, String.valueOf(e.mejorRacha), R.string.est_mejor_racha);
        dato(d, R.id.datoPreguntasNum, R.id.datoPreguntasTxt,
                e.menosPreguntas == 0 ? "-" : String.valueOf(e.menosPreguntas), R.string.est_menos_preguntas);
        dato(d, R.id.datoTiempoNum, R.id.datoTiempoTxt, Estadisticas.formatoTiempo(e.mejorTiempoSeg), R.string.est_mejor_tiempo);
        dato(d, R.id.datoSeriesNum, R.id.datoSeriesTxt, e.seriesGanadas + " / " + e.seriesJugadas, R.string.est_series);
        ((TextView) d.findViewById(R.id.tvMonedasEst)).setText(
                String.valueOf(com.sistemasmas.quienesquien.Monedas.saldo(this)));
    }

    private android.text.SpannableString caja(int numero, int etiqueta) {
        String n = String.valueOf(numero);
        android.text.SpannableString s = new android.text.SpannableString(n + "\n" + getString(etiqueta));
        s.setSpan(new android.text.style.RelativeSizeSpan(1.8f), 0, n.length(), 0);
        return s;
    }

    public void comoJugar(){
        dialogComoJugar = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        dialogComoJugar.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogComoJugar.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogComoJugar.setCancelable(false);
        dialogComoJugar.setContentView(R.layout.dialog_comojugar);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogComoJugar.getWindow().setLayout(width, height);

        TextView tvTitulo = (TextView) dialogComoJugar.findViewById(R.id.tvTitulo);
        TextView tvComoJuego = (TextView) dialogComoJugar.findViewById(R.id.tvComoJuego);
        Button btnAceptar = (Button) dialogComoJugar.findViewById(R.id.btnAceptar);


        aplicarFuente(dialogComoJugar.findViewById(R.id.linearDialog));


        btnAceptar.setOnClickListener(new View.OnClickListener() {
                                          @Override
                                          public void onClick(View view) {
                                              dialogComoJugar.dismiss();

                                              //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                                              if (sonidos == EstadoSonido.SOUND_OFF) {
                                              } else {
                                                  soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                                              }

                                          }
                                      });
        dialogComoJugar.show();
    }

    public void informacion(){
        dialogInformacion = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        dialogInformacion.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogInformacion.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogInformacion.setCancelable(false);
        dialogInformacion.setContentView(R.layout.dialog_info);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogInformacion.getWindow().setLayout(width, height);

        //TextView tvTitulo = (TextView) dialogInformacion.findViewById(R.id.tvTitulo);
        TextView tvInfo = (TextView) dialogInformacion.findViewById(R.id.tvInfo);
        Button cerrarX = (Button) dialogInformacion.findViewById(R.id.cerrarX);
        Button btnCompartir = (Button) dialogInformacion.findViewById(R.id.btnCompartir);
        Button btnCalificar = (Button) dialogInformacion.findViewById(R.id.btnCalificar);
        Button btnSugerencias = (Button) dialogInformacion.findViewById(R.id.btnSugerencias);

        btnCompartir.setTypeface(type);
        tvInfo.setTypeface(type);
        cerrarX.setTypeface(type);
        btnCalificar.setTypeface(type);
        btnSugerencias.setTypeface(type);
        aplicarFuente(dialogInformacion.findViewById(R.id.linearDialog));
        try {
            ((TextView) dialogInformacion.findViewById(R.id.tvVersion)).setText(getString(R.string.version_app,
                    getPackageManager().getPackageInfo(getPackageName(), 0).versionName));
        } catch (Exception ignorada) { }

        dialogInformacion.findViewById(R.id.tvPrivacidad).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(com.sistemasmas.quienesquien.Enlaces.PRIVACIDAD)));
                } catch (Exception ignorada) { }
            }});

        btnCalificar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + com.sistemasmas.quienesquien.Enlaces.PAQUETE)));
            }});

        btnCompartir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_SUBJECT, getResources().getString(R.string.app_name));
                String texto = getResources().getString(R.string.compartir_juego) + " " + com.sistemasmas.quienesquien.Enlaces.app();
                i.putExtra(Intent.EXTRA_TEXT, texto);
                startActivity(Intent.createChooser(i, "choose one"));

            }});

        btnSugerencias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:")); // only email apps should handle this
                intent.putExtra(Intent.EXTRA_EMAIL, new String[] {"sistemasmasmas@gmail.com"});
                intent.putExtra(Intent.EXTRA_SUBJECT, "Sugerencias " + getString(R.string.app_name));
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                }
            }});


        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogInformacion.dismiss();

                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

            }
        });
        dialogInformacion.show();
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





    // Primera vez en el menú: señala por dónde empezar
    private void guiaMenu(long demora) {
        if (com.sistemasmas.quienesquien.Guia.visto(this, "menu_inicio")) return;
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) return;
                View t = findViewById(R.id.tarjeta1);
                com.sistemasmas.quienesquien.Guia.mostrar(ModosDeJuego.this, "menu_inicio",
                        getString(R.string.tip_menu_inicio), type, t);
            }
        }, demora);
    }

    @Override
    protected void onResume() {
        if (girarCara != null) {
            manejadorCaras.removeCallbacks(girarCara);
            manejadorCaras.postDelayed(girarCara, 1500);
        }
        // TODO Auto-generated method stub
        //MUSICA
        super.onResume();
        com.sistemasmas.quienesquien.Recordatorio.programar(this);
        pintarNivel();
        // Después del primer Personaje del día se pide permiso para avisar; si no, quizás la reseña
        if (!com.sistemasmas.quienesquien.Recordatorio.pedirPermiso(this, false)) {
            com.sistemasmas.quienesquien.Resena.pedirSiCorresponde(this);
        }
        if(reproduciendo==0){
            Intent i = new Intent(this, AudioService.class);
            i.putExtra("action", AudioService.START);
            AudioService.send(getApplicationContext(), i);
        }

    }

    @Override
    protected void onPause() {
        if (girarCara != null) manejadorCaras.removeCallbacks(girarCara);
        // TODO Auto-generated method stub
        //MUSICA
        super.onPause();
        if(reproduciendo==0){
            Intent i = new Intent(this, AudioService.class);
            i.putExtra("action", AudioService.PAUSE);
            AudioService.send(getApplicationContext(), i);
        }

    }


    /*@Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }*/

    // Contra un amigo: en el mismo celular o online (cada uno en el suyo)
    private void dialogDondeJugar() {
        final Dialog d = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setCanceledOnTouchOutside(true);
        d.setContentView(R.layout.dialog_donde_jugar);
        Display dm = getWindowManager().getDefaultDisplay();
        d.getWindow().setLayout(dm.getWidth(), dm.getHeight());
        Button este = (Button) d.findViewById(R.id.btnEsteCelular);
        Button onl = (Button) d.findViewById(R.id.btnOnline);
        ((TextView) d.findViewById(R.id.tvDondeJugar)).setText(getString(R.string.online_con_quien));
        este.setText(getString(R.string.online_con_amigo));
        onl.setText(getString(R.string.online_con_mundo));
        ((TextView) d.findViewById(R.id.tvDondeJugar)).setTypeface(type);
        este.setTypeface(type);
        onl.setTypeface(type);
        este.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
                Intent intent = new Intent(ModosDeJuego.this, JuegoOnline.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                ModosDeJuego.this.finish();
            }
        });
        onl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
                startActivity(new Intent(ModosDeJuego.this, JuegoOnline.class)
                        .putExtra(JuegoOnline.EXTRA_MUNDO, true));
                overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                ModosDeJuego.this.finish();
            }
        });
        d.show();
    }

    // ===== PANTALLA PRINCIPAL NUEVA =====
    private final android.os.Handler manejadorCaras = new android.os.Handler();
    private final java.util.Random azar = new java.util.Random();
    private ImageView[] carasMenu;
    private int[] pjMenu;
    private Runnable girarCara;

    private void armarPantallaNueva() {
        ((TextView) findViewById(R.id.tvTituloJuego)).setTypeface(type);
        ((TextView) findViewById(R.id.tvSubtituloJuego)).setTypeface(type);
        for (int n = 1; n <= 3; n++) {
            int idT = getResources().getIdentifier("tituloTarjeta" + n, "id", getPackageName());
            int idS = getResources().getIdentifier("subTarjeta" + n, "id", getPackageName());
            ((TextView) findViewById(idT)).setTypeface(type);
            ((TextView) findViewById(idS)).setTypeface(type);
            final int m = n;
            View tarjeta = findViewById(getResources().getIdentifier("tarjeta" + n, "id", getPackageName()));
            tarjeta.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (m == 3) {
                        dialogElegirTablero();
                        return;
                    }
                    modo = m;
                    if (m == 1) rbToogleA.setChecked(true);
                    else if (m == 2) rbToogleB.setChecked(true);
                    else rbToogleC.setChecked(true);
                    btnJugar.performClick();
                }
            });
            tarjeta.setTranslationX(400f);
            tarjeta.setAlpha(0f);
            tarjeta.animate().translationX(0f).alpha(1f).setStartDelay(120L * n).setDuration(350)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
        actualizarTarjetas();
        armarDiario();
        com.sistemasmas.quienesquien.Cierres.ofrecerReporte(this);
        com.sistemasmas.quienesquien.Tienda.regaloDeBienvenida(this, type, new Runnable() {
            @Override
            public void run() {
                guiaMenu(900);
            }
        });
        if (getIntent().getBooleanExtra(EXTRA_VER_DIARIO, false)) {
            final int hoy = com.sistemasmas.quienesquien.Diario.numeroDeHoy();
            if (com.sistemasmas.quienesquien.Diario.jugado(this, hoy)) {
                new android.os.Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!isFinishing()) dialogDiarioHecho(hoy);
                    }
                }, 500);
            }
        }
        findViewById(R.id.btnMisiones).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                dialogMisiones();
            }
        });
        // Punto rojo si hoy todavía no jugaste (la racha espera)
        findViewById(R.id.puntoMisiones).setVisibility(
                com.sistemasmas.quienesquien.Misiones.jugoHoy(this) ? View.GONE : View.VISIBLE);

        // Tablerito de 8 caras que se dan vuelta solas
        android.widget.GridLayout grid = (android.widget.GridLayout) findViewById(R.id.gridCaras);
        int lado = (int) (66 * getResources().getDisplayMetrics().density);
        int margen = (int) (4 * getResources().getDisplayMetrics().density);
        carasMenu = new ImageView[8];
        pjMenu = new int[8];
        java.util.List<Integer> todos = new java.util.ArrayList<>();
        for (int i = 1; i <= com.sistemasmas.quienesquien.TableroAleatorio.TOTAL; i++) todos.add(i);
        java.util.Collections.shuffle(todos, azar);
        for (int i = 0; i < 8; i++) {
            ImageView iv = new ImageView(this);
            android.widget.GridLayout.LayoutParams lp = new android.widget.GridLayout.LayoutParams();
            lp.width = lado;
            lp.height = lado;
            lp.setMargins(margen, margen, margen, margen);
            iv.setLayoutParams(lp);
            iv.setBackgroundResource(R.drawable.button_states_ficha_verde);
            iv.setPadding(margen, margen, margen, margen);
            pjMenu[i] = todos.get(i);
            ponerCaraMenu(iv, pjMenu[i]);
            grid.addView(iv);
            carasMenu[i] = iv;
        }
        girarCara = new Runnable() {
            @Override
            public void run() {
                final int i = azar.nextInt(8);
                int nuevo;
                boolean repetido;
                do {
                    nuevo = 1 + azar.nextInt(com.sistemasmas.quienesquien.TableroAleatorio.TOTAL);
                    repetido = false;
                    for (int k : pjMenu) if (k == nuevo) repetido = true;
                } while (repetido);
                final int elegido = nuevo;
                final ImageView iv = carasMenu[i];
                iv.animate().scaleX(0f).setDuration(160).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        pjMenu[i] = elegido;
                        ponerCaraMenu(iv, elegido);
                        iv.animate().scaleX(1f).setDuration(160).start();
                    }
                }).start();
                manejadorCaras.postDelayed(this, 1300);
            }
        };
    }

    private void ponerCaraMenu(ImageView iv, int pj) {
        int res = getResources().getIdentifier(String.format(java.util.Locale.US, "pj_%03d", pj), "drawable", getPackageName());
        if (res != 0) iv.setImageResource(res);
    }

    private void actualizarTarjetas() {
        TextView sub = (TextView) findViewById(R.id.subTarjeta1);
        if (sub == null) return;
        String t = getString(R.string.dificultad) + ": " + MaquinaIA.nombre(this);
        int largo = com.sistemasmas.quienesquien.Serie.getLargo(this);
        if (largo > 1) t += "  ·  " + com.sistemasmas.quienesquien.Serie.nombre(this, largo);
        sub.setText(t);
    }

    // Libre: elegir uno de los 4 tableros fijos
    private void dialogElegirTablero() {
        final Dialog d = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setCanceledOnTouchOutside(true);
        d.setContentView(R.layout.dialog_elegir_tablero);
        Display dm = getWindowManager().getDefaultDisplay();
        d.getWindow().setLayout(dm.getWidth(), dm.getHeight());
        ((TextView) d.findViewById(R.id.tvElegirTablero)).setTypeface(type);
        ((TextView) d.findViewById(R.id.tvAyudaTablero)).setTypeface(type);
        LinearLayout cont = (LinearLayout) d.findViewById(R.id.contenedorTableros);
        float den = getResources().getDisplayMetrics().density;
        int[] fondos = {R.drawable.button_states_rosa, R.drawable.button_states_amarillo,
                R.drawable.button_states_turquesa, R.drawable.button_states_verde};
        for (int t = 0; t < 4; t++) {
            final long semilla = com.sistemasmas.quienesquien.TableroAleatorio.FIJOS[t];
            int[] pjs = com.sistemasmas.quienesquien.TableroAleatorio.personajesDe(semilla);
            LinearLayout caja = new LinearLayout(this);
            caja.setOrientation(LinearLayout.VERTICAL);
            caja.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            caja.setBackgroundResource(fondos[t]);
            caja.setPadding((int) (10 * den), (int) (8 * den), (int) (10 * den), (int) (12 * den));
            LinearLayout.LayoutParams lpc = new LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            lpc.setMargins((int) (6 * den), 0, (int) (6 * den), 0);
            caja.setLayoutParams(lpc);
            android.widget.GridLayout g = new android.widget.GridLayout(this);
            g.setColumnCount(2);
            for (int k = 1; k <= 4; k++) {
                ImageView iv = new ImageView(this);
                android.widget.GridLayout.LayoutParams lp = new android.widget.GridLayout.LayoutParams();
                lp.width = (int) (44 * den);
                lp.height = (int) (44 * den);
                lp.setMargins((int) (2 * den), (int) (2 * den), (int) (2 * den), (int) (2 * den));
                iv.setLayoutParams(lp);
                iv.setBackgroundResource(R.drawable.tarjeta_cara);
                String nombre = pjs == null ? "personaje" + (k * 5)
                        : String.format(java.util.Locale.US, "pj_%03d", pjs[k * 5]);
                iv.setImageResource(getResources().getIdentifier(nombre, "drawable", getPackageName()));
                g.addView(iv);
            }
            caja.addView(g);
            TextView tv = new TextView(this);
            tv.setText(t == 0 ? getString(R.string.tablero_clasico) : getString(R.string.tablero_numero, t + 1));
            tv.setTypeface(type);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(18);
            tv.setGravity(android.view.Gravity.CENTER);
            caja.addView(tv);
            caja.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    d.dismiss();
                    Intent intent = new Intent(ModosDeJuego.this, JuegoLibre.class);
                    intent.putExtra("modo_de_juego", 3);
                    intent.putExtra("tablero_fijo", semilla);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                    ModosDeJuego.this.finish();
                }
            });
            cont.addView(caja);
        }
        d.show();
    }

    // ===== PERSONAJE DEL DÍA =====
    private void armarDiario() {
        final int n = com.sistemasmas.quienesquien.Diario.numeroDeHoy();
        TextView t = (TextView) findViewById(R.id.tituloDiario);
        TextView sub = (TextView) findViewById(R.id.subDiario);
        t.setTypeface(type);
        sub.setTypeface(type);
        t.setText(getString(R.string.diario_titulo, n));
        if (com.sistemasmas.quienesquien.Diario.jugado(this, n)) {
            int r = com.sistemasmas.quienesquien.Diario.resultado(this, n);
            sub.setText(r < 100 ? getString(R.string.diario_hecho_gane, r) : getString(R.string.diario_hecho_perdi));
            ((TextView) findViewById(R.id.flechaDiario)).setText("📤");
        } else if (com.sistemasmas.quienesquien.Diario.preguntas(this, n).length > 0) {
            sub.setText(getString(R.string.diario_seguir, com.sistemasmas.quienesquien.Diario.preguntas(this, n).length));
        } else {
            sub.setText(getString(R.string.diario_sub));
        }
        View tarjeta = findViewById(R.id.tarjetaDiario);
        tarjeta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                if (com.sistemasmas.quienesquien.Diario.jugado(ModosDeJuego.this, n)) {
                    dialogDiarioHecho(n);
                    return;
                }
                Intent i = new Intent(ModosDeJuego.this, Juego.class);
                i.putExtra("modo_de_juego", 1);
                i.putExtra(Juego.EXTRA_DIARIO, true);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                ModosDeJuego.this.finish();
            }
        });
        tarjeta.setTranslationX(400f);
        tarjeta.setAlpha(0f);
        tarjeta.animate().translationX(0f).alpha(1f).setDuration(350).start();
    }

    // Ya jugaste hoy: tu resultado, cuánto falta para el próximo y compartir
    private void dialogDiarioHecho(final int n) {
        final Dialog d = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setCanceledOnTouchOutside(true);
        d.setContentView(R.layout.dialog_diario_hecho);
        Display dm = getWindowManager().getDefaultDisplay();
        d.getWindow().setLayout(dm.getWidth(), dm.getHeight());
        aplicarFuente(d.findViewById(R.id.cajaDiario));
        int r = com.sistemasmas.quienesquien.Diario.resultado(this, n);
        ((TextView) d.findViewById(R.id.tvDiarioTitulo)).setText(getString(R.string.diario_titulo, n));
        String[] lineas = com.sistemasmas.quienesquien.Diario.textoCompartir(this, n).split("\n");
        ((TextView) d.findViewById(R.id.tvDiarioEmojis)).setText(lineas.length > 1 ? lineas[1] : "");
        ((TextView) d.findViewById(R.id.tvDiarioResultado)).setText(
                r < 100 ? getString(R.string.diario_hecho_gane_largo, r) : getString(R.string.diario_hecho_perdi_largo));
        java.util.Calendar man = java.util.Calendar.getInstance();
        man.add(java.util.Calendar.DAY_OF_YEAR, 1);
        man.set(java.util.Calendar.HOUR_OF_DAY, 0);
        man.set(java.util.Calendar.MINUTE, 0);
        man.set(java.util.Calendar.SECOND, 0);
        long min = Math.max(1, (man.getTimeInMillis() - System.currentTimeMillis()) / 60000);
        ((TextView) d.findViewById(R.id.tvDiarioProximo)).setText(getString(R.string.diario_proximo, min / 60, min % 60));
        com.sistemasmas.quienesquien.Diario.Estad est = com.sistemasmas.quienesquien.Diario.estadisticas(this);
        ((TextView) d.findViewById(R.id.tvEstadDiarioNumeros)).setText(getString(R.string.diario_est_numeros,
                est.jugados, est.jugados == 0 ? 0 : Math.round(100f * est.ganados / est.jugados), est.racha, est.mejorRacha));
        com.sistemasmas.quienesquien.Diario.dibujarReparto(this,
                (android.widget.LinearLayout) d.findViewById(R.id.llHistograma), type);
        d.findViewById(R.id.btnDiarioCompartir).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
                com.sistemasmas.quienesquien.Diario.compartir(ModosDeJuego.this, n);
            }
        });
        d.findViewById(R.id.btnDiarioCerrar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        d.show();
    }

    // ===== MISIONES Y RACHA =====
    private void dialogMisiones() {
        final Dialog d = new Dialog(ModosDeJuego.this, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setCanceledOnTouchOutside(true);
        d.setContentView(R.layout.dialog_misiones);
        Display dm = getWindowManager().getDefaultDisplay();
        d.getWindow().setLayout(dm.getWidth(), dm.getHeight());
        int racha = com.sistemasmas.quienesquien.Misiones.racha(this);
        boolean jugo = com.sistemasmas.quienesquien.Misiones.jugoHoy(this);
        ((TextView) d.findViewById(R.id.tvRacha)).setText(getString(R.string.racha_dias, racha,
                com.sistemasmas.quienesquien.Misiones.mejorRacha(this)));
        ((TextView) d.findViewById(R.id.tvRachaSub)).setText(jugo
                ? getString(R.string.racha_manana, com.sistemasmas.quienesquien.Misiones.premioRacha(racha + 1))
                : getString(R.string.racha_hoy, com.sistemasmas.quienesquien.Misiones.premioRacha(racha + 1)));
        LinearLayout lista = (LinearLayout) d.findViewById(R.id.listaMisiones);
        float den = getResources().getDisplayMetrics().density;
        for (int id : com.sistemasmas.quienesquien.Misiones.deHoy()) {
            int meta = com.sistemasmas.quienesquien.Misiones.meta(id);
            int prog = Math.min(meta, com.sistemasmas.quienesquien.Misiones.progreso(this, id));
            boolean hecha = prog >= meta;
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(android.view.Gravity.CENTER_VERTICAL);
            fila.setBackgroundResource(R.drawable.caja_dato);
            fila.setPadding((int) (10 * den), (int) (6 * den), (int) (12 * den), (int) (6 * den));
            LinearLayout.LayoutParams lpf = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lpf.setMargins(0, (int) (3 * den), 0, (int) (3 * den));
            TextView emoji = new TextView(this);
            emoji.setText(com.sistemasmas.quienesquien.Misiones.emoji(id));
            emoji.setTextSize(24);
            emoji.setPadding(0, 0, (int) (10 * den), 0);
            fila.addView(emoji);
            LinearLayout centro = new LinearLayout(this);
            centro.setOrientation(LinearLayout.VERTICAL);
            TextView tx = new TextView(this);
            tx.setText(getString(com.sistemasmas.quienesquien.Misiones.texto(id)));
            tx.setTypeface(type);
            tx.setTextSize(17);
            tx.setTextColor(hecha ? 0xFF2ECC71 : 0xFF333333);
            centro.addView(tx);
            // Barra de progreso: parte llena y parte vacía
            LinearLayout barra = new LinearLayout(this);
            barra.setOrientation(LinearLayout.HORIZONTAL);
            android.graphics.drawable.GradientDrawable fondoBarra = new android.graphics.drawable.GradientDrawable();
            fondoBarra.setColor(0xFFF0E6D8);
            fondoBarra.setCornerRadius(5 * den);
            barra.setBackground(fondoBarra);
            View lleno = new View(this);
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
            g.setColor(hecha ? 0xFF2ECC71 : 0xFFFF9000);
            g.setCornerRadius(5 * den);
            lleno.setBackground(g);
            barra.addView(lleno, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, prog));
            barra.addView(new View(this), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, meta - prog));
            LinearLayout.LayoutParams lpb = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (8 * den));
            lpb.topMargin = (int) (3 * den);
            centro.addView(barra, lpb);
            fila.addView(centro, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView premio = new TextView(this);
            premio.setText(hecha ? "✅" : prog + "/" + meta + "   +" + com.sistemasmas.quienesquien.Misiones.premio(id) + " 🪙");
            premio.setTypeface(type);
            premio.setTextSize(16);
            premio.setTextColor(0xFF555555);
            premio.setPadding((int) (10 * den), 0, 0, 0);
            fila.addView(premio);
            lista.addView(fila, lpf);
        }
        aplicarFuente(d.findViewById(R.id.cajaMisiones));
        d.findViewById(R.id.btnCerrarMisiones).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        d.show();
    }
}
