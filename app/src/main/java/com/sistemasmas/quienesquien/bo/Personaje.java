package com.sistemasmas.quienesquien.bo;

import com.sistemasmas.quienesquien.bo.Caracteristicas;

public class Personaje {

    private int id;
    private String nombre;
    private Caracteristicas caracteristicas;

    public Personaje() {
    }

    public Personaje(int id, String nombre, Caracteristicas caracteristicas) {
        this.id = id;
        this.nombre = nombre;
        this.caracteristicas = caracteristicas;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Caracteristicas getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(Caracteristicas caracteristicas) {
        this.caracteristicas = caracteristicas;
    }



}
