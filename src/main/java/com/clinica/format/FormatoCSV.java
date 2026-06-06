package com.clinica.format;

/**
 * Estrategia CSV. El modelo entrega registros con separador "|";
 * aqui se convierten a/desde comas para el archivo en disco.
 */
public class FormatoCSV implements IFormato {

    @Override
    public String serializar(String datos) {
        // datos viene como "campo1|campo2|..."
        String[] campos = datos.split("\\|", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(escapar(campos[i]));
        }
        return sb.toString();
    }

    @Override
    public String[] deserializar(String linea) {
        String[] crudos = linea.split(",", -1);
        String[] limpios = new String[crudos.length];
        for (int i = 0; i < crudos.length; i++) {
            limpios[i] = desescapar(crudos[i]);
        }
        return limpios;
    }

    private String escapar(String campo) {
        if (campo == null) return "";
        // Si contiene coma o comillas, encerrar entre comillas.
        if (campo.contains(",") || campo.contains("\"")) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }
        return campo;
    }

    private String desescapar(String campo) {
        if (campo == null) return "";
        String c = campo.trim();
        if (c.startsWith("\"") && c.endsWith("\"") && c.length() >= 2) {
            c = c.substring(1, c.length() - 1).replace("\"\"", "\"");
        }
        return c;
    }

    @Override public String getExtension() { return ".csv"; }
    @Override public String getNombre() { return "CSV"; }
}
