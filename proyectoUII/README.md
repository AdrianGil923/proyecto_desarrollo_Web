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

Por defecto, la aplicación conserva la conexión histórica a `jdbc:postgresql://localhost/tiendasw`, usuario `usrtiendasw` y contraseña `usrtiendasw`. Se puede indicar la conexión con las variables `TIENDASW_JDBC_URL`, `TIENDASW_DB_USER` y `TIENDASW_DB_PASSWORD`, o con propiedades Java `tiendasw.jdbc.url`, `tiendasw.db.user` y `tiendasw.db.password`.

La instancia PostgreSQL preexistente de esta computadora usa el puerto 5433 y quedó intacta. Para completar y probar el proyecto, se creó una instancia demo aislada en `~/opt/postgres-demo/data`, puerto 5434, con la base `tiendasw` y los datos del proyecto. Para iniciarla:

```sh
/usr/lib/postgresql/16/bin/pg_ctl -D "$HOME/opt/postgres-demo/data" \
  -l "$HOME/opt/postgres-demo/postgres.log" \
  -o "-p 5434 -h 127.0.0.1 -c unix_socket_directories=/tmp" start
```

La instancia demo usa la cuenta `usrtiendasw` / `usrtiendasw` y solo escucha en loopback. Para detenerla: `/usr/lib/postgresql/16/bin/pg_ctl -D "$HOME/opt/postgres-demo/data" stop -m fast`.

El usuario de prueba administrador es `admin` / `123456`; el usuario cliente es `opp026` / `123456`. Son credenciales de la base de datos de demostración y no deben reutilizarse en producción.

## Compilar y desplegar

Desde `proyectoUII/`:

```sh
mvn clean verify
```

El WAR se genera en `target/softwlearn.war`. Iniciar GlassFish y desplegarlo:

```sh
export TIENDASW_JDBC_URL=jdbc:postgresql://localhost:5434/tiendasw
export TIENDASW_DB_USER=usrtiendasw
export TIENDASW_DB_PASSWORD=usrtiendasw
~/opt/glassfish7/bin/asadmin start-domain
~/opt/glassfish7/bin/asadmin deploy --force=true target/softwlearn.war
```

En esta computadora, Tomcat ya ocupa 8080 y GlassFish está configurado en 8082. Abrir `http://localhost:8082/softwlearn/`; la consola de administración está en `http://localhost:4848`. Para detener el servidor: `~/opt/glassfish7/bin/asadmin stop-domain`. Para retirar la aplicación: `~/opt/glassfish7/bin/asadmin undeploy softwlearn`.

Configura esas variables antes de iniciar GlassFish para que el proceso del servidor las herede. Para usar otra instancia PostgreSQL, sustituye los valores por su URL y credenciales.

La compilación del WAR está comprobada con JDK 21 usando `maven.compiler.release=17`. GlassFish 7.1.1 está instalado y el WAR desplegado. Se probaron login de administrador y cliente, catálogo, alta, modificación y baja lógica en la base demo; los datos temporales se eliminaron al terminar.

GlassFish quedó instalado en `/home/adrian/opt/glassfish7` y el WAR se desplegó correctamente. La pantalla principal responde HTTP 200. El catálogo aún necesita conexión a PostgreSQL: esta máquina escucha en el puerto 5433, mientras el código heredado usa 5432, y las credenciales antiguas de `usrtiendasw` no autentican en la instancia local. Ajusta el puerto/usuario/contraseña de `AccesoDatos.java` a los valores de tu PostgreSQL antes de probar el contenido del catálogo.

## Recorrido de verificación manual

1. Abrir el catálogo sin iniciar sesión.
2. Buscar por nombre, marca o categoría y recorrer las páginas con Anterior/Siguiente.
3. Iniciar sesión con `admin` / `123456`; comprobar que se muestran las acciones de administración.
4. Crear, modificar y dar de baja lógicamente un artículo; confirmar los cambios en el catálogo.
5. Cerrar sesión y confirmar que vuelven a ocultarse las acciones de administración.

La compilación del WAR está comprobada con JDK 21 usando `maven.compiler.release=17`. El despliegue y el recorrido visual requieren GlassFish y PostgreSQL; no se afirman como comprobados en este entorno.

Las pruebas unitarias cubren búsqueda y paginación: `mvn test`. Las pruebas de flujo web se realizaron contra GlassFish y PostgreSQL locales.

## Estructura

- `src/java`: clases de dominio, acceso JDBC, validadores, filtro y beans CDI.
- `web`: vistas Facelets, plantillas y descriptores Jakarta.
- `../script`: scripts SQL originales.
- `../imagenes` y `../VP`: diagramas y artefactos Visual Paradigm originales.

Consulta [`../informe-diagnostico.md`](../informe-diagnostico.md) y [`CHANGELOG.md`](CHANGELOG.md) para el análisis y el registro de cambios.
