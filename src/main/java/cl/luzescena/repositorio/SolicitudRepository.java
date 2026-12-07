package cl.luzescena.repositorio;

import cl.luzescena.dao.OrganizadorDAO;
import cl.luzescena.dao.OrganizadorDAOMySQL;
import cl.luzescena.dao.ReservaDAO;
import cl.luzescena.dao.ReservaDAOMySQL;
import cl.luzescena.excepciones.ValidacionException;
import cl.luzescena.modelo.Organizador;
import cl.luzescena.modelo.ReservaIluminacion;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Fachada de persistencia para solicitudes y sus organizadores. */
public class SolicitudRepository {
    private final ReservaDAO reservaDAO;
    private final OrganizadorDAO organizadorDAO;

    public SolicitudRepository() {
        this(new ReservaDAOMySQL(), new OrganizadorDAOMySQL());
    }

    public SolicitudRepository(ReservaDAO reservaDAO, OrganizadorDAO organizadorDAO) {
        this.reservaDAO = Objects.requireNonNull(reservaDAO, "El DAO de reservas es obligatorio.");
        this.organizadorDAO = Objects.requireNonNull(organizadorDAO, "El DAO de organizadores es obligatorio.");
    }

    public List<ReservaIluminacion> listarSolicitudes() {
        return reservaDAO.listarTodas();
    }

    public Optional<ReservaIluminacion> buscarSolicitud(String codigo) {
        return reservaDAO.buscarPorCodigo(codigo);
    }

    public void registrarSolicitud(ReservaIluminacion solicitud) {
        verificarOrganizadorExiste(solicitud.getOrganizador());
        reservaDAO.guardar(solicitud);
    }

    public void actualizarSolicitud(ReservaIluminacion solicitud) {
        verificarOrganizadorExiste(solicitud.getOrganizador());
        reservaDAO.actualizar(solicitud);
    }

    public void eliminarSolicitud(String codigo) {
        reservaDAO.eliminar(codigo);
    }

    public List<Organizador> listarOrganizadores() {
        return organizadorDAO.listarTodos();
    }

    public Optional<Organizador> buscarOrganizador(String codigo) {
        return organizadorDAO.buscarPorCodigo(codigo);
    }

    public void registrarOrganizador(Organizador organizador) {
        organizadorDAO.guardar(organizador);
    }

    public void actualizarOrganizador(Organizador organizador) {
        organizadorDAO.actualizar(organizador);
    }

    public void eliminarOrganizador(String codigo) {
        organizadorDAO.eliminar(codigo);
    }

    private void verificarOrganizadorExiste(Organizador organizador) {
        Objects.requireNonNull(organizador, "La solicitud debe tener un organizador.");
        if (organizadorDAO.buscarPorCodigo(organizador.getCodigo()).isEmpty()) {
            throw new ValidacionException("No existe el organizador " + organizador.getCodigo() + ".");
        }
    }
}
