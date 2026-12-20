package main.persistencia;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase abstracta con el formato comun de todas las secciones, en el que cada fila se escribe en una linea con los campos separados por |, las lineas que empiezan por # son comentarios y un campo vacio es un atributo opcional sin valor, de modo que cada subclase solo tiene que indicar el nombre de su seccion y el orden de sus columnas.
 *
 * @author Alejandro
 */
public abstract class GestorSeccion {
    /** Separador de campos. */
    private static final char SEPARADOR = '|';
    /** Caracter de escape que permite escribir el separador o la barra invertida dentro de un texto. */
    private static final char ESCAPE = '\\';
    /** Prefijo de las lineas de comentario. */
    private static final String COMENTARIO = "#";

    // Funciones abstractas para cada Gestor
    /**
     * Devuelve el nombre de la seccion, que coincide con una de las constantes de CtrlPersistencia.
     *
     * @return nombre de la seccion
     */
    public abstract String getNombreSeccion();
    /**
     * Devuelve los nombres de las columnas en el orden en que se escriben.
     *
     * @return nombres de las columnas
     */
    public abstract String[] getColumnas();


    /**
     * Genera la cabecera de la seccion, una linea de comentario con las columnas y una linea por cada fila.
     *
     * @param filas filas de la seccion
     * @return lineas de la seccion, listas para escribirse en el fichero
     * @throws IllegalArgumentException si alguna fila no tiene tantos campos como columnas
     */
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

    /**
     * Convierte las lineas de la seccion en filas, ignorando las lineas vacias y los comentarios, y comprueba que cada una tenga tantos campos como columnas.
     *
     * @param lineas lineas de la seccion sin la cabecera
     * @param primeraLinea numero de linea que ocupa la primera de ellas en el fichero, para poder indicarlo en los errores
     * @return filas de la seccion
     * @throws IllegalArgumentException si una linea no tiene tantos campos como columnas o termina con un caracter de escape, indicando el numero de linea
     */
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
    /** Une los campos de una fila con el separador, escapando cada uno de ellos. */
    private String unirCampos(String[] fila) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < fila.length; i++) {
            if (i > 0) linea.append(SEPARADOR);
            linea.append(escapar(fila[i]));
        }
        return linea.toString();
    }

    /** Separa una linea en campos teniendo en cuenta los caracteres escapados. */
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

    /** Antepone el caracter de escape a cada separador y caracter de escape del texto, y escribe vacio un campo nulo. */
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
