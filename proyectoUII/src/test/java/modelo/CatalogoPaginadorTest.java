package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class CatalogoPaginadorTest {
    @Test
    void filtraSinDistinguirMayusculasEnNombreMarcaOTipo() {
        Articulo a = articulo("Office", "Microsoft", "Ofimatica");
        Articulo b = articulo("AutoCAD", "Autodesk", "Desarrollo");

        assertEquals(List.of(a), CatalogoPaginador.filtrar(List.of(a, b), "MICRO"));
        assertEquals(List.of(a), CatalogoPaginador.filtrar(List.of(a, b), "ofimatica"));
        assertEquals(List.of(a, b), CatalogoPaginador.filtrar(List.of(a, b), " "));
    }

    @Test
    void devuelvePaginasParcialesYTotalMinimoDeUna() {
        List<Articulo> articulos = List.of(articulo("1", "m", "t"), articulo("2", "m", "t"), articulo("3", "m", "t"));

        assertEquals(List.of(articulos.get(0), articulos.get(1)), CatalogoPaginador.pagina(articulos, 0, 2));
        assertEquals(List.of(articulos.get(2)), CatalogoPaginador.pagina(articulos, 1, 2));
        assertEquals(List.of(), CatalogoPaginador.pagina(articulos, 2, 2));
        assertEquals(2, CatalogoPaginador.totalPaginas(3, 2));
        assertEquals(1, CatalogoPaginador.totalPaginas(0, 5));
    }

    @Test
    void rechazaTamanoDePaginaNoPositivo() {
        assertThrows(IllegalArgumentException.class, () -> CatalogoPaginador.pagina(List.of(), 0, 0));
        assertThrows(IllegalArgumentException.class, () -> CatalogoPaginador.totalPaginas(3, -1));
    }

    private static Articulo articulo(String nombre, String marca, String tipo) {
        Articulo articulo = new Articulo();
        articulo.setNombre(nombre);
        articulo.setMarca(marca);
        articulo.setTipo(tipo);
        return articulo;
    }
}
