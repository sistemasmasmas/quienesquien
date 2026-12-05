package com.sistemasmas.quienesquien.enums;

public enum ColorRopa {

    AZUL(1,"Azul"),
    CELESTE(2,"Celeste"),
    BLANCO(3,"Blanco"),
    NEGRO(4,"Negro"),
    GRIS(5,"Gris"),
    VIOLETA(6,"Violeta"),
    ROSA(7,"Rosa"),
    ROJO(8,"Roja"),
    AMARILLO(9,"Amarillo"),
    NARANJA(10,"Naranja"),
    MARRON(11,"Marron"),
    NULL(12, null)
    ;

    private int code;
    private String description;

    ColorRopa(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public int getCode() {
        return code;
    }
}
