package com.clinica.format;

/** Patron Estrategia: intercambia CSV <-> JSON sin cambiar los repositorios. */
public interface IFormato {
    /** Convierte un registro "campo1|campo2|..." al formato destino. */
    String serializar(String datos);
    /** Convierte una linea del archivo en array de campos en orden. */
    String[] deserializar(String linea);
    String getExtension();
    String getNombre();
}
