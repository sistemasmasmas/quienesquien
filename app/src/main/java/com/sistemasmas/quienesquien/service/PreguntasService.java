package com.sistemasmas.quienesquien.service;

import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;
import com.sistemasmas.quienesquien.dto.PersonajesFiltrados;

import java.util.List;

public interface PreguntasService {

    List<Preguntas> cargarPreguntas();

}
