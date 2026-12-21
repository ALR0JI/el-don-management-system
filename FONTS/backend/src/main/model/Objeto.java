package main.model;

import java.util.Random;


/**
 * Artículo del mercado negro y su stock en el inventario de la organización.
 *
 * @author Adrià
 */
public class Objeto {

    /** Probabilidad (%) de perder cada unidad reutilizable si la misión fracasa. */
    public static final double PROB_PERDIDA_MATERIAL = 25.0;
    private final String nombre;
    private final String descripcion;
    private final long precio;
    private final TUso uso;
    private final TCategoria categoria;
    private int stock;
    
    /**
     * Crea un artículo del mercado negro con stock inicial a 0.
     *
     * @param nombre nombre del objeto (identifica al objeto)
     * @param descripcion descripción del objeto
     * @param precio precio por unidad
     * @param uso si se gasta o es reutilizable
     * @param categoria categoría del artículo
     * @throws IllegalArgumentException si el nombre o la descripción son nulos o vacíos, 
     *                                  el precio no es mayor que 0, o el uso o la categoría son nulos
     */
    public Objeto(String nombre, String descripcion, long precio, TUso uso, TCategoria categoria) {
        if (nombre == null || nombre.trim().length() == 0) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacío.");
        }
        if (descripcion == null || descripcion.trim().length() == 0) {
            throw new IllegalArgumentException("La descripción no puede ser nula ni estar vacía.");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que 0.");
        }
        if (uso == null) {
            throw new IllegalArgumentException("El uso del objeto no puede ser nulo.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría del objeto no puede ser nula.");
        }

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.uso = uso;
        this.categoria = categoria;
        this.stock = 0; //se empieza con stock 0
    }
    
    //getters
    /** Devuelve el nombre del objeto. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve la descripción del objeto. */
    public String getDescripcion() {
        return descripcion;
    }

    /** Devuelve el precio por unidad del objeto. */
    public long getPrecio() {
        return precio;
    }

    /** Devuelve el tipo de uso del objeto. */
    public TUso getUso() {
        return uso;
    }

    /** Devuelve la categoría del objeto. */
    public TCategoria getCategoria() {
        return categoria;
    }

    /** Devuelve las unidades disponibles en stock. */
    public int getStock() {
        return stock;
    }

    //funciones
    /**
     * Indica si hay al menos esa cantidad en stock.
     *
     * @param cantidad cantidad de unidades que se comprueba
     * @return {@code true} si hay al menos {@code cantidad} unidades en stock, {@code false} en caso contrario
     * @throws IllegalArgumentException si la cantidad no es mayor que 0
     */
    public boolean estaDisponible(int cantidad) {
        if(cantidad <= 0){
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }
        return stock >= cantidad; 
    }

    /**
     * Aumenta el stock.
     *
     * @param cantidad unidades que se añaden al stock
     * @throws IllegalArgumentException si la cantidad no es mayor que 0
     */
    public void añadir(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a añadir debe ser mayor que 0.");
        }
        this.stock += cantidad; 
    }

    /**
     * Reduce el stock si hay suficiente. Si no, devuelve false.
     *
     * @param cantidad unidades que se descuentan del stock
     * @return {@code true} si había stock suficiente y se ha reducido, {@code false} en caso contrario
     * @throws IllegalArgumentException si la cantidad no es mayor que 0
     */
    public boolean descontar(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a añadir debe ser mayor que 0.");
        }
        if (!estaDisponible(cantidad)) {
            return false;
        }
        this.stock -= cantidad;
        return true;
    }

    /**
     * Indica si el uso es REUTILIZABLE.
     *
     * @return {@code true} si el uso del objeto es {@link TUso#REUTILIZABLE}, {@code false} en caso contrario
     */
    public boolean esReutilizable() {
        return uso == TUso.REUTILIZABLE;
    }

    /**
     * Unidades perdidas tras una ejecución: todas si se gasta y, 
     * si es reutilizable, ninguna con éxito y cada una con un 25 % si fracasa.
     *
     * @param cantidad número de unidades utilizadas en la ejecución
     * @param exito {@code true} si la misión ha tenido éxito, {@code false} si ha fracasado
     * @param random generador aleatorio utilizado si el objeto es reutilizable y la misión fracasa
     * @return número de unidades perdidas tras la ejecución
     * @throws IllegalArgumentException si el objeto es reutilizable, la misión ha fracasado y el generador {@code random} es nulo
     */
    public int calcularUnidadesPerdidas(int cantidad, boolean exito, Random random) {
        
        //si el objeto es de tipo "se gasta" se pierden todos
        if (uso == TUso.SE_GASTA) {
            return cantidad; 
        }

        //si la mision tiene exito no se pierde ninguno
        if (exito) {
            return 0; 
        }

        if (random == null) {
            throw new IllegalArgumentException("El generador Random no puede ser nulo.");
        }

        //si la mision no tiene exito y el objeto no es de tipo "reutilizable" se calcula cuantos se pierden
        int perdidas = 0;
        for (int i = 0; i < cantidad; i++) {
            if (random.nextDouble() * 100.0 < PROB_PERDIDA_MATERIAL) { 
                perdidas++;
            }
        }
        return perdidas;
    }

    /**
     * Recupera el stock del objeto guardado en la partida. Se usa al cargar la partida.
     *
     * @param stock unidades guardadas en el almacén
     * @throws IllegalArgumentException si el stock es negativo
     */
    public void restaurar(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }
}