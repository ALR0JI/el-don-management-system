
package main.uc;

import main.ctrl.FactoriaCtrl;
import main.ctrl.CtrlSecuaz;
import main.ctrl.CtrlCandidato;
import main.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Locale;

/**
 * Controlador de los casos de uso de Secuaces: alta, modificación, consulta y expulsión de secuaces,
 * pago de fianzas y fichaje y renovación del mercado de secuaces.
 *
 * @author Noa
 */
public class SecuacesUC {

    /** Número máximo de candidatos en oferta a la vez en el mercado de secuaces. */
    public static final int MAX_EN_OFERTA = 4;

    /** Devuelve el secuaz con el id indicado o lanza una excepción si no existe. */
    private Secuaz obtenerSecuaz(int idSecuaz) {
        Secuaz s = FactoriaCtrl.getInstance().getCtrlSecuaz().get(idSecuaz);
        if (s == null) throw new IllegalArgumentException("No existe ningún secuaz con id " + idSecuaz);
        return s;
    }

    /** Devuelve el candidato con el nombre indicado o lanza una excepción si no existe. */
    private Candidato obtenerCandidato(String nombreCandidato) {
        Candidato c = FactoriaCtrl.getInstance().getCtrlCandidato().get(nombreCandidato);
        if (c == null) throw new IllegalArgumentException("No existe ningún candidato con nombre " + nombreCandidato);
        return c;
    }

    /** Devuelve los candidatos que están en la oferta actual del mercado. */
    private static List<Candidato> candidatosEnOferta(){
        CtrlCandidato ctrlCandidato = FactoriaCtrl.getInstance().getCtrlCandidato();
        List<Candidato> candidatos = ctrlCandidato.all();
        List<Candidato> enOferta = new ArrayList<>();
        for(Candidato c: candidatos){
            if(c.isEnOferta()) enOferta.add(c);
        }
        return enOferta;
    }

