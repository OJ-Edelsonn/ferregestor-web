<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Clientes - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Gestion de clientes</p>
    </header>

    <main class="contenedor contenedor-amplio">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <strong>Clientes</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>Clientes</h2>
                    <p>Registro a las personas y empresas que compran en la ferreteria.</p>
                </div>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/ClienteServlet?accion=nuevo">Nuevo cliente</a>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="barra-busqueda" action="${pageContext.request.contextPath}/ClienteServlet" method="get">
                <input type="text" name="busqueda" placeholder="Buscar por nombres, apellidos, DNI/RUC, telefono o correo" value="${busqueda}">
                <button class="btn btn-secundario" type="submit">Buscar</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ClienteServlet">Limpiar</a>
            </form>

            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombres</th>
                            <th>Apellidos</th>
                            <th>DNI/RUC</th>
                            <th>Telefono</th>
                            <th>Direccion</th>
                            <th>Correo</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cliente" items="${clientes}">
                            <tr>
                                <td>${cliente.idCliente}</td>
                                <td>${cliente.nombres}</td>
                                <td>${cliente.apellidos}</td>
                                <td>${cliente.dniRuc}</td>
                                <td>${cliente.telefono}</td>
                                <td>${cliente.direccion}</td>
                                <td>${cliente.correo}</td>
                                <td class="acciones">
                                    <a class="btn btn-secundario" href="${pageContext.request.contextPath}/ClienteServlet?accion=editar&id=${cliente.idCliente}">Editar</a>
                                    <a class="btn btn-peligro" href="${pageContext.request.contextPath}/ClienteServlet?accion=eliminar&id=${cliente.idCliente}" onclick="return confirm('Deseo eliminar este cliente?');">Eliminar</a>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty clientes}">
                            <tr>
                                <td colspan="8" class="sin-datos">No encontre clientes registrados.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</body>
</html>
