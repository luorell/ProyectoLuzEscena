package cl.luzescena.modelo;

import cl.luzescena.excepciones.ValidacionException;
import cl.luzescena.util.Formato;

public class FocoLED extends ReservaIluminacion {
    private int potenciaWatts;
    private Montaje montaje;

    public FocoLED(String codigo, String descripcion, int cantidadJornadas, EstadoSolicitud estado,
                   Organizador organizador, int potenciaWatts, Montaje montaje) {
        super(codigo, descripcion, cantidadJornadas, estado, organizador);
        this.potenciaWatts = Validador.potencia(potenciaWatts);
        this.montaje = validarMontaje(montaje);
    }

    /** Solicitud nueva: inicia en Pendiente. */
    public FocoLED(String codigo, String descripcion, int cantidadJornadas,
                   Organizador organizador, int potenciaWatts, Montaje montaje) {
        this(codigo, descripcion, cantidadJornadas, EstadoSolicitud.PENDIENTE, organizador, potenciaWatts, montaje);
    }

    private static Montaje validarMontaje(Montaje montaje) {
        if (montaje == null) {
            throw new ValidacionException("Debe seleccionar el montaje (básico o reforzado).");
        }
        return montaje;
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        verificarModificable();
        this.potenciaWatts = Validador.potencia(potenciaWatts);
    }

    public Montaje getMontaje() {
        return montaje;
    }

    public void setMontaje(Montaje montaje) {
        verificarModificable();
        this.montaje = validarMontaje(montaje);
    }

    @Override
    public String getTipo() {
        return "FocoLED";
    }

    @Override
    public int calcularValor() {
        return calcularValor(getCantidadJornadas());
    }

    /** jornadas × potencia × tarifa del montaje ($50 básico, $150 reforzado). */
    @Override
    public int calcularValor(int jornadas) {
        return jornadas * potenciaWatts * montaje.getTarifaPorWatt();
    }

    @Override
    public String obtenerResumen() {
        return String.format("FocoLED %s | %s | %d W, montaje %s | %d jornada(s) | Entidad: %s | Estado: %s | Valor: %s",
                getCodigo(), getDescripcion(), potenciaWatts, montaje, getCantidadJornadas(),
                getOrganizador().getNombre(), getEstado(), Formato.clp(calcularValor()));
    }
}
