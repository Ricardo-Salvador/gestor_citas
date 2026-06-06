package com.clinica.util;

import java.io.IOException;
import java.nio.file.*;

/**
 * Responsable de la carpeta de persistencia 'db/'.
 * Valida su existencia al iniciar y regenera los archivos que falten
 * (vacios) para que el programa funcione aunque no haya datos previos.
 */
public final class GestorArchivos {

    public static final String CARPETA_DB = "db";
    public static final String ARCHIVO_DOCTORES;
    public static final String ARCHIVO_PACIENTES;
    public static final String ARCHIVO_CITAS;

    static {
        ARCHIVO_DOCTORES  = CARPETA_DB + "/doctores";
        ARCHIVO_PACIENTES = CARPETA_DB + "/pacientes";
        ARCHIVO_CITAS     = CARPETA_DB + "/citas";
    }

    private GestorArchivos() {}

    /**
     * Garantiza la estructura: crea la carpeta db/ si no existe,
     * regenera el .gitignore interno y los archivos de datos faltantes.
     * @param extension extension segun el formato activo (.csv o .json)
     */
    public static void inicializar(String extension) {
        try {
            Path carpeta = Paths.get(CARPETA_DB);
            if (!Files.exists(carpeta)) {
                Files.createDirectories(carpeta);
                System.out.println("[OK] Carpeta '" + CARPETA_DB + "' creada.");
            }
            // .gitignore dentro de db/: ignora todo su contenido menos a si mismo.
            Path gitignore = carpeta.resolve(".gitignore");
            if (!Files.exists(gitignore)) {
                Files.write(gitignore, "*\n!.gitignore\n".getBytes());
            }
            // Regenerar archivos de datos faltantes (vacios).
            regenerarSiFalta(ARCHIVO_DOCTORES + extension);
            regenerarSiFalta(ARCHIVO_PACIENTES + extension);
            regenerarSiFalta(ARCHIVO_CITAS + extension);
        } catch (IOException e) {
            ManejadorExcepciones.manejarIO("inicializar", CARPETA_DB, e);
        }
    }

    private static void regenerarSiFalta(String ruta) throws IOException {
        Path p = Paths.get(ruta);
        if (!Files.exists(p)) {
            Files.createFile(p);
            System.out.println("[OK] Archivo regenerado: " + ruta);
        }
    }

    public static String rutaDoctores(String ext)  { return ARCHIVO_DOCTORES + ext; }
    public static String rutaPacientes(String ext) { return ARCHIVO_PACIENTES + ext; }
    public static String rutaCitas(String ext)     { return ARCHIVO_CITAS + ext; }
}
