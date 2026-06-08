package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import modelo.Producto;

public class ProductoDAO {

    public List<Producto> listar(String busqueda) throws SQLException {
        String sql = consultaBase();
        boolean tieneBusqueda = busqueda != null && !busqueda.trim().isEmpty();

        if (tieneBusqueda) {
            sql += " WHERE p.nombre_producto LIKE ? OR c.nombre_categoria LIKE ? OR pr.razon_social LIKE ?";
        }

        sql += " ORDER BY p.nombre_producto";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneBusqueda) {
                String filtro = "%" + busqueda.trim() + "%";
                ps.setString(1, filtro);
                ps.setString(2, filtro);
                ps.setString(3, filtro);
            }

            return ejecutarListado(ps);
        }
    }

    public List<Producto> listarStockBajo() throws SQLException {
        String sql = consultaBase()
                + " WHERE p.stock <= p.stock_minimo"
                + " ORDER BY p.stock ASC, p.nombre_producto";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            return ejecutarListado(ps);
        }
    }

    public Producto obtenerPorId(int idProducto) throws SQLException {
        String sql = consultaBase() + " WHERE p.id_producto = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }

        return null;
    }

    public void guardar(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto (nombre_producto, descripcion, precio_compra, precio_venta, "
                + "stock, stock_minimo, id_categoria, id_proveedor) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, producto.getNombreProducto());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecioCompra());
            ps.setBigDecimal(4, producto.getPrecioVenta());
            ps.setInt(5, producto.getStock());
            ps.setInt(6, producto.getStockMinimo());
            ps.setInt(7, producto.getIdCategoria());
            ps.setInt(8, producto.getIdProveedor());
            ps.executeUpdate();
        }
    }

    public void actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE producto SET nombre_producto = ?, descripcion = ?, precio_compra = ?, "
                + "precio_venta = ?, stock = ?, stock_minimo = ?, id_categoria = ?, id_proveedor = ? "
                + "WHERE id_producto = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, producto.getNombreProducto());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecioCompra());
            ps.setBigDecimal(4, producto.getPrecioVenta());
            ps.setInt(5, producto.getStock());
            ps.setInt(6, producto.getStockMinimo());
            ps.setInt(7, producto.getIdCategoria());
            ps.setInt(8, producto.getIdProveedor());
            ps.setInt(9, producto.getIdProducto());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idProducto) throws SQLException {
        String sql = "DELETE FROM producto WHERE id_producto = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("No puedo eliminar el producto porque esta asociado a una venta.", e);
        }
    }

    private String consultaBase() {
        return "SELECT p.id_producto, p.nombre_producto, p.descripcion, p.precio_compra, p.precio_venta, "
                + "p.stock, p.stock_minimo, p.id_categoria, p.id_proveedor, "
                + "c.nombre_categoria, pr.razon_social "
                + "FROM producto p "
                + "INNER JOIN categoria c ON p.id_categoria = c.id_categoria "
                + "INNER JOIN proveedor pr ON p.id_proveedor = pr.id_proveedor";
    }

    private List<Producto> ejecutarListado(PreparedStatement ps) throws SQLException {
        List<Producto> productos = new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }

        return productos;
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(rs.getInt("id_producto"));
        producto.setNombreProducto(rs.getString("nombre_producto"));
        producto.setDescripcion(rs.getString("descripcion"));
        producto.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        producto.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        producto.setStock(rs.getInt("stock"));
        producto.setStockMinimo(rs.getInt("stock_minimo"));
        producto.setIdCategoria(rs.getInt("id_categoria"));
        producto.setIdProveedor(rs.getInt("id_proveedor"));
        producto.setNombreCategoria(rs.getString("nombre_categoria"));
        producto.setRazonSocialProveedor(rs.getString("razon_social"));
        return producto;
    }
}
