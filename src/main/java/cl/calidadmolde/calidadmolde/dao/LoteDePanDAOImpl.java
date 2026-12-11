package cl.calidadmolde.calidadmolde.dao;

import cl.calidadmolde.calidadmolde.model.*;
import cl.calidadmolde.calidadmolde.util.ConexionDB;
import cl.calidadmolde.calidadmolde.util.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LoteDePanDAOImpl implements LoteDePanDAO {

    private static final String TIPO_MOLDE = "MOLDE";
    private static final String TIPO_BOLLERIA = "BOLLERIA";
    private static final String TIPO_ARTESANAL = "ARTESANAL";

    @Override
    public List<LoteDePan> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT l.id, l.tipo_pan, l.cantidad_unidades, l.precio_unitario,
                       l.contiene_lactosa, l.estado_lote, l.rut_proveedor,
                       l.tipo_harina, l.masa_madre, l.formato, l.con_sesamo,
                       l.gramaje_pieza, l.tipo_corteza,
                       p.nombre_marca, p.telefono
                FROM lote_pan l
                JOIN proveedor p ON l.rut_proveedor = p.rut_empresa
                ORDER BY l.id
                """;

        List<LoteDePan> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Proveedor proveedor = new Proveedor(
                        rs.getString("rut_proveedor"),
                        rs.getString("nombre_marca"),
                        rs.getString("telefono")
                );

                String id = rs.getString("id");
                String tipoPan = rs.getString("tipo_pan");
                int cantidad = rs.getInt("cantidad_unidades");
                int precio = rs.getInt("precio_unitario");
                boolean lactosa = rs.getBoolean("contiene_lactosa");
                String estado = rs.getString("estado_lote");

                LoteDePan lote;
                if (TIPO_MOLDE.equalsIgnoreCase(tipoPan) || "PanMolde".equalsIgnoreCase(tipoPan)) {
                    lote = new PanMolde(
                            id, cantidad, precio, lactosa, estado, proveedor,
                            rs.getString("tipo_harina"),
                            rs.getBoolean("masa_madre")
                    );
                } else if (TIPO_BOLLERIA.equalsIgnoreCase(tipoPan) || "PanBolleria".equalsIgnoreCase(tipoPan)) {
                    lote = new PanBolleria(
                            id, cantidad, precio, lactosa, estado, proveedor,
                            rs.getString("formato"),
                            rs.getBoolean("con_sesamo")
                    );
                } else {
                    lote = new PanArtesanal(
                            id, cantidad, precio, lactosa, estado, proveedor,
                            rs.getInt("gramaje_pieza"),
                            rs.getString("tipo_corteza")
                    );
                }
                lista.add(lote);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de lotes desde la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(LoteDePan lote) throws PersistenciaException {
        String sql = """
                INSERT INTO lote_pan (id, tipo_pan, cantidad_unidades, precio_unitario,
                                      contiene_lactosa, estado_lote, rut_proveedor,
                                      tipo_harina, masa_madre, formato, con_sesamo,
                                      gramaje_pieza, tipo_corteza)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lote.getId());
            ps.setString(2, obtenerTipoBD(lote));
            ps.setInt(3, lote.getCantidadUnidades());
            ps.setInt(4, lote.getPrecioUnitario());
            ps.setBoolean(5, lote.isContieneLactosa());
            ps.setString(6, lote.getEstadoLote());
            ps.setString(7, lote.getProveedor().getRutEmpresa());

            if (lote instanceof PanMolde pm) {
                ps.setString(8, pm.getTipoHarina());
                ps.setBoolean(9, pm.isMasaMadre());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.VARCHAR);
            } else if (lote instanceof PanBolleria pb) {
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setString(10, pb.getFormato());
                ps.setBoolean(11, pb.isConSesamo());
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.VARCHAR);
            } else if (lote instanceof PanArtesanal pa) {
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.BOOLEAN);
                ps.setInt(12, pa.getGramajePieza());
                ps.setString(13, pa.getTipoCorteza());
            }

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el lote de pan en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(LoteDePan lote) throws PersistenciaException {
        String sql = """
                UPDATE lote_pan
                SET cantidad_unidades = ?, precio_unitario = ?, contiene_lactosa = ?,
                    estado_lote = ?, rut_proveedor = ?, tipo_harina = ?, masa_madre = ?,
                    formato = ?, con_sesamo = ?, gramaje_pieza = ?, tipo_corteza = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lote.getCantidadUnidades());
            ps.setInt(2, lote.getPrecioUnitario());
            ps.setBoolean(3, lote.isContieneLactosa());
            ps.setString(4, lote.getEstadoLote());
            ps.setString(5, lote.getProveedor().getRutEmpresa());

            if (lote instanceof PanMolde pm) {
                ps.setString(6, pm.getTipoHarina());
                ps.setBoolean(7, pm.isMasaMadre());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (lote instanceof PanBolleria pb) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setString(8, pb.getFormato());
                ps.setBoolean(9, pb.isConSesamo());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (lote instanceof PanArtesanal pa) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, pa.getGramajePieza());
                ps.setString(11, pa.getTipoCorteza());
            }

            ps.setString(12, lote.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del lote de pan: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String id) throws PersistenciaException {
        String sql = "DELETE FROM lote_pan WHERE id = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el lote de pan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        String sql = "SELECT rut_empresa, nombre_marca, telefono FROM proveedor ORDER BY nombre_marca";
        List<Proveedor> proveedores = new ArrayList<>();

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                proveedores.add(new Proveedor(
                        rs.getString("rut_empresa"),
                        rs.getString("nombre_marca"),
                        rs.getString("telefono")
                ));
            }
            return proveedores;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible cargar la lista de proveedores: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarLotesPorProveedor(String rutProveedor) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM lote_pan WHERE rut_proveedor = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rutProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los lotes del proveedor: " + e.getMessage(), e);
        }
    }

    private String obtenerTipoBD(LoteDePan lote) {
        if (lote instanceof PanMolde) return TIPO_MOLDE;
        if (lote instanceof PanBolleria) return TIPO_BOLLERIA;
        if (lote instanceof PanArtesanal) return TIPO_ARTESANAL;
        return lote.getTipoPan();
    }
}