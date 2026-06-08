<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>FerreGestor Web</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
    <header class="topbar">
        <h1>FerreGestor Web</h1>
        <p>Ferreteria J&amp;S</p>
    </header>

    <main class="contenedor">
        <section class="panel">
            <h2>Sistema de Gestion de Ventas e Inventario</h2>
            <p>Proyecto Java Web MVC con JSP, Servlets, JDBC y MySQL.</p>

            <nav class="menu-principal" aria-label="Modulos principales">
                <a href="${pageContext.request.contextPath}/ProductoServlet">Productos</a>
                <a href="${pageContext.request.contextPath}/ClienteServlet">Clientes</a>
                <a href="${pageContext.request.contextPath}/CategoriaServlet">Categorias</a>
                <a href="${pageContext.request.contextPath}/ProveedorServlet">Proveedores</a>
                <a href="${pageContext.request.contextPath}/VentaServlet">Ventas</a>
            </nav>
        </section>
    </main>
</body>
</html>
