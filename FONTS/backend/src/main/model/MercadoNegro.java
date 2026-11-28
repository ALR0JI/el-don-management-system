package main.model;

/**
 * @author Adrià
 */
public class MercadoNegro {

    public static long calcularCoste(Objeto objeto, int cantidad) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }
        return objeto.getPrecio() * cantidad;
    }

    //devuelve false si el Don no tiene suficiente dinero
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