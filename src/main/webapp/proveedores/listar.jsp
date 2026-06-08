<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Proveedores - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Gestion de proveedores</p>
    </header>

    <main class="contenedor contenedor-amplio">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <strong>Proveedores</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>Proveedores</h2>
                    <p>Registro a las empresas que abastecen productos para la ferreteria.</p>
                </div>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/ProveedorServlet?accion=nuevo">Nuevo proveedor</a>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="barra-busqueda" action="${pageContext.request.contextPath}/ProveedorServlet" method="get">
                <input type="text" name="busqueda" placeholder="Buscar por razon social, RUC, telefono o correo" value="${busqueda}">
                <button class="btn btn-secundario" type="submit">Buscar</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ProveedorServlet">Limpiar</a>
            </form>

            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Razon social</th>
                            <th>RUC</th>
                            <th>Telefono</th>
                            <th>Direccion</th>
                            <th>Correo</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="proveedor" items="${proveedores}">
                            <tr>
                                <td>${proveedor.idProveedor}</td>
                                <td>${proveedor.razonSocial}</td>
                                <td>${proveedor.ruc}</td>
                                <td>${proveedor.telefono}</td>
                                <td>${proveedor.direccion}</td>
                                <td>${proveedor.correo}</td>
                                <td class="acciones">
                                    <a class="btn btn-secundario" href="${pageContext.request.contextPath}/ProveedorServlet?accion=editar&id=${proveedor.idProveedor}">Editar</a>
                                    <a class="btn btn-peligro" href="${pageContext.request.contextPath}/ProveedorServlet?accion=eliminar&id=${proveedor.idProveedor}" onclick="return confirm('Deseo eliminar este proveedor?');">Eliminar</a>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty proveedores}">
                            <tr>
                                <td colspan="7" class="sin-datos">No encontre proveedores registrados.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</body>
</html>
