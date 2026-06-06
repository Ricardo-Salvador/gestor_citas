package com.clinica.model;

public class Doctor extends Persona implements Validable {
    private String especialidad;

    public Doctor(String id, String nombre, String especialidad) {
        super(id, nombre);
        this.especialidad = especialidad;
    }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    @Override public String getTipo() { return "Doctor"; }
    @Override public String getDescripcion() {
        return "Dr. " + nombre + " | Esp: " + especialidad;
    }

    @Override
    public boolean validar() {
        if (id == null || id.isBlank()) return false;
        if (nombre == null || nombre.trim().length() < 2) return false;
        if (especialidad == null || especialidad.isBlank()) return false;
        return true;
    }

    @Override
    public String getMensajeError() {
        if (id == null || id.isBlank()) return "El ID del doctor no puede estar vacio";
        if (nombre == null || nombre.trim().length() < 2) return "El nombre debe tener al menos 2 caracteres";
        if (especialidad == null || especialidad.isBlank()) return "La especialidad no puede estar vacia";
        return "";
    }

    /** Formato persistencia: id|nombre|especialidad */
    @Override
    public String toString() {
        return id + "|" + nombre + "|" + especialidad;
    }
}
