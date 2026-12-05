package cl.luzescena.util;

import java.util.Locale;

public final class Formato {
    private static final Locale CHILE = Locale.forLanguageTag("es-CL");

    private Formato() {
    }

    /** Entrega un monto en pesos chilenos, por ejemplo $12.500. */
    public static String clp(int monto) {
        return String.format(CHILE, "$%,d", monto);
    }
}
