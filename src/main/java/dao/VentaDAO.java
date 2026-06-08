package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import modelo.DetalleVenta;
import modelo.Venta;

public class VentaDAO {

    public List<Venta> listar(String busqueda) throws SQLException {
        List<Venta> ventas = new ArrayList<>();
        String sql = "SELECT v.id_venta, v.fecha_venta, v.id_cliente, v.total, "
                + "CONCAT(c.nombres, ' ', c.apellidos) AS nombre_cliente "
                + "FROM venta v INNER JOIN cliente c ON v.id_cliente = c.id_cliente";

        boolean tieneBusqueda = busqueda != null && !busqueda.trim().isEmpty();
        if (tieneBusqueda) {
            sql += " WHERE CAST(v.id_venta AS CHAR) LIKE ? "
                    + "OR CONCAT(c.nombres, ' ', c.apellidos) LIKE ? "
                    + "OR c.dni_ruc LIKE ?";
        }

        sql += " ORDER BY v.fecha_venta DESC, v.id_venta DESC";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneBusqueda) {
                String filtro = "%" + busqueda.trim() + "%";
                ps.setString(1, filtro);
                ps.setString(2, filtro);
                ps.setString(3, filtro);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventas.add(mapearVentaResumen(rs));
                }
            }
        }

        return ventas;
    }

    public Venta obtenerPorId(int idVenta) throws SQLException {
        String sqlVenta = "SELECT v.id_venta, v.fecha_venta, v.id_cliente, v.total, "
                + "CONCAT(c.nombres, ' ', c.apellidos) AS nombre_cliente "
                + "FROM venta v INNER JOIN cliente c ON v.id_cliente = c.id_cliente "
                + "WHERE v.id_venta = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sqlVenta)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Venta venta = mapearVentaResumen(rs);
                    venta.setDetalles(listarDetalles(cn, idVenta));
                    return venta;
                }
            }
        }

        return null;
    }

    public int registrar(Venta venta) throws SQLException {
        validarVenta(venta);

        Connection cn = null;
        try {
            cn = Conexion.obtenerConexion();
            cn.setAutoCommit(false);

            int idVenta = insertarVenta(cn, venta.getIdCliente());
            BigDecimal total = BigDecimal.ZERO;

            for (DetalleVenta detalle : venta.getDetalles()) {
                ProductoStock producto = obtenerProductoParaVenta(cn, detalle.getIdProducto());

                if (producto == null) {
                    throw new SQLException("No encontre uno de los productos seleccionados.");
                }

                if (detalle.getCantidad() <= 0) {
                    throw new SQLException("La cantidad debe ser mayor a cero.");
                }

                if (producto.stock < detalle.getCantidad()) {
                    throw new SQLException("Stock insuficiente para " + producto.nombreProducto
                            + ". Stock disponible: " + producto.stock + ".");
                }

                BigDecimal subtotal = producto.precioVenta.multiply(BigDecimal.valueOf(detalle.getCantidad()));
                insertarDetalle(cn, idVenta, detalle.getIdProducto(), detalle.getCantidad(), producto.precioVenta, subtotal);
                descontarStock(cn, detalle.getIdProducto(), detalle.getCantidad());
                total = total.add(subtotal);
            }

            actualizarTotal(cn, idVenta, total);
            cn.commit();
            return idVenta;
        } catch (SQLException e) {
            if (cn != null) {
                cn.rollback();
            }
            throw e;
        } finally {
            if (cn != null) {
                cn.setAutoCommit(true);
                cn.close();
            }
        }
    }

    public void anular(int idVenta) throws SQLException {
        Connection cn = null;
        try {
            cn = Conexion.obtenerConexion();
            cn.setAutoCommit(false);

            List<DetalleVenta> detalles = listarDetalles(cn, idVenta);
            if (detalles.isEmpty()) {
                throw new SQLException("No encontre la venta o no tiene detalle registrado.");
            }

            for (DetalleVenta detalle : detalles) {
                restaurarStock(cn, detalle.getIdProducto(), detalle.getCantidad());
            }

            eliminarVenta(cn, idVenta);
            cn.commit();
        } catch (SQLException e) {
            if (cn != null) {
                cn.rollback();
            }
            throw e;
        } finally {
            if (cn != null) {
                cn.setAutoCommit(true);
                cn.close();
            }
        }
    }

    private int insertarVenta(Connection cn, int idCliente) throws SQLException {
        String sql = "INSERT INTO venta (id_cliente, total) VALUES (?, 0.00)";

        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idCliente);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No pude obtener el codigo de la venta.");
    }

    private void insertarDetalle(Connection cn, int idVenta, int idProducto, int cantidad,
            BigDecimal precioUnitario, BigDecimal subtotal) throws SQLException {

        String sql = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            ps.setBigDecimal(4, precioUnitario);
            ps.setBigDecimal(5, subtotal);
            ps.executeUpdate();
        }
    }

    private void descontarStock(Connection cn, int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE producto SET stock = stock - ? WHERE id_producto = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        }
    }

    private void restaurarStock(Connection cn, int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE producto SET stock = stock + ? WHERE id_producto = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        }
    }

    private void actualizarTotal(Connection cn, int idVenta, BigDecimal total) throws SQLException {
        String sql = "UPDATE venta SET total = ? WHERE id_venta = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBigDecimal(1, total);
            ps.setInt(2, idVenta);
            ps.executeUpdate();
        }
    }

    private void eliminarVenta(Connection cn, int idVenta) throws SQLException {
        String sql = "DELETE FROM venta WHERE id_venta = ?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.executeUpdate();
        }
    }

    private ProductoStock obtenerProductoParaVenta(Connection cn, int idProducto) throws SQLException {
        String sql = "SELECT id_producto, nombre_producto, precio_venta, stock "
                + "FROM producto WHERE id_producto = ? FOR UPDATE";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductoStock producto = new ProductoStock();
                    producto.idProducto = rs.getInt("id_producto");
                    producto.nombreProducto = rs.getString("nombre_producto");
                    producto.precioVenta = rs.getBigDecimal("precio_venta");
                    producto.stock = rs.getInt("stock");
                    return producto;
                }
            }
        }

        return null;
    }

    private List<DetalleVenta> listarDetalles(Connection cn, int idVenta) throws SQLException {
        List<DetalleVenta> detalles = new ArrayList<>();
        String sql = "SELECT d.id_detalle, d.id_venta, d.id_producto, p.nombre_producto, "
                + "d.cantidad, d.precio_unitario, d.subtotal "
                + "FROM detalle_venta d INNER JOIN producto p ON d.id_producto = p.id_producto "
                + "WHERE d.id_venta = ? ORDER BY d.id_detalle";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta detalle = new DetalleVenta();
                    detalle.setIdDetalle(rs.getInt("id_detalle"));
                    detalle.setIdVenta(rs.getInt("id_venta"));
                    detalle.setIdProducto(rs.getInt("id_producto"));
                    detalle.setNombreProducto(rs.getString("nombre_producto"));
                    detalle.setCantidad(rs.getInt("cantidad"));
                    detalle.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    detalle.setSubtotal(rs.getBigDecimal("subtotal"));
                    detalles.add(detalle);
                }
            }
        }

        return detalles;
    }

    private Venta mapearVentaResumen(ResultSet rs) throws SQLException {
        Venta venta = new Venta();
        venta.setIdVenta(rs.getInt("id_venta"));
        Timestamp fecha = rs.getTimestamp("fecha_venta");
        if (fecha != null) {
            venta.setFechaVenta(fecha.toLocalDateTime());
        }
        venta.setIdCliente(rs.getInt("id_cliente"));
        venta.setNombreCliente(rs.getString("nombre_cliente"));
        venta.setTotal(rs.getBigDecimal("total"));
        return venta;
    }

    private void validarVenta(Venta venta) throws SQLException {
        if (venta.getIdCliente() <= 0) {
            throw new SQLException("Debo seleccionar un cliente.");
        }

        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new SQLException("Debo agregar al menos un producto a la venta.");
        }
    }

    private static class ProductoStock {

        private int idProducto;
        private String nombreProducto;
        private BigDecimal precioVenta;
        private int stock;
    }
}
