package controlador;

import dao.ProveedorDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Proveedor;

@WebServlet(name = "ProveedorServlet", urlPatterns = {"/ProveedorServlet"})
public class ProveedorServlet extends HttpServlet {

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
                    eliminarProveedor(request, response);
                    break;
                default:
                    listarProveedores(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", e.getMessage());
            listarProveedoresSeguro(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String accion = obtenerAccion(request);

        try {
            if ("actualizar".equals(accion)) {
                actualizarProveedor(request, response);
            } else {
                guardarProveedor(request, response);
            }
        } catch (SQLException e) {
            Proveedor proveedor = construirProveedorDesdeRequest(request);
            request.setAttribute("proveedor", proveedor);
            request.setAttribute("modo", "actualizar".equals(accion) ? "editar" : "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", traducirError(e));
            request.getRequestDispatcher("proveedores/formulario.jsp").forward(request, response);
        }
    }

    private void listarProveedores(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String busqueda = request.getParameter("busqueda");
        List<Proveedor> proveedores = proveedorDAO.listar(busqueda);
        pasarMensajeFlash(request);

        request.setAttribute("proveedores", proveedores);
        request.setAttribute("busqueda", busqueda);
        request.getRequestDispatcher("proveedores/listar.jsp").forward(request, response);
    }

    private void listarProveedoresSeguro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("proveedores", proveedorDAO.listar(null));
        } catch (SQLException ignored) {
            request.setAttribute("proveedores", java.util.Collections.emptyList());
        }
        request.getRequestDispatcher("proveedores/listar.jsp").forward(request, response);
    }

    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("proveedor", new Proveedor());
        request.setAttribute("modo", "nuevo");
        request.getRequestDispatcher("proveedores/formulario.jsp").forward(request, response);
    }

    private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int idProveedor = obtenerId(request);
        Proveedor proveedor = proveedorDAO.obtenerPorId(idProveedor);

        if (proveedor == null) {
            guardarMensajeFlash(request, "error", "No encontre el proveedor solicitado.");
            response.sendRedirect("ProveedorServlet");
            return;
        }

        request.setAttribute("proveedor", proveedor);
        request.setAttribute("modo", "editar");
        request.getRequestDispatcher("proveedores/formulario.jsp").forward(request, response);
    }

    private void guardarProveedor(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Proveedor proveedor = construirProveedorDesdeRequest(request);
        String error = validar(proveedor);

        if (error != null) {
            request.setAttribute("proveedor", proveedor);
            request.setAttribute("modo", "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            request.getRequestDispatcher("proveedores/formulario.jsp").forward(request, response);
            return;
        }

        proveedorDAO.guardar(proveedor);
        guardarMensajeFlash(request, "exito", "Proveedor registrado correctamente.");
        response.sendRedirect("ProveedorServlet");
    }

    private void actualizarProveedor(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Proveedor proveedor = construirProveedorDesdeRequest(request);
        proveedor.setIdProveedor(obtenerId(request));
        String error = validar(proveedor);

        if (error != null) {
            request.setAttribute("proveedor", proveedor);
            request.setAttribute("modo", "editar");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            request.getRequestDispatcher("proveedores/formulario.jsp").forward(request, response);
            return;
        }

        proveedorDAO.actualizar(proveedor);
        guardarMensajeFlash(request, "exito", "Proveedor actualizado correctamente.");
        response.sendRedirect("ProveedorServlet");
    }

    private void eliminarProveedor(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int idProveedor = obtenerId(request);
        proveedorDAO.eliminar(idProveedor);
        guardarMensajeFlash(request, "exito", "Proveedor eliminado correctamente.");
        response.sendRedirect("ProveedorServlet");
    }

    private Proveedor construirProveedorDesdeRequest(HttpServletRequest request) {
        Proveedor proveedor = new Proveedor();
        proveedor.setRazonSocial(limpiar(request.getParameter("razonSocial")));
        proveedor.setRuc(limpiar(request.getParameter("ruc")));
        proveedor.setTelefono(limpiar(request.getParameter("telefono")));
        proveedor.setDireccion(limpiar(request.getParameter("direccion")));
        proveedor.setCorreo(limpiar(request.getParameter("correo")));
        return proveedor;
    }

    private String validar(Proveedor proveedor) {
        if (proveedor.getRazonSocial() == null || proveedor.getRazonSocial().isEmpty()) {
            return "La razon social es obligatoria.";
        }

        if (proveedor.getRazonSocial().length() > 150) {
            return "La razon social no debe superar 150 caracteres.";
        }

        if (proveedor.getRuc() == null || proveedor.getRuc().isEmpty()) {
            return "El RUC es obligatorio.";
        }

        if (!proveedor.getRuc().matches("\\d{11}")) {
            return "El RUC debe tener exactamente 11 digitos.";
        }

        if (proveedor.getTelefono() != null && proveedor.getTelefono().length() > 20) {
            return "El telefono no debe superar 20 caracteres.";
        }

        if (proveedor.getDireccion() != null && proveedor.getDireccion().length() > 200) {
            return "La direccion no debe superar 200 caracteres.";
        }

        if (proveedor.getCorreo() != null && proveedor.getCorreo().length() > 120) {
            return "El correo no debe superar 120 caracteres.";
        }

        if (proveedor.getCorreo() != null && !proveedor.getCorreo().isEmpty()
                && !proveedor.getCorreo().contains("@")) {
            return "El correo debe tener un formato valido.";
        }

        return null;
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

    private String traducirError(SQLException e) {
        String mensaje = e.getMessage();
        if (mensaje != null && mensaje.toLowerCase().contains("duplicate")) {
            return "Ya existe un proveedor con ese RUC.";
        }
        return mensaje == null ? "Ocurrio un error al procesar el proveedor." : mensaje;
    }
}
