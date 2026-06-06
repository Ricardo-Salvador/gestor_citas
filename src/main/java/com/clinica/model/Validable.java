package com.clinica.model;

/** Contrato de validacion de datos para entidades del dominio. */
public interface Validable {
    boolean validar();
    String getMensajeError();
}
