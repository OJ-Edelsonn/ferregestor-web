# Guia de instalacion

En esta guia registro los pasos que sigo para preparar la base de datos MySQL local y ejecutar mi proyecto Java Web en Apache Tomcat.

## Requisitos

- Tengo XAMPP instalado.
- Tengo MySQL Workbench instalado.
- Tengo JDK 11 o superior.
- Tengo Apache Tomcat 8.5 incluido en XAMPP.
- Tengo Maven o usare el Maven integrado de NetBeans.
- Uso NetBeans como IDE oficial para este proyecto.
- Mantengo Spring Tools Suite / Eclipse solo como entorno compatible porque ya lo configure antes.

No usare Visual Studio Code para este proyecto. Spring Boot queda como una opcion viable porque ya he desarrollado con ese framework, pero no lo usare automaticamente. En esta primera version trabajare con JSP, Servlets, JDBC y MVC clasico; si Spring Boot resulta necesario o conveniente, evaluare la migracion despues.

## Aclaracion sobre NetBeans, Spring Tools Suite y Spring Boot

NetBeans sera mi IDE principal porque mi docente pidio trabajar este tipo de proyecto desde ese entorno.

Spring Tools Suite / Eclipse tambien puede abrir el proyecto porque la estructura es Maven, pero no sera mi IDE principal para continuar el desarrollo.

Spring Boot es un framework para crear aplicaciones Java con Spring. STS/Eclipse puede crear proyectos Spring Boot, pero usar STS/Eclipse no significa que mi proyecto sea Spring Boot.

Para esta version trabajo como proyecto Maven Java Web clasico con JSP, Servlets, JDBC y Apache Tomcat.

## Aclaracion sobre Apache de XAMPP y Tomcat

Uso XAMPP para iniciar MySQL y tambien puedo usar el Tomcat 8.5 que trae XAMPP para ejecutar el proyecto Java Web.

El Apache de XAMPP sirve principalmente para aplicaciones PHP o archivos web estaticos, pero no ejecuta JSP ni Servlets por si solo. Para JSP y Servlets usare Tomcat. No debo iniciar Tomcat desde XAMPP y desde NetBeans al mismo tiempo.

## Base de datos obligatoria

Uso solamente MySQL con el servicio iniciado desde XAMPP y administrado desde MySQL Workbench.

- Servidor: `localhost`
- Puerto: `3306`
- Usuario de base de datos: `root`
- Contrasena: vacia por defecto
- Base de datos: `bd_ferreteria`
- Driver JDBC: `com.mysql.cj.jdbc.Driver`

No usare H2, SQLite, PostgreSQL, SQL Server ni otra base de datos.

## Pasos de instalacion

1. Abro XAMPP.
2. Inicio Apache desde el panel de control de XAMPP.
3. Inicio MySQL desde el panel de control de XAMPP.
4. Abro MySQL Workbench.
5. Creo o abro una conexion a `localhost:3306` con usuario de base de datos `root` y contrasena vacia, salvo que mi entorno tenga otra contrasena configurada.
6. Abro el archivo `bd_ferreteria.sql`.
7. Ejecuto todo el script SQL.
8. Verifico que exista la base de datos `bd_ferreteria`.
9. Verifico que se hayan creado las tablas `categoria`, `proveedor`, `producto`, `cliente`, `venta` y `detalle_venta`.
10. Abro el proyecto Java Web en NetBeans.
11. Confirmo que `pom.xml` tenga la dependencia `mysql-connector-j`.
12. Reviso la clase `dao.Conexion` y confirmo que tenga la URL JDBC correcta.
13. Configuro Apache Tomcat 8.5 de XAMPP en NetBeans.
14. Ejecuto el proyecto en Apache Tomcat.
15. Abro el navegador y pruebo el sistema desde la URL que muestre Tomcat.

## Configuracion en NetBeans

1. Abro NetBeans desde `C:\netbeans-29\netbeans\bin\netbeans64.exe`.
2. Entro a `File > Open Project`.
3. Selecciono la carpeta `C:\Users\EDELSON ORIHUELA\OneDrive\Documentos\LP2 - EC2 - FINAL`.
4. Confirmo que NetBeans reconozca el proyecto como Maven Web Application.
5. Entro a `Tools > Servers`.
6. Agrego Apache Tomcat usando la carpeta `C:\xampp\tomcat`.
7. Verifico que MySQL este iniciado desde XAMPP.
8. Ejecuto el proyecto con `Run Project`.
9. Abro `http://localhost:8080/ferregestor-web/`.

Si NetBeans me pide seleccionar servidor al ejecutar, elijo `Apache Tomcat or TomEE`, marco `Remember Permanently` y presiono `OK`. Esa configuracion queda guardada en mi NetBeans local.

Si mi perfil normal de NetBeans se cierra al iniciar, puedo abrir un perfil limpio para este proyecto usando JDK 17:

```powershell
Start-Process -FilePath "C:\netbeans-29\netbeans\bin\netbeans64.exe" -ArgumentList '--jdkhome "C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot" --userdir "C:\Users\EDELSON ORIHUELA\AppData\Roaming\NetBeans\ferregestor-29" --cachedir "C:\Users\EDELSON ORIHUELA\AppData\Local\NetBeans\Cache\ferregestor-29" --open "C:\Users\EDELSON ORIHUELA\OneDrive\Documentos\LP2 - EC2 - FINAL"'
```

## Conexion JDBC esperada

```java
String url = "jdbc:mysql://localhost:3306/bd_ferreteria?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true";
String usuario = "root";
String clave = "";
```

Mantengo esta carga del driver en `dao.Conexion`:

```java
Class.forName("com.mysql.cj.jdbc.Driver");
```

## Si XAMPP usa otro puerto

Si MySQL en XAMPP no usa el puerto `3306`, cambio el puerto en dos lugares:

1. En la conexion de MySQL Workbench.
2. En la URL JDBC de `src/main/java/dao/Conexion.java`.

Ejemplo si XAMPP usa el puerto `3307`:

```java
String url = "jdbc:mysql://localhost:3307/bd_ferreteria?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true";
```

## Verificacion en MySQL Workbench

Despues de ejecutar el script, uso estas consultas:

```sql
SHOW DATABASES;
USE bd_ferreteria;
SHOW TABLES;
SELECT * FROM producto;
SELECT * FROM cliente;
SELECT * FROM venta;
```

## Notas para el desarrollo

- Implementare el descuento de stock en Java dentro de `VentaDAO`, usando una transaccion JDBC.
- La base de datos contiene datos de prueba para que pueda listar productos, clientes y ventas desde el inicio.
- No subire contrasenas reales al repositorio.
- Si no uso Maven, colocare el `.jar` de MySQL Connector/J dentro de `WEB-INF/lib` o lo agregare como libreria del servidor Tomcat.
