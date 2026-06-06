package com.clinica.repository;

import com.clinica.format.IFormato;
import com.clinica.model.Paciente;

/** Repositorio concreto de Pacientes. Linea: id|nombre|telefono */
public class RepositorioPaciente extends Repositorio<Paciente> {

    public RepositorioPaciente(String rutaArchivo, IFormato formato) {
        super(rutaArchivo, formato);
    }

    @Override
    protected Paciente deserializar(String[] c) {
        if (c.length < 2) return null;
        String tel = c.length >= 3 ? c[2] : "";
        return new Paciente(c[0], c[1], tel);
    }

    @Override
    protected String obtenerId(Paciente p) {
        return p.getId();
    }
}
