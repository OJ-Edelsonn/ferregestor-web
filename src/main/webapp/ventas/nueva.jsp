<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nueva venta - FerreGestor Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Registrar venta</p>
    </header>

    <main class="contenedor contenedor-amplio">
        <nav class="nav-simple">
            <a href="${pageContext.request.contextPath}/index.jsp">Inicio</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/VentaServlet">Ventas</a>
            <span>/</span>
            <strong>Nueva</strong>
        </nav>

        <section class="panel">
            <div class="encabezado-modulo">
                <div>
                    <h2>Nueva venta</h2>
                    <p>Selecciono un cliente, agrego productos y el sistema descuenta stock al guardar.</p>
                </div>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/VentaServlet">Volver</a>
            </div>

            <c:if test="${not empty mensaje}">
                <div class="mensaje ${tipoMensaje}">
                    ${mensaje}
                </div>
            </c:if>

            <form class="formulario" action="${pageContext.request.contextPath}/VentaServlet" method="post" id="formVenta">
                <div class="campo">
                    <label for="idCliente">Cliente</label>
                    <select id="idCliente" name="idCliente" required>
                        <option value="">Seleccionar cliente</option>
                        <c:forEach var="cliente" items="${clientes}">
                            <option value="${cliente.idCliente}">${cliente.nombres} ${cliente.apellidos} - ${cliente.dniRuc}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="tabla-contenedor">
                    <table class="tabla" id="tablaDetalle">
                        <thead>
                            <tr>
                                <th>Producto</th>
                                <th>Precio</th>
                                <th>Stock</th>
                                <th>Cantidad</th>
                                <th>Subtotal</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody id="detalleBody"></tbody>
                        <tfoot>
                            <tr>
                                <th colspan="4" class="total-label">Total</th>
                                <th id="totalVenta">S/ 0.00</th>
                                <th></th>
                            </tr>
                        </tfoot>
                    </table>
                </div>

                <div class="acciones-formulario">
                    <button class="btn btn-secundario" type="button" id="btnAgregarFila">Agregar producto</button>
                    <button class="btn btn-primario" type="submit">Guardar venta</button>
                </div>
            </form>
        </section>
    </main>

    <template id="filaTemplate">
        <tr>
            <td>
                <select name="idProducto" class="producto-select">
                    <option value="">Seleccionar producto</option>
                    <c:forEach var="producto" items="${productos}">
                        <option value="${producto.idProducto}" data-precio="${producto.precioVenta}" data-stock="${producto.stock}">
                            ${producto.nombreProducto} - S/ ${producto.precioVenta}
                        </option>
                    </c:forEach>
                </select>
            </td>
            <td class="precio-celda">S/ 0.00</td>
            <td class="stock-celda numero">0</td>
            <td>
                <input type="number" name="cantidad" class="cantidad-input" min="1" step="1" value="">
            </td>
            <td class="subtotal-celda">S/ 0.00</td>
            <td>
                <button class="btn btn-peligro btn-quitar" type="button">Quitar</button>
            </td>
        </tr>
    </template>

    <script>
        const cuerpo = document.getElementById('detalleBody');
        const plantilla = document.getElementById('filaTemplate');
        const totalVenta = document.getElementById('totalVenta');
        const btnAgregarFila = document.getElementById('btnAgregarFila');

        function formatoSoles(valor) {
            return 'S/ ' + Number(valor || 0).toFixed(2);
        }

        function agregarFila() {
            const fila = plantilla.content.firstElementChild.cloneNode(true);
            cuerpo.appendChild(fila);
            enlazarFila(fila);
            calcularTotal();
        }

        function enlazarFila(fila) {
            const select = fila.querySelector('.producto-select');
            const cantidad = fila.querySelector('.cantidad-input');
            const quitar = fila.querySelector('.btn-quitar');

            select.addEventListener('change', () => actualizarFila(fila));
            cantidad.addEventListener('input', () => actualizarFila(fila));
            quitar.addEventListener('click', () => {
                fila.remove();
                calcularTotal();
            });
        }

        function actualizarFila(fila) {
            const select = fila.querySelector('.producto-select');
            const opcion = select.options[select.selectedIndex];
            const precio = Number(opcion.dataset.precio || 0);
            const stock = Number(opcion.dataset.stock || 0);
            const cantidadInput = fila.querySelector('.cantidad-input');
            const cantidad = Number(cantidadInput.value || 0);

            fila.querySelector('.precio-celda').textContent = formatoSoles(precio);
            fila.querySelector('.stock-celda').textContent = stock;
            fila.querySelector('.subtotal-celda').textContent = formatoSoles(precio * cantidad);

            if (cantidad > stock && stock > 0) {
                cantidadInput.setCustomValidity('La cantidad supera el stock disponible.');
            } else {
                cantidadInput.setCustomValidity('');
            }

            calcularTotal();
        }

        function calcularTotal() {
            let total = 0;
            cuerpo.querySelectorAll('tr').forEach((fila) => {
                const select = fila.querySelector('.producto-select');
                const opcion = select.options[select.selectedIndex];
                const precio = Number(opcion.dataset.precio || 0);
                const cantidad = Number(fila.querySelector('.cantidad-input').value || 0);
                total += precio * cantidad;
            });
            totalVenta.textContent = formatoSoles(total);
        }

        btnAgregarFila.addEventListener('click', agregarFila);
        agregarFila();
    </script>
</body>
</html>
