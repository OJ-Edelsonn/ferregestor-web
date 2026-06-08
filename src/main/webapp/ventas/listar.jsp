<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ventas - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Gestion de ventas</p>
    </header>

    <main class="contenedor contenedor-amplio">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <strong>Ventas</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>Ventas</h2>
                    <p>Registro y consulto las ventas realizadas en la ferreteria.</p>
                </div>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/VentaServlet?accion=nueva">Nueva venta</a>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="barra-busqueda" action="${pageContext.request.contextPath}/VentaServlet" method="get">
                <input type="text" name="busqueda" placeholder="Buscar por codigo, cliente o DNI/RUC" value="${busqueda}">
                <button class="btn btn-secundario" type="submit">Buscar</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/VentaServlet">Limpiar</a>
            </form>

            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Codigo</th>
                            <th>Fecha</th>
                            <th>Cliente</th>
                            <th>Total</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="venta" items="${ventas}">
                            <tr>
                                <td>${venta.idVenta}</td>
                                <td>${venta.fechaTexto}</td>
                                <td>${venta.nombreCliente}</td>
                                <td>S/ ${venta.total}</td>
                                <td class="acciones">
                                    <a class="btn btn-secundario" href="${pageContext.request.contextPath}/VentaServlet?accion=detalle&id=${venta.idVenta}">Detalle</a>
                                    <a class="btn btn-peligro" href="${pageContext.request.contextPath}/VentaServlet?accion=anular&id=${venta.idVenta}" onclick="return confirm('Deseo anular esta venta y restaurar el stock?');">Anular</a>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty ventas}">
                            <tr>
                                <td colspan="5" class="sin-datos">No encontre ventas registradas.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</body>
</html>
