package cl.calidadmolde.calidadmolde.controller;

import cl.calidadmolde.calidadmolde.CalidadMoldeApp;
import cl.calidadmolde.calidadmolde.model.LoteDePan;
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
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class HelloController {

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

    @FXML
    public void initialize() {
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

        cargarInventario();
    }

    private void cargarInventario() {
        try {
            listaLotes.setAll(repository.listarInventario());
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar inventario: " + e.getMessage());
        }
    }

    @FXML
    private void onNuevoLote() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        LoteDePan seleccionado = tablaLotes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un lote de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(LoteDePan loteAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(CalidadMoldeApp.class.getResource("/view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load(), 380, 540);

            FormularioController controller = loader.getController();
            if (loteAEditar != null) {
                controller.cargarLoteParaEditar(loteAEditar);
            }

            Stage modal = new Stage();
            modal.setTitle(loteAEditar == null ? "Registrar Nuevo Lote" : "Editar Lote " + loteAEditar.getId());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaLotes.getScene().getWindow());
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarInventario();
                mostrarExito(loteAEditar == null
                        ? "Lote registrado correctamente."
                        : "Lote " + loteAEditar.getId() + " actualizado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana del formulario: " + e.getMessage());
        }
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

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        lblMensaje.setText("Error: " + mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1e8449; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }
}