package com.sistemasmas.quienesquien.activity;

import com.sistemasmas.quienesquien.TableroAleatorio;

import com.sistemasmas.quienesquien.OnlineSala;

import com.sistemasmas.quienesquien.TableroPropio;

import com.sistemasmas.quienesquien.Logros;

import com.sistemasmas.quienesquien.Monedas;

import com.sistemasmas.quienesquien.ModoFichas;

import com.sistemasmas.quienesquien.Serie;

import com.sistemasmas.quienesquien.ui.Historial;

import com.sistemasmas.quienesquien.service.MaquinaIA;

import com.sistemasmas.quienesquien.ui.ConfettiView;

import com.sistemasmas.quienesquien.ui.StyleableToast;


import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;
import androidx.annotation.NonNull;
import com.sistemasmas.quienesquien.dao.PersonajeDao;
import com.sistemasmas.quienesquien.dao.PersonajeDaoImpl;
import com.sistemasmas.quienesquien.dao.PreguntasDao;
import com.sistemasmas.quienesquien.dao.PreguntasDaoImpl;
import com.sistemasmas.quienesquien.dto.PersonajesFiltrados;
import com.sistemasmas.quienesquien.service.PersonajeContrincanteService;
import com.sistemasmas.quienesquien.service.PersonajeContrincanteServiceImpl;
import com.sistemasmas.quienesquien.service.PersonajeService;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.shapes.Shape;
import android.media.AudioManager;
import android.media.Image;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import androidx.core.content.ContextCompat;
import android.util.Base64;
import android.util.Log;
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
import android.widget.TextView;
import android.widget.Toast;

import com.sistemasmas.quienesquien.AudioService;
import com.sistemasmas.quienesquien.EstadoSonido;
import com.sistemasmas.quienesquien.Estadisticas;
import com.sistemasmas.quienesquien.Preferences;
import com.sistemasmas.quienesquien.R;
import com.sistemasmas.quienesquien.service.PersonajeServiceImpl;



import java.lang.reflect.Array;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;


import static android.widget.Toast.LENGTH_LONG;
import static com.sistemasmas.quienesquien.R.id.btnJugar;
import static com.sistemasmas.quienesquien.R.id.btnMonedas;
import static com.sistemasmas.quienesquien.R.id.personaje;
import static com.sistemasmas.quienesquien.R.id.personaje_1_frente;


public class Juego extends Activity {

    //ANIMACION FLIP
    boolean isBackVisible[] = new boolean[25];
    boolean isBackVisibleContrincante[] = new boolean[25];
    AnimatorSet setLeftIn[] = new AnimatorSet[25];
    AnimatorSet setRightOut[] = new AnimatorSet[25];
    AnimatorSet setLeftInFast[] = new AnimatorSet[25];
    AnimatorSet setRightOutFast[] = new AnimatorSet[25];
    Animation animVibrar;
    AnimatorSet shakeAnim;
    Animation animAnticipateOvershoot;

    private LinearLayout linearBotones;

    //IMAGENES
    private ImageView[] imagenFrente, imagenFrenteContrincante;
    private ImageView[] imagenAtras, imagenAtrasContrincante;

    private Button btnPreguntar, btnAdivinar;
    private ImageButton btnOpciones, btnBack, btnMonedas;

    private Dialog dialogPreguntar = null;
    private Dialog dialogOpciones = null;
    private Dialog dialogPregunta = null;
    private Dialog dialogRespuesta = null;
    private Dialog dialogJugador = null;
    private Dialog dialogTableroContrincante = null;
    private Dialog dialogResultado = null;
    private Dialog dialogSalir = null;
    private Dialog dialogAdivinar = null;
    private Dialog dialogAdivinaContrincante = null;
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
    int resIdAdivinar;

    private PersonajeService personajeService;
    private PersonajeContrincanteService personajeContrincanteService;
    Personaje personaje1, personajeContrincante;
    Preguntas pregunta1, preguntaContrincante;
    boolean cumpleCaracteristica, cumpleCaracteristicaContrincante;
    private int preguntaSeleccionada, preguntaSeleccionadaContrincante;
    private List<Integer> listaDePersonajesATachar1, listaDePersonajesATacharContrincante, listadePreguntasNoRealizadas1, listaDePersonajesValidos1;
    PersonajesFiltrados personajesFiltrados1, personajesFiltradosContrincante, personajesValidos1;
    //List<Personaje> listaPersonajesValidos;
    private PreguntasDao preguntasDao = new PreguntasDaoImpl();

    //PARA LOS PERSONAJES RANDOM
    int nroPersonaje1, nroPersonajeContrincante;

    //POR SI QUIERO QUE LOS PERSONAJES CAMBIEN DE LUGAR
    ArrayList<Integer> list = new ArrayList<Integer>();

    private boolean giroAutomatico;
    private int modoFichas = ModoFichas.MANUAL;
    private int resultado = 0;
    private int[] array1, array2;
    private boolean empiezaJ1=true;
    private boolean adivinar;
    private boolean primeraVez=true;
    private boolean primeraVezAdivinar=true;

    //ESTADISTICAS
    private int preguntasHechas = 0;
    private long tiempoInicio;
    private boolean partidaRegistrada = false;
    private int sonidoGanar, sonidoPerder;
    private int idAdivinar = 0;

    //PERSONAJE DEL DÍA
    private boolean reconstruyendo = false;

