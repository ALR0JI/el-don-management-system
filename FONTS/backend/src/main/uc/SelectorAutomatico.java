package main.uc;


import java.util.*;

import main.model.*;

/**
 * Genera la propuesta de la ronda automática con un algoritmo genético.
 * <ol>
 * <li>Prepara los datos: misiones que se pueden iniciar, ordenadas por peso
 * ({@code botín * (100 - k) / (100 * N)}), secuaces libres y cuántos hay de cada rol.</li>
 * <li>Crea una población inicial aleatoria. Cada cromosoma es un {@code boolean[]}
 * con una posición por misión: {@code true} si la misión entra en la ronda.</li>
 * <li>Durante varias generaciones evalúa la población, guarda el mejor cromosoma
 * y crea la siguiente con selección por torneo, cruce con pivote aleatorio y
 * mutación bit a bit. El fitness es la suma de peso por encajes de cada misión
 * menos el coste del material, y vale 0 si faltan secuaces o dinero.</li>
 * <li>Con el mejor cromosoma asigna el equipo de cada misión: primero los
 * secuaces de la especialidad pedida y después los que sobran, de menor a mayor comisión.</li>
 * <li>Devuelve la {@link PropuestaAutomatica} con las misiones escogidas y las excluidas.</li>
 * </ol>
 * Los hiperparámetros salen del estudio experimental.
 *
 * @author Pol
 */

public class SelectorAutomatico {

    // Hiperparámetros (Obtenidos a partir del estudio experimental)
    private static final double PROB_CROSS = 60;
    private static final double PROB_MUTACIO = 1;
    private static final int GENERACIONS = 100;
    private static final int TAMANY_POBLACIO = 300;
    private static final int TAMANY_TORNEIG = 3;


