package main.uc;

import main.model.*;
import main.ctrl.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador de los casos de uso de Misiones: alta, edición, baja y consulta.
 *
 * @author Adrià
 */
public class MisionesUC{
    private final CtrlMision ctrlMision;
    private final CtrlObjeto ctrlObjeto;

    /**
     * Crea el controlador obteniendo los almacenes de misiones y objetos de FactoriaCtrl.
     */
    public MisionesUC() {
        this.ctrlMision = FactoriaCtrl.getInstance().getCtrlMision(); 
        this.ctrlObjeto = FactoriaCtrl.getInstance().getCtrlObjeto(); 
    }

    /**
     * Crea el controlador utilizando los almacenes de misiones y objetos indicados.
     *
     * @param ctrlMision almacén de misiones
     * @param ctrlObjeto almacén de objetos
     */
    public MisionesUC(CtrlMision ctrlMision, CtrlObjeto ctrlObjeto) {
        this.ctrlMision = ctrlMision;
        this.ctrlObjeto = ctrlObjeto;
    }

    /** Busca la misión con el nombre en clave indicado o lanza una excepción si no existe. */
    private Mision obtenerMision(String nombreClave) {
        Mision m = ctrlMision.get(nombreClave);
        if (m == null) {
            throw new IllegalArgumentException("No existe ninguna misión con el nombre clave: " + nombreClave);
        }
        return m;
    }

