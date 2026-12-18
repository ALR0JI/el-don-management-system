package main.ctrl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import main.model.Objeto;
import main.model.TCategoria;
import main.model.TUso;

/**
 * Almacén en memoria de los artículos del mercado negro indexados por nombre. 
 * Incluye inicializarObjetos() para cargar el catálogo predefinido de 25 artículos repartidos en las cinco categorías.
 *
 * @author Alejandro
 * @author Adrià
 */
public class CtrlObjeto {
    private final Map<String, Objeto> objetos = new LinkedHashMap<>();

    /**
     * Carga el catálogo predefinido de 25 artículos del mercado negro repartidos en las cinco categorías. Si el almacén ya contiene objetos, no realiza ningún cambio.
     */
    public void inicializarObjetos() {
        if (!objetos.isEmpty()) return;

        // VEHICULO
        insertar(new Objeto("Furgoneta Blindada", "Vehículo blindado ideal para huidas y transporte de botín", 2500, TUso.REUTILIZABLE, TCategoria.VEHICULO));
        insertar(new Objeto("Moto de Carreras", "Moto rápida para escapar por callejones", 1200, TUso.REUTILIZABLE, TCategoria.VEHICULO));
        insertar(new Objeto("Lancha", "Embarcación discreta para misiones cerca de la costa", 3000, TUso.REUTILIZABLE, TCategoria.VEHICULO));
        insertar(new Objeto("Caza", "Vehículo aereo que alcanza velocidades supersonicas (hubo que infiltrarse en la base militar para conseguirlo)", 15000, TUso.REUTILIZABLE, TCategoria.VEHICULO));
        insertar(new Objeto("Patín eléctrico", "Vehiculo disctreto para moverte por la cuidad (se ve mucho en el Raval)", 500, TUso.REUTILIZABLE, TCategoria.VEHICULO));
        
        // ARMA
        insertar(new Objeto("Pistola SilencerCo Maxim 9", "Arma corta con supresor para misiones de sigilo", 800, TUso.REUTILIZABLE, TCategoria.ARMA));
        insertar(new Objeto("Fusil M16", "Armamento automático de alto impacto para golpes directos", 2200, TUso.REUTILIZABLE, TCategoria.ARMA));
        insertar(new Objeto("Barrett M82", "Francotirador de largo alcance", 5500, TUso.REUTILIZABLE, TCategoria.ARMA));
        insertar(new Objeto("Katana", "Arma a melee ideal para sentirte Tanjiro Kamado", 300, TUso.REUTILIZABLE, TCategoria.ARMA));
        insertar(new Objeto("Scar dorada", "I was the knight in shining arrmor in you movie", 9999, TUso.REUTILIZABLE, TCategoria.ARMA));

        // HERRAMIENTA
        insertar(new Objeto("Taladro Térmico", "Taladro industrial capaz de perforar cámaras acorazadas", 1800, TUso.REUTILIZABLE, TCategoria.HERRAMIENTA));
        insertar(new Objeto("Carga Explosiva C4", "Explosivo plástico de detonación remota", 950, TUso.SE_GASTA, TCategoria.HERRAMIENTA));
        insertar(new Objeto("Ganzúas Profesionales", "Juego de ganzúas de precisión para cerraduras mecánicas", 400, TUso.REUTILIZABLE, TCategoria.HERRAMIENTA));
        insertar(new Objeto("Granada de humo", "Bote de humo táctico para entradas o retiradas", 300, TUso.SE_GASTA, TCategoria.HERRAMIENTA));
        insertar(new Objeto("Coctel molotov", "jaja, fuego", 300, TUso.SE_GASTA, TCategoria.HERRAMIENTA));

        // DISFRAZ
        insertar(new Objeto("Uniforme de Guardia", "Indumentaria oficial para hacerse pasar por seguridad privada", 600, TUso.REUTILIZABLE, TCategoria.DISFRAZ));
        insertar(new Objeto("Uniforme de Colegiala", "Vestimenta ideal para ser un atracador kawaii uwu ^^ >////<", 900, TUso.REUTILIZABLE, TCategoria.DISFRAZ));
        insertar(new Objeto("DNI Falso", "DNI falsificado de un solo uso (McLovin ya esta pillado)", 350, TUso.SE_GASTA, TCategoria.DISFRAZ));
        insertar(new Objeto("Uniforme de Fontanero", "Disfraz idoneo para entrar a edificios con una excusa realista (cuidado con las plantas carnivoras)", 900, TUso.REUTILIZABLE, TCategoria.DISFRAZ));
        insertar(new Objeto("Disfraz de médico de la peste", "Perfecto para realizar una mision con pila de aura", 900, TUso.REUTILIZABLE, TCategoria.DISFRAZ));

        // ELECTRONICA
        insertar(new Objeto("Inhibidor de Frecuencias", "Bloquea comunicaciones y alarmas de la zona", 1600, TUso.REUTILIZABLE, TCategoria.ELECTRONICA));
        insertar(new Objeto("Portátil", "Equipo para vulnerar sistemas de seguridad (tranqui, tiene VPN)", 1400, TUso.REUTILIZABLE, TCategoria.ELECTRONICA));
        insertar(new Objeto("Cámara espía", "Cámara minúscula facil de instalar en un sitio vigilado", 400, TUso.SE_GASTA, TCategoria.ELECTRONICA));
        insertar(new Objeto("Plug An$%", "Dispositivo discreto para recibir información (muy usado en el ajedrez)", 100, TUso.SE_GASTA, TCategoria.ELECTRONICA));
        insertar(new Objeto("Rayban meta", "Perfecto para grabar la mision de forma discreta", 450, TUso.SE_GASTA, TCategoria.ELECTRONICA));

    }

    /**
     * Devuelve el objeto asociado al nombre indicado, o {@code null} si no existe.
     *
     * @param nombre nombre del objeto que se consulta
     * @return objeto registrado con ese nombre, o {@code null} si no se encuentra
     */
    public Objeto get(String nombre) {
        return objetos.get(nombre);
    }

    /**
     * Indica si existe un objeto registrado con el nombre indicado.
     *
     * @param nombre nombre del objeto que se comprueba
     * @return {@code true} si existe un objeto con ese nombre, {@code false} en caso contrario
     */
    public boolean exists(String nombre) {
        return objetos.containsKey(nombre);
    }

    /**
     * Devuelve una lista no modificable con todos los objetos registrados en el almacén.
     *
     * @return copia inmutable de todos los objetos del almacén
     */
    public List<Objeto> all() {
        return List.copyOf(objetos.values());
    }

    /**
     * Inserta un objeto en el almacén indexado por su nombre.
     *
     * @param objeto objeto que se añade al almacén
     * @throws IllegalArgumentException si el objeto es nulo o ya existe otro objeto con el mismo nombre
     */
    public void insertar(Objeto objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser null");
        }
        if (objetos.containsKey(objeto.getNombre())) {
            throw new IllegalArgumentException("El objeto " + objeto.getNombre() + " ya existe");
        }

        objetos.put(objeto.getNombre(), objeto);
    }
}