    /**
     * Genera la propuesta de la ronda automática. Solo tiene en cuenta las
     * misiones que se pueden iniciar y los secuaces libres, y busca con el
     * algoritmo genético el conjunto de misiones que da más beneficio sin
     * necesitar más secuaces de los que hay ni más dinero del que tiene el Don.
     * A las escogidas les asigna el equipo y descarta las que no darían beneficio.
     *
     * @param misiones todas las misiones del sistema (se filtran dentro)
     * @param secuaces todos los secuaces del sistema (se filtran dentro)
     * @param caja     dinero del Don para comprar el material que falte
     * @return la propuesta con las misiones escogidas y las excluidas con su motivo
     */
    public static PropuestaAutomatica proponer(List<Mision> misiones, List<Secuaz> secuaces, long caja) {

        //Usamos la clase Azar para obtener el Random con semilla conocida (útil para la experimentación)
        Random random = Azar.getInstance();

        //Las misiones y secuaces que llegan como parámetros son TODOS los que hay, sin filtrar por estado; hay que filtrar ambas listas:
        List<Mision> misionesDisponibles = new ArrayList<>();
        for (Mision m : misiones) {
            if (m.puedeIniciarse()) misionesDisponibles.add(m);
        }
        List<Secuaz> secuacesDisponibles = new ArrayList<>();
        for (Secuaz s : secuaces) {
            if (s.esLibre()) secuacesDisponibles.add(s);
        }

        //Contamos los secuaces libres por rol UNA sola vez (antes se hacía en cada evaluación de cromosoma)
        Map<TRol, Integer> basePorRol = contarDisponibles(secuacesDisponibles);

        //Creamos la población inicial de cromosomas
        List<boolean[]> poblacio = crearPoblacio(TAMANY_POBLACIO, misionesDisponibles.size(), random);

        //Ordenamos misiones por peso decreciente (función pes lo calcula) (peso = botín * (1/n)(100-k))
        misionesDisponibles.sort((a, b) -> Double.compare(pes(b), pes(a)));

        double[] valors = new double[poblacio.size()]; //donde almacenaremos el fitness de cada cromosoma

        //Paso 3: algoritmo genético
        int numMissions = misionesDisponibles.size();
        boolean[] millor = new boolean[numMissions];   // el cromosoma vacío (no hacer nada) vale 0
        double valorMillor = 0.0;

        for (int g = 0; g <= GENERACIONS; g++) {
            valors = avaluar(poblacio, misionesDisponibles, secuacesDisponibles.size(), basePorRol, caja);
            //posición i de valors = fitness del cromosoma en la posición i de poblacio

            for (int i = 0; i < poblacio.size(); i++) {
                if (valors[i] > valorMillor) {
                    valorMillor = valors[i];
                    //Hacemos que "millor" apunte al mejor cromosoma encontrado hasta el momento
                    millor = poblacio.get(i).clone();
                    //Se usa .clone() porque sin él, si ese elemento mutase en una generación posterior,
                    //millor también cambiaría al seguir apuntando al mismo array
                    //(que ya no tiene por qué ser el mejor)
                }
            }

            if (g < GENERACIONS) {
                //Mientras no hayamos llegado al final, seguimos mezclando padres y creando hijos
                poblacio = novaGeneracio(poblacio, valors, random);
            }
        }

        //Misiones excluidas (necesitan más secuaces de los que hay libres)
        List<String> excluidas = new ArrayList<>();
        for (Mision mis : misionesDisponibles) {
            if (mis.getPersonalTotal() > secuacesDisponibles.size()) {
                excluidas.add(mis.getNombreClave() + ": necesita " + mis.getPersonalTotal()
                        + " secuaces y solo hay " + secuacesDisponibles.size() + " libres");
            }
        }

        //Si todos los fitness son 0, todas las misiones están excluidas
        if (valorMillor <= 0) {
            return new PropuestaAutomatica(new ArrayList<>(), excluidas);
        }

        //Ya tenemos el mejor cromosoma, ahora construimos la propuesta para devolver:
        List<Mision> escollides = new ArrayList<>();
        for (int i = 0; i < numMissions; i++) {
            if (millor[i]) escollides.add(misionesDisponibles.get(i));
        }

        Map<Mision, Map<TRol, List<Secuaz>>> equips = assignarEquips(escollides, secuacesDisponibles);
        Map<Mision, Long> costes = costesMaterial(escollides);

        List<AsignacionPropuesta> asignaciones = new ArrayList<>();
        for (Mision mision : escollides) {
            Map<TRol, List<Secuaz>> equip = equips.get(mision);
            double probExit = Ejecucion.calcularProbabilidadExito(mision, equip);
            double benefici = mision.getBotin() * probExit / 100.0 - costes.get(mision);
            if (benefici > 0) { //Filtramos: no tiene sentido añadir a la propuesta si no da beneficio
                asignaciones.add(new AsignacionPropuesta(mision, equip, probExit, benefici));
            }
        }

        //Misiones que no entran en la ronda
        Set<Mision> proposadas = new HashSet<>();
        for (AsignacionPropuesta ap : asignaciones) proposadas.add(ap.getMision());
        for (Mision mis : misionesDisponibles) {
            if (!proposadas.contains(mis) && mis.getPersonalTotal() <= secuacesDisponibles.size()) {
                excluidas.add(mis.getNombreClave() + ": no seleccionada por el algoritmo de optimización en esta ronda");
            }
        }

        return new PropuestaAutomatica(asignaciones, excluidas);

    }


    /** Crea un cromosoma aleatorio de {@code m} bits, donde cada bit indica si la misión de esa posición se escoge. */
    private static boolean[] crearCromosoma(int m, Random random) {
        boolean[] cromo = new boolean[m];
        for (int i = 0; i < m; ++i) {
            cromo[i] = random.nextBoolean();
        }
        return cromo;
    }

    /** Crea la población inicial del algoritmo genético con cromosomas aleatorios. */
    private static List<boolean[]> crearPoblacio(int tamanyPoblacio, int m, Random random) {
        List<boolean[]> poblacio = new ArrayList<>();
        for (int i = 0; i < tamanyPoblacio; ++i) {
            boolean[] cromosoma = crearCromosoma(m, random);
            poblacio.add(cromosoma);
        }
        return poblacio;
    }

