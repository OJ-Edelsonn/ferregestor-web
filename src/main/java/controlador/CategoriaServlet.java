package controlador;

import dao.CategoriaDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Categoria;

@WebServlet(name = "CategoriaServlet", urlPatterns = {"/CategoriaServlet"})
public class CategoriaServlet extends HttpServlet {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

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
                    eliminarCategoria(request, response);
                    break;
                default:
                    listarCategorias(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", e.getMessage());
            listarCategoriasSeguro(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String accion = obtenerAccion(request);

        try {
            if ("actualizar".equals(accion)) {
                actualizarCategoria(request, response);
            } else {
                guardarCategoria(request, response);
            }
        } catch (SQLException e) {
            Categoria categoria = construirCategoriaDesdeRequest(request);
            request.setAttribute("categoria", categoria);
            request.setAttribute("modo", "actualizar".equals(accion) ? "editar" : "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", traducirError(e));
            request.getRequestDispatcher("categorias/formulario.jsp").forward(request, response);
        }
    }

    private void listarCategorias(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String busqueda = request.getParameter("busqueda");
        List<Categoria> categorias = categoriaDAO.listar(busqueda);
        pasarMensajeFlash(request);

        request.setAttribute("categorias", categorias);
        request.setAttribute("busqueda", busqueda);
        request.getRequestDispatcher("categorias/listar.jsp").forward(request, response);
    }

    private void listarCategoriasSeguro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categorias", categoriaDAO.listar(null));
        } catch (SQLException ignored) {
            request.setAttribute("categorias", java.util.Collections.emptyList());
        }
        request.getRequestDispatcher("categorias/listar.jsp").forward(request, response);
    }

    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categoria", new Categoria());
        request.setAttribute("modo", "nuevo");
        request.getRequestDispatcher("categorias/formulario.jsp").forward(request, response);
    }

    private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int idCategoria = obtenerId(request);
        Categoria categoria = categoriaDAO.obtenerPorId(idCategoria);

        if (categoria == null) {
            guardarMensajeFlash(request, "error", "No encontre la categoria solicitada.");
            response.sendRedirect("CategoriaServlet");
            return;
        }

        request.setAttribute("categoria", categoria);
        request.setAttribute("modo", "editar");
        request.getRequestDispatcher("categorias/formulario.jsp").forward(request, response);
    }

    private void guardarCategoria(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Categoria categoria = construirCategoriaDesdeRequest(request);
        String error = validar(categoria);

        if (error != null) {
            request.setAttribute("categoria", categoria);
            request.setAttribute("modo", "nuevo");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            request.getRequestDispatcher("categorias/formulario.jsp").forward(request, response);
            return;
        }

        categoriaDAO.guardar(categoria);
        guardarMensajeFlash(request, "exito", "Categoria registrada correctamente.");
        response.sendRedirect("CategoriaServlet");
    }

    private void actualizarCategoria(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Categoria categoria = construirCategoriaDesdeRequest(request);
        categoria.setIdCategoria(obtenerId(request));
        String error = validar(categoria);

        if (error != null) {
            request.setAttribute("categoria", categoria);
            request.setAttribute("modo", "editar");
            request.setAttribute("tipoMensaje", "error");
            request.setAttribute("mensaje", error);
            request.getRequestDispatcher("categorias/formulario.jsp").forward(request, response);
            return;
        }

        categoriaDAO.actualizar(categoria);
        guardarMensajeFlash(request, "exito", "Categoria actualizada correctamente.");
        response.sendRedirect("CategoriaServlet");
    }

    private void eliminarCategoria(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int idCategoria = obtenerId(request);
        categoriaDAO.eliminar(idCategoria);
        guardarMensajeFlash(request, "exito", "Categoria eliminada correctamente.");
        response.sendRedirect("CategoriaServlet");
    }

    private Categoria construirCategoriaDesdeRequest(HttpServletRequest request) {
        Categoria categoria = new Categoria();
        categoria.setNombreCategoria(limpiar(request.getParameter("nombreCategoria")));
        categoria.setDescripcion(limpiar(request.getParameter("descripcion")));
        return categoria;
    }

    private String validar(Categoria categoria) {
        if (categoria.getNombreCategoria() == null || categoria.getNombreCategoria().isEmpty()) {
            return "El nombre de la categoria es obligatorio.";
        }

        if (categoria.getNombreCategoria().length() > 100) {
            return "El nombre de la categoria no debe superar 100 caracteres.";
        }

        if (categoria.getDescripcion() != null && categoria.getDescripcion().length() > 255) {
            return "La descripcion no debe superar 255 caracteres.";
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
            return "Ya existe una categoria con ese nombre.";
        }
        return mensaje == null ? "Ocurrio un error al procesar la categoria." : mensaje;
    }
}
