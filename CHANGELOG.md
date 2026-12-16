# Changelog

## 2.0.0 - Migración Jakarta EE

- Se incorporó Maven WAR con compilación `--release 17` y APIs Jakarta EE 10 `provided`.
- Se cambiaron las referencias `javax.faces` y `javax.servlet` por sus paquetes `jakarta.*`.
- Se actualizaron los descriptores `web.xml`, `faces-config.xml` y `beans.xml`, junto con los espacios de nombres Facelets.
- Se reemplazaron los Managed Beans JSF por CDI `@Named`, `@RequestScoped` y `@SessionScoped`; el estado de autenticación se inyecta en el bean de login.
- Se agregó filtro por nombre, marca o categoría y paginación de cinco artículos en el catálogo.
- Se añadieron pruebas unitarias para criterios de búsqueda, páginas parciales y tamaños inválidos.
- Se añadieron pruebas HTTP de integración optativas para la página inicial y el catálogo desplegado; se activan con `-Dintegration.baseUrl`.
- Se retiró `finalize()` como mecanismo de cierre de JDBC y se sustituyeron constructores numéricos obsoletos por `valueOf`.
- Se documentó GlassFish 7 como destino para Java 17; GlassFish 8 requiere Java 21+.
- Se instaló GlassFish 7.1.1 en el entorno local y se desplegó `softwlearn.war`; el puerto HTTP se cambió a 8082 porque Tomcat ya usa 8080.
- Se habilitó configurar la URL, el usuario y la contraseña de PostgreSQL mediante variables de entorno o propiedades Java.
- Se inicializó una base demo aislada en el puerto 5434; se corrigió en el SQL de carga la clave del cliente para que coincida con el usuario `opp026`.
- Se verificaron los logins de administrador/cliente, catálogo, alta, modificación y baja lógica; se retiraron los artículos temporales de prueba.
