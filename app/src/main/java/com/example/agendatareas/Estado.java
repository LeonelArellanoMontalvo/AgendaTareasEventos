package com.example.agendatareas;

public class Estado {
    private int id;
    private String nombre;

    public Estado(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    // Constructor vacío
    public Estado() {
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Necesario para que el Spinner muestre el nombre
    @Override
    public String toString() {
        return nombre;
    }
}