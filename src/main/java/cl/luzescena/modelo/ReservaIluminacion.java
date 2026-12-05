package cl.luzescena.modelo;

import cl.luzescena.excepciones.SolicitudFinalizadaException;
import cl.luzescena.excepciones.ValidacionException;

/** Solicitud de iluminación. Cada subtipo redefine el cálculo de su valor. */
public abstract class ReservaIluminacion implements Resumible {
    private final String codigo; // inmutable después del registro
    private String descripcion;
    private int cantidadJornadas;
    private EstadoSolicitud estado;
    private Organizador organizador;

    protected ReservaIluminacion(String codigo, String descripcion, int cantidadJornadas,
                                 EstadoSolicitud estado, Organizador organizador) {
        this.codigo = Validador.codigoReserva(codigo);
        this.descripcion = Validador.texto(descripcion, "descripción");
        this.cantidadJornadas = Validador.jornadas(cantidadJornadas);
        if (estado == null) {
            throw new ValidacionException("El estado de la solicitud es obligatorio.");
        }
        this.estado = estado;
        if (organizador == null) {
            throw new ValidacionException("La solicitud debe pertenecer a un organizador.");
        }
        this.organizador = organizador;
    }

    /** Sobrecarga: una solicitud nueva siempre inicia en Pendiente. */
    protected ReservaIluminacion(String codigo, String descripcion, int cantidadJornadas, Organizador organizador) {
        this(codigo, descripcion, cantidadJornadas, EstadoSolicitud.PENDIENTE, organizador);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        verificarModificable();
        this.descripcion = Validador.texto(descripcion, "descripción");
    }

    public int getCantidadJornadas() {
        return cantidadJornadas;
    }

    public void setCantidadJornadas(int cantidadJornadas) {
        verificarModificable();
        this.cantidadJornadas = Validador.jornadas(cantidadJornadas);
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    public void setOrganizador(Organizador organizador) {
        verificarModificable();
        if (organizador == null) {
            throw new ValidacionException("La solicitud debe pertenecer a un organizador.");
        }
        this.organizador = organizador;
    }

    public boolean esFinalizada() {
        return estado.esFinal();
    }

    /** Lanza SolicitudFinalizadaException si la solicitud ya no admite cambios ni eliminación. */
    public void verificarModificable() {
        if (esFinalizada()) {
            throw new SolicitudFinalizadaException(codigo);
        }
    }

    /** Avanza solo al estado siguiente. */
    public void avanzarEstado() {
        estado = estado.siguiente();
    }

    /** Nombre del tipo para mostrar en la interfaz. */
    public abstract String getTipo();

    /** Valor total en pesos chilenos con las jornadas de la solicitud. */
    public abstract int calcularValor();

    /** Sobrecarga: cotiza el valor con otra cantidad de jornadas. */
    public abstract int calcularValor(int jornadas);

    @Override
    public abstract String obtenerResumen();
}
