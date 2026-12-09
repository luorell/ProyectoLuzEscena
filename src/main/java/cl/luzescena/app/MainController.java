package cl.luzescena.app;

import cl.luzescena.modelo.*;
import cl.luzescena.repositorio.SolicitudRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {
    @FXML private javafx.scene.layout.VBox solicitudesPane, organizadoresPane;
    @FXML private TableView<ReservaIluminacion> tablaSolicitudes;
    @FXML private TableColumn<ReservaIluminacion, String> colCodigo, colTipo, colDescripcion, colOrganizador, colEstado;
    @FXML private TableColumn<ReservaIluminacion, Integer> colJornadas, colValor;
    @FXML private Label totalSolicitudesLabel, pendientesLabel, procesoLabel;
    @FXML private TextField buscarSolicitudField;
    @FXML private TableView<Organizador> tablaOrganizadores;
    @FXML private TableColumn<Organizador, String> orgCodigoCol, orgNombreCol, orgCorreoCol;
    @FXML private TextField orgCodigoField, orgNombreField, orgCorreoField;

    private final SolicitudRepository repository;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private final ObservableList<ReservaIluminacion> solicitudes = FXCollections.observableArrayList();
    private FilteredList<ReservaIluminacion> solicitudesFiltradas;

    public MainController(SolicitudRepository repository) { this.repository = repository; }

    @FXML public void initialize() {
        colCodigo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDescripcion()));
        colOrganizador.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getOrganizador().getNombre()));
        colJornadas.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getCantidadJornadas()));
        colEstado.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().calcularValor()));
        colValor.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : moneda.format(value));
            }
        });
        tablaSolicitudes.setRowFactory(table -> new TableRow<>() {
            @Override protected void updateItem(ReservaIluminacion item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("estado-pendiente", "estado-proceso", "estado-finalizada");
                if (!empty && item != null) getStyleClass().add(switch (item.getEstado()) {
                    case PENDIENTE -> "estado-pendiente";
                    case EN_PROCESO -> "estado-proceso";
                    case FINALIZADA -> "estado-finalizada";
                });
            }
        });
        solicitudesFiltradas = new FilteredList<>(solicitudes, solicitud -> true);
        tablaSolicitudes.setItems(solicitudesFiltradas);
        buscarSolicitudField.textProperty().addListener((o, a, b) -> aplicarBusqueda(b));
        orgCodigoCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCodigo()));
        orgNombreCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));
        orgCorreoCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCorreo()));
        tablaOrganizadores.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> cargarOrganizador(b));
        limpiarOrganizador();
        recargarTodo();
    }

    @FXML private void mostrarSolicitudes() { solicitudesPane.setVisible(true); solicitudesPane.setManaged(true); organizadoresPane.setVisible(false); organizadoresPane.setManaged(false); }
    @FXML private void mostrarOrganizadores() { solicitudesPane.setVisible(false); solicitudesPane.setManaged(false); organizadoresPane.setVisible(true); organizadoresPane.setManaged(true); recargarOrganizadores(); }

    private void recargarTodo() { recargarSolicitudes(); recargarOrganizadores(); }
    private void recargarSolicitudes() {
        try {
            var lista = repository.listarSolicitudes();
            solicitudes.setAll(lista);
            totalSolicitudesLabel.setText(String.valueOf(lista.size()));
            pendientesLabel.setText(String.valueOf(lista.stream().filter(x -> x.getEstado() == EstadoSolicitud.PENDIENTE).count()));
            procesoLabel.setText(String.valueOf(lista.stream().filter(x -> x.getEstado() == EstadoSolicitud.EN_PROCESO).count()));
        } catch (Exception e) { error(e); }
    }
    private void recargarOrganizadores() {
        try { tablaOrganizadores.setItems(FXCollections.observableArrayList(repository.listarOrganizadores())); }
        catch (Exception e) { error(e); }
    }

    private void aplicarBusqueda(String texto) {
        String consulta = normalizar(texto);
        solicitudesFiltradas.setPredicate(solicitud -> consulta.isEmpty()
                || normalizar(textoBuscable(solicitud)).contains(consulta));
    }

    private String textoBuscable(ReservaIluminacion solicitud) {
        StringBuilder texto = new StringBuilder()
                .append(solicitud.getCodigo()).append(' ')
                .append(solicitud.getTipo()).append(' ')
                .append(solicitud.getDescripcion()).append(' ')
                .append(solicitud.getOrganizador().getNombre()).append(' ')
                .append(solicitud.getOrganizador().getCorreo()).append(' ')
                .append(solicitud.getEstado().getEtiqueta()).append(' ')
                .append(solicitud.calcularValor());

        if (solicitud instanceof FocoLED foco) {
            texto.append(' ').append(foco.getPotenciaWatts()).append(" W ")
                    .append(foco.getMontaje()).append(' ').append(foco.getMontaje().name());
        } else if (solicitud instanceof Proyector proyector) {
            texto.append(' ').append(proyector.getResolucion()).append(' ')
                    .append(proyector.getResolucion().name()).append(' ')
                    .append(proyector.getSoporte()).append(' ').append(proyector.getSoporte().name());
        }
        return texto.toString();
    }
    private String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();
    }

    @FXML private void nuevaSolicitud() { abrirFormulario(null); }
    @FXML private void editarSolicitud() {
        ReservaIluminacion seleccion = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccion == null) { error(new IllegalArgumentException("Selecciona una solicitud para editar.")); return; }
        abrirFormulario(seleccion);
    }
    private void abrirFormulario(ReservaIluminacion solicitud) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("solicitud-form.fxml"));
            loader.setControllerFactory(type -> {
                if (type == FormularioController.class) return new FormularioController(repository);
                throw new IllegalStateException("Controlador FXML no registrado: " + type.getName());
            });
            Scene scene = new Scene(loader.load());
            FormularioController controller = loader.getController();
            Stage dialog = new Stage();
            dialog.initModality(Modality.WINDOW_MODAL);
            Window owner = tablaSolicitudes.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.setTitle(solicitud == null ? "Nueva solicitud" : "Editar solicitud " + solicitud.getCodigo());
            dialog.setScene(scene);
            controller.configurar(solicitud, () -> { recargarTodo(); if (solicitud != null) seleccionarSolicitud(solicitud.getCodigo()); });
            dialog.showAndWait();
        } catch (IOException e) { error(e); }
    }
    private void seleccionarSolicitud(String codigo) {
        solicitudesFiltradas.stream().filter(s -> s.getCodigo().equals(codigo)).findFirst().ifPresent(tablaSolicitudes.getSelectionModel()::select);
    }

    @FXML private void avanzarEstado() {
        try {
            ReservaIluminacion actual = tablaSolicitudes.getSelectionModel().getSelectedItem();
            if (actual == null) throw new IllegalArgumentException("Selecciona una solicitud.");
            repository.actualizarSolicitud(conEstado(actual, actual.getEstado().siguiente()));
            recargarSolicitudes(); seleccionarSolicitud(actual.getCodigo());
            info("Estado actualizado a " + actual.getEstado().siguiente() + ".");
        } catch (Exception e) { error(e); }
    }
    private ReservaIluminacion conEstado(ReservaIluminacion r, EstadoSolicitud estado) {
        if (r instanceof FocoLED f) return new FocoLED(f.getCodigo(), f.getDescripcion(), f.getCantidadJornadas(), estado, f.getOrganizador(), f.getPotenciaWatts(), f.getMontaje());
        if (r instanceof Proyector p) return new Proyector(p.getCodigo(), p.getDescripcion(), p.getCantidadJornadas(), estado, p.getOrganizador(), p.getResolucion(), p.getSoporte());
        throw new IllegalArgumentException("Tipo de solicitud no reconocido.");
    }
    @FXML private void eliminarSolicitud() {
        ReservaIluminacion r = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (r == null) { error(new IllegalArgumentException("Selecciona una solicitud.")); return; }
        confirmar("¿Eliminar la solicitud " + r.getCodigo() + "?", () -> {
            try { repository.eliminarSolicitud(r.getCodigo()); recargarTodo(); }
            catch (Exception e) { error(e); }
        });
    }

    @FXML private void guardarOrganizador() {
        try { repository.registrarOrganizador(new Organizador(orgCodigoField.getText(), orgNombreField.getText(), orgCorreoField.getText())); recargarOrganizadores(); limpiarOrganizador(); info("Organizador registrado."); }
        catch (Exception e) { error(e); }
    }
    @FXML private void actualizarOrganizador() {
        try {
            Organizador actual = tablaOrganizadores.getSelectionModel().getSelectedItem();
            if (actual == null) throw new IllegalArgumentException("Selecciona un organizador.");
            repository.actualizarOrganizador(new Organizador(actual.getCodigo(), orgNombreField.getText(), orgCorreoField.getText()));
            recargarOrganizadores(); info("Organizador actualizado.");
        } catch (Exception e) { error(e); }
    }
    @FXML private void eliminarOrganizador() {
        Organizador o = tablaOrganizadores.getSelectionModel().getSelectedItem();
        if (o == null) { error(new IllegalArgumentException("Selecciona un organizador.")); return; }
        confirmar("¿Eliminar el organizador " + o.getNombre() + "?", () -> {
            try { repository.eliminarOrganizador(o.getCodigo()); recargarOrganizadores(); limpiarOrganizador(); }
            catch (Exception e) { error(e); }
        });
    }
    private void cargarOrganizador(Organizador o) { if (o != null) { orgCodigoField.setText(o.getCodigo()); orgCodigoField.setDisable(true); orgNombreField.setText(o.getNombre()); orgCorreoField.setText(o.getCorreo()); } }
    @FXML private void limpiarOrganizador() { if (tablaOrganizadores != null) tablaOrganizadores.getSelectionModel().clearSelection(); orgCodigoField.clear(); orgCodigoField.setDisable(false); orgNombreField.clear(); orgCorreoField.clear(); }

    private void confirmar(String mensaje, Runnable accion) { Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO); a.setHeaderText(null); if (a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) accion.run(); }
    private void info(String mensaje) { Alert a = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK); a.setHeaderText(null); a.showAndWait(); }
    private void error(Exception e) { Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage() == null ? "Ocurrió un error." : e.getMessage(), ButtonType.OK); a.setHeaderText("No se pudo completar la operación"); a.showAndWait(); }
}
