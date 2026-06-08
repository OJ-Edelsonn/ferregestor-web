<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${modo == 'editar' ? 'Editar categoria' : 'Nueva categoria'} - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>${modo == 'editar' ? 'Editar categoria' : 'Registrar categoria'}</p>
    </header>

    <main class="contenedor">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/CategoriaServlet">Categorias</a>
            <span>/</span>
            <strong>${modo == 'editar' ? 'Editar' : 'Nueva'}</strong>
        </nav>

        <section class="panel panel-formulario">
            <h2>${modo == 'editar' ? 'Editar categoria' : 'Nueva categoria'}</h2>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="formulario" action="${pageContext.request.contextPath}/CategoriaServlet" method="post">
                <input type="hidden" name="accion" value="${modo == 'editar' ? 'actualizar' : 'guardar'}">
                <c:if test="${modo == 'editar'}">
                    <input type="hidden" name="id" value="${categoria.idCategoria}">
                </c:if>

                <div class="campo">
                    <label for="nombreCategoria">Nombre de categoria</label>
                    <input id="nombreCategoria" type="text" name="nombreCategoria" value="${categoria.nombreCategoria}" maxlength="100" required>
                </div>

                <div class="campo">
                    <label for="descripcion">Descripcion</label>
                    <textarea id="descripcion" name="descripcion" maxlength="255" rows="4">${categoria.descripcion}</textarea>
                </div>

                <div class="acciones-formulario">
                    <button class="btn btn-primario" type="submit">Guardar</button>
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/CategoriaServlet">Volver</a>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
