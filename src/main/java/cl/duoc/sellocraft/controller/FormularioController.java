package cl.duoc.sellocraft.controller;

import cl.duoc.sellocraft.dao.PersistenciaException;
import cl.duoc.sellocraft.model.*;
import cl.duoc.sellocraft.repository.CompradorRepository;
import cl.duoc.sellocraft.repository.OrdenSelloRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Comprador> cmbComprador;
    @FXML private TextField txtDescripcion;
    @FXML private Spinner<Integer> spnUnidades;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbTipoSello;

    @FXML private GridPane paneManual;
    @FXML private Spinner<Integer> spnCaracteres;
    @FXML private ComboBox<String> cmbMaterial;

    @FXML private GridPane paneAutomatico;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbTinta;

    @FXML private Label lblValorEstimado;

    private final OrdenSelloRepository ordenRepository;
    private final CompradorRepository compradorRepository;

    public FormularioController(OrdenSelloRepository ordenRepository, CompradorRepository compradorRepository) {
        this.ordenRepository = ordenRepository;
        this.compradorRepository = compradorRepository;
    }

    private OrdenSello ordenEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        spnUnidades.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        spnCaracteres.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 30));

        cmbEstado.setItems(FXCollections.observableArrayList(OrdenSello.ESTADOS_VALIDOS));
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);

        cmbTipoSello.setItems(FXCollections.observableArrayList("MANUAL", "AUTOMATICO"));
        cmbTipoSello.setValue("MANUAL");

        cmbMaterial.setItems(FXCollections.observableArrayList("goma", "polímero"));
        cmbMaterial.setValue("goma");

        cmbTamano.setItems(FXCollections.observableArrayList("pequeño", "grande"));
        cmbTamano.setValue("pequeño");

        cmbTinta.setItems(FXCollections.observableArrayList("negra", "color"));
        cmbTinta.setValue("negra");

        cargarCompradores();

        cmbTipoSello.setOnAction(e -> {
            actualizarPanelTipo();
            recalcularValor();
        });
        spnUnidades.valueProperty().addListener((obs, o, n) -> recalcularValor());
        spnCaracteres.valueProperty().addListener((obs, o, n) -> recalcularValor());
        cmbMaterial.setOnAction(e -> recalcularValor());
        cmbTamano.setOnAction(e -> recalcularValor());
        cmbTinta.setOnAction(e -> recalcularValor());

        actualizarPanelTipo();
        recalcularValor();
    }

    private void cargarCompradores() {
        try {
            cmbComprador.setItems(FXCollections.observableArrayList(compradorRepository.obtenerTodos()));
            if (!cmbComprador.getItems().isEmpty()) {
                cmbComprador.getSelectionModel().selectFirst();
            }
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar compradores", e.getMessage());
        }
    }

    public void setOrdenEditar(OrdenSello orden) {
        this.ordenEditar = orden;
        if (orden == null) {
            return;
        }

        lblTituloFormulario.setText("Editar Orden " + orden.getCodigo());
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        cmbEstado.setDisable(false);
        txtDescripcion.setText(orden.getDescripcion());
        spnUnidades.getValueFactory().setValue(orden.getCantidadUnidades());
        cmbEstado.setValue(orden.getEstado());

        for (Comprador c : cmbComprador.getItems()) {
            if (c.getIdComprador() == orden.getComprador().getIdComprador()) {
                cmbComprador.setValue(c);
                break;
            }
        }

        if (orden instanceof SelloManual manual) {
            cmbTipoSello.setValue("MANUAL");
            spnCaracteres.getValueFactory().setValue(manual.getCaracteres());
            cmbMaterial.setValue(manual.getMaterial());
        } else if (orden instanceof SelloAutomatico auto) {
            cmbTipoSello.setValue("AUTOMATICO");
            cmbTamano.setValue(auto.getTamano());
            cmbTinta.setValue(auto.getTinta());
        }

        actualizarPanelTipo();
        recalcularValor();
    }

    private void actualizarPanelTipo() {
        boolean esManual = "MANUAL".equals(cmbTipoSello.getValue());
        paneManual.setVisible(esManual);
        paneManual.setManaged(esManual);
        paneAutomatico.setVisible(!esManual);
        paneAutomatico.setManaged(!esManual);
        paneManual.setDisable(!esManual);
        paneAutomatico.setDisable(esManual);
    }

    private void recalcularValor() {
        try {
            int unidades = spnUnidades.getValue() != null ? spnUnidades.getValue() : 1;
            Comprador tempComprador = new Comprador("ENT-0000", "Temporal", "temp@sellocraft.cl");
            OrdenSello tempOrden;

            if ("MANUAL".equals(cmbTipoSello.getValue())) {
                int caracteres = spnCaracteres.getValue() != null ? spnCaracteres.getValue() : 1;
                tempOrden = new SelloManual("SEL-0000", "Temporal", unidades, "Pendiente",
                        tempComprador, caracteres, cmbMaterial.getValue());
            } else {
                tempOrden = new SelloAutomatico("SEL-0000", "Temporal", unidades, "Pendiente",
                        tempComprador, cmbTamano.getValue(), cmbTinta.getValue());
            }
            lblValorEstimado.setText(String.format("Valor estimado: $%,d", tempOrden.calcularValor()));
        } catch (ValidacionException e) {
            lblValorEstimado.setText("Valor estimado: $0");
        }
    }

    @FXML
    private void handleNuevoComprador() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Nuevo comprador");
        dlg.setHeaderText("Registrar nuevo comprador");

        var cssUrl = getClass().getResource("/cl/duoc/sellocraft/CSS/selloCraftEstilo.css");
        if (cssUrl != null) {
            dlg.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
        }

        TextField txtCod = new TextField();
        txtCod.setPromptText("Código (Ej: ENT-0001)");
        TextField txtNom = new TextField();
        txtNom.setPromptText("Nombre completo o empresa");
        TextField txtMail = new TextField();
        txtMail.setPromptText("correo@ejemplo.cl");

        dlg.getDialogPane().setContent(new VBox(8,
                new Label("Código:"), txtCod,
                new Label("Nombre:"), txtNom,
                new Label("Correo:"), txtMail));
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dlg.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            Comprador c = new Comprador(txtCod.getText(), txtNom.getText(), txtMail.getText());
            compradorRepository.guardar(c);
            cargarCompradores();
            cmbComprador.getItems().stream()
                    .filter(x -> x.getCodigo().equals(c.getCodigo()))
                    .findFirst()
                    .ifPresent(cmbComprador::setValue);
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError("No se pudo registrar el comprador", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String codigo = txtCodigo.getText();
            Comprador comprador = cmbComprador.getValue();
            String descripcion = txtDescripcion.getText();

            Integer unidades = spnUnidades.getValue();
            if (unidades == null) {
                throw new ValidacionException("Las unidades son obligatorias (entre 1 y 100).");
            }

            String estado = cmbEstado.getValue();
            int idOrden = (ordenEditar != null) ? ordenEditar.getIdOrden() : 0;

            OrdenSello ordenConstruida;
            if ("MANUAL".equals(cmbTipoSello.getValue())) {
                Integer caracteres = spnCaracteres.getValue();
                if (caracteres == null) {
                    throw new ValidacionException("Los caracteres son obligatorios (entre 1 y 500).");
                }
                ordenConstruida = new SelloManual(
                        idOrden, codigo, descripcion, unidades, estado, comprador,
                        caracteres, cmbMaterial.getValue()
                );
            } else {
                ordenConstruida = new SelloAutomatico(
                        idOrden, codigo, descripcion, unidades, estado, comprador,
                        cmbTamano.getValue(), cmbTinta.getValue()
                );
            }

            if (ordenEditar == null) {
                ordenRepository.guardar(ordenConstruida);
            } else {
                ordenRepository.actualizar(ordenConstruida, ordenEditar);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError("No se pudo guardar la orden", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}