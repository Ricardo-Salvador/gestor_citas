package com.clinica.repository;

import java.util.List;

/** Contrato CRUD generico para cualquier repositorio del sistema. */
public interface IRepositorio<T> {
    void agregar(T entidad);
    T buscarPorId(String id);
    List<T> listar();
    boolean eliminar(String id);
    boolean existeId(String id);
    int contarRegistros();
}
