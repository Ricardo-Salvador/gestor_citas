package com.clinica.repository;

import com.clinica.format.IFormato;
import com.clinica.model.Doctor;

/** Repositorio concreto de Doctores. Linea: id|nombre|especialidad */
public class RepositorioDoctor extends Repositorio<Doctor> {

    public RepositorioDoctor(String rutaArchivo, IFormato formato) {
        super(rutaArchivo, formato);
    }

    @Override
    protected Doctor deserializar(String[] c) {
        if (c.length < 3) return null;
        return new Doctor(c[0], c[1], c[2]);
    }

    @Override
    protected String obtenerId(Doctor d) {
        return d.getId();
    }
}
