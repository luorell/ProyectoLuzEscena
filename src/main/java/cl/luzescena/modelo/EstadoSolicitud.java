package cl.luzescena.modelo;

import cl.luzescena.excepciones.EstadoInvalidoException;

/** Ciclo de vida: Pendiente → En proceso → Finalizada. */
public enum EstadoSolicitud {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoSolicitud(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esFinal() {
        return this == FINALIZADA;
    }

    /** Único estado al que se puede avanzar desde el actual. */
    public EstadoSolicitud siguiente() {
        return switch (this) {
            case PENDIENTE -> EN_PROCESO;
            case EN_PROCESO -> FINALIZADA;
            case FINALIZADA -> throw new EstadoInvalidoException("Una solicitud Finalizada no puede avanzar a otro estado.");
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
