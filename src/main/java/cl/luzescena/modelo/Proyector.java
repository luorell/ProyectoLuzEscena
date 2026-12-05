package cl.luzescena.modelo;

import cl.luzescena.excepciones.ValidacionException;
import cl.luzescena.util.Formato;

public class Proyector extends ReservaIluminacion {
    private Resolucion resolucion;
    private Soporte soporte;

    public Proyector(String codigo, String descripcion, int cantidadJornadas, EstadoSolicitud estado,
                     Organizador organizador, Resolucion resolucion, Soporte soporte) {
        super(codigo, descripcion, cantidadJornadas, estado, organizador);
        this.resolucion = validarResolucion(resolucion);
        this.soporte = validarSoporte(soporte);
    }

    /** Solicitud nueva: inicia en Pendiente. */
    public Proyector(String codigo, String descripcion, int cantidadJornadas,
                     Organizador organizador, Resolucion resolucion, Soporte soporte) {
        this(codigo, descripcion, cantidadJornadas, EstadoSolicitud.PENDIENTE, organizador, resolucion, soporte);
    }

    private static Resolucion validarResolucion(Resolucion resolucion) {
        if (resolucion == null) {
            throw new ValidacionException("Debe seleccionar la resolución (HD o Full HD).");
        }
        return resolucion;
    }

    private static Soporte validarSoporte(Soporte soporte) {
        if (soporte == null) {
            throw new ValidacionException("Debe seleccionar el soporte (mesa o trípode).");
        }
        return soporte;
    }

    public Resolucion getResolucion() {
        return resolucion;
    }

    public void setResolucion(Resolucion resolucion) {
        verificarModificable();
        this.resolucion = validarResolucion(resolucion);
    }

    public Soporte getSoporte() {
        return soporte;
    }

    public void setSoporte(Soporte soporte) {
        verificarModificable();
        this.soporte = validarSoporte(soporte);
    }

    @Override
    public String getTipo() {
        return "Proyector";
    }

    @Override
    public int calcularValor() {
        return calcularValor(getCantidadJornadas());
    }

    /** jornadas × (tarifa por resolución + recargo por soporte). */
    @Override
    public int calcularValor(int jornadas) {
        return jornadas * (resolucion.getTarifa() + soporte.getRecargo());
    }

    @Override
    public String obtenerResumen() {
        return String.format("Proyector %s | %s | %s, soporte %s | %d jornada(s) | Entidad: %s | Estado: %s | Valor: %s",
                getCodigo(), getDescripcion(), resolucion, soporte, getCantidadJornadas(),
                getOrganizador().getNombre(), getEstado(), Formato.clp(calcularValor()));
    }
}
