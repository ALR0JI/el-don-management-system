package main.model;

/**
 * Operaciones de compra unitaria de artículos del catálogo del mercado negro contra la caja del Don.
 *
 * @author Adrià
 */
public class MercadoNegro {

    /**
     * Calcula el coste total de comprar una cantidad positiva de unidades de un artículo.
     *
     * @param objeto objeto que se quiere comprar
     * @param cantidad número de unidades que se quieren comprar
     * @return coste total de las unidades
     * @throws IllegalArgumentException si el objeto es nulo o la cantidad no es mayor que 0
     */
    public static long calcularCoste(Objeto objeto, int cantidad) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }
        return objeto.getPrecio() * cantidad;
    }

    /**
     * Realiza el pago del coste total en la caja del Don registrando el movimiento de tipo COMPRA 
     * y añade las unidades al stock del objeto. Devuelve false si no hay saldo suficiente.
     *
     * @param don Don que paga la compra
     * @param objeto objeto que se añade al inventario
     * @param cantidad número de unidades que se quieren comprar
     * @return {@code true} si la compra se realiza, {@code false} si no hay saldo suficiente
     * @throws IllegalArgumentException si el Don o el objeto son nulos, o la cantidad no es mayor que 0
     */
    public static boolean comprar(Don don, Objeto objeto, int cantidad) {
        if (don == null) {
            throw new IllegalArgumentException("El Don no puede ser nulo.");
        }
        long costeTotal = calcularCoste(objeto, cantidad);
        if (!don.pagar(TMovimiento.COMPRA, costeTotal, "Compra de " + cantidad + "x " + objeto.getNombre())) {
            return false;
        }
        objeto.añadir(cantidad);
        return true;
    }
}