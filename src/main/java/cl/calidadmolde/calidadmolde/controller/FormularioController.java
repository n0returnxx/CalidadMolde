package cl.calidadmolde.calidadmolde.controller;

import cl.calidadmolde.calidadmolde.model.LoteDePan;
import cl.calidadmolde.calidadmolde.model.PanArtesanal;
import cl.calidadmolde.calidadmolde.model.PanBolleria;
import cl.calidadmolde.calidadmolde.model.PanMolde;
import cl.calidadmolde.calidadmolde.model.Proveedor;
import cl.calidadmolde.calidadmolde.repository.InventarioRepository;
import cl.calidadmolde.calidadmolde.util.PersistenciaException;
import cl.calidadmolde.calidadmolde.util.ValidacionNegocioException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipoPan;
    @FXML private TextField txtId;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtPrecioUnitario;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private ComboBox<String> cbEstado;
    @FXML private CheckBox chkLactosa;

    // Pan Molde
    @FXML private TextField txtTipoHarina;
    @FXML private CheckBox chkMasaMadre;

    // Pan Bollería
    @FXML private TextField txtFormato;
    @FXML private CheckBox chkSesamo;

    // Pan Artesanal
    @FXML private TextField txtGramaje;
    @FXML private TextField txtCorteza;

    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final InventarioRepository repository = new InventarioRepository();
    private boolean modoEdicion = false;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipoPan.setItems(FXCollections.observableArrayList("MOLDE", "BOLLERIA", "ARTESANAL"));
        cbEstado.setItems(FXCollections.observableArrayList("En bodega", "En sala de ventas", "Despachado"));

        configurarComboProveedor();

        cbTipoPan.valueProperty().addListener((obs, viejo, nuevo) -> actualizarCamposPorTipo(nuevo));
        actualizarCamposPorTipo(null);

        cargarProveedores();
    }

    private void configurarComboProveedor() {
        StringConverter<Proveedor> converter = new StringConverter<>() {
            @Override
            public String toString(Proveedor p) {
                if (p == null) return "";
                return p.getNombreMarca() + " (" + p.getRutEmpresa() + ")";
            }

            @Override
            public Proveedor fromString(String s) {
                return null;
            }
        };

        cbProveedor.setConverter(converter);
        cbProveedor.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Proveedor p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? "" : p.getNombreMarca() + " (" + p.getRutEmpresa() + ")");
                setStyle("-fx-text-fill: #3B2818;");
            }
        });
    }

    public void cargarLoteParaEditar(LoteDePan lote) {
        if (lote == null) return;

        modoEdicion = true;
        lblTitulo.setText("Editar Lote: " + lote.getId());
        btnGuardar.setText("Guardar Cambios");

        txtId.setText(lote.getId());
        txtId.setDisable(true);

        String tipoNormalizado = normalizarTipo(lote);
        cbTipoPan.setValue(tipoNormalizado);
        cbTipoPan.setDisable(true);
        actualizarCamposPorTipo(tipoNormalizado);

        txtCantidad.setText(String.valueOf(lote.getCantidadUnidades()));
        txtPrecioUnitario.setText(String.valueOf(lote.getPrecioUnitario()));
        cbEstado.setValue(lote.getEstadoLote());
        chkLactosa.setSelected(lote.isContieneLactosa());

        if (lote.getProveedor() != null) {
            cbProveedor.getItems().stream()
                    .filter(p -> p.getRutEmpresa().equals(lote.getProveedor().getRutEmpresa()))
                    .findFirst()
                    .ifPresent(cbProveedor::setValue);
        }

        if (lote instanceof PanMolde pm) {
            txtTipoHarina.setText(pm.getTipoHarina());
            chkMasaMadre.setSelected(pm.isMasaMadre());
        } else if (lote instanceof PanBolleria pb) {
            txtFormato.setText(pb.getFormato());
            chkSesamo.setSelected(pb.isConSesamo());
        } else if (lote instanceof PanArtesanal pa) {
            txtGramaje.setText(String.valueOf(pa.getGramajePieza()));
            txtCorteza.setText(pa.getTipoCorteza());
        }
    }

    private String normalizarTipo(LoteDePan lote) {
        if (lote instanceof PanMolde) return "MOLDE";
        if (lote instanceof PanBolleria) return "BOLLERIA";
        if (lote instanceof PanArtesanal) return "ARTESANAL";
        String raw = lote.getTipoPan() != null ? lote.getTipoPan().toUpperCase() : "";
        if (raw.contains("MOLDE")) return "MOLDE";
        if (raw.contains("BOLLERIA")) return "BOLLERIA";
        if (raw.contains("ARTESANAL")) return "ARTESANAL";
        return raw;
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esMolde = "MOLDE".equals(tipo);
        boolean esBolleria = "BOLLERIA".equals(tipo);
        boolean esArtesanal = "ARTESANAL".equals(tipo);

        txtTipoHarina.setDisable(!esMolde);
        chkMasaMadre.setDisable(!esMolde);

        txtFormato.setDisable(!esBolleria);
        chkSesamo.setDisable(!esBolleria);

        txtGramaje.setDisable(!esArtesanal);
        txtCorteza.setDisable(!esArtesanal);
    }

    private void cargarProveedores() {
        try {
            cbProveedor.setItems(FXCollections.observableArrayList(repository.listarProveedores()));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar proveedores: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            LoteDePan lote = construirLoteDesdeFormulario();
            if (modoEdicion) {
                repository.modificarLote(lote);
            } else {
                repository.registrarLote(lote);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarError("Cantidad, precio unitario y gramaje deben ser números enteros válidos.");
        }
    }

    @FXML
    private void onCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private LoteDePan construirLoteDesdeFormulario() throws ValidacionNegocioException {
        String tipo = cbTipoPan.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new ValidacionNegocioException("Debe seleccionar un Tipo de Pan.");
        }

        String id = txtId.getText() != null ? txtId.getText().trim() : "";
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        int precio = Integer.parseInt(txtPrecioUnitario.getText().trim());
        Proveedor proveedor = cbProveedor.getValue();
        String estado = cbEstado.getValue();
        boolean lactosa = chkLactosa.isSelected();

        return switch (tipo) {
            case "MOLDE" -> new PanMolde(
                    id, cantidad, precio, lactosa, estado, proveedor,
                    txtTipoHarina.getText().trim(), chkMasaMadre.isSelected()
            );
            case "BOLLERIA" -> new PanBolleria(
                    id, cantidad, precio, lactosa, estado, proveedor,
                    txtFormato.getText().trim(), chkSesamo.isSelected()
            );
            case "ARTESANAL" -> {
                int gramaje = Integer.parseInt(txtGramaje.getText().trim());
                yield new PanArtesanal(
                        id, cantidad, precio, lactosa, estado, proveedor,
                        gramaje, txtCorteza.getText().trim()
                );
            }
            default -> throw new ValidacionNegocioException("Tipo de pan no reconocido: " + tipo);
        };
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #A65A3E; -fx-font-weight: bold;");
        lblMensaje.setText("Error: " + mensaje);
    }
}