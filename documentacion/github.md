# Publicacion en GitHub

Subire este proyecto a mi cuenta de GitHub cuando tenga una primera version estable. El primer commit local se realiza cuando ya tengo los modulos principales funcionando y probados.

## Repositorio recomendado

```text
ferregestor-web
```

## Crear repositorio en GitHub desde la web

1. Entro a `https://github.com`.
2. Inicio sesion con mi cuenta.
3. Presiono `New repository`.
4. Escribo el nombre `ferregestor-web`.
5. Dejo el repositorio como publico o privado, segun lo que me pida el curso.
6. No marco `Add a README file`, porque mi proyecto ya tiene `README.md`.
7. No agrego `.gitignore`, porque mi proyecto ya tiene uno.
8. No agrego licencia por ahora.
9. Presiono `Create repository`.

## Enlazar mi repositorio local

Cuando GitHub me muestre la URL del repositorio, usare estos comandos desde la carpeta del proyecto:

```bash
git remote add origin URL_DEL_REPOSITORIO
git push -u origin main
```

Ejemplo con HTTPS:

```bash
git remote add origin https://github.com/MI_USUARIO/ferregestor-web.git
git push -u origin main
```

## Notas

- No subire contrasenas reales.
- No subire `target/`, archivos temporales ni configuraciones privadas del IDE.
- Si trabajo desde otro computador, primero clonare el repositorio y luego configurare MySQL, Workbench y Tomcat en ese equipo.
