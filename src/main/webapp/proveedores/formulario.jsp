<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${modo == 'editar' ? 'Editar proveedor' : 'Nuevo proveedor'} - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>${modo == 'editar' ? 'Editar proveedor' : 'Registrar proveedor'}</p>
    </header>

    <main class="contenedor">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/ProveedorServlet">Proveedores</a>
            <span>/</span>
            <strong>${modo == 'editar' ? 'Editar' : 'Nuevo'}</strong>
        </nav>

        <section class="panel panel-formulario">
            <h2>${modo == 'editar' ? 'Editar proveedor' : 'Nuevo proveedor'}</h2>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="formulario" action="${pageContext.request.contextPath}/ProveedorServlet" method="post">
                <input type="hidden" name="accion" value="${modo == 'editar' ? 'actualizar' : 'guardar'}">
                <c:if test="${modo == 'editar'}">
                    <input type="hidden" name="id" value="${proveedor.idProveedor}">
                </c:if>

                <div class="campo">
                    <label for="razonSocial">Razon social</label>
                    <input id="razonSocial" type="text" name="razonSocial" value="${proveedor.razonSocial}" maxlength="150" required>
                </div>

                <div class="campo">
                    <label for="ruc">RUC</label>
                    <input id="ruc" type="text" name="ruc" value="${proveedor.ruc}" maxlength="11" pattern="[0-9]{11}" required>
                </div>

                <div class="campo">
                    <label for="telefono">Telefono</label>
                    <input id="telefono" type="text" name="telefono" value="${proveedor.telefono}" maxlength="20">
                </div>

                <div class="campo">
                    <label for="direccion">Direccion</label>
                    <input id="direccion" type="text" name="direccion" value="${proveedor.direccion}" maxlength="200">
                </div>

                <div class="campo">
                    <label for="correo">Correo</label>
                    <input id="correo" type="email" name="correo" value="${proveedor.correo}" maxlength="120">
                </div>

                <div class="acciones-formulario">
                    <button class="btn btn-primario" type="submit">Guardar</button>
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ProveedorServlet">Volver</a>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
