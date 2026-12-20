package main.model;

/**
 * Estado de una mision.
 *
 * @author Alejandro
 */
public enum TEstado {
    /** Tiene algun prerrequisito sin completar. */
    BLOQUEADA,
    /** Tiene todos los prerrequisitos completados y se puede iniciar. */
    DISPONIBLE,
    /** Tiene una ejecucion en curso. */
    EN_CURSO,
    /** Alguna de sus ejecuciones ha tenido exito. */
    COMPLETADA,
    /** Se ha ejecutado sin exito y se puede volver a intentar. */
    FALLIDA;
}