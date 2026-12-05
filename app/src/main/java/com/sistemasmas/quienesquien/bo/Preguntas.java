package com.sistemasmas.quienesquien.bo;

public class Preguntas {

    private int id;
    private String pregunta;
    private boolean fueUtilizada;

    public Preguntas() {
    }
    public Preguntas(int id, String pregunta, boolean fueUtilizada) {
        this.id = id;
        this.pregunta = pregunta;
        this.fueUtilizada = fueUtilizada;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public boolean isFueUtilizada() {
        return fueUtilizada;
    }

    public void setFueUtilizada(boolean fueUtilizada) {
        this.fueUtilizada = fueUtilizada;
    }
}
