package cl.luzescena.excepciones;

/** El código (de solicitud o de organizador) ya existe. */
public class CodigoDuplicadoException extends ValidacionException {
    public CodigoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
