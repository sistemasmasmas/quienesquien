package com.sistemasmas.quienesquien.bo;

 public class Caracteristicas {

    private int id; //1
    private boolean estaSonriendo; //2
    private boolean estaSerio; //3
    private boolean esHombre; //4
    private boolean esMujer; //5
    private boolean tienePielClara; //6
    private boolean tienePielOscura; //7
    private boolean llevaGafas; //8
    private boolean llevaSombrero; //9
    private boolean tieneOjosAbiertos; //10
    private boolean tieneOjosCerrados; //11
    private boolean tienePeloNegro; //12
    private boolean tienePeloMarron;//tienePeloNaranja(Tablero 2) //13
    private boolean tienePeloAmarillo; //14
    private boolean tienePeloGris; //15
    private boolean tienePeloCorto; //16
    private boolean tienePeloLargo; //17
    private boolean esCalvo; //18
    private boolean tieneBocaPequenia; //tieneBocaAbierta(Tablero 2); //19
    private boolean tieneBocaGrande; //tieneBocaCerrada(Tablero 2); //20
    private boolean llevaBarba; //21
    private boolean llevaBigote; //22
    private boolean tieneNarizAncha;//tieneNarizGrande(Tablero 2); //23
    private boolean tieneNarizLarga;//tieneNarizPequenia(Tablero 2); //24
    private boolean tieneLabiosRojos; //25
    private boolean seLeVenLosDientes; //26
    private boolean tieneRulos; //27
    private boolean tieneAritos; //28

    public Caracteristicas() {
    }

    public Caracteristicas(int id, boolean estaSonriendo, boolean estaSerio, boolean esHombre, boolean esMujer, boolean tienePielClara, boolean tienePielOscura, boolean llevaGafas, boolean llevaSombrero, boolean tieneOjosAbiertos, boolean tieneOjosCerrados, boolean tienePeloNegro, boolean tienePeloMarron, boolean tienePeloAmarillo, boolean tienePeloGris, boolean tienePeloCorto, boolean tienePeloLargo, boolean esCalvo, boolean tieneBocaPequenia, boolean tieneBocaGrande, boolean llevaBarba, boolean llevaBigote, boolean tieneNarizAncha, boolean tieneNarizLarga, boolean tieneLabiosRojos, boolean seLeVenLosDientes, boolean tieneRulos, boolean tieneAritos) {
     this.id = id;
     this.estaSonriendo = estaSonriendo;
     this.estaSerio = estaSerio;
     this.esHombre = esHombre;
     this.esMujer = esMujer;
     this.tienePielClara = tienePielClara;
     this.tienePielOscura = tienePielOscura;
     this.llevaGafas = llevaGafas;
     this.llevaSombrero = llevaSombrero;
     this.tieneOjosAbiertos = tieneOjosAbiertos;
     this.tieneOjosCerrados = tieneOjosCerrados;
     this.tienePeloNegro = tienePeloNegro;
     this.tienePeloMarron = tienePeloMarron;
     this.tienePeloAmarillo = tienePeloAmarillo;
     this.tienePeloGris = tienePeloGris;
     this.tienePeloCorto = tienePeloCorto;
     this.tienePeloLargo = tienePeloLargo;
     this.esCalvo = esCalvo;
     this.tieneBocaPequenia = tieneBocaPequenia;
     this.tieneBocaGrande = tieneBocaGrande;
     this.llevaBarba = llevaBarba;
     this.llevaBigote = llevaBigote;
     this.tieneNarizAncha = tieneNarizAncha;
     this.tieneNarizLarga = tieneNarizLarga;
     this.tieneLabiosRojos = tieneLabiosRojos;
     this.seLeVenLosDientes = seLeVenLosDientes;
     this.tieneRulos = tieneRulos;
     this.tieneAritos = tieneAritos;
    }

    public int getId() {
     return id;
    }

    public void setId(int id) {
     this.id = id;
    }

    public boolean isEstaSonriendo() {
     return estaSonriendo;
    }

    public void setEstaSonriendo(boolean estaSonriendo) {
     this.estaSonriendo = estaSonriendo;
    }

    public boolean isEstaSerio() {
     return estaSerio;
    }

    public void setEstaSerio(boolean estaSerio) {
     this.estaSerio = estaSerio;
    }

    public boolean isEsHombre() {
     return esHombre;
    }

    public void setEsHombre(boolean esHombre) {
     this.esHombre = esHombre;
    }

    public boolean isEsMujer() {
     return esMujer;
    }

    public void setEsMujer(boolean esMujer) {
     this.esMujer = esMujer;
    }

    public boolean isTienePielClara() {
     return tienePielClara;
    }

    public void setTienePielClara(boolean tienePielClara) {
     this.tienePielClara = tienePielClara;
    }

    public boolean isTienePielOscura() {
     return tienePielOscura;
    }

    public void setTienePielOscura(boolean tienePielOscura) {
     this.tienePielOscura = tienePielOscura;
    }

    public boolean isLlevaGafas() {
     return llevaGafas;
    }

    public void setLlevaGafas(boolean llevaGafas) {
     this.llevaGafas = llevaGafas;
    }

    public boolean isLlevaSombrero() {
     return llevaSombrero;
    }

    public void setLlevaSombrero(boolean llevaSombrero) {
     this.llevaSombrero = llevaSombrero;
    }

    public boolean isTieneOjosAbiertos() {
     return tieneOjosAbiertos;
    }

        public boolean isTieneOjosCerrados() {
     return tieneOjosCerrados;
    }

    public void setTieneOjosCerrados(boolean tieneOjosCerrados) {
     this.tieneOjosCerrados = tieneOjosCerrados;
    }

    public boolean isTienePeloNegro() {
     return tienePeloNegro;
    }

    public void setTienePeloNegro(boolean tienePeloNegro) {
     this.tienePeloNegro = tienePeloNegro;
    }

    public boolean isTienePeloMarron() {
     return tienePeloMarron;
    }

    public void setTienePeloMarron(boolean tienePeloMarron) {
     this.tienePeloMarron = tienePeloMarron;
    }

    public boolean isTienePeloAmarillo() {
     return tienePeloAmarillo;
    }

    public void setTienePeloAmarillo(boolean tienePeloAmarillo) {
     this.tienePeloAmarillo = tienePeloAmarillo;
    }

    public boolean isTienePeloGris() {
     return tienePeloGris;
    }

    public void setTienePeloGris(boolean tienePeloGris) {
     this.tienePeloGris = tienePeloGris;
    }

    public boolean isTienePeloCorto() {
     return tienePeloCorto;
    }

    public void setTienePeloCorto(boolean tienePeloCorto) {
     this.tienePeloCorto = tienePeloCorto;
    }

    public boolean isTienePeloLargo() {
     return tienePeloLargo;
    }

    public void setTienePeloLargo(boolean tienePeloLargo) {
     this.tienePeloLargo = tienePeloLargo;
    }

     public boolean isTieneRulos() {
         return tieneRulos;
     }

     public void setTieneRulos(boolean tieneRulos) {
         this.tieneRulos = tieneRulos;
     }

    public boolean isEsCalvo() {
     return esCalvo;
    }

    public void setEsCalvo(boolean esCalvo) {
     this.esCalvo = esCalvo;
    }

    public boolean isTieneBocaPequenia() {
     return tieneBocaPequenia;
    }

    public void setTieneBocaPequenia(boolean tieneBocaPequenia) {
     this.tieneBocaPequenia = tieneBocaPequenia;
    }

    public boolean isTieneBocaGrande() {
     return tieneBocaGrande;
    }

    public void setTieneBocaGrande(boolean tieneBocaGrande) {
     this.tieneBocaGrande = tieneBocaGrande;
    }

    public boolean isLlevaBarba() {
     return llevaBarba;
    }

    public void setLlevaBarba(boolean llevaBarba) {
     this.llevaBarba = llevaBarba;
    }

    public boolean isLlevaBigote() {
     return llevaBigote;
    }

    public void setLlevaBigote(boolean llevaBigote) {
     this.llevaBigote = llevaBigote;
    }

    public boolean isTieneNarizAncha() {
     return tieneNarizAncha;
    }

    public void setTieneNarizAncha(boolean tieneNarizAncha) {
     this.tieneNarizAncha = tieneNarizAncha;
    }

    public boolean isTieneNarizLarga() {
     return tieneNarizLarga;
    }

    public void setTieneNarizLarga(boolean tieneNarizLarga) {
     this.tieneNarizLarga = tieneNarizLarga;
    }

    public boolean isTieneLabiosRojos() {
     return tieneLabiosRojos;
    }

    public void setTieneLabiosRojos(boolean tieneLabiosRojos) {
     this.tieneLabiosRojos = tieneLabiosRojos;
    }

    public boolean isSeLeVenLosDientes() {
     return seLeVenLosDientes;
    }

    public void setSeLeVenLosDientes(boolean seLeVenLosDientes) {
     this.seLeVenLosDientes = seLeVenLosDientes;
    }

     public void setTieneOjosAbiertos(boolean tieneOjosAbiertos) {
         this.tieneOjosAbiertos = tieneOjosAbiertos;
     }

     public boolean isTieneAritos() {
         return tieneAritos;
     }

     public void setTieneAritos(boolean tieneAritos) {
         this.tieneAritos = tieneAritos;
     }
 }
