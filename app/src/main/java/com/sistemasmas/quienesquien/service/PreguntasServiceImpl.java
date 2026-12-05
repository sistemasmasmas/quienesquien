package com.sistemasmas.quienesquien.service;

import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;
import com.sistemasmas.quienesquien.dao.PersonajeDao;
import com.sistemasmas.quienesquien.dao.PersonajeDaoImpl;
import com.sistemasmas.quienesquien.dao.PreguntasDao;
import com.sistemasmas.quienesquien.dao.PreguntasDaoImpl;
import com.sistemasmas.quienesquien.dto.PersonajesFiltrados;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PreguntasServiceImpl implements PreguntasService{

    private PreguntasDao preguntasDao= new PreguntasDaoImpl();

    public List<Preguntas> cargarPreguntas(){
        return preguntasDao.cargarPreguntas();
    }

}
