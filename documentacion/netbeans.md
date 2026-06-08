# Uso del proyecto en NetBeans

Uso NetBeans como IDE principal para continuar el desarrollo de FerreGestor Web.

## Ruta del proyecto

```text
C:\Users\EDELSON ORIHUELA\OneDrive\Documentos\LP2 - EC2 - FINAL
```

## Ruta de NetBeans

```text
C:\netbeans-29\netbeans\bin\netbeans64.exe
```

## Ruta de Tomcat de XAMPP

```text
C:\xampp\tomcat
```

## Pasos para abrir el proyecto

1. Abro NetBeans.
2. Entro a `File > Open Project`.
3. Selecciono la carpeta del proyecto.
4. Espero a que NetBeans cargue las dependencias Maven.
5. Confirmo que el proyecto aparezca como aplicacion web Maven.

## Si NetBeans se cierra al iniciar

Mi perfil normal de NetBeans puede tener configuraciones antiguas. Para este proyecto puedo abrir NetBeans con JDK 17 y un perfil limpio separado:

```powershell
Start-Process -FilePath "C:\netbeans-29\netbeans\bin\netbeans64.exe" -ArgumentList '--jdkhome "C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot" --userdir "C:\Users\EDELSON ORIHUELA\AppData\Roaming\NetBeans\ferregestor-29" --cachedir "C:\Users\EDELSON ORIHUELA\AppData\Local\NetBeans\Cache\ferregestor-29" --open "C:\Users\EDELSON ORIHUELA\OneDrive\Documentos\LP2 - EC2 - FINAL"'
```

Ese perfil limpio no borra ni modifica mi configuracion anterior de NetBeans.

## Pasos para configurar Tomcat

1. Entro a `Tools > Servers`.
2. Selecciono `Add Server`.
3. Elijo `Apache Tomcat or TomEE`.
4. Uso como carpeta de instalacion `C:\xampp\tomcat`.
5. Finalizo la configuracion.

## Pasos para ejecutar

1. Inicio MySQL desde XAMPP.
2. No inicio Tomcat desde XAMPP si lo voy a iniciar desde NetBeans.
3. En NetBeans hago clic derecho sobre el proyecto.
4. Selecciono `Run`.
5. Verifico la aplicacion en:

```text
http://localhost:8080/ferregestor-web/
```

## Evitar seleccionar Tomcat cada vez

Si NetBeans me muestra la ventana `Select deployment server`, selecciono:

```text
Apache Tomcat or TomEE
```

Luego marco:

```text
Remember Permanently
```

Despues presiono `OK`. NetBeans recordara ese servidor para este proyecto dentro de mi perfil local del IDE.

Tambien puedo revisar esta configuracion desde:

```text
clic derecho al proyecto > Properties > Run > Server
```

Ahí debo seleccionar `Apache Tomcat or TomEE` y guardar los cambios.

Esta seleccion se guarda en la configuracion local de NetBeans, no en el codigo fuente portable, porque cada computadora puede tener Tomcat instalado en una ruta distinta.

## Abrir el proyecto en otro computador

Para continuar en otro equipo sigo estos pasos:

1. Instalo JDK 17 o superior.
2. Instalo NetBeans.
3. Instalo XAMPP.
4. Inicio MySQL desde XAMPP.
5. Abro MySQL Workbench.
6. Ejecuto `bd_ferreteria.sql`.
7. Abro el proyecto en NetBeans con `File > Open Project`.
8. Configuro Tomcat en `Tools > Servers`.
9. Selecciono el servidor en `Project Properties > Run`.
10. Ejecuto el proyecto y pruebo `http://localhost:8080/ferregestor-web/`.

Si clono el proyecto desde GitHub, primero ejecuto:

```bash
git clone URL_DEL_REPOSITORIO
```

Luego abro la carpeta clonada en NetBeans.

## Nota

Mantengo los archivos de Spring Tools / Eclipse porque el proyecto ya funcionaba ahi, pero mi desarrollo principal continuara desde NetBeans.
