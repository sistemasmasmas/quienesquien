package com.sistemasmas.quienesquien.enums;

public enum ColorBarba {

    RUBIO(1,"Rubio"),
    NEGRO(2,"Negro"),
    MARRON(3,"Marron"),
    NULL(4, null)
    ;

    private int code;
    private String description;

    ColorBarba(int code, String description) {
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
