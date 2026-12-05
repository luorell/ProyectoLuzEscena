package cl.luzescena.excepciones;

/** Error de regla de negocio o de validación de datos. */
public class ValidacionException extends RuntimeException {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
