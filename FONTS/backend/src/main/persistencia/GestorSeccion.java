package main.persistencia;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Alejandro
 */
public abstract class GestorSeccion {
    private static final char SEPARADOR = '|';
    private static final char ESCAPE = '\\';
    private static final String COMENTARIO = "#";

    // Funciones abstractas para cada Gestor
    public abstract String getNombreSeccion();
    public abstract String[] getColumnas();


    public List<String> escribirSeccion(List<String[]> filas) {
        List<String> lineas = new ArrayList<>();
        lineas.add("[" + getNombreSeccion() + "]");
        lineas.add(COMENTARIO + " " + unirCampos(getColumnas()));

        for (String[] fila : filas) {
            if (fila.length != getColumnas().length) {
                throw new IllegalArgumentException("Seccion " + getNombreSeccion() + ": una fila tiene "
                        + fila.length + " campos y se esperaban " + getColumnas().length);
            }
            lineas.add(unirCampos(fila));
        }
        return lineas;
    }

    public List<String[]> leerSeccion(List<String> lineas, int primeraLinea) {
        List<String[]> filas = new ArrayList<>();
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank() || linea.startsWith(COMENTARIO)) continue;

            int numLinea = primeraLinea + i;
            String[] fila = separarCampos(linea, numLinea);
            if (fila.length != getColumnas().length) {
                throw new IllegalArgumentException("Seccion " + getNombreSeccion() + ", linea " + numLinea
                        + ": tiene " + fila.length + " campos y se esperaban " + getColumnas().length);
            }
            filas.add(fila);
        }
        return filas;
    }

    // Funciones auxiliares
    private String unirCampos(String[] fila) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < fila.length; i++) {
            if (i > 0) linea.append(SEPARADOR);
            linea.append(escapar(fila[i]));
        }
        return linea.toString();
    }

    private String[] separarCampos(String linea, int numLinea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == ESCAPE) {
                // El caracter que sigue al de escape se copia tal cual, aunque sea un separador
                i++;
                if (i == linea.length()) {
                    throw new IllegalArgumentException("Seccion " + getNombreSeccion() + ", linea " + numLinea
                            + ": termina con un caracter de escape");
                }
                campo.append(linea.charAt(i));
            } else if (c == SEPARADOR) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }
        campos.add(campo.toString());
        return campos.toArray(new String[0]);
    }

    private String escapar(String campo) {
        if (campo == null) return "";

        StringBuilder resultado = new StringBuilder();
        for (char c : campo.toCharArray()) {
            if (c == SEPARADOR || c == ESCAPE) resultado.append(ESCAPE);
            resultado.append(c);
        }
        return resultado.toString();
    }
}
