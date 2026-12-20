package main.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador de la capa de persistencia y unico punto de entrada desde el dominio, que lo usa a traves de DatosUC, y que se encarga de la ruta del fichero, de leerlo y escribirlo y de pasar cada seccion a su gestor. Toda la partida se guarda en un unico fichero de texto propio dividido en una seccion por cada clase persistente y, como el dominio y la persistencia solo se intercambian filas de texto agrupadas por secciones, esta capa no conoce ninguna clase del modelo.
 *
 * @author Alejandro
 */
public class CtrlPersistencia {
    /** Ruta relativa del fichero de partida. */
    public static final String RUTA_POR_DEFECTO = "../EXE/datos/partida.txt"; // ruta provisional

    /** Nombre de la seccion que guarda los datos del Don y del Reloj. */
    public static final String PARTIDA = "PARTIDA";
    /** Nombre de la seccion que guarda los movimientos de la caja del Don. */
    public static final String MOVIMIENTOS = "MOVIMIENTOS";
    /** Nombre de la seccion que guarda los secuaces. */
    public static final String SECUACES = "SECUACES";
    /** Nombre de la seccion que guarda el estado de los candidatos del mercado de secuaces. */
    public static final String CANDIDATOS = "CANDIDATOS";
    /** Nombre de la seccion que guarda el stock de los objetos del mercado negro. */
    public static final String OBJETOS = "OBJETOS";
    /** Nombre de la seccion que guarda las misiones. */
    public static final String MISIONES = "MISIONES";
    /** Nombre de la seccion que guarda las plantillas de roles de las misiones. */
    public static final String PLANTILLAS = "PLANTILLAS";
    /** Nombre de la seccion que guarda los prerrequisitos de las misiones. */
    public static final String PRERREQUISITOS = "PRERREQUISITOS";
    /** Nombre de la seccion que guarda los requisitos de material de las misiones. */
    public static final String MATERIAL = "MATERIAL";
    /** Nombre de la seccion que guarda las ejecuciones. */
    public static final String EJECUCIONES = "EJECUCIONES";
    /** Nombre de la seccion que guarda las participaciones de los secuaces en las ejecuciones. */
    public static final String PARTICIPACIONES = "PARTICIPACIONES";

    private final Path ruta;
    private final List<GestorSeccion> gestores;

    /** Crea el controlador con la ruta por defecto y los once gestores. */
    public CtrlPersistencia() {
        this(RUTA_POR_DEFECTO);
    }

    /**
     * Crea el controlador con la ruta indicada y los once gestores, lo que se usa en los tests.
     *
     * @param ruta ruta del fichero de partida
     */
    public CtrlPersistencia(String ruta) {
        this.ruta = Path.of(ruta);
        this.gestores = List.of(
                new GestorPartida(),
                new GestorMovimientos(),
                new GestorSecuaces(),
                new GestorCandidatos(),
                new GestorObjetos(),
                new GestorMisiones(),
                new GestorPlantillas(),
                new GestorPrerrequisitos(),
                new GestorMaterial(),
                new GestorEjecuciones(),
                new GestorParticipaciones());
    }

    /**
     * Indica si existe el fichero de partida.
     *
     * @return {@code true} si existe, {@code false} en caso contrario
     */
    public boolean existePartida() {
        return Files.exists(ruta);
    }

    /**
     * Lee el fichero de partida y devuelve las filas de cada seccion.
     *
     * @return filas de cada seccion, indexadas por el nombre de la seccion
     * @throws IOException si no se puede leer el fichero
     * @throws IllegalArgumentException si el formato es incorrecto, indicando la seccion y el numero de linea
     */
    public Map<String, List<String[]>> cargarPartida() throws IOException {
        List<String> lineas = leerFichero();
        Map<String, List<String[]>> datos = new LinkedHashMap<>();

        for (Map.Entry<String, List<String>> seccion : separarSecciones(lineas).entrySet()) {
            String nombre = seccion.getKey();
            // Se suma 2 pq indexOf empieza en 0 y las lineas en 1, y los datos empiezan en la linea siguiente a la cabecera
            int primeraLinea = lineas.indexOf("[" + nombre + "]") + 2;
            datos.put(nombre, obtenerGestor(nombre).leerSeccion(seccion.getValue(), primeraLinea));
        }
        return datos;
    }

