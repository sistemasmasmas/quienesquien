package com.sistemasmas.quienesquien.dao;

        import com.sistemasmas.quienesquien.bo.Caracteristicas;
        import com.sistemasmas.quienesquien.bo.Personaje;

        import java.util.ArrayList;
        import java.util.List;
        import com.sistemasmas.quienesquien.dao.PersonajeDao;
        import com.sistemasmas.quienesquien.enums.ColorBarba;
        import com.sistemasmas.quienesquien.enums.ColorOjos;
        import com.sistemasmas.quienesquien.enums.ColorPelo;
        import com.sistemasmas.quienesquien.enums.ColorPiel;
        import com.sistemasmas.quienesquien.enums.ColorRopa;
        import com.sistemasmas.quienesquien.enums.Sexo;


public class PersonajeDaoImpl implements PersonajeDao{


    //TABLERO UNO

    public List<Personaje> cargarPersonajesTableroUno(){
        List<Personaje> listaPersonaje = new ArrayList<Personaje>();
        Personaje ana = new Personaje(1, "Ana", caracteristicasAna());
        Personaje jessica = new Personaje(2, "Jessica", caracteristicasJessica());
        Personaje bruce = new Personaje(3, "Bruce", caracteristicasBruce());
        Personaje tom = new Personaje(4, "Tom", caracteristicasTom());
        Personaje sandra = new Personaje(5, "Sandra", caracteristicasSandra());
        Personaje charles = new Personaje(6, "Charles", caracteristicasCharles());
        Personaje jerry = new Personaje(7, "Jerry", caracteristicasJerry());
        Personaje dino = new Personaje(8, "Dino", caracteristicasDino());
        Personaje sam = new Personaje(9, "Sam", caracteristicasSam());
        Personaje anthony = new Personaje(10, "Anthony", caracteristicasAnthony());
        Personaje angie = new Personaje(11, "Angie", caracteristicasAngie());
        Personaje axel = new Personaje(12, "Axel", caracteristicasAxel());
        Personaje carol = new Personaje(13, "Carol", caracteristicasCarol());
        Personaje dean = new Personaje(14, "Dean", caracteristicasDean());
        Personaje evelyn = new Personaje(15, "Evelyn", caracteristicasEvelyn());
        Personaje gregory = new Personaje(16, "Gregory", caracteristicasGregory());
        Personaje roger = new Personaje(17, "Roger", caracteristicasRoger());
        Personaje terry = new Personaje(18, "Terry", caracteristicasTerry());
        Personaje ximena = new Personaje(19, "Ximena", caracteristicasXimena());
        Personaje wendy = new Personaje(20, "Wendy", caracteristicasWendy());
        Personaje scott = new Personaje(21, "Scott", caracteristicasScott());
        Personaje negri = new Personaje(22, "Negri", caracteristicasNegri());
        Personaje alf = new Personaje(23, "Alf", caracteristicasAlf());
        Personaje richard = new Personaje(24, "Richard", caracteristicasRichard());

        listaPersonaje.add(ana);
        listaPersonaje.add(jessica);
        listaPersonaje.add(bruce);
        listaPersonaje.add(tom);
        listaPersonaje.add(sandra);
        listaPersonaje.add(charles);
        listaPersonaje.add(jerry);
        listaPersonaje.add(dino);
        listaPersonaje.add(sam);
        listaPersonaje.add(anthony);
        listaPersonaje.add(angie);
        listaPersonaje.add(axel);
        listaPersonaje.add(carol);
        listaPersonaje.add(dean);
        listaPersonaje.add(evelyn);
        listaPersonaje.add(gregory);
        listaPersonaje.add(roger);
        listaPersonaje.add(terry);
        listaPersonaje.add(ximena);
        listaPersonaje.add(wendy);
        listaPersonaje.add(scott);
        listaPersonaje.add(negri);
        listaPersonaje.add(alf);
        listaPersonaje.add(richard);

        return listaPersonaje;
    }

