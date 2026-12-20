package main.model;

/**
 * Movimiento de dinero de la caja del Don, ya sea un ingreso o un gasto, que es inmutable y cuya constructora se encarga de validar que los gastos tengan importe negativo.
 *
 * @author Alejandro
 */
public class MovimientoCaja {
    private final int id;
    private final int momento;
    private final String concepto;
    private final long importe;
    private final TMovimiento tipo;

    /**
     * Crea un movimiento de caja comprobando antes que todos sus datos sean validos.
     *
     * @param id identificador incremental (mayor que 0)
     * @param momento hora de juego en la que se registra
     * @param concepto texto descriptivo del movimiento
     * @param importe cantidad del movimiento, que es positiva para las comisiones y negativa para los gastos
     * @param tipo tipo del movimiento
     * @throws IllegalArgumentException si el id no es mayor que 0, el momento es negativo o posterior a la hora actual, el concepto es nulo o vacio, el tipo es nulo, un gasto no tiene importe negativo o una comision tiene importe 0
     */
    MovimientoCaja(int id,int momento, String concepto, long importe, TMovimiento tipo) {
        if (id <= 0) {
            throw new IllegalArgumentException("El id del movimiento ha de ser mayor que 0");
        }
        if (momento < 0 || momento > Reloj.getInstance().horaActual()) {
            throw new IllegalArgumentException("El momento en el que se registra el movimiento no puede ser negativo ni posterior a la hora actual");
        }
        if (concepto == null || concepto.isBlank()) {
            throw new IllegalArgumentException("El concepto del movimiento no puede ser null o vacio");
        }
        switch (tipo) {
            case null -> {
                throw new IllegalArgumentException("El tipo no puede ser null");
            }
            case COMPRA, FICHAJE, FIANZA -> {
                if (importe >= 0) throw new IllegalArgumentException("Un gasto debe tener importe negativo");
            }
            case COMISION -> {
                if (importe == 0) throw new IllegalArgumentException("Una comision no puede ser 0");
            }
        }

        this.id = id;
        this.momento = momento;
        this.concepto = concepto;
        this.importe = importe;
        this.tipo = tipo;
    }

    /** Devuelve el identificador del movimiento. */
    public int getId() {
        return id;
    }

    /** Devuelve la hora de juego en la que se registro el movimiento. */
    public int getMomento() {
        return momento;
    }

    /** Devuelve el concepto del movimiento. */
    public String getConcepto() {
        return concepto;
    }

    /** Devuelve el importe del movimiento. */
    public long getImporte() {
        return importe;
    }

    /** Devuelve el tipo del movimiento. */
    public TMovimiento getTipo() {
        return tipo;
    }
}