package com.sistemasmas.quienesquien.dao;

import com.sistemasmas.quienesquien.bo.Personaje;

import java.util.List;

public interface PersonajeDao {

    List<Personaje> cargarPersonajesTableroUno();

    List<Personaje> cargarPersonajesTableroDos();
}
