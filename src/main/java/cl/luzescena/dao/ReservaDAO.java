package cl.luzescena.dao;

import cl.luzescena.modelo.ReservaIluminacion;

import java.util.List;
import java.util.Optional;

/** Operaciones de persistencia para solicitudes de iluminación. */
public interface ReservaDAO {
    void guardar(ReservaIluminacion reserva);

    Optional<ReservaIluminacion> buscarPorCodigo(String codigo);

    List<ReservaIluminacion> listarTodas();

    void actualizar(ReservaIluminacion reserva);

    void eliminar(String codigo);
}
