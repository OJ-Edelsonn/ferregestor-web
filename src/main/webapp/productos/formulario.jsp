<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${modo == 'editar' ? 'Editar producto' : 'Nuevo producto'} - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>${modo == 'editar' ? 'Editar producto' : 'Registrar producto'}</p>
    </header>

    <main class="contenedor">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/ProductoServlet">Productos</a>
            <span>/</span>
            <strong>${modo == 'editar' ? 'Editar' : 'Nuevo'}</strong>
        </nav>

        <section class="panel panel-formulario">
            <h2>${modo == 'editar' ? 'Editar producto' : 'Nuevo producto'}</h2>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="formulario" action="${pageContext.request.contextPath}/ProductoServlet" method="post">
                <input type="hidden" name="accion" value="${modo == 'editar' ? 'actualizar' : 'guardar'}">
                <c:if test="${modo == 'editar'}">
                    <input type="hidden" name="id" value="${producto.idProducto}">
                </c:if>

                <div class="campo">
                    <label for="nombreProducto">Nombre del producto</label>
                    <input id="nombreProducto" type="text" name="nombreProducto" value="${producto.nombreProducto}" maxlength="150" required>
                </div>

                <div class="campo">
                    <label for="descripcion">Descripcion</label>
                    <textarea id="descripcion" name="descripcion" maxlength="255" rows="3">${producto.descripcion}</textarea>
                </div>

                <div class="grid-dos">
                    <div class="campo">
                        <label for="precioCompra">Precio de compra</label>
                        <input id="precioCompra" type="number" name="precioCompra" value="${producto.precioCompra}" min="0" step="0.01" required>
                    </div>

                    <div class="campo">
                        <label for="precioVenta">Precio de venta</label>
                        <input id="precioVenta" type="number" name="precioVenta" value="${producto.precioVenta}" min="0" step="0.01" required>
                    </div>
                </div>

                <div class="grid-dos">
                    <div class="campo">
                        <label for="stock">Stock</label>
                        <input id="stock" type="number" name="stock" value="${producto.stock}" min="0" step="1" required>
                    </div>

                    <div class="campo">
                        <label for="stockMinimo">Stock minimo</label>
                        <input id="stockMinimo" type="number" name="stockMinimo" value="${producto.stockMinimo}" min="0" step="1" required>
                    </div>
                </div>

                <div class="campo">
                    <label for="idCategoria">Categoria</label>
                    <select id="idCategoria" name="idCategoria" required>
                        <option value="">Seleccionar categoria</option>
                        <c:forEach var="categoria" items="${categorias}">
                            <c:choose>
                                <c:when test="${categoria.idCategoria == producto.idCategoria}">
                                    <option value="${categoria.idCategoria}" selected>${categoria.nombreCategoria}</option>
                                </c:when>
                                <c:otherwise>
                                    <option value="${categoria.idCategoria}">${categoria.nombreCategoria}</option>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="idProveedor">Proveedor</label>
                    <select id="idProveedor" name="idProveedor" required>
                        <option value="">Seleccionar proveedor</option>
                        <c:forEach var="proveedor" items="${proveedores}">
                            <c:choose>
                                <c:when test="${proveedor.idProveedor == producto.idProveedor}">
                                    <option value="${proveedor.idProveedor}" selected>${proveedor.razonSocial}</option>
                                </c:when>
                                <c:otherwise>
                                    <option value="${proveedor.idProveedor}">${proveedor.razonSocial}</option>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </select>
                </div>

                <div class="acciones-formulario">
                    <button class="btn btn-primario" type="submit">Guardar</button>
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/ProductoServlet">Volver</a>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
