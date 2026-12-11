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
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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
        cbTipoPan.setItems(FXCollections.observableArrayList("PanMolde", "PanBolleria", "PanArtesanal"));
        cbEstado.setItems(FXCollections.observableArrayList("Disponible", "Por Vencer", "Cuarentena", "Agotado"));

        cbTipoPan.valueProperty().addListener((obs, viejo, nuevo) -> actualizarCamposPorTipo(nuevo));
        actualizarCamposPorTipo(null);

        cargarProveedores();
    }

    public void cargarLoteParaEditar(LoteDePan lote) {
        if (lote == null) return;

        modoEdicion = true;
        lblTitulo.setText("Editar Lote: " + lote.getId());
        btnGuardar.setText("Guardar Cambios");

        txtId.setText(lote.getId());
        txtId.setDisable(true);
        cbTipoPan.setValue(lote.getTipoPan());
        cbTipoPan.setDisable(true);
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

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esMolde = "PanMolde".equals(tipo);
        boolean esBolleria = "PanBolleria".equals(tipo);
        boolean esArtesanal = "PanArtesanal".equals(tipo);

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
            case "PanMolde" -> new PanMolde(
                    id, cantidad, precio, lactosa, estado, proveedor,
                    txtTipoHarina.getText().trim(), chkMasaMadre.isSelected()
            );
            case "PanBolleria" -> new PanBolleria(
                    id, cantidad, precio, lactosa, estado, proveedor,
                    txtFormato.getText().trim(), chkSesamo.isSelected()
            );
            case "PanArtesanal" -> {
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
        lblMensaje.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        lblMensaje.setText("Error: " + mensaje);
    }
}