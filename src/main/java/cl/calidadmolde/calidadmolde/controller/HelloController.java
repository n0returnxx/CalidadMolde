package cl.calidadmolde.calidadmolde.controller;

import cl.calidadmolde.calidadmolde.model.LoteDePan;
import cl.calidadmolde.calidadmolde.model.PanArtesanal;
import cl.calidadmolde.calidadmolde.model.PanBolleria;
import cl.calidadmolde.calidadmolde.model.PanMolde;
import cl.calidadmolde.calidadmolde.model.Proveedor;
import cl.calidadmolde.calidadmolde.repository.InventarioRepository;
import cl.calidadmolde.calidadmolde.util.PersistenciaException;
import cl.calidadmolde.calidadmolde.util.ValidacionNegocioException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Optional;

public class HelloController {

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

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // Búsqueda y Tabla
    @FXML private TextField txtBuscar;
    @FXML private TableView<LoteDePan> tablaLotes;
    @FXML private TableColumn<LoteDePan, String> colId;
    @FXML private TableColumn<LoteDePan, String> colTipo;
    @FXML private TableColumn<LoteDePan, Number> colCantidad;
    @FXML private TableColumn<LoteDePan, Number> colPrecio;
    @FXML private TableColumn<LoteDePan, String> colEstado;
    @FXML private TableColumn<LoteDePan, String> colProveedor;
    @FXML private TableColumn<LoteDePan, String> colDetalle;
    @FXML private TableColumn<LoteDePan, Number> colTotal;

    @FXML private Label lblMensaje;

    private final InventarioRepository repository = new InventarioRepository();
    private final ObservableList<LoteDePan> listaLotes = FXCollections.observableArrayList();
    private boolean modoEdicion = false;

    @FXML
    public void initialize() {
        cbTipoPan.setItems(FXCollections.observableArrayList("PanMolde", "PanBolleria", "PanArtesanal"));
        cbEstado.setItems(FXCollections.observableArrayList("Disponible", "Por Vencer", "Cuarentena", "Agotado"));

        cbTipoPan.valueProperty().addListener((obs, viejo, nuevo) -> actualizarCamposPorTipo(nuevo));
        actualizarCamposPorTipo(null);

        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoPan()));
        colCantidad.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadUnidades()));
        colPrecio.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getPrecioUnitario()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstadoLote()));
        colProveedor.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProveedor() != null ? data.getValue().getProveedor().getNombreMarca() : "Sin proveedor"
        ));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerDetalleEspecifico()));
        colTotal.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularValorTotal()));

        FilteredList<LoteDePan> listaFiltrada = new FilteredList<>(listaLotes, p -> true);

        txtBuscar.textProperty().addListener((obs, viejo, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            listaFiltrada.setPredicate(lote -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                String id = lote.getId() != null ? lote.getId().toLowerCase() : "";
                String tipo = lote.getTipoPan() != null ? lote.getTipoPan().toLowerCase() : "";
                String estado = lote.getEstadoLote() != null ? lote.getEstadoLote().toLowerCase() : "";
                String proveedor = (lote.getProveedor() != null && lote.getProveedor().getNombreMarca() != null)
                        ? lote.getProveedor().getNombreMarca().toLowerCase()
                        : "";

                return id.contains(filtro)
                        || tipo.contains(filtro)
                        || estado.contains(filtro)
                        || proveedor.contains(filtro);
            });
        });

        SortedList<LoteDePan> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaLotes.comparatorProperty());
        tablaLotes.setItems(listaOrdenada);

        cargarProveedores();
        cargarInventario();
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

    private void cargarInventario() {
        try {
            listaLotes.setAll(repository.listarInventario());
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar inventario: " + e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        try {
            LoteDePan lote = construirLoteDesdeFormulario();
            if (modoEdicion) {
                repository.modificarLote(lote);
                mostrarExito("Lote " + lote.getId() + " actualizado correctamente.");
            } else {
                repository.registrarLote(lote);
                mostrarExito("Lote " + lote.getId() + " registrado correctamente.");
            }
            limpiarFormulario();
            cargarInventario();
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarError("Cantidad, precio unitario y gramaje deben ser números enteros válidos.");
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        lblMensaje.setText("Formulario limpiado.");
    }

    @FXML
    private void onEditar() {
        LoteDePan seleccionado = tablaLotes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un lote de la tabla para editar.");
            return;
        }

        modoEdicion = true;
        btnRegistrar.setText("Guardar Cambios");
        txtId.setText(seleccionado.getId());
        txtId.setDisable(true);
        cbTipoPan.setValue(seleccionado.getTipoPan());
        cbTipoPan.setDisable(true);
        txtCantidad.setText(String.valueOf(seleccionado.getCantidadUnidades()));
        txtPrecioUnitario.setText(String.valueOf(seleccionado.getPrecioUnitario()));
        cbEstado.setValue(seleccionado.getEstadoLote());
        chkLactosa.setSelected(seleccionado.isContieneLactosa());

        if (seleccionado.getProveedor() != null) {
            cbProveedor.getItems().stream()
                    .filter(p -> p.getRutEmpresa().equals(seleccionado.getProveedor().getRutEmpresa()))
                    .findFirst()
                    .ifPresent(cbProveedor::setValue);
        }

        if (seleccionado instanceof PanMolde pm) {
            txtTipoHarina.setText(pm.getTipoHarina());
            chkMasaMadre.setSelected(pm.isMasaMadre());
        } else if (seleccionado instanceof PanBolleria pb) {
            txtFormato.setText(pb.getFormato());
            chkSesamo.setSelected(pb.isConSesamo());
        } else if (seleccionado instanceof PanArtesanal pa) {
            txtGramaje.setText(String.valueOf(pa.getGramajePieza()));
            txtCorteza.setText(pa.getTipoCorteza());
        }

        lblMensaje.setStyle("-fx-text-fill: #1a5276;");
        lblMensaje.setText("Editando lote " + seleccionado.getId() + "...");
    }

    @FXML
    private void onEliminar() {
        LoteDePan seleccionado = tablaLotes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un lote de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar lote " + seleccionado.getId());
        confirmacion.setContentText("¿Está seguro de eliminar este lote del inventario?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarLote(seleccionado.getId());
                mostrarExito("Lote " + seleccionado.getId() + " eliminado.");
                cargarInventario();
            } catch (ValidacionNegocioException | PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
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

    private void limpiarFormulario() {
        modoEdicion = false;
        btnRegistrar.setText("Registrar");
        txtId.clear();
        txtId.setDisable(false);
        cbTipoPan.setValue(null);
        cbTipoPan.setDisable(false);
        txtCantidad.clear();
        txtPrecioUnitario.clear();
        cbProveedor.setValue(null);
        cbEstado.setValue(null);
        chkLactosa.setSelected(false);

        txtTipoHarina.clear();
        chkMasaMadre.setSelected(false);
        txtFormato.clear();
        chkSesamo.setSelected(false);
        txtGramaje.clear();
        txtCorteza.clear();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        lblMensaje.setText("Error: " + mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1e8449; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }
}