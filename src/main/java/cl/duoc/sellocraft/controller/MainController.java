package cl.duoc.sellocraft.controller;

import cl.duoc.sellocraft.dao.PersistenciaException;
import cl.duoc.sellocraft.model.OrdenSello;
import cl.duoc.sellocraft.repository.OrdenSelloRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private Label lblCuposR3;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<OrdenSello> tablaOrdenes;
    @FXML private TableColumn<OrdenSello, String> colCodigo;
    @FXML private TableColumn<OrdenSello, String> colTipo;
    @FXML private TableColumn<OrdenSello, String> colDescripcion;
    @FXML private TableColumn<OrdenSello, String> colComprador;
    @FXML private TableColumn<OrdenSello, Integer> colUnidades;
    @FXML private TableColumn<OrdenSello, String> colEstado;
    @FXML private TableColumn<OrdenSello, String> colValor;

    private final OrdenSelloRepository ordenRepository = new OrdenSelloRepository();
    private final ObservableList<OrdenSello> listaOrdenes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Pendiente", "En proceso", "Finalizada"));
        cmbFiltroEstado.setValue("Todos");
        cmbFiltroEstado.setOnAction(e -> cargarOrdenes());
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

        colEstado.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                getStyleClass().removeAll("estado-pendiente", "estado-proceso", "estado-finalizada");
                if (empty || estado == null) {
                    setText(null);
                } else {
                    setText(estado);
                    switch (estado) {
                        case "Pendiente" -> getStyleClass().add("estado-pendiente");
                        case "En proceso" -> getStyleClass().add("estado-proceso");
                        case "Finalizada" -> getStyleClass().add("estado-finalizada");
                    }
                }
            }
        });

        tablaOrdenes.setItems(listaOrdenes);
    }

    public void cargarOrdenes() {
        try {
            String filtro = cmbFiltroEstado.getValue();
            List<OrdenSello> ordenes = ordenRepository.filtrarPorEstado(filtro);
            listaOrdenes.setAll(ordenes);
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
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.setOrdenEditar(ordenEditar);

            Stage stage = new Stage();
            stage.setTitle(ordenEditar == null ? "Nueva Orden de Sello" : "Editar Orden " + ordenEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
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