    /**
     * Calcula el fitness de un cromosoma: 0 si las misiones escogidas necesitan más secuaces de los
     * disponibles y, si no, la suma del peso de cada misión por sus encajes de especialidad.
     */
    private static double fitness(boolean[] cromosoma, List<Mision> misiones,
                                  int numSecuacesDisponibles, Map<TRol, Integer> basePorRol) {
        int numSecuacesNecesarios = 0;
        double fitnessTotal = 0.0;

        List<Mision> escollides = new ArrayList<>();


        for (int i = 0; i < misiones.size(); i++) {
            if (cromosoma[i]) {
                escollides.add(misiones.get(i));
                numSecuacesNecesarios += misiones.get(i).getPersonalTotal();
            }
            //Caso base: si se necesitan más secuaces de los disponibles, fitness = 0
            if (numSecuacesNecesarios > numSecuacesDisponibles) {
                return 0.0;
            }
        }

        //Copia del contador de secuaces por rol (calcularEncajes lo va restando y no queremos tocar el original)
        //Se hace después del corte de arriba: los cromosomas inviables ni pagan la copia
        Map<TRol, Integer> secuacesPorRol = new HashMap<>(basePorRol);

        Map<Mision, Integer> encaixosMissio = calcularEncajes(escollides, secuacesPorRol);

        for (Mision esc : escollides) {

            int m = encaixosMissio.get(esc);
            fitnessTotal += pes(esc) * m;

        }
        return fitnessTotal;
    }

    /**
     * Calcula el peso de una misión: su botín esperado por secuaz (el 100 del denominador es porque la
     * probabilidad de fracaso está en % y no entre 0 y 1).
     */
    private static double pes(Mision m) {
        return m.getBotin() * (100 - m.getProbFracaso()) / (100.0 * m.getPersonalTotal());
    }


    /**
     * Calcula cuántos puestos de la plantilla de cada misión escogida se pueden cubrir con un secuaz de su
     * misma especialidad, descontándolos del contador de disponibles por rol.
     */
    private static Map<Mision, Integer> calcularEncajes(List<Mision> escollides, Map<TRol, Integer> secuacesPorRol) {
        Map<Mision, Integer> resultado = new HashMap<>();

        for (Mision mision : escollides) {
            int totalEncajes = 0;

            for (PlantillaRol pr : mision.getPlantillasRol()) { //Recorro toda la plantilla necesaria para la misión
                int secDisponiblesRol = secuacesPorRol.getOrDefault(pr.getRol(), 0); //Miro el contador de secuaces disponibles para ese rol
                int encajesLocal = Math.min(secDisponiblesRol, pr.getCantidad()); //Con el min me aseguro: si tengo 1 y necesito 2, cojo 1; si tengo 2 y necesito 1, cojo 1
                secuacesPorRol.put(pr.getRol(), secDisponiblesRol - encajesLocal); //Actualizo el contador del rol (resto los que haya asignado)
                totalEncajes += encajesLocal; //Esto es por cada rol, pero necesito el total de encajes de TODOS los roles

            }

            resultado.put(mision, totalEncajes);
        }
        return resultado;
    }

    /** Cuenta los secuaces libres de cada especialidad para llenar el contador de secuaces por rol. */
    private static Map<TRol, Integer> contarDisponibles(List<Secuaz> libres) {
        Map<TRol, Integer> secuacesPorRol = new HashMap<>();
        for (Secuaz s : libres) {
            TRol rol = s.getEspecialidad();
            secuacesPorRol.put(rol, secuacesPorRol.getOrDefault(rol, 0) + 1);
        }
        return secuacesPorRol;
    }


