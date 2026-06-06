package com.clinica.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Manejo centralizado de errores. Garantiza que ninguna excepcion
 * termine abruptamente el programa: registra y permite continuar.
 */
public final class ManejadorExcepciones {

    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ManejadorExcepciones() {}

    /** Maneja errores de E/S (lectura/escritura de archivos). */
    public static void manejarIO(String operacion, String archivo, Exception e) {
        System.err.println("[ERROR I/O] No se pudo " + operacion
                + " el archivo '" + archivo + "': " + e.getMessage());
        registrar("I/O " + operacion + " " + archivo + " -> " + e.getMessage());
    }

    /** Maneja errores de entrada del usuario (parseo, formato, etc.). */
    public static void manejarEntrada(String mensaje) {
        System.out.println("[Dato invalido] " + mensaje);
    }

    /** Maneja cualquier excepcion no prevista sin abortar el programa. */
    public static void manejarGeneral(Exception e) {
        System.err.println("[ERROR] Ocurrio un problema: " + e.getMessage());
        registrar("GENERAL -> " + e);
    }

    /** Registro simple en consola con marca de tiempo. */
    public static void registrar(String mensaje) {
        System.err.println(LocalDateTime.now().format(TS) + " | " + mensaje);
    }
}
