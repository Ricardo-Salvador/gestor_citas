package com.clinica.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Cita implements Validable {
    public static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String id;
    private LocalDateTime fechaHora;
    private String motivo;
    private Doctor doctor;       // Asociacion
    private Paciente paciente;   // Asociacion

    public Cita(String id, LocalDateTime fechaHora, String motivo,
                Doctor doctor, Paciente paciente) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.doctor = doctor;
        this.paciente = paciente;
    }

    public String getId() { return id; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getMotivo() { return motivo; }
    public Doctor getDoctor() { return doctor; }
    public Paciente getPaciente() { return paciente; }
    public void setFechaHora(LocalDateTime fh) { this.fechaHora = fh; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    @Override
    public boolean validar() {
        if (id == null || id.isBlank()) return false;
        if (fechaHora == null) return false;
        if (motivo == null || motivo.isBlank()) return false;
        if (doctor == null || paciente == null) return false;
        return true;
    }

    @Override
    public String getMensajeError() {
        if (id == null || id.isBlank()) return "El ID de la cita no puede estar vacio";
        if (fechaHora == null) return "La fecha y hora son obligatorias";
        if (motivo == null || motivo.isBlank()) return "El motivo no puede estar vacio";
        if (doctor == null) return "Debe seleccionar un doctor";
        if (paciente == null) return "Debe seleccionar un paciente";
        return "";
    }

    /** Formato persistencia: id|fechaHora|motivo|idDoctor|idPaciente */
    @Override
    public String toString() {
        return id + "|" + fechaHora.format(FMT) + "|" + motivo
             + "|" + doctor.getId() + "|" + paciente.getId();
    }

    /** Representacion legible para mostrar en pantalla. */
    public String descripcion() {
        return "Cita " + id + " | " + fechaHora.format(FMT)
             + " | " + motivo + " | Dr. " + doctor.getNombre()
             + " -> Pac. " + paciente.getNombre();
    }
}
