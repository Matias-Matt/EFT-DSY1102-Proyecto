package cl.duoc.sellocraft.dao;

import cl.duoc.sellocraft.conexion.ConexionBD;
import cl.duoc.sellocraft.model.Comprador;
import cl.duoc.sellocraft.model.OrdenSello;
import cl.duoc.sellocraft.model.SelloAutomatico;
import cl.duoc.sellocraft.model.SelloManual;
import cl.duoc.sellocraft.model.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrdenSelloMYSQLDAO implements OrdenSelloDAO {

    @Override
    public List<OrdenSello> obtenerTodo() throws PersistenciaException {
        List<OrdenSello> lista = new ArrayList<>();
        String sql = baseSelectSQL() + " ORDER BY o.id_orden ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al obtener todas las órdenes de sello: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public OrdenSello buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = baseSelectSQL() + " WHERE o.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs);
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar la orden por código: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void insertar(OrdenSello orden) throws PersistenciaException {
        String sqlOrden = "INSERT INTO orden_sello (codigo, descripcion, cantidad_unidades, estado, tipo_sello, id_comprador) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlManual = "INSERT INTO sello_manual (id_orden, caracteres, material) VALUES (?, ?, ?)";
        String sqlAuto = "INSERT INTO sello_automatico (id_orden, tamano, tinta) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            int idGenerado;
            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden, Statement.RETURN_GENERATED_KEYS)) {
                psOrden.setString(1, orden.getCodigo());
                psOrden.setString(2, orden.getDescripcion());
                psOrden.setInt(3, orden.getCantidadUnidades());
                psOrden.setString(4, orden.getEstado());
                psOrden.setString(5, orden.getTipoSello());
                psOrden.setInt(6, orden.getComprador().getIdComprador());
                if (psOrden.executeUpdate() != 1) {
                    throw new SQLException("No se insertó la orden.");
                }

                try (ResultSet rs = psOrden.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        orden.setIdOrden(idGenerado);
                    } else {
                        throw new SQLException("No se pudo obtener el ID generado para la orden.");
                    }
                }
            }

            if (orden instanceof SelloManual manual) {
                try (PreparedStatement psManual = conn.prepareStatement(sqlManual)) {
                    psManual.setInt(1, idGenerado);
                    psManual.setInt(2, manual.getCaracteres());
                    psManual.setString(3, manual.getMaterial());
                    if (psManual.executeUpdate() != 1) {
                        throw new SQLException("No se insertó el detalle del sello manual.");
                    }
                }
            } else if (orden instanceof SelloAutomatico auto) {
                try (PreparedStatement psAuto = conn.prepareStatement(sqlAuto)) {
                    psAuto.setInt(1, idGenerado);
                    psAuto.setString(2, auto.getTamano());
                    psAuto.setString(3, auto.getTinta());
                    if (psAuto.executeUpdate() != 1) {
                        throw new SQLException("No se insertó el detalle del sello automático.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new PersistenciaException("Error al revertir la transacción de inserción: " + ex.getMessage(), ex);
                }
            }
            throw new PersistenciaException("Error al insertar la orden de sello: " + e.getMessage(), e);
        } finally {
            cerrarConexionTransaccional(conn);
        }
    }

    @Override
    public void actualizar(OrdenSello orden) throws PersistenciaException {
        String sqlOrden = "UPDATE orden_sello SET codigo = ?, descripcion = ?, cantidad_unidades = ?, "
                + "estado = ?, tipo_sello = ?, id_comprador = ? WHERE id_orden = ?";
        String sqlDelManual = "DELETE FROM sello_manual WHERE id_orden = ?";
        String sqlDelAuto = "DELETE FROM sello_automatico WHERE id_orden = ?";
        String sqlInsManual = "INSERT INTO sello_manual (id_orden, caracteres, material) VALUES (?, ?, ?)";
        String sqlInsAuto = "INSERT INTO sello_automatico (id_orden, tamano, tinta) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {
                psOrden.setString(1, orden.getCodigo());
                psOrden.setString(2, orden.getDescripcion());
                psOrden.setInt(3, orden.getCantidadUnidades());
                psOrden.setString(4, orden.getEstado());
                psOrden.setString(5, orden.getTipoSello());
                psOrden.setInt(6, orden.getComprador().getIdComprador());
                psOrden.setInt(7, orden.getIdOrden());
                int filas = psOrden.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se encontró ninguna orden con ID " + orden.getIdOrden() + " para actualizar.");
                }
            }

            try (PreparedStatement psDelM = conn.prepareStatement(sqlDelManual);
                 PreparedStatement psDelA = conn.prepareStatement(sqlDelAuto)) {
                psDelM.setInt(1, orden.getIdOrden());
                psDelM.executeUpdate();
                psDelA.setInt(1, orden.getIdOrden());
                psDelA.executeUpdate();
            }

            if (orden instanceof SelloManual manual) {
                try (PreparedStatement psInsM = conn.prepareStatement(sqlInsManual)) {
                    psInsM.setInt(1, orden.getIdOrden());
                    psInsM.setInt(2, manual.getCaracteres());
                    psInsM.setString(3, manual.getMaterial());
                    psInsM.executeUpdate();
                }
            } else if (orden instanceof SelloAutomatico auto) {
                try (PreparedStatement psInsA = conn.prepareStatement(sqlInsAuto)) {
                    psInsA.setInt(1, orden.getIdOrden());
                    psInsA.setString(2, auto.getTamano());
                    psInsA.setString(3, auto.getTinta());
                    psInsA.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new PersistenciaException("Error al revertir la actualización: " + ex.getMessage(), ex);
                }
            }
            throw new PersistenciaException("Error al actualizar la orden de sello: " + e.getMessage(), e);
        } finally {
            cerrarConexionTransaccional(conn);
        }
    }

    @Override
    public void eliminar(int idOrden) throws PersistenciaException {
        String sql = "DELETE FROM orden_sello WHERE id_orden = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idOrden);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ninguna orden con el ID: " + idOrden);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarActivasPorTipo(String tipoSello) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_sello WHERE tipo_sello = ? AND estado IN ('Pendiente', 'En proceso')";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoSello);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar órdenes activas por tipo: " + e.getMessage(), e);
        }
        return 0;
    }

    private void cerrarConexionTransaccional(Connection conn) throws PersistenciaException {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                throw new PersistenciaException("Error al cerrar la conexión: " + e.getMessage(), e);
            }
        }
    }

    private String baseSelectSQL() {
        return "SELECT o.id_orden, o.codigo, o.descripcion, o.cantidad_unidades, o.estado, o.tipo_sello, "
                + "c.id_comprador, c.codigo AS codigo_comprador, c.nombre, c.correo, "
                + "sm.caracteres, sm.material, "
                + "sa.tamano, sa.tinta "
                + "FROM orden_sello o "
                + "INNER JOIN comprador c ON o.id_comprador = c.id_comprador "
                + "LEFT JOIN sello_manual sm ON o.id_orden = sm.id_orden "
                + "LEFT JOIN sello_automatico sa ON o.id_orden = sa.id_orden";
    }

    private OrdenSello mapearOrden(ResultSet rs) throws SQLException, ValidacionException {
        Comprador comprador = new Comprador(
                rs.getInt("id_comprador"),
                rs.getString("codigo_comprador"),
                rs.getString("nombre"),
                rs.getString("correo")
        );

        int idOrden = rs.getInt("id_orden");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad_unidades");
        String estado = rs.getString("estado");
        String tipoSello = rs.getString("tipo_sello");

        if ("MANUAL".equals(tipoSello)) {
            return new SelloManual(
                    idOrden, codigo, descripcion, cantidad, estado, comprador,
                    rs.getInt("caracteres"),
                    rs.getString("material")
            );
        } else {
            return new SelloAutomatico(
                    idOrden, codigo, descripcion, cantidad, estado, comprador,
                    rs.getString("tamano"),
                    rs.getString("tinta")
            );
        }
    }
}