    /** Convierte un texto en especialidad, sin distinguir mayúsculas, o lanza una excepción si no existe. */
    private TRol convertirRol(String especialidad) {
        if (especialidad == null) throw new IllegalArgumentException("La especialidad no puede ser nula");
        try {
            return TRol.valueOf(especialidad.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("No existe la especialidad " + especialidad);
        }
    }

    /** Convierte un texto en estado de secuaz o lanza una excepción si no existe. */
    private TEstadoSec convertirEstado(String estado) {
        if (estado == null) throw new IllegalArgumentException("El estado no puede ser nulo");
        try {
            return TEstadoSec.valueOf(estado);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("No existe el estado " + estado);
        }
    }

    /** Convierte un secuaz en una fila de texto {id, nombre, apodo, especialidad, estado}. */
    private String[] filaSecuaz(Secuaz s) {
        return new String[] {
            String.valueOf(s.getId()),
            s.getNombre(),
            s.getApodo() == null ? "" : s.getApodo(),
            s.getEspecialidad().name(),
            s.getEstado().name()
        };
    }

    /**
     * Da de alta un secuaz con un identificador nuevo en estado LIBRE.
     *
     * @param nombre nombre del secuaz
     * @param apodo apodo del secuaz (puede ser nulo)
     * @param especialidad nombre del rol en el que es especialista
     * @return identificador asignado al nuevo secuaz
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la especialidad es nula o no existe
     */
    public int añadirSecuaz(String nombre, String apodo, String especialidad) {
        CtrlSecuaz ctrlSecuaz = FactoriaCtrl.getInstance().getCtrlSecuaz();
        int nuevoId = ctrlSecuaz.siguienteId();
        Secuaz s = new Secuaz(nuevoId, nombre, apodo, convertirRol(especialidad));
        ctrlSecuaz.insertar(s);
        return nuevoId;
    }

    /**
     * Modifica el nombre y el apodo de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @param nombre nuevo nombre del secuaz
     * @param apodo nuevo apodo del secuaz (puede ser nulo)
     * @throws IllegalArgumentException si el secuaz no existe o el nombre es nulo o vacío
     */
    public void modificarSecuaz(int idSecuaz, String nombre, String apodo){
        Secuaz s = obtenerSecuaz(idSecuaz);
        s.setNombre(nombre);
        s.setApodo(apodo);
    }


    /**
     * Devuelve la ficha de un secuaz. Si no está detenido, la fianza y el tiempo restante de prisión valen 0.
     *
     * @param idSecuaz identificador del secuaz
     * @return fila de texto {id, nombre, apodo, especialidad, estado, dineroAcumulado, fianza, tiempoRestantePrision}
     * @throws IllegalArgumentException si el secuaz no existe
     */
    public String[] consultarSecuaz(int idSecuaz){
        Secuaz s = obtenerSecuaz(idSecuaz);
        String apodo = s.getApodo();
        if (apodo == null) apodo = "";
        int horaActual = Reloj.getInstance().horaActual();
        return new String[] {
            String.valueOf(s.getId()),
            s.getNombre(),
            apodo,
            s.getEspecialidad().name(),
            s.getEstado().name(),
            String.valueOf(s.getDineroAcumulado()),
            String.valueOf(s.getFianza()),
            String.valueOf(s.getTiempoRestantePrision(horaActual))
        };
    }

    /**
     * Expulsa a un secuaz. Solo se puede expulsar si está LIBRE.
     *
     * @param idSecuaz identificador del secuaz
     * @return {@code true} si estaba libre y ha sido expulsado, {@code false} en caso contrario
     * @throws IllegalArgumentException si el secuaz no existe
     */
    public boolean expulsar(int idSecuaz){
        Secuaz s = obtenerSecuaz(idSecuaz);
        return  s.expulsar();
    }

    /**
     * Paga la fianza de un secuaz detenido con la caja del Don, registrando el movimiento de tipo FIANZA,
     * y lo libera. Devuelve false si no hay caja suficiente.
     *
     * @param idSecuaz identificador del secuaz
     * @return {@code true} si se paga la fianza y el secuaz queda libre, {@code false} si no hay saldo suficiente en caja
     * @throws IllegalArgumentException si el secuaz no existe
     * @throws IllegalStateException si el secuaz no está DETENIDO
     */
    public boolean pagarFianza(int idSecuaz){
        Secuaz s = obtenerSecuaz(idSecuaz);
        if(s.getEstado() != TEstadoSec.DETENIDO) throw new IllegalStateException("El secuaz debe estar DETENIDO para pagarle la fianza");
        boolean exito = Don.getInstance().pagar(TMovimiento.FIANZA, s.getFianza(),"Fianza de " + s.getNombre());
        if(exito){
            s.liberar();
            return true;
        }
        else return false;
    }

    /**
     * Lista los secuaces filtrados por especialidad y por estados. Los dos filtros se pueden combinar
     * y el que no se indica se ignora. Por ejemplo, con especialidad nula y estados "LIBRE" y "OCUPADO"
     * se devuelven los libres y ocupados de cualquier especialidad.
     *
     * @param especialidad especialidad por la que filtrar, o {@code null} para no filtrar
     * @param estados estados por los que filtrar, o ninguno para no filtrar
     * @return lista de filas {id, nombre, apodo, especialidad, estado}
     * @throws IllegalArgumentException si la especialidad o alguno de los estados no existe
     */
    public List<String[]> listarSecuaces(String especialidad, String... estados){
        TRol rol = null;
        if (especialidad != null) rol = convertirRol(especialidad);

        List<TEstadoSec> estadosFiltro = new ArrayList<>();
        if (estados != null) {
            for (String e : estados) estadosFiltro.add(convertirEstado(e));
        }

        CtrlSecuaz ctrlSecuaz = FactoriaCtrl.getInstance().getCtrlSecuaz();
        List<String[]> resultado = new ArrayList<>();
        for(Secuaz s: ctrlSecuaz.all()){
            boolean cumpleRol = rol == null || s.getEspecialidad() == rol;
            boolean cumpleEstado = estadosFiltro.isEmpty() || estadosFiltro.contains(s.getEstado());
            if (cumpleRol && cumpleEstado) resultado.add(filaSecuaz(s));
        }
        return resultado;
    }

    /**
     * Lista los candidatos en oferta de una especialidad concreta.
     *
     * @param especialidad especialidad por la que filtrar
     * @return lista de filas {nombre, apodo, especialidad, precioFichaje}
     * @throws IllegalArgumentException si la especialidad es nula o no existe
     */
    public List<String[]> listarEnOfertaEspecialidad(String especialidad){
        if(especialidad == null) throw new IllegalArgumentException("La especialidad no puede ser nula");
        TRol rol = convertirRol(especialidad);

        List<String[]> enOfertaRol = new ArrayList<>();
        for(Candidato c: candidatosEnOferta()){
            if(c.getEspecialidad() == rol) {
                String[] fila = {
                    c.getNombre(),
                    c.getApodo() == null ? "" : c.getApodo(),
                    c.getEspecialidad().name(),
                    String.valueOf(c.getPrecioFichaje())
                };
                enOfertaRol.add(fila);
            }
        }
        return enOfertaRol;
    }

    /**
     * Lista todos los candidatos en oferta del mercado de secuaces.
     *
     * @return lista de filas {nombre, apodo, especialidad, precioFichaje}
     */
    public List<String[]> listarEnOferta(){
        List<String[]> enOferta = new ArrayList<>();
        for(Candidato c: candidatosEnOferta()){
            String[] fila = {
                c.getNombre(),
                c.getApodo() == null ? "" : c.getApodo(),
                c.getEspecialidad().name(),
                String.valueOf(c.getPrecioFichaje())
            };
            enOferta.add(fila);
        }
        return enOferta;
    }

    /**
     * Ficha a un candidato en oferta: paga su precio con la caja del Don, registrando el movimiento de tipo FICHAJE,
     * lo marca como fichado y crea un secuaz con un identificador nuevo y sus datos. Devuelve false si no hay caja suficiente.
     *
     * @param nombreCandidato nombre del candidato que se ficha
     * @return {@code true} si se ficha el candidato, {@code false} si no hay saldo suficiente en caja
     * @throws IllegalArgumentException si el candidato no existe
     * @throws IllegalStateException si el candidato no está en oferta
     */
    public boolean fichar(String nombreCandidato){
        Candidato candidato = obtenerCandidato(nombreCandidato);
        if(!candidato.isEnOferta()) throw new IllegalStateException("El candidato no esta en oferta");
        CtrlSecuaz ctrlSecuaz = FactoriaCtrl.getInstance().getCtrlSecuaz();
        int id = ctrlSecuaz.siguienteId();
        Secuaz secuaz = new Secuaz(id, nombreCandidato, candidato.getApodo(), candidato.getEspecialidad());
        boolean exito = Don.getInstance().pagar(TMovimiento.FICHAJE,candidato.getPrecioFichaje(),"Fichaje de " + nombreCandidato);
        if(!exito) return false;
        candidato.marcarFichado();
        ctrlSecuaz.insertar(secuaz);
        return true;
    }

    /**
     * Renueva el mercado de secuaces: retira de la oferta a todos los candidatos que no se han fichado
     * y pone en oferta hasta {@link #MAX_EN_OFERTA} candidatos elegidos al azar que todavía no se han fichado.
     */
    public static void renovarOferta(){
        List<Candidato> candidatosOferta = candidatosEnOferta();
        for(Candidato c : candidatosOferta){
            c.retirarDeOferta();
        }
        List<Candidato> candidatosElegibles = new ArrayList<>();
        CtrlCandidato ctrlCandidato = FactoriaCtrl.getInstance().getCtrlCandidato();
        List<Candidato> candidatos = ctrlCandidato.all();
        for(Candidato c :candidatos){
            if(c.esElegible()) candidatosElegibles.add(c);
        }
        Collections.shuffle(candidatosElegibles, Azar.getInstance());
        int cantidad = Math.min(MAX_EN_OFERTA, candidatosElegibles.size());

        for (int i = 0; i < cantidad; i++) {
            candidatosElegibles.get(i).ponerEnOferta();
        }
    }


}
