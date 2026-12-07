package cl.luzescena.dao;

import cl.luzescena.excepciones.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Crea conexiones JDBC usando la configuración local del entorno. */
public final class ConexionBD {
    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/luzescena?serverTimezone=America/Santiago&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CLAVE_POR_DEFECTO = "cambiar_clave";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() {
        String url = variable("LUZ_DB_URL", URL_POR_DEFECTO);
        String usuario = variable("LUZ_DB_USER", USUARIO_POR_DEFECTO);
        String clave = variable("LUZ_DB_PASS", CLAVE_POR_DEFECTO);

        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectar con la base de datos LuzEscena.", e);
        }
    }

    private static String variable(String nombre, String valorPorDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? valorPorDefecto : valor.trim();
    }
}
