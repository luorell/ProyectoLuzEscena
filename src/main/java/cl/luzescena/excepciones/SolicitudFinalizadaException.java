package cl.luzescena.excepciones;

/** Se intentó editar o eliminar una solicitud en estado Finalizada. */
public class SolicitudFinalizadaException extends ValidacionException {
    public SolicitudFinalizadaException(String codigo) {
        super("La solicitud " + codigo + " está Finalizada y no puede editarse ni eliminarse.");
    }
}
