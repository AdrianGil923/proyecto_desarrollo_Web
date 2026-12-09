# Informe de diagnóstico y plan de migración

**Proyecto analizado:** SOFT W-LEARN, aplicación JSF incluida en `Proyecto(1).rar`  
**Especificación funcional:** `Proy U2.pdf` (Instituto Tecnológico de Orizaba, Proyecto 2, semestre agosto–diciembre 2012)  
**Fecha:** 8 de diciembre de 2026

## Alcance de la especificación

El PDF pide login, mantenimiento de artículos con baja lógica restringido al administrador autenticado y consulta pública del catálogo. También pide plantillas JSF, conexión a base de datos, diagramas de clases y secuencias, imagen del modelo físico y scripts de creación y carga. El archivo RAR contiene una aplicación NetBeans/Ant, sus fuentes Java, Facelets, SQL y diagramas de Visual Paradigm. La actividad actual agrega la migración a Java 17/Jakarta y una funcionalidad nueva.

## Diagnóstico técnico

| Área | Hallazgo en el archivo original | Impacto |
|---|---|---|
| Plataforma Java | NetBeans/Ant apunta a JDK 1.6, `javac.source/target=1.6` y Java EE Web 1.6. | Incompatible con Java 17 y sin compilación reproducible moderna. |
| JSF | Dependencia declarada como JSF 2.0 (`libs.jsf20`) y referencias a `javax.faces.*`; el WAR compilado incluido lleva `jsf-api.jar` y `jsf-impl.jar` antiguos. | JSF 2 usa `javax.*`; debe actualizarse a Jakarta Faces y retirar la implementación del WAR para evitar duplicarla con la del servidor. |
| Servlet | El filtro importa `javax.servlet.*`; `web.xml` declara Servlet 3.0 y el servlet de JSF con nombre `javax.faces.*`. | No enlaza con el namespace Jakarta ni con Servlet 6. |
| Managed Beans | `LoginJB`, `ConsultaArticulos`, `Identificado` y `EdicionArticulo` usan `@ManagedBean` y ámbitos `javax.faces.bean.*`. | Managed Beans JSF está obsoleto; migrar a CDI y conservar los ámbitos request/session según el estado requerido. |
| Descriptores y vistas | `web.xml` usa esquema Java EE 3.0 y el parámetro `javax.faces.PROJECT_STAGE`; los XHTML usan URIs Java EE antiguas. No había `beans.xml` ni `faces-config.xml` moderno. | Se deben declarar esquemas Jakarta, habilitar CDI y actualizar Facelets. |
| Persistencia | PostgreSQL JDBC 9.1 está declarado en las bibliotecas NetBeans y el código fija URL, usuario y contraseña. | Driver obsoleto para la línea moderna; conexión acoplada a valores locales. La migración usa el driver JDBC 4 actual y documenta las credenciales históricas de demostración. |
| Código Java | `AccesoDatos` usa `finalize()` para cerrar JDBC y constructores `new Float/Long/Integer/Double`, además de colecciones raw. | `finalize()` está obsoleto y eliminado progresivamente; los constructores numéricos están marcados para retirada. Las colecciones raw producen advertencias de tipo. |
| Construcción | Artefactos generados `build/`, `dist/` y configuración privada de NetBeans acompañan el proyecto. | No son una construcción portable; el destino se establece mediante Maven WAR. |

## Plan priorizado y estimación

| Prioridad | Trabajo | Esfuerzo estimado |
|---|---|---:|
| 1 | Baseline: inventariar fuentes, páginas, base de datos, flujos y diagramas. | 1 h |
| 2 | Crear Maven WAR con release 17, APIs Jakarta EE provistas por el servidor y driver PostgreSQL moderno. | 1.5 h |
| 3 | Migrar imports a `jakarta.*`, beans JSF a CDI y mantener identidad/sesión en login. | 2 h |
| 4 | Actualizar web.xml, faces-config, beans.xml y URIs de Facelets. | 1 h |
| 5 | Implementar una extensión: filtro del catálogo y paginación; actualizar la vista. | 2 h |
| 6 | Compilar, desplegar en GlassFish 7 con PostgreSQL y recorrer los flujos del PDF; corregir hallazgos. | 2–4 h |
| 7 | Preparar README, changelog, reporte PDF y presentación. | 2 h |

Las estimaciones son de planificación y dependen de la disponibilidad de un servidor PostgreSQL con datos. No representan horas efectivamente trabajadas.

## Decisiones de migración

- Se seleccionó Jakarta EE 10 / Faces 4 y Eclipse GlassFish 7.1.1 para conservar Java 17. La descarga oficial indica que GlassFish 7.1.1 fue probado con Java 17; GlassFish 8 corresponde a Jakarta EE 11 y exige Java 21+. Esto hace incompatible GlassFish 8 con el requisito simultáneo de `release 17`; para usar GlassFish 8 habría que elevar también el nivel Java a 21.
- Las APIs empresariales se marcan `provided`: GlassFish aporta Faces, CDI, Servlet y las demás APIs en ejecución. El controlador PostgreSQL queda como dependencia de runtime dentro del WAR.
- `LoginJB` y `ConsultaArticulos` usan ámbito request; `Identificado` conserva la sesión y `EdicionArticulo` conserva el borrador de edición mientras se navega por el formulario.
- La extensión filtra por nombre, marca o tipo y pagina en bloques de cinco. Por el tamaño del catálogo académico, se filtra en memoria después de cargar los artículos activos.
- La lógica JDBC/SQL heredada y el formato de contraseña de demostración se conservaron para limitar cambios de comportamiento. Antes de producción se requiere parametrizar secretos, usar consultas preparadas y revisar el almacenamiento de contraseñas.

## Estado de verificación

El comando `mvn -B -ntp clean verify` compiló 15 clases con `javac --release 17`, ejecutó tres pruebas unitarias (sin fallos) para búsqueda y paginación y produjo `target/softwlearn.war`. Después se instaló GlassFish 7.1.1 y el WAR se desplegó correctamente; la pantalla principal y la vista del catálogo responden HTTP 200. Falta completar la conexión a PostgreSQL: la instancia local escucha en el puerto 5433 y las credenciales históricas no autentican allí, así que no se validaron los datos ni los flujos CRUD. Ajustar la configuración de base de datos y recorrer login, alta, modificación y baja lógica sigue pendiente.