    private Caracteristicas caracteristicasAna(){
        Caracteristicas caracteristicasAna = new Caracteristicas(1, true, false, false, true, true, false, false, false, true, false, false, true,
                false, false, false, true, false, false, true, false, false, false, false, false, false, false, false);
        return caracteristicasAna;
    }
    private Caracteristicas caracteristicasJessica(){
        Caracteristicas caracteristicasJessica = new Caracteristicas(2, false, true, false, true, true, false, false, false, true, false, false, false,
                true, false, false, true, false, false, true, false, false, false, false, false, true, false, false);
        return caracteristicasJessica;
    }
    private Caracteristicas caracteristicasBruce(){
        Caracteristicas caracteristicasBruce = new Caracteristicas(3, false, true, true, false, true, false, false, false, true, false, false, false,
                false, true, false, false, true, true, false, true, true, true, false, false, false, false, false);
        return caracteristicasBruce;
    }
    private Caracteristicas caracteristicasTom(){
        Caracteristicas caracteristicasTom = new Caracteristicas(4, true, false, true, false, true, false, true, false, true, false, false, true,
                false, false, true, false, false, false, true, false, false, true, true, false, true, false, false);
        return caracteristicasTom;
    }
    private Caracteristicas caracteristicasSandra(){
        Caracteristicas caracteristicasSandra = new Caracteristicas(5, true, false, false, true, true, false, true, false, true, false, false, false,
                false, true, false, true, false, false, true, false, false, true, false, false, false, false, false);
        return caracteristicasSandra;
    }
    private Caracteristicas caracteristicasCharles(){
        Caracteristicas caracteristicasCharles = new Caracteristicas(6, true, false, true, false, true, false, false, false, true, false, false, true,
                false, false, true, false, false, false, true, false, false, false, false, false, true, false, false);
        return caracteristicasCharles;
    }
    private Caracteristicas caracteristicasJerry(){
        Caracteristicas caracteristicasJerry = new Caracteristicas(7, true, false, true, false, true, false, false, true, true, false, false, false,
                true, false, true, false, false, false, true, false, false, false, false, false, true, false, false);
        return caracteristicasJerry;
    }
    private Caracteristicas caracteristicasDino(){
        Caracteristicas caracteristicasDino = new Caracteristicas(8, true, false, true, false, false, true, false, false, true, false, true, false,
                false, false, true, false, false, true, false, false, false, false, true, false, false, true, false);
        return caracteristicasDino;
    }
    private Caracteristicas caracteristicasSam(){
        Caracteristicas caracteristicasSam = new Caracteristicas(9, false, true, true, false, true, false, false, false, true, false, true, false,
                false, false, false, false, true, false, true, true, false, true, false, false, true, false, false);
        return caracteristicasSam;
    }
    private Caracteristicas caracteristicasAnthony(){
        Caracteristicas caracteristicasAnthony = new Caracteristicas(10, true, false, true, false, true, false, false, false, true, false, false, false,
                false, true, false, false, true, false, true, false, false, true, true, false, false, false, false);
        return caracteristicasAnthony;
    }
    private Caracteristicas caracteristicasAngie(){
        Caracteristicas caracteristicasAngie = new Caracteristicas(11, true, false, false, true, true, false, false, false, true, false, false, true,
                false, false, false, true, false, false, true, false, false, false, false, true, false, false, false);
        return caracteristicasAngie;
    }
    private Caracteristicas caracteristicasAxel(){
        Caracteristicas caracteristicasAxel = new Caracteristicas(12, true, false, true, false, true, false, false, false, true, false, false, true,
                false, false, true, false, false, false, true, false, false, false, false, false, true, false, false);
        return caracteristicasAxel;
    }
    private Caracteristicas caracteristicasCarol(){
        Caracteristicas caracteristicasCarol = new Caracteristicas(13, true, false, false, true, false, true, false, false, true, false, true, false,
                false, false, false, true, false, false, true, false, false, false, false, false, true, false, false);
        return caracteristicasCarol;
    }
    private Caracteristicas caracteristicasDean(){
        Caracteristicas caracteristicasDean = new Caracteristicas(14, true, false, true, false, false, true, false, false, true, false, true, false,
                false, false, true, false, false, true, false, false, false, false, false, false, false, false, false);
        return caracteristicasDean;
    }
    private Caracteristicas caracteristicasEvelyn(){
        Caracteristicas caracteristicasLiu = new Caracteristicas(15, true, false, false, true, true, false, false, false, true, false, false, true,
                false, false, false, true, false, true, false, false, false, false, false, false, false, false, false);
        return caracteristicasLiu;
    }
    private Caracteristicas caracteristicasGregory(){
        Caracteristicas caracteristicasGregory = new Caracteristicas(16, false, true, true, false, true, false, true, false, true, false, false, false,
                false, true, true, false, false, true, false, true, true, false, true, false, false, false, false);
        return caracteristicasGregory;
    }
    private Caracteristicas caracteristicasRoger(){
        Caracteristicas caracteristicasRoger = new Caracteristicas(17, false, true, true, false, true, false, true, false, true, false, false, false,
                false, false, false, false, true, true, false, false, true, true, true, false, false, false, false);
        return caracteristicasRoger;
    }
    private Caracteristicas caracteristicasTerry(){
        Caracteristicas caracteristicasTerry = new Caracteristicas(18, false, true, true, false, true, false, true, false, false, true, false, true,
                false, false, true, false, false, false, true, false, true, false, true, false, false, false, false);
        return caracteristicasTerry;
    }
    private Caracteristicas caracteristicasXimena(){
        Caracteristicas caracteristicasXimena = new Caracteristicas(19, true, false, false, true, true, false, false, false, true, false, false, false,
                true, false, false, true, false, true, false, false, false, false, false, true, false, false, false);
        return caracteristicasXimena;
    }
    private Caracteristicas caracteristicasWendy(){
        Caracteristicas caracteristicasWendy = new Caracteristicas(20, true, false, false, true, true, false, false, true, false, true, true, false,
                false, false, false, true, false, false, true, false, false, false, false, false, false, false, false);
        return caracteristicasWendy;
    }
    private Caracteristicas caracteristicasScott(){
        Caracteristicas caracteristicasScott = new Caracteristicas(21, true, false, true, false, true, false, false, false, true, false, true, false,
                false, false, true, false, false, false, true, false, false, false, false, false, false, false, false);
        return caracteristicasScott;
    }
    private Caracteristicas caracteristicasNegri(){
        Caracteristicas caracteristicasNegri = new Caracteristicas(22, true, false, true, false, false, true, false, false, false, true, false, true,
                false, false, true, false, false, false, true, false, false, false, false, false, true, true, false);
        return caracteristicasNegri;
    }
    private Caracteristicas caracteristicasAlf(){
        Caracteristicas caracteristicasAlf = new Caracteristicas(23, false, true, true, false, true, false, false, false, true, false, false, true,
                false, false, true, false, false, true, false, true, true, false, false, false, false, false, false);
        return caracteristicasAlf;
    }
    private Caracteristicas caracteristicasRichard(){
        Caracteristicas caracteristicasRichard = new Caracteristicas(24, false, true, true, false, true, false, true, true, true, false, false, true,
                false, false, true, false, false, true, false, false, false, false, false, false, false, true, false);
        return caracteristicasRichard;
    }


