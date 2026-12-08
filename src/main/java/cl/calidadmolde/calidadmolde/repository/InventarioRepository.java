package cl.calidadmolde.calidadmolde.repository;

import cl.calidadmolde.calidadmolde.dao.LoteDePanDAO;
import cl.calidadmolde.calidadmolde.dao.LoteDePanDAOImpl;
import cl.calidadmolde.calidadmolde.model.LoteDePan;
import cl.calidadmolde.calidadmolde.model.PanArtesanal;
import cl.calidadmolde.calidadmolde.model.PanBolleria;
import cl.calidadmolde.calidadmolde.model.PanMolde;
import cl.calidadmolde.calidadmolde.model.Proveedor;
import cl.calidadmolde.calidadmolde.util.PersistenciaException;
import cl.calidadmolde.calidadmolde.util.ValidacionNegocioException;

import java.util.List;


public class InventarioRepository {

    private static final int MAX_LOTES_POR_PROVEEDOR = 5;
    private final LoteDePanDAO loteDAO;

    public InventarioRepository() {
        this.loteDAO = new LoteDePanDAOImpl();
    }

    public List<LoteDePan> listarInventario() throws PersistenciaException {
        return loteDAO.obtenerTodos();
    }

    public List<Proveedor> listarProveedores() throws PersistenciaException {
        return loteDAO.obtenerProveedores();
    }

    public void registrarLote(LoteDePan lote) throws ValidacionNegocioException, PersistenciaException {
        validarDatosBasicos(lote);


        int lotesActuales = loteDAO.contarLotesPorProveedor(lote.getProveedor().getRutEmpresa());
        if (lotesActuales >= MAX_LOTES_POR_PROVEEDOR) {
            throw new ValidacionNegocioException(
                    "El proveedor " + lote.getProveedor().getNombreMarca() +
                            " ya alcanzó el límite máximo de " + MAX_LOTES_POR_PROVEEDOR + " lotes."
            );
        }

        loteDAO.insertar(lote);
    }

    public void modificarLote(LoteDePan lote) throws ValidacionNegocioException, PersistenciaException {
        validarDatosBasicos(lote);
        loteDAO.actualizar(lote);
    }

    public void eliminarLote(String id) throws ValidacionNegocioException, PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidacionNegocioException("Debe seleccionar un lote válido para eliminar.");
        }
        loteDAO.eliminar(id);
    }


    private void validarDatosBasicos(LoteDePan lote) throws ValidacionNegocioException {
        if (lote == null) {
            throw new ValidacionNegocioException("Los datos del lote no pueden estar vacíos.");
        }
        if (lote.getId() == null || lote.getId().trim().isEmpty()) {
            throw new ValidacionNegocioException("El código ID del lote es obligatorio.");
        }
        if (lote.getProveedor() == null) {
            throw new ValidacionNegocioException("Debe seleccionar un proveedor.");
        }
        if (lote.getCantidadUnidades() <= 0) {
            throw new ValidacionNegocioException("La cantidad de unidades debe ser mayor a 0.");
        }
        if (lote.getPrecioUnitario() <= 0) {
            throw new ValidacionNegocioException("El precio unitario debe ser mayor a 0.");
        }
        if (lote.getEstadoLote() == null || lote.getEstadoLote().trim().isEmpty()) {
            throw new ValidacionNegocioException("Debe indicar el estado del lote.");
        }


        if (lote instanceof PanMolde pm) {
            if (pm.getTipoHarina() == null || pm.getTipoHarina().trim().isEmpty()) {
                throw new ValidacionNegocioException("Debe indicar el tipo de harina para el Pan de Molde.");
            }
        } else if (lote instanceof PanBolleria pb) {
            if (pb.getFormato() == null || pb.getFormato().trim().isEmpty()) {
                throw new ValidacionNegocioException("Debe indicar el formato para el Pan de Bollería.");
            }
        } else if (lote instanceof PanArtesanal pa) {
            if (pa.getGramajePieza() < 50 || pa.getGramajePieza() > 2000) {
                throw new ValidacionNegocioException("El gramaje por pieza del Pan Artesanal debe estar entre 50g y 2000g.");
            }
            if (pa.getTipoCorteza() == null || pa.getTipoCorteza().trim().isEmpty()) {
                throw new ValidacionNegocioException("Debe indicar el tipo de corteza para el Pan Artesanal.");
            }
        }
    }
}