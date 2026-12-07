package cl.luzescena.dao;

import cl.luzescena.excepciones.CodigoDuplicadoException;
import cl.luzescena.excepciones.PersistenciaException;
import cl.luzescena.modelo.Organizador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación MySQL de las operaciones de organizadores. */
public class OrganizadorDAOMySQL implements OrganizadorDAO {
    private static final String COLUMNAS = "codigo, nombre, correo";

    @Override
    public void guardar(Organizador organizador) {
        String sql = "INSERT INTO organizador (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, organizador.getCodigo());
            sentencia.setString(2, organizador.getNombre());
            sentencia.setString(3, organizador.getCorreo());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            if (esCodigoDuplicado(e)) {
                throw new CodigoDuplicadoException("Ya existe un organizador con el código "
                        + organizador.getCodigo() + ".");
            }
            throw new PersistenciaException("No fue posible guardar el organizador "
                    + organizador.getCodigo() + ".", e);
        }
    }

    @Override
    public Optional<Organizador> buscarPorCodigo(String codigo) {
        String sql = "SELECT " + COLUMNAS + " FROM organizador WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar el organizador " + codigo + ".", e);
        }
    }

    @Override
    public List<Organizador> listarTodos() {
        String sql = "SELECT " + COLUMNAS + " FROM organizador ORDER BY codigo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            List<Organizador> organizadores = new ArrayList<>();
            while (resultado.next()) {
                organizadores.add(mapear(resultado));
            }
            return List.copyOf(organizadores);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los organizadores.", e);
        }
    }

    @Override
    public void actualizar(Organizador organizador) {
        String sql = "UPDATE organizador SET nombre = ?, correo = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, organizador.getNombre());
            sentencia.setString(2, organizador.getCorreo());
            sentencia.setString(3, organizador.getCodigo());
            if (sentencia.executeUpdate() == 0 && buscarPorCodigo(organizador.getCodigo()).isEmpty()) {
                throw new PersistenciaException("No existe el organizador " + organizador.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el organizador "
                    + organizador.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM organizador WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el organizador " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el organizador " + codigo
                    + ". Verifica que no tenga reservas asociadas.", e);
        }
    }

    private static Organizador mapear(ResultSet resultado) throws SQLException {
        return new Organizador(
                resultado.getString("codigo"),
                resultado.getString("nombre"),
                resultado.getString("correo"));
    }

    private static boolean esCodigoDuplicado(SQLException e) {
        return "23000".equals(e.getSQLState()) && e.getErrorCode() == 1062;
    }
}