    //TABLERO DOS

    public List<Personaje> cargarPersonajesTableroDos(){
        List<Personaje> listaPersonajesTableroDos = new ArrayList<Personaje>();
        Personaje beyonce = new Personaje(1, "Beyonce", caracteristicasBeyonce());
        Personaje donovan = new Personaje(2, "Donovan", caracteristicasDonovan());
        Personaje andre = new Personaje(3, "Andre", caracteristicasAndre());
        Personaje amy = new Personaje(4, "Amy", caracteristicasAmy());
        Personaje blake = new Personaje(5, "Blake", caracteristicasBlake());
        Personaje brittany = new Personaje(6, "Brittany", caracteristicasBrittany());
        Personaje cathy = new Personaje(7, "Cathy", caracteristicasCathy());
        Personaje dan = new Personaje(8, "Dan", caracteristicasDan());
        Personaje gina = new Personaje(9, "Gina", caracteristicasGina());
        Personaje edward = new Personaje(10, "Edward", caracteristicasEdward());
        Personaje daisy = new Personaje(11, "Daisy", caracteristicasDaisy());
        Personaje geremy = new Personaje(12, "Geremy", caracteristicasGeremy());
        Personaje isaac = new Personaje(13, "Isaac", caracteristicasIsaac());
        Personaje janice = new Personaje(14, "Janice", caracteristicasJanice());
        Personaje justin = new Personaje(15, "Justin", caracteristicasJustin());
        Personaje kyle = new Personaje(16, "Kyle", caracteristicasKyle());
        Personaje luigi = new Personaje(17, "Luigi", caracteristicasLuigi());
        Personaje howard = new Personaje(18, "Howard", caracteristicasHoward());
        Personaje nadine = new Personaje(19, "Nadine", caracteristicasNadine());
        Personaje oliver = new Personaje(20, "Oliver", caracteristicasOliver());
        Personaje pauline = new Personaje(21, "Pauline", caracteristicasPauline());
        Personaje reynald = new Personaje(22, "Reynald", caracteristicasReynald());
        Personaje samy = new Personaje(23, "Samy", caracteristicasSamy());
        Personaje regina = new Personaje(24, "Regina", caracteristicasRegina());

        listaPersonajesTableroDos.add(beyonce);
        listaPersonajesTableroDos.add(donovan);
        listaPersonajesTableroDos.add(andre);
        listaPersonajesTableroDos.add(amy);
        listaPersonajesTableroDos.add(blake);
        listaPersonajesTableroDos.add(brittany);
        listaPersonajesTableroDos.add(cathy);
        listaPersonajesTableroDos.add(dan);
        listaPersonajesTableroDos.add(gina);
        listaPersonajesTableroDos.add(edward);
        listaPersonajesTableroDos.add(daisy);
        listaPersonajesTableroDos.add(geremy);
        listaPersonajesTableroDos.add(isaac);
        listaPersonajesTableroDos.add(janice);
        listaPersonajesTableroDos.add(justin);
        listaPersonajesTableroDos.add(kyle);
        listaPersonajesTableroDos.add(luigi);
        listaPersonajesTableroDos.add(howard);
        listaPersonajesTableroDos.add(nadine);
        listaPersonajesTableroDos.add(oliver);
        listaPersonajesTableroDos.add(pauline);
        listaPersonajesTableroDos.add(reynald);
        listaPersonajesTableroDos.add(samy);
        listaPersonajesTableroDos.add(regina);

        // Fotos propias de "Mi tablero" (si está activado)
        // Pregunta 28: flequillo (tablero clásico)
        java.util.List<Integer> conFlequillo = java.util.Arrays.asList(1, 6, 7, 11, 14, 19, 21, 24);
        for (Personaje p : listaPersonajesTableroDos) {
            p.getCaracteristicas().setTieneFlequillo(conFlequillo.contains(p.getId()));
        }
        com.sistemasmas.quienesquien.TableroPropio.aplicar(listaPersonajesTableroDos);
        return listaPersonajesTableroDos;
    }



