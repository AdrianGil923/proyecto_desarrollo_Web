package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.Arrays;
import java.util.List;
import modelo.CatalogoPaginador;

@Named("oConsArticulos")
@RequestScoped
public class ConsultaArticulos implements Serializable{
    private static final int PAGE_SIZE = 5;
    private Articulo[] arrArticulo;
    private String filtro = "";
    private int pagina;
    
    public List<Articulo> getLista() {
        Articulo oArticulo = new Articulo();
        if (arrArticulo == null) {
            try {
                arrArticulo = (Articulo[])oArticulo.buscarTodos();
            } catch (Exception e) {
                e.printStackTrace();
                arrArticulo = new Articulo[0];
            }
        }
        List<Articulo> resultados = CatalogoPaginador.filtrar(Arrays.asList(arrArticulo), filtro);
        int totalPaginas = CatalogoPaginador.totalPaginas(resultados.size(), PAGE_SIZE);
        pagina = Math.min(pagina, totalPaginas - 1);
        return CatalogoPaginador.pagina(resultados, pagina, PAGE_SIZE);
    }

    public String filtrar() { pagina = 0; return null; }
    public String paginaAnterior() { if (pagina > 0) pagina--; return null; }
    public String paginaSiguiente() { pagina++; return null; }
    public String getFiltro() { return filtro; }
    public void setFiltro(String filtro) { this.filtro = filtro; pagina = 0; }
    public int getPaginaActual() { return pagina + 1; }
    public int getTotalPaginas() {
        getLista();
        int total = CatalogoPaginador.filtrar(Arrays.asList(arrArticulo), filtro).size();
        return CatalogoPaginador.totalPaginas(total, PAGE_SIZE);
    }
    public boolean isPuedeAnterior() { return pagina > 0; }
    public boolean isPuedeSiguiente() { return pagina + 1 < getTotalPaginas(); }
}
