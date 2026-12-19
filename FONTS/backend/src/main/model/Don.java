package main.model;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Alejandro
 */
public class Don {
    /**
     * Se entiende que no es necesario que Don se lleve una comision minima en caso que los roles con los que
     * se ejecute la mision sumen en comisiones mas de un 80%. Se mantiene el atributo porque lo pone el enunciado
     * y por si se implementara en un futuro.
     */
    public static final double COMISION_MINIMA_DON = 20;
    private static Don instance;

    private String nombre;
    private long caja;
    private final List<MovimientoCaja> movimientos = new ArrayList<>();


    private Don() {
        nombre = "Don";
        caja = 0;
    }

    public static Don getInstance() {
        if (instance == null) instance = new Don();
        return instance;
    }

    public String getNombre() {
        return nombre;
    }

    public long getCaja() {
        return caja;
    }

    public List<MovimientoCaja> getMovimientos() {
        return List.copyOf(movimientos);
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser null o vacio");
        }
        this.nombre = nombre;
    }

    public boolean puedePagar(long importe) {
        return importe > 0 && importe <= caja;
    }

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

    public void registrarComision(long importe, String concepto) {
        if (importe != 0) registrarMovimiento(TMovimiento.COMISION, importe, concepto);
    }

    private MovimientoCaja registrarMovimiento(TMovimiento tipo, long importe, String concepto) {
        // ALEJANDRO: No hace falta comprobar los parametros ya que la propia constructora ya lo hace
        MovimientoCaja mc = new MovimientoCaja(siguienteIdMovimiento(), Reloj.getInstance().horaActual(), concepto, importe, tipo);
        movimientos.add(mc);
        caja += importe;
        return mc;
    }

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

    private int siguienteIdMovimiento() {
        return movimientos.size() + 1;
    }

    public static void reiniciar() {
        instance = null;
    }

    public static void restaurar(String nombre, long caja) {
        Don don = new Don();
        don.setNombre(nombre);
        don.caja = caja;
        instance = don;
    }

    // No modifica la caja porque ya se ha restaurado con su valor guardado
    public void restaurarMovimiento(int id, int momento, TMovimiento tipo, long importe, String concepto) {
        if (id != siguienteIdMovimiento()) {
            throw new IllegalArgumentException("El movimiento " + id + " no es el siguiente. Se esperaba el " + siguienteIdMovimiento());
        }
        movimientos.add(new MovimientoCaja(id, momento, concepto, importe, tipo));
    }
}



