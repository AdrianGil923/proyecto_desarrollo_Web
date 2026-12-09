package modelo;

import java.util.List;
import java.util.Locale;

/** Operaciones puras de búsqueda y paginación del catálogo. */
public final class CatalogoPaginador {
    private CatalogoPaginador() { }

    public static List<Articulo> filtrar(List<Articulo> articulos, String filtro) {
        if (filtro == null || filtro.isBlank()) return List.copyOf(articulos);
        String criterio = filtro.trim().toLowerCase(Locale.ROOT);
        return articulos.stream()
                .filter(a -> contiene(a.getNombre(), criterio)
                        || contiene(a.getMarca(), criterio)
                        || contiene(a.getTipo(), criterio))
                .toList();
    }

    private static boolean contiene(String valor, String criterio) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(criterio);
    }

    public static List<Articulo> pagina(List<Articulo> articulos, int indice, int tamano) {
        if (tamano < 1) throw new IllegalArgumentException("El tamaño de página debe ser positivo");
        int inicio = Math.max(0, indice) * tamano;
        if (inicio >= articulos.size()) return List.of();
        return articulos.subList(inicio, Math.min(inicio + tamano, articulos.size()));
    }

    public static int totalPaginas(int cantidad, int tamano) {
        if (tamano < 1) throw new IllegalArgumentException("El tamaño de página debe ser positivo");
        return Math.max(1, (cantidad + tamano - 1) / tamano);
    }
}
