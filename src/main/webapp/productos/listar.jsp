<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${tituloListado} - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Gestion de inventario</p>
    </header>

    <main class="contenedor contenedor-amplio">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <strong>Productos</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>${tituloListado}</h2>
                    <p>${subtituloListado}</p>
                </div>
                <div class="acciones-formulario">
                    <a class="btn btn-secundario" href="${pageContext.request.contextPath}/ProductoServlet?accion=stockBajo">Stock bajo</a>
                    <a class="btn btn-primario" href="${pageContext.request.contextPath}/ProductoServlet?accion=nuevo">Nuevo producto</a>
                </div>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <c:if test="${not vistaStockBajo}">
                <form class="barra-busqueda" action="${pageContext.request.contextPath}/ProductoServlet" method="get">
                    <input type="text" name="busqueda" placeholder="Buscar por producto, categoria o proveedor" value="${busqueda}">
                    <button class="btn btn-secundario" type="submit">Buscar</button>
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ProductoServlet">Limpiar</a>
                </form>
            </c:if>

            <c:if test="${vistaStockBajo}">
                <div class="acciones-formulario espacio-inferior">
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ProductoServlet">Volver al listado</a>
                </div>
            </c:if>

            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Producto</th>
                            <th>Categoria</th>
                            <th>Proveedor</th>
                            <th>Compra</th>
                            <th>Venta</th>
                            <th>Stock</th>
                            <th>Minimo</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="producto" items="${productos}">
                            <tr>
                                <td>${producto.idProducto}</td>
                                <td>
                                    <strong>${producto.nombreProducto}</strong>
                                    <div class="texto-secundario">${producto.descripcion}</div>
                                </td>
                                <td>${producto.nombreCategoria}</td>
                                <td>${producto.razonSocialProveedor}</td>
                                <td>S/ ${producto.precioCompra}</td>
                                <td>S/ ${producto.precioVenta}</td>
                                <td class="numero">${producto.stock}</td>
                                <td class="numero">${producto.stockMinimo}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${producto.stock <= producto.stockMinimo}">
                                            <span class="badge-alerta">Bajo</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge-ok">Normal</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="acciones">
                                    <a class="btn btn-secundario" href="${pageContext.request.contextPath}/ProductoServlet?accion=editar&id=${producto.idProducto}">Editar</a>
                                    <a class="btn btn-peligro" href="${pageContext.request.contextPath}/ProductoServlet?accion=eliminar&id=${producto.idProducto}" onclick="return confirm('Deseo eliminar este producto?');">Eliminar</a>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty productos}">
                            <tr>
                                <td colspan="10" class="sin-datos">No encontre productos para mostrar.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</body>
</html>
