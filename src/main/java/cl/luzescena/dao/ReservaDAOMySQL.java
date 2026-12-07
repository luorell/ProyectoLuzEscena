package cl.luzescena.dao;

import cl.luzescena.excepciones.CodigoDuplicadoException;
import cl.luzescena.excepciones.PersistenciaException;
import cl.luzescena.excepciones.SolicitudFinalizadaException;
import cl.luzescena.modelo.EstadoSolicitud;
import cl.luzescena.modelo.FocoLED;
import cl.luzescena.modelo.Montaje;
import cl.luzescena.modelo.Organizador;
import cl.luzescena.modelo.Proyector;
import cl.luzescena.modelo.ReservaIluminacion;
import cl.luzescena.modelo.Resolucion;
import cl.luzescena.modelo.Soporte;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación MySQL con transacciones para reserva y subtipo. */
public class ReservaDAOMySQL implements ReservaDAO {
    private static final String SELECT_BASE = """
            SELECT r.codigo, r.tipo, r.descripcion, r.cantidad_jornadas, r.estado,
                   o.codigo AS organizador_codigo, o.nombre AS organizador_nombre,
                   o.correo AS organizador_correo, f.potencia_watts, f.montaje,
                   p.resolucion, p.soporte
            FROM reserva r
            JOIN organizador o ON o.codigo = r.organizador_codigo
            LEFT JOIN foco_led f ON f.reserva_codigo = r.codigo
            LEFT JOIN proyector p ON p.reserva_codigo = r.codigo
            """;

