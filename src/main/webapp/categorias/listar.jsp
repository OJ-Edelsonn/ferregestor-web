<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Categorias - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Gestion de categorias</p>
    </header>

    <main class="contenedor">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <strong>Categorias</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>Categorias</h2>
                    <p>Organizo los productos por lineas como construccion, herramientas, pinturas y otros.</p>
                </div>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/CategoriaServlet?accion=nuevo">Nueva categoria</a>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="barra-busqueda" action="${pageContext.request.contextPath}/CategoriaServlet" method="get">
                <input type="text" name="busqueda" placeholder="Buscar por nombre o descripcion" value="${busqueda}">
                <button class="btn btn-secundario" type="submit">Buscar</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/CategoriaServlet">Limpiar</a>
            </form>

            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Descripcion</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="categoria" items="${categorias}">
                            <tr>
                                <td>${categoria.idCategoria}</td>
                                <td>${categoria.nombreCategoria}</td>
                                <td>${categoria.descripcion}</td>
                                <td class="acciones">
                                    <a class="btn btn-secundario" href="${pageContext.request.contextPath}/CategoriaServlet?accion=editar&id=${categoria.idCategoria}">Editar</a>
                                    <a class="btn btn-peligro" href="${pageContext.request.contextPath}/CategoriaServlet?accion=eliminar&id=${categoria.idCategoria}" onclick="return confirm('Deseo eliminar esta categoria?');">Eliminar</a>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty categorias}">
                            <tr>
                                <td colspan="4" class="sin-datos">No encontre categorias registradas.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</body>
</html>
