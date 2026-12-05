package cl.luzescena.modelo;

import cl.luzescena.excepciones.ValidacionException;

import java.util.Locale;
import java.util.regex.Pattern;

/** Reglas de validación reutilizadas por las clases del modelo. */
public final class Validador {
    private static final Pattern COD_RESERVA = Pattern.compile("^LUZ-\\d{4}$");
    private static final Pattern COD_ORGANIZADOR = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");

    public static final int JORNADAS_MIN = 1;
    public static final int JORNADAS_MAX = 100;
    public static final int POTENCIA_MIN = 1;
    public static final int POTENCIA_MAX = 500;

    private Validador() {
    }

    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio y no puede estar vacío.");
        }
        return valor.trim();
    }

    public static String codigoReserva(String codigo) {
        String c = texto(codigo, "código de la solicitud").toUpperCase(Locale.ROOT);
        if (!COD_RESERVA.matcher(c).matches()) {
            throw new ValidacionException("El código de la solicitud debe tener el formato LUZ-0000 (ejemplo: LUZ-0001).");
        }
        return c;
    }

    public static String codigoOrganizador(String codigo) {
        String c = texto(codigo, "código del organizador").toUpperCase(Locale.ROOT);
        if (!COD_ORGANIZADOR.matcher(c).matches()) {
            throw new ValidacionException("El código del organizador debe tener el formato ENT-0000 (ejemplo: ENT-0001).");
        }
        return c;
    }

    public static String correo(String correo) {
        String c = texto(correo, "correo del organizador");
        if (!CORREO.matcher(c).matches()) {
            throw new ValidacionException("El correo del organizador no tiene un formato válido (ejemplo: contacto@empresa.cl).");
        }
        return c;
    }

    public static int jornadas(int cantidad) {
        if (cantidad < JORNADAS_MIN || cantidad > JORNADAS_MAX) {
            throw new ValidacionException("La cantidad de jornadas debe estar entre " + JORNADAS_MIN + " y " + JORNADAS_MAX + ".");
        }
        return cantidad;
    }

    public static int potencia(int watts) {
        if (watts < POTENCIA_MIN || watts > POTENCIA_MAX) {
            throw new ValidacionException("La potencia debe estar entre " + POTENCIA_MIN + " y " + POTENCIA_MAX + " watts.");
        }
        return watts;
    }
}
