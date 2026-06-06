package com.clinica.repository;

import com.clinica.format.IFormato;
import com.clinica.model.Cita;
import com.clinica.model.Doctor;
import com.clinica.model.Paciente;

import java.time.LocalDateTime;

/**
 * Repositorio concreto de Citas. Linea: id|fechaHora|motivo|idDoctor|idPaciente
 * Resuelve las asociaciones Doctor/Paciente usando los otros repositorios.
 */
public class RepositorioCita extends Repositorio<Cita> {

    private final RepositorioDoctor repoDoctor;
    private final RepositorioPaciente repoPaciente;

    public RepositorioCita(String rutaArchivo, IFormato formato,
                           RepositorioDoctor repoDoctor,
                           RepositorioPaciente repoPaciente) {
        // Asignar dependencias ANTES de cargar: super() llama a cargarDesdeArchivo().
        // Por eso usamos un patron de inicializacion en dos fases.
        super(rutaArchivo, formato, false);
        this.repoDoctor = repoDoctor;
        this.repoPaciente = repoPaciente;
        // Carga diferida una vez resueltas las dependencias.
        cargarDesdeArchivo();
    }

    @Override
    protected Cita deserializar(String[] c) {
        if (c.length < 5) return null;
        Doctor d = repoDoctor.buscarPorId(c[3]);
        Paciente p = repoPaciente.buscarPorId(c[4]);
        if (d == null || p == null) return null; // referencia rota: se omite
        LocalDateTime fh = LocalDateTime.parse(c[1], Cita.FMT);
        return new Cita(c[0], fh, c[2], d, p);
    }

    @Override
    protected String obtenerId(Cita cita) {
        return cita.getId();
    }
}
