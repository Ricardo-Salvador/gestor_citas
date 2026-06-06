package com.clinica.service;

import com.clinica.format.FormatoCSV;
import com.clinica.format.IFormato;
import com.clinica.model.*;
import com.clinica.repository.*;
import com.clinica.util.GestorArchivos;
import com.clinica.util.ManejadorExcepciones;
import com.clinica.util.SistemaMenu;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal del Sistema de Administracion de Citas Medicas.
 * Orquesta autenticacion, menus y operaciones de alta/consulta,
 * apoyandose en los repositorios y utilidades del sistema.
 */
public class SistemaCitas {

    private final IFormato formato;
    private final RepositorioDoctor repoDoctor;
    private final RepositorioPaciente repoPaciente;
    private final RepositorioCita repoCita;
    private final Administrador admin;
    private final SistemaMenu menu;
    private final Scanner scanner;

    public SistemaCitas() {
        // Estrategia de persistencia activa (intercambiable por FormatoJSON).
        this.formato = new FormatoCSV();
        String ext = formato.getExtension();

        // 1) Validar y regenerar la carpeta db/ y archivos faltantes.
        GestorArchivos.inicializar(ext);

        // 2) Inicializar repositorios (cargan datos existentes).
        this.repoDoctor   = new RepositorioDoctor(GestorArchivos.rutaDoctores(ext), formato);
        this.repoPaciente = new RepositorioPaciente(GestorArchivos.rutaPacientes(ext), formato);
        this.repoCita     = new RepositorioCita(GestorArchivos.rutaCitas(ext), formato,
                                                repoDoctor, repoPaciente);

        // 3) Administrador por defecto (id: admin / pass: admin123).
        this.admin = new Administrador("admin", "Administrador", "admin123");

        this.scanner = new Scanner(System.in);
        this.menu = new SistemaMenu(scanner);
    }

    public static void main(String[] args) {
        try {
            new SistemaCitas().iniciar();
        } catch (Exception e) {
            // Red de seguridad ultima: el programa nunca cae sin mensaje.
            ManejadorExcepciones.manejarGeneral(e);
        }
    }

    public void iniciar() {
        menu.titulo("SISTEMA DE ADMINISTRACION DE CITAS MEDICAS");
        if (!login()) {
            menu.mensaje("Acceso bloqueado: se agotaron los intentos. Saliendo...");
            return;
        }
        menuPrincipal();
        menu.mensaje("\nSesion finalizada. Hasta pronto.");
    }

    /** Control de acceso con maximo 3 intentos (delegado a Administrador). */
    private boolean login() {
        menu.titulo("INICIO DE SESION");
        while (admin.getIntentosFallidos() < 3 && !admin.estaAutenticado()) {
            String id = menu.leerTexto("Usuario");
            String pass = menu.leerTexto("Contrasena");
            if (admin.autenticar(id, pass)) {
                menu.mensaje("[OK] Bienvenido, " + admin.getNombre() + ".");
                return true;
            }
            int restantes = 3 - admin.getIntentosFallidos();
            menu.mensaje("[X] Credenciales incorrectas. Intentos restantes: " + restantes);
        }
        return admin.estaAutenticado();
    }

    private void menuPrincipal() {
        int opcion;
        do {
            menu.titulo("MENU PRINCIPAL");
            menu.mensaje("1. Registrar doctor");
            menu.mensaje("2. Registrar paciente");
            menu.mensaje("3. Crear cita");
            menu.mensaje("4. Listar doctores");
            menu.mensaje("5. Listar pacientes");
            menu.mensaje("6. Listar citas");
            menu.mensaje("7. Salir");
            opcion = menu.leerOpcion(1, 7);
            try {
                switch (opcion) {
                    case 1 -> altaDoctor();
                    case 2 -> altaPaciente();
                    case 3 -> crearCita();
                    case 4 -> listarDoctores();
                    case 5 -> listarPacientes();
                    case 6 -> listarCitas();
                    case 7 -> { /* salir */ }
                }
            } catch (Exception e) {
                ManejadorExcepciones.manejarGeneral(e);
            }
        } while (opcion != 7);
    }

