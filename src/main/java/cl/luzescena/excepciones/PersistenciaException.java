package cl.luzescena.excepciones;

/** Falla al acceder a la base de datos. */
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(causa == null ? mensaje : mensaje + " Detalle: " + causa.getMessage(), causa);
    }
}
