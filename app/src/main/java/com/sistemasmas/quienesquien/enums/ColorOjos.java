package com.sistemasmas.quienesquien.enums;

public enum ColorOjos {

    MARRON(1,"Marron"),
    CELESTE(2,"Celeste"),
    GRIS(3,"Gris"),
    VERDE(4,"Verde")
    ;

    private int code;
    private String description;

    ColorOjos(int code, String description) {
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
