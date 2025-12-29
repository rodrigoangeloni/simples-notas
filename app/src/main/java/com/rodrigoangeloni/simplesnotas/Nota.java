package com.rodrigoangeloni.simplesnotas;

public class Nota {
    private int id;
    private String titulo;
    private String contenido;
    private String fechaModificacion;

    public Nota(int id, String titulo, String contenido, String fechaModificacion) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fechaModificacion = fechaModificacion;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public String getFechaModificacion() {
        return fechaModificacion;
    }
}

