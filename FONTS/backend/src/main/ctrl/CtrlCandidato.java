package main.ctrl;
import main.model.TRol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import main.model.Candidato;

/**
 * Almacen en memoria de los candidatos del mercado de secuaces indexados por nombre, que incluye inicializarCandidatos() para cargar el catalogo fijo de 18 candidatos.
 *
 * @author Alejandro
 */
public class CtrlCandidato {
    private final Map<String, Candidato> candidatos = new LinkedHashMap<>();

    /**
     * Carga el catalogo fijo de 18 candidatos del mercado de secuaces, por lo que solo se debe llamar una vez.
     *
     * @throws IllegalArgumentException si alguno de los candidatos ya estaba en el almacen
     */
    public void inicializarCandidatos() {
        insertar(new Candidato("Tito Manolo", "El Petancas", 5000L, TRol.ASALTO));
        insertar(new Candidato("Alex Herrero", "El Sobrino", 7500L, TRol.HACKER));
        insertar(new Candidato("Alicia Ageno", "La Coordi", 10000L, TRol.CONDUCTOR));
        insertar(new Candidato("Louis Litt", "El Reloj", 7500L, TRol.NEGOCIADOR));
        insertar(new Candidato("Sheila Sazs", "La Rotondas", 8500L, TRol.CONDUCTOR));
        insertar(new Candidato("Jaume Tiz", "Bonnie", 12000L, TRol.ASALTO));
        insertar(new Candidato("Raul Curisol", "Clyde", 9000L, TRol.CONDUCTOR));
        insertar(new Candidato("Tahira Montanyes", "La Bomba", 11000L, TRol.ASALTO));
        insertar(new Candidato("Claudio Codina", "El Becario", 15000L, TRol.HACKER));
        insertar(new Candidato("J Gorra", "El Pantallas", 13000L, TRol.HACKER));
        insertar(new Candidato("Andres Leal", "El Biceps", 14000L, TRol.ASALTO));
        insertar(new Candidato("JuliaAan Alvarez", "Busi", 9500L, TRol.CERRAJERO));
        insertar(new Candidato("Joaco Grados", "SJD's son", 8000L, TRol.CERRAJERO));
        insertar(new Candidato("Hustle Hard", "El Padre", 10500L, TRol.CERRAJERO));
        insertar(new Candidato("Peter Sanchez", "El Perro", 12500L, TRol.NEGOCIADOR));
        insertar(new Candidato("Maxi Pa", "El Camisas", 10000L, TRol.NEGOCIADOR));
        insertar(new Candidato("Nico Gonzalez", "El Mesias", 11500L, TRol.NEGOCIADOR));
        insertar(new Candidato("Sarai Susurros", "El Queso", 11500L, TRol.CONDUCTOR));
    }

    /**
     * Devuelve el candidato asociado al nombre indicado, o {@code null} si no existe.
     *
     * @param nombre nombre que se consulta
     * @return candidato registrado con ese nombre, o {@code null} si no se encuentra
     */
    public Candidato get(String nombre) {
        return candidatos.get(nombre);
    }

    /**
     * Indica si existe un candidato registrado con el nombre indicado.
     *
     * @param nombre nombre que se comprueba
     * @return {@code true} si existe, {@code false} en caso contrario
     */
    public boolean exists(String nombre) {
        return candidatos.containsKey(nombre);
    }

    /**
     * Devuelve una lista no modificable con todos los candidatos del almacen.
     *
     * @return copia inmutable de todos los candidatos del almacen
     */
    public List<Candidato> all() {
        return List.copyOf(candidatos.values());
    }

    /**
     * Inserta un candidato en el almacen, indexado por su nombre.
     *
     * @param candidato candidato que se añade al almacen
     * @throws IllegalArgumentException si el candidato es nulo o si ya existe otro con el mismo nombre
     */
    public void insertar(Candidato candidato) {
        if (candidato == null) {
            throw new IllegalArgumentException("El candidato no puede ser null");
        }
        if (candidatos.containsKey(candidato.getNombre())) {
            throw new IllegalArgumentException("El candidato " + candidato.getNombre() + " ya existe");
        }

        candidatos.put(candidato.getNombre(), candidato);
    }
}