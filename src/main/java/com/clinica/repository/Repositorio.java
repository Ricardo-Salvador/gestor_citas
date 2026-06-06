package com.clinica.repository;

import com.clinica.format.IFormato;
import com.clinica.util.ManejadorExcepciones;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio generico abstracto. Maneja la persistencia comun en archivo
 * de texto plano delegando la (de)serializacion a una estrategia IFormato.
 * Las subclases solo implementan deserializar(String[]) y obtenerId(T).
 */
public abstract class Repositorio<T> implements IRepositorio<T> {

    protected final List<T> datos = new ArrayList<>();
    protected final String rutaArchivo;
    protected final IFormato formato;

    protected Repositorio(String rutaArchivo, IFormato formato) {
        this(rutaArchivo, formato, true);
    }

    /**
     * Constructor con carga diferida. Si cargarAhora es false, la subclase
     * debe llamar a cargarDesdeArchivo() tras inicializar sus dependencias.
     */
    protected Repositorio(String rutaArchivo, IFormato formato, boolean cargarAhora) {
        this.rutaArchivo = rutaArchivo;
        this.formato = formato;
        if (cargarAhora) cargarDesdeArchivo();
    }

    /** Reconstruye un objeto T a partir de los campos ya separados. */
    protected abstract T deserializar(String[] campos);

    /** Obtiene el ID del objeto para busquedas/eliminaciones. */
    protected abstract String obtenerId(T objeto);

    @Override
    public void agregar(T entidad) {
        datos.add(entidad);
        guardarEnArchivo();
    }

    @Override
    public T buscarPorId(String id) {
        for (T t : datos) {
            if (obtenerId(t).equals(id)) return t;
        }
        return null;
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(datos);
    }

    @Override
    public boolean existeId(String id) {
        return buscarPorId(id) != null;
    }

    @Override
    public boolean eliminar(String id) {
        T encontrado = buscarPorId(id);
        if (encontrado == null) return false;
        datos.remove(encontrado);
        guardarEnArchivo();
        return true;
    }

    @Override
    public int contarRegistros() {
        return datos.size();
    }

    /** Carga todos los registros desde el archivo. Tolerante a errores. */
    protected void cargarDesdeArchivo() {
        Path path = Paths.get(rutaArchivo);
        if (!Files.exists(path)) {
            return; // El GestorArchivos se encarga de regenerar faltantes.
        }
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                try {
                    String[] campos = formato.deserializar(linea);
                    T obj = deserializar(campos);
                    if (obj != null) datos.add(obj);
                } catch (Exception ex) {
                    ManejadorExcepciones.registrar(
                        "Linea invalida en " + rutaArchivo + ": " + linea);
                }
            }
        } catch (IOException e) {
            ManejadorExcepciones.manejarIO("cargar", rutaArchivo, e);
        }
    }

    /** Persiste todos los registros en el archivo. Tolerante a errores. */
    protected void guardarEnArchivo() {
        try {
            Path path = Paths.get(rutaArchivo);
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                for (T t : datos) {
                    bw.write(formato.serializar(t.toString()));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            ManejadorExcepciones.manejarIO("guardar", rutaArchivo, e);
        }
    }
}