    /**
     * Selección por torneo: escoge al azar {@code TAMANY_TORNEIG} cromosomas de la población y devuelve el de
     * mayor fitness.
     */
    private static boolean[] torneig(List<boolean[]> poblacio, double[] valors, Random random) {
        int k = TAMANY_TORNEIG; //Parámetro que cambiaremos tras realizar el estudio experimental

        int millor = random.nextInt(poblacio.size());
        for (int i = 1; i < k; i++) {
            int candidat = random.nextInt(poblacio.size());
            if (valors[candidat] > valors[millor]) {
                millor = candidat;
            }
        }
        return poblacio.get(millor);
    }

    /** Calcula el fitness de cada cromosoma de la población, teniendo en cuenta el coste del material. */
    private static double[] avaluar(List<boolean[]> poblacio, List<Mision> misiones,
                                    int numSecuaces, Map<TRol, Integer> basePorRol, long caja) {
        double[] valors = new double[poblacio.size()];
        for (int i = 0; i < poblacio.size(); i++) {
            valors[i] = fitnessAmbMaterial(poblacio.get(i), misiones, numSecuaces, basePorRol, caja);
        }
        return valors;
    }

    /** Cruza dos cromosomas con un punto de corte aleatorio y devuelve los dos hijos. */
    private static List<boolean[]> crossover(boolean[] pare1, boolean[] pare2, Random random) {
        int m = pare1.length;
        //Creo un punto de corte aleatorio para separar pare1 y pare2:
        int pivot = (m == 0) ? 0 : random.nextInt(m);
        boolean[] fill1 = new boolean[m];
        boolean[] fill2 = new boolean[m];
        for (int i = 0; i < m; i++) {
            //Si la posición está antes del punto de corte, cojo de pare1; si no, de pare2
            fill1[i] = (i < pivot) ? pare1[i] : pare2[i];
            fill2[i] = (i < pivot) ? pare2[i] : pare1[i];
        }
        List<boolean[]> fills = new ArrayList<>(2);
        fills.add(fill1);
        fills.add(fill2);
        return fills;
    }

    /** Invierte cada bit del cromosoma con probabilidad {@code PROB_MUTACIO}. */
    private static void mutar(boolean[] cromosoma, Random random) {
        for (int i = 0; i < cromosoma.length; i++) {
            if (random.nextDouble() * 100 < PROB_MUTACIO) {
                cromosoma[i] = !cromosoma[i];
            }
        }
    }

    /**
     * Genera la siguiente población: selecciona padres por torneo, los cruza con probabilidad {@code
     * PROB_CROSS} y muta los hijos.
     */
    private static List<boolean[]> novaGeneracio(List<boolean[]> poblacio, double[] valors, Random random) {
        List<boolean[]> nova = new ArrayList<>();
        while (nova.size() < poblacio.size()) {
            boolean[] pare1 = torneig(poblacio, valors, random);
            boolean[] pare2 = torneig(poblacio, valors, random);

            List<boolean[]> fills = new ArrayList<>();

            if (random.nextDouble() * 100 < PROB_CROSS) {
                fills = crossover(pare1, pare2, random);
            } else {
                fills.add(pare1.clone());
                fills.add(pare2.clone());
            }

            for (boolean[] fill : fills) {
                mutar(fill, random);
                nova.add(fill);
            }

        }
        return nova;
    }

    /**
     * Calcula el fitness de un cromosoma restándole el coste del material que falta; si el Don no puede
     * pagarlo, la combinación es imposible (fitness 0), igual que cuando no hay secuaces suficientes.
     */
    private static double fitnessAmbMaterial(boolean[] cromosoma, List<Mision> misiones,
                                             int numSecuaces, Map<TRol, Integer> basePorRol, long caja) {
        double f = fitness(cromosoma, misiones, numSecuaces, basePorRol);
        if (f <= 0) return 0.0;     // imposible o sin beneficio

        List<Mision> escollides = new ArrayList<>();
        for (int i = 0; i < misiones.size(); i++) {
            if (cromosoma[i]) escollides.add(misiones.get(i));
        }

        long costeTotal = 0;
        for (long cost : costesMaterial(escollides).values()) {
            costeTotal += cost;
        }
        if (costeTotal > caja) return 0.0;   // el Don no puede pagar el material: combinación imposible

        return Math.max(0.0, f - costeTotal);
    }

