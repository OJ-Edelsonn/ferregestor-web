package controlador;

import dao.CategoriaDAO;
import dao.ProductoDAO;
import dao.ProveedorDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Producto;

@WebServlet(name = "ProductoServlet", urlPatterns = {"/ProductoServlet"})
public class ProductoServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = obtenerAccion(request);

        try {
            switch (accion) {
                case "nuevo":
                    mostrarFormularioNuevo(request, response);
                    break;
                case "editar":
                    mostrarFormularioEditar(request, response);
                    break;
                case "eliminar":
                    eliminarProducto(request, response);
                    break;
                case "stockBajo":
                    listarStockBajo(request, response);
                    break;
                default:
                    listarProductos(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", e.getMessage());
            listarProductosSeguro(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String accion = obtenerAccion(request);

        try {
            if ("actualizar".equals(accion)) {
                actualizarProducto(request, response);
            } else {
                guardarProducto(request, response);
            }
        } catch (SQLException | IllegalArgumentException e) {
            Producto producto = construirProductoSeguro(request);
            if ("actualizar".equals(accion)) {
                producto.setIdProducto(obtenerId(request));
            }
            request.setAttribute("producto", producto);
            request.setAttribute("modo", "actualizar".equals(accion) ? "editar" : "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", traducirError(e));
            cargarCombos(request);
            request.getRequestDispatcher("productos/formulario.jsp").forward(request, response);
        }
    }

    private void listarProductos(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String busqueda = request.getParameter("busqueda");
        List<Producto> productos = productoDAO.listar(busqueda);
        pasarMensajeFlash(request);

        request.setAttribute("productos", productos);
        request.setAttribute("busqueda", busqueda);
        request.setAttribute("tituloListado", "Productos");
        request.setAttribute("subtituloListado", "Administro los productos que vendo en la ferreteria.");
        request.getRequestDispatcher("productos/listar.jsp").forward(request, response);
    }

    private void listarStockBajo(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        List<Producto> productos = productoDAO.listarStockBajo();
        pasarMensajeFlash(request);

        request.setAttribute("productos", productos);
        request.setAttribute("tituloListado", "Productos con bajo stock");
        request.setAttribute("subtituloListado", "Reviso los productos cuyo stock esta en el minimo o por debajo.");
        request.setAttribute("vistaStockBajo", true);
        request.getRequestDispatcher("productos/listar.jsp").forward(request, response);
    }

    private void listarProductosSeguro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("productos", productoDAO.listar(null));
        } catch (SQLException ignored) {
            request.setAttribute("productos", java.util.Collections.emptyList());
        }
        request.setAttribute("tituloListado", "Productos");
        request.setAttribute("subtituloListado", "Administro los productos que vendo en la ferreteria.");
        request.getRequestDispatcher("productos/listar.jsp").forward(request, response);
    }

    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        request.setAttribute("producto", new Producto());
        request.setAttribute("modo", "nuevo");
        cargarCombos(request);
        request.getRequestDispatcher("productos/formulario.jsp").forward(request, response);
    }

    private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int idProducto = obtenerId(request);
        Producto producto = productoDAO.obtenerPorId(idProducto);

        if (producto == null) {
            guardarMensajeFlash(request, "error", "No encontre el producto solicitado.");
            response.sendRedirect("ProductoServlet");
            return;
        }

        request.setAttribute("producto", producto);
        request.setAttribute("modo", "editar");
        cargarCombos(request);
        request.getRequestDispatcher("productos/formulario.jsp").forward(request, response);
    }

    private void guardarProducto(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Producto producto = construirProductoDesdeRequest(request);
        String error = validar(producto);

        if (error != null) {
            request.setAttribute("producto", producto);
            request.setAttribute("modo", "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            cargarCombos(request);
            request.getRequestDispatcher("productos/formulario.jsp").forward(request, response);
            return;
        }

        productoDAO.guardar(producto);
        guardarMensajeFlash(request, "exito", "Producto registrado correctamente.");
        response.sendRedirect("ProductoServlet");
    }

    private void actualizarProducto(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Producto producto = construirProductoDesdeRequest(request);
        producto.setIdProducto(obtenerId(request));
        String error = validar(producto);

        if (error != null) {
            request.setAttribute("producto", producto);
            request.setAttribute("modo", "editar");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            cargarCombos(request);
            request.getRequestDispatcher("productos/formulario.jsp").forward(request, response);
            return;
        }

        productoDAO.actualizar(producto);
        guardarMensajeFlash(request, "exito", "Producto actualizado correctamente.");
        response.sendRedirect("ProductoServlet");
    }

    private void eliminarProducto(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int idProducto = obtenerId(request);
        productoDAO.eliminar(idProducto);
        guardarMensajeFlash(request, "exito", "Producto eliminado correctamente.");
        response.sendRedirect("ProductoServlet");
    }

    private Producto construirProductoDesdeRequest(HttpServletRequest request) {
        Producto producto = new Producto();
        producto.setNombreProducto(limpiar(request.getParameter("nombreProducto")));
        producto.setDescripcion(limpiar(request.getParameter("descripcion")));
        producto.setPrecioCompra(obtenerDecimal(request, "precioCompra", "El precio de compra debe ser numerico."));
        producto.setPrecioVenta(obtenerDecimal(request, "precioVenta", "El precio de venta debe ser numerico."));
        producto.setStock(obtenerEntero(request, "stock", "El stock debe ser un numero entero."));
        producto.setStockMinimo(obtenerEntero(request, "stockMinimo", "El stock minimo debe ser un numero entero."));
        producto.setIdCategoria(obtenerEntero(request, "idCategoria", "Debo seleccionar una categoria."));
        producto.setIdProveedor(obtenerEntero(request, "idProveedor", "Debo seleccionar un proveedor."));
        return producto;
    }

    private Producto construirProductoSeguro(HttpServletRequest request) {
        Producto producto = new Producto();
        producto.setNombreProducto(limpiar(request.getParameter("nombreProducto")));
        producto.setDescripcion(limpiar(request.getParameter("descripcion")));
        producto.setPrecioCompra(obtenerDecimalSeguro(request, "precioCompra"));
        producto.setPrecioVenta(obtenerDecimalSeguro(request, "precioVenta"));
        producto.setStock(obtenerEnteroSeguro(request, "stock"));
        producto.setStockMinimo(obtenerEnteroSeguro(request, "stockMinimo"));
        producto.setIdCategoria(obtenerEnteroSeguro(request, "idCategoria"));
        producto.setIdProveedor(obtenerEnteroSeguro(request, "idProveedor"));
        return producto;
    }

    private String validar(Producto producto) {
        if (producto.getNombreProducto() == null || producto.getNombreProducto().isEmpty()) {
            return "El nombre del producto es obligatorio.";
        }

        if (producto.getNombreProducto().length() > 150) {
            return "El nombre del producto no debe superar 150 caracteres.";
        }

        if (producto.getDescripcion() != null && producto.getDescripcion().length() > 255) {
            return "La descripcion no debe superar 255 caracteres.";
        }

        if (producto.getPrecioCompra() == null || producto.getPrecioCompra().compareTo(BigDecimal.ZERO) < 0) {
            return "El precio de compra no puede estar vacio ni ser negativo.";
        }

        if (producto.getPrecioVenta() == null || producto.getPrecioVenta().compareTo(BigDecimal.ZERO) < 0) {
            return "El precio de venta no puede estar vacio ni ser negativo.";
        }

        if (producto.getStock() < 0) {
            return "El stock no puede ser negativo.";
        }

        if (producto.getStockMinimo() < 0) {
            return "El stock minimo no puede ser negativo.";
        }

        if (producto.getIdCategoria() <= 0) {
            return "Debo seleccionar una categoria.";
        }

        if (producto.getIdProveedor() <= 0) {
            return "Debo seleccionar un proveedor.";
        }

        return null;
    }

    private void cargarCombos(HttpServletRequest request) throws ServletException {
        try {
            request.setAttribute("categorias", categoriaDAO.listar(null));
            request.setAttribute("proveedores", proveedorDAO.listar(null));
        } catch (SQLException e) {
            throw new ServletException("No pude cargar categorias y proveedores.", e);
        }
    }

    private BigDecimal obtenerDecimal(HttpServletRequest request, String nombreParametro, String mensajeError) {
        String valor = limpiar(request.getParameter(nombreParametro)).replace(",", ".");
        if (valor.isEmpty()) {
            return null;
        }

        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private BigDecimal obtenerDecimalSeguro(HttpServletRequest request, String nombreParametro) {
        try {
            return obtenerDecimal(request, nombreParametro, "");
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private int obtenerEntero(HttpServletRequest request, String nombreParametro, String mensajeError) {
        String valor = limpiar(request.getParameter(nombreParametro));
        if (valor.isEmpty()) {
            return -1;
        }

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private int obtenerEnteroSeguro(HttpServletRequest request, String nombreParametro) {
        try {
            return obtenerEntero(request, nombreParametro, "");
        } catch (IllegalArgumentException e) {
            return -1;
        }
    }

    private String obtenerAccion(HttpServletRequest request) {
        String accion = request.getParameter("accion");
        return accion == null || accion.trim().isEmpty() ? "listar" : accion.trim();
    }

    private int obtenerId(HttpServletRequest request) {
        String valor = request.getParameter("id");
        if (valor == null || valor.trim().isEmpty()) {
            return 0;
        }
        return Integer.parseInt(valor);
    }

    private String limpiar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.trim();
    }

    private void guardarMensajeFlash(HttpServletRequest request, String tipo, String mensaje) {
        HttpSession session = request.getSession();
        session.setAttribute("tipoMensaje", tipo);
        session.setAttribute("mensaje", mensaje);
    }

    private void pasarMensajeFlash(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Object tipo = session.getAttribute("tipoMensaje");
        Object mensaje = session.getAttribute("mensaje");

        if (mensaje != null) {
            request.setAttribute("tipoMensaje", tipo);
            request.setAttribute("mensaje", mensaje);
            session.removeAttribute("tipoMensaje");
            session.removeAttribute("mensaje");
        }
    }

    private String traducirError(Exception e) {
        String mensaje = e.getMessage();
        return mensaje == null || mensaje.isEmpty() ? "Ocurrio un error al procesar el producto." : mensaje;
    }
}
