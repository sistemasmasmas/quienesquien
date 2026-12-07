package com.sistemasmas.quienesquien.service;

import com.sistemasmas.quienesquien.bo.Personaje;
import com.sistemasmas.quienesquien.bo.Preguntas;
import com.sistemasmas.quienesquien.dto.PersonajesFiltrados;

import java.util.List;

public interface PersonajeContrincanteService {

    List<Personaje> cargarPersonajes();
    void cargarPersonajesTablero(int tablero);
    Personaje buscarPersonaje(int id);
    PersonajesFiltrados tacharPersonajeValidoAlResolverMal(int id);
    Personaje personajeRandom();
    Personaje personajeRandomAAdivinar();
    Preguntas preguntaRandom(Personaje personajeRandom);
    int cantidadMonedasGanadas();
    PersonajesFiltrados buscarPersonajePorEstaSonriendo(boolean estaSonriendo);
    PersonajesFiltrados buscarPersonajePorEstaSerio(boolean estaSerio);
    PersonajesFiltrados buscarPersonajePorEsHombre(boolean esHombre);
    PersonajesFiltrados buscarPersonajePorEsMujer(boolean esMujer);
    PersonajesFiltrados buscarPersonajePorTienePielClara(boolean tienePielClara);
    PersonajesFiltrados buscarPersonajePorTienePielOscura(boolean tienePielOscura);
    PersonajesFiltrados buscarPersonajePorLlevaGafas(boolean llevaGafas);
    PersonajesFiltrados buscarPersonajePorLlevaSombrero(boolean llevaSombrero);
    PersonajesFiltrados buscarPersonajePorTieneOjosCerrados(boolean tieneOjosCerrados);
    PersonajesFiltrados buscarPersonajePorTieneOjosAbiertos(boolean tieneOjosAbiertos);
    PersonajesFiltrados buscarPersonajePorTienePeloNegro(boolean tienePeloNegro);
    PersonajesFiltrados buscarPersonajePorTienePeloMarron(boolean tienePeloMarron);
    PersonajesFiltrados buscarPersonajePorTienePeloAmarillo(boolean tienePeloAmarillo);
    PersonajesFiltrados buscarPersonajePorTienePeloGris(boolean tienePeloGris);
    PersonajesFiltrados buscarPersonajePorTienePeloCorto(boolean tienePeloCorto);
    PersonajesFiltrados buscarPersonajePorTienePeloLargo(boolean tienePeloLargo);
    PersonajesFiltrados buscarPersonajePorEsCalvo(boolean esCalvo);
    PersonajesFiltrados buscarPersonajePorTieneBocaPequenia(boolean tieneBocaPequenia);
    PersonajesFiltrados buscarPersonajePorTieneBocaGrande(boolean tieneBocaGrande);
    PersonajesFiltrados buscarPersonajePorLlevaBarba(boolean llevaBarba);
    PersonajesFiltrados buscarPersonajePorLlevaBigote(boolean llevaBigote);
    PersonajesFiltrados buscarPersonajePorTieneNarizAncha(boolean tieneNarizAncha);
    PersonajesFiltrados buscarPersonajePorTieneNarizLarga(boolean tieneNarizLarga);
    PersonajesFiltrados buscarPersonajePorTieneLabiosRojos(boolean tieneLabiosRojos);
    PersonajesFiltrados buscarPersonajePorSeLeVenLosDientes(boolean seLeVenLosDientes);
    PersonajesFiltrados buscarPersonajePorTieneRulos(boolean tieneRulos);
    PersonajesFiltrados buscarPersonajePorTieneAritos(boolean tieneAritos);
    PersonajesFiltrados buscarPersonajePorPregunta(int pregunta, boolean valor);

    List<Personaje> getPersonajesValidos();
    List<Preguntas> getPreguntas();
}
