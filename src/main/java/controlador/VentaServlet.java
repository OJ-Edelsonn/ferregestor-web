package controlador;

import dao.ClienteDAO;
import dao.ProductoDAO;
import dao.VentaDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.DetalleVenta;
import modelo.Venta;

@WebServlet(name = "VentaServlet", urlPatterns = {"/VentaServlet"})
public class VentaServlet extends HttpServlet {

    private final VentaDAO ventaDAO = new VentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = obtenerAccion(request);

        try {
            switch (accion) {
                case "nueva":
                    mostrarFormularioNueva(request, response);
                    break;
                case "detalle":
                    mostrarDetalle(request, response);
                    break;
                case "anular":
                    anularVenta(request, response);
                    break;
                default:
                    listarVentas(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", e.getMessage());
            listarVentasSeguro(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            Venta venta = construirVentaDesdeRequest(request);
            int idVenta = ventaDAO.registrar(venta);
            guardarMensajeFlash(request, "exito", "Venta registrada correctamente con codigo " + idVenta + ".");
            response.sendRedirect("VentaServlet?accion=detalle&id=" + idVenta);
        } catch (SQLException | IllegalArgumentException e) {
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", e.getMessage());
            cargarDatosFormulario(request);
            request.getRequestDispatcher("ventas/nueva.jsp").forward(request, response);
        }
    }

    private void listarVentas(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String busqueda = request.getParameter("busqueda");
        pasarMensajeFlash(request);

        request.setAttribute("ventas", ventaDAO.listar(busqueda));
        request.setAttribute("busqueda", busqueda);
        request.getRequestDispatcher("ventas/listar.jsp").forward(request, response);
    }

    private void listarVentasSeguro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("ventas", ventaDAO.listar(null));
        } catch (SQLException ignored) {
            request.setAttribute("ventas", java.util.Collections.emptyList());
        }
        request.getRequestDispatcher("ventas/listar.jsp").forward(request, response);
    }

    private void mostrarFormularioNueva(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        cargarDatosFormulario(request);
        request.getRequestDispatcher("ventas/nueva.jsp").forward(request, response);
    }

    private void mostrarDetalle(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        pasarMensajeFlash(request);
        int idVenta = obtenerId(request);
        Venta venta = ventaDAO.obtenerPorId(idVenta);

        if (venta == null) {
            guardarMensajeFlash(request, "error", "No encontre la venta solicitada.");
            response.sendRedirect("VentaServlet");
            return;
        }

        request.setAttribute("venta", venta);
        request.getRequestDispatcher("ventas/detalle.jsp").forward(request, response);
    }

    private void anularVenta(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int idVenta = obtenerId(request);
        ventaDAO.anular(idVenta);
        guardarMensajeFlash(request, "exito", "Venta anulada correctamente y stock restaurado.");
        response.sendRedirect("VentaServlet");
    }

    private Venta construirVentaDesdeRequest(HttpServletRequest request) {
        Venta venta = new Venta();
        venta.setIdCliente(obtenerEntero(request.getParameter("idCliente"), "Debo seleccionar un cliente."));

        String[] idsProducto = request.getParameterValues("idProducto");
        String[] cantidades = request.getParameterValues("cantidad");

        if (idsProducto == null || cantidades == null) {
            return venta;
        }

        for (int i = 0; i < idsProducto.length && i < cantidades.length; i++) {
            int idProducto = obtenerEnteroOpcional(idsProducto[i]);
            int cantidad = obtenerEnteroOpcional(cantidades[i]);

            if (idProducto > 0 || cantidad > 0) {
                if (idProducto <= 0 || cantidad <= 0) {
                    throw new IllegalArgumentException("Cada producto seleccionado debe tener una cantidad mayor a cero.");
                }

                DetalleVenta detalle = new DetalleVenta();
                detalle.setIdProducto(idProducto);
                detalle.setCantidad(cantidad);
                venta.agregarDetalle(detalle);
            }
        }

        return venta;
    }

    private void cargarDatosFormulario(HttpServletRequest request) throws ServletException {
        try {
            request.setAttribute("clientes", clienteDAO.listar(null));
            request.setAttribute("productos", productoDAO.listar(null));
        } catch (SQLException e) {
            throw new ServletException("No pude cargar clientes y productos.", e);
        }
    }

    private String obtenerAccion(HttpServletRequest request) {
        String accion = request.getParameter("accion");
        return accion == null || accion.trim().isEmpty() ? "listar" : accion.trim();
    }

    private int obtenerId(HttpServletRequest request) {
        return obtenerEntero(request.getParameter("id"), "Codigo no valido.");
    }

    private int obtenerEntero(String valor, String mensajeError) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }

        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private int obtenerEnteroOpcional(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return 0;
        }

        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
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
}
