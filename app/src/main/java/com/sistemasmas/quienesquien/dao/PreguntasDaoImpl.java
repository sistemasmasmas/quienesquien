package com.sistemasmas.quienesquien.dao;

import android.content.res.Resources;

import com.sistemasmas.quienesquien.QuienEsQuienApp;
import com.sistemasmas.quienesquien.R;
import com.sistemasmas.quienesquien.bo.Caracteristicas;
import com.sistemasmas.quienesquien.bo.Preguntas;
import com.sistemasmas.quienesquien.bo.Preguntas;

import java.util.ArrayList;
import java.util.List;


public class PreguntasDaoImpl implements PreguntasDao{

    public List<Preguntas> cargarPreguntas(){
        List<Preguntas> listaPreguntas = new ArrayList<Preguntas>();
        Preguntas estaSonriendo = new Preguntas(1, QuienEsQuienApp.getContext().getString(R.string.pregunta1), false);
        Preguntas estaSerio = new Preguntas(2, QuienEsQuienApp.getContext().getString(R.string.pregunta2), false);
        Preguntas esHombre = new Preguntas(3, QuienEsQuienApp.getContext().getString(R.string.pregunta3), false);
        Preguntas esMujer = new Preguntas(4, QuienEsQuienApp.getContext().getString(R.string.pregunta4), false);
        Preguntas tienePielClara = new Preguntas(5, QuienEsQuienApp.getContext().getString(R.string.pregunta5), false);
        Preguntas tienePielOscura = new Preguntas(6, QuienEsQuienApp.getContext().getString(R.string.pregunta6), false);
        Preguntas llevaGafas = new Preguntas(7, QuienEsQuienApp.getContext().getString(R.string.pregunta7), false);
        Preguntas llevaSombrero = new Preguntas(8, QuienEsQuienApp.getContext().getString(R.string.pregunta8), false);
        Preguntas tieneOjosAbiertos = new Preguntas(9, QuienEsQuienApp.getContext().getString(R.string.pregunta9), false);
        Preguntas tieneOjosCerrados = new Preguntas(10, QuienEsQuienApp.getContext().getString(R.string.pregunta10), false);
        Preguntas tienePeloNegro = new Preguntas(11, QuienEsQuienApp.getContext().getString(R.string.pregunta11), false);
        Preguntas tienePeloMarron = new Preguntas(12, QuienEsQuienApp.getContext().getString(R.string.pregunta12), false);
        Preguntas tienePeloAmarillo = new Preguntas(13,QuienEsQuienApp.getContext().getString(R.string.pregunta13), false);
        Preguntas tienePeloGris = new Preguntas(14, QuienEsQuienApp.getContext().getString(R.string.pregunta14), false);
        Preguntas llevaPeloCorto = new Preguntas(15, QuienEsQuienApp.getContext().getString(R.string.pregunta15), false);
        Preguntas llevaPeloLargo = new Preguntas(16, QuienEsQuienApp.getContext().getString(R.string.pregunta16), false);
        Preguntas tieneRulos = new Preguntas(17, QuienEsQuienApp.getContext().getString(R.string.pregunta17), false);
        Preguntas esCalvo = new Preguntas(18, QuienEsQuienApp.getContext().getString(R.string.pregunta18), false);
        Preguntas tieneBocaPequenia = new Preguntas(19, QuienEsQuienApp.getContext().getString(R.string.pregunta19), false);
        Preguntas tieneBocaGrande = new Preguntas(20, QuienEsQuienApp.getContext().getString(R.string.pregunta20), false);
        Preguntas llevaBarba = new Preguntas(21, QuienEsQuienApp.getContext().getString(R.string.pregunta21), false);
        Preguntas llevaBigote = new Preguntas(22, QuienEsQuienApp.getContext().getString(R.string.pregunta22), false);
        Preguntas tieneNarizAncha = new Preguntas(23, QuienEsQuienApp.getContext().getString(R.string.pregunta23), false);
        Preguntas tieneNarizLarga = new Preguntas(24, QuienEsQuienApp.getContext().getString(R.string.pregunta24), false);
        Preguntas tieneLabiosRojos = new Preguntas(25, QuienEsQuienApp.getContext().getString(R.string.pregunta25), false);
        Preguntas seVenLosDientes = new Preguntas(26, QuienEsQuienApp.getContext().getString(R.string.pregunta26), false);
        Preguntas tieneAritos = new Preguntas(27, QuienEsQuienApp.getContext().getString(R.string.pregunta27), false);


        listaPreguntas.add(estaSonriendo);
        listaPreguntas.add(estaSerio);
        listaPreguntas.add(esHombre);
        listaPreguntas.add(esMujer);
        listaPreguntas.add(tienePielClara);
        listaPreguntas.add(tienePielOscura);
        listaPreguntas.add(llevaGafas);
        listaPreguntas.add(llevaSombrero);
        listaPreguntas.add(tieneOjosAbiertos);
        listaPreguntas.add(tieneOjosCerrados);
        listaPreguntas.add(tienePeloNegro);
        listaPreguntas.add(tienePeloMarron);
        listaPreguntas.add(tienePeloAmarillo);
        listaPreguntas.add(tienePeloGris);
        listaPreguntas.add(llevaPeloCorto);
        listaPreguntas.add(llevaPeloLargo);
        listaPreguntas.add(tieneRulos);
        listaPreguntas.add(esCalvo);
        listaPreguntas.add(tieneBocaPequenia);
        listaPreguntas.add(tieneBocaGrande);
        listaPreguntas.add(llevaBarba);
        listaPreguntas.add(llevaBigote);
        listaPreguntas.add(tieneNarizAncha);
        listaPreguntas.add(tieneNarizLarga);
        listaPreguntas.add(tieneLabiosRojos);
        listaPreguntas.add(seVenLosDientes);
        listaPreguntas.add(tieneAritos);
        listaPreguntas.add(new Preguntas(28, QuienEsQuienApp.getContext().getString(R.string.pregunta28), false));

        return listaPreguntas;
    }

}