    /**
     * Calcula el coste del material que falta en cada misión escogida, repartiendo el stock en el orden de
     * las misiones.
     */
    private static Map<Mision, Long> costesMaterial(List<Mision> escollides) {
        Map<Objeto, Integer> stockRestant = new HashMap<>();
        Map<Mision, Long> costes = new HashMap<>();

        for (Mision mision : escollides) {
            long cost = 0;
            for (RequisitoMaterial r : mision.getRequisitosMateriales()) {
                Objeto o = r.getObjeto();
                int disponible = stockRestant.getOrDefault(o, o.getStock());
                int usades = Math.min(disponible, r.getCantidad());
                int falten = r.getCantidad() - usades;
                cost += (long) falten * o.getPrecio();
                stockRestant.put(o, disponible - usades);
            }
            costes.put(mision, cost);
        }
        return costes;
    }

    /**
     * Reparte los secuaces libres entre las misiones escogidas (solo se hace con el mejor cromosoma): primero
     * cubre cada puesto con un secuaz de su especialidad y después llena los huecos con los que sobran,
     * empezando por los de menor comisión.
     */
    private static Map<Mision, Map<TRol, List<Secuaz>>> assignarEquips(List<Mision> escollides, List<Secuaz> lliures) {
        //Agrupamos los libres por rol UNA sola vez, en una cola por rol (manteniendo el orden original dentro de cada rol)
        //Así coger el siguiente secuaz de un rol es poll(), O(1), en lugar de recorrer y borrar de una lista (O(s))
        Map<TRol, Deque<Secuaz>> perRol = new TreeMap<>();
        for (Secuaz s : lliures) {
            perRol.computeIfAbsent(s.getEspecialidad(), r -> new ArrayDeque<>()).add(s);
        }
        Map<Mision, Map<TRol, List<Secuaz>>> equips = new LinkedHashMap<>();

        //Primera pasada: los encajes (cada secuaz al puesto de su especialidad)
        for (Mision mision : escollides) {
            Map<TRol, List<Secuaz>> equip = new TreeMap<>(); //TreeMap para que siga el mismo orden en distintas ejecuciones (TRol.compareTo); HashMap no garantiza eso
            for (PlantillaRol pr : mision.getPlantillasRol()) { //Recorro toda la plantilla que necesitaré en la misión y asigno
                List<Secuaz> assignats = new ArrayList<>();
                Deque<Secuaz> cua = perRol.get(pr.getRol()); //La cola de secuaces libres de ese rol (null si no hay ninguno)
                while (cua != null && !cua.isEmpty() && assignats.size() < pr.getCantidad()) {
                    assignats.add(cua.poll()); //poll saca el primero de la cola en O(1)
                }
                equip.put(pr.getRol(), assignats);
            }
            equips.put(mision, equip);
        }

        //Los que sobran, de menor a mayor salario: ya están agrupados por rol, así que solo hay que ordenar los ROLES
        //por comisión (como mucho 5) e ir poniendo sus colas una detrás de otra
        List<TRol> rolsPerSalari = new ArrayList<>(perRol.keySet());
        rolsPerSalari.sort((a, b) -> Double.compare(a.getComision(), b.getComision()));
        Deque<Secuaz> sobrants = new ArrayDeque<>();
        for (TRol rol : rolsPerSalari) {
            sobrants.addAll(perRol.get(rol));
        }

        //Una vez ordenados simplemente llenamos de arriba a abajo
        for (Mision mision : escollides) {
            for (PlantillaRol pr : mision.getPlantillasRol()) {
                List<Secuaz> assignats = equips.get(mision).get(pr.getRol());
                while (assignats.size() < pr.getCantidad()) {
                    assignats.add(sobrants.poll());
                }
            }
        }
        return equips;
    }




}