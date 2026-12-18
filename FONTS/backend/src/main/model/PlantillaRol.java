package main.model;

/**
 * Línea de la plantilla de una misión: cuántos secuaces de un rol necesita. 
 * La cantidad no se puede cambiar si la misión ya tiene ejecuciones. Actúa como una tupla.
 *
 * @author Adrià
 */
public class PlantillaRol{
    private final Mision mision; //nunca se pueden cambiar por eso el final
    private final TRol rol;
    private int cantidad;

    /**
     * Crea una línea de plantilla indicando la misión, el rol requerido y el número de secuaces necesario.
     *
     * @param mision misión a la que pertenece esta línea de plantilla
     * @param rol rol requerido
     * @param cantidad número de secuaces de ese rol (mayor que 0)
     * @throws IllegalArgumentException si la misión o el rol son nulos, o la cantidad no es mayor que 0
     */
    public PlantillaRol(Mision mision, TRol rol, int cantidad){
        if(mision == null){
            throw new IllegalArgumentException("Mision no puede ser null.");
        }
        
        if(rol == null){
            throw new IllegalArgumentException("Rol no puede ser null.");
        }

        if(cantidad<=0){
            throw new IllegalArgumentException("La cantidad ha de ser mayor que 0.");
        }

        this.mision = mision;
        this.rol = rol;
        this.cantidad = cantidad;
    }

    //getters
    /** Devuelve la misión a la que pertenece la línea de plantilla. */
    public Mision getMision(){
        return mision;
    }

    /** Devuelve el rol requerido. */
    public TRol getRol(){
        return rol;
    }

    /** Devuelve el número de secuaces requeridos para el rol. */
    public int getCantidad(){
        return cantidad;
    }
    
    /** Modifica la cantidad de secuaces requeridos para el rol. */
    public void setCantidad(int cantidad){
        if(mision.tieneEjecuciones()){
            throw new IllegalStateException("No se puede modifical la cantidad de una mision ya ejecutada.");
        }

        if(cantidad<=0){
            throw new IllegalArgumentException("La cantidad ha de ser mayor que 0.");
        }
        this.cantidad = cantidad;
    }
}