package main.model;


/**
 * Cantidad de un objeto que necesita una misión para ejecutarse.
 *
 * @author Adrià
 */
public class RequisitoMaterial {
    private final Mision mision;
    private final Objeto objeto;
    private int cantidad;

    /**
     * Crea un requisito de material indicando la misión, el objeto necesario y la cantidad requerida.
     *
     * @param mision misión que necesita el objeto
     * @param objeto artículo requerido del mercado negro
     * @param cantidad unidades necesarias (mayor que 0)
     * @throws IllegalArgumentException si la misión o el objeto son nulos, o la cantidad no es mayor que 0
     */
    public RequisitoMaterial(Mision mision, Objeto objeto, int cantidad) {
        if (mision == null) {
            throw new IllegalArgumentException("La misión no puede ser nula.");
        }
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad tiene que ser mayor que 0."); 
        }

        this.mision = mision;
        this.objeto = objeto;
        this.cantidad = cantidad;
    }

    //getters
    /** Devuelve la misión a la que pertenece el requisito de material. */
    public Mision getMision() {
        return mision;
    }

    /** Devuelve el objeto requerido. */
    public Objeto getObjeto() {
        return objeto;
    }

    /** Devuelve las unidades necesarias del objeto. */
    public int getCantidad() {
        return cantidad;
    }

    /** Modifica la cantidad de unidades necesarias del objeto. */
    public void setCantidad(int cantidad) {
        if (mision.tieneEjecuciones()) {
            throw new IllegalStateException("No se puede modificar un requisito material de una misión ya ejecutada."); 
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }
        this.cantidad = cantidad;
    }

    /**
     * Indica si hay stock suficiente del objeto.
     *
     * @return {@code true} si hay stock suficiente en el almacén para cubrir la cantidad requerida, {@code false} en caso contrario
     */
    public boolean esSuficienteEnAlmacen(){
        return objeto.estaDisponible(cantidad);
    }

    /**
     * Unidades que faltan para cubrir la cantidad (0 si sobra stock).
     *
     * @return número de unidades que faltan para alcanzar la cantidad requerida, o 0 si hay stock suficiente
     */
    public int unidadesFaltantes(){
        int cant = cantidad - objeto.getStock();
        if(cant < 0){
            return 0; //si ya hay mas stock q el necesario devuelve 0
        }
        else{
            return cant;
        }
    }
}