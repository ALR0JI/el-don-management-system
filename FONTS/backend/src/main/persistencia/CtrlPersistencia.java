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
 * @author Alejandro
 */
public class CtrlPersistencia {
    public static final String RUTA_POR_DEFECTO = "../EXE/datos/partida.txt"; // ruta provisional

    public static final String PARTIDA = "PARTIDA";
    public static final String MOVIMIENTOS = "MOVIMIENTOS";
    public static final String SECUACES = "SECUACES";
    public static final String CANDIDATOS = "CANDIDATOS";
    public static final String OBJETOS = "OBJETOS";
    public static final String MISIONES = "MISIONES";
    public static final String PLANTILLAS = "PLANTILLAS";
    public static final String PRERREQUISITOS = "PRERREQUISITOS";
    public static final String MATERIAL = "MATERIAL";
    public static final String EJECUCIONES = "EJECUCIONES";
    public static final String PARTICIPACIONES = "PARTICIPACIONES";

    private final Path ruta;
    private final List<GestorSeccion> gestores;

    public CtrlPersistencia() {
        this(RUTA_POR_DEFECTO);
    }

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

    public boolean existePartida() {
        return Files.exists(ruta);
    }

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
    private List<String> leerFichero() throws IOException {
        return Files.readAllLines(ruta, StandardCharsets.UTF_8);
    }

    private void escribirFichero(List<String> lineas) throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }

        // si el programa se cierra mientras escribe solo se pierde el tmp y la partida anterior queda intacta
        Path temporal = ruta.resolveSibling("partida.tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING);
    }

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

    private GestorSeccion obtenerGestor(String seccion) {
        for (GestorSeccion gestor : gestores) {
            if (gestor.getNombreSeccion().equals(seccion)) return gestor;
        }
        throw new IllegalArgumentException("No existe la seccion " + seccion);
    }
}