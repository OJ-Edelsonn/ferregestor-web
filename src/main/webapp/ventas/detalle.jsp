<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Detalle de venta - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Detalle de venta</p>
    </header>

    <main class="contenedor contenedor-amplio">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/VentaServlet">Ventas</a>
            <span>/</span>
            <strong>Detalle</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>Venta ${venta.idVenta}</h2>
                    <p>${venta.fechaTexto} - ${venta.nombreCliente}</p>
                </div>
                <div class="acciones-formulario">
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/VentaServlet">Volver</a>
                    <a class="btn btn-peligro" href="${pageContext.request.contextPath}/VentaServlet?accion=anular&id=${venta.idVenta}" onclick="return confirm('Deseo anular esta venta y restaurar el stock?');">Anular venta</a>
                </div>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Producto</th>
                            <th>Cantidad</th>
                            <th>Precio unitario</th>
                            <th>Subtotal</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="detalle" items="${venta.detalles}">
                            <tr>
                                <td>${detalle.nombreProducto}</td>
                                <td class="numero">${detalle.cantidad}</td>
                                <td>S/ ${detalle.precioUnitario}</td>
                                <td>S/ ${detalle.subtotal}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr>
                            <th colspan="3" class="total-label">Total</th>
                            <th>S/ ${venta.total}</th>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </section>
    </main>
</body>
</html>
