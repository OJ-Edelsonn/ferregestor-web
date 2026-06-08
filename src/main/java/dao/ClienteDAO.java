package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;

public class ClienteDAO {

    public List<Cliente> listar(String busqueda) throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombres, apellidos, dni_ruc, telefono, direccion, correo FROM cliente";

        boolean tieneBusqueda = busqueda != null && !busqueda.trim().isEmpty();
        if (tieneBusqueda) {
            sql += " WHERE nombres LIKE ? OR apellidos LIKE ? OR dni_ruc LIKE ? OR telefono LIKE ? OR correo LIKE ?";
        }

        sql += " ORDER BY apellidos, nombres";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneBusqueda) {
                String filtro = "%" + busqueda.trim() + "%";
                ps.setString(1, filtro);
                ps.setString(2, filtro);
                ps.setString(3, filtro);
                ps.setString(4, filtro);
                ps.setString(5, filtro);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapearCliente(rs));
                }
            }
        }

        return clientes;
    }

    public Cliente obtenerPorId(int idCliente) throws SQLException {
        String sql = "SELECT id_cliente, nombres, apellidos, dni_ruc, telefono, direccion, correo "
                + "FROM cliente WHERE id_cliente = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        }

        return null;
    }

    public void guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nombres, apellidos, dni_ruc, telefono, direccion, correo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getDniRuc());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getDireccion());
            ps.setString(6, cliente.getCorreo());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombres = ?, apellidos = ?, dni_ruc = ?, telefono = ?, direccion = ?, correo = ? "
                + "WHERE id_cliente = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getDniRuc());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getDireccion());
            ps.setString(6, cliente.getCorreo());
            ps.setInt(7, cliente.getIdCliente());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM cliente WHERE id_cliente = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("No puedo eliminar el cliente porque tiene ventas asociadas.", e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setNombres(rs.getString("nombres"));
        cliente.setApellidos(rs.getString("apellidos"));
        cliente.setDniRuc(rs.getString("dni_ruc"));
        cliente.setTelefono(rs.getString("telefono"));
        cliente.setDireccion(rs.getString("direccion"));
        cliente.setCorreo(rs.getString("correo"));
        return cliente;
    }
}
