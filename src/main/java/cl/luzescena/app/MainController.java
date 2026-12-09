package cl.luzescena.app;

import cl.luzescena.modelo.*;
import cl.luzescena.dao.ConexionBD;
import cl.luzescena.repositorio.SolicitudRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {
    @FXML private VBox solicitudesPane, organizadoresPane;
    @FXML private TableView<ReservaIluminacion> tablaSolicitudes;
    @FXML private TableColumn<ReservaIluminacion, String> colCodigo, colTipo, colDescripcion, colOrganizador, colEstado;
    @FXML private TableColumn<ReservaIluminacion, Integer> colJornadas, colValor;
    @FXML private Label totalSolicitudesLabel, pendientesLabel, procesoLabel, cotizacionLabel, detalleLabel1, detalleLabel2;
    @FXML private TextField codigoField, descripcionField, jornadasField, detalleField1, buscarSolicitudField;
    @FXML private ComboBox<String> tipoCombo;
    @FXML private ComboBox<Organizador> organizadorCombo;
    @FXML private ComboBox<EstadoSolicitud> estadoCombo;
    @FXML private ComboBox<Object> detalleCombo;
    @FXML private ComboBox<Soporte> soporteCombo;
    @FXML private Label soporteLabel;
    @FXML private TableView<Organizador> tablaOrganizadores;
    @FXML private TableColumn<Organizador, String> orgCodigoCol, orgNombreCol, orgCorreoCol;
    @FXML private TextField orgCodigoField, orgNombreField, orgCorreoField;

    private final SolicitudRepository repository = new SolicitudRepository();
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private final ObservableList<ReservaIluminacion> solicitudes = FXCollections.observableArrayList();
    private FilteredList<ReservaIluminacion> solicitudesFiltradas;

    @FXML public void initialize() {
        colCodigo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDescripcion()));
        colOrganizador.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getOrganizador().getNombre()));
        colJornadas.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getCantidadJornadas()));
        colEstado.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstado().toString()));
        colEstado.setCellFactory(tc -> new TableCell<>() {
            private final Label badge = new Label();

            {
                badge.getStyleClass().add("estado-badge");
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            }

            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                badge.getStyleClass().removeAll("estado-pendiente", "estado-proceso", "estado-finalizada");
                if (empty || estado == null) {
                    setGraphic(null);
                } else {
                    badge.setText(estado);
                    badge.getStyleClass().add(switch (estado) {
                        case "Pendiente" -> "estado-pendiente";
                        case "En proceso" -> "estado-proceso";
                        case "Finalizada" -> "estado-finalizada";
                        default -> "estado-proceso";
                    });
                    setGraphic(badge);
                }
            }
        });
        colValor.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().calcularValor()));
        colValor.setCellFactory(tc -> new TableCell<>() { @Override protected void updateItem(Integer v, boolean empty) { super.updateItem(v, empty); setText(empty || v == null ? null : moneda.format(v)); }});
        solicitudesFiltradas = new FilteredList<>(solicitudes, solicitud -> true);
        tablaSolicitudes.setItems(solicitudesFiltradas);
        buscarSolicitudField.textProperty().addListener((o, anterior, nuevo) -> aplicarBusqueda(nuevo));
        orgCodigoCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCodigo()));
        orgNombreCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));
        orgCorreoCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCorreo()));
        tipoCombo.setItems(FXCollections.observableArrayList("Foco LED", "Proyector"));
        soporteCombo.setItems(FXCollections.observableArrayList(Soporte.values()));
        estadoCombo.setItems(FXCollections.observableArrayList(EstadoSolicitud.values()));
        estadoCombo.setDisable(true);
        tipoCombo.setOnAction(e -> configurarDetalles());
        detalleField1.textProperty().addListener((o,a,b) -> actualizarCotizacion());
        jornadasField.textProperty().addListener((o,a,b) -> actualizarCotizacion());
        detalleCombo.valueProperty().addListener((o,a,b) -> actualizarCotizacion());
        soporteCombo.valueProperty().addListener((o,a,b) -> actualizarCotizacion());
        tablaSolicitudes.getSelectionModel().selectedItemProperty().addListener((o,a,b) -> cargarSolicitud(b));
        tablaOrganizadores.getSelectionModel().selectedItemProperty().addListener((o,a,b) -> cargarOrganizador(b));
        limpiarSolicitud();
        limpiarOrganizador();
        try (var conexion = ConexionBD.obtenerConexion()) {
            recargarTodo();
        } catch (Exception e) {
            solicitudes.clear();
            tablaOrganizadores.setItems(FXCollections.observableArrayList());
            totalSolicitudesLabel.setText("0");
            pendientesLabel.setText("0");
            procesoLabel.setText("0");
            error(e);
        }
    }

    @FXML private void mostrarSolicitudes() { solicitudesPane.setVisible(true); solicitudesPane.setManaged(true); organizadoresPane.setVisible(false); organizadoresPane.setManaged(false); }
    @FXML private void mostrarOrganizadores() { solicitudesPane.setVisible(false); solicitudesPane.setManaged(false); organizadoresPane.setVisible(true); organizadoresPane.setManaged(true); recargarOrganizadores(); }

    private void recargarTodo() { recargarSolicitudes(); recargarOrganizadores(); cargarComboOrganizadores(); }
    private void recargarSolicitudes() {
        try {
            String codigoSeleccionado = tablaSolicitudes.getSelectionModel().getSelectedItem() == null
                    ? null : tablaSolicitudes.getSelectionModel().getSelectedItem().getCodigo();
            var lista = repository.listarSolicitudes();
            tablaSolicitudes.getSelectionModel().clearSelection();
            solicitudes.setAll(lista);
            if (codigoSeleccionado != null) {
                solicitudesFiltradas.stream()
                        .filter(solicitud -> solicitud.getCodigo().equals(codigoSeleccionado))
                        .findFirst()
                        .ifPresent(tablaSolicitudes.getSelectionModel()::select);
            }
            totalSolicitudesLabel.setText(String.valueOf(lista.size()));
            pendientesLabel.setText(String.valueOf(lista.stream().filter(x -> x.getEstado() == EstadoSolicitud.PENDIENTE).count()));
            procesoLabel.setText(String.valueOf(lista.stream().filter(x -> x.getEstado() == EstadoSolicitud.EN_PROCESO).count()));
        } catch (Exception e) { error(e); }
    }
    private void recargarOrganizadores() { try { tablaOrganizadores.setItems(FXCollections.observableArrayList(repository.listarOrganizadores())); } catch (Exception e) { error(e); } }
    private void cargarComboOrganizadores() { try { organizadorCombo.setItems(FXCollections.observableArrayList(repository.listarOrganizadores())); } catch (Exception e) { error(e); } }
    private void recargarTrasCambio() { recargarTodo(); }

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
            texto.append(' ').append(foco.getPotenciaWatts()).append(' ')
                    .append(foco.getMontaje()).append(' ').append(foco.getMontaje().name());
        } else if (solicitud instanceof Proyector proyector) {
            texto.append(' ').append(proyector.getResolucion()).append(' ')
                    .append(proyector.getResolucion().name()).append(' ')
                    .append(proyector.getSoporte()).append(' ').append(proyector.getSoporte().name());
        }
        return texto.toString();
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private void configurarDetalles() {
        boolean foco = "Foco LED".equals(tipoCombo.getValue());
        detalleLabel1.setText(foco ? "Potencia (W)" : "Resolución"); detalleLabel2.setText(foco ? "Montaje" : "Soporte");
        detalleField1.setPromptText(foco ? "Ej. 100" : "No aplica"); detalleField1.setDisable(!foco);
        detalleCombo.getItems().clear();
        detalleCombo.setValue(null);
        if (foco) detalleCombo.getItems().addAll(Montaje.values()); else detalleCombo.getItems().addAll(Resolucion.values());
        soporteCombo.setDisable(foco); soporteLabel.setDisable(foco);
        detalleCombo.setPromptText(foco ? "Seleccionar montaje" : "Seleccionar resolución"); actualizarCotizacion();
    }
    private void actualizarCotizacion() {
        try {
            int jornadas = Integer.parseInt(jornadasField.getText()); int valor = 0;
            if ("Foco LED".equals(tipoCombo.getValue())) {
                int watts = Integer.parseInt(detalleField1.getText()); Montaje m = (Montaje) detalleCombo.getValue(); if (m != null) valor = jornadas * watts * m.getTarifaPorWatt();
            } else if ("Proyector".equals(tipoCombo.getValue())) {
                Resolucion r = (Resolucion) detalleCombo.getValue(); Soporte s = soporteCombo.getValue(); if (r != null && s != null) valor = jornadas * (r.getTarifa() + s.getRecargo());
            }
            cotizacionLabel.setText("Valor estimado: " + moneda.format(valor));
        } catch (Exception e) { cotizacionLabel.setText("Valor estimado: —"); }
    }

    @FXML private void guardarSolicitud() {
        try { ReservaIluminacion r = construirSolicitud(EstadoSolicitud.PENDIENTE); repository.registrarSolicitud(r); recargarTrasCambio(); limpiarSolicitud(); info("Solicitud registrada correctamente."); } catch (Exception e) { error(e); }
    }
    @FXML private void actualizarSolicitud() {
        try { ReservaIluminacion seleccion = tablaSolicitudes.getSelectionModel().getSelectedItem(); if (seleccion == null) throw new IllegalArgumentException("Selecciona una solicitud de la tabla.");
            ReservaIluminacion r = construirSolicitud(seleccion.getEstado());
            repository.actualizarSolicitud(r);
            recargarTrasCambio();
            info("Solicitud actualizada.");
        } catch (Exception e) { error(e); }
    }
    private ReservaIluminacion construirSolicitud(EstadoSolicitud estado) {
        Organizador org = organizadorCombo.getValue(); if (org == null) throw new IllegalArgumentException("Debes seleccionar un organizador.");
        String codigo = codigoField.getText().trim(), desc = descripcionField.getText().trim(); int jornadas = Integer.parseInt(jornadasField.getText().trim());
        if ("Foco LED".equals(tipoCombo.getValue())) return new FocoLED(codigo, desc, jornadas, estado, org, Integer.parseInt(detalleField1.getText().trim()), (Montaje) detalleCombo.getValue());
        if ("Proyector".equals(tipoCombo.getValue())) return new Proyector(codigo, desc, jornadas, estado, org, (Resolucion) detalleCombo.getValue(), soporteCombo.getValue());
        throw new IllegalArgumentException("Selecciona un tipo de equipo.");
    }
    @FXML private void avanzarEstado() {
        try {
            ReservaIluminacion actual = tablaSolicitudes.getSelectionModel().getSelectedItem();
            if (actual == null) throw new IllegalArgumentException("Selecciona una solicitud.");
            EstadoSolicitud siguiente = actual.getEstado().siguiente();
            ReservaIluminacion actualizada = conEstado(actual, siguiente);
            repository.actualizarSolicitud(actualizada);
            recargarSolicitudes();
            info("Estado actualizado a " + siguiente + ".");
        } catch (Exception e) { error(e); }
    }

    private ReservaIluminacion conEstado(ReservaIluminacion solicitud, EstadoSolicitud estado) {
        if (solicitud instanceof FocoLED foco) {
            return new FocoLED(foco.getCodigo(), foco.getDescripcion(), foco.getCantidadJornadas(), estado,
                    foco.getOrganizador(), foco.getPotenciaWatts(), foco.getMontaje());
        }
        if (solicitud instanceof Proyector proyector) {
            return new Proyector(proyector.getCodigo(), proyector.getDescripcion(),
                    proyector.getCantidadJornadas(), estado, proyector.getOrganizador(),
                    proyector.getResolucion(), proyector.getSoporte());
        }
        throw new IllegalArgumentException("Tipo de solicitud no reconocido.");
    }
    @FXML private void eliminarSolicitud() { try { ReservaIluminacion r = tablaSolicitudes.getSelectionModel().getSelectedItem(); if (r == null) throw new IllegalArgumentException("Selecciona una solicitud."); confirmar("¿Eliminar la solicitud " + r.getCodigo() + "?", () -> { try { repository.eliminarSolicitud(r.getCodigo()); recargarTodo(); limpiarSolicitud(); } catch (Exception e) { error(e); } }); } catch (Exception e) { error(e); } }
    private void cargarSolicitud(ReservaIluminacion r) {
        if (r == null) return; codigoField.setText(r.getCodigo()); codigoField.setDisable(true); descripcionField.setText(r.getDescripcion()); jornadasField.setText(String.valueOf(r.getCantidadJornadas())); organizadorCombo.setValue(r.getOrganizador()); estadoCombo.setValue(r.getEstado());
        if (r instanceof FocoLED f) { tipoCombo.setValue("Foco LED"); configurarDetalles(); detalleField1.setText(String.valueOf(f.getPotenciaWatts())); detalleCombo.setValue(f.getMontaje()); }
        else if (r instanceof Proyector p) { tipoCombo.setValue("Proyector"); configurarDetalles(); detalleCombo.setValue(p.getResolucion()); soporteCombo.setValue(p.getSoporte()); }
        actualizarCotizacion();
    }
    @FXML private void limpiarSolicitud() { tablaSolicitudes.getSelectionModel().clearSelection(); codigoField.clear(); codigoField.setDisable(false); descripcionField.clear(); jornadasField.setText("1"); tipoCombo.setValue("Foco LED"); estadoCombo.setValue(EstadoSolicitud.PENDIENTE); detalleField1.clear(); detalleCombo.setValue(null); soporteCombo.setValue(Soporte.MESA); configurarDetalles(); cotizacionLabel.setText("Valor estimado: —"); }

    @FXML private void guardarOrganizador() { try { repository.registrarOrganizador(new Organizador(orgCodigoField.getText(), orgNombreField.getText(), orgCorreoField.getText())); recargarOrganizadores(); cargarComboOrganizadores(); limpiarOrganizador(); info("Organizador registrado."); } catch (Exception e) { error(e); } }
    @FXML private void actualizarOrganizador() { try { Organizador actual = tablaOrganizadores.getSelectionModel().getSelectedItem(); if (actual == null) throw new IllegalArgumentException("Selecciona un organizador."); repository.actualizarOrganizador(new Organizador(actual.getCodigo(), orgNombreField.getText(), orgCorreoField.getText())); recargarTodo(); info("Organizador actualizado."); } catch (Exception e) { error(e); } }
    @FXML private void eliminarOrganizador() { try { Organizador o = tablaOrganizadores.getSelectionModel().getSelectedItem(); if (o == null) throw new IllegalArgumentException("Selecciona un organizador."); confirmar("¿Eliminar el organizador " + o.getNombre() + "?", () -> { try { repository.eliminarOrganizador(o.getCodigo()); recargarOrganizadores(); cargarComboOrganizadores(); limpiarOrganizador(); } catch (Exception e) { error(e); } }); } catch (Exception e) { error(e); } }
    private void cargarOrganizador(Organizador o) { if (o != null) { orgCodigoField.setText(o.getCodigo()); orgCodigoField.setDisable(true); orgNombreField.setText(o.getNombre()); orgCorreoField.setText(o.getCorreo()); } }
    @FXML private void limpiarOrganizador() { tablaOrganizadores.getSelectionModel().clearSelection(); orgCodigoField.clear(); orgCodigoField.setDisable(false); orgNombreField.clear(); orgCorreoField.clear(); }

    private void confirmar(String mensaje, Runnable accion) { Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO); a.setHeaderText(null); if (a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) accion.run(); }
    private void info(String mensaje) { Alert a = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK); a.setHeaderText(null); a.showAndWait(); }
    private void error(Exception e) { Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage() == null ? "Ocurrió un error." : e.getMessage(), ButtonType.OK); a.setHeaderText("No se pudo completar la operación"); a.showAndWait(); }
}