    /** Convierte un texto en rol, sin distinguir mayúsculas. */
    private TRol convertirRol(String rolStr) {
        if (rolStr == null) {
            throw new IllegalArgumentException("El rol no puede ser nulo");
        }
        try {
            return TRol.valueOf(rolStr.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("No existe el rol: " + rolStr);
        }
    }

    /** Convierte un texto en estado. */
    private TEstado convertirEstado(String estadoStr) {
        if (estadoStr == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        try {
            return TEstado.valueOf(estadoStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("No existe el estado: " + estadoStr);
        }
    }

    /** Convierte una misión en fila de texto. */
    private String[] stringsMision(Mision m) {
        String[] resultado = new String[6];
        resultado[0] = m.getNombreClave();
        
        if(m.getUbicacion() != null){
            resultado[1] = m.getUbicacion();
        }else{
            resultado[1] = "";
        }

        resultado[2] = String.valueOf(m.getBotin());

        resultado[3] = String.valueOf(m.getProbFracaso());

        if(String.valueOf(m.getDuracion()) != null){
            resultado[4] = String.valueOf(m.getDuracion());
        }else{
            resultado[4] = "";
        }

        if(m.getEstado() != null){
            resultado[5] = m.getEstado().name();
        }else{
            resultado[5] = "";
        }

        return resultado;
    }

    /**
     * Crea una misión con su plantilla, prerrequisitos y material.
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion ubicación del golpe (opcional)
     * @param botin botín que se obtiene si la misión tiene éxito
     * @param probFracaso probabilidad de fracaso k (%) con la plantilla óptima (0 - 100)
     * @param duracion horas de juego que tarda una ejecución, o {@code null} para usar la duración por defecto
     * @param plantilla cantidad de secuaces requerida para cada rol
     * @param prerrequisitos nombres en clave de las misiones prerrequisito
     * @param material cantidad requerida de cada objeto del mercado negro
     * @throws IllegalArgumentException si ya existe una misión con ese nombre clave, algún rol, prerrequisito u objeto no existe, o alguno de los datos de la misión, la plantilla, los prerrequisitos o el material no es válido
     */
    public void crearMision(String nombreClave, String ubicacion, long botin, double probFracaso,
                            Integer duracion, Map<String, Integer> plantilla,
                            List<String> prerrequisitos, Map<String, Integer> material) {

        if (ctrlMision.exists(nombreClave)) {
            throw new IllegalArgumentException("Ya existe una misión con el nombre clave: " + nombreClave); 
        }

        //pasar el mapa de srtings a TRol
        Map<TRol, Integer> plantillaRoles = new HashMap<>();
        if (plantilla != null) {
            for (Map.Entry<String, Integer> entry : plantilla.entrySet()) {
                TRol rol = convertirRol(entry.getKey());
                plantillaRoles.put(rol, entry.getValue());
            }
        }

        List<Mision> misionesPrerrequisito = new ArrayList<>();
        if (prerrequisitos != null) {
            for (String prereqNombre : prerrequisitos) {
                Mision prereq = obtenerMision(prereqNombre);
                misionesPrerrequisito.add(prereq);
            }
        }

        Map<Objeto, Integer> requisitosObjeto = new HashMap<>();
        if (material != null) {
            for (Map.Entry<String, Integer> entry : material.entrySet()) {
                Objeto obj = ctrlObjeto.get(entry.getKey());
                if (obj == null) {
                    throw new IllegalArgumentException("No existe el objeto: " + entry.getKey()); 
                }
                requisitosObjeto.put(obj, entry.getValue());
            }
        }

        Mision mision = new Mision(nombreClave, ubicacion, botin, probFracaso, duracion, plantillaRoles);

        try {
            for (Mision prereq : misionesPrerrequisito) {
                mision.añadirPrerrequisito(prereq);
            }

            for (Map.Entry<Objeto, Integer> entry : requisitosObjeto.entrySet()) {
                mision.añadirRequisitoMaterial(entry.getKey(), entry.getValue());
            }

            ctrlMision.insertar(mision);
        } catch (RuntimeException e) { // Si algo falla durnate la creacion de la mision se deshacen los enlaces
            mision.desvincular();
            throw e;
        }


    }

    /**
     * Modifica los datos básicos (duración 12 si es null).
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion nueva ubicación del golpe (opcional)
     * @param botin nuevo botín de la misión
     * @param probFracaso nueva probabilidad de fracaso k (%) con la plantilla óptima (0 - 100)
     * @param duracion nueva duración en horas de juego, o {@code null} para establecer 12
     * @throws IllegalArgumentException si la misión no existe o alguno de los nuevos parámetros no es válido
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void modificarMision(String nombreClave, String ubicacion, long botin, double probFracaso, Integer duracion) {
        Mision mision = obtenerMision(nombreClave);
        mision.setUbicacion(ubicacion); 
        mision.setBotin(botin); 
        mision.setProbFracaso(probFracaso); 
        if(duracion != null){
            mision.setDuracion(duracion); 
        } else{
            mision.setDuracion(12);
        }
    }
    
    /**
     * Desvincula la misión y la borra del almacén.
     *
     * @param nombreClave nombre en clave de la misión
     * @throws IllegalArgumentException si la misión no existe
     * @throws IllegalStateException si hay otras misiones que dependen de ella o si ya tiene ejecuciones registradas
     */
    public void eliminarMision(String nombreClave) {
        Mision mision = obtenerMision(nombreClave);
        mision.desvincular(); //lanza excepción si tiene dependientes o ejecuciones 
        ctrlMision.eliminar(nombreClave); 
    }

    /**
     * Añade una dependencia.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombrePrerrequisito nombre en clave de la misión que se añade como prerrequisito
     * @throws IllegalArgumentException si alguna de las misiones no existe, es la propia misión, ya es un prerrequisito o se crearía un ciclo de dependencias
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void añadirPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        Mision mision = obtenerMision(nombreClave);
        Mision prereq = obtenerMision(nombrePrerrequisito);
        mision.añadirPrerrequisito(prereq); 
    }

    /**
     * Quita una dependencia.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombrePrerrequisito nombre en clave del prerrequisito que se elimina
     * @throws IllegalArgumentException si alguna de las misiones no existe o no es un prerrequisito directo
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void eliminarPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        Mision mision = obtenerMision(nombreClave);
        Mision prereq = obtenerMision(nombrePrerrequisito);
        mision.eliminarPrerrequisito(prereq); 
    }

    /**
     * Cambia la cantidad de un rol o lo añade a la plantilla.
     *
     * @param nombreClave nombre en clave de la misión
     * @param rolStr nombre del rol
     * @param cantidad número de secuaces requeridos para ese rol
     * @throws IllegalArgumentException si la misión o el rol no existen, o la cantidad no es mayor que 0
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void definirRolPlantilla(String nombreClave, String rolStr, int cantidad) {
        Mision mision = obtenerMision(nombreClave);
        TRol rol = convertirRol(rolStr);
        boolean encontrado = false;
        for (PlantillaRol p : mision.getPlantillasRol()) {
            if (p.getRol() == rol) {
                p.setCantidad(cantidad); 
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            mision.añadirPlantillaRol(rol, cantidad); 
        }
    }

    /**
     * Quita un rol de la plantilla.
     *
     * @param nombreClave nombre en clave de la misión
     * @param rolStr nombre del rol que se elimina
     * @throws IllegalArgumentException si la misión o el rol no existen, es CONDUCTOR o no forma parte de la plantilla
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void eliminarRolPlantilla(String nombreClave, String rolStr) {
        Mision mision = obtenerMision(nombreClave);
        TRol rol = convertirRol(rolStr);
        mision.eliminarPlantillaRol(rol); 
    }

    /**
     * Cambia la cantidad de un requisito de material o lo añade.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombreObjeto nombre del objeto requerido
     * @param cantidad unidades necesarias del objeto
     * @throws IllegalArgumentException si la misión o el objeto no existen, o la cantidad no es mayor que 0
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void definirMaterial(String nombreClave, String nombreObjeto, int cantidad) {
        Mision mision = obtenerMision(nombreClave);
        Objeto objeto = ctrlObjeto.get(nombreObjeto);
        if (objeto == null) {
            throw new IllegalArgumentException("No existe el objeto: " + nombreObjeto);
        }

        boolean encontrado = false;
        for (RequisitoMaterial rm : mision.getRequisitosMateriales()) {
            if (rm.getObjeto().getNombre().equals(nombreObjeto)) {
                rm.setCantidad(cantidad); 
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            mision.añadirRequisitoMaterial(objeto, cantidad); 
        }
    }

    /**
     * Quita un requisito de material.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombreObjeto nombre del objeto cuyo requisito se elimina
     * @throws IllegalArgumentException si la misión o el objeto no existen, o el objeto no forma parte de los requisitos de material
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void eliminarMaterial(String nombreClave, String nombreObjeto) {
        Mision mision = obtenerMision(nombreClave);
        Objeto objeto = ctrlObjeto.get(nombreObjeto);
        if (objeto == null) {
            throw new IllegalArgumentException("No existe el objeto: " + nombreObjeto);
        }
        mision.eliminarRequisitoMaterial(objeto); 
    }

    /**
     * Devuelve {nombreClave, ubicación, botín, probFracaso, duración, estado} (auxiliar).
     *
     * @param nombreClave nombre en clave de la misión
     * @return fila de texto {nombreClave, ubicación, botín, probFracaso, duración, estado}
     * @throws IllegalArgumentException si la misión no existe
     */
    public String[] consultarMision(String nombreClave) {
        Mision mision = obtenerMision(nombreClave);
        return stringsMision(mision);
    }

    /**
     * Devuelve los detalles de la misión en cuatro vectores de texto: plantilla ({rol, cantidad, ...}), 
     * material ({objeto, necesario, enStock, ...}), prerrequisitos y dependientes.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista con los cuatro vectores de detalle de la misión
     * @throws IllegalArgumentException si la misión no existe
     */
    public List<String[]> consultarDetallesMision(String nombreClave) {
        Mision mision = obtenerMision(nombreClave);

        List<PlantillaRol> plantillas = mision.getPlantillasRol();
        String[] vecPlantilla = new String[plantillas.size() * 2]; //se multiplica por 2 pq por cada rol es rol + cantidad
        int i = 0;
        for (PlantillaRol pr : plantillas) {
            vecPlantilla[i++] = pr.getRol().name();
            vecPlantilla[i++] = String.valueOf(pr.getCantidad());
        }

        List<RequisitoMaterial> materiales = mision.getRequisitosMateriales();
        String[] vecMaterial = new String[materiales.size() * 3];   // se multiplica por 3 pq por cada material es nombre, 
                                                                    // lo q hace falta y el stock
        i = 0;
        for (RequisitoMaterial rm : materiales) {
            vecMaterial[i++] = rm.getObjeto().getNombre();
            vecMaterial[i++] = String.valueOf(rm.getCantidad());
            vecMaterial[i++] = String.valueOf(rm.getObjeto().getStock());
        }

        List<Mision> prereqs = mision.getPrerrequisitos();
        String[] vecPrereqs = new String[prereqs.size()];
        for (int j = 0; j < prereqs.size(); j++) {
            vecPrereqs[j] = prereqs.get(j).getNombreClave();
        }

        List<Mision> deps = mision.getDependientes();
        String[] vecDeps = new String[deps.size()];
        for (int j = 0; j < deps.size(); j++) {
            vecDeps[j] = deps.get(j).getNombreClave();
        }

        List<String[]> detalles = new ArrayList<>(4);
        detalles.add(vecPlantilla);
        detalles.add(vecMaterial);
        detalles.add(vecPrereqs);
        detalles.add(vecDeps);
        return detalles;
    }

    /**
     * Devuelve el coste total del material que falta para ejecutar la misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return coste total del material faltante según el stock actual
     * @throws IllegalArgumentException si la misión no existe
     */
    public long consultarCosteMaterialFaltante(String nombreClave) {
        Mision mision = obtenerMision(nombreClave);
        return mision.costeMaterialFaltante();
    }

    /**
     * Lista las misiones (filtradas por estado si se indica) ordenadas por botín descendente.
     *
     * @param estadoStr estado por el que filtrar, o {@code null} o vacío para listar todas
     * @return lista de filas {nombreClave, ubicación, botín, probFracaso, duración, estado} ordenadas por botín de mayor a menor
     * @throws IllegalArgumentException si el estado indicado no existe
     */
    public List<String[]> listarMisiones(String estadoStr) {
        TEstado estadoFiltro = null;
        if (estadoStr != null && !estadoStr.trim().isEmpty()) {
            estadoFiltro = convertirEstado(estadoStr);
        }

        List<Mision> todas = ctrlMision.all();
        List<Mision> resultado = new ArrayList<>();

        for (Mision m : todas) {
            if (estadoFiltro == null || m.getEstado() == estadoFiltro) {
                resultado.add(m);
            }
        }

        //ordenar por botín de mayor a menor
        resultado.sort((m1, m2) -> Long.compare(m2.getBotin(), m1.getBotin()));

        List<String[]> filas = new ArrayList<>();
        for (Mision m : resultado) {
            filas.add(stringsMision(m));
        }
        return filas;
    }

}