package com.example.agendatareas;

public class Tarea {
    private int id;
    private String fecha;
    private String titulo;
    private String descripcion;
    private String lugar;
    private int estadoId; // Clave foránea al ID del estado

    // Constructor completo
    public Tarea(int id, String fecha, String titulo, String descripcion, String lugar, int estadoId) {
        this.id = id;
        this.fecha = fecha;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.estadoId = estadoId;
    }

    // Constructor para insertar (sin ID, ya que es autoincremental)
    public Tarea(String fecha, String titulo, String descripcion, String lugar, int estadoId) {
        this.fecha = fecha;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.estadoId = estadoId;
    }

    // Constructor vacío
    public Tarea() {
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public int getEstadoId() {
        return estadoId;
    }

    public void setEstadoId(int estadoId) {
        this.estadoId = estadoId;
    }
}