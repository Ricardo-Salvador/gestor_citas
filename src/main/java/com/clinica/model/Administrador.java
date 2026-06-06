package com.clinica.model;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class Administrador extends Persona implements IAutenticacion {
    private static final int MAX_INTENTOS = 3;
    private final String passwordHash;
    private boolean sesionActiva = false;
    private int intentosFallidos = 0;

    public Administrador(String id, String nombre, String password) {
        super(id, nombre);
        this.passwordHash = hashPassword(password);
    }

    @Override
    public boolean autenticar(String idIngresado, String password) {
        if (intentosFallidos >= MAX_INTENTOS) return false;
        if (id.equals(idIngresado) && passwordHash.equals(hashPassword(password))) {
            sesionActiva = true;
            intentosFallidos = 0;
            return true;
        }
        intentosFallidos++;
        return false;
    }

    @Override public void cerrarSesion() { sesionActiva = false; }
    @Override public boolean estaAutenticado() { return sesionActiva; }
    @Override public int getIntentosFallidos() { return intentosFallidos; }

    @Override public String getTipo() { return "Administrador"; }
    @Override public String getDescripcion() { return "Admin: " + nombre; }

    private String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            // Fallback simple si SHA-256 no esta disponible
            return Integer.toHexString(raw.hashCode());
        }
    }
}
