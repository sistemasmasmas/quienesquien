package com.sistemasmas.quienesquien.enums;

public enum Sexo {

    MASCULINO(1,"Masculino"),
    FEMENINO(2,"Femenino");

    private int code;
    private String description;

    Sexo(int code, String description) {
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