    private Caracteristicas caracteristicasBeyonce(){
        Caracteristicas caracteristicasBeyonce = new Caracteristicas(1, true, false, false, true, true, false, true, false, false, true, true, false,
                false, false, false, true, false, false, true, false, false, false, true, true, false, false, false);
        return caracteristicasBeyonce;
    }
    private Caracteristicas caracteristicasDonovan(){
        Caracteristicas caracteristicasDonovan = new Caracteristicas(2, true, false, true, false, true, false, false, true, false, true, false, false,
                true, false, false, true, false, true, false, false, true, false, true, false, true, false, false);
        return caracteristicasDonovan;
    }
    private Caracteristicas caracteristicasAndre(){
        Caracteristicas caracteristicasAndre = new Caracteristicas(3, false, true, true, false, true, false, false, true, true, false, true, false,
                false, false, true, false, false, true, false, true, false, true, false, false, false, false, false);
        return caracteristicasAndre;
    }
    private Caracteristicas caracteristicasAmy(){
        Caracteristicas caracteristicasAmy = new Caracteristicas(4, false, true, false, true, true, false, false, false, false, true, true, false,
                false, false, false, true, false, false, true, false, false, false, true, true, false, false, false);
        return caracteristicasAmy;
    }
    private Caracteristicas caracteristicasBlake(){
        Caracteristicas caracteristicasBlake = new Caracteristicas(5, false, true, true, false, false, true, false, false, true, false, true, false,
                false, false, true, false, false, false, true, false, false, false, true, false, false, false, false);
        return caracteristicasBlake;
    }
    private Caracteristicas caracteristicasBrittany(){
        Caracteristicas caracteristicasBrittany = new Caracteristicas(6, false, true, false, true, true, false, true, false, true, false, false, false,
                false, true, false, true, false, false, true, false, false, false, true, true, false, false, true);
        return caracteristicasBrittany;
    }
    private Caracteristicas caracteristicasCathy(){
        Caracteristicas caracteristicasCathy = new Caracteristicas(7, false, true, false, true, true, false, false, false, true, false, false, false,
                true, false, true, false, false, false, true, false, false, false, true, true, false, false, true);
        return caracteristicasCathy;
    }
    private Caracteristicas caracteristicasDan(){
        Caracteristicas caracteristicasDan = new Caracteristicas(8, true, false, true, false, false, true, true, false, true, false, true, false,
                false, false, true, false, false, true, false, false, true, true, false, false, true, true, false);
        return caracteristicasDan;
    }
    private Caracteristicas caracteristicasGina(){
        Caracteristicas caracteristicasGina = new Caracteristicas(9, false, true, false, true, true, false, true, true, true, false, false, true,
                false, false, false, true, false, false, true, false, false, false, true, true, false, false, false);
        return caracteristicasGina;
    }
    private Caracteristicas caracteristicasEdward(){
        Caracteristicas caracteristicasEdward = new Caracteristicas(10, true, false, true, false, true, false, true, false, true, false, false, false,
                false, true, true, false, false, true, false, false, true, true, false, false, false, false, false);
        return caracteristicasEdward;
    }
    private Caracteristicas caracteristicasDaisy(){
        Caracteristicas caracteristicasDaisy = new Caracteristicas(11, false, true, false, true, false, true, false, false, true, false, true, false,
                false, false, false, true, false, false, true, false, false, false, true, true, false, false, false);
        return caracteristicasDaisy;
    }
    private Caracteristicas caracteristicasGeremy(){
        Caracteristicas caracteristicasGeremy = new Caracteristicas(12, true, false, true, false, true, false, false, true, true, false, true, false,
                false, false, true, false, false, true, false, false, true, true, false, false, false, false, false);
        return caracteristicasGeremy;
    }
    private Caracteristicas caracteristicasIsaac(){
        Caracteristicas caracteristicasIsaac = new Caracteristicas(13, false, true, true, false, true, false, true, false, true, false, false, false,
                false, false, true, false, true, false, true, true, false, true, false, false, false, false, true);
        return caracteristicasIsaac;
    }
    private Caracteristicas caracteristicasJanice(){
        Caracteristicas caracteristicasJanice = new Caracteristicas(14,false,true,false,true,true,false,false,false,true,false,false,false,false,true,true,false,false,false,true,false,false,false,true,true,false,false,true);
        return caracteristicasJanice;
    }
    private Caracteristicas caracteristicasJustin(){
        Caracteristicas caracteristicasJustin = new Caracteristicas(15, true, false, true, false, true, false, false, true, true, false, false, false,
                true, false, true, false, false, false, true, false, false, false, true, false, false, false, false);
        return caracteristicasJustin;
    }
    private Caracteristicas caracteristicasKyle(){
        Caracteristicas caracteristicasKyle = new Caracteristicas(16, false, true, true, false, true, false, false, true, true, false, true, false,
                false, false, true, false, false, true, false, true, false, true, false, false, true, false, true);
        return caracteristicasKyle;
    }
    private Caracteristicas caracteristicasLuigi(){
        Caracteristicas caracteristicasLuigi = new Caracteristicas(17, false, true, true, false, true, false, false, false, true, false, true, false,
                false, false, true, false, false, true, false, true, false, false, true, false, true, true, false);
        return caracteristicasLuigi;
    }
    private Caracteristicas caracteristicasHoward(){
        Caracteristicas caracteristicasHoward = new Caracteristicas(18, true, false, true, false, true, false, false, false, true, false, false, true,
                false, false, true, false, false, true, false, false, false, true, false, false, true, true, false);
        return caracteristicasHoward;
    }
    private Caracteristicas caracteristicasNadine(){
        Caracteristicas caracteristicasNadine = new Caracteristicas(19, false, true, false, true, false, true, true, false, true, false, true, false,
                false, false, false, true, false, false, true, false, false, false, true, false, false, false, false);
        return caracteristicasNadine;
    }
    private Caracteristicas caracteristicasOliver(){
        Caracteristicas caracteristicasOliver = new Caracteristicas(20, false, true, true, false, true, false, false, false, true, false, false, false,
                false, false, true, false, true, false, true, true, false, true, false, false, false, false, false);
        return caracteristicasOliver;
    }
    private Caracteristicas caracteristicasPauline(){
        Caracteristicas caracteristicasPauline = new Caracteristicas(21, false, true, false, true, true, false, false, false, true, false, false, false,
                true, false, false, true, false, false, true, false, false, false, true, true, false, false, false);
        return caracteristicasPauline;
    }
    private Caracteristicas caracteristicasReynald(){
        Caracteristicas caracteristicasReynald = new Caracteristicas(22, true, false, true, false, true, false, false, false, false, true, false, false,
                false, true, true, false, true, true, false, false, true, true, false, false, true, false, false);
        return caracteristicasReynald;
    }
    private Caracteristicas caracteristicasSamy(){
        Caracteristicas caracteristicasSamy = new Caracteristicas(23, false, true, true, false, true, false, false, true, true, false, true, false,
                false, false, true, false, false, true, false, true, false, false, true, false, true, false, false);
        return caracteristicasSamy;
    }
    private Caracteristicas caracteristicasRegina(){
        Caracteristicas caracteristicasRegina = new Caracteristicas(24, false, true, false, true, true, false, false, false, true, false, false, true,
                false, false, false, true, false, false, true, false, false, false, true, true, false, false, false);
        return caracteristicasRegina;
    }

}
