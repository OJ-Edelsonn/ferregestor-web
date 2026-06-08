package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import modelo.Categoria;

public class CategoriaDAO {

    public List<Categoria> listar(String busqueda) throws SQLException {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT id_categoria, nombre_categoria, descripcion FROM categoria";

        boolean tieneBusqueda = busqueda != null && !busqueda.trim().isEmpty();
        if (tieneBusqueda) {
            sql += " WHERE nombre_categoria LIKE ? OR descripcion LIKE ?";
        }

        sql += " ORDER BY nombre_categoria";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneBusqueda) {
                String filtro = "%" + busqueda.trim() + "%";
                ps.setString(1, filtro);
                ps.setString(2, filtro);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categorias.add(mapearCategoria(rs));
                }
            }
        }

        return categorias;
    }

    public Categoria obtenerPorId(int idCategoria) throws SQLException {
        String sql = "SELECT id_categoria, nombre_categoria, descripcion FROM categoria WHERE id_categoria = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCategoria(rs);
                }
            }
        }

        return null;
    }

    public void guardar(Categoria categoria) throws SQLException {
        String sql = "INSERT INTO categoria (nombre_categoria, descripcion) VALUES (?, ?)";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, categoria.getNombreCategoria());
            ps.setString(2, categoria.getDescripcion());
            ps.executeUpdate();
        }
    }

    public void actualizar(Categoria categoria) throws SQLException {
        String sql = "UPDATE categoria SET nombre_categoria = ?, descripcion = ? WHERE id_categoria = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, categoria.getNombreCategoria());
            ps.setString(2, categoria.getDescripcion());
            ps.setInt(3, categoria.getIdCategoria());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idCategoria) throws SQLException {
        String sql = "DELETE FROM categoria WHERE id_categoria = ?";

        try (Connection cn = Conexion.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("No puedo eliminar la categoria porque tiene productos asociados.", e);
        }
    }

    private Categoria mapearCategoria(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(rs.getInt("id_categoria"));
        categoria.setNombreCategoria(rs.getString("nombre_categoria"));
        categoria.setDescripcion(rs.getString("descripcion"));
        return categoria;
    }
}
