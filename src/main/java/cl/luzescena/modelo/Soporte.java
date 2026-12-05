package cl.luzescena.modelo;

public enum Soporte {
    MESA("Mesa", 0),
    TRIPODE("Trípode", 500);

    private final String etiqueta;
    private final int recargo;

    Soporte(String etiqueta, int recargo) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
    }

    public int getRecargo() {
        return recargo;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