    private void altaDoctor() {
        menu.titulo("REGISTRAR DOCTOR");
        String id = menu.leerTexto("ID");
        if (repoDoctor.existeId(id)) {
            menu.mensaje("[X] Ya existe un doctor con ese ID.");
            return;
        }
        String nombre = menu.leerTexto("Nombre");
        String esp = menu.leerTexto("Especialidad");
        Doctor d = new Doctor(id, nombre, esp);
        if (!d.validar()) {
            menu.mensaje("[X] " + d.getMensajeError());
            return;
        }
        repoDoctor.agregar(d);
        menu.mensaje("[OK] Doctor registrado correctamente.");
    }

    private void altaPaciente() {
        menu.titulo("REGISTRAR PACIENTE");
        String id = menu.leerTexto("ID");
        if (repoPaciente.existeId(id)) {
            menu.mensaje("[X] Ya existe un paciente con ese ID.");
            return;
        }
        String nombre = menu.leerTexto("Nombre");
        String tel = menu.leerTextoOpcional("Telefono");
        Paciente p = new Paciente(id, nombre, tel);
        if (!p.validar()) {
            menu.mensaje("[X] " + p.getMensajeError());
            return;
        }
        repoPaciente.agregar(p);
        menu.mensaje("[OK] Paciente registrado correctamente.");
    }

    private void crearCita() {
        menu.titulo("CREAR CITA");
        if (repoDoctor.contarRegistros() == 0 || repoPaciente.contarRegistros() == 0) {
            menu.mensaje("[X] Debe haber al menos un doctor y un paciente registrados.");
            return;
        }
        String id = menu.leerTexto("ID de la cita");
        if (repoCita.existeId(id)) {
            menu.mensaje("[X] Ya existe una cita con ese ID.");
            return;
        }
        String idDoc = menu.leerTexto("ID del doctor");
        Doctor d = repoDoctor.buscarPorId(idDoc);
        if (d == null) { menu.mensaje("[X] Doctor no encontrado."); return; }

        String idPac = menu.leerTexto("ID del paciente");
        Paciente p = repoPaciente.buscarPorId(idPac);
        if (p == null) { menu.mensaje("[X] Paciente no encontrado."); return; }

        LocalDateTime fh;
        try {
            String fecha = menu.leerTexto("Fecha y hora (yyyy-MM-dd HH:mm)");
            fh = LocalDateTime.parse(fecha, Cita.FMT);
        } catch (Exception e) {
            menu.mensaje("[X] Formato de fecha invalido. Use yyyy-MM-dd HH:mm");
            return;
        }
        String motivo = menu.leerTexto("Motivo");
        Cita cita = new Cita(id, fh, motivo, d, p);
        if (!cita.validar()) {
            menu.mensaje("[X] " + cita.getMensajeError());
            return;
        }
        repoCita.agregar(cita);
        menu.mensaje("[OK] Cita creada: " + cita.descripcion());
    }

    private void listarDoctores() {
        menu.titulo("DOCTORES REGISTRADOS");
        List<Doctor> lista = repoDoctor.listar();
        if (lista.isEmpty()) { menu.mensaje("(sin registros)"); return; }
        for (Doctor d : lista) menu.mensaje(" - " + d.getDescripcion());
    }

    private void listarPacientes() {
        menu.titulo("PACIENTES REGISTRADOS");
        List<Paciente> lista = repoPaciente.listar();
        if (lista.isEmpty()) { menu.mensaje("(sin registros)"); return; }
        for (Paciente p : lista) menu.mensaje(" - " + p.getDescripcion());
    }

    private void listarCitas() {
        menu.titulo("CITAS REGISTRADAS");
        List<Cita> lista = repoCita.listar();
        if (lista.isEmpty()) { menu.mensaje("(sin registros)"); return; }
        for (Cita c : lista) menu.mensaje(" - " + c.descripcion());
    }
}
