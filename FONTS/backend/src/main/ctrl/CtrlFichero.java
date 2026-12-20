package main.ctrl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Lectura de los ficheros de texto UTF-8 de importacion de secuaces y misiones, que forma parte de la capa de dominio igual que el resto de controladores de datos, ya que lo crea FactoriaCtrl y solo lo usa DatosUC, que le pasa la ruta del fichero que ha elegido el usuario. No tiene ninguna relacion con la capa de persistencia, que solo se ocupa del fichero de la partida.
 *
 * @author Alejandro
 */
public class CtrlFichero {

    /**
     * Lee un fichero UTF-8 y devuelve sus lineas en una lista.
     *
     * @param ruta ruta del fichero
     * @return lista con las lineas del fichero
     * @throws UncheckedIOException si el fichero no existe o no se puede leer
     */
    public List<String> leerLineas(String ruta) {
        try {
            return Files.readAllLines(Path.of(ruta), StandardCharsets.UTF_8);
            // readAllLies lee el fichero y lo separa por los saltos de liea
            // Path.of convierte el string ruta en un objeto "Path"
            // StandardCharsets define la codificacion como UTF8

        }
        catch (IOException e) { // Las excepciones IO son checked y tienen que ser tratadas
            throw new UncheckedIOException("No se puede leer el fichero " + ruta, e);
        }
    }
}


