package com.sistemasmas.quienesquien.enums;

public enum ColorPelo {

    RUBIO(1,"Rubio"),
    NEGRO(2,"Negro"),
    MARRON(3,"Marron"),
    PELIRROJO(4,"Pelirrojo"),
    BLANCO(5,"Blanco"),
    NULL(6, null)
    ;

    private int code;
    private String description;

    ColorPelo(int code, String description) {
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
