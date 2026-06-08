# FerreGestor Web

Sistema Web de Gestion de Ventas e Inventario para Ferreteria J&S.

Desarrollo este proyecto academico para gestionar productos, clientes, proveedores, categorias, ventas e inventario de una ferreteria local. Mi objetivo es construir una aplicacion comprensible para exposicion, con una arquitectura ordenada y una base de datos MySQL local.

En esta primera version trabajare con Java Web clasico, JSP, Servlets, JDBC, MVC y MySQL. Tambien considero Spring Boot como una opcion viable porque ya he trabajado con ese framework; sin embargo, solo lo usaria si aporta valor real al alcance del proyecto o si el docente lo permite. Por ahora mantengo JSP, Servlets y DAO con JDBC porque encajan bien con la evaluacion de Lenguaje de Programacion 2.

## Tecnologias

- Java 11 o superior
- JSP y Servlets
- JDBC
- MySQL ejecutandose desde XAMPP
- MySQL Workbench como herramienta de administracion
- Apache Tomcat 8.5 de XAMPP
- Maven
- HTML, CSS y Bootstrap
- Git y GitHub

## IDE oficial

Usare NetBeans como IDE principal porque mi docente solicito trabajar este tipo de proyecto Java Web desde ese entorno. Mantengo compatibilidad con Spring Tools Suite / Eclipse porque ya lo configure y funciona, pero a partir de esta version continuare el desarrollo diario en NetBeans.

Importare este proyecto en NetBeans como proyecto Maven Java Web y lo ejecutare en Apache Tomcat 8.5 de XAMPP.

Tambien considero Spring Boot como una opcion viable porque ya he trabajado con ese framework. Si mas adelante decido migrarlo a Spring Boot, lo hare de forma consciente y documentada, no por defecto.

No usare Visual Studio Code para desarrollar este proyecto.

## Servidores

Usare XAMPP para iniciar MySQL y tambien aprovechare el Tomcat 8.5 que trae XAMPP para ejecutar el proyecto Java Web.

El Apache de XAMPP puede estar iniciado si lo necesito para otros casos, pero para JSP y Servlets usare Tomcat. No debo iniciar Tomcat desde dos lugares al mismo tiempo.

## Configuracion obligatoria de base de datos

- Servidor: `localhost`
- Puerto: `3306`, salvo que XAMPP tenga otro puerto configurado
- Usuario de base de datos: `root`
- Contrasena: vacia por defecto
- Base de datos: `bd_ferreteria`
- Driver JDBC: `com.mysql.cj.jdbc.Driver`
- URL JDBC:

```java
String url = "jdbc:mysql://localhost:3306/bd_ferreteria?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true";
String usuario = "root";
String clave = "";
```

Uso Maven, por eso incluyo el conector MySQL en `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.4.0</version>
</dependency>
```

Si en algun momento convierto el proyecto a web dinamico sin Maven, colocare el archivo `.jar` de MySQL Connector/J en `WEB-INF/lib` o lo agregare a las librerias del servidor Tomcat desde el IDE.

## Estructura propuesta

```text
src/main/java
  modelo/
  dao/
    Conexion.java
  controlador/

src/main/webapp
  index.jsp
  WEB-INF/
    web.xml
  productos/
  clientes/
  categorias/
  proveedores/
  ventas/
  css/
  includes/

documentacion/
  guia_instalacion.md
  netbeans.md
  github.md

bd_ferreteria.sql
pom.xml
```

## Modulos que desarrollare

- Categorias: CRUD implementado con listado, busqueda, registro, edicion y eliminacion.
- Proveedores: CRUD implementado con listado, busqueda, registro, edicion y eliminacion.
- Clientes: CRUD implementado con listado, busqueda, registro, edicion y eliminacion.
- Productos: CRUD implementado con categorias, proveedores, busqueda y consulta de stock bajo.
- Ventas: registro maestro-detalle, listado, detalle, anulacion con restauracion de stock y descuento automatico.
- Consultas: productos con bajo stock y listado de ventas.

## Tablas de la base de datos

- `categoria`
- `proveedor`
- `producto`
- `cliente`
- `venta`
- `detalle_venta`

Mantengo el script principal en `bd_ferreteria.sql`.

## Flujo MVC de una operacion CRUD

1. Abro una pagina JSP, por ejemplo `productos/listar.jsp`.
2. La JSP envia una peticion al Servlet, por ejemplo `ProductoServlet`.
3. El Servlet identifica la accion: listar, guardar, editar, actualizar, eliminar o buscar.
4. El Servlet usa el DAO correspondiente, por ejemplo `ProductoDAO`.
5. El DAO obtiene conexion con `dao.Conexion` y ejecuta SQL con JDBC.
6. El Servlet guarda resultados o mensajes en el request/session.
7. El Servlet redirige o reenvia a una JSP para mostrar la respuesta.

## Flujo de registro de venta y descuento de stock

1. Selecciono un cliente.
2. Agrego uno o mas productos con su cantidad.
3. Valido que la cantidad no supere el stock disponible.
4. Calculo el subtotal por producto y el total de la venta.
5. Registro la venta y sus detalles desde `VentaDAO` usando una transaccion.
6. Descuento el stock de cada producto dentro de la misma transaccion.
7. Si ocurre un error, revierto la transaccion.

## Instalacion rapida

1. Abro XAMPP.
2. Inicio Apache.
3. Inicio MySQL.
4. Abro MySQL Workbench.
5. Me conecto a `localhost:3306` con usuario de base de datos `root`.
6. Ejecuto el script `bd_ferreteria.sql`.
7. Verifico que la base de datos `bd_ferreteria` y sus tablas se hayan creado.
8. Abro el proyecto en NetBeans.
9. Configuro Apache Tomcat 8.5 de XAMPP en NetBeans.
10. Ejecuto el proyecto en Apache Tomcat.
11. Pruebo el sistema desde el navegador.

## GitHub

Subire este proyecto a mi cuenta de GitHub cuando tenga una primera version suficientemente ordenada.

Repositorio sugerido: `ferregestor-web`.

Estado actual: el repositorio local ya existe. El primer commit local se realiza cuando los modulos principales estan probados.

Comandos para publicar cuando el codigo inicial este listo:

```bash
git add .
git commit -m "Inicializa proyecto FerreGestor Web"
git branch -M main
git remote add origin URL_DEL_REPOSITORIO
git push -u origin main
```

## Capturas

Agregare aqui las capturas cuando implemente las pantallas:

- Pantalla principal.
- Listado de productos.
- Formulario de producto.
- Registro de venta.
- Listado de ventas.
