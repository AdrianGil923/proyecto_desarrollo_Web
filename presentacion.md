% Migración de SOFT W-LEARN a Jakarta EE
% Proyecto U2 · Lenguajes Web
% 8 de diciembre de 2026

---

# Proyecto original

- Aplicación JSF construida en 2012 con NetBeans y Ant.
- Funciones: inicio de sesión, catálogo público y mantenimiento de artículos por administradores.
- Datos en PostgreSQL; vistas construidas con Facelets y plantillas.
- Material adicional: scripts SQL, diagramas de diseño y recursos visuales.

---

# Diagnóstico

- Java configurado como 1.6 y plataforma Java EE Web 1.6.
- JSF 2.0 y APIs `javax.faces` / `javax.servlet`.
- Managed Beans JSF en lugar de CDI.
- Descriptores Servlet 3.0 y URIs Facelets antiguas.
- Driver PostgreSQL 9.1 y cierre de JDBC mediante `finalize()`.

---

# Decisión de plataforma

- Java 17 + Jakarta EE 10 + GlassFish 7.
- APIs del servidor con alcance `provided`; PostgreSQL como dependencia de runtime.
- La rama actual GlassFish 8 requiere Java 21 o posterior.
- Para usar GlassFish 8 se tendría que actualizar el requisito Java a 21.

---

# Cambios realizados

- Maven WAR compilado con `release 17`.
- Imports, descriptores y vistas actualizados a Jakarta.
- Beans convertidos a CDI con ámbitos request y session.
- Catálogo con filtro por nombre, marca o categoría y páginas de cinco registros.
- Informe de diagnóstico, README y changelog incluidos.

---

# Verificación

- `mvn clean verify`: 3 pruebas unitarias correctas y WAR para Java 17.
- Despliegue probado en GlassFish 7.1.1.
- Login admin/cliente, catálogo, alta, modificación y baja lógica comprobados.
- Flujos probados con una base PostgreSQL demo aislada; se retiraron los registros temporales.
- La instancia PostgreSQL preexistente quedó intacta.

---

# Referencias

- Enunciado adjunto: `Proy U2.pdf`.
- Código y recursos adjuntos: `Proyecto(1).rar`.
- Descargas oficiales: https://glassfish.org/download_gf7.html y https://glassfish.org/download.
