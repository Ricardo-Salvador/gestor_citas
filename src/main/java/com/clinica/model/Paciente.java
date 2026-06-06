package com.clinica.model;

public class Paciente extends Persona implements Validable {
    private String telefono;

    public Paciente(String id, String nombre, String telefono) {
        super(id, nombre);
        this.telefono = telefono;
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override public String getTipo() { return "Paciente"; }
    @Override public String getDescripcion() {
        return nombre + " | Tel: " + telefono;
    }

    @Override
    public boolean validar() {
        if (id == null || id.isBlank()) return false;
        if (nombre == null || nombre.trim().length() < 2) return false;
        return true;
    }

    @Override
    public String getMensajeError() {
        if (id == null || id.isBlank()) return "El ID del paciente no puede estar vacio";
        if (nombre == null || nombre.trim().length() < 2) return "El nombre debe tener al menos 2 caracteres";
        return "";
    }

    /** Formato persistencia: id|nombre|telefono */
    @Override
    public String toString() {
        return id + "|" + nombre + "|" + telefono;
    }
}
