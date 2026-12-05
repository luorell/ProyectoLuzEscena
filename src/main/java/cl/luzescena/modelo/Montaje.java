package cl.luzescena.modelo;

public enum Montaje {
    BASICO("Básico", 50),
    REFORZADO("Reforzado", 150);

    private final String etiqueta;
    private final int tarifaPorWatt;

    Montaje(String etiqueta, int tarifaPorWatt) {
        this.etiqueta = etiqueta;
        this.tarifaPorWatt = tarifaPorWatt;
    }

    public int getTarifaPorWatt() {
        return tarifaPorWatt;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
