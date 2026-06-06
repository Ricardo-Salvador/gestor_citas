package com.clinica.format;

/**
 * Estrategia JSON (JSON Lines). Cada registro se guarda como un objeto
 * JSON por linea con claves c0, c1, ... preservando el orden de campos.
 * El modelo entrega registros con separador "|".
 */
public class FormatoJSON implements IFormato {

    @Override
    public String serializar(String datos) {
        String[] campos = datos.split("\\|", -1);
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"c").append(i).append("\":\"")
              .append(escapar(campos[i])).append("\"");
        }
        sb.append("}");
        return sb.toString();
    }

    @Override
    public String[] deserializar(String linea) {
        // Extrae los valores en orden c0, c1, ... de un objeto JSON simple.
        java.util.List<String> valores = new java.util.ArrayList<>();
        int idx = 0;
        while (true) {
            String clave = "\"c" + idx + "\":\"";
            int pos = linea.indexOf(clave);
            if (pos < 0) break;
            int inicio = pos + clave.length();
            StringBuilder val = new StringBuilder();
            for (int i = inicio; i < linea.length(); i++) {
                char ch = linea.charAt(i);
                if (ch == '\\' && i + 1 < linea.length()) {
                    val.append(linea.charAt(i + 1));
                    i++;
                } else if (ch == '"') {
                    break;
                } else {
                    val.append(ch);
                }
            }
            valores.add(val.toString());
            idx++;
        }
        return valores.toArray(new String[0]);
    }

    private String escapar(String campo) {
        if (campo == null) return "";
        return campo.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override public String getExtension() { return ".json"; }
    @Override public String getNombre() { return "JSON"; }
}
