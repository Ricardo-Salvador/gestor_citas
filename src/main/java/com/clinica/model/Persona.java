package com.clinica.model;

/** Clase base polimorfica de Doctor, Paciente y Administrador. */
public abstract class Persona {
    protected String id;
    protected String nombre;

    public Persona(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** Polimorfismo: cada subclase responde de forma distinta. */
    public abstract String getTipo();
    public abstract String getDescripcion();

    @Override
    public String toString() {
        return "[" + getTipo() + "] ID:" + id + " | " + nombre;
    }
}
