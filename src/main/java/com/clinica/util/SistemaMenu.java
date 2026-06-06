package com.clinica.util;

import java.util.Scanner;

/**
 * Utilidad de interaccion por consola. Centraliza la lectura segura
 * de datos del usuario evitando que entradas invalidas tumben el programa.
 */
public final class SistemaMenu {

    private final Scanner sc;

    public SistemaMenu(Scanner sc) {
        this.sc = sc;
    }

    /** Lee una linea de texto no vacia. */
    public String leerTexto(String etiqueta) {
        while (true) {
            System.out.print(etiqueta + ": ");
            String entrada = sc.nextLine().trim();
            if (!entrada.isEmpty()) return entrada;
            ManejadorExcepciones.manejarEntrada("El valor no puede estar vacio.");
        }
    }

    /** Lee texto que puede ser vacio (campos opcionales). */
    public String leerTextoOpcional(String etiqueta) {
        System.out.print(etiqueta + ": ");
        return sc.nextLine().trim();
    }

    /** Lee un entero dentro de un rango, reintentando ante errores. */
    public int leerOpcion(int min, int max) {
        while (true) {
            System.out.print("Seleccione una opcion (" + min + "-" + max + "): ");
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= min && v <= max) return v;
                ManejadorExcepciones.manejarEntrada("Fuera de rango.");
            } catch (NumberFormatException e) {
                ManejadorExcepciones.manejarEntrada("Debe ingresar un numero.");
            }
        }
    }

    public void titulo(String texto) {
        System.out.println("\n========================================");
        System.out.println("  " + texto);
        System.out.println("========================================");
    }

    public void mensaje(String texto) {
        System.out.println(texto);
    }
}
