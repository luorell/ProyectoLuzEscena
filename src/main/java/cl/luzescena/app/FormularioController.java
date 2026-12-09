package cl.luzescena.app;

import cl.luzescena.modelo.*;
import cl.luzescena.repositorio.SolicitudRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioController {
    @FXML private TextField codigoField, descripcionField, jornadasField, potenciaField;
    @FXML private ComboBox<String> tipoCombo;
    @FXML private ComboBox<Organizador> organizadorCombo;
    @FXML private ComboBox<Montaje> montajeCombo;
    @FXML private ComboBox<Resolucion> resolucionCombo;
    @FXML private ComboBox<Soporte> soporteCombo;
    @FXML private GridPane focoPane, proyectorPane;
    @FXML private Label cotizacionLabel, tituloLabel;

    private final SolicitudRepository repository;
    private ReservaIluminacion original;
    private Runnable alGuardar = () -> {};
    private final java.text.NumberFormat moneda = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "CL"));

    public FormularioController(SolicitudRepository repository) { this.repository = repository; }

    @FXML private void initialize() {
        tipoCombo.setItems(FXCollections.observableArrayList("Foco LED", "Proyector"));
        montajeCombo.setItems(FXCollections.observableArrayList(Montaje.values()));
        resolucionCombo.setItems(FXCollections.observableArrayList(Resolucion.values()));
        soporteCombo.setItems(FXCollections.observableArrayList(Soporte.values()));
        tipoCombo.valueProperty().addListener((o, a, b) -> { actualizarTipo(); actualizarCotizacion(); });
        jornadasField.textProperty().addListener((o, a, b) -> actualizarCotizacion());
        potenciaField.textProperty().addListener((o, a, b) -> actualizarCotizacion());
        montajeCombo.valueProperty().addListener((o, a, b) -> actualizarCotizacion());
        resolucionCombo.valueProperty().addListener((o, a, b) -> actualizarCotizacion());
        soporteCombo.valueProperty().addListener((o, a, b) -> actualizarCotizacion());
        actualizarTipo();
    }

    public void configurar(ReservaIluminacion solicitud, Runnable alGuardar) {
        this.original = solicitud;
        this.alGuardar = alGuardar == null ? () -> {} : alGuardar;
        try { organizadorCombo.setItems(FXCollections.observableArrayList(repository.listarOrganizadores())); }
        catch (Exception e) { error(e); }
        if (solicitud == null) {
            tituloLabel.setText("Registrar solicitud");
            jornadasField.setText("1"); tipoCombo.setValue("Foco LED"); soporteCombo.setValue(Soporte.MESA);
            codigoField.requestFocus();
        } else {
            if (solicitud.getEstado() == EstadoSolicitud.FINALIZADA) {
                error(new IllegalArgumentException("Una solicitud finalizada no puede modificarse.")); cerrar(); return;
            }
            tituloLabel.setText("Editar solicitud " + solicitud.getCodigo());
            codigoField.setText(solicitud.getCodigo()); codigoField.setDisable(true);
            // La persistencia actualiza los atributos del subtipo, pero no convierte el tipo de equipo.
            tipoCombo.setDisable(true);
            descripcionField.setText(solicitud.getDescripcion()); jornadasField.setText(String.valueOf(solicitud.getCantidadJornadas()));
            organizadorCombo.setValue(solicitud.getOrganizador());
            if (solicitud instanceof FocoLED foco) {
                tipoCombo.setValue("Foco LED"); potenciaField.setText(String.valueOf(foco.getPotenciaWatts())); montajeCombo.setValue(foco.getMontaje());
            } else if (solicitud instanceof Proyector proyector) {
                tipoCombo.setValue("Proyector"); resolucionCombo.setValue(proyector.getResolucion()); soporteCombo.setValue(proyector.getSoporte());
            }
        }
        actualizarTipo(); actualizarCotizacion();
    }

    private void actualizarTipo() {
        boolean foco = "Foco LED".equals(tipoCombo.getValue());
        focoPane.setVisible(foco); focoPane.setManaged(foco);
        proyectorPane.setVisible(!foco); proyectorPane.setManaged(!foco);
    }
    private void actualizarCotizacion() {
        try {
            int dias = Integer.parseInt(jornadasField.getText().trim());
            int valor;
            if ("Foco LED".equals(tipoCombo.getValue())) {
                valor = dias * Integer.parseInt(potenciaField.getText().trim()) * (montajeCombo.getValue() == null ? 0 : montajeCombo.getValue().getTarifaPorWatt());
            } else {
                valor = dias * ((resolucionCombo.getValue() == null ? 0 : resolucionCombo.getValue().getTarifa()) + (soporteCombo.getValue() == null ? 0 : soporteCombo.getValue().getRecargo()));
            }
            cotizacionLabel.setText("Valor estimado: " + moneda.format(valor));
        } catch (RuntimeException e) { cotizacionLabel.setText("Valor estimado: —"); }
    }

    @FXML private void guardar() {
        try {
            Organizador organizador = organizadorCombo.getValue();
            if (organizador == null) throw new IllegalArgumentException("Selecciona un organizador.");
            String codigo = codigoField.getText().trim();
            String descripcion = descripcionField.getText().trim();
            int jornadas = Integer.parseInt(jornadasField.getText().trim());
            EstadoSolicitud estado = original == null ? EstadoSolicitud.PENDIENTE : original.getEstado();
            ReservaIluminacion solicitud;
            if ("Foco LED".equals(tipoCombo.getValue())) {
                solicitud = new FocoLED(codigo, descripcion, jornadas, estado, organizador,
                        Integer.parseInt(potenciaField.getText().trim()), montajeCombo.getValue());
            } else if ("Proyector".equals(tipoCombo.getValue())) {
                solicitud = new Proyector(codigo, descripcion, jornadas, estado, organizador,
                        resolucionCombo.getValue(), soporteCombo.getValue());
            } else throw new IllegalArgumentException("Selecciona un tipo de equipo.");
            if (original == null) repository.registrarSolicitud(solicitud); else repository.actualizarSolicitud(solicitud);
            alGuardar.run(); cerrar();
        } catch (Exception e) { error(e); }
    }

    @FXML private void registrarOrganizador() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Registrar organizador"); dialog.setHeaderText("Datos del nuevo organizador");
        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);
        TextField codigo = new TextField(); codigo.setPromptText("ENT-0001");
        TextField nombre = new TextField(); nombre.setPromptText("Nombre de la entidad");
        TextField correo = new TextField(); correo.setPromptText("contacto@empresa.cl");
        GridPane campos = new GridPane(); campos.setHgap(10); campos.setVgap(10);
        campos.addRow(0, new Label("Código"), codigo); campos.addRow(1, new Label("Nombre"), nombre); campos.addRow(2, new Label("Correo"), correo);
        dialog.getDialogPane().setContent(campos);
        Node botonGuardar = dialog.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                Organizador nuevo = new Organizador(codigo.getText(), nombre.getText(), correo.getText());
                repository.registrarOrganizador(nuevo);
                organizadorCombo.setItems(FXCollections.observableArrayList(repository.listarOrganizadores()));
                organizadorCombo.setValue(nuevo);
            } catch (Exception e) { error(e); event.consume(); }
        });
        dialog.showAndWait();
    }

    @FXML private void cancelar() { cerrar(); }
    private void cerrar() { if (codigoField.getScene() != null) ((Stage) codigoField.getScene().getWindow()).close(); }
    private void error(Exception e) {
        Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage() == null ? "Ocurrió un error." : e.getMessage(), ButtonType.OK);
        a.setHeaderText("No se pudo completar la operación"); a.showAndWait();
    }
}
