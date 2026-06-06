package com.clinica.model;

/** Contrato de login/logout con control de intentos. */
public interface IAutenticacion {
    boolean autenticar(String id, String password);
    void cerrarSesion();
    boolean estaAutenticado();
    int getIntentosFallidos();
}
