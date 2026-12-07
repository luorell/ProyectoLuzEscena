package cl.luzescena.dao;

import cl.luzescena.modelo.Organizador;

import java.util.List;
import java.util.Optional;

/** Operaciones de persistencia para organizadores. */
public interface OrganizadorDAO {
    void guardar(Organizador organizador);

    Optional<Organizador> buscarPorCodigo(String codigo);

    List<Organizador> listarTodos();

    void actualizar(Organizador organizador);

    void eliminar(String codigo);
}