    @Override
    public void guardar(ReservaIluminacion reserva) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                insertarReserva(conexion, reserva);
                insertarSubtipo(conexion, reserva);
                conexion.commit();
            } catch (SQLException e) {
                rollback(conexion, e);
                if (esCodigoDuplicado(e)) {
                    throw new CodigoDuplicadoException("Ya existe una solicitud con el código "
                            + reserva.getCodigo() + ".");
                }
                throw new PersistenciaException("No fue posible guardar la solicitud "
                        + reserva.getCodigo() + ".", e);
            } catch (RuntimeException e) {
                rollback(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible abrir una transacción para guardar la solicitud.", e);
        }
    }

    @Override
    public Optional<ReservaIluminacion> buscarPorCodigo(String codigo) {
        String sql = SELECT_BASE + " WHERE r.codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar la solicitud " + codigo + ".", e);
        }
    }

    @Override
    public List<ReservaIluminacion> listarTodas() {
        String sql = SELECT_BASE + " ORDER BY r.codigo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            List<ReservaIluminacion> reservas = new ArrayList<>();
            while (resultado.next()) {
                reservas.add(mapear(resultado));
            }
            return List.copyOf(reservas);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar las solicitudes.", e);
        }
    }

    @Override
    public void actualizar(ReservaIluminacion reserva) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                bloquearYValidarEstado(conexion, reserva.getCodigo());
                actualizarReserva(conexion, reserva);
                actualizarSubtipo(conexion, reserva);
                conexion.commit();
            } catch (SQLException e) {
                rollback(conexion, e);
                throw new PersistenciaException("No fue posible actualizar la solicitud "
                        + reserva.getCodigo() + ".", e);
            } catch (RuntimeException e) {
                rollback(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible abrir una transacción para actualizar la solicitud.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                bloquearYValidarEstado(conexion, codigo);
                try (PreparedStatement sentencia = conexion.prepareStatement(
                        "DELETE FROM reserva WHERE codigo = ?")) {
                    sentencia.setString(1, codigo);
                    if (sentencia.executeUpdate() == 0) {
                        throw new PersistenciaException("No existe la solicitud " + codigo + ".");
                    }
                }
                conexion.commit();
            } catch (SQLException e) {
                rollback(conexion, e);
                throw new PersistenciaException("No fue posible eliminar la solicitud " + codigo + ".", e);
            } catch (RuntimeException e) {
                rollback(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible abrir una transacción para eliminar la solicitud.", e);
        }
    }

    private static void insertarReserva(Connection conexion, ReservaIluminacion reserva) throws SQLException {
        String sql = "INSERT INTO reserva "
                + "(codigo, tipo, descripcion, cantidad_jornadas, estado, organizador_codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, reserva.getCodigo());
            sentencia.setString(2, tipoBase(reserva));
            sentencia.setString(3, reserva.getDescripcion());
            sentencia.setInt(4, reserva.getCantidadJornadas());
            sentencia.setString(5, reserva.getEstado().name());
            sentencia.setString(6, reserva.getOrganizador().getCodigo());
            sentencia.executeUpdate();
        }
    }

    private static void insertarSubtipo(Connection conexion, ReservaIluminacion reserva) throws SQLException {
        if (reserva instanceof FocoLED foco) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO foco_led (reserva_codigo, potencia_watts, montaje) VALUES (?, ?, ?)")) {
                sentencia.setString(1, reserva.getCodigo());
                sentencia.setInt(2, foco.getPotenciaWatts());
                sentencia.setString(3, foco.getMontaje().name());
                sentencia.executeUpdate();
            }
        } else if (reserva instanceof Proyector proyector) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO proyector (reserva_codigo, resolucion, soporte) VALUES (?, ?, ?)")) {
                sentencia.setString(1, reserva.getCodigo());
                sentencia.setString(2, proyector.getResolucion().name());
                sentencia.setString(3, proyector.getSoporte().name());
                sentencia.executeUpdate();
            }
        } else {
            throw new PersistenciaException("Tipo de solicitud no soportado: " + reserva.getClass().getName());
        }
    }

    private static void actualizarReserva(Connection conexion, ReservaIluminacion reserva) throws SQLException {
        String sql = "UPDATE reserva SET descripcion = ?, cantidad_jornadas = ?, estado = ?, "
                + "organizador_codigo = ? WHERE codigo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, reserva.getDescripcion());
            sentencia.setInt(2, reserva.getCantidadJornadas());
            sentencia.setString(3, reserva.getEstado().name());
            sentencia.setString(4, reserva.getOrganizador().getCodigo());
            sentencia.setString(5, reserva.getCodigo());
            if (sentencia.executeUpdate() == 0 && !existeReserva(conexion, reserva.getCodigo())) {
                throw new PersistenciaException("No existe la solicitud " + reserva.getCodigo() + ".");
            }
        }
    }

    private static void actualizarSubtipo(Connection conexion, ReservaIluminacion reserva) throws SQLException {
        if (reserva instanceof FocoLED foco) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "UPDATE foco_led SET potencia_watts = ?, montaje = ? WHERE reserva_codigo = ?")) {
                sentencia.setInt(1, foco.getPotenciaWatts());
                sentencia.setString(2, foco.getMontaje().name());
                sentencia.setString(3, reserva.getCodigo());
                if (sentencia.executeUpdate() == 0
                        && !existeSubtipo(conexion, "foco_led", reserva.getCodigo())) {
                    throw new PersistenciaException("Falta el detalle Foco LED de la solicitud "
                            + reserva.getCodigo() + ".");
                }
            }
        } else if (reserva instanceof Proyector proyector) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "UPDATE proyector SET resolucion = ?, soporte = ? WHERE reserva_codigo = ?")) {
                sentencia.setString(1, proyector.getResolucion().name());
                sentencia.setString(2, proyector.getSoporte().name());
                sentencia.setString(3, reserva.getCodigo());
                if (sentencia.executeUpdate() == 0
                        && !existeSubtipo(conexion, "proyector", reserva.getCodigo())) {
                    throw new PersistenciaException("Falta el detalle Proyector de la solicitud "
                            + reserva.getCodigo() + ".");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de solicitud no soportado: " + reserva.getClass().getName());
        }
    }

    private static ReservaIluminacion mapear(ResultSet resultado) throws SQLException {
        Organizador organizador = new Organizador(
                resultado.getString("organizador_codigo"),
                resultado.getString("organizador_nombre"),
                resultado.getString("organizador_correo"));
        String codigo = resultado.getString("codigo");
        String descripcion = resultado.getString("descripcion");
        int jornadas = resultado.getInt("cantidad_jornadas");
        EstadoSolicitud estado = EstadoSolicitud.valueOf(resultado.getString("estado"));

        return switch (resultado.getString("tipo")) {
            case "FOCOLED" -> {
                String montaje = resultado.getString("montaje");
                if (montaje == null) {
                    throw new PersistenciaException("La solicitud " + codigo + " no tiene su detalle Foco LED.");
                }
                yield new FocoLED(codigo, descripcion, jornadas, estado, organizador,
                        resultado.getInt("potencia_watts"), Montaje.valueOf(montaje));
            }
            case "PROYECTOR" -> {
                String resolucion = resultado.getString("resolucion");
                String soporte = resultado.getString("soporte");
                if (resolucion == null || soporte == null) {
                    throw new PersistenciaException("La solicitud " + codigo + " no tiene su detalle Proyector.");
                }
                yield new Proyector(codigo, descripcion, jornadas, estado, organizador,
                        Resolucion.valueOf(resolucion), Soporte.valueOf(soporte));
            }
            default -> throw new PersistenciaException("Tipo de solicitud desconocido en la base de datos.");
        };
    }

    private static String tipoBase(ReservaIluminacion reserva) {
        if (reserva instanceof FocoLED) {
            return "FOCOLED";
        }
        if (reserva instanceof Proyector) {
            return "PROYECTOR";
        }
        throw new PersistenciaException("Tipo de solicitud no soportado: " + reserva.getClass().getName());
    }

    private static void bloquearYValidarEstado(Connection conexion, String codigo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT estado FROM reserva WHERE codigo = ? FOR UPDATE")) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new PersistenciaException("No existe la solicitud " + codigo + ".");
                }
                if (EstadoSolicitud.valueOf(resultado.getString("estado")).esFinal()) {
                    throw new SolicitudFinalizadaException(codigo);
                }
            }
        }
    }

    private static boolean existeReserva(Connection conexion, String codigo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT 1 FROM reserva WHERE codigo = ?")) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private static boolean existeSubtipo(Connection conexion, String tabla, String codigo) throws SQLException {
        String sql = "SELECT 1 FROM " + tabla + " WHERE reserva_codigo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private static void rollback(Connection conexion, Exception causa) {
        try {
            conexion.rollback();
        } catch (SQLException e) {
            causa.addSuppressed(e);
        }
    }

    private static boolean esCodigoDuplicado(SQLException e) {
        return "23000".equals(e.getSQLState()) && e.getErrorCode() == 1062;
    }
}