    /** Si ya habías empezado el desafío de hoy, vuelve a hacer tus preguntas y baja las fichas. */
    private boolean retomarDiario() {
        int[] hechas = com.sistemasmas.quienesquien.Diario.preguntas(this, numeroDiario);
        if (hechas.length == 0) return false;
        reconstruyendo = true;
        for (int q : hechas) {
            int id = getResources().getIdentifier("pregunta" + q, "id", getPackageName());
            if (id == 0) continue;
            View v = new View(this);
            v.setId(id);
            try {
                realizarPregunta(v);
            } catch (Exception ignorada) { }
        }
        reconstruyendo = false;
        int cascada = 0;
        for (final int f : new java.util.ArrayList<>(listaDePersonajesATachar1)) {
            // Cuentan como ya bajadas: si no, después de la próxima pregunta el juego se queda
            // esperando fichas que ya estaban abajo (y el botón Preguntar queda gris)
            if (f >= 1 && f <= 24 && !carasClickeadas1.contains(f)) carasClickeadas1.add(f);
            if (f < 1 || f > 24 || isBackVisible[f]) continue;
            isBackVisible[f] = true;
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing()) return;
                    setRightOut[f].setTarget(imagenFrente[f]);
                    setLeftIn[f].setTarget(imagenAtras[f]);
                    setRightOut[f].start();
                    setLeftIn[f].start();
                }
            }, 600L + 60L * cascada++);
        }
        new StyleableToast.Builder(Juego.this)
                .text(getString(R.string.diario_retomado, preguntasHechas))
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(ContextCompat.getColor(Juego.this, R.color.violeta))
                .duration(LENGTH_LONG)
                .build().show();
        return true;
    }

    public static final String EXTRA_DIARIO = "diario";
    private boolean diario = false;
    private int numeroDiario = 1;

    //MODO ONLINE
    public static final String EXTRA_ONLINE = "online", EXTRA_SALA = "sala", EXTRA_YO = "yo", EXTRA_FICHAS = "fichas", EXTRA_TABLERO = "tablero";
    private boolean online = false;
    private String sala;
    private int yo = 1;
    private boolean rivalListo = false, finOnline = false;
    private com.google.firebase.database.ValueEventListener escuchaPersonajeRival;
    private com.google.firebase.database.ChildEventListener escuchaEventos;
    private int dificultad = MaquinaIA.NORMAL;
    private final Historial historial = new Historial();

    //SERIE "AL MEJOR DE N"
    private Serie serie;
    private Serie serieDespues;
    private boolean serieRegistrada = false;

    //MONEDAS Y SALVAVIDAS
    private boolean monedasEntregadas = false;
    private com.sistemasmas.quienesquien.Nivel.Subida subidaNivel;
    private int monedasGanadas = 0;
    private boolean usoSalvavidas = false;
    private boolean misionRegistrada = false;
    private int sonidoError, sonidoMoneda, monedasMisiones = 0;
    private int erroresRespuesta = 0;
    private List<Logros.Logro> logrosNuevos = new ArrayList<Logros.Logro>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.juego);


        //BOTONES
        btnPreguntar = (Button) findViewById(R.id.btnPreguntar);
        btnPreguntar.setText(textoPreguntar(false));
        ajustarBarra();
        btnAdivinar = (Button) findViewById(R.id.btnAdivinar);
        btnAdivinar.setText(textoAdivinar(false));
        btnOpciones = (ImageButton) findViewById(R.id.btnOpciones);
        btnBack = (ImageButton) findViewById(R.id.btnBack);
        btnMonedas = (ImageButton) findViewById(R.id.btnMonedas);
        // SALVAVIDAS: baja 3 personajes que seguro no son (cuesta monedas)
        findViewById(R.id.btnSalvavidas).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!miTurno || adivinar || diario) return;
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                dialogSalvavidas();
            }
        });
        // El botón de la moneda ahora abre el historial de preguntas
        btnMonedas.setImageResource(R.drawable.historial);
        btnMonedas.setContentDescription(getString(R.string.historial));
        btnMonedas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                Display dm = getWindowManager().getDefaultDisplay();
                historial.mostrar(Juego.this, dm.getWidth(), dm.getHeight(), type, null);
            }
        });
        linearBotones = (LinearLayout) findViewById(R.id.linearBotones);

        //FUENTE
        type = Typeface.createFromAsset(getAssets(), "Fonts/DK Harimau Dua.otf");
        btnPreguntar.setTypeface(type);
        btnAdivinar.setTypeface(type);
        //btnOpciones.setTypeface(type);

        //CARGO ESTADO DE LA MUSICA Y DEL SONIDO
        final SharedPreferences settings = getSharedPreferences(Preferences.PREFS_NAME, 0);
        reproduciendo = settings.getInt(Preferences.PREFS_MUSICA, EstadoSonido.MUSICA_ON);
        sonidos = settings.getInt(Preferences.PREFS_SOUND, EstadoSonido.SOUND_ON);
        this.setVolumeControlStream(AudioManager.STREAM_MUSIC);
        soundPool = new SoundPool(5, AudioManager.STREAM_MUSIC, 0);
        sonidoBtn = soundPool.load(getBaseContext(), R.raw.multiple_click, 0);
        sonidoCaras = soundPool.load(getBaseContext(), R.raw.girar_ficha, 0);
        sonidoGanar = soundPool.load(getBaseContext(), R.raw.ganar, 1);
        sonidoPerder = soundPool.load(getBaseContext(), R.raw.perder, 1);
        sonidoError = soundPool.load(getBaseContext(), R.raw.error_respuesta, 1);
        sonidoMoneda = soundPool.load(getBaseContext(), R.raw.moneda, 1);
        serie = (online || diario) ? new Serie(1, 0, 0) : Serie.desde(this, getIntent());
        mostrarMarcadorSerie();
        if (online || diario) {
            // Las partidas online y el desafío del día no cuentan para estadísticas, monedas ni logros
            partidaRegistrada = true;
            monedasEntregadas = true;
        }
        tiempoInicio = System.currentTimeMillis();
        dificultad = MaquinaIA.getDificultad(this);
        //CARGO EL ESTADO PARA VER SI SE DAN VUELTA AUTOMATICAMENTE O MANUALMENTE
        // En el online las fichas se bajan siempre solas, así ninguno espera al otro
        // (ojo: "online" todavía no se leyó del Intent en este punto, por eso se mira el Intent directo)
        boolean esOnline = getIntent().getBooleanExtra(EXTRA_ONLINE, false) && getIntent().getStringExtra(EXTRA_SALA) != null;
        modoFichas = esOnline ? ModoFichas.AUTOMATICO : ModoFichas.get(this);
        if (modoFichas < 0 || modoFichas > 2) modoFichas = ModoFichas.MANUAL;
        giroAutomatico = modoFichas == ModoFichas.AUTOMATICO;
        //CARGO EL ESTADO PARA VER QUIEN EMPIEZA
        empiezaJ1=settings.getBoolean(Preferences.PREFS_EMPIEZA, true);
        if (diario) empiezaJ1 = true;


        //LISTAS PERSONAJES A TACHAR
        personajesFiltrados1 = new PersonajesFiltrados();
        personajesFiltradosContrincante = new PersonajesFiltrados();
        personajesValidos1 = new PersonajesFiltrados();

        //CREO UN PERSONAJESERVICE PARA CADA JUGADOR
        online = getIntent().getBooleanExtra(EXTRA_ONLINE, false);
        diario = !online && getIntent().getBooleanExtra(EXTRA_DIARIO, false);
        numeroDiario = com.sistemasmas.quienesquien.Diario.numeroDeHoy();
        sala = getIntent().getStringExtra(EXTRA_SALA);
        yo = getIntent().getIntExtra(EXTRA_YO, 1);
        if (sala == null) online = false;
        if (!diario) crearContadorRival();
        else crearContadorPreguntas();
        if (online) crearReacciones();
        TableroPropio.setForzarOriginal(online);
        TableroPropio.iniciar(this);
        // Tablero clásico o 24 personajes sorteados (en el online la semilla la elige quien crea la sala)
        TableroAleatorio.preparar(online ? getIntent().getLongExtra(EXTRA_TABLERO, -1)
                : diario ? com.sistemasmas.quienesquien.Diario.semillaTablero(numeroDiario)
                : TableroPropio.activo() ? -1 // con "Mi tablero" activado se juega con tus fotos
                : TableroAleatorio.nuevaSemilla(this));
        personajeService = new PersonajeServiceImpl();
        personajeContrincanteService = new PersonajeContrincanteServiceImpl();

        personajeService.cargarPersonajesTablero(2);
        personajeContrincanteService.cargarPersonajesTablero(2);

        //listaPersonajesValidos = personajeService.cargarPersonajes();


        //personajesValidos1=personajeService.cargarPersonajes();
        //Toast.makeText(this, ""+listaPersonajesValidos, Toast.LENGTH_SHORT).show();

        //CREO UN ARRAY DE ENTEROS PARA CARGAR LOS ID DE LOS PERSONAJES A TACHAR
        listaDePersonajesATachar1 = new ArrayList<Integer>();
        listaDePersonajesATacharContrincante = new ArrayList<Integer>();
        listaDePersonajesValidos1 = new ArrayList<Integer>();

        listadePreguntasNoRealizadas1 = new ArrayList<Integer>();
        /*for(int i=0;i<preguntasDao.cargarPreguntas().size();i++){
            listadePreguntasNoRealizadas1.add(preguntasDao.cargarPreguntas().get(i).getId());
        }*/

        //ANIMACION BOTONES
        animAnticipateOvershoot = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anticipate_overshoot);


        int delay = 10;
        int duration = 500;
        //ANIMACION FLIP
        for (int i = 1; i < 25; i++) {
            setRightOut[i] = (AnimatorSet) AnimatorInflater.loadAnimator(getApplicationContext(),
                    R.animator.flip_right_out);
            setLeftIn[i] = (AnimatorSet) AnimatorInflater.loadAnimator(getApplicationContext(),
                    R.animator.flight_left_in);

            //ANIMACION FLIP BIEN RAPIDA (PARA EL TABLERO DEL CONTRINCANTE, PARA QUE SI YA ESTABAN DADOS VUELTA APAREZCAN ASI)
            setRightOutFast[i] = (AnimatorSet) AnimatorInflater.loadAnimator(getApplicationContext(),
                    R.animator.flip_right_out_fast);
            setLeftInFast[i] = (AnimatorSet) AnimatorInflater.loadAnimator(getApplicationContext(),
                    R.animator.flight_left_in_fast);
        }


        //ANIMACION VIBRAR
        animVibrar = AnimationUtils.loadAnimation(Juego.this, R.anim.shake);


        //IMAGENES
        imagenFrente = new ImageView[25];
        imagenAtras = new ImageView[25];


        //POR SI QUIERO QUE LOS PERSONAJES CAMBIEN DE LUGAR
        //GENERO 24 NUMEROS RAONDOM (EL 25 ES ENTRE QUE VALORES VARIARA EL NUMERO)
       /* for (int i=1; i<25; i++) {
            list.add(new Integer(i));
        }
        Collections.shuffle(list);*/


        //IDENTIFICO TODAS LAS IMAGENES
        Resources res = getResources(); //if you are in an activity
        for (int i = 1; i < 25; i++) {
            //randomInt[i] = randomGenerator.nextInt(25);
            //IMAGENES FRONTALES
            String idNameFrente = "personaje_" + i + "_frente";
            imagenFrente[i] = (ImageView) findViewById(res.getIdentifier(idNameFrente, "id", getPackageName()));
            TableroPropio.poner(imagenFrente[i], i);
            com.sistemasmas.quienesquien.ColorTablero.aplicar(imagenFrente[i]);
            com.sistemasmas.quienesquien.ColorTablero.aplicar(findViewById(res.getIdentifier("personaje_" + i + "_atras", "id", getPackageName())));
            //IMAGENES TRASERAS
            String idNameAtras = "personaje_" + i + "_atras";
            imagenAtras[i] = (ImageView) findViewById(res.getIdentifier(idNameAtras, "id", getPackageName()));
            //PARA QUE ESTEN TODAS DESHABILITADAS
            imagenAtras[i].setEnabled(false);
            imagenFrente[i].setEnabled(false);
        }
        //POR SI QUIERO QUE LOS PERSONAJES CAMBIEN DE LUGAR
        //24 NROS RANDOM
        /*for (int i = 1; i < 24; i++) {
            //SETEO LAS IMAGENES
            String resIdPersonaje = "personaje"+list.get(i);
            imagenFrente[i].setImageResource(res.getIdentifier(resIdPersonaje, "drawable", getPackageName()));
        }*/

        btnPreguntar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //CARGO PREFERENCIAS PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                int s = settings.getInt(Preferences.PREFS_SOUND, EstadoSonido.SOUND_ON);
                if (s == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                if (esperandoListo) {
                    terminarFichasClasico();
                    return;
                }
                if (!miTurno || adivinar) return;
                setMiTurno(false); // evita tocarlo dos veces
                preguntar();


            }
        });

        btnAdivinar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                    if (!miTurno && !adivinar) return;
                    //SI TOQUE ADIVINAR, Y VUELVO A TOCAR EL BOTON (QUE AHORA SE LLAMA CANCELAR), CANCELA
                    if(adivinar==false) {
                        btnBack.setVisibility(View.INVISIBLE);
                        btnMonedas.setVisibility(View.INVISIBLE);
                        btnOpciones.setVisibility(View.INVISIBLE);
                        btnPreguntar.setVisibility(View.INVISIBLE);
                        btnAdivinar.setText(textoAdivinar(true));
                        if (com.sistemasmas.quienesquien.Guia.visto(Juego.this, "adivinar_elegir")) {
                            new StyleableToast.Builder(Juego.this)
                                    .text(getString(R.string.toca_para_adivinar))
                                    .typeface(type)
                                    .textColor(Color.WHITE)
                                    .backgroundColor(ContextCompat.getColor(Juego.this, R.color.turquesa))
                                    .build().show();
                        } else {
                            consejo("adivinar_elegir", R.string.tip_adivinar_elegir, 150, tablero());
                        }

                        adivinar = true;
                        actualizarBloqueo();
                        // Se puede elegir cualquier ficha que siga levantada (también al empezar,
                        // antes de la primera pregunta). Las que se pueden tocar se mueven.
                        java.util.List<Integer> elegibles = new java.util.ArrayList<>();
                        for (int i = 1; i < 25; i++) {
                            imagenAtras[i].setEnabled(!isBackVisible[i]);
                            imagenFrente[i].setEnabled(!isBackVisible[i]);
                            if (!isBackVisible[i]) elegibles.add(i);
                        }
                        marcarFichas(elegibles);

                    }else{
                        {
                            btnBack.setVisibility(View.VISIBLE);
                            btnMonedas.setVisibility(View.VISIBLE);
                            btnOpciones.setVisibility(View.VISIBLE);
                            btnPreguntar.setVisibility(View.VISIBLE);
                            btnAdivinar.setText(textoAdivinar(false));
                            adivinar=false;
                            actualizarBloqueo();
                            dejarDeMarcar();
                            for (int i = 1; i < 25; i++) {
                                imagenAtras[i].setEnabled(false);
                                imagenFrente[i].setEnabled(false);
                            }
                            if (clasico()) {
                                habilitarFichasClasico();
                            }
                        }
                    }

                    primeraVezAdivinar=false; // (antes: toast repetido; ahora lo explica el cartel "adivinar_elegir")


                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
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


        //OTENGO CUAL ES EL MODO DE JUEGO QUE SELECCIONE EN LA PANTALLA INICIAL
       /* Intent mIntent = getIntent();
        modoJuego = mIntent.getIntExtra("modo_de_juego", 1);*/

        ocultarBotones();
        //MUESTRO DIALOG CON MI JUGADOR
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            public void run() {
                miJugador();
            }
        }, 500);


    }

    //DIALOG DE MI JUGADOR
    public void miJugador() {
        dialogJugador = new Dialog(Juego.this, R.style.PauseDialog);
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
        tvNombreElegido = (TextView) dialogJugador.findViewById(R.id.tvNombrePersonaje);
        com.sistemasmas.quienesquien.ColorTablero.aplicar(personaje);
        tvNombreElegido.setTypeface(type);
        tvNombreElegido.setText(personaje1.getNombre());

        //CREO EL PERSONAJE ALEATORIO DEL CONTRINCANTE
        personajeContrincante = personajeContrincanteService.personajeRandom();
        if (diario) {
            // El mismo personaje secreto para todos hoy
            personajeContrincante = personajeService.buscarPersonaje(
                    com.sistemasmas.quienesquien.Diario.personajeSecreto(numeroDiario));
        }
        nroPersonajeContrincante = personajeContrincante.getId();

        //FLECHAS PARA RECORRER LOS PERSONAJES (EMPIEZA EN UNO AL AZAR)
        ImageButton btnAnterior = (ImageButton) dialogJugador.findViewById(R.id.btnAnterior);
        ImageButton btnSiguiente = (ImageButton) dialogJugador.findViewById(R.id.btnSiguiente);
        btnAnterior.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cambiarPersonajeElegido(personaje, -1);
            }
        });
        btnSiguiente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cambiarPersonajeElegido(personaje, +1);
            }
        });

        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogJugador.dismiss();
                if (online) {
                    aceptarPersonajeOnline();
                    return;
                }
                //MOSTRAR BOTONES DE ABAJO DEL TABLERO
                // En el Personaje del día siempre arrancás vos (la máquina no pregunta)
                final boolean empiezoYo = empiezaJ1 || diario;
                mostrarBotones();
                if (empiezoYo) mostrarBotonPreguntar(); // solo si arrancás vos: "Hacé una pregunta"

                if(primeraVez==true && empiezoYo && !diario
                        && com.sistemasmas.quienesquien.Guia.visto(Juego.this, "preguntar")) {
                    StyleableToast st = new StyleableToast
                            .Builder(Juego.this)
                            .text(getResources().getString(R.string.haz_pregunta))
                            .typeface(type)
                            .textColor(Color.WHITE)
                            .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                            .duration(LENGTH_LONG)
                            .icon(R.drawable.salvavidas_icono)
                            .spinIcon()
                            .textBold()
                            .alpha(255)
                            .build();
                    st.show();
                }

                if (diario) return; // no cambia quién empieza la próxima partida normal
                //SI NO EMPIEZA EL JUGADOR1, QUE EMPIECE EL CONTRINCANTE
                if(empiezaJ1==false){
                    dialogPreguntaContrincante();
                    empiezaJ1=true;
                }else{
                    //SI ES TRUE LO PONGO EN FALSE PARA QUE EN EL PROXIMO JUEGO EMPIECE EL CONTRINCANTE
                    empiezaJ1=false;
                }
                settings = getApplicationContext().getSharedPreferences(Preferences.PREFS_NAME, 0);
                editor = settings.edit();
                editor.putBoolean(Preferences.PREFS_EMPIEZA, empiezaJ1);
                editor.commit();

            }
        });

        if (diario) {
            // En el desafío del día solo preguntás vos: no hace falta elegir personaje
            ((Button) dialogJugador.findViewById(R.id.btnAceptar)).performClick();
            if (retomarDiario()) return;
            if (!com.sistemasmas.quienesquien.Guia.visto(this, "d_intro")) {
                consejo("d_intro", R.string.tip_diario_intro, 500);
                return;
            }
            new StyleableToast.Builder(Juego.this)
                    .text(getString(R.string.diario_inicio, numeroDiario))
                    .typeface(type)
                    .textColor(Color.WHITE)
                    .backgroundColor(ContextCompat.getColor(Juego.this, R.color.violeta))
                    .duration(LENGTH_LONG)
                    .build().show();
            return;
        }
        dialogJugador.show();
        if (online) consejo("o_intro", R.string.tip_online_intro, 700);
        else consejo("m_intro", R.string.tip_como_se_juega, 300);
        if (!online) consejo("m_elegir", R.string.tip_elegir, 700, personaje, dialogJugador.findViewById(R.id.btnAnterior),
                dialogJugador.findViewById(R.id.btnSiguiente), dialogJugador.findViewById(R.id.btnAceptar));

    }


    //AL HACER CLIC EN UNA CARA LA DE VUELTA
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
        //SI HAGO CLICK EN LOS PERSONAJES CUANDO PREGUNTO (NO CUANDO QUIERO ADIVINAR)

        if(adivinar==false && clasico()){
            voltearFichaClasico(p);
            return;
        }
        if(adivinar==false){
        //PARA DAR VUELTA LA FICHA
        if (!isBackVisible[p]) {
            imagenFrente[p].clearAnimation();
            setRightOut[p].setTarget(imagenFrente[p]);
            setLeftIn[p].setTarget(imagenAtras[p]);
            setRightOut[p].start();
            setLeftIn[p].start();
            for (int i = 0; i < 25; i++) {
                if (p == i) {
                    isBackVisible[p] = true;
                }
            }
            //AGREGO A LA LISTA LAS CARAS QUE SE VAN CLICKEANDO
            carasClickeadas1.add(p);
            compararPersonajesAtacharYdadosVuelta();
        }}else{
            //SI ESTOY ADIVINANDO, UNA VEZ QUE OPTE POR UNA CARA YA NO PUEDO TOCAR OTRA
                for(int i=1;i<25;i++){
                    imagenAtras[i].setEnabled(false);
                    imagenFrente[i].setEnabled(false);
                    adivinar=false;
                    actualizarBloqueo();
                }
            resIdAdivinar = this.getResources().getIdentifier("personaje" + p, "drawable", this.getPackageName());
            idAdivinar = p;
            dialogAdivinar();
            }

            //PARA QUE NO CUENTE OTROS CLICKS UNA VEZ QUE YA LA DI VUELTA
            imagenAtras[p].setEnabled(false);

        //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
        if (sonidos == EstadoSonido.SOUND_OFF) {
        } else {
            soundPool.play(sonidoCaras, 1, 1, 1, 0, 1);
        }



    }


    //DIALOG PREGUNTAS
    public void preguntar() {
        dialogPreguntar = new Dialog(Juego.this, R.style.PauseDialog2);
        dialogPreguntar.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogPreguntar.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogPreguntar.setCancelable(false);
        dialogPreguntar.setContentView(R.layout.dialog_preguntas);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogPreguntar.getWindow().setLayout(width, height);

        TextView titulo = (TextView) dialogPreguntar.findViewById(R.id.titulo);
        Button cerrarX = (Button) dialogPreguntar.findViewById(R.id.cerrarX);

        // Que se vea el tablero mientras elegís: sin oscurecer el fondo y con el cuadro
        // un poco transparente. Manteniendo apretado "👁" se ve el tablero entero.
        dialogPreguntar.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        final View cajaPreguntas = dialogPreguntar.findViewById(R.id.cajaPreguntas);
        if (cajaPreguntas.getBackground() != null) cajaPreguntas.getBackground().mutate().setAlpha(200);
        aclararCajas(cajaPreguntas);
        final Button btnVerTablero = (Button) dialogPreguntar.findViewById(R.id.btnVerTablero);
        btnVerTablero.setTypeface(type);
        btnVerTablero.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent e) {
                switch (e.getActionMasked()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        cajaPreguntas.animate().alpha(0.06f).setDuration(150).start();
                        cerrarXVisible(dialogPreguntar, false);
                        v.setPressed(true);
                        return true;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        cajaPreguntas.animate().alpha(1f).setDuration(150).start();
                        cerrarXVisible(dialogPreguntar, true);
                        v.setPressed(false);
                        return true;
                }
                return true;
            }
        });

        if (personajesFiltrados1.getListaPreguntasNoRealizadas() != null) {
            for (int i = 0; i < personajesFiltrados1.getListaPreguntasNoRealizadas().size(); i++) {
                if (!listadePreguntasNoRealizadas1.contains(personajesFiltrados1.getListaPreguntasNoRealizadas().get(i).getId())) {
                    listadePreguntasNoRealizadas1.add(personajesFiltrados1.getListaPreguntasNoRealizadas().get(i).getId());
                }
            }

            //Toast.makeText(this, "" + listadePreguntasNoRealizadas1, Toast.LENGTH_LONG).show();
        }

        Resources res = getResources();
        final Button pregunta[] = new Button[29];
        for (int i = 1; i < 29; i++) {
            final int l = i;
            String textoP = "pregunta" + i;
            pregunta[i] = (Button) dialogPreguntar.findViewById(res.getIdentifier(textoP, "id", getPackageName()));
            pregunta[i].setTypeface(type);

            if (listadePreguntasNoRealizadas1.size() > 0) {
                if (!listadePreguntasNoRealizadas1.contains(i)) {
                    // Ya no sirve (todos responden igual): queda apagada
                    pregunta[i].setEnabled(false);
                    pregunta[i].setAlpha(0.25f);
                }
            }


            pregunta[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //Toast.makeText(Juego.this, ""+personajesATachar1.getListaPreguntasNoRealizadas(), Toast.LENGTH_SHORT).show();
                    realizarPregunta(view);
                    //UNA VEZ HECHA LA PREGUNTA VUELVO EL LISTADO DE PREGUNTAS A MOSTRAR A CERO, ASI AGREGO TODAS LAS QUE TRAER EL METODO GETLISTAPREGUNTASNOREALIZADAS()
                    listadePreguntasNoRealizadas1.clear();
                    //Toast.makeText(Juego.this, "a " + listadePreguntasNoRealizadas1, Toast.LENGTH_SHORT).show();

                }
            });
        }


        titulo.setTypeface(type);
        cerrarX.setTypeface(type);
        aplicarFuenteDialogo(dialogPreguntar.findViewById(R.id.cajaPreguntas));

        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogPreguntar.dismiss();
                setMiTurno(true);
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });


        dialogPreguntar.show();
        consejo("ver_tablero", R.string.tip_ver_tablero, 500, btnVerTablero);
    }

    //AL HACER CLIC EN LA PREGUNTA MUESTRE UN DIALOG CON LA RESPUESTA
    public void realizarPregunta(View v) {
        preguntasHechas++;
        actualizarContadorPreguntas();
        preguntaSeleccionada = v.getId();
        switch (v.getId()) {
            case R.id.pregunta1:
                //ES PARA QUE CUANDO RESPONDA MUESTRE CUAL FUE LA PREGUNTA
                preguntaSeleccionada = 1;
                //VERIFICO SI CUMPLE LA CARACTERISTICA
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isEstaSonriendo();
                //SI NO LA CUMPLE LOS BORRO
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEstaSonriendo(false);
                } else {
                    //SI LA CUMPLE BORRO LOS QUE NO LA CUMPLEN
                    personajesFiltrados1 = personajeService.buscarPersonajePorEstaSonriendo(true);
                }
                break;
            case R.id.pregunta2:
                preguntaSeleccionada = 2;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isEstaSerio();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEstaSerio(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEstaSerio(true);
                }
                break;
            case R.id.pregunta3:
                preguntaSeleccionada = 3;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isEsHombre();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEsHombre(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEsHombre(true);
                }
                break;
            case R.id.pregunta4:
                preguntaSeleccionada = 4;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isEsMujer();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEsMujer(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEsMujer(true);
                }
                break;
            case R.id.pregunta5:
                preguntaSeleccionada = 5;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePielClara();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePielClara(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePielClara(true);
                }
                break;
            case R.id.pregunta6:
                preguntaSeleccionada = 6;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePielOscura();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePielOscura(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePielOscura(true);
                }
                break;
            case R.id.pregunta7:
                preguntaSeleccionada = 7;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isLlevaGafas();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaGafas(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaGafas(true);
                }
                break;
            case R.id.pregunta8:
                preguntaSeleccionada = 8;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isLlevaSombrero();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaSombrero(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaSombrero(true);
                }
                break;
            case R.id.pregunta9:
                preguntaSeleccionada = 9;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneOjosAbiertos();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneOjosAbiertos(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneOjosAbiertos(true);
                }
                break;
            case R.id.pregunta10:
                preguntaSeleccionada = 10;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneOjosCerrados();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneOjosCerrados(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneOjosCerrados(true);
                }
                break;
            case R.id.pregunta11:
                preguntaSeleccionada = 11;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePeloNegro();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloNegro(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloNegro(true);
                }
                break;
            case R.id.pregunta12:
                preguntaSeleccionada = 12;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePeloMarron();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloMarron(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloMarron(true);
                }
                break;
            case R.id.pregunta13:
                preguntaSeleccionada = 13;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePeloAmarillo();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloAmarillo(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloAmarillo(true);
                }
                break;
            case R.id.pregunta14:
                preguntaSeleccionada = 14;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePeloGris();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloGris(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloGris(true);
                }
                break;
            case R.id.pregunta15:
                preguntaSeleccionada = 15;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePeloCorto();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloCorto(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloCorto(true);
                }
                break;
            case R.id.pregunta16:
                preguntaSeleccionada = 16;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTienePeloLargo();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloLargo(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTienePeloLargo(true);
                }
                break;
            case R.id.pregunta17:
                preguntaSeleccionada = 17;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isEsCalvo();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEsCalvo(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorEsCalvo(true);
                }
                break;
            case R.id.pregunta18:
                preguntaSeleccionada = 18;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneBocaPequenia();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneBocaPequenia(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneBocaPequenia(true);
                }
                break;
            case R.id.pregunta19:
                preguntaSeleccionada = 19;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneBocaGrande();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneBocaGrande(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneBocaGrande(true);
                }
                break;
            case R.id.pregunta20:
                preguntaSeleccionada = 20;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isLlevaBarba();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaBarba(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaBarba(true);
                }
                break;
            case R.id.pregunta21:
                preguntaSeleccionada = 21;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isLlevaBigote();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaBigote(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorLlevaBigote(true);
                }
                break;
            case R.id.pregunta22:
                preguntaSeleccionada = 22;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneNarizAncha();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneNarizAncha(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneNarizAncha(true);
                }
                break;
            case R.id.pregunta23:
                preguntaSeleccionada = 23;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneNarizLarga();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneNarizLarga(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneNarizLarga(true);
                }
                break;
            case R.id.pregunta24:
                preguntaSeleccionada = 24;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneLabiosRojos();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneLabiosRojos(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneLabiosRojos(true);
                }
                break;
            case R.id.pregunta25:
                preguntaSeleccionada = 25;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isSeLeVenLosDientes();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorSeLeVenLosDientes(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorSeLeVenLosDientes(true);
                }
                break;
            case R.id.pregunta26:
                preguntaSeleccionada = 26;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneRulos();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneRulos(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneRulos(true);
                }
                break;
            case R.id.pregunta27:
                preguntaSeleccionada = 27;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneAritos();
                if (cumpleCaracteristica == false) {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneAritos(false);
                } else {
                    personajesFiltrados1 = personajeService.buscarPersonajePorTieneAritos(true);
                }
                break;
            case R.id.pregunta28:
                preguntaSeleccionada = 28;
                cumpleCaracteristica = personajeContrincante.getCaracteristicas().isTieneFlequillo();
                personajesFiltrados1 = personajeService.buscarPersonajePorPregunta(28, cumpleCaracteristica);
                break;


        }

        //CARGO EL ARRAY DE ENTEROS CON EL ID DE LOS PERSONAJES A TACHAR DE LA LISTA
        for (Personaje personajeContrincante : personajesFiltrados1.getListaPersonajesTachados()) {
            //SI EL PERSONAJE A TACHAR NO ESTABA EN LA LISTA A TACHAR (X UNA PREGUNTA ANTERIOR) LO AGREGO
            if (!listaDePersonajesATachar1.contains(personajeContrincante.getId())) {
                listaDePersonajesATachar1.add(personajeContrincante.getId());
            }
        }

        //VUELVO A PONER VACIA LA LISTA DE PERSONAJES VALIDOS PARA QUE NO SE DUPLIQUE EN LA PROXIMA PREGUNTA
        listaDePersonajesValidos1.removeAll(listaDePersonajesValidos1);
        //CARGO EL ARRAY DE ENTEROS CON EL ID DE LOS PERSONAJES VALIDOS
        for (Personaje personajeContrincante : personajesFiltrados1.getListaPersonajesValidos()){
            listaDePersonajesValidos1.add(personajeContrincante.getId());
        }


        historial.agregarPregunta(true, preguntaSeleccionada, cumpleCaracteristica);
        if (reconstruyendo) return; // retomando el desafío del día: sin carteles
        if (online && !finOnline) {
            // Online: la pregunta le llega al rival enseguida (se le responde sola), sin esperar a que bajes tus fichas
            OnlineSala.enviar(sala, yo, "pregunta", preguntaSeleccionada);
            preguntaEnviada = true;
            procesandoMiTurno = true;
        }
        if (diario) com.sistemasmas.quienesquien.Diario.agregarPregunta(this, numeroDiario, preguntaSeleccionada);
        dialogPreguntar.dismiss();
        //MUESTRO LA RESPUESTA
        respuesta();
    }


    //DIALOG CON RESPUESTA
    int q;

    public void respuesta() {
        dialogRespuesta = new Dialog(Juego.this, R.style.PauseDialog);
        dialogRespuesta.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogRespuesta.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogRespuesta.setCancelable(false);
        dialogRespuesta.setContentView(R.layout.dialog_respuesta);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogRespuesta.getWindow().setLayout(width, height);

        LinearLayout linearDialog = (LinearLayout) dialogRespuesta.findViewById(R.id.linearDialog);


        //RESPONDE SI CUMPLE O NO CON LA CARACTERISTICA QUE SE PREGUNTA
        String respuesta;
        if (cumpleCaracteristica == true) {
            respuesta = "SI";
            linearDialog.setBackgroundResource(R.drawable.button_selector_verde);

        } else {
            respuesta = "NO";
            linearDialog.setBackgroundResource(R.drawable.button_selector_rosa);
        }

        TextView tvRespuesta = (TextView) dialogRespuesta.findViewById(R.id.tvRespuesta);
        TextView tvPregunto = (TextView) dialogRespuesta.findViewById(R.id.tvPregunto);
        // Button cerrarX=(Button) dialogRespuesta.findViewById(R.id.cerrarX);
        Button btnAceptar = (Button) dialogRespuesta.findViewById(R.id.btnAceptar);
        tvRespuesta.setText(getText(cumpleCaracteristica ? R.string.si : R.string.no));

        //PARA MOSTRAR EL TEXTO DE LA PREGUNTA ELEGIDA
        String textoPregunta = "";
        Resources res = getResources();
        String texto = "pregunta" + preguntaSeleccionada;
        int idPreg = res.getIdentifier(texto, "string", getPackageName());
        tvPregunto.setText(getString(idPreg));

        tvRespuesta.setTypeface(type);
        tvPregunto.setTypeface(type);
        btnAceptar.setTypeface(type);


        if (!online && !diario) consejo("respuesta", R.string.tip_respuesta, 400, btnAceptar);
        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogRespuesta.dismiss();

                if(primeraVez==true) {
                    mostrarBotones();
                }

                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

                //MODO CLASICO: NO SE BAJAN SOLAS NI SE CORRIGE; DESPUES JUEGA LA MAQUINA
                final boolean elegirModo = !online && !com.sistemasmas.quienesquien.Guia.visto(Juego.this, "modo_fichas");
                if (elegirModo) ofrecerModoFichas();
                if (clasico()) {
                    if (!elegirModo) { if (!com.sistemasmas.quienesquien.Guia.visto(Juego.this, "bajar")) com.sistemasmas.quienesquien.Guia.marcar(Juego.this, "clasico_listo"); consejo("bajar", R.string.tip_bajar_clasico, 900, tablero()); }
                    habilitarFichasClasico();
                    programarTurnoMaquinaClasico();
                    return;
                }

                boolean giroHizoAlgo = false;
                fichasEnCascada = 0;
                if (!elegirModo) consejo("bajar", giroAutomatico ? R.string.tip_bajar_auto : R.string.tip_bajar_asistido, 900, tablero());
                //DOY VUELTA LAS TARJETAS QUE NO CUMPLEN LA CARACTERISTICA
                for (int k = 0; k < listaDePersonajesATachar1.size(); k++) {
                    //OBTENGO LOS NUMEROS DE PERSONAJES QUE HAY QUE DAR VUELTA
                    q = listaDePersonajesATachar1.get(k);
                    if (giroAutomatico) {
                        if (!isBackVisible[q]) {
                            // Se dan vuelta en cascada, una atrás de otra, cada una con su sonido
                            final int fichaQ = q;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (isFinishing()) return;
                                    setRightOut[fichaQ].setTarget(imagenFrente[fichaQ]);
                                    setLeftIn[fichaQ].setTarget(imagenAtras[fichaQ]);
                                    setRightOut[fichaQ].start();
                                    setLeftIn[fichaQ].start();
                                    if (sonidos != EstadoSonido.SOUND_OFF) {
                                        soundPool.play(sonidoCaras, 0.8f, 0.8f, 1, 0, 0.9f + (float) Math.random() * 0.25f);
                                    }
                                }
                            }, 90L * fichasEnCascada++);
                            for (int i = 0; i < 25; i++) {
                                if (q == i) {
                                    isBackVisible[q] = true;
                                }
                            }
                            giroHizoAlgo = true;

                            //AGREGO LAS QUE SE DAN VUELTAS A "CARAS CLICKEADAS"
                            carasClickeadas1.add(q);

                            compararPersonajesAtacharYdadosVuelta();

                        }
                    } else {
                        //HABILITAR FICHAS PARA PODER DARLAS VUELTA
                        imagenAtras[q].setEnabled(true);
                    }

                }

                // Si no quedó ninguna ficha por bajar (por ejemplo porque el salvavidas ya las
                // había bajado), el juego sigue igual en vez de quedarse esperando
                boolean quedanPorBajar = false;
                for (int x : listaDePersonajesATachar1) {
                    if (!isBackVisible[x]) quedanPorBajar = true;
                }
                if (!quedanPorBajar && !giroHizoAlgo) {
                    compararPersonajesAtacharYdadosVuelta();
                }


                // Asistido: las fichas que hay que bajar se mueven desde ya
                if (!giroAutomatico && !reconstruyendo) {
                    java.util.List<Integer> porBajar = new java.util.ArrayList<>();
                    for (int x : listaDePersonajesATachar1) if (x >= 1 && x <= 24 && !isBackVisible[x]) porBajar.add(x);
                    marcarFichas(porBajar);
                }
            }
        });

        dialogRespuesta.show();


    }

    public void compararPersonajesAtacharYdadosVuelta(){
        //PARA VER SI LOS PERSONAJES QUE HABIA QUE TACHAR Y LOS TACHADOS SON IGUALES
        //CONVIERTO LAS LISTAS EN ARRAYS PARA PODER COMPARARLAS
        array1=new int[carasClickeadas1.size()];
        for(int i = 0;i<carasClickeadas1.size();i++)
        {
            array1[i] = carasClickeadas1.get(i);
        }
        array2=new int[listaDePersonajesATachar1.size()];
        for(int i = 0;i<listaDePersonajesATachar1.size();i++)
        {
            array2[i] = listaDePersonajesATachar1.get(i);
        }
        //ORDENO LOS ARRAYS PARA COMPARARLOS BIEN
        Arrays.sort(array1);
        Arrays.sort(array2);
        // Terminaste de bajar cuando todas las que había que bajar ya están abajo
        // (sin importar repetidas ni el orden)
        boolean listo = new java.util.HashSet<>(carasClickeadas1).containsAll(listaDePersonajesATachar1);
        //ESPERO 2 SEGUNDOS Y MUESTRO DIALOG CON PREGUNTA
        if(listo)
        {
            if (diario) {
                // Desafío del día: no hay rival, apenas terminan de caer las fichas volvés a preguntar
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        if (!isFinishing()) turnoJugador();
                    }
                }, 500L + 90L * fichasEnCascada);
                return;
            }
            if(primeraVez==true) {
                // (el "respondele" ahora lo explica el cartel de la guía "responder")
                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    public void run() {
                        adivinarOPreguntarContrincante();
                    }
                }, 4000);
            }else{
                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    public void run() {
                        adivinarOPreguntarContrincante();
                    }
                }, 2000);
                    }

            }

}

    public void opciones() {
        // con este tema personalizado evitamos los bordes por defecto
        dialogOpciones = new Dialog(Juego.this, R.style.PauseDialog);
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
        dialogOpciones.findViewById(R.id.relativeSerie).setVisibility(View.GONE);
        dialogOpciones.findViewById(R.id.relativeTablero).setVisibility(View.GONE);
        if (online) dialogOpciones.findViewById(R.id.relativeDificultad).setVisibility(View.GONE);
        MaquinaIA.configurarBoton(this, (Button) dialogOpciones.findViewById(R.id.btnDificultad),
                (TextView) dialogOpciones.findViewById(R.id.tvDificultad), type, new Runnable() {
                    @Override
                    public void run() {
                        dificultad = MaquinaIA.getDificultad(Juego.this);
                        if (sonidos != EstadoSonido.SOUND_OFF) {
                            soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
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
                    StyleableToast st = new StyleableToast
                            .Builder(getApplicationContext())
                            .text(getResources().getString(R.string.giro_autom_on))
                            .typeface(type)
                            .textColor(Color.WHITE)
                            .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                            .duration(LENGTH_LONG)
                            .icon(R.drawable.salvavidas_icono)
                            .spinIcon()
                            .textBold()
                            .alpha(255)
                            .build();
                    st.show();
                } else {
                    btnGiroAutomatico.setBackgroundResource(R.drawable.button_states_rosa);
                    btnGiroAutomatico.setText(getString(R.string.off));
                    giroAutomatico=false;
                    StyleableToast st = new StyleableToast
                            .Builder(getApplicationContext())
                            .text(getResources().getString(R.string.giro_autom_off))
                            .typeface(type)
                            .textColor(Color.WHITE)
                            .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                            .duration(LENGTH_LONG)
                            .icon(R.drawable.salvavidas_icono)
                            .spinIcon()
                            .textBold()
                            .alpha(255)
                            .build();
                    st.show();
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
        // "Bajar fichas": el modo nuevo se aplica al instante, aunque estés en medio de bajar fichas
        if (online) {
            // En el online el modo de fichas es el mismo para los dos y no se cambia en la partida
            ModoFichas.mostrarFijo(this, btnGiroAutomatico, tvGiroAutomatico, type, modoFichas);
        } else ModoFichas.configurarBoton(this, btnGiroAutomatico, tvGiroAutomatico, type, new Runnable() {
            @Override
            public void run() {
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
                cambiarModoFichas(ModoFichas.get(Juego.this));
            }
        });
        // Sacar las opciones ocultas para que no queden huecos en la grilla
        android.view.ViewGroup grillaOp = (android.view.ViewGroup) dialogOpciones.findViewById(R.id.gridOpciones);
        for (int k = grillaOp.getChildCount() - 1; k >= 0; k--) {
            if (grillaOp.getChildAt(k).getVisibility() == View.GONE) grillaOp.removeViewAt(k);
        }
        dialogOpciones.show();
    }

//VER TEMA DE LOS PERSONAJES QUE ADIVINA EL CONTRINCANTE...HACER ALGO DE RANDOM SEGUN LA CANT DE PERSONAJES VALIDOS PARA EL CONTRINCANTE
    public void adivinarOPreguntarContrincante(){
        if (online) {
            terminarTurnoOnline();
            return;
        }
        if (diario) {
            turnoJugador(); // no hay rival que pregunte: sigue tu turno
            return;
        }
        // Una sola acción por turno: o adivina o pregunta (antes podían abrirse las dos).
        int quedanMaquina = 24 - listaDePersonajesATacharContrincante.size();
        int quedanJugador = 24 - listaDePersonajesATachar1.size();
        dificultad = MaquinaIA.getDificultad(this);
        // Si ya no le sirve ninguna pregunta (por ejemplo, le quedan dos personajes iguales), arriesga
        boolean sinPreguntas = !MaquinaIA.hayPreguntaUtil(personajeContrincanteService.getPreguntas(),
                personajeContrincanteService.getPersonajesValidos());
        if (sinPreguntas || MaquinaIA.debeAdivinar(dificultad, quedanMaquina, quedanJugador)) {
            adivinaContrincante();
        } else {
            dialogPreguntaContrincante();
        }
    }

    // La máquina adivinó mal: tacha a ese personaje para no repetirlo.
    /** Si ganaste sin adivinar vos (el rival se equivocó o abandonó), qué decir en el cartel final. */
    private int motivoVictoria = 0;

    private void maquinaFallo(Personaje p) {
        motivoVictoria = R.string.gano_maquina_fallo;
        historial.agregarIntento(false, p.getId(), false);
        personajeContrincanteService.tacharPersonajeValidoAlResolverMal(p.getId());
        if (!listaDePersonajesATacharContrincante.contains(p.getId())) {
            listaDePersonajesATacharContrincante.add(p.getId());
        }
        new StyleableToast.Builder(Juego.this)
                .text(getString(R.string.maquina_fallo))
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(ContextCompat.getColor(Juego.this, R.color.verde))
                .duration(LENGTH_LONG)
                .build().show();
    }


    //DIALOG ADIVINA CONTRINCANTE
    public void adivinaContrincante() {
        setMiTurno(false);
        dialogAdivinaContrincante = new Dialog(Juego.this, R.style.PauseDialog);
        dialogAdivinaContrincante.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogAdivinaContrincante.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogAdivinaContrincante.setCancelable(false);
        dialogAdivinaContrincante.setContentView(R.layout.dialog_pregunta);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogAdivinaContrincante.getWindow().setLayout(width, height);

        TextView tvPregunta = (TextView) dialogAdivinaContrincante.findViewById(R.id.tvPregunta);
        final ImageView personaje = (ImageView) dialogAdivinaContrincante.findViewById(R.id.personaje);
        Button btnSi = (Button) dialogAdivinaContrincante.findViewById(R.id.btnSi);
        Button btnNo = (Button) dialogAdivinaContrincante.findViewById(R.id.btnNo);
        tvPregunta.setTypeface(type);
        btnSi.setTypeface(type);
        btnNo.setTypeface(type);

        if (personajeContrincanteService.getPersonajesValidos() == null
                || personajeContrincanteService.getPersonajesValidos().isEmpty()) {
            dialogAdivinaContrincante = null;
            dialogPreguntaContrincante();
            return;
        }
        final Personaje personajeRandomAAdivinar = personajeContrincanteService.personajeRandomAAdivinar();
        int idImagen = this.getResources().getIdentifier("personaje" + personajeRandomAAdivinar.getId(), "drawable", this.getPackageName());
        //PONGO LA FOTO DEL PERSONAJE A ADIVINAR X EL CONTRINCANTE
        TableroPropio.poner(personaje, personajeRandomAAdivinar.getId());
        //PREGUNTA ALEATORIA DEL CONTRINCANTE
        tvPregunta.setText(getString(R.string.adivina_contrincante));

        // Al lado, tu personaje en chiquito para que puedas comparar
        final boolean esElMio = personajeRandomAAdivinar.getId() == personaje1.getId();
        try {
            android.view.ViewGroup caja = (android.view.ViewGroup) personaje.getParent();
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(android.view.Gravity.CENTER);
            TextView tvTuyo = new TextView(this);
            tvTuyo.setText(getString(R.string.tu_personaje));
            tvTuyo.setTypeface(type);
            tvTuyo.setTextColor(Color.WHITE);
            tvTuyo.setTextSize(16);
            ImageView mio = new ImageView(this);
            int lado = (int) (56 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(lado, lado);
            lp.leftMargin = lado / 6;
            mio.setLayoutParams(lp);
            mio.setBackgroundResource(R.drawable.button_states_ficha_amarillo);
            TableroPropio.poner(mio, nroPersonaje1);
            fila.addView(tvTuyo);
            fila.addView(mio);
            caja.addView(fila, caja.indexOfChild(personaje) + 1);
        } catch (Exception ignorada) { }

        View.OnClickListener responder = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean dijoSi = view.getId() == R.id.btnSi;
                if (dijoSi != esElMio) {
                    // Respuesta equivocada: tiembla la ventana y se le muestra la correcta
                    erroresRespuesta++;
                    View ventana = ((android.view.ViewGroup) dialogAdivinaContrincante
                            .findViewById(android.R.id.content)).getChildAt(0);
                    if (ventana != null) {
                        ventana.startAnimation(AnimationUtils.loadAnimation(Juego.this, R.anim.temblor));
                    }
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS,
                            android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                    if (sonidos != EstadoSonido.SOUND_OFF) {
                        soundPool.play(sonidoError, 0.9f, 0.9f, 1, 0, 1f);
                    }
                    new StyleableToast.Builder(Juego.this)
                            .text(getString(esElMio ? R.string.fijate_si : R.string.fijate_no))
                            .typeface(type)
                            .textColor(Color.WHITE)
                            .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                            .build().show();
                    return;
                }
                if (esElMio) {
                    resultado = 2;
                    resultado();
                } else {
                    // Como en el juego de mesa: si arriesga y se equivoca, pierde (ganás vos)
                    maquinaFallo(personajeRandomAAdivinar);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing()) return;
                            resultado = 0;
                            resultado();
                        }
                    }, 1300);
                }
                dialogAdivinaContrincante.dismiss();
            }
        };
        btnNo.setOnClickListener(responder);
        btnSi.setOnClickListener(responder);

        dialogAdivinaContrincante.show();

    }




    //DIALOG PREGUNTA CONTRINCANTE
    public void dialogPreguntaContrincante() {
        setMiTurno(false);
        dialogPregunta = new Dialog(Juego.this, R.style.PauseDialog);
        dialogPregunta.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogPregunta.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogPregunta.setCancelable(false);
        dialogPregunta.setContentView(R.layout.dialog_pregunta);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogPregunta.getWindow().setLayout(width, height);


        TextView tvPregunta = (TextView) dialogPregunta.findViewById(R.id.tvPregunta);
        final ImageView personaje = (ImageView) dialogPregunta.findViewById(R.id.personaje);
        Button btnSi = (Button) dialogPregunta.findViewById(R.id.btnSi);
        Button btnNo = (Button) dialogPregunta.findViewById(R.id.btnNo);
        tvPregunta.setTypeface(type);
        btnSi.setTypeface(type);
        btnNo.setTypeface(type);

        //PONGO LA FOTO DE MI PERSONAJE
        TableroPropio.poner(personaje, nroPersonaje1);
        //PREGUNTA ALEATORIA DEL CONTRINCANTE
        dificultad = MaquinaIA.getDificultad(this);
        if (online && preguntaRivalId > 0) {
            int res = getResources().getIdentifier("pregunta" + preguntaRivalId, "string", getPackageName());
            preguntaContrincante = new Preguntas(preguntaRivalId, res != 0 ? getString(res) : "?", false);
            preguntaRivalId = 0;
        } else {
            preguntaContrincante = MaquinaIA.elegirPregunta(dificultad,
                    personajeContrincanteService.getPreguntas(),
                    personajeContrincanteService.getPersonajesValidos());
        }
        if (preguntaContrincante == null) {
            preguntaContrincante = personajeContrincanteService.preguntaRandom(personaje1);
        }
        if (preguntaContrincante == null) {
            // No le quedan preguntas: en vez de cerrarse el juego, la máquina arriesga
            dialogPregunta = null;
            if (personajeContrincanteService.getPersonajesValidos() != null
                    && !personajeContrincanteService.getPersonajesValidos().isEmpty()) {
                adivinaContrincante();
            } else {
                turnoJugador();
            }
            return;
        }
        String textoPreguntaContrincante = preguntaContrincante.getPregunta();
        preguntaSeleccionadaContrincante = preguntaContrincante.getId();
        historial.agregarPregunta(false, preguntaSeleccionadaContrincante,
                MaquinaIA.cumple(personaje1, preguntaSeleccionadaContrincante));
        tvPregunta.setText(textoPreguntaContrincante);

        switch (preguntaSeleccionadaContrincante) {
            case 1:
                //VERIFICO SI CUMPLE LA CARACTERISTICA
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isEstaSonriendo();
                //SI NO LA CUMPLE LOS BORRO
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEstaSonriendo(false);
                } else {
                    //SI LA CUMPLE BORRO LOS QUE NO LA CUMPLEN
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEstaSonriendo(true);
                }
                break;
            case 2:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isEstaSerio();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEstaSerio(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEstaSerio(true);
                }
                break;
            case 3:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isEsHombre();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEsHombre(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEsHombre(true);
                }
                break;
            case 4:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isEsMujer();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEsMujer(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEsMujer(true);
                }
                break;
            case 5:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePielClara();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePielClara(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePielClara(true);
                }
                break;
            case 6:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePielOscura();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePielOscura(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePielOscura(true);
                }
                break;
            case 7:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isLlevaGafas();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaGafas(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaGafas(true);
                }
                break;
            case 8:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isLlevaSombrero();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaSombrero(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaSombrero(true);
                }
                break;
            case 9:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneOjosAbiertos();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneOjosAbiertos(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneOjosAbiertos(true);
                }
                break;
            case 10:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneOjosCerrados();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneOjosCerrados(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneOjosCerrados(true);
                }
                break;
            case 11:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePeloNegro();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloNegro(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloNegro(true);
                }
                break;
            case 12:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePeloMarron();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloMarron(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloMarron(true);
                }
                break;
            case 13:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePeloAmarillo();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloAmarillo(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloAmarillo(true);
                }
                break;
            case 14:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePeloGris();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloGris(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloGris(true);
                }
                break;
            case 15:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePeloCorto();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloCorto(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloCorto(true);
                }
                break;
            case 16:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTienePeloLargo();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloLargo(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTienePeloLargo(true);
                }
                break;
            case 17:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isEsCalvo();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEsCalvo(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorEsCalvo(true);
                }
                break;
            case 18:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneBocaPequenia();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneBocaPequenia(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneBocaPequenia(true);
                }
                break;
            case 19:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneBocaGrande();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneBocaGrande(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneBocaGrande(true);
                }
                break;
            case 20:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isLlevaBarba();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaBarba(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaBarba(true);
                }
                break;
            case 21:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isLlevaBigote();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaBigote(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorLlevaBigote(true);
                }
                break;
            case 22:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneNarizAncha();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneNarizAncha(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneNarizAncha(true);
                }
                break;
            case 23:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneNarizLarga();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneNarizLarga(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneNarizLarga(true);
                }
                break;
            case 24:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneLabiosRojos();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneLabiosRojos(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneLabiosRojos(true);
                }
                break;
            case 25:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isSeLeVenLosDientes();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorSeLeVenLosDientes(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorSeLeVenLosDientes(true);
                }
                break;
            case 26:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneRulos();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneRulos(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneRulos(true);
                }
                break;
            case 27:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneAritos();
                if (cumpleCaracteristicaContrincante == false) {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneAritos(false);
                } else {
                    personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorTieneAritos(true);
                }
                break;
            case 28:
                cumpleCaracteristicaContrincante = personaje1.getCaracteristicas().isTieneFlequillo();
                personajesFiltradosContrincante = personajeContrincanteService.buscarPersonajePorPregunta(28,
                        cumpleCaracteristicaContrincante);
                break;


        }

        //CARGO EL ARRAY DE ENTEROS CON EL ID DE LOS PERSONAJES A TACHAR DE LA LISTA DEL CONTRINCANTE
        for (Personaje personaje1 : personajesFiltradosContrincante.getListaPersonajesTachados()) {
            //SI EL PERSONAJE A TACHAR NO ESTABA EN LA LISTA A TACHAR (X UNA PREGUNTA ANTERIOR) LO AGREGO
            if (!listaDePersonajesATacharContrincante.contains(personaje1.getId())) {
                listaDePersonajesATacharContrincante.add(personaje1.getId());
            }
        }
        //Toast.makeText(this, "" + listaDePersonajesATacharContrincante, Toast.LENGTH_SHORT).show();

        // Respondés vos: si la respuesta no coincide con tu personaje, el juego te avisa y no avanza
        final boolean respuestaCorrecta = cumpleCaracteristicaContrincante;
        final String textoPregunta = textoPreguntaContrincante;
        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                responderMaquina(false, respuestaCorrecta, textoPregunta, personaje, view);
            }
        });

        btnSi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                responderMaquina(true, respuestaCorrecta, textoPregunta, personaje, view);
            }
        });

        // Online: igual que contra la máquina, respondés vos la pregunta del rival
        // (a él ya se le bajaron las fichas solas, porque su celular conoce la respuesta)
        dialogPregunta.show();
        consejo("responder", R.string.tip_responder, 500, personaje);

    }


    //DIALOG CONTRINCANTE
    public void dialogTableroContrincante() {
        dialogTableroContrincante = new Dialog(Juego.this, R.style.PauseDialog2);
        dialogTableroContrincante.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogTableroContrincante.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogTableroContrincante.setCancelable(false);
        dialogTableroContrincante.setContentView(R.layout.dialog_contrincante);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogTableroContrincante.getWindow().setLayout(width, height);

        primeraVez=false;

        /*if(primeraVez==true) {
            //TOAST
            StyleableToast st = new StyleableToast
                    .Builder(this)
                    .text(getResources().getString(R.string.tablero_oponente))
                    .typeface(type)
                    .textColor(Color.WHITE)
                    .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                    .duration(LENGTH_LONG)
                    .icon(R.drawable.salvavidas_icono)
                    .spinIcon()
                    .textBold()
                    .alpha(255)
                    .build();
            st.show();
        }*/


        //Button cerrarX = (Button) dialogContrincante.findViewById(R.id.cerrarX);
        TextView tvTitulo = (TextView) dialogTableroContrincante.findViewById(R.id.tvTitulo);

        //cerrarX.setTypeface(type);
        tvTitulo.setTypeface(type);
        //SI PERDI CIERRO EL TABLERO DESPUES DE UN SEGUNDO


        //IMAGENES
        imagenFrenteContrincante = new ImageView[25];
        imagenAtrasContrincante = new ImageView[25];
        //IDENTIFICO TODAS LAS IMAGENES
        Resources res = getResources(); //if you are in an activity
        for (int i = 1; i < 25; i++) {
            //IMAGENES FRONTALES
            String idNameFrente = "personaje_" + i + "_frente";
            imagenFrenteContrincante[i] = (ImageView) dialogTableroContrincante.findViewById(res.getIdentifier(idNameFrente, "id", getPackageName()));
            TableroPropio.poner(imagenFrenteContrincante[i], i);
            //IMAGENES TRASERAS
            String idNameAtras = "personaje_" + i + "_atras";
            imagenAtrasContrincante[i] = (ImageView) dialogTableroContrincante.findViewById(res.getIdentifier(idNameAtras, "id", getPackageName()));
            //PARA QUE ESTEN TODAS DESHABILITADAS
            imagenAtrasContrincante[i].setEnabled(false);
            imagenFrenteContrincante[i].setEnabled(false);
            //SI YA DIO VUELTA EL PERSONAJE POR UNA PREGUNTA ANTEIROR, QUE APAREZCA DADO VUELTA
            if (isBackVisibleContrincante[i]) {
                setRightOutFast[i].setTarget(imagenFrenteContrincante[i]);
                setLeftInFast[i].setTarget(imagenAtrasContrincante[i]);
                setRightOutFast[i].start();
                setLeftInFast[i].start();
            }
        }

        //DOY VUELTA LOS PERSONAJES QUE NO CUMPLEN LA CARACTERISTICA (en cascada, como las tuyas)
        int cascadaRival = 0;
        for (int k = 0; k < listaDePersonajesATacharContrincante.size(); k++) {
            final int n = listaDePersonajesATacharContrincante.get(k);
            if (n < 1 || n > 24 || isBackVisibleContrincante[n]) continue;
            isBackVisibleContrincante[n] = true;
            final ImageView frente = imagenFrenteContrincante[n], atras = imagenAtrasContrincante[n];
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing()) return;
                    setRightOut[n].setTarget(frente);
                    setLeftIn[n].setTarget(atras);
                    setRightOut[n].start();
                    setLeftIn[n].start();
                    if (sonidos != EstadoSonido.SOUND_OFF) {
                        soundPool.play(sonidoCaras, 0.8f, 0.8f, 1, 0, 0.9f + (float) Math.random() * 0.25f);
                    }
                }
            }, 400L + 90L * cascadaRival++);
        }
        final long esperaRival = (online ? 1300L : 2500L) + 90L * cascadaRival;

        /*if (listaDePersonajesATacharContrincante.size() == 23) {
                     resultado=2;
        }*/



        final boolean[] siguio = {false};
        final Runnable seguir = new Runnable() {
            public void run() {
                if (isFinishing() || siguio[0]) return;
                siguio[0] = true;
                dialogTableroContrincante.dismiss();
                actualizarCarasRival(true);
                if(resultado==2){
                    resultado();
                } else {
                    turnoJugador();
                    View contador = findViewById(R.id.lugarContador);
                    if (!online && !diario && contador != null) {
                        consejo("contador", R.string.tip_contador, 500, contador);
                    }
                }
            }
        };
        if (online) {
            // Online: se cierra solo enseguida, o antes si tocás
            dialogTableroContrincante.getWindow().getDecorView().setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent e) {
                    if (e.getAction() == android.view.MotionEvent.ACTION_UP) seguir.run();
                    return true;
                }
            });
        }
        if (!online && !com.sistemasmas.quienesquien.Guia.visto(this, "tablero_rival")) {
            // Primera vez: el tablero de la máquina se queda abierto hasta que se lea la explicación
            new Handler().postDelayed(new Runnable() {
                public void run() {
                    if (isFinishing()) return;
                    com.sistemasmas.quienesquien.Guia.elegir(Juego.this, "tablero_rival",
                            getString(R.string.tip_tablero_rival), null, type, null, null,
                            new com.sistemasmas.quienesquien.Guia.AlElegir() {
                                @Override
                                public void elegido(int opcion) {
                                    new Handler().postDelayed(seguir, 300);
                                }
                            });
                }
            }, 1200L + 90L * cascadaRival);
            // Por las dudas (si el cartel no llegara a mostrarse), el juego sigue igual
            new Handler().postDelayed(seguir, esperaRival + 20000L);
        } else {
            new Handler().postDelayed(seguir, esperaRival);
        }

        /*cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogContrincante.dismiss();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }
            }
        });*/

        dialogTableroContrincante.show();

    }

    public void resultado() {
        dialogResultado = new Dialog(Juego.this, R.style.PauseDialog);
        dialogResultado.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogResultado.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogResultado.setCancelable(false);
        dialogResultado.setContentView(R.layout.dialog_resultado);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogResultado.getWindow().setLayout(width, height);

        TextView tvResultado = (TextView) dialogResultado.findViewById(R.id.tvResultado);
        Button btnJugarDeNuevo = (Button) dialogResultado.findViewById(R.id.btnJugarDeNuevo);
        Button btnContinuarVideo = (Button) dialogResultado.findViewById(R.id.btnContinuarVideo);
        ImageView personaje = (ImageView) dialogResultado.findViewById(R.id.personaje);
        LinearLayout linearDialog = (LinearLayout) dialogResultado.findViewById(R.id.linearDialog);



        //PONGO LA CARA ADIVINADA
        int resIdContrincante = this.getResources().getIdentifier("personaje" + nroPersonajeContrincante, "drawable", this.getPackageName());
        int resIdJugador1 = this.getResources().getIdentifier("personaje" + nroPersonaje1, "drawable", this.getPackageName());


        //ESTADISTICAS: SE GUARDA UNA SOLA VEZ POR PARTIDA
        boolean gano = resultado != 2;
        if (gano && !partidaRegistrada) com.sistemasmas.quienesquien.Resena.victoria(this);
        TextView tvEstadisticas = (TextView) dialogResultado.findViewById(R.id.tvEstadisticas);
        TextView tvRecord = (TextView) dialogResultado.findViewById(R.id.tvRecord);
        Estadisticas est;
        if (!partidaRegistrada) {
            partidaRegistrada = true;
            int segundos = (int) ((System.currentTimeMillis() - tiempoInicio) / 1000);
            est = Estadisticas.registrar(this, gano, preguntasHechas, segundos);
        } else {
            est = Estadisticas.leer(this);
        }
        String avisoMisiones = "";
        if (!misionRegistrada) {
            misionRegistrada = true;
            avisoMisiones = com.sistemasmas.quienesquien.Misiones.registrarPartida(this,
                    online ? com.sistemasmas.quienesquien.Misiones.ONLINE
                            : diario ? com.sistemasmas.quienesquien.Misiones.DIARIO
                            : com.sistemasmas.quienesquien.Misiones.MAQUINA,
                    gano, dificultad, usoSalvavidas, preguntasHechas, clasico());
            monedasMisiones = com.sistemasmas.quienesquien.Misiones.ultimoPremio;
        }
        if (serie != null && serie.esSerie()) {
            if (!serieRegistrada) {
                serieRegistrada = true;
                serieDespues = serie.conResultado(gano);
                if (serieDespues.terminada()) {
                    Estadisticas.registrarSerie(this, serieDespues.jugador > serieDespues.maquina);
                }
            }
        } else {
            serieDespues = null;
        }
        if (!monedasEntregadas) {
            monedasEntregadas = true;
            monedasGanadas = 0;
            if (gano) monedasGanadas += Monedas.premioPartida(dificultad);
            if (serieDespues != null && serieDespues.terminada() && serieDespues.jugador > serieDespues.maquina) {
                monedasGanadas += Monedas.PREMIO_SERIE;
            }
            if (monedasGanadas > 0) Monedas.sumar(this, monedasGanadas);
            if (gano) {
                Logros.Victoria v = new Logros.Victoria();
                v.dificultad = dificultad;
                v.preguntas = preguntasHechas;
                v.segundos = (int) ((System.currentTimeMillis() - tiempoInicio) / 1000);
                v.racha = est.racha;
                v.ganadasTotal = est.ganadas;
                v.erroresRespuesta = erroresRespuesta;
                v.clasico = clasico();
                v.usoSalvavidas = usoSalvavidas;
                v.ganoSerie = serieDespues != null && serieDespues.terminada() && serieDespues.jugador > serieDespues.maquina;
                v.largoSerie = serieDespues != null ? serieDespues.total : 1;
                logrosNuevos = Logros.evaluar(this, v);
                for (Logros.Logro l : logrosNuevos) avisarLogro(l);
            }
        }
        String textoEst = getString(R.string.est_racha_resultado, est.racha, est.mejorRacha);
        if (gano && personajeContrincante != null && personajeContrincante.getNombre() != null) {
            textoEst = getString(R.string.era_nombre, personajeContrincante.getNombre()) + "\n" + textoEst;
        }
        if (gano && preguntasHechas > 0) {
            textoEst = getString(R.string.est_preguntas_resultado, preguntasHechas) + "\n" + textoEst;
        }
        if (serieDespues != null) {
            textoEst = getString(R.string.serie_marcador, serieDespues.jugador, serieDespues.maquina) + "\n" + textoEst;
        }
        if (clasico() && nroPersonajeContrincante > 0 && nroPersonajeContrincante < 25
                && isBackVisible[nroPersonajeContrincante]) {
            textoEst = textoEst + "\n" + getString(R.string.clasico_bajaste_rival);
        }
        if (!gano) {
            textoEst = textoEst + "\n" + (personajeContrincante != null && personajeContrincante.getNombre() != null
                    ? getString(R.string.era_este_nombre, personajeContrincante.getNombre())
                    : getString(R.string.era_este));
        }
        if (monedasGanadas > 0) {
            textoEst = textoEst + "\n" + getString(R.string.monedas_ganadas, monedasGanadas, Monedas.saldo(this));
        }
        if (subidaNivel == null) {
            subidaNivel = com.sistemasmas.quienesquien.Nivel.sumar(this,
                    com.sistemasmas.quienesquien.Nivel.xpPartida(gano, online, diario, dificultad, preguntasHechas));
        }
        final String lineaXp = getString(R.string.xp_ganada, subidaNivel.xpGanada,
                com.sistemasmas.quienesquien.Nivel.etiqueta(this));
        for (Logros.Logro l : logrosNuevos) {
            textoEst = textoEst + "\n" + getString(R.string.logro_resultado, getString(l.titulo));
        }
        if (diario) {
            com.sistemasmas.quienesquien.Diario.guardar(this, numeroDiario, gano, preguntasHechas, modoFichas);
            textoEst = com.sistemasmas.quienesquien.Diario.textoCompartir(this, numeroDiario)
                    .split("\n", 3)[1] + "\n" + getString(R.string.diario_volve_manana);
            if (!gano && personajeContrincante != null) {
                textoEst = textoEst + "\n" + getString(R.string.era_este_nombre, personajeContrincante.getNombre());
            }
        }
        if (!avisoMisiones.isEmpty()) textoEst = textoEst + "\n" + avisoMisiones;
        textoEst = textoEst + "\n" + lineaXp;
        tvEstadisticas.setText(textoEst);
        tvEstadisticas.setTypeface(type);
        tvRecord.setTypeface(type);
        if (gano && (est.nuevoRecordRacha || est.nuevoRecordPreguntas || est.nuevoRecordTiempo)) {
            tvRecord.setVisibility(View.VISIBLE);
            android.view.animation.ScaleAnimation latido = new android.view.animation.ScaleAnimation(
                    1f, 1.15f, 1f, 1.15f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f);
            latido.setDuration(450);
            latido.setRepeatMode(android.view.animation.Animation.REVERSE);
            latido.setRepeatCount(android.view.animation.Animation.INFINITE);
            tvRecord.startAnimation(latido);
        }
        if (sonidos != EstadoSonido.SOUND_OFF) {
            soundPool.play(gano ? sonidoGanar : sonidoPerder, 1, 1, 2, 0, 1);
        }

        if(resultado==2){
            tvResultado.setText(getResources().getString(R.string.perdiste));
            // Mostrar quién era el personaje de la máquina
            TableroPropio.poner(personaje, nroPersonajeContrincante);
            personaje.setVisibility(View.VISIBLE);
            btnContinuarVideo.setVisibility(View.VISIBLE);
            linearDialog.setBackgroundResource(R.drawable.button_selector_rosa);
        }else{
            if (motivoVictoria != 0) {
                // No adivinaste vos: ganaste porque el rival se equivocó (o abandonó)
                String titulo = getString(R.string.ganaste_titulo);
                String motivo = getString(motivoVictoria);
                android.text.SpannableString sp = new android.text.SpannableString(titulo + "\n" + motivo);
                sp.setSpan(new android.text.style.RelativeSizeSpan(0.45f), titulo.length() + 1, sp.length(), 0);
                tvResultado.setText(sp);
            } else {
                tvResultado.setText(getResources().getString(R.string.adivinaste));
            }
            TableroPropio.poner(personaje, nroPersonajeContrincante);
            linearDialog.setBackgroundResource(R.drawable.button_selector_verde);

            final ConfettiView viewKonfetti = (ConfettiView) dialogResultado.findViewById(R.id.viewKonfetti);
            viewKonfetti.burst(Color.YELLOW, Color.GREEN, Color.MAGENTA);
        }

        tvResultado.setTypeface(type);
        btnJugarDeNuevo.setTypeface(type);
        btnContinuarVideo.setTypeface(type);
        // El botón "continuar viendo un video" no hace nada: se oculta
        btnContinuarVideo.setVisibility(View.GONE);
        if (serieDespues != null) {
            if (serieDespues.terminada()) {
                boolean ganoSerie = serieDespues.jugador > serieDespues.maquina;
                tvResultado.setText(getString(ganoSerie ? R.string.serie_ganaste : R.string.serie_perdiste));
                btnJugarDeNuevo.setText(getString(R.string.serie_nueva));
                if (ganoSerie) {
                    final ConfettiView confetiSerie = (ConfettiView) dialogResultado.findViewById(R.id.viewKonfetti);
                    confetiSerie.burst(Color.YELLOW, Color.CYAN, Color.MAGENTA, Color.GREEN, 0xFFFF9800);
                }
            } else {
                btnJugarDeNuevo.setText(getString(R.string.serie_siguiente));
            }
        }


        if (online) {
            botonRevancha = btnContinuarVideo;
            btnContinuarVideo.setVisibility(View.VISIBLE);
            btnContinuarVideo.setText(getString(revanchaRival != null ? R.string.revancha_aceptar : R.string.revancha));
            btnContinuarVideo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pedirRevancha(view);
                }
            });
        }
        if (diario) {
            btnJugarDeNuevo.setText(getString(R.string.compartir_emoji));
            // El otro botón del cartel pasa a ser "Inicio"
            btnContinuarVideo.setVisibility(View.VISIBLE);
            btnContinuarVideo.setText(getString(R.string.inicio_emoji));
            btnContinuarVideo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent menu = new Intent(Juego.this, ModosDeJuego.class);
                    menu.putExtra("modo_de_juego", 1);
                    menu.putExtra(ModosDeJuego.EXTRA_VER_DIARIO, true);
                    startActivity(menu);
                    overridePendingTransition(R.anim.slide_out_back, R.anim.slide_in_back);
                    Juego.this.finish();
                }
            });
        }
        btnJugarDeNuevo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (diario) {
                    // Compartir no cierra el resultado: para volver está el botón Inicio
                    com.sistemasmas.quienesquien.Diario.compartir(Juego.this, numeroDiario);
                    return;
                }
                if (online) {
                    startActivity(new Intent(Juego.this, JuegoOnline.class));
                    overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                    Juego.this.finish();
                    return;
                }
                Intent atras = new Intent(Juego.this, Juego.class);
                atras.putExtra("modo_de_juego", modoJuego);
                if (serieDespues != null && !serieDespues.terminada()) {
                    serieDespues.guardarEn(atras); // sigue la serie
                }
                startActivity(atras);
                overridePendingTransition(R.anim.slide_out_back, R.anim.slide_in_back);
                Juego.this.finish();

                dialogResultado.dismiss();
                //PARA DETERMINAR SI REPRODUCE EL SONIDO DEL BOTON O NO
                if (sonidos == EstadoSonido.SOUND_OFF) {
                } else {
                    soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
                }

            }
        });

        dialogResultado.show();
        if (subidaNivel != null && subidaNivel.subio()) {
            final int nv = subidaNivel.nivelDespues;
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing()) return;
                    if (sonidos != EstadoSonido.SOUND_OFF) soundPool.play(sonidoGanar, 1, 1, 2, 0, 1.25f);
                    com.sistemasmas.quienesquien.Guia.mostrar(Juego.this, "nivel_" + nv,
                            getString(R.string.nivel_subiste, nv, com.sistemasmas.quienesquien.Nivel.titulo(Juego.this, nv)), type);
                }
            }, 2600);
        }
        final int totalMonedas = monedasGanadas + monedasMisiones;
        if (totalMonedas > 0) {
            monedasMisiones = 0;
            final Dialog dr = dialogResultado;
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!isFinishing()) lluviaDeMonedas(dr, totalMonedas);
                }
            }, 700);
        }


    }

    public void dialogSalir() {
        dialogSalir = new Dialog(Juego.this, R.style.PauseDialog);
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
                if (online && !finOnline) {
                    OnlineSala.enviar(sala, yo, "abandono", 0);
                    finOnline = true;
                }
                Intent atras = new Intent(Juego.this, ModosDeJuego.class);
                atras.putExtra("modo_de_juego", modoJuego);
                startActivity(atras);
                overridePendingTransition(R.anim.slide_out_back, R.anim.slide_in_back);
                Juego.this.finish();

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

    //DIALOG ADIVINAR
    public void dialogAdivinar() {
        dialogAdivinar = new Dialog(Juego.this, R.style.PauseDialog);
        dialogAdivinar.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //QUE SE MANTENGA A PANTALLA COMPLETA
        dialogAdivinar.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        dialogAdivinar.setCancelable(false);
        dialogAdivinar.setContentView(R.layout.dialog_pregunta);
        Display dm = getWindowManager().getDefaultDisplay();
        final int width = dm.getWidth();
        final int height = dm.getHeight();
        dialogAdivinar.getWindow().setLayout(width, height);

        TextView tvPregunta = (TextView) dialogAdivinar.findViewById(R.id.tvPregunta);
        final ImageView personaje = (ImageView) dialogAdivinar.findViewById(R.id.personaje);
        Button btnSi = (Button) dialogAdivinar.findViewById(R.id.btnSi);
        Button btnNo = (Button) dialogAdivinar.findViewById(R.id.btnNo);
        tvPregunta.setTypeface(type);
        btnSi.setTypeface(type);
        btnNo.setTypeface(type);
        tvPregunta.setText(getString(R.string.deseas_adivinar));
        TableroPropio.poner(personaje, idAdivinar);


        // (antes acá salía "respondele a tu adversario", que no correspondía)


        //PARA CAMBIAR EL PERSONAJE SI NO ME GUSTA
        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Sigue en "elegí a quién adivinar": puede tocar otra ficha o Cancelar
                dialogAdivinar.dismiss();
                java.util.List<Integer> elegibles = new java.util.ArrayList<>();
                for (int i = 1; i < 25; i++) if (!isBackVisible[i]) elegibles.add(i);
                marcarFichas(elegibles);
            }
        });

        btnSi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //AGREGO A LA LISTA LAS CARAS QUE SE VAN CLICKEANDO
                carasClickeadas1.add(p);
                if (online) {
                    OnlineSala.enviar(sala, yo, "adivina", p);
                    finOnline = true;
                }

                if(p==nroPersonajeContrincante){
                    resultado();
                }
                else{
                    //SI NO ADIVINO, DOY VUELTA LA TARJETA
                    setRightOut[p].setTarget(imagenFrente[p]);
                    setLeftIn[p].setTarget(imagenAtras[p]);
                    setRightOut[p].start();
                    setLeftIn[p].start();
                    isBackVisible[p] = true;
                    //HACER CUADRO DE PERDISTE, Y QUE TENGA POSIBILIDAD DE CONTINUAR
                    resultado=2;
                    resultado();
                }
                dialogAdivinar.dismiss();
            }
        });

        dejarDeMarcar();
        dialogAdivinar.show();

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
        btnPreguntar.setVisibility(View.VISIBLE);
        btnAdivinar.setVisibility(View.VISIBLE);
        btnOpciones.setVisibility(View.VISIBLE);
        btnBack.setVisibility(View.VISIBLE);
        btnMonedas.setVisibility(View.VISIBLE);
        findViewById(R.id.btnSalvavidas).setVisibility(diario ? View.GONE : View.VISIBLE);

        btnOpciones.startAnimation(animAnticipateOvershoot);
        findViewById(R.id.btnSalvavidas).startAnimation(animAnticipateOvershoot);
        btnBack.startAnimation(animAnticipateOvershoot);
        btnAdivinar.startAnimation(animAnticipateOvershoot);
        btnMonedas.startAnimation(animAnticipateOvershoot);
        btnPreguntar.startAnimation(animAnticipateOvershoot);
    }

    // Pasa al personaje anterior (-1) o siguiente (+1) en la pantalla de elegir personaje
    private TextView tvNombreElegido;

    // "+N 🪙" que sube y se desvanece, con sonido de moneda
    private void lluviaDeMonedas(Dialog d, int cantidad) {
        if (d == null || !d.isShowing()) return;
        android.widget.FrameLayout raiz = (android.widget.FrameLayout) d.findViewById(android.R.id.content);
        if (raiz == null) return;
        float den = getResources().getDisplayMetrics().density;
        TextView t = new TextView(this);
        t.setText("+" + cantidad + " 🪙");
        t.setTypeface(type);
        t.setTextSize(40);
        t.setTextColor(0xFFFFC107);
        t.setShadowLayer(6 * den, 0, 2 * den, 0xAA000000);
        raiz.addView(t, new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT, android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER));
        t.setScaleX(0.3f);
        t.setScaleY(0.3f);
        t.animate().scaleX(1.2f).scaleY(1.2f).setDuration(250)
                .setInterpolator(new android.view.animation.OvershootInterpolator()).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        t.animate().translationY(-140 * den).alpha(0f).scaleX(0.9f).scaleY(0.9f)
                                .setStartDelay(500).setDuration(900).start();
                    }
                }).start();
        if (sonidos != EstadoSonido.SOUND_OFF) {
            soundPool.play(sonidoMoneda, 1, 1, 2, 0, 1);
            final int veces = Math.min(3, 1 + cantidad / 15);
            for (int k = 1; k < veces; k++) {
                final float tono = 1f + 0.08f * k;
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        soundPool.play(sonidoMoneda, 0.8f, 0.8f, 2, 0, tono);
                    }
                }, 140L * k);
            }
        }
    }

    private void aplicarFuenteDialogo(View v) {
        if (v instanceof TextView) {
            ((TextView) v).setTypeface(type);
        } else if (v instanceof android.view.ViewGroup) {
            for (int i = 0; i < ((android.view.ViewGroup) v).getChildCount(); i++) aplicarFuenteDialogo(((android.view.ViewGroup) v).getChildAt(i));
        }
    }

    // Primera partida guiada: cartelitos que resaltan qué tocar (cada uno aparece una sola vez)
    private void consejo(final String clave, final int texto, long demora, final View... objetivos) {
        if (com.sistemasmas.quienesquien.Guia.visto(this, clave)) return;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) return;
                com.sistemasmas.quienesquien.Guia.mostrar(Juego.this, clave, getString(texto), type, objetivos);
            }
        }, demora);
    }

    // ---- Online: reacciones rápidas y revancha ----
    private static final String[] REACCIONES = {"😂", "😱", "😤", "🤔", "👏", "😎"};
    private long ultimaReaccion = 0;
    private String revanchaRival = null;
    private boolean pidiendoRevancha = false;
    private Button botonRevancha;

    private void crearReacciones() {
        final float d = getResources().getDisplayMetrics().density;
        final android.widget.LinearLayout fila = new android.widget.LinearLayout(this);
        fila.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        fila.setGravity(android.view.Gravity.CENTER_VERTICAL);
        final android.widget.LinearLayout bandeja = new android.widget.LinearLayout(this);
        bandeja.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        android.graphics.drawable.GradientDrawable fb = new android.graphics.drawable.GradientDrawable();
        fb.setColor(0xEEFFFFFF);
        fb.setCornerRadius(30 * d);
        bandeja.setBackground(fb);
        bandeja.setPadding((int) (6 * d), 0, (int) (6 * d), 0);
        bandeja.setVisibility(View.GONE);
        for (int k = 0; k < REACCIONES.length; k++) {
            final int idx = k;
            TextView e = new TextView(this);
            e.setText(REACCIONES[k]);
            e.setTextSize(26);
            e.setPadding((int) (6 * d), (int) (2 * d), (int) (6 * d), (int) (2 * d));
            e.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bandeja.setVisibility(View.GONE);
                    long ahora = System.currentTimeMillis();
                    if (ahora - ultimaReaccion < 1500) return;   // sin spam
                    ultimaReaccion = ahora;
                    OnlineSala.enviar(sala, yo, "reaccion", idx);
                    mostrarReaccion(idx, false);
                }
            });
            bandeja.addView(e);
        }
        TextView abrir = new TextView(this);
        abrir.setText("😀");
        abrir.setTextSize(24);
        abrir.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable fa = new android.graphics.drawable.GradientDrawable();
        fa.setColor(0xCC37474F);
        fa.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        abrir.setBackground(fa);
        abrir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bandeja.setVisibility(bandeja.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });
        android.widget.LinearLayout.LayoutParams lpB = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        lpB.rightMargin = (int) (6 * d);
        fila.addView(bandeja, lpB);
        fila.addView(abrir, new android.widget.LinearLayout.LayoutParams((int) (46 * d), (int) (46 * d)));
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP | android.view.Gravity.END);
        lp.topMargin = (int) (4 * d);
        lp.rightMargin = (int) (6 * d);
        addContentView(fila, lp);
    }

    /** Emoji grande que sube y se desvanece (del rival, en el centro; el tuyo, más chico a la derecha). */
    private void mostrarReaccion(int idx, boolean delRival) {
        if (idx < 0 || idx >= REACCIONES.length || isFinishing()) return;
        final float d = getResources().getDisplayMetrics().density;
        final TextView t = new TextView(this);
        t.setText(REACCIONES[idx]);
        t.setTextSize(delRival ? 72 : 40);
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                delRival ? android.view.Gravity.CENTER : (android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL));
        if (!delRival) lp.rightMargin = (int) (30 * d);
        // Encima de cualquier cartel abierto: se agrega a la ventana de arriba si hay uno
        addContentView(t, lp);
        t.setScaleX(0.3f);
        t.setScaleY(0.3f);
        t.animate().scaleX(1.2f).scaleY(1.2f).setDuration(350)
                .setInterpolator(new android.view.animation.OvershootInterpolator(3f))
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        t.animate().translationY(-120 * d).alpha(0f).setStartDelay(700).setDuration(900)
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (t.getParent() instanceof android.view.ViewGroup) {
                                            ((android.view.ViewGroup) t.getParent()).removeView(t);
                                        }
                                    }
                                }).start();
                    }
                }).start();
        if (delRival && sonidos != EstadoSonido.SOUND_OFF) soundPool.play(sonidoBtn, 1, 1, 1, 0, 1.3f);
    }

    private void ofrecerAceptarRevancha() {
        if (isFinishing()) return;
        new StyleableToast.Builder(Juego.this)
                .text(getString(R.string.revancha_rival_pide))
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                .duration(LENGTH_LONG)
                .build().show();
        if (botonRevancha != null) {
            botonRevancha.setText(getString(R.string.revancha_aceptar));
            botonRevancha.setScaleX(1.2f);
            botonRevancha.setScaleY(1.2f);
            botonRevancha.animate().scaleX(1f).scaleY(1f).setDuration(500)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start();
        }
    }

    private void pedirRevancha(final View boton) {
        if (pidiendoRevancha) return;
        pidiendoRevancha = true;
        boton.setEnabled(false);
        boton.setAlpha(0.6f);
        if (revanchaRival != null) {
            // El rival ya la pidió: me uno a su sala
            Intent i = new Intent(this, JuegoOnline.class);
            i.putExtra(JuegoOnline.EXTRA_CODIGO, revanchaRival);
            startActivity(i);
            overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
            finish();
            return;
        }
        final long tableroNuevo = getIntent().getLongExtra(EXTRA_TABLERO, -1) < 0 ? -1
                : (new java.util.Random().nextLong() & 0x7fffffffffffL);
        OnlineSala.crear(ModoFichas.AUTOMATICO, tableroNuevo, getString(R.string.online_sin_conexion), new OnlineSala.Resultado() {
            @Override
            public void ok(String codigo) {
                if (isFinishing()) return;
                OnlineSala.enviar(sala, yo, "revancha", Integer.parseInt(codigo));
                Intent i = new Intent(Juego.this, JuegoOnline.class);
                i.putExtra(JuegoOnline.EXTRA_ESPERAR, codigo);
                i.putExtra(JuegoOnline.EXTRA_TABLERO_REVANCHA, tableroNuevo);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in, R.anim.slide_out);
                finish();
            }

            @Override
            public void error(String mensaje) {
                pidiendoRevancha = false;
                boton.setEnabled(true);
                boton.setAlpha(1f);
                Toast.makeText(Juego.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---- Cuántas caras le quedan al rival (para meter presión): texto + barrita que se consume ----
    private TextView tvCarasRival;
    private android.widget.LinearLayout cajaCarasRival;
    private View barraRival;
    private int barraAncho, quedanMostradas = 24;

    private void crearContadorRival() {
        float dn = getResources().getDisplayMetrics().density;
        cajaCarasRival = new android.widget.LinearLayout(this);
        cajaCarasRival.setOrientation(android.widget.LinearLayout.VERTICAL);
        cajaCarasRival.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        cajaCarasRival.setPadding((int) (12 * dn), (int) (3 * dn), (int) (12 * dn), (int) (4 * dn));
        android.graphics.drawable.GradientDrawable fondo = new android.graphics.drawable.GradientDrawable();
        fondo.setColor(0xCC37474F);
        fondo.setCornerRadius(16 * dn);
        cajaCarasRival.setBackground(fondo);

        barraAncho = (int) (110 * dn);
        // Renglón 1: lo que te queda a vos (azul). Renglón 2: lo que le queda al rival (verde → rojo).
        tvMias = new TextView(this);
        barraMia = new View(this);
        cajaCarasRival.addView(renglonContador(tvMias, barraMia, dn));
        tvCarasRival = new TextView(this);
        barraRival = new View(this);
        android.widget.LinearLayout r2 = renglonContador(tvCarasRival, barraRival, dn);
        ((android.widget.LinearLayout.LayoutParams) r2.getLayoutParams()).topMargin = (int) (2 * dn);
        cajaCarasRival.addView(r2);

        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER);
        ((android.view.ViewGroup) findViewById(R.id.lugarContador)).addView(cajaCarasRival, lp);
        cajaCarasRival.post(new Runnable() {
            @Override
            public void run() {
                if (type != null) {
                    tvCarasRival.setTypeface(type);
                    tvMias.setTypeface(type);
                }
                actualizarCarasRival(false);
                actualizarMias(false);
            }
        });
        // Tus fichas cambian en muchos lugares (automático, asistido, clásico): se revisa seguido
        vigilarMias.run();
    }

    private TextView tvMias;
    private View barraMia;
    private int miasMostradas = 24;
    private final Runnable vigilarMias = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || tvMias == null) return;
            actualizarMias(true);
            new Handler().postDelayed(this, 400);
        }
    };

    private android.widget.LinearLayout renglonContador(TextView tv, View barra, float dn) {
        android.widget.LinearLayout r = new android.widget.LinearLayout(this);
        r.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        r.setGravity(android.view.Gravity.CENTER_VERTICAL);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setMinWidth((int) (92 * dn));
        tv.setSingleLine(true);
        r.addView(tv);
        android.widget.FrameLayout pista = new android.widget.FrameLayout(this);
        android.graphics.drawable.GradientDrawable fondoPista = new android.graphics.drawable.GradientDrawable();
        fondoPista.setColor(0x55FFFFFF);
        fondoPista.setCornerRadius(5 * dn);
        pista.setBackground(fondoPista);
        pista.addView(barra, new android.widget.FrameLayout.LayoutParams(barraAncho, (int) (8 * dn)));
        android.widget.LinearLayout.LayoutParams lpPista = new android.widget.LinearLayout.LayoutParams(barraAncho, (int) (8 * dn));
        lpPista.leftMargin = (int) (6 * dn);
        r.addView(pista, lpPista);
        r.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        return r;
    }

    private void actualizarMias(boolean animar) {
        if (tvMias == null) return;
        int quedan = 24;
        for (int i = 1; i < 25; i++) if (isBackVisible[i]) quedan--;
        if (quedan == miasMostradas && animar) return;
        tvMias.setText(getString(R.string.contador_vos, quedan));
        final int desde = miasMostradas;
        miasMostradas = quedan;
        if (!animar || desde == quedan) {
            pintarBarraEn(barraMia, quedan, 0xFF42A5F5);
            return;
        }
        android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(desde, quedan);
        va.setDuration(700);
        va.setInterpolator(new android.view.animation.DecelerateInterpolator());
        va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                pintarBarraEn(barraMia, (float) a.getAnimatedValue(), 0xFF42A5F5);
            }
        });
        va.start();
    }

    private void pintarBarraEn(View barra, float quedan, int color) {
        android.view.ViewGroup.LayoutParams lp = barra.getLayoutParams();
        lp.width = Math.max((int) (barraAncho * quedan / 24f), (int) (8 * getResources().getDisplayMetrics().density));
        barra.setLayoutParams(lp);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(5 * getResources().getDisplayMetrics().density);
        barra.setBackground(g);
    }

    // ---- Personaje del día: en vez del rival, cuántas preguntas llevás ----
    private TextView tvContadorPreguntas;

    private void crearContadorPreguntas() {
        float dn = getResources().getDisplayMetrics().density;
        tvContadorPreguntas = new TextView(this);
        tvContadorPreguntas.setTextColor(Color.WHITE);
        tvContadorPreguntas.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16);
        tvContadorPreguntas.setPadding((int) (16 * dn), (int) (6 * dn), (int) (16 * dn), (int) (8 * dn));
        android.graphics.drawable.GradientDrawable fondo = new android.graphics.drawable.GradientDrawable();
        fondo.setColor(0xCCA569BD);
        fondo.setCornerRadius(16 * dn);
        tvContadorPreguntas.setBackground(fondo);
        ((android.view.ViewGroup) findViewById(R.id.lugarContador)).addView(tvContadorPreguntas,
                new android.widget.FrameLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.Gravity.CENTER));
        tvContadorPreguntas.post(new Runnable() {
            @Override
            public void run() {
                if (type != null) tvContadorPreguntas.setTypeface(type);
                actualizarContadorPreguntas();
            }
        });
    }

    private void actualizarContadorPreguntas() {
        if (tvContadorPreguntas == null) return;
        tvContadorPreguntas.setText(getString(R.string.contador_preguntas, preguntasHechas));
        tvContadorPreguntas.setScaleX(1.2f);
        tvContadorPreguntas.setScaleY(1.2f);
        tvContadorPreguntas.animate().scaleX(1f).scaleY(1f).setDuration(350).start();
    }

    // ---- Fichas que se pueden tocar: se mueven un poquito para que se note ----
    private void marcarFichas(java.util.List<Integer> fichas) {
        dejarDeMarcar();
        int k = 0;
        for (int n : fichas) {
            if (n < 1 || n > 24) continue;
            android.view.animation.RotateAnimation r = new android.view.animation.RotateAnimation(-2.5f, 2.5f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.9f);
            r.setDuration(260);
            r.setRepeatMode(android.view.animation.Animation.REVERSE);
            r.setRepeatCount(android.view.animation.Animation.INFINITE);
            r.setStartOffset((k++ % 4) * 70L);
            imagenFrente[n].startAnimation(r);
        }
    }

    private void dejarDeMarcar() {
        for (int i = 1; i < 25; i++) {
            if (imagenFrente[i] != null) imagenFrente[i].clearAnimation();
        }
    }

    // ---- Textos de los botones de acción ----
    private CharSequence textoAdivinar(boolean cancelar) {
        String emo = cancelar ? "✖" : "🎯";
        String t = emo + "\n" + getString(cancelar ? R.string.cancelar_corto : R.string.adivinar_corto);
        android.text.SpannableString sp = new android.text.SpannableString(t);
        sp.setSpan(new android.text.style.RelativeSizeSpan(1.25f), 0, emo.length(), 0);
        return sp;
    }

    private CharSequence textoPreguntar(boolean listo) {
        String t = getString(listo ? R.string.boton_listo : R.string.boton_preguntar);
        android.text.SpannableString sp = new android.text.SpannableString(t);
        int fin = t.indexOf(' ');
        if (fin > 0) sp.setSpan(new android.text.style.RelativeSizeSpan(0.8f), 0, fin, 0);
        return sp;
    }

    /** Botones redondos del tamaño de la barra; Adivinar "late" cuando te quedan pocas caras. */
    private void ajustarBarra() {
        final View barra = findViewById(R.id.linearBotones);
        barra.post(new Runnable() {
            @Override
            public void run() {
                int lado = barra.getHeight() - barra.getPaddingTop() - (int) (2 * getResources().getDisplayMetrics().density);
                if (lado <= 0) return;
                for (int id : new int[]{R.id.btnBack, R.id.btnOpciones, R.id.btnMonedas, R.id.btnSalvavidas, R.id.btnAdivinar}) {
                    View b = findViewById(id);
                    android.view.ViewGroup.LayoutParams lp = b.getLayoutParams();
                    // Adivinar un poco más ancho para que entre la palabra
                    lp.width = id == R.id.btnAdivinar ? (int) (lado * 1.45f) : lado;
                    lp.height = lado;
                    b.setLayoutParams(lp);
                }
            }
        });
    }

    private boolean adivinarLatiendo = false;

    private void revisarBrilloAdivinar() {
        int quedan = 24 - new java.util.HashSet<>(listaDePersonajesATachar1).size();
        boolean latir = quedan <= 3 && miTurno && !adivinar;
        if (latir == adivinarLatiendo) return;
        adivinarLatiendo = latir;
        btnAdivinar.clearAnimation();
        if (latir) {
            android.view.animation.ScaleAnimation a = new android.view.animation.ScaleAnimation(1f, 1.12f, 1f, 1.12f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
                    android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f);
            a.setDuration(550);
            a.setRepeatMode(android.view.animation.Animation.REVERSE);
            a.setRepeatCount(android.view.animation.Animation.INFINITE);
            btnAdivinar.startAnimation(a);
        }
    }

    /** Verde con todas, amarillo a la mitad, rojo cuando le quedan pocas. */
    private static int colorBarra(int quedan) {
        float f = Math.max(0f, Math.min(1f, (quedan - 3) / 21f));   // 1 = 24 caras, 0 = 3 o menos
        return Color.HSVToColor(new float[]{f * 120f, 0.85f, 0.95f});
    }

    private void pintarBarra(float quedan) {
        android.view.ViewGroup.LayoutParams lp = barraRival.getLayoutParams();
        lp.width = Math.max((int) (barraAncho * quedan / 24f), (int) (8 * getResources().getDisplayMetrics().density));
        barraRival.setLayoutParams(lp);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(colorBarra(Math.round(quedan)));
        g.setCornerRadius(5 * getResources().getDisplayMetrics().density);
        barraRival.setBackground(g);
    }

    private void actualizarCarasRival(boolean animar) {
        if (tvCarasRival == null) return;
        int quedan = 24;
        for (int i = 1; i < 25; i++) if (isBackVisibleContrincante[i]) quedan--;
        boolean poco = quedan <= 5;
        String txt = getString(online ? R.string.contador_rival_online : R.string.contador_rival, quedan);
        if (poco) txt += " 🔥";
        tvCarasRival.setText(txt);
        tvCarasRival.setTextColor(poco ? 0xFFFF8A80 : Color.WHITE);
        final int desde = quedanMostradas;
        quedanMostradas = quedan;
        if (!animar || desde == quedan) {
            pintarBarra(quedan);
            return;
        }
        android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(desde, quedan);
        va.setDuration(900);
        va.setInterpolator(new android.view.animation.DecelerateInterpolator());
        va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                pintarBarra((float) a.getAnimatedValue());
            }
        });
        va.start();
        cajaCarasRival.animate().cancel();
        cajaCarasRival.setScaleX(1.25f);
        cajaCarasRival.setScaleY(1.25f);
        cajaCarasRival.animate().scaleX(1f).scaleY(1f).setDuration(450)
                .setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start();
    }

    /** Hace semitransparentes los recuadros de categorías (los botones quedan sólidos). */
    private void aclararCajas(View v) {
        if (!(v instanceof android.view.ViewGroup)) return;
        android.view.ViewGroup g = (android.view.ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View h = g.getChildAt(i);
            if (h instanceof android.widget.LinearLayout && h.getBackground() != null) {
                h.getBackground().mutate().setAlpha(170);
            }
            if (!(h instanceof Button)) aclararCajas(h);
        }
    }

    private void cerrarXVisible(Dialog d, boolean si) {
        View x = d.findViewById(R.id.cerrarX);
        if (x != null) x.animate().alpha(si ? 1f : 0.06f).setDuration(150).start();
    }

    /** Las 24 fichas: para resaltar el tablero entero. */
    private View[] tablero() {
        return new View[]{imagenFrente[1], imagenFrente[24]};
    }

    private int fichasEnCascada = 0;

    private void cambiarPersonajeElegido(final ImageView imagen, final int direccion) {
        int id = personaje1.getId() + direccion;
        if (id < 1) id = 24;
        if (id > 24) id = 1;
        personaje1 = personajeService.buscarPersonaje(id);
        nroPersonaje1 = personaje1.getId();
        if (sonidos != EstadoSonido.SOUND_OFF) {
            soundPool.play(sonidoCaras, 1, 1, 1, 0, 1);
        }
        final int res = getResources().getIdentifier("personaje" + nroPersonaje1, "drawable", getPackageName());
        resId = res; // la imagen de tu personaje que se usa en el resto de la partida
        float d = getResources().getDisplayMetrics().density;
        imagen.animate().translationX(-direccion * 40 * d).alpha(0f).setDuration(110)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        TableroPropio.poner(imagen, nroPersonaje1);
                        if (tvNombreElegido != null) tvNombreElegido.setText(personaje1.getNombre());
                        imagen.setTranslationX(direccion * 40 * getResources().getDisplayMetrics().density);
                        imagen.animate().translationX(0).alpha(1f).setDuration(150).start();
                    }
                }).start();
    }

    // Respuesta del jugador a la pregunta de la máquina
    private void responderMaquina(boolean dijoSi, boolean correcta, String pregunta, ImageView miPersonaje, View boton) {
        if (dijoSi == correcta) {
            if (sonidos != EstadoSonido.SOUND_OFF) {
                soundPool.play(sonidoBtn, 1, 1, 1, 0, 1);
            }
            dialogTableroContrincante();
            dialogPregunta.dismiss();
            return;
        }
        // Se equivocó: tiembla su personaje y el botón, y se le explica
        erroresRespuesta++;
        // Tiembla toda la ventana de la pregunta y el celular vibra cortito
        View ventana = ((android.view.ViewGroup) dialogPregunta.findViewById(android.R.id.content)).getChildAt(0);
        if (ventana != null) {
            ventana.startAnimation(AnimationUtils.loadAnimation(Juego.this, R.anim.temblor));
        } else {
            miPersonaje.startAnimation(AnimationUtils.loadAnimation(Juego.this, R.anim.temblor));
        }
        boton.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS,
                android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        if (sonidos != EstadoSonido.SOUND_OFF) {
            soundPool.play(sonidoError, 0.9f, 0.9f, 1, 0, 1f);
        }
        String detalle = pregunta == null ? "" : pregunta.replace("¿", "").replace("?", "").trim();
        String msg = getString(correcta ? R.string.fijate_si : R.string.fijate_no);
        if (!detalle.isEmpty()) {
            msg = msg + "\n(" + detalle + ")";
        }
        new StyleableToast.Builder(Juego.this)
                .text(msg)
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                .build().show();
    }

    private void avisarLogro(Logros.Logro l) {
        new StyleableToast.Builder(Juego.this)
                .text(getString(R.string.logro_nuevo, getString(l.titulo), l.premio))
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(0xFF8E44AD)
                .duration(LENGTH_LONG)
                .build().show();
    }

    // ===== MODO ONLINE =====
    private int preguntaRivalId = 0;

    private void avisoOnline(String texto) {
        new StyleableToast.Builder(Juego.this)
                .text(texto)
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(ContextCompat.getColor(Juego.this, R.color.turquesa))
                .duration(LENGTH_LONG)
                .build().show();
    }

    // Elegiste tu personaje: se avisa al rival y se espera el suyo
    private void aceptarPersonajeOnline() {
        ocultarBotones();
        OnlineSala.ponerPersonaje(sala, yo, nroPersonaje1);
        avisoOnline(getString(R.string.online_esperando_personaje));
        final int otro = yo == 1 ? 2 : 1;
        escuchaPersonajeRival = OnlineSala.esperarNumero(sala, "p" + otro, new OnlineSala.Numero() {
            @Override
            public void llego(int valor) {
                if (rivalListo || valor < 1 || valor > 24) return;
                rivalListo = true;
                OnlineSala.sala(sala).child("p" + otro).removeEventListener(escuchaPersonajeRival);
                personajeContrincante = personajeService.buscarPersonaje(valor);
                nroPersonajeContrincante = valor;
                escucharEventos();
                if (yo == 1) {
                    mostrarBotonPreguntar();
                    avisoOnline(getString(R.string.online_empezas_vos));
                } else {
                    avisoOnline(getString(R.string.online_empieza_rival));
                }
            }
        });
    }

    // Terminaste tu turno (preguntaste y bajaste fichas): le llega tu pregunta al rival
    private void terminarTurnoOnline() {
        if (finOnline) return;
        if (!preguntaEnviada) OnlineSala.enviar(sala, yo, "pregunta", preguntaSeleccionada);
        preguntaEnviada = false;
        procesandoMiTurno = false;
        setMiTurno(false);
        if (preguntaRivalPendiente > 0) {
            // El rival ya preguntó mientras bajabas tus fichas: se responde y sigue tu turno
            preguntaRivalId = preguntaRivalPendiente;
            preguntaRivalPendiente = 0;
            dialogPreguntaContrincante();
        } else {
            avisoOnline(getString(R.string.online_turno_rival));
        }
    }

    private boolean preguntaEnviada = false, procesandoMiTurno = false;
    private int preguntaRivalPendiente = 0;

    private void escucharEventos() {
        escuchaEventos = new com.google.firebase.database.ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull com.google.firebase.database.DataSnapshot e, String anterior) {
                Object de = e.child("de").getValue();
                Object tipo = e.child("tipo").getValue();
                Object valor = e.child("valor").getValue();
                if (!(de instanceof Long) || ((Long) de).intValue() == yo || isFinishing()) return;
                int v = valor instanceof Long ? ((Long) valor).intValue() : 0;
                if ("pregunta".equals(tipo)) {
                    // Te pregunta el rival: se responde sola y enseguida es tu turno.
                    // Si todavía estás bajando las fichas de tu pregunta, se atiende al terminar.
                    if (procesandoMiTurno) {
                        preguntaRivalPendiente = v;
                    } else {
                        preguntaRivalId = v;
                        dialogPreguntaContrincante();
                    }
                } else if ("adivina".equals(tipo)) {
                    if (finOnline) return;
                    finOnline = true;
                    if (v == nroPersonaje1) {
                        avisoOnline(getString(R.string.online_rival_adivino));
                        resultado = 2;
                    } else {
                        avisoOnline(getString(R.string.online_rival_fallo));
                        motivoVictoria = R.string.gano_rival_fallo;
                        resultado = 0;
                    }
                    resultado();
                } else if ("reaccion".equals(tipo)) {
                    mostrarReaccion(v, true);
                } else if ("revancha".equals(tipo)) {
                    revanchaRival = String.format(java.util.Locale.ROOT, "%04d", v);
                    ofrecerAceptarRevancha();
                } else if ("abandono".equals(tipo)) {
                    if (finOnline) return;
                    finOnline = true;
                    avisoOnline(getString(R.string.online_rival_abandono));
                    motivoVictoria = R.string.gano_rival_abandono;
                    resultado = 0;
                    resultado();
                }
            }

            @Override
            public void onChildChanged(@NonNull com.google.firebase.database.DataSnapshot s, String p) { }

            @Override
            public void onChildRemoved(@NonNull com.google.firebase.database.DataSnapshot s) { }

            @Override
            public void onChildMoved(@NonNull com.google.firebase.database.DataSnapshot s, String p) { }

            @Override
            public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) { }
        };
        OnlineSala.sala(sala).child("eventos").addChildEventListener(escuchaEventos);
    }

    @Override
    protected void onDestroy() {
        if (online && sala != null) {
            if (escuchaEventos != null) OnlineSala.sala(sala).child("eventos").removeEventListener(escuchaEventos);
            if (escuchaPersonajeRival != null) {
                OnlineSala.sala(sala).child("p" + (yo == 1 ? 2 : 1)).removeEventListener(escuchaPersonajeRival);
            }
        }
        TableroPropio.setForzarOriginal(false);
        super.onDestroy();
    }

    // ===== SALVAVIDAS =====
    // Personajes que se pueden bajar: levantados, sin bajar pendiente y que no son el del rival
    private List<Integer> candidatosSalvavidas() {
        List<Integer> c = new ArrayList<Integer>();
        for (int i = 1; i < 25; i++) {
            if (!isBackVisible[i] && i != nroPersonajeContrincante && !listaDePersonajesATachar1.contains(i)) {
                c.add(i);
            }
        }
        return c;
    }

    private void avisoNaranja(String texto) {
        new StyleableToast.Builder(Juego.this)
                .text(texto)
                .typeface(type)
                .textColor(Color.WHITE)
                .backgroundColor(ContextCompat.getColor(Juego.this, R.color.naranja))
                .icon(R.drawable.salvavidas_icono)
                .build().show();
    }

    public void dialogSalvavidas() {
        // Solo en tu turno (no mientras elegís a quién adivinar ni en el turno de la máquina)
        if (adivinar || btnPreguntar.getVisibility() != View.VISIBLE || esperandoListo) {
            avisoNaranja(getString(R.string.salvavidas_no_ahora));
            return;
        }
        if (candidatosSalvavidas().isEmpty()) {
            avisoNaranja(getString(R.string.salvavidas_no_hace_falta));
            return;
        }
        final Dialog d = new Dialog(Juego.this, R.style.PauseDialog2);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        d.setCancelable(true);
        d.setContentView(R.layout.dialog_salvavidas);
        Display dm = getWindowManager().getDefaultDisplay();
        d.getWindow().setLayout(dm.getWidth(), dm.getHeight());

        TextView titulo = (TextView) d.findViewById(R.id.tvTituloSalvavidas);
        TextView texto = (TextView) d.findViewById(R.id.tvTextoSalvavidas);
        TextView saldo = (TextView) d.findViewById(R.id.tvSaldoSalvavidas);
        Button no = (Button) d.findViewById(R.id.btnNoSalvavidas);
        Button si = (Button) d.findViewById(R.id.btnSiSalvavidas);
        for (TextView t : new TextView[]{titulo, texto, saldo, no, si}) t.setTypeface(type);
        texto.setText(getString(R.string.salvavidas_texto, Monedas.COSTO_SALVAVIDAS));
        final int tengo = Monedas.saldo(this);
        saldo.setText(getString(R.string.monedas_saldo, tengo));
        if (tengo < Monedas.COSTO_SALVAVIDAS) {
            si.setEnabled(false);
            si.setAlpha(0.5f);
            si.setText(getString(R.string.salvavidas_faltan, Monedas.COSTO_SALVAVIDAS - tengo));
        }
        no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        si.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
                if (Monedas.gastar(Juego.this, Monedas.COSTO_SALVAVIDAS)) {
                    usarSalvavidas();
                }
            }
        });
        d.show();
    }

    private void usarSalvavidas() {
        List<Integer> c = candidatosSalvavidas();
        java.util.Collections.shuffle(c);
        int cuantos = Math.min(3, c.size());
        for (int k = 0; k < cuantos; k++) {
            final int n = c.get(k);
            PersonajesFiltrados r = personajeService.tacharPersonajeValidoAlResolverMal(n);
            if (r != null) personajesFiltrados1 = r;
            if (!listaDePersonajesATachar1.contains(n)) listaDePersonajesATachar1.add(n);
            listaDePersonajesValidos1.remove(Integer.valueOf(n));
            if (!carasClickeadas1.contains(n)) carasClickeadas1.add(n);
            isBackVisible[n] = true;
            new Handler().postDelayed(new Runnable() {
                public void run() {
                    setRightOut[n].setTarget(imagenFrente[n]);
                    setLeftIn[n].setTarget(imagenAtras[n]);
                    setRightOut[n].start();
                    setLeftIn[n].start();
                    if (sonidos != EstadoSonido.SOUND_OFF) {
                        soundPool.play(sonidoCaras, 1, 1, 1, 0, 1);
                    }
                }
            }, 350L * k);
        }
        historial.agregarSalvavidas(cuantos);
        usoSalvavidas = true;
        Logros.Logro l = Logros.desbloquear(this, "salvavidas");
        if (l != null) avisarLogro(l);
        avisoNaranja(getString(R.string.salvavidas_usado, cuantos, Monedas.saldo(this)));
    }

    // ===== CAMBIO DE MODO DE FICHAS EN MEDIO DE LA PARTIDA =====

    /** Primera vez que hay que bajar fichas: cartel para elegir el modo. */
    private void ofrecerModoFichas() {
        final int[] modos = {ModoFichas.AUTOMATICO, ModoFichas.MANUAL, ModoFichas.CLASICO};
        com.sistemasmas.quienesquien.Guia.elegir(this, "modo_fichas", getString(R.string.guia_modo_titulo),
                getString(R.string.guia_modo_nota), type,
                new String[]{getString(R.string.guia_modo_auto), getString(R.string.guia_modo_asistido),
                        getString(R.string.guia_modo_clasico)},
                new int[]{R.drawable.button_states_verde, R.drawable.button_states_turquesa, R.drawable.button_states_rosa},
                new com.sistemasmas.quienesquien.Guia.AlElegir() {
                    @Override
                    public void elegido(int i) {
                        int m = modos[i];
                        ModoFichas.set(Juego.this, m);
                        cambiarModoFichas(m);
                        if (m == ModoFichas.CLASICO && !com.sistemasmas.quienesquien.Guia.visto(Juego.this, "bajar")) {
                            com.sistemasmas.quienesquien.Guia.marcar(Juego.this, "clasico_listo");
                        }
                        consejo("bajar", m == ModoFichas.CLASICO ? R.string.tip_bajar_clasico
                                : m == ModoFichas.AUTOMATICO ? R.string.tip_bajar_auto
                                : R.string.tip_bajar_asistido, 400, tablero());
                    }
                }, tablero());
    }

    /** ¿Estoy en medio de bajar fichas en modo asistido (quedan fichas por tocar)? */
    private boolean quedanFichasPorBajar() {
        for (int x : listaDePersonajesATachar1) if (x >= 1 && x <= 24 && !isBackVisible[x]) return true;
        return false;
    }

    private void voltear(final int n, final boolean abajo, long demora) {
        if (n < 1 || n > 24) return;
        isBackVisible[n] = abajo;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) return;
                setRightOut[n].setTarget(abajo ? imagenFrente[n] : imagenAtras[n]);
                setLeftIn[n].setTarget(abajo ? imagenAtras[n] : imagenFrente[n]);
                setRightOut[n].start();
                setLeftIn[n].start();
                if (sonidos != EstadoSonido.SOUND_OFF) {
                    soundPool.play(sonidoCaras, 0.8f, 0.8f, 1, 0, 0.9f + (float) Math.random() * 0.25f);
                }
            }
        }, demora);
    }

    /** Aplica el modo nuevo enseguida, también si estás a mitad de bajar fichas. */
    private void cambiarModoFichas(int nuevo) {
        if (online || nuevo == modoFichas || nuevo < 0 || nuevo > 2) return;
        int viejo = modoFichas;
        boolean bajandoAsistido = viejo == ModoFichas.MANUAL && quedanFichasPorBajar();
        boolean bajandoClasico = viejo == ModoFichas.CLASICO && esperandoListo;
        modoFichas = nuevo;
        giroAutomatico = nuevo == ModoFichas.AUTOMATICO;
        if (!adivinar) dejarDeMarcar();

        if (nuevo == ModoFichas.CLASICO) {
            // Todo el tablero se puede tocar; si estabas bajando, termina con "¡LISTO!"
            habilitarFichasClasico();
            if (bajandoAsistido) programarTurnoMaquinaClasico();
            return;
        }

        if (viejo == ModoFichas.CLASICO) {
            // El tablero queda como corresponde según las respuestas (levanto las bajadas de más)
            int d = 0;
            for (int i = 1; i < 25; i++) {
                imagenAtras[i].setEnabled(false);
                imagenFrente[i].setEnabled(false);
                if (isBackVisible[i] && !listaDePersonajesATachar1.contains(i)) voltear(i, false, 90L * d++);
            }
            carasClickeadas1.clear();
            for (int x : listaDePersonajesATachar1) if (isBackVisible[x]) carasClickeadas1.add(x);
            if (bajandoClasico) {
                esperandoListo = false;
                btnPreguntar.setText(textoPreguntar(false));
                btnPreguntar.setBackgroundResource(R.drawable.button_states_rosa);
            } else {
                // Fuera de la bajada: las que faltaban se bajan ya, para no trabar la próxima
                for (int x : listaDePersonajesATachar1) {
                    if (!isBackVisible[x]) {
                        voltear(x, true, 90L * d++);
                        carasClickeadas1.add(x);
                    }
                }
                return;
            }
        }

        if (!bajandoAsistido && !(viejo == ModoFichas.CLASICO)) return;

        // Seguir la bajada en el modo nuevo
        if (nuevo == ModoFichas.AUTOMATICO) {
            int d = 0;
            for (int x : new java.util.ArrayList<>(listaDePersonajesATachar1)) {
                if (x < 1 || x > 24 || isBackVisible[x]) continue;
                imagenAtras[x].setEnabled(false);
                voltear(x, true, 150L + 90L * d++);
                carasClickeadas1.add(x);
            }
            compararPersonajesAtacharYdadosVuelta();
        } else {
            java.util.List<Integer> porBajar = new java.util.ArrayList<>();
            for (int x : listaDePersonajesATachar1) {
                if (x >= 1 && x <= 24 && !isBackVisible[x]) {
                    imagenAtras[x].setEnabled(true);
                    porBajar.add(x);
                }
            }
            if (porBajar.isEmpty()) compararPersonajesAtacharYdadosVuelta();
            else marcarFichas(porBajar);
        }
    }

    // ===== MODO CLASICO =====
    private boolean clasico() {
        return modoFichas == ModoFichas.CLASICO;
    }

    private boolean avisoClasicoMostrado = false;

    // Todas las fichas se pueden tocar (para bajarlas o levantarlas)
    private void habilitarFichasClasico() {
        for (int i = 1; i < 25; i++) {
            imagenAtras[i].setEnabled(true);
            imagenFrente[i].setEnabled(true);
        }
    }

    // Baja la ficha si está levantada, o la levanta si estaba bajada
    private void voltearFichaClasico(int n) {
        if (n < 1 || n > 24) return;
        if (setRightOut[n].isRunning() || setLeftIn[n].isRunning()) return;
        if (!isBackVisible[n]) {
            setRightOut[n].setTarget(imagenFrente[n]);
            setLeftIn[n].setTarget(imagenAtras[n]);
            isBackVisible[n] = true;
        } else {
            setRightOut[n].setTarget(imagenAtras[n]);
            setLeftIn[n].setTarget(imagenFrente[n]);
            isBackVisible[n] = false;
        }
        setRightOut[n].start();
        setLeftIn[n].start();
        if (sonidos != EstadoSonido.SOUND_OFF) {
            soundPool.play(sonidoCaras, 1, 1, 1, 0, 1);
        }
    }

    // Después de tu respuesta bajás las fichas tranquilo; la máquina juega cuando tocás "¡LISTO!"
    private boolean esperandoListo = false;

    private void programarTurnoMaquinaClasico() {
        esperandoListo = true;
        btnPreguntar.setText(textoPreguntar(true));
        btnPreguntar.setBackgroundResource(R.drawable.button_states_verde);
        btnPreguntar.setVisibility(View.VISIBLE);
        btnAdivinar.setVisibility(View.VISIBLE);
        setMiTurno(false);
        if (!avisoClasicoMostrado) {
            avisoClasicoMostrado = true;
            // Una sola vez (si ya se vio el cartel de "bajar" del clásico, no hace falta)
            consejo("clasico_listo", R.string.clasico_primera, 1200, btnPreguntar);
        }
    }

    private void terminarFichasClasico() {
        esperandoListo = false;
        btnPreguntar.setText(textoPreguntar(false));
        btnPreguntar.setBackgroundResource(R.drawable.button_states_rosa);
        // Durante el turno de la máquina no se puede preguntar ni adivinar
        setMiTurno(false);
        new Handler().postDelayed(new Runnable() {
            public void run() {
                if (!isFinishing() && resultado != 2) {
                    adivinarOPreguntarContrincante();
                }
            }
        }, 600);
    }

    // Marcador de la serie arriba del tablero: "Vos 1 – 0 Máquina" y número de partida
    private void mostrarMarcadorSerie() {
        if (serie == null || !serie.esSerie()) return;
        float d = getResources().getDisplayMetrics().density;
        TextView tv = new TextView(this);
        tv.setText(getString(R.string.serie_marcador, serie.jugador, serie.maquina)
                + "   ·   " + getString(R.string.serie_partida, serie.numeroPartida(), serie.total));
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
        if (type != null) tv.setTypeface(type);
        tv.setPadding((int) (16 * d), (int) (3 * d), (int) (16 * d), (int) (4 * d));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xCC9B59B6);
        bg.setCornerRadius(20 * d);
        tv.setBackground(bg);
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
        lp.topMargin = (int) (2 * d);
        ((android.view.ViewGroup) findViewById(android.R.id.content)).addView(tv, lp);
        tv.setTranslationY(-60 * d);
        tv.animate().translationY(0).setStartDelay(600).setDuration(500)
                .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
        // Para no tapar las caras de arriba, se va solo a los 5 segundos
        final TextView marcador = tv;
        tv.postDelayed(new Runnable() {
            @Override
            public void run() {
                marcador.animate().alpha(0f).translationY(-60 * getResources().getDisplayMetrics().density)
                        .setDuration(500).start();
            }
        }, 5000);
    }

    // Vuelve el turno al jugador: botones visibles y "Adivinar" en su estado normal.
    public void turnoJugador(){
        if (resultado == 2 || isFinishing()) return;
        if (24 - listaDePersonajesATachar1.size() <= 6) consejo("adivinar", R.string.tip_adivinar, 400, btnAdivinar);
        dejarDeMarcar();
        if (adivinar) {
            // Salir del modo "elegí a quién adivinar" si había quedado activo
            for (int n = 1; n < 25; n++) {
                imagenAtras[n].setEnabled(false);
                imagenFrente[n].setEnabled(false);
            }
        }
        adivinar = false;
        btnAdivinar.setText(textoAdivinar(false));
        if (clasico()) {
            habilitarFichasClasico();
        }
        if (btnPreguntar.getVisibility() != View.VISIBLE || btnAdivinar.getVisibility() != View.VISIBLE) {
            mostrarBotones();
        }
        setMiTurno(true);
    }

    public void mostrarBotonPreguntar(){
        if (diario) consejo("d_preguntar", R.string.tip_preguntar_diario, 600, btnPreguntar);
        else consejo("preguntar", R.string.tip_preguntar, 600, btnPreguntar);
        mostrarBotones();
        setMiTurno(true);
    }

    // ===== BLOQUEO DE BOTONES SEGÚN DE QUIÉN ES EL TURNO =====
    private boolean miTurno = false;

    private void setMiTurno(boolean t) {
        miTurno = t;
        actualizarBloqueo();
    }

    private void actualizarBloqueo() {
        boolean preguntarOk = esperandoListo || (miTurno && !adivinar);
        boolean adivinarOk = adivinar || miTurno;
        boolean salvavidasOk = miTurno && !adivinar;
        bloquear(btnPreguntar, preguntarOk);
        bloquear(btnAdivinar, adivinarOk);
        bloquear(findViewById(R.id.btnSalvavidas), salvavidasOk);
        revisarBrilloAdivinar();
    }

    private void bloquear(View b, boolean habilitado) {
        if (b == null) return;
        b.setEnabled(habilitado);
        b.animate().alpha(habilitado ? 1f : 0.4f).setDuration(200).start();
    }

    public void ocultarBotones(){
        btnPreguntar.setVisibility(View.INVISIBLE);
        btnAdivinar.setVisibility(View.INVISIBLE);
        btnOpciones.setVisibility(View.INVISIBLE);
        btnBack.setVisibility(View.INVISIBLE);
        btnMonedas.setVisibility(View.INVISIBLE);
        findViewById(R.id.btnSalvavidas).setVisibility(View.INVISIBLE);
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

