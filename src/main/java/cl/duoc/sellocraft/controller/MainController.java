package cl.duoc.sellocraft.controller;

import cl.duoc.sellocraft.dao.PersistenciaException;
import cl.duoc.sellocraft.model.OrdenSello;
import cl.duoc.sellocraft.repository.CompradorRepository;
import cl.duoc.sellocraft.repository.OrdenSelloRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    @FXML private Label lblCuposR3;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<OrdenSello> tablaOrdenes;
    @FXML private TableColumn<OrdenSello, String> colCodigo;
    @FXML private TableColumn<OrdenSello, String> colTipo;
    @FXML private TableColumn<OrdenSello, String> colDescripcion;
    @FXML private TableColumn<OrdenSello, String> colComprador;
    @FXML private TableColumn<OrdenSello, Integer> colUnidades;
    @FXML private TableColumn<OrdenSello, String> colEstado;
    @FXML private TableColumn<OrdenSello, String> colValor;

    private final OrdenSelloRepository ordenRepository;
    private final CompradorRepository compradorRepository;
    private final ObservableList<OrdenSello> listaOrdenes = FXCollections.observableArrayList();

    public MainController(OrdenSelloRepository ordenRepository, CompradorRepository compradorRepository) {
        this.ordenRepository = ordenRepository;
        this.compradorRepository = compradorRepository;
    }

    @FXML
    public void initialize() {
        configurarTabla();

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Pendiente", "En proceso", "Finalizada"));
        cmbFiltroEstado.setValue("Todos");

        FilteredList<OrdenSello> ordenesFiltradas = new FilteredList<>(listaOrdenes, p -> true);

        Runnable actualizarFiltro = () -> {
            String texto = txtBuscar.getText();
            String estado = cmbFiltroEstado.getValue();
            ordenesFiltradas.setPredicate(orden -> orden.coincideCon(texto, estado));
        };

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> actualizarFiltro.run());
        cmbFiltroEstado.valueProperty().addListener((obs, oldVal, newVal) -> actualizarFiltro.run());

        SortedList<OrdenSello> ordenesOrdenadas = new SortedList<>(ordenesFiltradas);
        ordenesOrdenadas.comparatorProperty().bind(tablaOrdenes.comparatorProperty());
        tablaOrdenes.setItems(ordenesOrdenadas);

        cargarOrdenes();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoSello()));
        colDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
        colComprador.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getComprador().getNombre()));
        colUnidades.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadUnidades()).asObject());
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colValor.setCellValueFactory(data -> new SimpleStringProperty(String.format("$%,d", data.getValue().calcularValor())));

        tablaOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenSello orden, boolean empty) {
                super.updateItem(orden, empty);
                getStyleClass().removeAll("estado-pendiente", "estado-proceso", "estado-finalizada");
                if (!empty && orden != null && orden.getEstado() != null) {
                    switch (orden.getEstado()) {
                        case "Pendiente" -> getStyleClass().add("estado-pendiente");
                        case "En proceso" -> getStyleClass().add("estado-proceso");
                        case "Finalizada" -> getStyleClass().add("estado-finalizada");
                    }
                }
            }
        });
    }

    public void cargarOrdenes() {
        try {
            listaOrdenes.setAll(ordenRepository.obtenerTodo());
            actualizarContadorCupos();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void actualizarContadorCupos() throws PersistenciaException {
        int manuales = ordenRepository.contarActivasPorTipo("MANUAL");
        int automaticos = ordenRepository.contarActivasPorTipo("AUTOMATICO");
        lblCuposR3.setText(String.format("Activas (R3): Manual %d/%d | Automático %d/%d",
                manuales, OrdenSelloRepository.MAX_ACTIVAS_MANUAL,
                automaticos, OrdenSelloRepository.MAX_ACTIVAS_AUTOMATICO));
    }

    @FXML
    private void handleVerTodas() {
        txtBuscar.clear();
        cmbFiltroEstado.setValue("Todos");
        cargarOrdenes();
    }

    @FXML
    private void handleNuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarOrden() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una orden de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarOrden() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una orden de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                ordenRepository.eliminar(seleccionada.getIdOrden());
                cargarOrdenes();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerResumen() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una orden para ver su resumen.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Resumen de Orden", seleccionada.obtenerResumen());
    }

    private void abrirFormulario(OrdenSello ordenEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/sellocraft/formulario-view.fxml"));
            loader.setControllerFactory(tipo -> new FormularioController(ordenRepository, compradorRepository));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.setOrdenEditar(ordenEditar);

            Scene scene = new Scene(root);
            var cssUrl = getClass().getResource("/cl/duoc/sellocraft/CSS/selloCraftEstilo.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage stage = new Stage();
            stage.setTitle(ordenEditar == null ? "Nueva Orden de Sello" : "Editar Orden " + ordenEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarOrdenes();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}