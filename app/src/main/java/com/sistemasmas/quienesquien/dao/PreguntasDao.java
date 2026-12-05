package com.sistemasmas.quienesquien.dao;

import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;

import java.util.List;

public interface PreguntasDao {

    List<Preguntas> cargarPreguntas();

}
