package cl.luzescena.excepciones;

/** Transición de estado no permitida (solo se avanza al siguiente estado). */
public class EstadoInvalidoException extends ValidacionException {
    public EstadoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
