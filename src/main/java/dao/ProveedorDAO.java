package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import modelo.Proveedor;

public class ProveedorDAO {

    public List<Proveedor> listar(String busqueda) throws SQLException {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT id_proveedor, razon_social, ruc, telefono, direccion, correo FROM proveedor";

        boolean tieneBusqueda = busqueda != null && !busqueda.trim().isEmpty();
        if (tieneBusqueda) {
            sql += " WHERE razon_social LIKE ? OR ruc LIKE ? OR telefono LIKE ? OR correo LIKE ?";
        }

        sql += " ORDER BY razon_social";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneBusqueda) {
                String filtro = "%" + busqueda.trim() + "%";
                ps.setString(1, filtro);
                ps.setString(2, filtro);
                ps.setString(3, filtro);
                ps.setString(4, filtro);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    proveedores.add(mapearProveedor(rs));
                }
            }
        }

        return proveedores;
    }

    public Proveedor obtenerPorId(int idProveedor) throws SQLException {
        String sql = "SELECT id_proveedor, razon_social, ruc, telefono, direccion, correo "
                + "FROM proveedor WHERE id_proveedor = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProveedor(rs);
                }
            }
        }

        return null;
    }

    public void guardar(Proveedor proveedor) throws SQLException {
        String sql = "INSERT INTO proveedor (razon_social, ruc, telefono, direccion, correo) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, proveedor.getRazonSocial());
            ps.setString(2, proveedor.getRuc());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getDireccion());
            ps.setString(5, proveedor.getCorreo());
            ps.executeUpdate();
        }
    }

    public void actualizar(Proveedor proveedor) throws SQLException {
        String sql = "UPDATE proveedor SET razon_social = ?, ruc = ?, telefono = ?, direccion = ?, correo = ? "
                + "WHERE id_proveedor = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, proveedor.getRazonSocial());
            ps.setString(2, proveedor.getRuc());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getDireccion());
            ps.setString(5, proveedor.getCorreo());
            ps.setInt(6, proveedor.getIdProveedor());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idProveedor) throws SQLException {
        String sql = "DELETE FROM proveedor WHERE id_proveedor = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("No puedo eliminar el proveedor porque tiene productos asociados.", e);
        }
    }

    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor();
        proveedor.setIdProveedor(rs.getInt("id_proveedor"));
        proveedor.setRazonSocial(rs.getString("razon_social"));
        proveedor.setRuc(rs.getString("ruc"));
        proveedor.setTelefono(rs.getString("telefono"));
        proveedor.setDireccion(rs.getString("direccion"));
        proveedor.setCorreo(rs.getString("correo"));
        return proveedor;
    }
}
