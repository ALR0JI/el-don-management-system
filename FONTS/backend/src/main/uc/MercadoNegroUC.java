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
 * Controlador de los casos de uso de Mercado negro: consulta del catálogo, detalle de artículos, 
 * previsualización de costes y compra de material.
 *
 * @author Adrià
 */
public class MercadoNegroUC {

    private final CtrlObjeto ctrlObjeto;

    /**
     * Crea el controlador obteniendo el almacén de objetos de FactoriaCtrl.
     */
    public MercadoNegroUC() {
        this.ctrlObjeto = FactoriaCtrl.getInstance().getCtrlObjeto();
    }

    /**
     * Crea el controlador utilizando el almacén de objetos indicado.
     *
     * @param ctrlObjeto almacén de objetos
     * @throws IllegalArgumentException si el controlador de objetos es nulo
     */
    public MercadoNegroUC(CtrlObjeto ctrlObjeto) {
        if (ctrlObjeto == null) {
            throw new IllegalArgumentException("El controlador de objetos no puede ser nulo.");
        }
        this.ctrlObjeto = ctrlObjeto;
    }
    
    /** Busca el objeto por su nombre o lanza una excepción si no es válido o no existe. */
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

    /** Convierte un texto en categoría de objeto, sin distinguir mayúsculas. */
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

    /** Convierte un objeto en una fila de texto {nombre, descripción, precio, uso, categoría, stock}. */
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

    /**
     * Lista los objetos del mercado negro (filtrados por categoría si se indica).
     *
     * @param categoriaStr categoría por la que filtrar, o {@code null} o vacío para listar todos
     * @return lista de filas {nombre, descripción, precio, uso, categoría, stock}
     * @throws IllegalArgumentException si la categoría indicada no existe
     */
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

    /**
     * Devuelve {nombre, descripción, precio, uso, categoría, stock} de un artículo.
     *
     * @param nombreObjeto nombre del artículo que se consulta
     * @return fila de texto {nombre, descripción, precio, uso, categoría, stock}
     * @throws IllegalArgumentException si el nombre del objeto es nulo, vacío o no existe
     */
    public String[] consultarArticulo(String nombreObjeto) {
        Objeto obj = obtenerObjeto(nombreObjeto);
        return filaObjeto(obj);
    }

    /**
     * Calcula el coste total de comprar una cantidad de unidades de un artículo sin realizar la compra.
     *
     * @param nombreObjeto nombre del artículo
     * @param cantidad número de unidades que se quieren consultar
     * @return coste total de las unidades indicadas
     * @throws IllegalArgumentException si el nombre del objeto es nulo, vacío o no existe, o la cantidad no es mayor que 0
     */
    public long previsualizarCoste(String nombreObjeto, int cantidad) {
        Objeto obj = obtenerObjeto(nombreObjeto);
        return MercadoNegro.calcularCoste(obj, cantidad);
    }

    /**
     * Paga la compra de un artículo con la caja del Don, registrando el movimiento de tipo COMPRA, y añade las unidades al stock del objeto. Devuelve false si no hay caja suficiente.
     *
     * @param nombreObjeto nombre del artículo que se compra
     * @param cantidad número de unidades que se compran
     * @return {@code true} si la compra se realiza, {@code false} si no hay saldo suficiente en caja
     * @throws IllegalArgumentException si el nombre del objeto es nulo, vacío o no existe, o la cantidad no es mayor que 0
     */
    public boolean pagarArticulo(String nombreObjeto, int cantidad) {
        Objeto obj = obtenerObjeto(nombreObjeto);
        return MercadoNegro.comprar(Don.getInstance(), obj, cantidad);
    }
}