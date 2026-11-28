package main.uc;

import main.ctrl.CtrlObjeto;
import main.ctrl.FactoriaCtrl;
import main.model.Don;
import main.model.MercadoNegro;
import main.model.Objeto;
import main.model.TCategoria;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Adrià
 */
public class MercadoNegroUC {

    private final CtrlObjeto ctrlObjeto;

    public MercadoNegroUC() {
        this.ctrlObjeto = FactoriaCtrl.getInstance().getCtrlObjeto();
    }

    //constructor manual 
    public MercadoNegroUC(CtrlObjeto ctrlObjeto) {
        if (ctrlObjeto == null) {
            throw new IllegalArgumentException("El controlador de objetos no puede ser nulo.");
        }
        this.ctrlObjeto = ctrlObjeto;
    }
    
    // obtiene el objeto pasandole el nombre
    private Objeto obtenerObjeto(String nombreObjeto) {
        if (nombreObjeto == null || nombreObjeto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del objeto no puede ser nulo ni estar vacío.");
        }
        Objeto obj = ctrlObjeto.get(nombreObjeto);
        if (obj == null) {
            throw new IllegalArgumentException("No existe ningún objeto con el nombre: " + nombreObjeto);
        }
        return obj;
    }

    //obtiene la categoria pasandole el nombre
    private TCategoria convertirCategoria(String categoriaStr) {
        if (categoriaStr == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula.");
        }
        try {
            return TCategoria.valueOf(categoriaStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("No existe la categoría: " + categoriaStr);
        }
    }

    //devuelve el objeto como un string {nombre, descripcion, precio, uso, categoria, stock}
    private String[] filaObjeto(Objeto o) {
        return new String[] {
            o.getNombre(),
            o.getDescripcion(),
            String.valueOf(o.getPrecio()),
            o.getUso().name(),
            o.getCategoria().name(),
            String.valueOf(o.getStock())
        };
    }

    //devuelve los objetos del mercado negro de una categoria
    public List<String[]> consultarMercadoNegro(String categoriaStr) {
        TCategoria filtro = null;
        if (categoriaStr != null && !categoriaStr.trim().isEmpty()) {
            filtro = convertirCategoria(categoriaStr);
        }

        List<String[]> filas = new ArrayList<>();
        for (Objeto o : ctrlObjeto.all()) {
            if (filtro == null || o.getCategoria() == filtro) {
                filas.add(filaObjeto(o));
            }
        }
        return filas;
    }

    //consulta un objeto en especifico
    public String[] consultarArticulo(String nombreObjeto) {
        Objeto obj = obtenerObjeto(nombreObjeto);
        return filaObjeto(obj);
    }

    public long previsualizarCoste(String nombreObjeto, int cantidad) {
        Objeto obj = obtenerObjeto(nombreObjeto);
        return MercadoNegro.calcularCoste(obj, cantidad);
    }

    //compra el articulo
    public boolean pagarArticulo(String nombreObjeto, int cantidad) {
        Objeto obj = obtenerObjeto(nombreObjeto);
        return MercadoNegro.comprar(Don.getInstance(), obj, cantidad);
    }
}