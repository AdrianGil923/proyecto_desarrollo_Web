# SOFT W-LEARN migrado

Aplicación web JSF del Proyecto 2 (2012), migrada a Jakarta EE 10 para compilar con Java 17 y desplegar en Eclipse GlassFish 7. Incluye búsqueda y paginación del catálogo (5 artículos por página).

## Requisitos

- JDK 17
- Apache Maven 3.8+
- PostgreSQL compatible con el esquema histórico
- Eclipse GlassFish 7.1.1. Es la versión 7 más reciente probada con Java 17. GlassFish 8 requiere Java 21 o superior; por eso no es compatible con el requisito `release 17` de esta actividad.

GlassFish 7.1.1 y sus requisitos están en [glassfish.org/download](https://glassfish.org/download). GlassFish 8 requiere Java 21 o superior.

## Base de datos local

Crear la base `tiendasw` y ejecutar los scripts que acompañan el proyecto desde la carpeta raíz del paquete:

```sh
createdb -U postgres tiendasw
psql -U postgres -d tiendasw -f script/creacion.sql
psql -U postgres -d tiendasw -f script/llenado.sql
```

La aplicación conserva la conexión histórica a `jdbc:postgresql://localhost/tiendasw`, usuario `usrtiendasw` y contraseña `usrtiendasw`. El usuario de prueba administrador es `admin` / `123456`; el usuario cliente es `opp026` / `123456`. Son credenciales de la base de datos de demostración y no deben reutilizarse en producción.

## Compilar y desplegar

Desde `proyectoUII/`:

```sh
mvn clean verify
```

El WAR se genera en `target/softwlearn.war`. Iniciar GlassFish y desplegarlo:

```sh
~/opt/glassfish7/bin/asadmin start-domain
~/opt/glassfish7/bin/asadmin deploy --force=true target/softwlearn.war
```

En esta computadora, Tomcat ya ocupa 8080 y GlassFish está configurado en 8082. Abrir `http://localhost:8082/softwlearn/`; la consola de administración está en `http://localhost:4848`. Para detener el servidor: `~/opt/glassfish7/bin/asadmin stop-domain`. Para retirar la aplicación: `~/opt/glassfish7/bin/asadmin undeploy softwlearn`.

GlassFish quedó instalado en `/home/adrian/opt/glassfish7` y el WAR se desplegó correctamente. La pantalla principal responde HTTP 200. El catálogo aún necesita conexión a PostgreSQL: esta máquina escucha en el puerto 5433, mientras el código heredado usa 5432, y las credenciales antiguas de `usrtiendasw` no autentican en la instancia local. Ajusta el puerto/usuario/contraseña de `AccesoDatos.java` a los valores de tu PostgreSQL antes de probar el contenido del catálogo.

## Recorrido de verificación manual

1. Abrir el catálogo sin iniciar sesión.
2. Buscar por nombre, marca o categoría y recorrer las páginas con Anterior/Siguiente.
3. Iniciar sesión con `admin` / `123456`; comprobar que se muestran las acciones de administración.
4. Crear, modificar y dar de baja lógicamente un artículo; confirmar los cambios en el catálogo.
5. Cerrar sesión y confirmar que vuelven a ocultarse las acciones de administración.

La compilación del WAR está comprobada con JDK 21 usando `maven.compiler.release=17`. El despliegue y el recorrido visual requieren GlassFish y PostgreSQL; no se afirman como comprobados en este entorno.

Las pruebas unitarias locales cubren la búsqueda y paginación: `mvn test`. Las pruebas de integración que requieren PostgreSQL y GlassFish quedan pendientes del entorno de despliegue.

## Estructura

- `src/java`: clases de dominio, acceso JDBC, validadores, filtro y beans CDI.
- `web`: vistas Facelets, plantillas y descriptores Jakarta.
- `../script`: scripts SQL originales.
- `../imagenes` y `../VP`: diagramas y artefactos Visual Paradigm originales.

Consulta [`../informe-diagnostico.md`](../informe-diagnostico.md) y [`CHANGELOG.md`](CHANGELOG.md) para el análisis y el registro de cambios.
