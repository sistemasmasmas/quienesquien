package com.sistemasmas.quienesquien.enums;

public enum ColorPiel {

    BLANCO(1,"Blanco"),
    NEGRO(2,"Negro"),
    TRIGUENIO(3,"Triguenio")
    ;

    private int code;
    private String description;

    ColorPiel(int code, String description) {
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
