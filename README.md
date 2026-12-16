# SOFT W-LEARN · Jakarta EE

Aplicación de catálogo de software iniciada en 2012 con JSF. Esta actualización migra el proyecto a Java 17 y Jakarta EE 10, sustituye Managed Beans por CDI e incorpora búsqueda y paginación en el catálogo.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 o superior; compilación con `release 17` |
| Maven | 3.8 o superior |
| Eclipse GlassFish | 7.1.1 para Jakarta EE 10 y Java 17 |
| PostgreSQL | 16 probado; requiere compatibilidad con el esquema SQL incluido |
| Git | Para clonar y consultar el historial |

GlassFish 7.1.1 fue probado con Java 17. GlassFish 8 requiere Java 21 o superior, por lo que no cumple el requisito de ejecución con Java 17. Consulta las [descargas oficiales de GlassFish](https://glassfish.org/download).

## 1. Base de datos

Los scripts están en `script/`. `llenado.sql` está codificado en LATIN1; carga los datos indicando esa codificación al cliente:

```sh
createdb -U postgres -T template0 -E LATIN1 --locale=C tiendasw
psql -U postgres -d tiendasw -v ON_ERROR_STOP=1 -f script/creacion.sql
PGCLIENTENCODING=LATIN1 psql -U postgres -d tiendasw -v ON_ERROR_STOP=1 -f script/llenado.sql
```

La aplicación usa por defecto `jdbc:postgresql://localhost/tiendasw`, usuario `usrtiendasw` y contraseña `usrtiendasw`. Se pueden configurar la URL, el usuario y la contraseña con `TIENDASW_JDBC_URL`, `TIENDASW_DB_USER` y `TIENDASW_DB_PASSWORD`, o con las propiedades Java `tiendasw.jdbc.url`, `tiendasw.db.user` y `tiendasw.db.password`.

Las credenciales de prueba son `admin / 123456` y `opp026 / 123456`. Son solo para la base de demostración.

### Base de demostración de esta computadora

Para probar el proyecto sin modificar la instancia PostgreSQL preexistente, se creó una base aislada en `~/opt/postgres-demo/data`, puerto 5434. Iníciala con:

```sh
/usr/lib/postgresql/16/bin/pg_ctl -D "$HOME/opt/postgres-demo/data" \
  -l "$HOME/opt/postgres-demo/postgres.log" \
  -o "-p 5434 -h 127.0.0.1 -c unix_socket_directories=/tmp" start
```

La instancia demo escucha solo en loopback. Para detenerla: `/usr/lib/postgresql/16/bin/pg_ctl -D "$HOME/opt/postgres-demo/data" stop -m fast`.

## 2. Compilar y probar

Desde la raíz del repositorio:

```sh
cd proyectoUII
mvn clean verify
```

Maven compila con `release 17`, ejecuta las pruebas unitarias de búsqueda y paginación, y genera `target/softwlearn.war`. Se incluyen dos pruebas HTTP de integración para comprobar la página inicial y el catálogo de una aplicación desplegada. Sin URL configurada, esas dos pruebas quedan omitidas para permitir compilar sin GlassFish.

Con GlassFish y PostgreSQL activos y la aplicación desplegada, ejecuta desde `proyectoUII/`:

```sh
mvn verify -Dintegration.baseUrl=http://localhost:8082/softwlearn
```

La prueba consulta la instancia indicada y no modifica datos. Si usas otro host o puerto, cambia el valor de `integration.baseUrl`.

## 3. Desplegar en GlassFish

Desde la raíz del repositorio, inicia PostgreSQL demo si todavía no está activo. Configura la conexión antes de iniciar GlassFish para que el servidor herede estas variables:

```sh
/usr/lib/postgresql/16/bin/pg_ctl -D "$HOME/opt/postgres-demo/data" \
  -l "$HOME/opt/postgres-demo/postgres.log" \
  -o "-p 5434 -h 127.0.0.1 -c unix_socket_directories=/tmp" start
export TIENDASW_JDBC_URL=jdbc:postgresql://localhost:5434/tiendasw
export TIENDASW_DB_USER=usrtiendasw
export TIENDASW_DB_PASSWORD=usrtiendasw
~/opt/glassfish7/bin/asadmin start-domain
~/opt/glassfish7/bin/asadmin deploy --force=true proyectoUII/target/softwlearn.war
```

Si PostgreSQL ya responde en el puerto 5434, omite `pg_ctl ... start`. Si `start-domain` informa que el puerto 4848 ya está ocupado, el dominio ya está iniciado; omite ese comando. En ese caso, si acabas de configurar las variables, reinicia el dominio para que las lea (`asadmin stop-domain` y después `asadmin start-domain`). Si ejecutas los comandos desde `proyectoUII/`, la ruta del WAR es `target/softwlearn.war`.

En esta computadora, Tomcat ya ocupa el puerto 8080 y GlassFish está configurado en 8082. Abre [http://localhost:8082/softwlearn/](http://localhost:8082/softwlearn/). La consola administrativa está en [http://localhost:4848](http://localhost:4848).

Para detener GlassFish: `~/opt/glassfish7/bin/asadmin stop-domain`. Para retirar la aplicación: `~/opt/glassfish7/bin/asadmin undeploy softwlearn`.

## 4. Flujos verificados

1. Abrir el inicio y el catálogo sin sesión.
2. Iniciar sesión como administrador y verificar alta, modificación y baja lógica de artículos.
3. Iniciar sesión como cliente y comprobar que no aparecen las acciones administrativas.
4. Filtrar por nombre, marca o categoría y recorrer las páginas del catálogo.
5. Cerrar sesión y confirmar que se ocultan las acciones restringidas.

Los artículos temporales utilizados al verificar las operaciones administrativas se eliminaron de la base demo.

## Estructura

```text
├── proyectoUII/           # aplicación Maven WAR, fuentes, XHTML y descriptores
├── script/                # creación y carga de la base
├── docs/diagramas/        # diagramas para consulta
├── imagenes/              # imágenes entregadas con el proyecto original
├── VP/                    # proyecto Visual Paradigm original
├── informe-diagnostico.pdf
├── presentacion.pdf
├── CHANGELOG.md
└── README.md
```

La rama principal es `main`; el repositorio tiene ramas locales para los hitos de diagnóstico, migración, funcionalidad y documentación. El historial de Git registra los cambios en commits incrementales.

## Entregables

- [Informe de diagnóstico y plan de migración](informe-diagnostico.pdf)
- [Presentación](presentacion.pdf)
- [Registro de cambios](CHANGELOG.md)
- [Diagramas](docs/diagramas/)
