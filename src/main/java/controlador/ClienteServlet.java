package controlador;

import dao.ClienteDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Cliente;

@WebServlet(name = "ClienteServlet", urlPatterns = {"/ClienteServlet"})
public class ClienteServlet extends HttpServlet {

    private final ClienteDAO clienteDAO = new ClienteDAO();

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
                    eliminarCliente(request, response);
                    break;
                default:
                    listarClientes(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", e.getMessage());
            listarClientesSeguro(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String accion = obtenerAccion(request);

        try {
            if ("actualizar".equals(accion)) {
                actualizarCliente(request, response);
            } else {
                guardarCliente(request, response);
            }
        } catch (SQLException e) {
            Cliente cliente = construirClienteDesdeRequest(request);
            request.setAttribute("cliente", cliente);
            request.setAttribute("modo", "actualizar".equals(accion) ? "editar" : "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", traducirError(e));
            request.getRequestDispatcher("clientes/formulario.jsp").forward(request, response);
        }
    }

    private void listarClientes(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String busqueda = request.getParameter("busqueda");
        List<Cliente> clientes = clienteDAO.listar(busqueda);
        pasarMensajeFlash(request);

        request.setAttribute("clientes", clientes);
        request.setAttribute("busqueda", busqueda);
        request.getRequestDispatcher("clientes/listar.jsp").forward(request, response);
    }

    private void listarClientesSeguro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("clientes", clienteDAO.listar(null));
        } catch (SQLException ignored) {
            request.setAttribute("clientes", java.util.Collections.emptyList());
        }
        request.getRequestDispatcher("clientes/listar.jsp").forward(request, response);
    }

    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("cliente", new Cliente());
        request.setAttribute("modo", "nuevo");
        request.getRequestDispatcher("clientes/formulario.jsp").forward(request, response);
    }

    private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int idCliente = obtenerId(request);
        Cliente cliente = clienteDAO.obtenerPorId(idCliente);

        if (cliente == null) {
            guardarMensajeFlash(request, "error", "No encontre el cliente solicitado.");
            response.sendRedirect("ClienteServlet");
            return;
        }

        request.setAttribute("cliente", cliente);
        request.setAttribute("modo", "editar");
        request.getRequestDispatcher("clientes/formulario.jsp").forward(request, response);
    }

    private void guardarCliente(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Cliente cliente = construirClienteDesdeRequest(request);
        String error = validar(cliente);

        if (error != null) {
            request.setAttribute("cliente", cliente);
            request.setAttribute("modo", "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            request.getRequestDispatcher("clientes/formulario.jsp").forward(request, response);
            return;
        }

        clienteDAO.guardar(cliente);
        guardarMensajeFlash(request, "exito", "Cliente registrado correctamente.");
        response.sendRedirect("ClienteServlet");
    }

    private void actualizarCliente(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Cliente cliente = construirClienteDesdeRequest(request);
        cliente.setIdCliente(obtenerId(request));
        String error = validar(cliente);

        if (error != null) {
            request.setAttribute("cliente", cliente);
            request.setAttribute("modo", "editar");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            request.getRequestDispatcher("clientes/formulario.jsp").forward(request, response);
            return;
        }

        clienteDAO.actualizar(cliente);
        guardarMensajeFlash(request, "exito", "Cliente actualizado correctamente.");
        response.sendRedirect("ClienteServlet");
    }

    private void eliminarCliente(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int idCliente = obtenerId(request);
        clienteDAO.eliminar(idCliente);
        guardarMensajeFlash(request, "exito", "Cliente eliminado correctamente.");
        response.sendRedirect("ClienteServlet");
    }

    private Cliente construirClienteDesdeRequest(HttpServletRequest request) {
        Cliente cliente = new Cliente();
        cliente.setNombres(limpiar(request.getParameter("nombres")));
        cliente.setApellidos(limpiar(request.getParameter("apellidos")));
        cliente.setDniRuc(limpiar(request.getParameter("dniRuc")));
        cliente.setTelefono(limpiar(request.getParameter("telefono")));
        cliente.setDireccion(limpiar(request.getParameter("direccion")));
        cliente.setCorreo(limpiar(request.getParameter("correo")));
        return cliente;
    }

    private String validar(Cliente cliente) {
        if (cliente.getNombres() == null || cliente.getNombres().isEmpty()) {
            return "Los nombres son obligatorios.";
        }

        if (cliente.getApellidos() == null || cliente.getApellidos().isEmpty()) {
            return "Los apellidos son obligatorios.";
        }

        if (cliente.getNombres().length() > 100) {
            return "Los nombres no deben superar 100 caracteres.";
        }

        if (cliente.getApellidos().length() > 100) {
            return "Los apellidos no deben superar 100 caracteres.";
        }

        if (cliente.getDniRuc() == null || cliente.getDniRuc().isEmpty()) {
            return "El DNI/RUC es obligatorio.";
        }

        if (!cliente.getDniRuc().matches("\\d{8}|\\d{11}")) {
            return "El DNI/RUC debe tener 8 digitos si es DNI o 11 digitos si es RUC.";
        }

        if (cliente.getTelefono() != null && cliente.getTelefono().length() > 20) {
            return "El telefono no debe superar 20 caracteres.";
        }

        if (cliente.getDireccion() != null && cliente.getDireccion().length() > 200) {
            return "La direccion no debe superar 200 caracteres.";
        }

        if (cliente.getCorreo() != null && cliente.getCorreo().length() > 120) {
            return "El correo no debe superar 120 caracteres.";
        }

        if (cliente.getCorreo() != null && !cliente.getCorreo().isEmpty()
                && !cliente.getCorreo().contains("@")) {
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
            return "Ya existe un cliente con ese DNI/RUC.";
        }
        return mensaje == null ? "Ocurrio un error al procesar el cliente." : mensaje;
    }
}
