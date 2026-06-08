<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${modo == 'editar' ? 'Editar cliente' : 'Nuevo cliente'} - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>${modo == 'editar' ? 'Editar cliente' : 'Registrar cliente'}</p>
    </header>

    <main class="contenedor">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/ClienteServlet">Clientes</a>
            <span>/</span>
            <strong>${modo == 'editar' ? 'Editar' : 'Nuevo'}</strong>
        </nav>

        <section class="panel panel-formulario">
            <h2>${modo == 'editar' ? 'Editar cliente' : 'Nuevo cliente'}</h2>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="formulario" action="${pageContext.request.contextPath}/ClienteServlet" method="post">
                <input type="hidden" name="accion" value="${modo == 'editar' ? 'actualizar' : 'guardar'}">
                <c:if test="${modo == 'editar'}">
                    <input type="hidden" name="id" value="${cliente.idCliente}">
                </c:if>

                <div class="campo">
                    <label for="nombres">Nombres</label>
                    <input id="nombres" type="text" name="nombres" value="${cliente.nombres}" maxlength="100" required>
                </div>

                <div class="campo">
                    <label for="apellidos">Apellidos</label>
                    <input id="apellidos" type="text" name="apellidos" value="${cliente.apellidos}" maxlength="100" required>
                </div>

                <div class="campo">
                    <label for="dniRuc">DNI/RUC</label>
                    <input id="dniRuc" type="text" name="dniRuc" value="${cliente.dniRuc}" maxlength="11" pattern="([0-9]{8}|[0-9]{11})" required>
                </div>

                <div class="campo">
                    <label for="telefono">Telefono</label>
                    <input id="telefono" type="text" name="telefono" value="${cliente.telefono}" maxlength="20">
                </div>

                <div class="campo">
                    <label for="direccion">Direccion</label>
                    <input id="direccion" type="text" name="direccion" value="${cliente.direccion}" maxlength="200">
                </div>

                <div class="campo">
                    <label for="correo">Correo</label>
                    <input id="correo" type="email" name="correo" value="${cliente.correo}" maxlength="120">
                </div>

                <div class="acciones-formulario">
                    <button class="btn btn-primario" type="submit">Guardar</button>
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ClienteServlet">Volver</a>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
