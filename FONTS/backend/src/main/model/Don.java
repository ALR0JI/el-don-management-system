package main.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa al jefe de la organizacion y su caja, y como es la unica instancia del sistema (singleton) se encarga de guardar todos los movimientos de dinero.
 *
 * @author Alejandro
 */
public class Don {
    /**
     * Porcentaje minimo del botin reservado al Don, que se ha añadido porque el enunciado lo requiere aunque a efectos
     * practicos no se utiliza, ya que se ha asumido que, en caso de que la suma de comisiones de los secuaces supere
     * el 80 %, ha de ser el propio Don quien asuma el coste extra (aunque supere el 100 %).
     */
    public static final double COMISION_MINIMA_DON = 20;
    private static Don instance;

    private String nombre;
    private long caja;
    private final List<MovimientoCaja> movimientos = new ArrayList<>();


    /** Crea el Don con el nombre por defecto ("Don") y la caja vacia. */
    private Don() {
        nombre = "Don";
        caja = 0;
    }

    /**
     * Devuelve la instancia unica del Don y la crea en caso de que todavia no exista.
     *
     * @return instancia unica del Don
     */
    public static Don getInstance() {
        if (instance == null) instance = new Don();
        return instance;
    }

    /** Devuelve el nombre del Don. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve el dinero disponible en la caja. */
    public long getCaja() {
        return caja;
    }

    /** Devuelve una copia no modificable de todos los movimientos de la caja. */
    public List<MovimientoCaja> getMovimientos() {
        return List.copyOf(movimientos);
    }

    /** Modifica el nombre del Don. */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser null o vacio");
        }
        this.nombre = nombre;
    }

    /**
     * Indica si el importe es positivo y ademas no supera el dinero disponible en la caja.
     *
     * @param importe cantidad que se quiere pagar
     * @return {@code true} si el importe es mayor que 0 y no supera la caja, {@code false} en caso contrario
     */
    public boolean puedePagar(long importe) {
        return importe > 0 && importe <= caja;
    }

    /**
     * Registra un gasto de tipo COMPRA, FICHAJE o FIANZA y resta su importe de la caja, siempre que haya dinero suficiente para pagarlo.
     *
     * @param tipo tipo del gasto
     * @param importe cantidad a pagar (mayor que 0)
     * @param concepto texto descriptivo del movimiento
     * @return {@code true} si se ha pagado, {@code false} si no hay dinero suficiente
     * @throws IllegalArgumentException si el tipo no es COMPRA, FICHAJE o FIANZA, o si el importe no es mayor que 0
     */
    public boolean pagar(TMovimiento tipo, long importe, String concepto) {
        if (tipo != TMovimiento.COMPRA && tipo != TMovimiento.FIANZA && tipo != TMovimiento.FICHAJE) {
            throw new IllegalArgumentException("El tipo de pago solo puede ser COMPRA, FICHAJE o FIANZA");
        }
        if (importe <= 0) {
            throw new IllegalArgumentException("El importe debe ser mayor que 0");
        }
        if (!puedePagar(importe)) {
            return false;
        }

        registrarMovimiento(tipo, -importe, concepto);
        return true;
    }

    /**
     * Registra el ingreso de la comision del Don tras una mision con exito, aunque si el importe es 0 no llega a registrar ningun movimiento.
     *
     * @param importe comision del Don
     * @param concepto texto descriptivo del movimiento
     */
    public void registrarComision(long importe, String concepto) {
        if (importe != 0) registrarMovimiento(TMovimiento.COMISION, importe, concepto);
    }

    /** Crea el movimiento con el siguiente id y la hora actual del Reloj, lo guarda en la lista y actualiza la caja con su importe. */
    private MovimientoCaja registrarMovimiento(TMovimiento tipo, long importe, String concepto) {
        // ALEJANDRO: No hace falta comprobar los parametros ya que la propia constructora ya lo hace
        MovimientoCaja mc = new MovimientoCaja(siguienteIdMovimiento(), Reloj.getInstance().horaActual(), concepto, importe, tipo);
        movimientos.add(mc);
        caja += importe;
        return mc;
    }

    /**
     * Devuelve todos los movimientos que pertenecen a un tipo concreto.
     *
     * @param tipo tipo de movimiento que se busca
     * @return lista con los movimientos de ese tipo
     * @throws IllegalArgumentException si el tipo es nulo
     */
    public List<MovimientoCaja> movimientosPorTipo(TMovimiento tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo no puede ser null");
        }

        List<MovimientoCaja> movimientosTipo = new ArrayList<>();
        for (MovimientoCaja m : movimientos) {
            if (m.getTipo() == tipo) movimientosTipo.add(m);
        }
        return movimientosTipo;
    }

    /** Devuelve el id incremental que le corresponde al siguiente movimiento. */
    private int siguienteIdMovimiento() {
        return movimientos.size() + 1;
    }

    /** Elimina la instancia para poder empezar de cero (se usa en los tests). */
    public static void reiniciar() {
        instance = null;
    }

    /**
     * Sustituye la instancia por un Don con el nombre y la caja indicados, y se usa al cargar una partida guardada.
     *
     * @param nombre nombre del Don
     * @param caja dinero guardado en la caja
     * @throws IllegalArgumentException si el nombre es nulo o vacio
     */
    public static void restaurar(String nombre, long caja) {
        Don don = new Don();
        don.setNombre(nombre);
        don.caja = caja;
        instance = don;
    }

    /**
     * Añade un movimiento guardado a la lista sin modificar la caja, ya que esta se restaura directamente con su valor guardado al cargar la partida.
     *
     * @param id identificador del movimiento, que ha de ser el siguiente
     * @param momento hora de juego en la que se registro
     * @param tipo tipo del movimiento
     * @param importe cantidad del movimiento
     * @param concepto texto descriptivo del movimiento
     * @throws IllegalArgumentException si el id no es el siguiente o si los datos del movimiento no son validos
     */
    // No modifica la caja porque ya se ha restaurado con su valor guardado
    public void restaurarMovimiento(int id, int momento, TMovimiento tipo, long importe, String concepto) {
        if (id != siguienteIdMovimiento()) {
            throw new IllegalArgumentException("El movimiento " + id + " no es el siguiente. Se esperaba el " + siguienteIdMovimiento());
        }
        movimientos.add(new MovimientoCaja(id, momento, concepto, importe, tipo));
    }
}



