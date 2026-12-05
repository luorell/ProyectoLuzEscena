package cl.luzescena.modelo;

public enum Resolucion {
    HD("HD", 2000),
    FULL_HD("Full HD", 3500);

    private final String etiqueta;
    private final int tarifa;

    Resolucion(String etiqueta, int tarifa) {
        this.etiqueta = etiqueta;
        this.tarifa = tarifa;
    }

    public int getTarifa() {
        return tarifa;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
