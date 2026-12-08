package cl.calidadmolde.calidadmolde.dao;

import cl.calidadmolde.calidadmolde.model.LoteDePan;
import cl.calidadmolde.calidadmolde.model.Proveedor;
import cl.calidadmolde.calidadmolde.util.PersistenciaException;
import java.util.List;

public interface LoteDePanDAO {
    List<LoteDePan> obtenerTodos() throws PersistenciaException;
    void insertar(LoteDePan lote) throws PersistenciaException;
    void actualizar(LoteDePan lote) throws PersistenciaException;
    void eliminar(String id) throws PersistenciaException;
    List<Proveedor> obtenerProveedores() throws PersistenciaException;
    int contarLotesPorProveedor(String rutProveedor) throws PersistenciaException;
}