    /**
     * Convierte cada seccion en lineas con su gestor y escribe el fichero completo.
     *
     * @param datos filas de cada seccion, indexadas por el nombre de la seccion
     * @throws IOException si no se puede escribir el fichero
     * @throws IllegalArgumentException si falta alguna seccion o si alguna fila no tiene tantos campos como columnas
     */
    public void guardarPartida(Map<String, List<String[]>> datos) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add("# Partida guardada de El Don (fichero generado automaticamente)");

        for (GestorSeccion gestor : gestores) {
            List<String[]> filas = datos.get(gestor.getNombreSeccion());
            if (filas == null) {
                throw new IllegalArgumentException("Faltan los datos de la seccion " + gestor.getNombreSeccion());
            }
            lineas.addAll(gestor.escribirSeccion(filas));
        }
        escribirFichero(lineas);
    }
    
    // Funciones auxiliares
    /** Lee todas las lineas del fichero en UTF-8. */
    private List<String> leerFichero() throws IOException {
        return Files.readAllLines(ruta, StandardCharsets.UTF_8);
    }

    /** Escribe primero un fichero temporal partida.tmp y despues lo mueve encima del fichero de partida, de modo que un cierre a medias nunca deja la partida corrupta. */
    private void escribirFichero(List<String> lineas) throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }

        // si el programa se cierra mientras escribe solo se pierde el tmp y la partida anterior queda intacta
        Path temporal = ruta.resolveSibling("partida.tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Agrupa las lineas del fichero segun la cabecera de seccion ([SECUACES], [MISIONES], etc.) bajo la que aparecen, y falla si hay datos antes de la primera seccion, si una seccion esta repetida o si falta alguna. */
    private Map<String, List<String>> separarSecciones(List<String> lineas) {
        Map<String, String> cabeceras = new LinkedHashMap<>();
        for (GestorSeccion gestor : gestores) {
            cabeceras.put("[" + gestor.getNombreSeccion() + "]", gestor.getNombreSeccion());
        }

        Map<String, List<String>> secciones = new LinkedHashMap<>();
        List<String> seccionActual = null;
        for (int i = 0; i < lineas.size(); i++) {
            String nombre = cabeceras.get(lineas.get(i));

            if (nombre != null) { // Si es una cabecera
                if (secciones.containsKey(nombre)) {
                    throw new IllegalArgumentException("Linea " + (i + 1) + ": la seccion " + nombre + " esta repetida");
                }
                seccionActual = new ArrayList<>();
                secciones.put(nombre, seccionActual);
            } else if (seccionActual != null) {
                seccionActual.add(lineas.get(i));
            } else if (!lineas.get(i).isBlank() && !lineas.get(i).startsWith("#")) { // No puede haber datos antes de empezar ninguna cabecera
                throw new IllegalArgumentException("Linea " + (i + 1) + ": hay datos antes de la primera seccion");
            }
        }

        for (String nombre : cabeceras.values()) {
            if (!secciones.containsKey(nombre)) {
                throw new IllegalArgumentException("Falta la seccion " + nombre);
            }
        }
        return secciones;
    }

    /** Devuelve el gestor de una seccion y lanza una excepcion si esa seccion no existe. */
    private GestorSeccion obtenerGestor(String seccion) {
        for (GestorSeccion gestor : gestores) {
            if (gestor.getNombreSeccion().equals(seccion)) return gestor;
        }
        throw new IllegalArgumentException("No existe la seccion " + seccion);
    }
}