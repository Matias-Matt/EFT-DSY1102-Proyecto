package cl.duoc.sellocraft.dao;

import cl.duoc.sellocraft.conexion.ConexionBD;
import cl.duoc.sellocraft.model.Comprador;
import cl.duoc.sellocraft.model.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CompradorMYSQLDAO implements CompradorDAO {

    @Override
    public List<Comprador> obtenerTodos() throws PersistenciaException {
        List<Comprador> lista = new ArrayList<>();
        String sql = "SELECT id_comprador, codigo, nombre, correo FROM comprador ORDER BY id_comprador ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearComprador(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error. No se realizo con exito la obtencion de datos " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Comprador buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT id_comprador, codigo, nombre, correo FROM comprador WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearComprador(rs);
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error. No se pudo buscar por codigo " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void insertar(Comprador comprador) throws PersistenciaException {
        String sql = "INSERT INTO comprador (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, comprador.getCodigo());
            ps.setString(2, comprador.getNombre());
            ps.setString(3, comprador.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó el comprador.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    comprador.setIdComprador(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el comprador: " + e.getMessage(), e);
        }
    }

    private Comprador mapearComprador(ResultSet rs) throws SQLException, ValidacionException {
        return new Comprador(
                rs.getInt("id_comprador"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }
}