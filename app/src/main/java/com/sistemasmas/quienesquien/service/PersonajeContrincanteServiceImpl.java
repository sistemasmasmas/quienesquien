package com.sistemasmas.quienesquien.service;

import com.sistemasmas.quienesquien.bo.Preguntas;
import com.sistemasmas.quienesquien.dao.PersonajeDao;
import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.dao.PersonajeDaoImpl;
import com.sistemasmas.quienesquien.dao.PreguntasDao;
import com.sistemasmas.quienesquien.dao.PreguntasDaoImpl;
import com.sistemasmas.quienesquien.dto.PersonajesFiltrados;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PersonajeContrincanteServiceImpl implements PersonajeContrincanteService {

    private PersonajeDao personajeDaos = new PersonajeDaoImpl();
    private PreguntasDao preguntasDao = new PreguntasDaoImpl();

    List<Personaje> listaPersonajesValidos = null;
    List<Personaje> listaPersonajes = null;
    List<Personaje> listaPersonajesTachados = new ArrayList<Personaje>();
    List<Preguntas> listaPreguntasNoRealizadas = preguntasDao.cargarPreguntas();
    List<Preguntas> listaTemporalDePreguntasAMostrar = new ArrayList<Preguntas>();
    List<Preguntas> listaPreguntas = listaPreguntasNoRealizadas.size() > 0 ? listaPreguntasNoRealizadas : preguntasDao.cargarPreguntas();
    int cantidadPreguntasRealizadas = 0;


    public void cargarPersonajesTablero(int tablero){
        if(tablero == 1){
            listaPersonajesValidos = personajeDaos.cargarPersonajesTableroUno();
            listaPersonajes = personajeDaos.cargarPersonajesTableroUno();
        }else if(tablero == 2){
            listaPersonajesValidos = personajeDaos.cargarPersonajesTableroDos();
            listaPersonajes = personajeDaos.cargarPersonajesTableroDos();
        }
    }

    public List<Personaje> cargarPersonajes(){
        return listaPersonajes;
    }

    public Personaje buscarPersonaje(int id){
        Personaje p = new Personaje();
        for(Personaje personaje : listaPersonajes){
            if(personaje.getId() == id){
                p = personaje;
            }
        }
        return p;
    }

    public PersonajesFiltrados tacharPersonajeValidoAlResolverMal(int id){
        boolean ok = false;
        for(int i=0;i<listaPersonajesValidos.size();i++){
            if(listaPersonajesValidos.get(i).getId() == id){
                ok = true;
                listaPersonajesTachados.add(listaPersonajesValidos.get(i));
            }
        }
        listaPersonajesValidos.removeAll(listaPersonajesTachados);
        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public Personaje personajeRandomAAdivinar(){
        Personaje personajeRandomAAdivinarC = listaPersonajesValidos.get(new Random().nextInt(listaPersonajesValidos.size()));
        return personajeRandomAAdivinarC;
    }

    public Personaje personajeRandom() {
        List<Personaje> listaDePersonajes = listaPersonajes;
        Personaje personajeRandom = listaDePersonajes.get(new Random().nextInt(listaDePersonajes.size()));
        preguntaRandom(personajeRandom);
        return personajeRandom;
    }


    public Preguntas preguntaRandom(Personaje personajeRandom) {
        if (listaPreguntas == null || listaPreguntas.isEmpty()) return null;
        Preguntas preguntaRandom = listaPreguntas.get(new Random().nextInt(listaPreguntas.size()));
        return preguntaRandom;
    }

    PersonajesFiltrados personajesFiltrados = new PersonajesFiltrados();

    public PersonajesFiltrados realizarPregunta(Personaje personajeRandom, Preguntas preguntaRandom) {
        if (preguntaRandom.getId() == 1) {
            personajesFiltrados = buscarPersonajePorEstaSonriendo(personajeRandom.getCaracteristicas().isEstaSonriendo());
        } else if (preguntaRandom.getId() == 2) {
            personajesFiltrados = buscarPersonajePorEstaSerio(personajeRandom.getCaracteristicas().isEstaSerio());
        } else if (preguntaRandom.getId() == 3) {
            personajesFiltrados = buscarPersonajePorEsHombre(personajeRandom.getCaracteristicas().isEsHombre());
        } else if (preguntaRandom.getId() == 4) {
            personajesFiltrados = buscarPersonajePorEsMujer(personajeRandom.getCaracteristicas().isEsMujer());
        } else if (preguntaRandom.getId() == 5) {
            personajesFiltrados = buscarPersonajePorTienePielClara(personajeRandom.getCaracteristicas().isTienePielClara());
        } else if (preguntaRandom.getId() == 6) {
            personajesFiltrados = buscarPersonajePorTienePielOscura(personajeRandom.getCaracteristicas().isTienePielOscura());
        } else if (preguntaRandom.getId() == 7) {
            personajesFiltrados = buscarPersonajePorLlevaGafas(personajeRandom.getCaracteristicas().isLlevaGafas());
        } else if (preguntaRandom.getId() == 8) {
            personajesFiltrados = buscarPersonajePorLlevaSombrero(personajeRandom.getCaracteristicas().isLlevaSombrero());
        } else if (preguntaRandom.getId() == 9) {
            personajesFiltrados = buscarPersonajePorTieneOjosAbiertos(personajeRandom.getCaracteristicas().isTieneOjosAbiertos());
        } else if (preguntaRandom.getId() == 10) {
            personajesFiltrados = buscarPersonajePorTieneOjosCerrados(personajeRandom.getCaracteristicas().isTieneOjosCerrados());
        } else if (preguntaRandom.getId() == 11) {
            personajesFiltrados = buscarPersonajePorTienePeloNegro(personajeRandom.getCaracteristicas().isTienePeloNegro());
        } else if (preguntaRandom.getId() == 12) {
            personajesFiltrados = buscarPersonajePorTienePeloMarron(personajeRandom.getCaracteristicas().isTienePeloMarron());
        } else if (preguntaRandom.getId() == 13) {
            personajesFiltrados = buscarPersonajePorTienePeloAmarillo(personajeRandom.getCaracteristicas().isTienePeloAmarillo());
        } else if (preguntaRandom.getId() == 14) {
            personajesFiltrados = buscarPersonajePorTienePeloGris(personajeRandom.getCaracteristicas().isTienePeloGris());
        } else if (preguntaRandom.getId() == 15) {
            personajesFiltrados = buscarPersonajePorTienePeloCorto(personajeRandom.getCaracteristicas().isTienePeloCorto());
        } else if (preguntaRandom.getId() == 16) {
            personajesFiltrados = buscarPersonajePorTienePeloLargo(personajeRandom.getCaracteristicas().isTienePeloLargo());
        } else if (preguntaRandom.getId() == 17) {
            personajesFiltrados = buscarPersonajePorEsCalvo(personajeRandom.getCaracteristicas().isEsCalvo());
        } else if (preguntaRandom.getId() == 18) {
            personajesFiltrados = buscarPersonajePorTieneBocaPequenia(personajeRandom.getCaracteristicas().isTieneBocaPequenia());
        } else if (preguntaRandom.getId() == 19) {
            personajesFiltrados = buscarPersonajePorTieneBocaGrande(personajeRandom.getCaracteristicas().isTieneBocaGrande());
        } else if (preguntaRandom.getId() == 20) {
            personajesFiltrados = buscarPersonajePorLlevaBarba(personajeRandom.getCaracteristicas().isLlevaBarba());
        } else if (preguntaRandom.getId() == 21) {
            personajesFiltrados = buscarPersonajePorLlevaBigote(personajeRandom.getCaracteristicas().isLlevaBigote());
        } else if (preguntaRandom.getId() == 22) {
            personajesFiltrados = buscarPersonajePorTieneNarizAncha(personajeRandom.getCaracteristicas().isTieneNarizAncha());
        } else if (preguntaRandom.getId() == 23) {
            personajesFiltrados = buscarPersonajePorTieneNarizLarga(personajeRandom.getCaracteristicas().isTieneNarizLarga());
        } else if (preguntaRandom.getId() == 24) {
            personajesFiltrados = buscarPersonajePorTieneLabiosRojos(personajeRandom.getCaracteristicas().isTieneLabiosRojos());
        } else if (preguntaRandom.getId() == 25) {
            personajesFiltrados = buscarPersonajePorSeLeVenLosDientes(personajeRandom.getCaracteristicas().isSeLeVenLosDientes());
        }else if (preguntaRandom.getId() == 26) {
            personajesFiltrados = buscarPersonajePorTieneRulos(personajeRandom.getCaracteristicas().isTieneRulos());
        }
        return personajesFiltrados;
    }


    //METODO QUE DEVUELVE LA CANTIDAD DE MONEDAS GANADAS
    public int cantidadMonedasGanadas(){
        int monedasGanadas = 0;

        if(cantidadPreguntasRealizadas == 0){
            monedasGanadas = 8;
        }
        else if(cantidadPreguntasRealizadas == 1 || cantidadPreguntasRealizadas == 2){
            monedasGanadas = 5;
        }
        else if(cantidadPreguntasRealizadas == 3){
            monedasGanadas = 4;
        }
        else if(cantidadPreguntasRealizadas == 4 || cantidadPreguntasRealizadas == 5){
            monedasGanadas = 3;
        }
        else if(cantidadPreguntasRealizadas == 6 || cantidadPreguntasRealizadas == 7){
            monedasGanadas = 2;
        }
        else if(cantidadPreguntasRealizadas >= 8){
            monedasGanadas = 1;
        }

        return monedasGanadas;
    }



    //ELIMINO DE PERSONAJES VALIDOS LOS PERSONAJES QUE NO ESTAN SONRIENDO Y AGREGO A PERSONAJES A TACHAR (TAMBIEN) LOS QUE NO ESTAN SONRIENDO
    public PersonajesFiltrados buscarPersonajePorEstaSonriendo(boolean estaSonriendo) {
        boolean ok = false;
        //RECORRO TODA LA LISTA DE PERSONAJES
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            //SI EL PERSONAJE DE LA LISTA NO ESTÃ SONRIENDO (EL IF FUNCIONA AL REVES NO SE PORQUE)
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEstaSonriendo() != estaSonriendo) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorEstaSerio(boolean estaSerio) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEstaSerio() != estaSerio) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorEsHombre(boolean esHombre) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEsHombre() != esHombre) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorEsMujer(boolean esMujer) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEsMujer() != esMujer) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePielClara(boolean tienePielClara) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePielClara() != tienePielClara) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePielOscura(boolean tienePielOscura) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePielOscura() != tienePielOscura) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorLlevaGafas(boolean llevaGafas) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaGafas() != llevaGafas) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorLlevaSombrero(boolean llevaSombrero) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaSombrero() != llevaSombrero) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneOjosCerrados(boolean tieneOjosCerrados) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneOjosCerrados() != tieneOjosCerrados) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneOjosAbiertos(boolean tieneOjosAbiertos) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneOjosAbiertos() != tieneOjosAbiertos) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePeloNegro(boolean tienePeloNegro) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloNegro() != tienePeloNegro) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePeloMarron(boolean tienePeloMarron) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloMarron() != tienePeloMarron) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePeloAmarillo(boolean tienePeloAmarillo) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloAmarillo() != tienePeloAmarillo) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePeloGris(boolean tienePeloGris) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloGris() != tienePeloGris) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePeloCorto(boolean tienePeloCorto) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloCorto() != tienePeloCorto) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTienePeloLargo(boolean tienePeloLargo) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloLargo() != tienePeloLargo) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorEsCalvo(boolean esCalvo) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEsCalvo() != esCalvo) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneBocaPequenia(boolean tieneBocaPequenia) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneBocaPequenia() != tieneBocaPequenia) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneBocaGrande(boolean tieneBocaGrande) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneBocaGrande() != tieneBocaGrande) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorLlevaBarba(boolean llevaBarba) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaBarba() != llevaBarba) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorLlevaBigote(boolean llevaBigote) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaBigote() != llevaBigote) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneNarizAncha(boolean tieneNarizAncha) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneNarizAncha() != tieneNarizAncha) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);
        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneNarizLarga(boolean tieneNarizLarga) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneNarizLarga() != tieneNarizLarga) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);
        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneLabiosRojos(boolean tieneLabiosRojos) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneLabiosRojos() != tieneLabiosRojos) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorSeLeVenLosDientes(boolean seLeVenLosDientes) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isSeLeVenLosDientes() != seLeVenLosDientes) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneRulos(boolean tieneRulos) {
        boolean ok = false;
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneRulos() != tieneRulos) {
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if (!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    /** Filtro genérico (para preguntas nuevas, como la del flequillo). */
    public PersonajesFiltrados buscarPersonajePorPregunta(int pregunta, boolean valor){
        boolean ok = false;
        for(int i=0;i<listaPersonajesValidos.size();i++){
            if(MaquinaIA.cumple(listaPersonajesValidos.get(i), pregunta) != valor){
                ok = true;
                if(!listaPersonajesTachados.contains(listaPersonajesValidos.get(i))) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }
            }
        }
        listaPersonajesValidos.removeAll(listaPersonajesTachados);
        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    public PersonajesFiltrados buscarPersonajePorTieneAritos(boolean tieneAritos){
        boolean ok = false;
        for(int i=0;i<listaPersonajesValidos.size();i++){
            if(listaPersonajesValidos.get(i).getCaracteristicas().isTieneAritos() != tieneAritos){
                ok = true;
                //LO AGREGO A LA LISTA DE PERSONAJES TACHADOS, SI ES QUE ANTERIORMENTE NO LO AGREGUÃ‰
                if(!listaPersonajesTachados.contains(listaPersonajesValidos.get(i).getId())) {
                    listaPersonajesTachados.add(listaPersonajesValidos.get(i));
                }

            }
        }

        listaPersonajesValidos.removeAll(listaPersonajesTachados);

        return new PersonajesFiltrados(listaPersonajesValidos, listaPersonajesTachados, existePersonajeReferidoAPregunta(), ok);
    }

    private boolean existePreguntaInArray(Preguntas pregunta) {
        if (listaPreguntasNoRealizadas.contains(pregunta.getId())) {
            return true;
        } else {
            return false;
        }
    }

    int contadorEstaSonriendo = 0;
    boolean mostrarPreguntaEstaSonriendo = true;
    int contadorEstaSerio = 0;
    boolean mostrarPreguntaEstaSserio = true;
    int contadorEsHombre = 0;
    boolean mostrarPreguntaEsHombre = true;
    int contadorEsMujer = 0;
    boolean mostrarPreguntaEsMujer = true;
    int contadorTienePielClara = 0;
    boolean mostrarPreguntaTienePielClara = true;
    int contadorTienePielOscura = 0;
    boolean mostrarPreguntaTienePielOscura = true;
    int contadorLlevaGafas = 0;
    boolean mostrarPreguntaLlevaGafas = true;
    int contadorLlevaSombrero = 0;
    boolean mostrarPreguntaLlevaSombrero = true;
    int contadorTieneOjosAbiertos = 0;
    boolean mostrarPreguntaTieneOjosAbiertos = true;
    int contadorTieneOjosCerrados = 0;
    boolean mostrarPreguntaTieneOjosCerrados = true;
    int contadorTienePeloNegro = 0;
    boolean mostrarPreguntaTienePeloNegro = true;
    int contadorTienePeloMarron = 0;
    boolean mostrarPreguntaTienePeloMarron = true;
    int contadorTienePeloAmarillo = 0;
    boolean mostrarPreguntaTienePeloAmarillo = true;
    int contadorTienePeloGris = 0;
    boolean mostrarPreguntaTienePeloGris = true;
    int contadorLlevaPeloCorto = 0;
    boolean mostrarPreguntaLlevaPeloCorto = true;
    int contadorLlevaPeloLargo = 0;
    boolean mostrarPreguntaLlevaPeloLargo = true;
    int contadorEsCalvo = 0;
    boolean mostrarEsCalvo = true;
    int contadorTieneBocaPequenia = 0;
    boolean mostrarPreguntaTieneBocaPequenia = true;
    int contadorTieneBocaGrande = 0;
    boolean mostrarPreguntaTieneBocaGrande = true;
    int contadorLlevaBarba = 0;
    boolean mostrarPreguntaLlevaBarba = true;
    int contadorLlevaBigote = 0;
    boolean mostrarPreguntaLlevaBigote = true;
    int contadorTieneNarizAncha = 0;
    boolean mostrarPreguntaTieneNarizAncha = true;
    int contadorTieneNarizLarga = 0;
    boolean mostrarPreguntaTieneNarizLarga = true;
    int contadorTieneLabiosRojos = 0;
    boolean mostrarPreguntaTieneLabiosRojos = true;
    int contadorSeVenLosDientes = 0;
    boolean mostrarPreguntaSeVenLosDientes = true;
    int contadorTieneRulos = 0;
    boolean mostrarPreguntaTieneRulos = true;
    int contadorTieneAritos = 0;
    boolean mostrarPreguntaTieneAritos = true;

    private List<Preguntas> existePersonajeReferidoAPregunta() {
        for (int i = 0; i < listaPersonajesValidos.size(); i++) {
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEstaSonriendo() == true) {
                contadorEstaSonriendo++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEstaSerio() == true) {
                contadorEstaSerio++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEsHombre() == true) {
                contadorEsHombre++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEsMujer() == true) {
                contadorEsMujer++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePielClara() == true) {
                contadorTienePielClara++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePielOscura() == true) {
                contadorTienePielOscura++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaGafas() == true) {
                contadorLlevaGafas++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaSombrero() == true) {
                contadorLlevaSombrero++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneOjosAbiertos() == true) {
                contadorTieneOjosAbiertos++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneOjosCerrados() == true) {
                contadorTieneOjosCerrados++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloNegro() == true) {
                contadorTienePeloNegro++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloMarron() == true) {
                contadorTienePeloMarron++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloAmarillo() == true) {
                contadorTienePeloAmarillo++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloGris() == true) {
                contadorTienePeloGris++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloCorto() == true) {
                contadorLlevaPeloCorto++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTienePeloLargo() == true) {
                contadorLlevaPeloLargo++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isEsCalvo() == true) {
                contadorEsCalvo++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneBocaPequenia() == true) {
                contadorTieneBocaPequenia++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneBocaGrande() == true) {
                contadorTieneBocaGrande++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaBarba() == true) {
                contadorLlevaBarba++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isLlevaBigote() == true) {
                contadorLlevaBigote++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneNarizAncha() == true) {
                contadorTieneNarizAncha++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneNarizLarga() == true) {
                contadorTieneNarizLarga++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneLabiosRojos() == true) {
                contadorTieneLabiosRojos++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isSeLeVenLosDientes() == true) {
                contadorSeVenLosDientes++;
            }
            if (listaPersonajesValidos.get(i).getCaracteristicas().isTieneRulos() == true) {
                contadorTieneRulos++;
            }
            if(listaPersonajesValidos.get(i).getCaracteristicas().isTieneAritos() == true){
                contadorTieneAritos++;
            }
        }


        for(int i=0;i<listaPreguntas.size();i++){
            //SI TODOS LOS PERSONAJES VALIDOS ESTAN SONRIENDO O NADIE ESTA SONRIENDO Y LA PREGUNTA NO REALIZADA ES LA NUMERO 1
            if((contadorEstaSonriendo == listaPersonajesValidos.size() || contadorEstaSonriendo == 0) && (listaPreguntas.get(i).getId() == 1)){
                // NO MUESTRO LA PREGUNTA
                mostrarPreguntaEstaSonriendo = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    //AGREGO LA PREGUNTA PARA DESPUES BORRARLA
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));
                }
            }
            if((contadorEstaSerio == listaPersonajesValidos.size() || contadorEstaSerio == 0) && (listaPreguntas.get(i).getId() == 2)){
                mostrarPreguntaEstaSserio = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorEsHombre == listaPersonajesValidos.size() || contadorEsHombre == 0) && (listaPreguntas.get(i).getId() == 3)){
                mostrarPreguntaEsHombre = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorEsMujer == listaPersonajesValidos.size() || contadorEsMujer == 0) && (listaPreguntas.get(i).getId() == 4)){
                mostrarPreguntaEsMujer = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTienePielClara == listaPersonajesValidos.size() || contadorTienePielClara == 0) && (listaPreguntas.get(i).getId() == 5)){
                mostrarPreguntaTienePielClara = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTienePielOscura == listaPersonajesValidos.size() || contadorTienePielOscura == 0) && (listaPreguntas.get(i).getId() == 6)){
                mostrarPreguntaTienePielOscura = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorLlevaGafas == listaPersonajesValidos.size() || contadorLlevaGafas == 0) && (listaPreguntas.get(i).getId() == 7)){
                mostrarPreguntaLlevaGafas = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorLlevaSombrero == listaPersonajesValidos.size() || contadorLlevaSombrero == 0) && (listaPreguntas.get(i).getId() == 8)){
                mostrarPreguntaLlevaSombrero = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneOjosAbiertos == listaPersonajesValidos.size() || contadorTieneOjosAbiertos == 0) && (listaPreguntas.get(i).getId() == 9)){
                mostrarPreguntaTieneOjosAbiertos = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneOjosCerrados == listaPersonajesValidos.size() || contadorTieneOjosCerrados == 0) && (listaPreguntas.get(i).getId() == 10)){
                mostrarPreguntaTieneOjosCerrados = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTienePeloNegro == listaPersonajesValidos.size() || contadorTienePeloNegro == 0) && (listaPreguntas.get(i).getId() == 11)){
                mostrarPreguntaTienePeloNegro = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTienePeloMarron == listaPersonajesValidos.size() || contadorTienePeloMarron == 0) && (listaPreguntas.get(i).getId() == 12)){
                mostrarPreguntaTienePeloMarron = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTienePeloAmarillo == listaPersonajesValidos.size() || contadorTienePeloAmarillo == 0) && (listaPreguntas.get(i).getId() == 13)){
                mostrarPreguntaTienePeloAmarillo = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTienePeloGris == listaPersonajesValidos.size() || contadorTienePeloGris == 0) && (listaPreguntas.get(i).getId() == 14)){
                mostrarPreguntaTienePeloGris = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorLlevaPeloCorto == listaPersonajesValidos.size() || contadorLlevaPeloCorto == 0) && (listaPreguntas.get(i).getId() == 15)){
                mostrarPreguntaLlevaPeloCorto = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorLlevaPeloLargo == listaPersonajesValidos.size() || contadorLlevaPeloLargo == 0) && (listaPreguntas.get(i).getId() == 16)){
                mostrarPreguntaLlevaPeloLargo = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }

            if((contadorEsCalvo == listaPersonajesValidos.size() || contadorEsCalvo == 0) && (listaPreguntas.get(i).getId() == 17)){
                mostrarEsCalvo = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneBocaPequenia == listaPersonajesValidos.size() || contadorTieneBocaPequenia == 0) && (listaPreguntas.get(i).getId() == 18)){
                mostrarPreguntaTieneBocaPequenia = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneBocaGrande == listaPersonajesValidos.size() || contadorTieneBocaGrande == 0) && (listaPreguntas.get(i).getId() == 19)){
                mostrarPreguntaTieneBocaGrande = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorLlevaBarba == listaPersonajesValidos.size() || contadorLlevaBarba == 0) && (listaPreguntas.get(i).getId() == 20)){
                mostrarPreguntaLlevaBarba = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorLlevaBigote == listaPersonajesValidos.size() || contadorLlevaBigote == 0) && (listaPreguntas.get(i).getId() == 21)){
                mostrarPreguntaLlevaBigote = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneNarizAncha == listaPersonajesValidos.size() || contadorTieneNarizAncha == 0) && (listaPreguntas.get(i).getId() == 22)){
                mostrarPreguntaTieneNarizAncha = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneNarizLarga == listaPersonajesValidos.size() || contadorTieneNarizLarga == 0) && (listaPreguntas.get(i).getId() == 23)){
                mostrarPreguntaTieneNarizLarga = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneLabiosRojos == listaPersonajesValidos.size() || contadorTieneLabiosRojos == 0) && (listaPreguntas.get(i).getId() == 24)){
                mostrarPreguntaTieneLabiosRojos = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorSeVenLosDientes == listaPersonajesValidos.size() || contadorSeVenLosDientes == 0) && (listaPreguntas.get(i).getId() == 25)){
                mostrarPreguntaSeVenLosDientes = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if((contadorTieneRulos == listaPersonajesValidos.size() || contadorTieneRulos == 0) && (listaPreguntas.get(i).getId() == 26)){
                mostrarPreguntaTieneRulos = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }
            if (listaPreguntas.get(i).getId() == 28) {
                int conFlequillo = 0;
                for (Personaje pf : listaPersonajesValidos) if (MaquinaIA.cumple(pf, 28)) conFlequillo++;
                if ((conFlequillo == 0 || conFlequillo == listaPersonajesValidos.size())
                        && !listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i))) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));
                }
            }
            if((contadorTieneAritos == listaPersonajesValidos.size() || contadorTieneAritos == 0) && (listaPreguntas.get(i).getId() == 27)){
                mostrarPreguntaTieneAritos = false;
                if(!listaTemporalDePreguntasAMostrar.contains(listaPreguntas.get(i).getId())) {
                    listaTemporalDePreguntasAMostrar.add(listaPreguntas.get(i));                 }
            }

        }

        contadorEstaSonriendo = 0;
        contadorEstaSerio = 0;
        contadorEsHombre = 0;
        contadorEsMujer = 0;
        contadorTienePielClara = 0;
        contadorTienePielOscura = 0;
        contadorLlevaGafas = 0;
        contadorLlevaSombrero = 0;
        contadorTieneOjosAbiertos = 0;
        contadorTieneOjosCerrados = 0;
        contadorTienePeloNegro = 0;
        contadorTienePeloMarron = 0;
        contadorTienePeloAmarillo = 0;
        contadorTienePeloGris = 0;
        contadorLlevaPeloCorto = 0;
        contadorLlevaPeloLargo = 0;
        contadorEsCalvo = 0;
        contadorTieneBocaPequenia = 0;
        contadorTieneBocaGrande = 0;
        contadorLlevaBarba = 0;
        contadorLlevaBigote = 0;
        contadorTieneNarizAncha = 0;
        contadorTieneNarizLarga = 0;
        contadorTieneLabiosRojos = 0;
        contadorSeVenLosDientes = 0;
        contadorTieneRulos = 0;
        contadorTieneAritos = 0;

        listaPreguntasNoRealizadas.removeAll(listaTemporalDePreguntasAMostrar);

        //listaPreguntasNoRealizadas = listaTemporalDePreguntasAMostrar;
        return listaPreguntasNoRealizadas;
    }

    @Override
    public List<Personaje> getPersonajesValidos() {
        return listaPersonajesValidos;
    }

    @Override
    public List<Preguntas> getPreguntas() {
        return listaPreguntas;
    }
}