package com.sistemasmas.quienesquien.dto;

import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;

import java.util.List;

public class PersonajesFiltrados {

    private List<Personaje> listaPersonajesValidos;
    private List<Personaje> listaPersonajesTachados;
    private List<Preguntas> listaPreguntasNoRealizadas;
    private boolean ok;

    public PersonajesFiltrados() {
    }

    public PersonajesFiltrados(List<Personaje> listaPersonajesValidos, List<Personaje> listaPersonajesTachados, List<Preguntas> listaPreguntasNoRealizadas, boolean ok) {
        this.listaPersonajesValidos = listaPersonajesValidos;
        this.listaPersonajesTachados = listaPersonajesTachados;
        this.listaPreguntasNoRealizadas = listaPreguntasNoRealizadas;
        this.ok = ok;
    }

    public List<Personaje> getListaPersonajesValidos() {
        return listaPersonajesValidos;
    }

    public void setListaPersonajesValidos(List<Personaje> listaPersonajesValidos) {
        this.listaPersonajesValidos = listaPersonajesValidos;
    }

    public List<Personaje> getListaPersonajesTachados() {
        return listaPersonajesTachados;
    }

    public void setListaPersonajesTachados(List<Personaje> listaPersonajesTachados) {
        this.listaPersonajesTachados = listaPersonajesTachados;
    }

    public List<Preguntas> getListaPreguntasNoRealizadas() {
        return listaPreguntasNoRealizadas;
    }

    public void setListaPreguntasNoRealizadas(List<Preguntas> listaPreguntasNoRealizadas) {
        this.listaPreguntasNoRealizadas = listaPreguntasNoRealizadas;
    }

    public boolean isOk() {
        return ok;
    }

    public void setOk(boolean ok) {
        this.ok = ok;
    }
}
